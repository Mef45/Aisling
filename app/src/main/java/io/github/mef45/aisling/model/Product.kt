package io.github.mef45.aisling.model

data class Product(
    val id: String,
    val storeId: String?,
    val aisleId: String?,
    val name: String,
    val status: ProductStatus,
    val qty: String,
    val deletedAt: Long?,
)
