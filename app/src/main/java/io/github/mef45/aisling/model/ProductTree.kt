package io.github.mef45.aisling.model

data class ProductTree(val stores: List<StoreNode>) {
    val isEmpty: Boolean get() = stores.isEmpty()
}

data class StoreNode(
    val store: Store?,
    val aisles: List<AisleNode>,
) {
    val total: Int = aisles.sumOf { it.total }
    val left: Int = aisles.sumOf { it.left }
    val done: Int = aisles.sumOf { it.done }

    val cart: List<Product> = aisles.flatMap { it.products }.filter { it.isInCart }
}

data class AisleNode(
    val aisle: Aisle?,
    val products: List<Product>,
) {
    val total: Int = products.size
    val left: Int = products.left
    val done: Int = products.done

    val active: List<Product> = products.filter { !it.isInCart }
}

fun buildProductTree(
    stores: List<Store>,
    aisles: List<Aisle>,
    products: List<Product>,
): ProductTree {
    val productsByStore = products.groupBy { it.storeId }
    val aislesByStore = aisles.groupBy { it.storeId }

    val storeNodes = buildList {
        productsByStore[null]?.let {
            add(
                StoreNode(
                    store = null,
                    aisles = listOf(AisleNode(aisle = null, products = it)),
                ),
            )
        }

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

                            add(AisleNode(aisle = aisle, products = products))
                        }

                        aisleProducts[null]?.let { add(AisleNode(aisle = null, products = it)) }
                    },
                ),
            )
        }
    }

    return ProductTree(stores = storeNodes)
}
