package io.github.mef45.aisling.model

data class ProductTree(
    val unassigned: List<Product>,
    val stores: List<StoreNode>,
) {
    val isEmpty: Boolean get() = unassigned.isEmpty() && stores.isEmpty()
    val cart: List<Product> = unassigned.filter { it.status == ProductStatus.IN_CART }
}

data class StoreNode(
    val store: Store,
    val aisles: List<AisleNode>,
    val unassigned: List<Product>,
) {
    val total: Int = aisles.sumOf { it.total } + unassigned.size
    val left: Int =
        aisles.sumOf { it.left } + unassigned.count { it.status == ProductStatus.ACTIVE }
    val cart: List<Product> =
        (aisles.flatMap { it.products } + unassigned).filter { it.status == ProductStatus.IN_CART }
}

data class AisleNode(
    val aisle: Aisle,
    val products: List<Product>,
) {
    val total: Int = products.size
    val left: Int = products.count { it.status == ProductStatus.ACTIVE }
}

fun buildProductTree(
    stores: List<Store>,
    aisles: List<Aisle>,
    products: List<Product>,
): ProductTree {
    val productsByStore = products.groupBy { it.storeId }
    val aislesByStore = aisles.groupBy { it.storeId }

    val storeNodes = buildList {
        for (store in stores.sortedBy { it.pos }) {
            val storeProducts = productsByStore[store.id] ?: continue
            val aisleProducts = storeProducts.groupBy { it.aisleId }

            val aisles = aislesByStore[store.id].orEmpty()

            add(
                StoreNode(
                    store = store,
                    aisles = buildList {
                        for (aisle in aisles.sortedBy { it.pos }) {
                            val products = aisleProducts[aisle.id] ?: continue

                            add(
                                AisleNode(
                                    aisle = aisle,
                                    products = products
                                )
                            )
                        }
                    },
                    unassigned = aisleProducts[null].orEmpty()
                )
            )
        }
    }

    return ProductTree(
        unassigned = productsByStore[null].orEmpty(),
        stores = storeNodes,
    )
}
