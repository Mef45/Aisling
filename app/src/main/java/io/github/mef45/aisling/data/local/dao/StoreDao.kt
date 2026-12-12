package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.StoreEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM store")
    fun observeAll(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM store WHERE id = :storeId")
    fun observeById(storeId: String): Flow<StoreEntity>

    @Query("SELECT * FROM store WHERE name = :name")
    suspend fun findByName(name: String): StoreEntity?

    @Query("SELECT COALESCE(MAX(pos), 0) + 1 FROM store")
    suspend fun findNextPos(): Int

    @Upsert
    suspend fun upsert(store: StoreEntity)

    @Delete
    suspend fun delete(store: StoreEntity)
}
