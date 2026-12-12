package com.journey1095.leadership.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val number: Int,
    val title: String,
    val category: String,
    val proficiencyLevel: String,
    val originsAndHistory: String,
    val pioneers: String,
    val coreConcepts: String,
    val theoryDeepDive: String,
    val industryExample: String,
    val asciiDiagram: String,
    val stepByStepExercise: String,
    val assignmentCaseStudy: String,
    val learningOutcomes: String,
    val recommendedBooks: String,
    val authoritativeRefs: String,
    val quizQuestion: String,
    val quizOptionsJson: String,
    val quizCorrectIndex: Int,
    val quizExplanation: String,
    val isCompleted: Boolean = false,
    val isBookmarkedOffline: Boolean = true,
    val quizPassed: Boolean = false
)

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val workloadTier: String,
    val timeSlot: String,
    val title: String,
    val description: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false
)

@Entity(tableName = "journal_entries")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val dayNumber: Int,
    val title: String,
    val content: String,
    val metricTag: String
)
