package io.github.mef45.aisling.data.local

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import io.github.mef45.aisling.data.local.dao.AisleDao
import io.github.mef45.aisling.data.local.dao.ProductDao
import io.github.mef45.aisling.data.local.dao.StoreDao
import io.github.mef45.aisling.data.local.entity.AisleEntity
import io.github.mef45.aisling.data.local.entity.ProductEntity
import io.github.mef45.aisling.data.local.entity.StoreEntity

@Database(
    entities = [StoreEntity::class, AisleEntity::class, ProductEntity::class],
    version = 2,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
    ],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storeDao(): StoreDao
    abstract fun aisleDao(): AisleDao
    abstract fun productDao(): ProductDao
}
