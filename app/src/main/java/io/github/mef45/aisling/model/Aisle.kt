package io.github.mef45.aisling.model

data class Aisle(
    val id: String,
    val storeId: String,
    val name: String,
    val pos: Int,
    val deletedAt: Long?,
)
