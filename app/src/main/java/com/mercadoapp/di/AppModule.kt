package com.mercadoapp.di

import android.content.Context
import androidx.room.Room
import com.mercadoapp.domain.repository.ShoppingRepository
import com.mercadoapp.data.repository.ShoppingRepositoryImpl
import com.mercadoapp.data.source.local.AppDatabase
import com.mercadoapp.data.source.local.ProductDao
import com.mercadoapp.data.source.local.ShoppingSessionDao
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3  // Nova migração para o campo 'name'
            )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideProductDao(appDatabase: AppDatabase): ProductDao {
        return appDatabase.productDao()
    }

    @Provides
    fun provideShoppingSessionDao(appDatabase: AppDatabase): ShoppingSessionDao {
        return appDatabase.shoppingSessionDao()
    }
}

/**
 * Módulo separado para "amarrar" interfaces às suas implementações.
 * A assinatura da função agora usa a interface do pacote DOMAIN, que é a correta.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindShoppingRepository(impl: ShoppingRepositoryImpl): ShoppingRepository
}