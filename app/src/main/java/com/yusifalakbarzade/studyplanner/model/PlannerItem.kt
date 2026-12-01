package com.yusifalakbarzade.studyplanner.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlannerCategory(val label: String) {
    STUDY("Study"),
    HABIT("Habit"),
    MISSION("Mission"),
}

enum class CategoryFilter(val label: String) {
    ALL("All"),
    STUDY("Study"),
    HABIT("Habit"),
    MISSION("Mission"),
}

@Immutable
@Entity(tableName = "planner_items")
data class PlannerItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val note: String = "",
    val category: PlannerCategory,
    val isCompleted: Boolean = false,
)

@Immutable
data class PlannerProgressStats(
    val totalCount: Int,
    val completedCount: Int,
    val studyTotal: Int,
    val studyCompleted: Int,
    val habitTotal: Int,
    val habitCompleted: Int,
    val missionTotal: Int,
    val missionCompleted: Int,
) {
    val progress: Float
        get() = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    fun countFor(filter: CategoryFilter): Int = when (filter) {
        CategoryFilter.ALL -> totalCount
        CategoryFilter.STUDY -> studyTotal
        CategoryFilter.HABIT -> habitTotal
        CategoryFilter.MISSION -> missionTotal
    }
}

fun samplePlannerItems(): List<PlannerItem> = listOf(
    PlannerItem(
        id = 1L,
        title = "Review Linear Algebra notes",
        note = "Eigenvalues and eigenvectors (Ch. 5)",
        category = PlannerCategory.STUDY,
        isCompleted = true,
    ),
    PlannerItem(
        id = 2L,
        title = "30 min deep focus session",
        note = "Keep phone on Do Not Disturb",
        category = PlannerCategory.HABIT,
        isCompleted = false,
    ),
    PlannerItem(
        id = 3L,
        title = "Ship Hume v1.0 release",
        note = "Finalize icons, polish, and QA checklist",
        category = PlannerCategory.MISSION,
        isCompleted = false,
    ),
)

fun computeProgressStats(items: List<PlannerItem>): PlannerProgressStats {
    var completed = 0
    var studyTotal = 0
    var studyCompleted = 0
    var habitTotal = 0
    var habitCompleted = 0
    var missionTotal = 0
    var missionCompleted = 0

    items.forEach { item ->
        if (item.isCompleted) completed++
        when (item.category) {
            PlannerCategory.STUDY -> {
                studyTotal++
                if (item.isCompleted) studyCompleted++
            }

            PlannerCategory.HABIT -> {
                habitTotal++
                if (item.isCompleted) habitCompleted++
            }

            PlannerCategory.MISSION -> {
                missionTotal++
                if (item.isCompleted) missionCompleted++
            }
        }
    }

    return PlannerProgressStats(
        totalCount = items.size,
        completedCount = completed,
        studyTotal = studyTotal,
        studyCompleted = studyCompleted,
        habitTotal = habitTotal,
        habitCompleted = habitCompleted,
        missionTotal = missionTotal,
        missionCompleted = missionCompleted,
    )
}
