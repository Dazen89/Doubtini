package it.dos.doubtini.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import it.dos.doubtini.data.local.entity.ExperienceEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ExperienceDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(value: ExperienceEntity)

    @Query("SELECT * FROM experiences WHERE id = :id")
    suspend fun getById(id: String): ExperienceEntity?

    @Query("SELECT * FROM experiences WHERE id = :id")
    fun observeById(id: String): Flow<ExperienceEntity?>

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun update(value: ExperienceEntity): Int

    @Query("DELETE FROM experiences WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT DISTINCT photo_path FROM experiences WHERE photo_path IS NOT NULL")
    suspend fun referencedPhotos(): List<String>

    @Query("SELECT * FROM experiences ORDER BY consumed_at DESC, created_at DESC, id DESC")
    fun observeAll(): Flow<List<ExperienceEntity>>

    @Query("SELECT * FROM experiences ORDER BY consumed_at DESC, created_at DESC, id DESC")
    suspend fun getAll(): List<ExperienceEntity>

    @Query("SELECT COUNT(*) FROM experiences WHERE venue_id = :venueId")
    suspend fun countAtVenue(venueId: String): Long

    @Query("SELECT COUNT(*) FROM experiences WHERE venue_id = :venueId AND photo_path IS NOT NULL")
    suspend fun countPhotosAtVenue(venueId: String): Long
}
