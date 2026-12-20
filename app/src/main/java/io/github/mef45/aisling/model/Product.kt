package io.github.mef45.aisling.model

data class Product(
    val id: String,
    val storeId: String?,
    val aisleId: String?,
    val name: String,
    val status: ProductStatus,
    val qty: String,
    val deletedAt: Long?,
) {
    val isInCart: Boolean get() = status == ProductStatus.IN_CART
}

val List<Product>.left: Int get() = count { !it.isInCart }
val List<Product>.done: Int get() = count { it.isInCart }
