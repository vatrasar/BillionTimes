package com.assiya.translateandfix.core.di

import android.content.Context
import androidx.room.Room
import com.assiya.translateandfix.core.config.AppConstants
import com.assiya.translateandfix.core.data.local.AssiyaTranslateDb
import com.assiya.translateandfix.core.data.local.dao.CustomWordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAssiyaDatabase(@ApplicationContext context: Context): AssiyaTranslateDb {
        return Room.databaseBuilder(
            context,
            AssiyaTranslateDb::class.java,
            AppConstants.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideCustomWordDao(database: AssiyaTranslateDb): CustomWordDao {
        return database.customWordDao()
    }
}
