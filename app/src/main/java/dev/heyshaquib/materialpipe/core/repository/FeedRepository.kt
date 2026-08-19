package dev.heyshaquib.materialpipe.core.repository

import dev.heyshaquib.materialpipe.core.database.dao.FeedDao
import dev.heyshaquib.materialpipe.core.database.dao.SubscriptionDao
import dev.heyshaquib.materialpipe.core.database.entity.FeedEntity
import dev.heyshaquib.materialpipe.core.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedRepository @Inject constructor(
    private val feedDao: FeedDao,
    private val subscriptionDao: SubscriptionDao
) {
    val feedVideos: Flow<List<FeedEntity>> = feedDao.getAllFeedVideos()

    suspend fun syncFeed() = withContext(Dispatchers.IO) {
        val subscriptions = subscriptionDao.getAllSync()
        
        // Concurrently fetch the latest videos for all subscriptions
        val newFeedVideos = subscriptions.map { sub ->
            async {
                try {
                    val channelInfo = ChannelInfo.getInfo(ServiceList.YouTube, sub.url)
                    val tabs = channelInfo.tabs
                    val items = if (tabs.isNotEmpty()) {
                        val tabExtractor = ServiceList.YouTube.getChannelTabExtractor(tabs[0])
                        tabExtractor.fetchPage()
                        val page = tabExtractor.initialPage
                        page.items.filterIsInstance<StreamInfoItem>().take(10)
                    } else {
                        emptyList()
                    }
                    
                    items.mapIndexed { index, item ->
                        val realTime = try {
                            item.uploadDate?.offsetDateTime()?.toEpochSecond()?.times(1000L)
                        } catch (e: Exception) { null }
                        
                        // Generate a synthetic timestamp as a fallback
                        val syntheticTime = System.currentTimeMillis() - (index * 86400000L) 
                        
                        FeedEntity(
                            url = item.url,
                            title = item.name ?: "",
                            channelName = item.uploaderName ?: sub.name,
                            channelUrl = item.uploaderUrl ?: sub.url,
                            channelAvatarUrl = FormatUtils.getBestThumbnailUrl(item.uploaderAvatars) ?: sub.avatarUrl,
                            thumbnailUrl = FormatUtils.getBestThumbnailUrl(item.thumbnails),
                            duration = item.duration,
                            viewCount = item.viewCount,
                            uploadDate = item.textualUploadDate,
                            isShort = item.isShortFormContent,
                            uploadDateMillis = realTime ?: syntheticTime,
                            fetchedAt = System.currentTimeMillis()
                        )
                    }
                } catch (e: Exception) {
                    emptyList<FeedEntity>()
                }
            }
        }.awaitAll().flatten()

        // Save to database
        if (newFeedVideos.isNotEmpty()) {
            feedDao.insertAll(newFeedVideos)
        }
        
        // Delete old videos (older than 7 days)
        val threshold = System.currentTimeMillis() - (7L * 24L * 60L * 60L * 1000L)
        feedDao.deleteOldVideos(threshold)
    }
}
