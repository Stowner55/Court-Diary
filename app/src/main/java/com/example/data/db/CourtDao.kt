package com.example.data.db

import androidx.room.*
import com.example.data.model.CourtCase
import com.example.data.model.DiaryEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface CourtDao {

    // --- Court Cases ---
    @Query("SELECT * FROM court_cases ORDER BY filingDate DESC")
    fun getAllCases(): Flow<List<CourtCase>>

    @Query("SELECT * FROM court_cases WHERE id = :id LIMIT 1")
    suspend fun getCaseById(id: Int): CourtCase?

    @Query("SELECT * FROM court_cases WHERE id = :id LIMIT 1")
    fun getCaseFlowById(id: Int): Flow<CourtCase?>

    @Query("SELECT * FROM court_cases WHERE id IN (SELECT DISTINCT caseId FROM diary_entries WHERE hearingDate = :date)")
    fun getCasesWithHearingsOnDate(date: String): Flow<List<CourtCase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(courtCase: CourtCase): Long

    @Update
    suspend fun updateCase(courtCase: CourtCase)

    @Query("DELETE FROM court_cases WHERE id = :id")
    suspend fun deleteCaseById(id: Int)

    // --- Diary Entries ---
    @Query("SELECT * FROM diary_entries ORDER BY hearingDate ASC, hearingTime ASC")
    fun getAllDiaryEntries(): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE hearingDate = :date ORDER BY hearingTime ASC")
    fun getDiaryEntriesByDate(date: String): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE caseId = :caseId ORDER BY hearingDate DESC")
    fun getDiaryEntriesForCase(caseId: Int): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE id = :id LIMIT 1")
    suspend fun getDiaryEntryById(id: Int): DiaryEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiaryEntry(entry: DiaryEntry): Long

    @Update
    suspend fun updateDiaryEntry(entry: DiaryEntry)

    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteDiaryEntryById(id: Int)
}
