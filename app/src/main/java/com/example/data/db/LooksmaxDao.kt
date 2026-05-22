package com.example.data.db

import androidx.room.*
import com.example.data.model.Habit
import com.example.data.model.LooksmaxReport
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface LooksmaxDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profiles WHERE id = 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    // --- Looksmax Reports ---
    @Query("SELECT * FROM looksmax_reports ORDER BY timestamp DESC")
    fun getAllReportsFlow(): Flow<List<LooksmaxReport>>

    @Query("SELECT * FROM looksmax_reports WHERE id = :id")
    suspend fun getReportById(id: Int): LooksmaxReport?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: LooksmaxReport): Long

    @Query("DELETE FROM looksmax_reports WHERE id = :id")
    suspend fun deleteReportById(id: Int)

    // --- Habits Tracking ---
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun getAllHabitsFlow(): Flow<List<Habit>>

    @Query("SELECT * FROM habits ORDER BY id ASC")
    suspend fun getAllHabits(): List<Habit>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<Habit>)

    @Update
    suspend fun updateHabit(habit: Habit)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Int)
}
