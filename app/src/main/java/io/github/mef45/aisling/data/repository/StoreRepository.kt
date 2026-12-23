package io.github.mef45.aisling.data.repository

import io.github.mef45.aisling.data.local.dao.StoreDao
import io.github.mef45.aisling.data.local.dao.TotalsRow
import io.github.mef45.aisling.data.local.entity.StoreEntity
import io.github.mef45.aisling.data.local.toEntity
import io.github.mef45.aisling.data.local.toExternal
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.StoreSummary
import io.github.mef45.aisling.model.Totals
import javax.inject.Inject
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

interface StoreRepository {
    fun getStoresStream(): Flow<List<Store>>

    fun getStoreStream(id: String): Flow<Store?>

    fun getStoreSummariesStream(): Flow<List<StoreSummary>>

    fun getStoreSummaryStream(id: String): Flow<StoreSummary?>

    fun getTotals(): Flow<Totals?>

    suspend fun findById(id: String): Store?

    suspend fun create(name: String, color: StoreColor): String

    suspend fun update(store: Store)

    suspend fun rename(id: String, name: String)

    suspend fun setColor(id: String, color: StoreColor)

    suspend fun delete(ids: Set<String>)

    suspend fun restore(ids: Set<String>)

    suspend fun purge(ids: Set<String>)
}

class DefaultStoreRepository @Inject constructor(private val storeDao: StoreDao) : StoreRepository {
    override fun getStoresStream(): Flow<List<Store>> = storeDao.observeAll().map { it.map(StoreEntity::toExternal) }

    override fun getStoreStream(id: String): Flow<Store?> =
        storeDao.observeById(id).distinctUntilChanged().map { it?.toExternal() }

    override fun getStoreSummariesStream(): Flow<List<StoreSummary>> =
        storeDao.observeStoreSummaries().distinctUntilChanged().map { rows -> rows.map { it.toExternal() } }

    override fun getStoreSummaryStream(id: String): Flow<StoreSummary?> =
        storeDao.observeStoreSummary(id).distinctUntilChanged().map { row -> row?.toExternal() }

    override fun getTotals(): Flow<Totals> = storeDao.observeTotals().distinctUntilChanged().map(TotalsRow::toExternal)

    override suspend fun findById(id: String): Store? = storeDao.findById(id)?.toExternal()

    override suspend fun create(name: String, color: StoreColor): String {
        val trimmedName = name.trim()

        val store = storeDao
            .findByName(trimmedName)
            ?.toExternal()
            ?.copy(deletedAt = null)
            ?: Store(
                id = Uuid.generateV7().toString(),
                name = trimmedName,
                color = color,
                pos = storeDao.findNextPos(),
                deletedAt = null,
            )

        storeDao.upsert(store.toEntity())

        return store.id
    }

    override suspend fun update(store: Store) {
        val updated = storeDao.update(store.toEntity())

        if (updated == 0) throw Exception("store (id ${store.id}) not found")
    }

    override suspend fun rename(id: String, name: String) = storeDao.rename(id, name)

    override suspend fun setColor(id: String, color: StoreColor) = storeDao.setColor(id, color)

    override suspend fun delete(ids: Set<String>) = storeDao.delete(ids)

    override suspend fun restore(ids: Set<String>) = storeDao.restore(ids)

    override suspend fun purge(ids: Set<String>) = storeDao.purge(ids)
}
