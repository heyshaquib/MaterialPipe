package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.SubscriptionDao
import dev.heyshaquib.materialpipe.core.database.entity.SubscriptionEntity
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfo
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing channel subscriptions.
 */
@Singleton
class SubscriptionRepository @Inject constructor(
    private val subscriptionDao: SubscriptionDao,
) {
    val subscriptions: Flow<List<SubscriptionEntity>> = subscriptionDao.getAll()
    val subscriptionCount: Flow<Int> = subscriptionDao.getCount()

    fun isSubscribed(channelUrl: String): Flow<Boolean> = subscriptionDao.isSubscribed(channelUrl)

    suspend fun subscribe(channelUrl: String) = withContext(Dispatchers.IO) {
        try {
            val channelInfo = ChannelInfo.getInfo(ServiceList.YouTube, channelUrl)
            val entity = SubscriptionEntity(
                url = channelInfo.url,
                name = channelInfo.name ?: "",
                avatarUrl = FormatUtils.getBestThumbnailUrl(channelInfo.avatars),
                subscriberCount = channelInfo.subscriberCount,
                description = channelInfo.description
            )
            subscriptionDao.insert(entity)
        } catch (e: Exception) {
            // If we can't fetch channel info, subscribe with basic data
            subscriptionDao.insert(
                SubscriptionEntity(url = channelUrl, name = channelUrl)
            )
        }
    }

    suspend fun unsubscribe(channelUrl: String) = withContext(Dispatchers.IO) {
        subscriptionDao.deleteByUrl(channelUrl)
    }

    suspend fun unsubscribeAll(channelUrls: List<String>) = withContext(Dispatchers.IO) {
        channelUrls.forEach { subscriptionDao.deleteByUrl(it) }
    }

    /**
     * Exports subscriptions to a NewPipe-compatible JSON format.
     */
    suspend fun exportToJson(subscriptions: List<SubscriptionEntity>): String {
        val export = SubscriptionExport(
            subscriptions = subscriptions.map {
                SubscriptionExportItem(
                    url = it.url,
                    name = it.name,
                    service_id = 0 // YouTube
                )
            }
        )
        return Json.encodeToString(export)
    }

    /**
     * Imports subscriptions from a NewPipe-compatible JSON.
     */
    suspend fun importFromJson(jsonString: String) = withContext(Dispatchers.IO) {
        try {
            val json = Json { ignoreUnknownKeys = true }
            val export = json.decodeFromString<SubscriptionExport>(jsonString)
            val entities = export.subscriptions.map {
                SubscriptionEntity(
                    url = it.url,
                    name = it.name,
                )
            }
            subscriptionDao.insertAll(entities)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid subscription JSON: ${e.message}")
        }
    }
}

@Serializable
private data class SubscriptionExport(
    val subscriptions: List<SubscriptionExportItem>
)

@Serializable
private data class SubscriptionExportItem(
    val url: String,
    val name: String,
    val service_id: Int = 0
)
