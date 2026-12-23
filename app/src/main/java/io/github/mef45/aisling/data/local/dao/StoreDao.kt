package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Query
import androidx.room3.Update
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.StoreEntity
import io.github.mef45.aisling.model.StoreColor
import kotlinx.coroutines.flow.Flow

data class StoreSummaryRow(
    @Embedded val store: StoreEntity,
    val aisleCount: Int,
    val productCount: Int,
)

data class TotalsRow(
    val storeCount: Int,
    val productCount: Int,
)

@Dao
interface StoreDao {
    @Query("SELECT * FROM store WHERE deleted_at IS NULL ORDER BY pos")
    fun observeAll(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM store WHERE id = :id")
    fun observeById(id: String): Flow<StoreEntity?>

    @Query(
        """
        SELECT store.*, 
            (SELECT COUNT(*) FROM aisle WHERE aisle.store_id = store.id) AS aisleCount, 
            (SELECT COUNT(*) FROM product WHERE product.store_id = store.id) AS productCount
        FROM store
        WHERE deleted_at IS NULL
        ORDER BY store.pos
    """,
    )
    fun observeStoreSummaries(): Flow<List<StoreSummaryRow>>

    @Query(
        """
        SELECT store.*, 
            (SELECT COUNT(*) FROM aisle WHERE aisle.store_id = store.id) AS aisleCount, 
            (SELECT COUNT(*) FROM product WHERE product.store_id = store.id) AS productCount
        FROM store
        WHERE store.id = :id
        """,
    )
    fun observeStoreSummary(id: String): Flow<StoreSummaryRow?>

    @Query(
        """
        SELECT
            (SELECT COUNT(*) FROM store WHERE deleted_at IS NULL) as storeCount,
            (SELECT COUNT(*) FROM product) as productCount
    """,
    )
    fun observeTotals(): Flow<TotalsRow>

    @Query("SELECT * FROM store WHERE id = :id")
    suspend fun findById(id: String): StoreEntity?

    @Query("SELECT * FROM store WHERE name = :name")
    suspend fun findByName(name: String): StoreEntity?

    @Query("SELECT COALESCE(MAX(pos), 0) + 1 FROM store")
    suspend fun findNextPos(): Int

    @Upsert
    suspend fun upsert(store: StoreEntity)

    @Update
    suspend fun update(store: StoreEntity): Int

    @Query("UPDATE store SET name = :name WHERE id = :id AND deleted_at IS NULL")
    suspend fun rename(id: String, name: String)

    @Query("UPDATE store SET color = :color WHERE id = :id AND deleted_at IS NULL")
    suspend fun setColor(id: String, color: StoreColor)

    @Query("UPDATE store SET deleted_at = :ms WHERE id IN (:ids) AND deleted_at IS NULL")
    suspend fun delete(ids: Set<String>, ms: Long = System.currentTimeMillis())

    @Query("UPDATE store SET deleted_at = null WHERE id IN (:ids) AND deleted_at IS NOT NULL")
    suspend fun restore(ids: Set<String>)

    @Query("DELETE FROM store WHERE id IN (:ids) AND deleted_at IS NOT NULL")
    suspend fun purge(ids: Set<String>)
}
