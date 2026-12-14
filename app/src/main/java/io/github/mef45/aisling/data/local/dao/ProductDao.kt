package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM product WHERE status != 'ARCHIVED'")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product WHERE status = 'ARCHIVED'")
    fun observeArchived():Flow<List<ProductEntity>>

    @Query("SELECT * FROM product WHERE id = :id")
    fun observerById(id: String): Flow<ProductEntity?>

    @Query("SELECT * FROM product WHERE id = :id")
    suspend fun findById(id: String): ProductEntity?

    @Query("SELECT * FROM product WHERE name = :name")
    suspend fun findByName(name: String): ProductEntity?

    @Upsert
    suspend fun upsert(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)
}
