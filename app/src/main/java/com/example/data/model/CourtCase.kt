package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "court_cases")
data class CourtCase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val docketNumber: String,
    val title: String,
    val judgeName: String,
    val courtroom: String,
    val caseType: String, // e.g. "Constitutional", "Appellate", "Criminal", "Civil", "Commercial"
    val plaintiff: String,
    val defendant: String,
    val filingDate: Long = System.currentTimeMillis(),
    val status: String = "Pending" // "Pending", "Hearing", "Adjourned", "Decided", "Dismissed"
)
