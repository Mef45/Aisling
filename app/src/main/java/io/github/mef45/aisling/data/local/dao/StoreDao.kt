package io.github.mef45.aisling.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Embedded
import androidx.room3.Query
import androidx.room3.Upsert
import io.github.mef45.aisling.data.local.entity.StoreEntity
import kotlinx.coroutines.flow.Flow

data class StoreSummaryRow(
    @Embedded val store: StoreEntity,
    val aisleCount: Int,
    val productCount: Int,
)

@Dao
interface StoreDao {
    @Query("SELECT * FROM store ORDER BY pos")
    fun observeAll(): Flow<List<StoreEntity>>

    @Query("SELECT * FROM store WHERE id = :storeId")
    fun observeById(storeId: String): Flow<StoreEntity?>

    @Query(
        """
        SELECT store.*, COUNT(aisle.store_id) AS aisleCount, COUNT(product.store_id) AS productCount
        FROM store
        LEFT JOIN aisle ON aisle.store_id = store.id
        LEFT JOIN product on product.store_id = store.id
        GROUP BY store.id
        ORDER BY store.pos
    """)
    fun observeStoreSummaries(): Flow<List<StoreSummaryRow>>

    @Query("SELECT * FROM store WHERE name = :name")
    suspend fun findByName(name: String): StoreEntity?

    @Query("SELECT COALESCE(MAX(pos), 0) + 1 FROM store")
    suspend fun findNextPos(): Int

    @Upsert
    suspend fun upsert(store: StoreEntity)

    @Delete
    suspend fun delete(store: StoreEntity)
}
