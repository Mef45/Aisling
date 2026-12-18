package io.github.mef45.aisling.ui.preview

import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor

internal object PreviewData {
    val stores = listOf(
        // aisles + products w/ no aisles
        Store(id = "s:1", name = "Store 1", color = StoreColor.RED, pos = 3, deletedAt = null),
        // no aisles
        Store(id = "s:2", name = "Store 2", color = StoreColor.BLUE, pos = 1, deletedAt = null),
        // no products
        Store(id = "s:3", name = "Store 3 with a very long name that should not fit on a single line", color = StoreColor.MAGENTA, pos = 2, deletedAt = null),
        // empty
        Store(id = "s:4", name = "Store 4", color = StoreColor.TEAL, pos = 4, deletedAt = null),
    )

    val aisles = listOf(
        Aisle(id = "s:1.a:1", storeId = "s:1", name = "Aisle 1", pos = 2, deletedAt = null),
        Aisle(id = "s:1.a:2", storeId = "s:1", name = "Aisle 2 with a very long name that should not fit on a single line", pos = 1, deletedAt = null),
        Aisle(id = "s:1.a:3", storeId = "s:1", name = "Aisle 3", pos = 3, deletedAt = null),
        Aisle(id = "s:3.a:1", storeId = "s:3", name = "Aisle 4", pos = 1, deletedAt = null),
        Aisle(id = "s:3.a:2", storeId = "s:3", name = "Aisle 5", pos = 2, deletedAt = null),
    )

    val products = listOf(
        Product(id = "s:-.a:-.p:1", storeId = null, aisleId = null, name = "Product 1", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
        Product(id = "s:-.a:-.p:2", storeId = null, aisleId = null, name = "Product 2", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
        Product(id = "s:-.a:-.p:3", storeId = null, aisleId = null, name = "Product 3 with a very long name that should not fit on a single line", status = ProductStatus.ACTIVE, qty = "500g", deletedAt = null),
        Product(id = "s:1.a:1.p:1", storeId = "s:1", aisleId = "s:1.a:1", name = "Product 4", status = ProductStatus.ACTIVE, qty = "1.5 kg", deletedAt = null),
        Product(id = "s:1.a:1.p:2", storeId = "s:1", aisleId = "s:1.a:1", name = "Product 5", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
        Product(id = "s:1.a:2.p:1", storeId = "s:1", aisleId = "s:1.a:2", name = "Product 6", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
        Product(id = "s:1.a:-.p:1", storeId = "s:1", aisleId = null, name = "Product 7", status = ProductStatus.ACTIVE, qty = "10", deletedAt = null),
        Product(id = "s:2.a:-.p:1", storeId = "s:1", aisleId = null, name = "Product 8", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
        Product(id = "s:2.a:-.p:2", storeId = "s:1", aisleId = null, name = "Product 9", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
        Product(id = "s:3.a:1.p:1", storeId = "s:1", aisleId = "s:3.a:1", name = "Product 10", status = ProductStatus.ACTIVE, qty = "", deletedAt = null),
    )
}
