package com.example.data.repository

import com.example.data.db.CourtDao
import com.example.data.model.CourtCase
import com.example.data.model.DiaryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CourtRepository(private val courtDao: CourtDao) {

    val allCases: Flow<List<CourtCase>> = courtDao.getAllCases()
    val allHearings: Flow<List<DiaryEntry>> = courtDao.getAllDiaryEntries()

    fun getCaseFlowById(id: Int): Flow<CourtCase?> = courtDao.getCaseFlowById(id)

    suspend fun getCaseById(id: Int): CourtCase? = courtDao.getCaseById(id)

    fun getHearingsByDate(date: String): Flow<List<DiaryEntry>> = courtDao.getDiaryEntriesByDate(date)

    fun getHearingsForCase(caseId: Int): Flow<List<DiaryEntry>> = courtDao.getDiaryEntriesForCase(caseId)

    suspend fun insertCase(courtCase: CourtCase): Long = courtDao.insertCase(courtCase)

    suspend fun updateCase(courtCase: CourtCase) = courtDao.updateCase(courtCase)

    suspend fun deleteCaseById(id: Int) = courtDao.deleteCaseById(id)

    suspend fun insertDiaryEntry(entry: DiaryEntry): Long = courtDao.insertDiaryEntry(entry)

    suspend fun updateDiaryEntry(entry: DiaryEntry) = courtDao.updateDiaryEntry(entry)

    suspend fun deleteDiaryEntryById(id: Int) = courtDao.deleteDiaryEntryById(id)

    // Method to pre-seed the database with professional High Court trials
    suspend fun checkAndSeedDatabase() {
        val existingCases = courtDao.getAllCases().first()
        if (existingCases.isEmpty()) {
            val case1Id = courtDao.insertCase(
                CourtCase(
                    docketNumber = "HCJ/LD/2026/CV/094",
                    title = "Hon. Attorney General of the Federation v. Shell Petroleum Dev. Co.",
                    judgeName = "Hon. Justice Evelyn Sterling",
                    courtroom = "High Courtroom 1 (Chancery Division)",
                    caseType = "Constitutional",
                    plaintiff = "Attorney General of the Federation",
                    defendant = "Shell Petroleum Development Company",
                    status = "Hearing"
                )
            )

            val case2Id = courtDao.insertCase(
                CourtCase(
                    docketNumber = "HCJ/KND/2026/CR/142",
                    title = "The State v. Dr. Raymond Vance (Alleged Conspiracy & Fraud)",
                    judgeName = "Hon. Justice Marcus Vance, KC",
                    courtroom = "High Courtroom 5 (Criminal Division)",
                    caseType = "Criminal",
                    plaintiff = "The State of Justice",
                    defendant = "Dr. Raymond Vance",
                    status = "Hearing"
                )
            )

            val case3Id = courtDao.insertCase(
                CourtCase(
                    docketNumber = "HCJ/ABJ/2026/FJL/105",
                    title = "Apex Tech Corp v. Global Communications Commission & Ors",
                    judgeName = "Hon. Justice Evelyn Sterling",
                    courtroom = "High Courtroom 1 (Chancery Division)",
                    caseType = "Commercial",
                    plaintiff = "Apex Tech Corp",
                    defendant = "Global Communications Commission",
                    status = "Pending"
                )
            )

            val case4Id = courtDao.insertCase(
                CourtCase(
                    docketNumber = "HCJ/LAL/2026/AP/055",
                    title = "Metropolitan Land Trustees v. Chief Adebayo & 4 Ors",
                    judgeName = "Hon. Justice Arthur Pendelton",
                    courtroom = "High Courtroom 3 (Appellate Division)",
                    caseType = "Appellate",
                    plaintiff = "Metropolitan Land Trustees",
                    defendant = "Chief Adebayo & 4 Others",
                    status = "Adjourned"
                )
            )

            // Seed Diary entries mapping to current date and surrounding dates
            val systemToday = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            
            // Helpful timestamps for adjacent dates
            val cal = java.util.Calendar.getInstance()
            
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            val yesterday = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            
            cal.setTime(java.util.Date())
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            val tomorrow = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
            
            cal.setTime(java.util.Date())
            cal.add(java.util.Calendar.DAY_OF_YEAR, 2)
            val dayAfter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)

            // Hear yesterday (Completed)
            courtDao.insertDiaryEntry(
                DiaryEntry(
                    caseId = case1Id.toInt(),
                    caseDocketNumber = "HCJ/LD/2026/CV/094",
                    caseTitle = "Hon. Attorney General of the Federation v. Shell Petroleum Dev. Co.",
                    hearingDate = yesterday,
                    hearingTime = "09:00 AM",
                    purpose = "Hearing of Motion",
                    judgeNotes = "The Plaintiff moved their Motion on Notice for injunctive orders. Defendant sought extension of time to file counter-affidavit. Settle arguments on competency of defense.",
                    counselAppearances = "Chief F. A. Cole, SAN, with L. M. Vance for Plaintiff. Chief Arthur Sterling, SAN, for Defendant.",
                    isCompleted = true,
                    nextHearingDate = systemToday,
                    nextHearingPurpose = "Trial Commencement"
                )
            )

            // Active Today
            courtDao.insertDiaryEntry(
                DiaryEntry(
                    caseId = case1Id.toInt(),
                    caseDocketNumber = "HCJ/LD/2026/CV/094",
                    caseTitle = "Hon. Attorney General of the Federation v. Shell Petroleum Dev. Co.",
                    hearingDate = systemToday,
                    hearingTime = "09:30 AM",
                    purpose = "Trial Commencement",
                    judgeNotes = "Substantive trial slated to begin today. Plaintiff's PW1 (Principal Geologist) to take the stand for examination-in-chief on local ecosystem degradation metrics.",
                    counselAppearances = "Chief F. A. Cole, SAN, with L. M. Vance for Plaintiff. Chief Arthur Sterling, SAN, for Defendant.",
                    isCompleted = false
                )
            )

            courtDao.insertDiaryEntry(
                DiaryEntry(
                    caseId = case2Id.toInt(),
                    caseDocketNumber = "HCJ/KND/2026/CR/142",
                    caseTitle = "The State v. Dr. Raymond Vance (Alleged Conspiracy & Fraud)",
                    hearingDate = systemToday,
                    hearingTime = "11:00 AM",
                    purpose = "Cross Examination",
                    judgeNotes = "Cross-examination of PW4 (Lead Forensic auditor) to be completed today by defense counsel. Counsel directed to strictly keep questions relevant and structured.",
                    counselAppearances = "Dr. Helen Hunt, Director of Public Prosecutions (DPP). Senator Alistair Ward, KC, for the Defendant.",
                    isCompleted = false
                )
            )

            courtDao.insertDiaryEntry(
                DiaryEntry(
                    caseId = case3Id.toInt(),
                    caseDocketNumber = "HCJ/ABJ/2026/FJL/105",
                    caseTitle = "Apex Tech Corp v. Global Communications Commission & Ors",
                    hearingDate = tomorrow,
                    hearingTime = "10:00 AM",
                    purpose = "Mention",
                    judgeNotes = "Mention and reporting of compliance with court order regarding pre-hearing discovery of telecommunication spectrum blueprints.",
                    counselAppearances = "G. B. Blackstone for Plaintiff. Miss Victoria Vance, Assistant Legal Counsel, for GCC.",
                    isCompleted = false
                )
            )

            courtDao.insertDiaryEntry(
                DiaryEntry(
                    caseId = case4Id.toInt(),
                    caseDocketNumber = "HCJ/LAL/2026/AP/055",
                    caseTitle = "Metropolitan Land Trustees v. Chief Adebayo & 4 Ors",
                    hearingDate = dayAfter,
                    hearingTime = "12:30 PM",
                    purpose = "Ruling / Judgment",
                    judgeNotes = "Ruling on preliminary objection raised regarding the locus standi of the 3rd respondent and court's jurisdiction of territorial boundaries.",
                    counselAppearances = "Barrister Nelson Mandela for the Tenant Coalition. Chief Adebayo appeared in person.",
                    isCompleted = false
                )
            )
        }
    }
}
