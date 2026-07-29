package com.materialpipe.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.materialpipe.app.core.database.entity.DeArrowEntity

@Dao
interface DeArrowDao {
    @Query("SELECT * FROM dearrow WHERE videoId = :videoId")
    suspend fun getBranding(videoId: String): DeArrowEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranding(entity: DeArrowEntity)
}
