package io.github.mef45.aisling.data.local

import io.github.mef45.aisling.data.local.entity.AisleEntity
import io.github.mef45.aisling.data.local.entity.ProductEntity
import io.github.mef45.aisling.data.local.entity.StoreEntity
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.Store

fun StoreEntity.toExternal() = Store(id, name, color, pos)
fun Store.toEntity() = StoreEntity(id, name, color, pos)

fun AisleEntity.toExternal() = Aisle(id, storeId, name, pos)
fun Aisle.toEntity() = AisleEntity(id, storeId, name, pos)

fun ProductEntity.toExternal() = Product(id, storeId, aisleId, name, status, qty)
fun Product.toEntity() = ProductEntity(id, storeId, aisleId, name, status, qty)
