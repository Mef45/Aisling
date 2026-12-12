package io.github.mef45.aisling.model

data class ProductTree(
    val unassigned: List<Product>,
    val stores: List<StoreNode>,
) {
    val isEmpty: Boolean get() = unassigned.isEmpty() && stores.isEmpty()
}

data class StoreNode(
    val store: Store,
    val aisles: List<AisleNode>,
    val unassigned: List<Product>,
) {
    private val all: List<Product> get() = aisles.flatMap { it.products } + unassigned
    val total: Int get() = all.size
}

data class AisleNode(
    val aisle: Aisle,
    val products: List<Product>,
) {
    val total: Int get() = products.size
}
