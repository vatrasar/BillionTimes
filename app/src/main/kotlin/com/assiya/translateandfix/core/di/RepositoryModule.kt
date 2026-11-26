package com.assiya.translateandfix.core.di

import com.assiya.translateandfix.core.data.repository.CustomDictionaryRepositoryImpl
import com.assiya.translateandfix.core.data.repository.SettingsRepositoryImpl
import com.assiya.translateandfix.core.data.repository.SpellCheckRepositoryImpl
import com.assiya.translateandfix.core.data.repository.TranslationRepositoryImpl
import com.assiya.translateandfix.core.domain.repository.CustomDictionaryRepository
import com.assiya.translateandfix.core.domain.repository.SettingsRepository
import com.assiya.translateandfix.core.domain.repository.SpellCheckRepository
import com.assiya.translateandfix.core.domain.repository.TranslationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSpellCheckRepository(impl: SpellCheckRepositoryImpl): SpellCheckRepository

    @Binds
    @Singleton
    abstract fun bindTranslationRepository(impl: TranslationRepositoryImpl): TranslationRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindCustomDictionaryRepository(
        impl: CustomDictionaryRepositoryImpl
    ): CustomDictionaryRepository
}
