package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CourseSession
import com.example.data.model.StudyTask
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {

    @Query("SELECT * FROM course_sessions ORDER BY dayOfWeek ASC, startMinutes ASC")
    fun observeAllSessions(): Flow<List<CourseSession>>

    @Query("SELECT * FROM course_sessions ORDER BY dayOfWeek ASC, startMinutes ASC")
    suspend fun getAllSessionsOnce(): List<CourseSession>

    @Query("SELECT * FROM course_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): CourseSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: CourseSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<CourseSession>): List<Long>

    @Update
    suspend fun updateSession(session: CourseSession)

    @Query("DELETE FROM course_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)

    @Query("DELETE FROM course_sessions")
    suspend fun deleteAllSessions()

    // Study tasks / academic deadlines
    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, dueEpochMillis ASC")
    fun observeAllTasks(): Flow<List<StudyTask>>

    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, dueEpochMillis ASC")
    suspend fun getAllTasksOnce(): List<StudyTask>

    @Query("SELECT * FROM study_tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): StudyTask?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTask>): List<Long>

    @Update
    suspend fun updateTask(task: StudyTask)

    @Query("UPDATE study_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun updateTaskCompletion(id: Long, completed: Boolean)

    @Query("DELETE FROM study_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM study_tasks")
    suspend fun deleteAllTasks()
}
