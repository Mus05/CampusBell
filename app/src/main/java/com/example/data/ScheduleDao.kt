package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {

    @Query("SELECT * FROM course_sessions ORDER BY dayOfWeek ASC, startMinutes ASC")
    fun observeAllSessions(): Flow<List<CourseSession>>

    @Query("SELECT * FROM course_sessions ORDER BY dayOfWeek ASC, startMinutes ASC")
    suspend fun getAllSessionsSnapshot(): List<CourseSession>

    @Query("SELECT * FROM course_sessions WHERE dayOfWeek = :dayOfWeek ORDER BY startMinutes ASC")
    suspend fun getSessionsForDaySnapshot(dayOfWeek: Int): List<CourseSession>

    @Query("SELECT * FROM course_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): CourseSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: CourseSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<CourseSession>): List<Long>

    @Update
    suspend fun updateSession(session: CourseSession)

    @Delete
    suspend fun deleteSession(session: CourseSession)

    @Query("DELETE FROM course_sessions")
    suspend fun deleteAllSessions()

    // Study Tasks / Deadlines
    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, dueEpochMillis ASC")
    fun observeAllTasks(): Flow<List<StudyTask>>

    @Query("SELECT * FROM study_tasks WHERE isCompleted = 0 ORDER BY dueEpochMillis ASC")
    suspend fun getActiveTasksSnapshot(): List<StudyTask>

    @Query("SELECT * FROM study_tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): StudyTask?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTask>): List<Long>

    @Update
    suspend fun updateTask(task: StudyTask)

    @Delete
    suspend fun deleteTask(task: StudyTask)

    @Query("DELETE FROM study_tasks")
    suspend fun deleteAllTasks()
}
