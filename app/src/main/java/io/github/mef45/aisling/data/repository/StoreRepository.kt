package io.github.mef45.aisling.data.repository

import io.github.mef45.aisling.data.local.dao.StoreDao
import io.github.mef45.aisling.data.local.entity.StoreEntity
import io.github.mef45.aisling.data.local.toEntity
import io.github.mef45.aisling.data.local.toExternal
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.uuid.Uuid

interface StoreRepository {
    fun getStoresStream(): Flow<List<Store>>

    suspend fun createStore(name: String, color: StoreColor): String
}

class DefaultStoreRepository @Inject constructor(
    private val storeDao: StoreDao,
) : StoreRepository {
    override fun getStoresStream(): Flow<List<Store>> {
        return storeDao.observeAll().map { it.map(StoreEntity::toExternal) }
    }

    override suspend fun createStore(name: String, color: StoreColor): String {
        val trimmedName = name.trim()

        val store = storeDao
            .findByName(trimmedName)
            ?.toExternal()
            ?: Store(
                id = Uuid.generateV7().toString(),
                name = trimmedName,
                color = color,
                pos = storeDao.findNextPos(),
            )

        storeDao.upsert(store.toEntity())

        return store.id
    }
}
