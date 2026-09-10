package com.atlas.academic.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SubjectEntity::class, TaskEntity::class, QuickReminderEntity::class], version = 2)
@TypeConverters(AtlasConverters::class)
abstract class AtlasDatabase : RoomDatabase() {
    abstract fun dao(): AtlasDao
    companion object {
        @Volatile private var instance: AtlasDatabase? = null
        fun get(context: Context): AtlasDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AtlasDatabase::class.java, "atlas.db")
                .addMigrations(MIGRATION_1_2)
                .build().also { instance = it }
        }
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE tasks ADD COLUMN reminderTime TEXT NOT NULL DEFAULT '09:00'")
            }
        }
    }
}
