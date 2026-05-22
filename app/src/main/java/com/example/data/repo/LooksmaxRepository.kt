package com.example.data.repo

import com.example.data.db.LooksmaxDao
import com.example.data.model.Habit
import com.example.data.model.LooksmaxReport
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

class LooksmaxRepository(private val dao: LooksmaxDao) {

    val userProfileFlow: Flow<UserProfile?> = dao.getUserProfileFlow()
    val allReportsFlow: Flow<List<LooksmaxReport>> = dao.getAllReportsFlow()
    val allHabitsFlow: Flow<List<Habit>> = dao.getAllHabitsFlow()

    suspend fun saveUserProfile(profile: UserProfile) {
        dao.saveUserProfile(profile)
    }

    suspend fun getUserProfile(): UserProfile? {
        return dao.getUserProfile()
    }

    suspend fun insertReport(report: LooksmaxReport): Long {
        return dao.insertReport(report)
    }

    suspend fun getReportById(id: Int): LooksmaxReport? {
        return dao.getReportById(id)
    }

    suspend fun deleteReportById(id: Int) {
        dao.deleteReportById(id)
    }

    suspend fun insertHabit(habit: Habit) {
        dao.insertHabit(habit)
    }

    suspend fun updateHabit(habit: Habit) {
        dao.updateHabit(habit)
    }

    suspend fun deleteHabitById(id: Int) {
        dao.deleteHabitById(id)
    }

    suspend fun initDefaultHabitsIfEmpty() {
        val currentHabits = dao.getAllHabits()
        if (currentHabits.isEmpty()) {
            val defaults = listOf(
                Habit(name = "Morning & Night Skin Skincare", category = "Grooming", auraPointsReward = 15),
                Habit(name = "Posture Reset Drill & Chin Tucks", category = "Fitness", auraPointsReward = 10),
                Habit(name = "Mewing & Nasal Breathing", category = "Grooming", auraPointsReward = 10),
                Habit(name = "Resistance Training or Lifting", category = "Fitness", auraPointsReward = 20),
                Habit(name = "30-Min Zone 2 Cardio Run/Walk", category = "Fitness", auraPointsReward = 15),
                Habit(name = "High Protein & Active Caloric Deficit", category = "Fitness", auraPointsReward = 15),
                Habit(name = "Teeth Whitening Brush & Floss", category = "Grooming", auraPointsReward = 10),
                Habit(name = "Nail Grooming & Eyebrow Hydration", category = "Grooming", auraPointsReward = 10),
                Habit(name = "Wear Curated Fragrance & Style", category = "Style", auraPointsReward = 10),
                Habit(name = "Confidence speech & 10-sec Eye Contact Prep", category = "Social", auraPointsReward = 15)
            )
            dao.insertHabits(defaults)
        }
    }
}
