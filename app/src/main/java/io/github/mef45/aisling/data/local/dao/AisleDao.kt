package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.AisleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AisleDao {
    @Query("SELECT * FROM aisle WHERE deleted_at IS NULL ORDER BY pos")
    fun observeAll(): Flow<List<AisleEntity>>

    @Query("SELECT * FROM aisle WHERE store_id = :storeId AND deleted_at IS NULL")
    fun observeByStoreId(storeId: String): Flow<List<AisleEntity>>

    @Query("SELECT * FROM aisle WHERE id = :id")
    suspend fun findById(id: String): AisleEntity?

    @Query("SELECT * FROM aisle WHERE name = :name AND store_id = :storeId")
    suspend fun findByName(name: String, storeId: String): AisleEntity?

    @Query("SELECT COALESCE(MAX(pos), 0) + 1 FROM aisle WHERE store_id = :storeId")
    suspend fun findNextPos(storeId: String): Int

    @Upsert
    suspend fun upsert(aisle: AisleEntity)

    @Update
    suspend fun update(aisle: AisleEntity): Int

    @Query("UPDATE aisle SET pos = :to WHERE id = :id AND pos = :from")
    suspend fun setPosition(id: String, from: Int, to: Int)

    @Query("UPDATE aisle SET name = :name WHERE id = :id AND deleted_at IS NULL")
    suspend fun rename(id: String, name: String)

    @Query("UPDATE aisle SET deleted_at = :ms WHERE id IN (:ids) AND deleted_at IS NULL")
    suspend fun delete(ids: Set<String>, ms: Long = System.currentTimeMillis())

    @Query("UPDATE aisle SET deleted_at = null WHERE id IN (:ids) AND deleted_at IS NOT NULL")
    suspend fun restore(ids: Set<String>)

    @Query("DELETE FROM aisle WHERE id IN (:ids)") /*AND deleted_at IS NOT NULL")*/
    suspend fun purge(ids: Set<String>)
}
