package com.assiya.translateandfix.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.assiya.translateandfix.core.data.local.entities.CustomWordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomWordDao {

    @Query("SELECT * FROM custom_words ORDER BY id DESC")
    fun observeAllWords(): Flow<List<CustomWordEntity>>

    @Query("SELECT normalizedWord FROM custom_words WHERE languageCode = :languageCode")
    suspend fun getNormalizedWordsForLanguage(languageCode: String): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWord(entity: CustomWordEntity)

    @Delete
    suspend fun deleteWord(entity: CustomWordEntity)
}
