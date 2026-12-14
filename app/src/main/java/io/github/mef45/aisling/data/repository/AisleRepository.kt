package io.github.mef45.aisling.data.repository

import io.github.mef45.aisling.data.local.dao.AisleDao
import io.github.mef45.aisling.data.local.entity.AisleEntity
import io.github.mef45.aisling.data.local.toEntity
import io.github.mef45.aisling.data.local.toExternal
import io.github.mef45.aisling.model.Aisle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.uuid.Uuid

interface AisleRepository {
    fun getAislesStream(): Flow<List<Aisle>>
    fun getAislesStream(storeId: String): Flow<List<Aisle>>

    suspend fun createAisle(name: String, storeId: String): String

    suspend fun updateAisle(aisle: Aisle): String

    suspend fun deleteAisle(aisle: Aisle)
}

class DefaultAisleRepository @Inject constructor(
    private val aisleDao: AisleDao,
) : AisleRepository {
    override fun getAislesStream(): Flow<List<Aisle>> {
        return aisleDao.observeAll().map { it.map(AisleEntity::toExternal) }
    }

    override fun getAislesStream(storeId: String): Flow<List<Aisle>> {
        return aisleDao.observeByStoreId(storeId = storeId).map { it.map(AisleEntity::toExternal) }
    }

    override suspend fun createAisle(name: String, storeId: String): String {
        val trimmedName = name.trim()

        val aisle = aisleDao.findByName(trimmedName, storeId)
            ?.toExternal()
            ?: Aisle(
                id = Uuid.generateV7().toString(),
                name = trimmedName,
                storeId = storeId,
                pos = aisleDao.findNextPos(storeId)
            )

        aisleDao.upsert(aisle.toEntity())

        return aisle.id
    }

    override suspend fun updateAisle(aisle: Aisle): String {
        aisleDao.upsert(aisle.toEntity())

        return aisle.id
    }

    override suspend fun deleteAisle(aisle: Aisle) {
        aisleDao.delete(aisle.toEntity())
    }
}
