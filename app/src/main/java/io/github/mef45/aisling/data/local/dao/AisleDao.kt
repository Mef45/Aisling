package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.AisleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AisleDao {
    @Query("SELECT * FROM aisle")
    fun observeAll(): Flow<List<AisleEntity>>

    @Query("SELECT * FROM aisle WHERE id = :aisleId")
    fun observeById(aisleId: String): Flow<AisleEntity>

    @Query("SELECT * FROM aisle WHERE name = :name AND store_id = :storeId")
    suspend fun findByName(name: String, storeId: String): AisleEntity?

    @Query("SELECT COALESCE(MAX(pos), 0) + 1 FROM aisle WHERE store_id = :storeId")
    suspend fun findNextPos(storeId: String): Int

    @Upsert
    suspend fun upsert(aisle: AisleEntity)

    @Delete
    suspend fun delete(aisle: AisleEntity)
}
