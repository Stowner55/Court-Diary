package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CourtCase
import com.example.data.model.DiaryEntry
import com.example.data.repository.CourtRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CourtViewModel(private val repository: CourtRepository) : ViewModel() {

    // Selected date for the dashboard (defaults to today in YYYY-MM-DD)
    private val _selectedDate = MutableStateFlow(getCurrentDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Search query for case directory
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filter by case type (null means show all)
    private val _selectedCaseType = MutableStateFlow<String?>(null)
    val selectedCaseType: StateFlow<String?> = _selectedCaseType.asStateFlow()

    // All Cases
    val cases: StateFlow<List<CourtCase>> = repository.allCases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Hearings
    val allHearings: StateFlow<List<DiaryEntry>> = repository.allHearings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered hearings for the selected date on the Dashboard
    val dashboardHearings: StateFlow<List<DiaryEntry>> = combine(_selectedDate, allHearings) { date, hearings ->
        hearings.filter { it.hearingDate == date }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered search cases
    val filteredCases: StateFlow<List<CourtCase>> = combine(cases, _searchQuery, _selectedCaseType) { casesList, query, type ->
        casesList.filter { case ->
            val matchesQuery = case.title.contains(query, ignoreCase = true) ||
                    case.docketNumber.contains(query, ignoreCase = true) ||
                    case.plaintiff.contains(query, ignoreCase = true) ||
                    case.defendant.contains(query, ignoreCase = true) ||
                    case.judgeName.contains(query, ignoreCase = true)
            
            val matchesType = type == null || case.caseType.equals(type, ignoreCase = true)
            
            matchesQuery && matchesType
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard stats on the selected date
    val dashboardStats: StateFlow<DashboardStats> = dashboardHearings.map { hearings ->
        DashboardStats(
            total = hearings.size,
            completed = hearings.count { it.isCompleted },
            pending = hearings.count { !it.isCompleted },
            adjourned = hearings.count { !it.isCompleted && it.nextHearingDate != null }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    init {
        viewModelScope.launch {
            // Seed database with highly realistic starting data on first-time open
            repository.checkAndSeedDatabase()
        }
    }

    // --- Actions ---

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCaseType(type: String?) {
        _selectedCaseType.value = type
    }

    fun getHearingsForCase(caseId: Int): Flow<List<DiaryEntry>> {
        return repository.getHearingsForCase(caseId)
    }

    fun addNewCase(
        docketNumber: String,
        title: String,
        judgeName: String,
        courtroom: String,
        caseType: String,
        plaintiff: String,
        defendant: String
    ) {
        viewModelScope.launch {
            repository.insertCase(
                CourtCase(
                    docketNumber = docketNumber,
                    title = title,
                    judgeName = judgeName,
                    courtroom = courtroom,
                    caseType = caseType,
                    plaintiff = plaintiff,
                    defendant = defendant,
                    status = "Pending"
                )
            )
        }
    }

    fun addNewDiaryEntry(
        caseId: Int,
        caseDocketNumber: String,
        caseTitle: String,
        hearingDate: String,
        hearingTime: String,
        purpose: String,
        judgeNotes: String,
        counselAppearances: String,
        nextHearingDate: String? = null,
        nextHearingPurpose: String? = null
    ) {
        viewModelScope.launch {
            repository.insertDiaryEntry(
                DiaryEntry(
                    caseId = caseId,
                    caseDocketNumber = caseDocketNumber,
                    caseTitle = caseTitle,
                    hearingDate = hearingDate,
                    hearingTime = hearingTime,
                    purpose = purpose,
                    judgeNotes = judgeNotes,
                    counselAppearances = counselAppearances,
                    nextHearingDate = nextHearingDate,
                    nextHearingPurpose = nextHearingPurpose,
                    isCompleted = false
                )
            )

            // Auto-update case status if adjourned
            val currentCase = repository.getCaseById(caseId)
            if (currentCase != null) {
                val newStatus = if (purpose.contains("Judgment", ignoreCase = true) || purpose.contains("Ruling", ignoreCase = true)) {
                    "Decided"
                } else if (nextHearingDate != null) {
                    "Adjourned"
                } else {
                    "Hearing"
                }
                repository.updateCase(currentCase.copy(status = newStatus))
            }
        }
    }

    fun toggleHearingCompletion(entry: DiaryEntry) {
        viewModelScope.launch {
            repository.updateDiaryEntry(entry.copy(isCompleted = !entry.isCompleted))
            
            // If completed and next hearing date is scheduled, auto-schedule next diary entry
            if (!entry.isCompleted && entry.nextHearingDate != null) {
                // Check if already created to avoid duplication
                val exists = allHearings.value.any { 
                    it.caseId == entry.caseId && 
                    it.hearingDate == entry.nextHearingDate && 
                    it.purpose == (entry.nextHearingPurpose ?: "Hearing") 
                }
                if (!exists) {
                    repository.insertDiaryEntry(
                        DiaryEntry(
                            caseId = entry.caseId,
                            caseDocketNumber = entry.caseDocketNumber,
                            caseTitle = entry.caseTitle,
                            hearingDate = entry.nextHearingDate,
                            hearingTime = entry.hearingTime, // carry forward same time
                            purpose = entry.nextHearingPurpose ?: "Hearing",
                            judgeNotes = "Scheduled adjournment from hearing on ${entry.hearingDate}.",
                            counselAppearances = entry.counselAppearances,
                            isCompleted = false
                        )
                    )
                }
            }
        }
    }

    fun deleteCase(caseId: Int) {
        viewModelScope.launch {
            repository.deleteCaseById(caseId)
        }
    }

    fun deleteDiaryEntry(entryId: Int) {
        viewModelScope.launch {
            repository.deleteDiaryEntryById(entryId)
        }
    }

    fun updateCaseStatus(caseId: Int, newStatus: String) {
        viewModelScope.launch {
            val currentCase = repository.getCaseById(caseId)
            if (currentCase != null) {
                repository.updateCase(currentCase.copy(status = newStatus))
            }
        }
    }

    // Helper functions
    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}

data class DashboardStats(
    val total: Int = 0,
    val completed: Int = 0,
    val pending: Int = 0,
    val adjourned: Int = 0
)

class CourtViewModelFactory(private val repository: CourtRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CourtViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CourtViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
