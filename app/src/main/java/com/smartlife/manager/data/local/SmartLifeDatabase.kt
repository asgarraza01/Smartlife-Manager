// ============================================================
// ROOM DATABASE
// Location: data/local/SmartLifeDatabase.kt
// Single source of truth for all local data.
// ============================================================
package com.smartlife.manager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smartlife.manager.data.local.dao.HabitDao
import com.smartlife.manager.data.local.dao.NoteDao
import com.smartlife.manager.data.local.dao.TaskDao
import com.smartlife.manager.data.local.entity.Converters
import com.smartlife.manager.data.local.entity.HabitEntity
import com.smartlife.manager.data.local.entity.NoteEntity
import com.smartlife.manager.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, HabitEntity::class, NoteEntity::class],
    version = 1,
    exportSchema = true   // exports schema to /schemas for version tracking
)
@TypeConverters(Converters::class)
abstract class SmartLifeDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao
    abstract fun noteDao(): NoteDao

    companion object {
        const val DATABASE_NAME = "smart_life_db"
    }
}
