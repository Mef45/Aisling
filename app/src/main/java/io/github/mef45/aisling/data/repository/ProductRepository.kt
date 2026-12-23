package io.github.mef45.aisling.data.repository

import io.github.mef45.aisling.data.local.dao.ProductDao
import io.github.mef45.aisling.data.local.entity.ProductEntity
import io.github.mef45.aisling.data.local.toEntity
import io.github.mef45.aisling.data.local.toExternal
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import javax.inject.Inject
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ProductRepository {
    fun getProductsStream(): Flow<List<Product>>

    fun getArchivedProductsStream(): Flow<List<Product>>

    suspend fun findById(id: String): Product?

    suspend fun createProduct(name: String): String

    suspend fun updateProduct(product: Product)

    suspend fun updateStatus(ids: Set<String>, status: ProductStatus): Int

    suspend fun replaceStatus(from: ProductStatus, to: ProductStatus)

    suspend fun delete(ids: Set<String>)

    suspend fun restore(ids: Set<String>)

    suspend fun purge(ids: Set<String>)
}

class DefaultProductRepository @Inject constructor(private val productDao: ProductDao) : ProductRepository {
    override fun getProductsStream(): Flow<List<Product>> = productDao.observeAll().map {
        it.map(ProductEntity::toExternal)
    }

    override fun getArchivedProductsStream(): Flow<List<Product>> = productDao.observeArchived().map {
        it.map(ProductEntity::toExternal)
    }

    override suspend fun findById(id: String): Product? = productDao.findById(id)?.toExternal()

    override suspend fun createProduct(name: String): String {
        val trimmedName = name.trim()

        val product = productDao.findByName(trimmedName)
            ?.toExternal()
            ?.copy(status = ProductStatus.ACTIVE, deletedAt = null)
            ?: Product(
                id = Uuid.generateV7().toString(),
                name = trimmedName,
                storeId = null,
                aisleId = null,
                status = ProductStatus.ACTIVE,
                qty = "",
                deletedAt = null,
            )

        productDao.upsert(product.toEntity())

        return product.id
    }

    override suspend fun updateProduct(product: Product) {
        val updated = productDao.update(product.toEntity())

        if (updated == 0) throw NoSuchElementException("product (id ${product.id}) not found")
    }

    override suspend fun updateStatus(ids: Set<String>, status: ProductStatus) = productDao.updateStatus(ids, status)

    override suspend fun replaceStatus(from: ProductStatus, to: ProductStatus) = productDao.replaceStatus(from, to)

    override suspend fun delete(ids: Set<String>) = productDao.delete(ids)

    override suspend fun restore(ids: Set<String>) = productDao.restore(ids)

    override suspend fun purge(ids: Set<String>) = productDao.purge(ids)
}
