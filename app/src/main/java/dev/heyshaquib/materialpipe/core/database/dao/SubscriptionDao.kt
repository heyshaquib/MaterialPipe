package dev.heyshaquib.materialpipe.core.database.dao

import androidx.room.*
import dev.heyshaquib.materialpipe.core.database.entity.SubscriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {

    @Query("SELECT * FROM subscriptions ORDER BY name ASC")
    fun getAll(): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions ORDER BY name ASC")
    suspend fun getAllSync(): List<SubscriptionEntity>

    @Query("SELECT * FROM subscriptions WHERE url = :url")
    suspend fun getByUrl(url: String): SubscriptionEntity?

    @Query("SELECT COUNT(*) FROM subscriptions")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subscription: SubscriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(subscriptions: List<SubscriptionEntity>)

    @Delete
    suspend fun delete(subscription: SubscriptionEntity)

    @Query("DELETE FROM subscriptions WHERE url = :url")
    suspend fun deleteByUrl(url: String)

    @Query("DELETE FROM subscriptions")
    suspend fun deleteAll()

    @Query("SELECT EXISTS(SELECT 1 FROM subscriptions WHERE url = :url)")
    fun isSubscribed(url: String): Flow<Boolean>
}
