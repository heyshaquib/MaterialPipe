package dev.heyshaquib.materialpipe.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import dev.heyshaquib.materialpipe.core.database.AppDatabase
import dev.heyshaquib.materialpipe.core.database.dao.ContentFilterDao
import dev.heyshaquib.materialpipe.core.database.dao.PlaylistDao
import dev.heyshaquib.materialpipe.core.database.dao.PlaylistStreamJoinDao
import dev.heyshaquib.materialpipe.core.database.dao.SearchHistoryDao
import dev.heyshaquib.materialpipe.core.database.dao.SponsorBlockDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamDao
import dev.heyshaquib.materialpipe.core.database.dao.StreamHistoryDao
import dev.heyshaquib.materialpipe.core.database.dao.SubscriptionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "materialpipe_preferences")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        return OkHttpClient.Builder()
            .connectionPool(okhttp3.ConnectionPool(10, 5, java.util.concurrent.TimeUnit.MINUTES))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "MaterialPipe/1.0")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "materialpipe_database"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }

    // DAO providers

    @Provides
    fun provideSubscriptionDao(db: AppDatabase): SubscriptionDao = db.subscriptionDao()

    @Provides
    fun provideStreamDao(db: AppDatabase): StreamDao = db.streamDao()

    @Provides
    fun provideStreamHistoryDao(db: AppDatabase): StreamHistoryDao = db.streamHistoryDao()

    @Provides
    fun providePlaylistDao(db: AppDatabase): PlaylistDao = db.playlistDao()

    @Provides
    fun providePlaylistStreamJoinDao(db: AppDatabase): PlaylistStreamJoinDao = db.playlistStreamJoinDao()

    @Provides
    fun provideSearchHistoryDao(db: AppDatabase): SearchHistoryDao = db.searchHistoryDao()

    @Provides
    fun provideSponsorBlockDao(db: AppDatabase): SponsorBlockDao = db.sponsorBlockDao()

    @Provides
    fun provideContentFilterDao(db: AppDatabase): ContentFilterDao = db.contentFilterDao()

    @Provides
    fun provideFeedDao(db: AppDatabase): dev.heyshaquib.materialpipe.core.database.dao.FeedDao = db.feedDao()

    @Provides
    fun provideDeArrowDao(db: AppDatabase): dev.heyshaquib.materialpipe.core.database.dao.DeArrowDao = db.deArrowDao()
}
