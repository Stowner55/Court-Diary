package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CourtCase
import com.example.data.model.DiaryEntry
import com.example.ui.components.JudicialGavelIcon
import com.example.ui.components.ScalesOfJusticeIcon
import com.example.ui.viewmodel.CourtViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

enum class CourtAppTab {
    DASHBOARD,
    CASES,
    CAUSE_LIST
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourtDiaryApp(viewModel: CourtViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(CourtAppTab.DASHBOARD) }
    var activeDetailCaseId by remember { mutableStateOf<Int?>(null) }
    
    // Dialog control states
    var showAddCaseDialog by remember { mutableStateOf(false) }
    var showAddHearingDialogForCaseId by remember { mutableStateOf<Int?>(null) }

    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val casesList by viewModel.filteredCases.collectAsStateWithLifecycle()
    val rawCases by viewModel.cases.collectAsStateWithLifecycle()
    val dashboardHearings by viewModel.dashboardHearings.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCaseType by viewModel.selectedCaseType.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                // Dignified Judicial Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(JudiciaryNavy, CourtroomCharcoal)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScalesOfJusticeIcon(
                            modifier = Modifier.size(42.dp),
                            color = JudiciaryGold
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HIGH COURT OF JUSTICE",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = JudiciaryGold,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                            )
                            Text(
                                text = "JUDICIAL COURT JOURNAL & DIARY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = LightBackground.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                        
                        // Small aesthetic emblem seal
                        IconButton(onClick = {
                            Toast.makeText(context, "High Court Official Registry Seal", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Gavel,
                                contentDescription = "Court Gavel Emblem",
                                tint = JudiciaryGold
                            )
                        }
                    }
                }
                
                // Active status banner showing selected screen & current date
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val headerText = when (currentTab) {
                            CourtAppTab.DASHBOARD -> "DAILY HEARING JOURNAL"
                            CourtAppTab.CASES -> "COURT SUIT FILES"
                            CourtAppTab.CAUSE_LIST -> "OFFICIAL CAUSE LIST"
                        }
                        Text(
                            text = headerText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        )
                        
