package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.ProductEntity
import io.github.mef45.aisling.model.ProductStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM product WHERE status != 'ARCHIVED' AND deleted_at IS NULL")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product WHERE status = 'ARCHIVED' AND deleted_at IS NULL")
    fun observeArchived(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product WHERE id = :id")
    fun observerById(id: String): Flow<ProductEntity?>

    @Query("SELECT * FROM product WHERE id = :id")
    suspend fun findById(id: String): ProductEntity?

    @Query("SELECT * FROM product WHERE name = :name")
    suspend fun findByName(name: String): ProductEntity?

    @Query("UPDATE product SET status = :status WHERE id IN (:ids)")
    suspend fun updateStatus(ids: Set<String>, status: ProductStatus): Int

    @Query("UPDATE product SET status = :to WHERE status = :from AND deleted_at IS NULL")
    suspend fun replaceStatus(from: ProductStatus, to: ProductStatus)

    @Upsert
    suspend fun upsert(product: ProductEntity)

    @Update
    suspend fun update(product: ProductEntity): Int

    @Query("UPDATE product SET deleted_at = :ms WHERE id IN (:ids) AND deleted_at IS NULL")
    suspend fun delete(ids: Set<String>, ms: Long = System.currentTimeMillis())

    @Query("UPDATE product SET deleted_at = null WHERE id IN (:ids) AND deleted_at IS NOT NULL")
    suspend fun restore(ids: Set<String>)

    @Query("DELETE FROM product WHERE id IN (:ids) AND deleted_at IS NOT NULL")
    suspend fun purge(ids: Set<String>)
}
