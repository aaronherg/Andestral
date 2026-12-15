package com.gooservis.andestral.data.local.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.gooservis.andestral.data.local.dao.*
import com.gooservis.andestral.data.local.entities.*
import com.gooservis.andestral.shared.DateConverters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val DATABASE_NAME = "app.db"

@Database(
    entities = [
        DefaultLocalEntity::class
    ],
    version = 1,
    exportSchema = false
)
@ConstructedBy(AppDatabaseConstructor::class)
@TypeConverters(DateConverters::class)
abstract class AndestralDB : RoomDatabase() {
    abstract fun getDefaultLocalDao(): DefaultLocalDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AndestralDB> { override fun initialize(): AndestralDB }

fun getRoomDatabase(builder:RoomDatabase.Builder<AndestralDB>):AndestralDB=builder.fallbackToDestructiveMigration(dropAllTables = false).setDriver(BundledSQLiteDriver()).setQueryCoroutineContext(Dispatchers.IO).build()