                        // Formatted Date Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(JudiciaryGold.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = formatDateNice(selectedDate),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = JudiciaryNavy,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == CourtAppTab.DASHBOARD && activeDetailCaseId == null,
                    onClick = { 
                        currentTab = CourtAppTab.DASHBOARD
                        activeDetailCaseId = null
                    },
                    icon = { Icon(imageVector = Icons.Default.DateRange, contentDescription = "Diary") },
                    label = { Text("Court Diary") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JudiciaryNavy,
                        selectedTextColor = JudiciaryNavy,
                        indicatorColor = JudiciaryGold.copy(alpha = 0.3f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == CourtAppTab.CASES || activeDetailCaseId != null,
                    onClick = { 
                        currentTab = CourtAppTab.CASES
                        // Keep detailing open if it exists, or just open directory
                    },
                    icon = { Icon(imageVector = Icons.Default.Folder, contentDescription = "Cases") },
                    label = { Text("Suit Files") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JudiciaryNavy,
                        selectedTextColor = JudiciaryNavy,
                        indicatorColor = JudiciaryGold.copy(alpha = 0.3f)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == CourtAppTab.CAUSE_LIST && activeDetailCaseId == null,
                    onClick = { 
                        currentTab = CourtAppTab.CAUSE_LIST
                        activeDetailCaseId = null
                    },
                    icon = { Icon(imageVector = Icons.Default.Print, contentDescription = "Cause List") },
                    label = { Text("Cause List") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = JudiciaryNavy,
                        selectedTextColor = JudiciaryNavy,
                        indicatorColor = JudiciaryGold.copy(alpha = 0.3f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Screen state selection matrix
                if (activeDetailCaseId != null) {
                    // Navigate to Case details screen
                    val activeCase = rawCases.find { it.id == activeDetailCaseId }
                    if (activeCase != null) {
                        CaseDetailScreen(
                            courtCase = activeCase,
                            viewModel = viewModel,
                            onBackToDirectory = { activeDetailCaseId = null },
                            onAddHearing = { showAddHearingDialogForCaseId = activeCase.id }
                        )
                    } else {
                        activeDetailCaseId = null
                    }
                } else {
                    when (currentTab) {
                        CourtAppTab.DASHBOARD -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                selectedDate = selectedDate,
                                hearings = dashboardHearings,
                                stats = stats,
                                onNavigateToCase = { caseId ->
                                    activeDetailCaseId = caseId
                                }
                            )
                        }
                        CourtAppTab.CASES -> {
                            CasesScreen(
                                viewModel = viewModel,
                                cases = casesList,
                                searchQuery = searchQuery,
                                selectedType = selectedCaseType,
                                onCaseClick = { caseId ->
                                    activeDetailCaseId = caseId
                                },
                                onAddNewCaseClick = { showAddCaseDialog = true }
                            )
                        }
                        CourtAppTab.CAUSE_LIST -> {
                            CauseListExportScreen(
                                selectedDate = selectedDate,
                                hearings = dashboardHearings
                            )
                        }
                    }
                }

                // File Case Suit Dialog Sheet
                if (showAddCaseDialog) {
                    AddCaseDialog(
                        onDismiss = { showAddCaseDialog = false },
                        onConfirm = { docket, title, judge, courtroom, type, plaintiff, defendant ->
                            viewModel.addNewCase(docket, title, judge, courtroom, type, plaintiff, defendant)
                            showAddCaseDialog = false
                            Toast.makeText(context, "Case Suit Filed Successfully", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // Add Hearing / Adjournment Dialog
                if (showAddHearingDialogForCaseId != null) {
                    val targetCaseId = showAddHearingDialogForCaseId!!
                    val relatedCase = rawCases.find { it.id == targetCaseId }
                    if (relatedCase != null) {
                        AddHearingDialog(
                            courtCase = relatedCase,
                            selectedDate = selectedDate,
                            onDismiss = { showAddHearingDialogForCaseId = null },
                            onConfirm = { date, time, purpose, notes, counsel, nextDate, nextPurpose ->
                                viewModel.addNewDiaryEntry(
                                    caseId = targetCaseId,
                                    caseDocketNumber = relatedCase.docketNumber,
                                    caseTitle = relatedCase.title,
                                    hearingDate = date,
                                    hearingTime = time,
                                    purpose = purpose,
                                    judgeNotes = notes,
                                    counselAppearances = counsel,
                                    nextHearingDate = nextDate,
                                    nextHearingPurpose = nextPurpose
                                )
                                showAddHearingDialogForCaseId = null
                                Toast.makeText(context, "Docket Diary Appended Successfully", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }
}

// ======================== DASHBOARD SCREEN ========================
@Composable
fun DashboardScreen(
    viewModel: CourtViewModel,
    selectedDate: String,
    hearings: List<DiaryEntry>,
    stats: com.example.ui.viewmodel.DashboardStats,
    onNavigateToCase: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Horizontal Date Selector Strip
        Text(
            text = "SELECT COURT SESSION DATE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = JudiciaryGold,
                letterSpacing = 1.sp
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        CalendarSelectorStrip(
            selectedDate = selectedDate,
            onDateSelected = { viewModel.selectDate(it) }
        )
        Spacer(modifier = Modifier.height(14.dp))

        // Daily Statistics Banner Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(
                title = "Total Cases",
                value = stats.total.toString(),
                iconVal = Icons.Default.Balance,
                modifier = Modifier.weight(1f),
                bgColor = JudiciaryNavy.copy(alpha = 0.08f)
            )
            StatCard(
                title = "Completed",
                value = stats.completed.toString(),
                iconVal = Icons.Default.CheckCircle,
                modifier = Modifier.weight(1f),
                bgColor = LegalGreen.copy(alpha = 0.08f),
                tintColor = LegalGreen
            )
            StatCard(
                title = "Adjourned",
                value = stats.adjourned.toString(),
                iconVal = Icons.Default.Timer,
                modifier = Modifier.weight(1f),
                bgColor = LegalCrimson.copy(alpha = 0.08f),
                tintColor = LegalCrimson
            )
            StatCard(
                title = "Pending",
                value = stats.pending.toString(),
                iconVal = Icons.Default.HourglassEmpty,
                modifier = Modifier.weight(1f),
                bgColor = JudiciaryGold.copy(alpha = 0.08f),
                tintColor = JudiciaryGold
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        // Scheduled Hearings List
        Text(
            text = "SCHEDULED DOCKET HEARINGS (${hearings.size})",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = CourtroomSlate,
                letterSpacing = 1.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (hearings.isEmpty()) {
            EmptyStateWidget(
                title = "Recess: No Hearings Scheduled",
                description = "There are no active hearing dockets scheduled in the diary for this date. Select another day on the calendar or add a hearing log directly under a case suit.",
                icon = Icons.Default.EventNote
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(hearings, key = { it.id }) { entry ->
                    HearingEntryCard(
                        entry = entry,
                        onToggleCompleted = { viewModel.toggleHearingCompletion(entry) },
                        onNavigate = { onNavigateToCase(entry.caseId) },
                        onDelete = { viewModel.deleteDiaryEntry(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarSelectorStrip(
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    val dates = remember {
        val list = mutableListOf<Date>()
        val cal = Calendar.getInstance()
        // Subtract 4 days and add 12 days to populate a nice 16-day interactive ribbon
        cal.add(Calendar.DAY_OF_YEAR, -4)
        for (i in 0..16) {
            list.add(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }
    
    val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val sdfDay = SimpleDateFormat("EEE", Locale.getDefault())
    val sdfNum = SimpleDateFormat("dd", Locale.getDefault())

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dates) { date ->
            val dateKey = sdfKey.format(date)
            val isSelected = dateKey == selectedDate
            val dayName = sdfDay.format(date)
            val dayNum = sdfNum.format(date)

            Card(
                onClick = { onDateSelected(dateKey) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) JudiciaryNavy else MaterialTheme.colorScheme.surface,
                    contentColor = if (isSelected) Color.White else CourtroomSlate
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) JudiciaryGold else CourtroomSlate.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .width(62.dp)
                    .height(68.dp)
                    .testTag("calendar_day_$dateKey")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isSelected) JudiciaryGold else CourtroomSlate.copy(alpha = 0.6f)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    iconVal: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    bgColor: Color,
    tintColor: Color = JudiciaryNavy
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = iconVal,
                contentDescription = title,
                tint = tintColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = tintColor
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    color = CourtroomSlate.copy(alpha = 0.8f)
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun HearingEntryCard(
    entry: DiaryEntry,
    onToggleCompleted: () -> Unit,
    onNavigate: () -> Unit,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.isCompleted) Color(0xFFF2F9F2) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (entry.isCompleted) LegalGreen.copy(alpha = 0.4f) else CourtroomSlate.copy(alpha = 0.15f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("hearing_card_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Scheduled Time Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(JudiciaryNavy.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = entry.hearingTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = JudiciaryNavy
                        )
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))

                // Case Docket Tag
                Text(
                    text = entry.caseDocketNumber,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = JudiciaryGold
                    ),
                    modifier = Modifier.weight(1f)
                )

                // Complete Status Checkbox
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (entry.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Toggle Complete",
                        tint = if (entry.isCompleted) LegalGreen else CourtroomSlate.copy(alpha = 0.4f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            // Case Title
            Text(
                text = entry.caseTitle,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CourtroomSlate,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Hearing Stage/Action tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(JudiciaryGold.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = entry.purpose,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CourtroomSlate,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                
                // If adjourned indicator
                if (entry.nextHearingDate != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(LegalCrimson.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Adjourned to ${entry.nextHearingDate}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = LegalCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Expandable details (notes, appearance list)
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Divider(color = CourtroomSlate.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Counsel Appearances:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = JudiciaryNavy
                        )
                    )
                    Text(
                        text = if (entry.counselAppearances.isEmpty()) "No appearances filed." else entry.counselAppearances,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CourtroomSlate.copy(alpha = 0.9f)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Judge Minutes & Ruling Notes:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = JudiciaryNavy
                        )
                    )
                    Text(
                        text = if (entry.judgeNotes.isEmpty()) "No minutes captured yet." else entry.judgeNotes,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CourtroomSlate.copy(alpha = 0.9f)
                        )
                    )

                    // Secondary action strip
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = onNavigate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JudiciaryNavy,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "View File",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "View Case Suit File", fontSize = 11.sp)
                        }

                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Hearing",
                                tint = LegalCrimson.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}


// ======================== CASES SCREEN ========================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CasesScreen(
    viewModel: CourtViewModel,
    cases: List<CourtCase>,
    searchQuery: String,
    selectedType: String?,
    onCaseClick: (Int) -> Unit,
    onAddNewCaseClick: () -> Unit
) {
    val caseTypes = listOf("Constitutional", "Appellate", "Criminal", "Civil", "Commercial")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Search Input Row
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                placeholder = { Text("Search Docket No, Title, Plaintiff, or Defendant...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("case_search_bar"),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JudiciaryGold,
                    unfocusedBorderColor = CourtroomSlate.copy(alpha = 0.3f)
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Case Type Category Filter List
            Text(
                text = "FILTER SUIT CLASSIFICATION",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CourtroomSlate.copy(alpha = 0.7f),
                    letterSpacing = 1.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // "Show All" chip
                FilterChip(
                    selected = selectedType == null,
                    onClick = { viewModel.selectCaseType(null) },
                    label = { Text("Show All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = JudiciaryGold.copy(alpha = 0.2f),
                        selectedLabelColor = JudiciaryNavy
                    )
                )

                caseTypes.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { viewModel.selectCaseType(type) },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = JudiciaryGold.copy(alpha = 0.2f),
                            selectedLabelColor = JudiciaryNavy
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Cases Suit List
            Text(
                text = "SUIT DIRECTORY INDEX (${cases.size})",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CourtroomSlate,
                    letterSpacing = 1.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (cases.isEmpty()) {
                EmptyStateWidget(
                    title = "No Court Suites Located",
                    description = "We could not find any active case suits corresponding to your query. File a new lawsuit by tapping the floating courtroom action button.",
                    icon = Icons.Default.FolderOff
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cases, key = { it.id }) { suit ->
                        CaseSuitCard(
                            suit = suit,
                            onDetailClick = { onCaseClick(suit.id) },
                            onDeleteClick = { viewModel.deleteCase(suit.id) }
                        )
                    }
                }
            }
        }

        // Floating action button to file new case
        LargeFloatingActionButton(
            onClick = onAddNewCaseClick,
            containerColor = JudiciaryNavy,
            contentColor = JudiciaryGold,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("file_suit_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.AddCircle, contentDescription = "File Suit Icon")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "File Case Suit", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CaseSuitCard(
    suit: CourtCase,
    onDetailClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CourtroomSlate.copy(alpha = 0.15f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailClick() }
            .testTag("case_suit_card_${suit.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Docket header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = suit.docketNumber,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = JudiciaryGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
                
                // Level label color depending on type
                val statusBg = when (suit.status) {
                    "Decided" -> LegalGreen.copy(alpha = 0.15f)
                    "Adjourned" -> LegalCrimson.copy(alpha = 0.1f)
                    "Dismissed" -> LegalCrimson.copy(alpha = 0.15f)
                    "Hearing" -> JudiciaryGold.copy(alpha = 0.2f)
                    else -> CourtroomSlate.copy(alpha = 0.1f)
                }
                val statusFg = when (suit.status) {
                    "Decided" -> LegalGreen
                    "Adjourned" -> JudiciaryNavy
                    "Dismissed" -> LegalCrimson
                    "Hearing" -> CourtroomSlate
                    else -> CourtroomSlate.copy(alpha = 0.8f)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = suit.status.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusFg,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Trial title
            Text(
                text = suit.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CourtroomSlate,
                    fontFamily = FontFamily.Serif
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = CourtroomSlate.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(6.dp))

            // Parties details
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PLAINTIFF / APPLICANT:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CourtroomSlate.copy(alpha = 0.5f))
                    )
                    Text(
                        text = suit.plaintiff,
                        style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEFENDANT / RESPONDENT:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CourtroomSlate.copy(alpha = 0.5f))
                    )
                    Text(
                        text = suit.defendant,
                        style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Presiding Justice and Courtroom footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Justice icon",
                        tint = JudiciaryNavy,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = suit.judgeName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CourtroomSlate,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = "Courtroom icon",
                        tint = JudiciaryNavy,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = suit.courtroom,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CourtroomSlate,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    )
                }
            }
        }
    }
}


// ======================== CASE SUIT JOURNAL DETAIL ========================
@Composable
fun CaseDetailScreen(
    courtCase: CourtCase,
    viewModel: CourtViewModel,
    onBackToDirectory: () -> Unit,
    onAddHearing: () -> Unit
) {
    val context = LocalContext.current
    val caseHearingsFlow = remember(courtCase.id) { viewModel.getHearingsForCase(courtCase.id) }
    val journalEntries by caseHearingsFlow.collectAsStateWithLifecycle(initialValue = emptyList<DiaryEntry>())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Back toolbar row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackToDirectory) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back icon")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Directory Index")
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Docket File View",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = CourtroomSlate.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
        }

        // Expanded Case Info Plaque card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = JudiciaryNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = courtCase.docketNumber,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = JudiciaryGold,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        )

                        Text(
                            text = courtCase.caseType.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CourtroomSlate)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = courtCase.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(8.dp))

                    // Suit Parties List Detail
                    Text(
                        text = "PLAINTIFF / APPLICANT / PROSECUTOR",
                        style = MaterialTheme.typography.labelSmall.copy(color = JudiciaryGold, fontSize = 9.sp)
                    )
                    Text(
                        text = courtCase.plaintiff,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "DEFENDANT / RESPONDENT / ACCUSED",
                        style = MaterialTheme.typography.labelSmall.copy(color = JudiciaryGold, fontSize = 9.sp)
                    )
                    Text(
                        text = courtCase.defendant,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = Color.White.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "PRESIDING JUSTICE",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                            )
                            Text(
                                text = courtCase.judgeName,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.Medium)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "COURTROOM",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                            )
                            Text(
                                text = courtCase.courtroom,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.Medium)
                            )
                        }
                    }

                    // Bottom Action Ribbon: Update Case Status
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "MANAGE CURRENT STATUS",
                        style = MaterialTheme.typography.labelSmall.copy(color = JudiciaryGold, fontSize = 9.sp, letterSpacing = 1.sp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val statuses = listOf("Hearing", "Adjourned", "Decided", "Dismissed")
                        statuses.forEach { st ->
                            val isCurrent = courtCase.status.equals(st, ignoreCase = true)
                            ElevatedButton(
                                onClick = { 
                                    viewModel.updateCaseStatus(courtCase.id, st)
                                    Toast.makeText(context, "Status set to $st", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.elevatedButtonColors(
                                    containerColor = if (isCurrent) JudiciaryGold else Color.White.copy(alpha = 0.1f),
                                    contentColor = if (isCurrent) CourtroomCharcoal else Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                            ) {
                                Text(text = st, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Case Diary Timeline Headers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CASE DIARY & JOURNAL TRIAL LOGS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CourtroomSlate,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Text(
                        text = "Historical record of pleadings, hearings and dockets",
                        style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.5f))
                    )
                }

                // Add hearing action button
                Button(
                    onClick = onAddHearing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JudiciaryGold,
                        contentColor = CourtroomCharcoal
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(imageVector = Icons.Default.EditCalendar, contentDescription = "Add Diary entry", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Entry", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Timeline items
        if (journalEntries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CourtroomSlate.copy(alpha = 0.04f))
                        .padding(26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.MenuBook, contentDescription = "Empty diary", tint = CourtroomSlate.copy(alpha = 0.3f), modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Hearings Recorded Yet",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = CourtroomSlate.copy(alpha = 0.7f))
                        )
                        Text(
                            text = "All scheduled hearings and adjourned schedules for this case suit will appear here as a chronological court ledger.",
                            style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.5f)),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(journalEntries, key = { it.id }) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timeline_entry_${entry.id}")
                ) {
                    // Left Timeline bar aesthetic
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(36.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (entry.isCompleted) LegalGreen else JudiciaryGold)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (entry.isCompleted) Icons.Default.Check else Icons.Default.Star,
                                contentDescription = "Active Log",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        
                        // Vertical bar line
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(160.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(JudiciaryGold, CourtroomSlate.copy(alpha = 0.1f))
                                    )
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))

                    // Diary content card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, CourtroomSlate.copy(alpha = 0.15f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDateNice(entry.hearingDate),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = JudiciaryNavy
                                    )
                                )

                                Text(
                                    text = entry.hearingTime,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        color = CourtroomSlate.copy(alpha = 0.6f)
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Purpose: ${entry.purpose}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = JudiciaryGold
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Counsel Appearances:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CourtroomSlate.copy(alpha = 0.6f))
                            )
                            Text(
                                text = entry.counselAppearances.ifEmpty { "Not logged" },
                                style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.9f))
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Minutes & Rulings:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CourtroomSlate.copy(alpha = 0.6f))
                            )
                            Text(
                                text = entry.judgeNotes.ifEmpty { "Not logged" },
                                style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.9f))
                            )

                            // Under-sitting Adjournment logs
                            if (entry.nextHearingDate != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(LegalCrimson.copy(alpha = 0.08f))
                                        .padding(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Event,
                                            contentDescription = "Calendar alert",
                                            tint = LegalCrimson,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Adjourned to ${formatDateNice(entry.nextHearingDate)} for ${entry.nextHearingPurpose ?: "Hearing"}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = LegalCrimson, fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ======================== CAUSE LIST EXPORT DOCUMENT PREVIEW ========================
@Composable
fun CauseListExportScreen(
    selectedDate: String,
    hearings: List<DiaryEntry>
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CAUSE LIST GENERATOR",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CourtroomSlate,
                        fontFamily = FontFamily.Serif
                    )
                )
                Text(
                    text = "High Court official formatted daily print register",
                    style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.5f))
                )
            }

            Button(
                onClick = {
                    Toast.makeText(context, "Legal Cause List PDF Export dispatched successfully!", Toast.LENGTH_LONG).show()
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JudiciaryNavy,
                    contentColor = JudiciaryGold
                )
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Export")
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Export List", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))

        // Document Canvas Plaque Mimicking Traditional Parchment
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFCF7)),
            border = BorderStroke(1.dp, Color(0xFFD4C9A8)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Official Legal Header
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ScalesOfJusticeIcon(modifier = Modifier.size(36.dp), color = CourtroomSlate)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "IN THE HIGH COURT OF JUSTICE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = CourtroomSlate,
                                fontFamily = FontFamily.Serif,
                                letterSpacing = 2.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "DAILY CAUSE LIST / LEGAL REGISTRY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CourtroomSlate,
                                letterSpacing = 1.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = CourtroomSlate.copy(alpha = 0.4f), thickness = 2.dp)
                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "SESSION SITTING DATE:  ${formatDateNice(selectedDate).uppercase()}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = CourtroomSlate,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Divider(color = CourtroomSlate.copy(alpha = 0.4f), thickness = 1.dp)
                    }
                }

                // Listing rows
                if (hearings.isEmpty()) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp)
                        ) {
                            Text(
                                text = "--- COURT SITTING ADJOURNED IN RECESS ---",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LegalCrimson,
                                    fontFamily = FontFamily.Serif
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "NO SITTING SUITS ARE SCHEDULED FOR THE AFOREMENTIONED DATE AT SITTING CHAMBERS.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CourtroomSlate.copy(alpha = 0.6f),
                                    fontFamily = FontFamily.Serif
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(hearings.zip(1..hearings.size)) { (entry, index) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "SUIT NO. $index :  ${entry.caseDocketNumber} (${entry.hearingTime})",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CourtroomSlate,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            
                            Text(
                                text = "TITLE:  ${entry.caseTitle}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CourtroomSlate,
                                    fontFamily = FontFamily.Serif
                                )
                            )

                            Text(
                                text = "STAGE OF MATTERS:  ${entry.purpose.uppercase()}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = CourtroomSlate.copy(alpha = 0.8f),
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            )

                            Text(
                                text = "COUNSEL PRESENT:  ${entry.counselAppearances.ifEmpty { "Pleadings filed in chambers" }}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    color = CourtroomSlate.copy(alpha = 0.7f),
                                    fontFamily = FontFamily.Serif
                                )
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = CourtroomSlate.copy(alpha = 0.15f))
                        }
                    }
                }

                // Official Legal Signature sign-off footer
                item {
                    Spacer(modifier = Modifier.height(30.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "BY ORDER OF THE CHIEF JUDGE OF THE COURT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CourtroomSlate.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                        )
                        Spacer(modifier = Modifier.height(40.dp))
                        Divider(
                            color = CourtroomSlate,
                            thickness = 1.dp,
                            modifier = Modifier.width(180.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "CHIEF REGISTRAR, HIGH COURT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CourtroomSlate,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            ),
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                }
            }
        }
    }
}


