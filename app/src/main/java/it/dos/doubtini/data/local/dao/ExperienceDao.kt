package it.dos.doubtini.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import it.dos.doubtini.data.local.entity.ExperienceEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ExperienceDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(value: ExperienceEntity)

    @Query("SELECT * FROM experiences WHERE id = :id")
    suspend fun getById(id: String): ExperienceEntity?

    @Query("SELECT * FROM experiences ORDER BY consumed_at DESC, created_at DESC, id DESC")
    fun observeAll(): Flow<List<ExperienceEntity>>

    @Query("SELECT COUNT(*) FROM experiences WHERE venue_id = :venueId AND photo_path IS NOT NULL")
    suspend fun countPhotosAtVenue(venueId: String): Long
}
