package dev.heyshaquib.materialpipe

import android.app.Application
import dev.heyshaquib.materialpipe.core.downloader.DownloaderImpl
import dagger.hilt.android.HiltAndroidApp
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.localization.ContentCountry
import org.schabi.newpipe.extractor.localization.Localization
import android.util.Log

import javax.inject.Inject

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.DelicateCoroutinesApi

/**
 * Application entry point for MaterialPipe.
 *
 * Responsibilities:
 * - Hilt dependency graph initialization (via [HiltAndroidApp]).
 * - NewPipe Extractor bootstrap with our custom [DownloaderImpl].
 */
@HiltAndroidApp
class MaterialPipeApp : Application() {

    @Inject
    lateinit var preferencesRepository: dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
    
    @Inject
    lateinit var feedRepository: dev.heyshaquib.materialpipe.core.repository.FeedRepository

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate() {
        super.onCreate()

        // Initialize NewPipe Extractor with our OkHttp-backed downloader.
        // We use runBlocking for the initial load because NewPipe must be ready 
        // before any components try to use it.
        val initialPrefs = runBlocking { 
            preferencesRepository.userPreferences.first() 
        }

        NewPipe.init(
            DownloaderImpl.getInstance(),
            Localization(initialPrefs.contentLanguage),
            ContentCountry(initialPrefs.contentCountry)
        )

        // Observe changes and update NewPipe configuration dynamically
        GlobalScope.launch {
            preferencesRepository.userPreferences.collect { prefs ->
                try {
                    NewPipe.init(
                        DownloaderImpl.getInstance(),
                        Localization(prefs.contentLanguage),
                        ContentCountry(prefs.contentCountry)
                    )
                } catch (e: Exception) {
                    Log.e("MaterialPipeApp", "Failed to re-initialize NewPipe on settings change", e)
                }
            }
        }
        
        // Sync feed on app launch
        GlobalScope.launch {
            try {
                feedRepository.syncFeed()
            } catch (e: Exception) {
                Log.e("MaterialPipeApp", "Failed to sync feed on launch", e)
            }
        }
    }
}
