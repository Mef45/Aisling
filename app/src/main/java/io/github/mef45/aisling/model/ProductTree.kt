package io.github.mef45.aisling.model

sealed interface ListItem {
    val id: String

    data class StoreHeader(
        override val id: String,
        val color: StoreColor?,
        val name: String?,
        val done: Int,
        val total: Int,
        val expanded: Boolean,
    ) : ListItem

    data class AisleHeader(
        override val id: String,
        val pos: Int?,
        val name: String?,
        val done: Int,
        val total: Int,
        val expanded: Boolean,
    ) : ListItem

    data class CartHeader(
        override val id: String,
        val done: Int,
        val expanded: Boolean,
    ) : ListItem

    data class ProductRow(
        override val id: String,
        val product: Product,
        val checked: Boolean,
    ) : ListItem
}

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

fun ProductTree.toListItems(
    collapsedSectionIds: Set<String>,
    split: Boolean = false,
    isChecked: (Product) -> Boolean = { it.isInCart },
) = buildList {
    for (storeNode in stores) {
        val storeId = storeNode.store?.id ?: "no_store"

        val storeExpanded = storeId !in collapsedSectionIds

        add(
            ListItem.StoreHeader(
                id = storeId,
                color = storeNode.store?.color,
                name = storeNode.store?.name,
                done = storeNode.done,
                total = storeNode.total,
                expanded = storeExpanded,
            ),
        )

        if (!storeExpanded) continue

        for (aisleNode in storeNode.aisles) {
            val aisleId = aisleNode.aisle?.id ?: "$storeId:no_aisle"

            val aisleExpanded = aisleId !in collapsedSectionIds

            val products = if (split) aisleNode.active else aisleNode.products

            if (products.isEmpty()) continue

            if (storeNode.store != null) {
                add(
                    ListItem.AisleHeader(
                        id = aisleId,
                        pos = aisleNode.aisle?.pos,
                        name = aisleNode.aisle?.name,
                        done = aisleNode.done,
                        total = aisleNode.total,
                        expanded = aisleExpanded,
                    ),
                )
            }

            if (!aisleExpanded) continue

            products.forEach { product ->
                add(
                    ListItem.ProductRow(
                        id = product.id,
                        product = product,
                        checked = isChecked(product),
                    ),
                )
            }
        }

        if (split && storeNode.cart.isNotEmpty()) {
            val cartId = "$storeId:cart"

            val cartExpanded = cartId !in collapsedSectionIds

            add(ListItem.CartHeader(id = cartId, done = storeNode.done, expanded = cartExpanded))

            if (!cartExpanded) continue

            storeNode.cart.forEach { product ->
                add(
                    ListItem.ProductRow(
                        id = product.id,
                        product = product,
                        checked = product.isInCart,
                    ),
                )
            }
        }
    }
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
