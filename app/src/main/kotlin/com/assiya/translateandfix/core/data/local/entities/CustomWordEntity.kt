package com.assiya.translateandfix.core.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "custom_words",
    indices = [Index(value = ["normalizedWord", "languageCode"], unique = true)]
)
data class CustomWordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val displayWord: String,
    val normalizedWord: String,
    val languageCode: String
)
