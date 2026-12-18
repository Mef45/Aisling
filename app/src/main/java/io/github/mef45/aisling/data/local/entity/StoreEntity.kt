package io.github.mef45.aisling.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import io.github.mef45.aisling.model.StoreColor

@Entity(tableName = "store")
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val color: StoreColor,
    val pos: Int,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)
