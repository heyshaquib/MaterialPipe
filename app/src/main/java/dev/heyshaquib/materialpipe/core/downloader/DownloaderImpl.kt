package dev.heyshaquib.materialpipe.core.downloader

import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.util.concurrent.TimeUnit

/**
 * OkHttp-based implementation of [Downloader] for the NewPipe Extractor.
 *
 * This is a thread-safe singleton that handles all HTTP communication
 * required by the extractor. It translates between the extractor's
 * [Request]/[Response] types and OkHttp's equivalents.
 */
class DownloaderImpl private constructor(
    private val client: OkHttpClient
) : Downloader() {

    /**
     * Executes a NewPipe [Request] by delegating to OkHttp.
     *
     * @param request the extractor request containing URL, headers, HTTP method, and optional body.
     * @return a NewPipe [Response] wrapping the status code, headers, body, and final URL.
     * @throws ReCaptchaException if the server responds with HTTP 429 (rate-limited / captcha).
     */
    override fun execute(request: Request): Response {
        val httpMethod = request.httpMethod()
        val url = request.url()
        val dataToSend = request.dataToSend()

        val requestBody = dataToSend?.toRequestBody()

        val okRequestBuilder = okhttp3.Request.Builder()
            .url(url)
            .addHeader("User-Agent", USER_AGENT)

        // Merge caller-supplied headers into the OkHttp request.
        request.headers().forEach { (headerName, headerValues) ->
            headerValues.forEach { value ->
                okRequestBuilder.addHeader(headerName, value)
            }
        }

        // Map the extractor HTTP method to an OkHttp call.
        when (httpMethod) {
            "GET" -> okRequestBuilder.get()
            "HEAD" -> okRequestBuilder.head()
            "POST" -> okRequestBuilder.post(requestBody ?: ByteArray(0).toRequestBody())
            else -> okRequestBuilder.method(httpMethod, requestBody)
        }

        val okResponse = client.newCall(okRequestBuilder.build()).execute()

        val responseCode = okResponse.code

        // The extractor expects a ReCaptchaException when the service rate-limits us.
        if (responseCode == CAPTCHA_STATUS_CODE) {
            okResponse.close()
            throw ReCaptchaException("reCaptcha challenge requested", url)
        }

        // Convert OkHttp response headers to the Map<String, List<String>> format
        // expected by the extractor Response.
        val responseHeaders: Map<String, List<String>> = okResponse.headers
            .toMultimap()

        val responseBody = okResponse.body?.string()

        // The latestUrl reflects any redirects that may have occurred.
        val latestUrl = okResponse.request.url.toString()

        return Response(
            responseCode,
            okResponse.message,
            responseHeaders,
            responseBody,
            latestUrl
        )
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; rv:128.0) Gecko/20100101 Firefox/128.0"

        private const val CAPTCHA_STATUS_CODE = 429

        private const val CONNECT_TIMEOUT_SECONDS = 30L
        private const val READ_TIMEOUT_SECONDS = 30L
        private const val WRITE_TIMEOUT_SECONDS = 30L

        @Volatile
        private var instance: DownloaderImpl? = null

        /**
         * Returns the singleton [DownloaderImpl] instance, creating it on first access
         * with a default [OkHttpClient] if none has been set.
         *
         * Thread-safe via double-checked locking.
         */
        @JvmStatic
        fun getInstance(): DownloaderImpl {
            return instance ?: synchronized(this) {
                instance ?: DownloaderImpl(buildDefaultClient()).also { instance = it }
            }
        }

        /**
         * Initializes the singleton with a custom [OkHttpClient].
         *
         * Useful for tests or when the Hilt-provided client should be shared.
         * Must be called before [getInstance] if a custom client is desired;
         * otherwise the default client is used.
         */
        @JvmStatic
        fun init(client: OkHttpClient): DownloaderImpl {
            return synchronized(this) {
                DownloaderImpl(client).also { instance = it }
            }
        }

        private fun buildDefaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }
}
