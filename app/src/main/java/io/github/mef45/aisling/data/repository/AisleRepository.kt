package io.github.mef45.aisling.data.repository

import io.github.mef45.aisling.data.local.dao.AisleDao
import io.github.mef45.aisling.data.local.entity.AisleEntity
import io.github.mef45.aisling.data.local.toEntity
import io.github.mef45.aisling.data.local.toExternal
import io.github.mef45.aisling.model.Aisle
import javax.inject.Inject
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

interface AisleRepository {
    fun getAislesStream(): Flow<List<Aisle>>
    fun getAislesStream(storeId: String): Flow<List<Aisle>>

    suspend fun findById(id: String): Aisle?

    suspend fun createAisle(name: String, storeId: String): String

    suspend fun updateAisle(aisle: Aisle)

    suspend fun deleteAisle(aisle: Aisle)
}

class DefaultAisleRepository @Inject constructor(private val aisleDao: AisleDao) : AisleRepository {
    override fun getAislesStream(): Flow<List<Aisle>> = aisleDao.observeAll().map { it.map(AisleEntity::toExternal) }

    override fun getAislesStream(storeId: String): Flow<List<Aisle>> =
        aisleDao.observeByStoreId(storeId).distinctUntilChanged()
            .map {
                it.map(AisleEntity::toExternal)
            }

    override suspend fun findById(id: String): Aisle? = aisleDao.findById(id)?.toExternal()

    override suspend fun createAisle(name: String, storeId: String): String {
        val trimmedName = name.trim()

        val aisle = aisleDao.findByName(trimmedName, storeId)
            ?.toExternal()
            ?.copy(deletedAt = null)
            ?: Aisle(
                id = Uuid.generateV7().toString(),
                name = trimmedName,
                storeId = storeId,
                pos = aisleDao.findNextPos(storeId),
                deletedAt = null,
            )

        aisleDao.upsert(aisle.toEntity())

        return aisle.id
    }

    override suspend fun updateAisle(aisle: Aisle) {
        val updated = aisleDao.update(aisle.toEntity())

        if (updated == 0) throw Exception("aisle (id ${aisle.id}) not found")
    }

    override suspend fun deleteAisle(aisle: Aisle) {
        aisleDao.delete(aisle.toEntity())
    }
}
