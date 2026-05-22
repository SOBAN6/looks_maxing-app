package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Singleton profile
    val name: String = "Aura User",
    val gender: String = "Male",
    val age: Int = 21,
    val avatarUri: String? = null,
    val auraPoints: Int = 50,
    val auraLevel: Int = 1,
    val faceShape: String = "Oval",
    val hairGoal: String = "Flow Cut",
    val skinType: String = "Oily/Combination",
    val bodyFatGoal: String = "12%",
    val styleAesthetic: String = "Quiet Luxury"
)

@Entity(tableName = "looksmax_reports")
data class LooksmaxReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: String? = null,
    val imageBase64: String? = null,
    val faceShape: String = "Oval",
    val estimatedRating: String = "5.5 / 10",
    val potentialRating: String = "8.0 / 10",
    
    // 1. Face Analysis
    val faceAnalysis: String = "",
    
    // 2. Improvement Priorities (The Ranked Top 10)
    val improvementPriorities: String = "",
    
    // 3. Grooming Advice
    val groomingAdvice: String = "",
    
    // 4. Fitness & Physique
    val fitnessPhysique: String = "",
    
    // 5. Fashion & Style
    val fashionStyle: String = "",
    
    // 6. Social Presence
    val socialPresence: String = "",
    
    // 7. Advanced Looksmaxxing
    val advancedFree: String = "",
    val advancedCheap: String = "",
    val advancedExpensive: String = "",
    val advancedSurgical: String = "",
    
    // 8. Brutal Honesty Section
    val brutalHonesty: String = "",
    
    // 9. Final Potential
    val finalPotential: String = ""
)

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // Grooming, Fitness, Style, Social
    val isCompleted: Boolean = false,
    val streak: Int = 0,
    val lastCompletedTimestamp: Long = 0,
    val auraPointsReward: Int = 10
)
