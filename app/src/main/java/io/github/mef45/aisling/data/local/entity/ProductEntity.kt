package io.github.mef45.aisling.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import io.github.mef45.aisling.model.ProductStatus

@Entity(
    tableName = "product",
    foreignKeys = [
        ForeignKey(
            entity = StoreEntity::class,
            parentColumns = ["id"],
            childColumns = ["store_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = AisleEntity::class,
            parentColumns = ["id"],
            childColumns = ["aisle_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("store_id"), Index("aisle_id"), Index("status"), Index("name", unique = true)],
)
data class ProductEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "store_id") val storeId: String?,
    @ColumnInfo(name = "aisle_id") val aisleId: String?,
    val name: String,
    val status: ProductStatus,
    val qty: String,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)
