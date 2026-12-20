package io.github.mef45.aisling.ui.preview

import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor

internal object PreviewData {
    private val S = Store(id = "", name = "", color = StoreColor.RED, pos = 0, deletedAt = null)
    private val A = Aisle(id = "", storeId = "", name = "", pos = 0, deletedAt = null)
    private val P = Product(id = "", storeId = null, aisleId = null, name = "", status = ProductStatus.ACTIVE, qty = "", deletedAt = null)

    private val tree: List<Pair<Store?, List<Pair<Aisle?, List<Product>>>>> = listOf(
        null to listOf(
            null to listOf(
                P.copy(name = "Product 1"),
                P.copy(name = "Product 2", qty = "500 g"),
                P.copy(name = "Product 3", status = ProductStatus.IN_CART),
                P.copy(name = "Product 4", status = ProductStatus.IN_CART, qty = "2"),
                P.copy(name = "Product 5", status = ProductStatus.ARCHIVED),
            ),
        ),

        S.copy(name = "Store 1", color = StoreColor.RED, pos = 3) to listOf(
            A.copy(name = "Aisle 1", pos = 2) to listOf(
                P.copy(name = "Product 1"),
                P.copy(name = "Product 2", qty = "1.5 kg"),
                P.copy(name = "Product 3", status = ProductStatus.IN_CART),
                P.copy(name = "Product 4", status = ProductStatus.ARCHIVED),
            ),

            A.copy(name = "Aisle 2", pos = 1) to listOf(P.copy(name = "Product 5"), P.copy(name = "Product 6")),

            A.copy(name = "Aisle 3", pos = 4) to listOf(P.copy(name = "Product 7", status = ProductStatus.IN_CART)),

            A.copy(name = "Aisle 4", pos = 5) to listOf(P.copy(name = "Product 8", status = ProductStatus.ARCHIVED)),

            A.copy(name = "Aisle 5", pos = 3) to emptyList(),

            null to listOf(
                P.copy(name = "Product 9", qty = "10"),
                P.copy(name = "Product 10", status = ProductStatus.IN_CART),
                P.copy(name = "Product 11", status = ProductStatus.ARCHIVED),
            ),
        ),

        S.copy(name = "Store 2", color = StoreColor.BLUE, pos = 1) to listOf(
            null to listOf(
                P.copy(name = "Product 1"),
                P.copy(name = "Product 2", status = ProductStatus.IN_CART),
                P.copy(name = "Product 3", status = ProductStatus.ARCHIVED),
            ),
        ),

        S.copy(name = "Store 3", color = StoreColor.MAGENTA, pos = 2) to listOf(
            A.copy(name = "Aisle 1", pos = 1) to emptyList(),
            A.copy(name = "Aisle 2", pos = 2) to emptyList(),
        ),

        S.copy(name = "Store 4", color = StoreColor.TEAL, pos = 4) to emptyList(),

        S.copy(name = "Store 5", color = StoreColor.YELLOW, pos = 5) to listOf(
            A.copy(name = "Aisle 1", pos = 1) to listOf(P.copy(name = "Product 1")),
            null to listOf(P.copy(name = "Product 2")),
        ),

        S.copy(name = "Store 6", color = StoreColor.GREEN, pos = 6) to listOf(
            A.copy(name = "Aisle 1", pos = 1) to listOf(P.copy(name = "Product 1", status = ProductStatus.IN_CART)),
            null to listOf(P.copy(name = "Product 2", status = ProductStatus.IN_CART)),
        ),

        S.copy(name = "Store 7", color = StoreColor.GREEN, pos = 7) to listOf(
            A.copy(name = "Aisle 1", pos = 1) to listOf(P.copy(name = "Product 1", status = ProductStatus.ARCHIVED)),
            null to listOf(P.copy(name = "Product 2", status = ProductStatus.ARCHIVED)),
        ),
    )

    val stores = mutableListOf<Store>()
    val aisles = mutableListOf<Aisle>()
    val products = mutableListOf<Product>()

    init {
        for ([store, storeAisles] in tree) {
            val storeId = store?.let { "s:${stores.size}" }

            store?.let { stores += it.copy(id = storeId!!) }

            for ([aisle, aisleProducts] in storeAisles) {

                val aisleId = aisle?.let { "a:${aisles.size}" }
                aisle?.let { aisles += it.copy(id = aisleId!!, storeId = storeId!!) }

                aisleProducts.forEach { products += it.copy(id = "p:${products.size}", storeId = storeId, aisleId = aisleId) }
            }
        }
    }
}
