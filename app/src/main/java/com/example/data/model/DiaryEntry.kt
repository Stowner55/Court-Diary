package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: Int, // Relation to CourtCase.id
    val caseDocketNumber: String, // Cached for convenience
    val caseTitle: String, // Cached for convenience
    val hearingDate: String, // Format: "YYYY-MM-DD" for calendar queries
    val hearingTime: String, // e.g., "09:00 AM"
    val purpose: String, // e.g. "Arraignment", "Mention", "Hearing", "Trial", "Ruling", "Judgment"
    val judgeNotes: String, // Notes written by the Hon. Judge or Registrar
    val counselAppearances: String, // e.g., "A. B. Sanusi for Plaintiff, C. K. Okafor for Defendant"
    val nextHearingDate: String? = null, // "YYYY-MM-DD" if adjourned
    val nextHearingPurpose: String? = null,
    val isCompleted: Boolean = false
)
