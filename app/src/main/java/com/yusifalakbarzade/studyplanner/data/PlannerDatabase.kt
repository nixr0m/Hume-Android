package com.yusifalakbarzade.studyplanner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.yusifalakbarzade.studyplanner.model.PlannerCategory
import com.yusifalakbarzade.studyplanner.model.PlannerItem

class PlannerTypeConverters {
    @TypeConverter
    fun fromCategory(category: PlannerCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): PlannerCategory =
        PlannerCategory.entries.firstOrNull { it.name == value } ?: PlannerCategory.STUDY
}

@Database(
    entities = [PlannerItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PlannerTypeConverters::class)
abstract class PlannerDatabase : RoomDatabase() {

    abstract fun plannerDao(): PlannerDao

    companion object {
        private const val DATABASE_NAME = "study_planner.db"

        @Volatile
        private var instance: PlannerDatabase? = null

        fun getInstance(context: Context): PlannerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlannerDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
    }
}
