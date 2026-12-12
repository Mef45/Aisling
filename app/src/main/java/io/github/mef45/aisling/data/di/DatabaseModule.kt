package io.github.mef45.aisling.data.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.mef45.aisling.data.local.AppDatabase
import io.github.mef45.aisling.data.local.dao.AisleDao
import io.github.mef45.aisling.data.local.dao.ProductDao
import io.github.mef45.aisling.data.local.dao.StoreDao
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.DefaultAisleRepository
import io.github.mef45.aisling.data.repository.DefaultProductRepository
import io.github.mef45.aisling.data.repository.DefaultSettingsRepository
import io.github.mef45.aisling.data.repository.DefaultStoreRepository
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.SettingsRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Singleton
    @Binds
    abstract fun bindStoreRepository(repository: DefaultStoreRepository): StoreRepository

    @Singleton
    @Binds
    abstract fun bindAisleRepository(repository: DefaultAisleRepository): AisleRepository

    @Singleton
    @Binds
    abstract fun bindProductRepository(repository: DefaultProductRepository): ProductRepository

    @Singleton
    @Binds
    abstract fun bindSettingsRepository(repository: DefaultSettingsRepository): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    fun provideStoreDao(database: AppDatabase): StoreDao = database.storeDao()

    @Provides
    fun provideAisleDao(database: AppDatabase): AisleDao = database.aisleDao()

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao = database.productDao()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "aisling_db"
        )
            .setDriver(AndroidSQLiteDriver())
            .build()
    }
}
