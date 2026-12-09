package it.dos.doubtini.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import it.dos.doubtini.data.local.entity.VenueEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface VenueDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(value: VenueEntity)

    @Query("SELECT * FROM venues WHERE id = :id")
    suspend fun getById(id: String): VenueEntity?

    @Query("SELECT * FROM venues ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<VenueEntity>>

    @Query("SELECT * FROM venues ORDER BY name COLLATE NOCASE, id")
    suspend fun getAll(): List<VenueEntity>

    @Query("UPDATE venues SET name = :name, updated_at = :updatedAt WHERE id = :id AND updated_at = :expectedUpdatedAt")
    suspend fun rename(id: String, name: String, updatedAt: Long, expectedUpdatedAt: Long): Int

    @Query("DELETE FROM venues WHERE id = :id")
    suspend fun deleteById(id: String)
}
