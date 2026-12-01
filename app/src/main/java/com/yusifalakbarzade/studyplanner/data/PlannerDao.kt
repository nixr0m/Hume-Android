package com.yusifalakbarzade.studyplanner.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yusifalakbarzade.studyplanner.model.PlannerItem
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {

    @Query("SELECT * FROM planner_items ORDER BY id DESC")
    fun getAllItems(): Flow<List<PlannerItem>>

    @Query("SELECT COUNT(*) FROM planner_items")
    suspend fun getItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PlannerItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PlannerItem>)

    @Update
    suspend fun update(item: PlannerItem)

    @Delete
    suspend fun delete(item: PlannerItem)

    @Query("DELETE FROM planner_items WHERE id = :itemId")
    suspend fun deleteById(itemId: Long)

    @Query("DELETE FROM planner_items WHERE isCompleted = 1")
    suspend fun deleteCompleted()
}