// ======================== COMPONENT: EMPTY STATE WIDGET ========================
@Composable
fun EmptyStateWidget(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CourtroomSlate.copy(alpha = 0.03f))
            .padding(26.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Empty",
                tint = CourtroomSlate.copy(alpha = 0.3f),
                modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CourtroomSlate.copy(alpha = 0.8f)
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = CourtroomSlate.copy(alpha = 0.5f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}


// ======================== MODAL DIALOG: FILE SUIT ========================
@Composable
fun AddCaseDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        docketNumber: String,
        title: String,
        judgeName: String,
        courtroom: String,
        caseType: String,
        plaintiff: String,
        defendant: String
    ) -> Unit
) {
    var docketNumber by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var plaintiff by remember { mutableStateOf("") }
    var defendant by remember { mutableStateOf("") }
    var judgeName by remember { mutableStateOf("Hon. Justice Evelyn Sterling") }
    var courtroom by remember { mutableStateOf("High Courtroom 1") }
    var caseType by remember { mutableStateOf("Constitutional") }

    val caseTypes = listOf("Constitutional", "Appellate", "Criminal", "Civil", "Commercial")
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "FILE LITIGATION SUIT",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = JudiciaryNavy,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Text(
                        text = "Assign suit to the High Court archives ledger",
                        style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.6f))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Divider()
                }

                item {
                    OutlinedTextField(
                        value = docketNumber,
                        onValueChange = { docketNumber = it },
                        label = { Text("Docket Suit ID (e.g. HCJ/LD/2026/CV/045)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Case Legal Title (e.g. State v. Nelson)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = plaintiff,
                        onValueChange = { plaintiff = it },
                        label = { Text("Pleading Plaintiff / Applicant") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = defendant,
                        onValueChange = { defendant = it },
                        label = { Text("Respondent Defendant") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = judgeName,
                        onValueChange = { judgeName = it },
                        label = { Text("Presiding High Court Judge") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = courtroom,
                        onValueChange = { courtroom = it },
                        label = { Text("Room / Sitting Division") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    Text(text = "SUIT CLASSIFICATION:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = CourtroomSlate))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(caseTypes) { type ->
                            val isSelected = caseType == type
                            OutlinedCard(
                                modifier = Modifier.clickable { caseType = type },
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = if (isSelected) JudiciaryNavy else Color.White
                                ),
                                border = BorderStroke(1.dp, if (isSelected) JudiciaryGold else CourtroomSlate.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = type,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else CourtroomSlate,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = "Annul/Cancel", color = LegalCrimson)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                if (docketNumber.isNotEmpty() && title.isNotEmpty() && plaintiff.isNotEmpty() && defendant.isNotEmpty()) {
                                    onConfirm(docketNumber, title, judgeName, courtroom, caseType, plaintiff, defendant)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JudiciaryNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "File Court Suit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// ======================== MODAL DIALOG: RECORD HEARING / ADJOURN ========================
@Composable
fun AddHearingDialog(
    courtCase: CourtCase,
    selectedDate: String,
    onDismiss: () -> Unit,
    onConfirm: (
        hearingDate: String,
        hearingTime: String,
        purpose: String,
        judgeNotes: String,
        counselAppearances: String,
        nextHearingDate: String?,
        nextHearingPurpose: String?
    ) -> Unit
) {
    var dateString by remember { mutableStateOf(selectedDate) }
    var timeString by remember { mutableStateOf("09:00 AM") }
    var purpose by remember { mutableStateOf("Mention") }
    var notes by remember { mutableStateOf("") }
    var counsel by remember { mutableStateOf("") }
    
    // Adjournment check
    var isAdjourned by remember { mutableStateOf(false) }
    var nextDateString by remember { mutableStateOf("") }
    var nextPurpose by remember { mutableStateOf("Trial Continuation") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "RECORD HEARING DIARY LOG",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = JudiciaryNavy,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Text(
                        text = "Record trial details for: ${courtCase.docketNumber}",
                        style = MaterialTheme.typography.bodySmall.copy(color = CourtroomSlate.copy(alpha = 0.6f))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Divider()
                }

                item {
                    Text(
                        text = "Active Case: ${courtCase.title}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = dateString,
                        onValueChange = { dateString = it },
                        label = { Text("Hearing Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = timeString,
                        onValueChange = { timeString = it },
                        label = { Text("Hearing Time (e.g. 10:30 AM)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { purpose = it },
                        label = { Text("Purpose (e.g. Arraignment, Motion, Judgement)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = counsel,
                        onValueChange = { counsel = it },
                        label = { Text("Counsel Appearances") },
                        placeholder = { Text("e.g. A. B. Smith KC for the Plaintiff...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Registrar / Judge's Sitting Minutes") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                    )
                }

                // ADJOURNMENT SUBFIELD
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isAdjourned,
                            onCheckedChange = { isAdjourned = it },
                            colors = CheckboxDefaults.colors(checkedColor = JudiciaryNavy)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Declare Sitting Adjourned?", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = LegalCrimson))
                    }
                }

                if (isAdjourned) {
                    item {
                        OutlinedTextField(
                            value = nextDateString,
                            onValueChange = { nextDateString = it },
                            label = { Text("Adjourned Until (YYYY-MM-DD)") },
                            placeholder = { Text("e.g. 2026-06-15") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = nextPurpose,
                            onValueChange = { nextPurpose = it },
                            label = { Text("Adjournment Purpose / Mention") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = JudiciaryGold)
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = "Annul", color = LegalCrimson)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                if (dateString.isNotEmpty() && timeString.isNotEmpty() && purpose.isNotEmpty()) {
                                    onConfirm(
                                        dateString,
                                        timeString,
                                        purpose,
                                        notes,
                                        counsel,
                                        if (isAdjourned) nextDateString else null,
                                        if (isAdjourned) nextPurpose else null
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = JudiciaryNavy, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "Commit Diary Entry", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


// Date formatter helper function
fun formatDateNice(dateStr: String): String {
    return try {
        // Parse dateStr "YYYY-MM-DD"
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = parser.parse(dateStr)
        if (date != null) {
            val formatter = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
            formatter.format(date)
        } else {
            dateStr
        }
    } catch (e: Exception) {
        dateStr
    }
}
