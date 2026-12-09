package it.dos.doubtini.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import it.dos.doubtini.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(value: ProductEntity)

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: String): ProductEntity?

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE, id")
    suspend fun getAll(): List<ProductEntity>

    @Query("UPDATE products SET name = :name, updated_at = :updatedAt WHERE id = :id AND updated_at = :expectedUpdatedAt")
    suspend fun rename(id: String, name: String, updatedAt: Long, expectedUpdatedAt: Long): Int
}
