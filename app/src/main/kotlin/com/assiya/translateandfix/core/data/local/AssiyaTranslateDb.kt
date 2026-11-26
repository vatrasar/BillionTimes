package com.assiya.translateandfix.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.assiya.translateandfix.core.data.local.dao.CustomWordDao
import com.assiya.translateandfix.core.data.local.entities.CustomWordEntity

@Database(
    entities = [CustomWordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AssiyaTranslateDb : RoomDatabase() {

    abstract fun customWordDao(): CustomWordDao
}
