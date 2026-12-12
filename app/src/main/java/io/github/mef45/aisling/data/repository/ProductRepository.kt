package io.github.mef45.aisling.data.repository

import io.github.mef45.aisling.data.local.dao.ProductDao
import io.github.mef45.aisling.data.local.entity.ProductEntity
import io.github.mef45.aisling.data.local.toEntity
import io.github.mef45.aisling.data.local.toExternal
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.uuid.Uuid

interface ProductRepository {
    fun getProductsStream(): Flow<List<Product>>

    suspend fun findById(id: String): Product?

    suspend fun createProduct(name: String): String
}

class DefaultProductRepository @Inject constructor(
    private val productDao: ProductDao,
) : ProductRepository {
    override fun getProductsStream(): Flow<List<Product>> {
        return productDao.observeAll().map { it.map(ProductEntity::toExternal) }
    }

    override suspend fun findById(id: String): Product? {
        return productDao.findById(id)?.toExternal()
    }

    override suspend fun createProduct(name: String): String {
        val trimmedName = name.trim()

        val product =
            productDao.findByName(trimmedName)
                ?.toExternal()
                ?.copy(status = ProductStatus.ACTIVE)
                ?: Product(
                    id = Uuid.generateV7().toString(),
                    name = trimmedName,
                    storeId = null,
                    aisleId = null,
                    status = ProductStatus.ACTIVE,
                    qty = ""
                )

        productDao.upsert(product.toEntity())

        return product.id
    }
}
