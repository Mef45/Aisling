package io.github.mef45.aisling.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "aisle",
    foreignKeys = [
        ForeignKey(
            entity = StoreEntity::class,
            parentColumns = ["id"],
            childColumns = ["store_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("store_id")],
)
data class AisleEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "store_id") val storeId: String,
    val name: String,
    val pos: Int,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)
