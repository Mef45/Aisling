package io.github.mef45.aisling.model

data class Store(
    val id: String,
    val name: String,
    val color: StoreColor,
    val pos: Int,
    val deletedAt: Long?,
)
