package com.assiya.translateandfix.core.di

import com.assiya.translateandfix.core.data.spellcheck.WordTokenizer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SpellCheckModule {

    @Provides
    @Singleton
    fun provideWordTokenizer(): WordTokenizer = WordTokenizer()
}
