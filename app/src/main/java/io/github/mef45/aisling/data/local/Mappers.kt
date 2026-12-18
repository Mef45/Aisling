package io.github.mef45.aisling.data.local

import io.github.mef45.aisling.data.local.dao.StoreSummaryRow
import io.github.mef45.aisling.data.local.dao.TotalsRow
import io.github.mef45.aisling.data.local.entity.AisleEntity
import io.github.mef45.aisling.data.local.entity.ProductEntity
import io.github.mef45.aisling.data.local.entity.StoreEntity
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreSummary
import io.github.mef45.aisling.model.Totals

fun StoreEntity.toExternal() = Store(id, name, color, pos, deletedAt)
fun Store.toEntity() = StoreEntity(id, name, color, pos, deletedAt)

fun AisleEntity.toExternal() = Aisle(id, storeId, name, pos, deletedAt)
fun Aisle.toEntity() = AisleEntity(id, storeId, name, pos, deletedAt)

fun ProductEntity.toExternal() = Product(id, storeId, aisleId, name, status, qty, deletedAt)
fun Product.toEntity() = ProductEntity(id, storeId, aisleId, name, status, qty, deletedAt)

fun StoreSummaryRow.toExternal() = StoreSummary(store.toExternal(), aisleCount, productCount)

fun TotalsRow.toExternal() = Totals(storeCount, productCount)
