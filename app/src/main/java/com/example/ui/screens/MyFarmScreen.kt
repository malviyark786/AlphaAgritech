package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmActivity
import com.example.data.model.FarmExpense
import com.example.data.model.FarmPlot
import com.example.data.model.UiState
import com.example.data.weather.DistrictWeatherReport
import com.example.domain.FarmAdvisoryEngine
import com.example.domain.FarmingCalculatorEngine
import com.example.domain.LandUnit
import com.example.domain.SpraySuitabilityLevel
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.components.sanitizeDecimalInput
import com.example.ui.components.todayIsoDate
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer

@Composable
fun MyFarmScreen(
    language: AppLanguage,
    plotsState: UiState<List<FarmPlot>>,
    expensesState: UiState<List<FarmExpense>>,
    activitiesState: UiState<List<FarmActivity>>,
    weatherState: UiState<DistrictWeatherReport> = UiState.Loading,
    onSavePlot: (FarmPlot, () -> Unit) -> Unit,
    onDeletePlot: (String) -> Unit,
    onAddExpense: (FarmExpense, () -> Unit) -> Unit,
    onDeleteExpense: (FarmExpense) -> Unit,
    onAddActivity: (FarmActivity, () -> Unit) -> Unit,
    onGenerateStageReminders: (List<FarmActivity>, () -> Unit) -> Unit = { _, done -> done() },
    onToggleActivity: (String, Boolean) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val isEn = language == AppLanguage.EN
    val today = remember { todayIsoDate() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var calendarFilter by remember { mutableIntStateOf(0) } // 0 = Pending, 1 = All, 2 = Completed
    var editingPlot by remember { mutableStateOf<FarmPlot?>(null) }
    var showPlotDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var pendingDeletePlot by remember { mutableStateOf<FarmPlot?>(null) }

    val plots = (plotsState as? UiState.Success)?.data.orEmpty()
    val expenses = (expensesState as? UiState.Success)?.data.orEmpty()
    val activities = (activitiesState as? UiState.Success)?.data.orEmpty()

    val plotIds = remember(plots) { plots.map { it.id }.toSet() }
    val totalExpenses = remember(plots, expenses, plotIds) {
        plots.sumOf { it.totalExpenses } + expenses.filter { it.plotId !in plotIds }.sumOf { it.amountInr }
    }
    val totalIncome = remember(plots) { plots.sumOf { it.computedIncome } }
    val totalProfit = totalIncome - totalExpenses

    val pendingCount = remember(activities) { activities.count { !it.completed } }
    val filteredActivities = remember(activities, calendarFilter) {
        when (calendarFilter) {
            0 -> FarmAdvisoryEngine.prioritizeUpcomingActivities(activities)
            2 -> activities.filter { it.completed }
            else -> FarmAdvisoryEngine.prioritizeUpcomingActivities(activities) + activities.filter { it.completed }
        }
    }

    val sprayAdvisory = remember(weatherState) {
        (weatherState as? UiState.Success)?.data?.let { FarmAdvisoryEngine.evaluateSprayAdvisory(it) }
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "मेरा खेत (निजी रिकॉर्ड)", "My Farm Records"),
                subtitle = tr(language, "केवल आपके खाते में सुरक्षित", "Private to your account"),
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> {
                            editingPlot = null
                            showPlotDialog = true
                        }
                        1 -> showExpenseDialog = true
                        2 -> showActivityDialog = true
                    }
                },
                containerColor = FieldGreen,
                contentColor = Color.White,
                modifier = Modifier.testTag("my_farm_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Farm Record")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // One-line farmer-friendly guide explaining what My Farm Records does
            Surface(
                color = MintSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                    .testTag("my_farm_tool_intro")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(
                            language,
                            "यहाँ अपने खेतों, बुवाई-कटाई, खेती खर्च, फसल चरण रिमाइंडर और शुद्ध मुनाफे का निजी हिसाब रखें।",
                            "Use this tool to privately track your farm plots, expenses, auto crop-stage reminders, and net profit in one place."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Financial Profit Summary Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(ForestGreen, FieldGreen)))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStat(tr(language, "कुल खर्च", "Expenses"), FarmingCalculatorEngine.formatInr(totalExpenses))
                        SummaryStat(tr(language, "अनुमानित आय", "Income"), FarmingCalculatorEngine.formatInr(totalIncome))
                        SummaryStat(tr(language, "शुद्ध लाभ", "Est. Profit"), FarmingCalculatorEngine.formatInr(totalProfit))
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(tr(language, "खेत (${plots.size})", "Plots (${plots.size})")) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(tr(language, "खर्च (${expenses.size})", "Expenses (${expenses.size})")) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            if (pendingCount > 0) tr(language, "कैलेंडर ($pendingCount)", "Calendar ($pendingCount)")
                            else tr(language, "कैलेंडर (${activities.size})", "Calendar (${activities.size})")
                        )
                    }
                )
            }

            when (selectedTab) {
                0 -> {
                    when (plotsState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is UiState.Error -> EmptyStateCard(Icons.Default.Agriculture, "Error", plotsState.message, Modifier.padding(16.dp))
                        is UiState.Success -> {
                            if (plots.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.Default.Agriculture,
                                    title = tr(language, "अभी कोई खेत नहीं जोड़ा गया", "No farm plots yet"),
                                    subtitle = tr(language, "नीचे + बटन दबाकर अपना पहला खेत व फसल जोड़ें", "Tap the + button below to add your first farm plot"),
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(plots, key = { it.id }) { plot ->
                                        val hasScheduledTasks = activities.any { it.plotId == plot.id }
                                        FarmPlotCard(
                                            plot = plot,
                                            todayIso = today,
                                            hasScheduledTasks = hasScheduledTasks,
                                            language = language,
                                            onGenerateReminders = {
                                                val reminders = FarmAdvisoryEngine.generateCropStageReminders(plot, isEn)
                                                onGenerateStageReminders(reminders) { selectedTab = 2 }
                                            },
                                            onEdit = {
                                                editingPlot = plot
                                                showPlotDialog = true
                                            },
                                            onDelete = { pendingDeletePlot = plot }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    when (expensesState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is UiState.Error -> EmptyStateCard(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = tr(language, "खर्च लोड नहीं हुए", "Unable to load expenses"),
                            subtitle = expensesState.message,
                            modifier = Modifier.padding(16.dp)
                        )
                        is UiState.Success -> {
                            if (expenses.isEmpty()) {
                                EmptyStateCard(
                                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                                    title = tr(language, "कोई खर्च रिकॉर्ड नहीं", "No expenses recorded"),
                                    subtitle = tr(language, "बीज, खाद, सिंचाई व मज़दूरी का खर्च जोड़ने हेतु + दबाएं", "Tap + to log seed, fertilizer, irrigation, or labor expenses"),
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(expenses, key = { it.id }) { exp ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${exp.category} • ${exp.plotName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(exp.dateText + (exp.note?.let { " • $it" } ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Text(
                                                    FarmingCalculatorEngine.formatInr(exp.amountInr),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = ForestGreen
                                                )
                                                IconButton(onClick = { onDeleteExpense(exp) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete expense", tint = AlertRed)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    when (activitiesState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is UiState.Error -> EmptyStateCard(
                            icon = Icons.Default.CalendarMonth,
                            title = tr(language, "कैलेंडर लोड नहीं हुआ", "Unable to load activities"),
                            subtitle = activitiesState.message,
                            modifier = Modifier.padding(16.dp)
                        )
                        is UiState.Success -> {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (sprayAdvisory != null) {
                                    item(key = "calendar_spray_alert") {
                                        val (bg, fg) = when (sprayAdvisory.level) {
                                            SpraySuitabilityLevel.IDEAL -> MintSurface to ForestGreen
                                            SpraySuitabilityLevel.CAUTION -> HarvestGoldContainer to DeepAmber
                                            SpraySuitabilityLevel.AVOID -> AlertRedContainer to AlertRed
                                        }
                                        Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Schedule, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "${if (isEn) sprayAdvisory.badgeEn else sprayAdvisory.badgeHi} • ${if (isEn) sprayAdvisory.bestWindowEn else sprayAdvisory.bestWindowHi}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = fg
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "calendar_filter_row") {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(
                                                selected = calendarFilter == 0,
                                                onClick = { calendarFilter = 0 },
                                                label = { Text(tr(language, "बाकी कार्य ($pendingCount)", "Pending ($pendingCount)")) }
                                            )
                                        }
                                        item {
                                            FilterChip(
                                                selected = calendarFilter == 1,
                                                onClick = { calendarFilter = 1 },
                                                label = { Text(tr(language, "सभी (${activities.size})", "All (${activities.size})")) }
                                            )
                                        }
                                        item {
                                            FilterChip(
                                                selected = calendarFilter == 2,
                                                onClick = { calendarFilter = 2 },
                                                label = { Text(tr(language, "पूर्ण (${activities.size - pendingCount})", "Done (${activities.size - pendingCount})")) }
                                            )
                                        }
                                    }
                                }

                                if (filteredActivities.isEmpty()) {
                                    item(key = "calendar_empty") {
                                        EmptyStateCard(
                                            icon = Icons.Default.CalendarMonth,
                                            title = tr(language, "कोई फसल कार्य शेष नहीं", "No matching crop tasks"),
                                            subtitle = tr(
                                                language,
                                                "खेत टैब में 'चरण रिमाइंडर जोड़ें' दबाएं या नया कार्य जोड़ने हेतु + दबाएं।",
                                                "Tap 'Auto Stage Reminders' on any plot or tap + to schedule a new task."
                                            )
                                        )
                                    }
                                } else {
                                    items(filteredActivities, key = { it.id }) { act ->
                                        val isSprayCaution = act.activityType == "PEST_CONTROL" &&
                                            !act.completed &&
                                            sprayAdvisory?.level == SpraySuitabilityLevel.AVOID
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSprayCaution) AlertRed.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(onClick = { onToggleActivity(act.id, !act.completed) }) {
                                                    Icon(
                                                        imageVector = if (act.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                        contentDescription = "Toggle done",
                                                        tint = if (act.completed) FieldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(act.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        "${act.activityType} • ${act.plotName} • ${act.dateText}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    if (!act.quantityOrDetail.isNullOrBlank()) {
                                                        Text(act.quantityOrDetail, style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                                    }
                                                    if (!act.notes.isNullOrBlank()) {
                                                        Text(act.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    if (isSprayCaution) {
                                                        InfoBadge(
                                                            text = tr(language, "आज मौसम के कारण स्प्रे टालें", "Weather alert: postpone spray today"),
                                                            containerColor = AlertRedContainer,
                                                            contentColor = AlertRed
                                                        )
                                                    }
                                                }
                                                IconButton(onClick = { onDeleteActivity(act.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete activity", tint = AlertRed)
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
        }
    }

    if (showPlotDialog) {
        FarmPlotDialog(
            language = language,
            initial = editingPlot,
            onDismiss = { showPlotDialog = false },
            onSave = { plot ->
                onSavePlot(plot) { showPlotDialog = false }
            }
        )
    }

    if (showExpenseDialog) {
        FarmExpenseDialog(
            language = language,
            plots = plots,
            onDismiss = { showExpenseDialog = false },
            onSave = { exp ->
                onAddExpense(exp) { showExpenseDialog = false }
            }
        )
    }

    if (showActivityDialog) {
        FarmActivityDialog(
            language = language,
            plots = plots,
            onDismiss = { showActivityDialog = false },
            onSave = { act ->
                onAddActivity(act) { showActivityDialog = false }
            }
        )
    }

    pendingDeletePlot?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeletePlot = null },
            title = { Text(tr(language, "खेत रिकॉर्ड हटाएं?", "Delete Farm Plot?")) },
            text = {
                Text(
                    tr(
                        language,
                        "क्या आप '${target.plotName}' (${target.cropName}) को स्थायी रूप से हटाना चाहते हैं?",
                        "Are you sure you want to permanently delete '${target.plotName}' (${target.cropName})?"
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlot(target.id)
                        pendingDeletePlot = null
                    }
                ) {
                    Text(tr(language, "हटाएं", "Delete"), color = AlertRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePlot = null }) {
                    Text(tr(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun FarmPlotCard(
    plot: FarmPlot,
    todayIso: String,
    hasScheduledTasks: Boolean,
    language: AppLanguage,
    onGenerateReminders: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val stage = remember(plot.sowingDate, plot.cropName, todayIso) {
        FarmAdvisoryEngine.describeCropStage(plot, todayIso)
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("farm_plot_card_${plot.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(plot.plotName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${plot.cropName} • ${plot.landArea} ${plot.landUnit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit plot") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete plot", tint = AlertRed) }
                }
            }
            if (stage != null) {
                Surface(color = SkyBlueContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = if (isEn) stage.stageTitleEn else stage.stageTitleHi,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SkyBlue
                        )
                        Text(
                            text = "${tr(language, "अगला चरण", "Next milestone")}: ${if (isEn) stage.nextMilestoneEn else stage.nextMilestoneHi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge("${tr(language, "बुवाई", "Sowing")}: ${plot.sowingDate}", MintSurface, ForestGreen)
                InfoBadge("${tr(language, "कटाई", "Harvest")}: ${plot.expectedHarvestDate}", HarvestGoldContainer, MaterialTheme.colorScheme.onSecondaryContainer)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${tr(language, "खर्च", "Cost")}: ${FarmingCalculatorEngine.formatInr(plot.totalExpenses)}", style = MaterialTheme.typography.bodySmall)
                Text("${tr(language, "आय", "Income")}: ${FarmingCalculatorEngine.formatInr(plot.computedIncome)}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "${tr(language, "लाभ", "Profit")}: ${FarmingCalculatorEngine.formatInr(plot.netProfit)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (plot.netProfit >= 0) ForestGreen else AlertRed
                )
            }
            if (!plot.notes.isNullOrBlank()) {
                Text(
                    text = plot.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onGenerateReminders,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auto_stage_reminders_${plot.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (hasScheduledTasks) {
                        tr(language, "फसल चरण रिमाइंडर फिर से जोड़ें", "Add Crop Stage Reminders Again")
                    } else {
                        tr(language, "स्वचालित फसल चरण रिमाइंडर जोड़ें", "Auto-Add Crop Stage Reminders")
                    },
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun FarmPlotDialog(
    language: AppLanguage,
    initial: FarmPlot?,
    onDismiss: () -> Unit,
    onSave: (FarmPlot) -> Unit
) {
    val dialogKey = initial?.id ?: "new"
    val today = remember { todayIsoDate() }
    var plotName by remember(dialogKey) { mutableStateOf(initial?.plotName ?: "") }
    var cropName by remember(dialogKey) { mutableStateOf(initial?.cropName ?: "") }
    var areaText by remember(dialogKey) { mutableStateOf(initial?.landArea?.takeIf { it > 0 }?.toString() ?: "2") }
    var unit by remember(dialogKey) { mutableStateOf(LandUnit.fromCode(initial?.landUnit)) }
    var sowingDate by remember(dialogKey) { mutableStateOf(initial?.sowingDate?.ifBlank { today } ?: today) }
    var harvestDate by remember(dialogKey) { mutableStateOf(initial?.expectedHarvestDate?.ifBlank { today } ?: today) }
    var harvestQty by remember(dialogKey) { mutableStateOf(initial?.harvestQuantityQtl?.takeIf { it > 0 }?.toString() ?: "35") }
    var sellingPrice by remember(dialogKey) { mutableStateOf(initial?.sellingPricePerQtl?.takeIf { it > 0 }?.toString() ?: "2400") }
    var expenses by remember(dialogKey) { mutableStateOf(initial?.totalExpenses?.takeIf { it > 0 }?.toString() ?: "28000") }
    var notes by remember(dialogKey) { mutableStateOf(initial?.notes.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, if (initial == null) "नया खेत जोड़ें" else "खेत संपादित करें", if (initial == null) "Add Farm Plot" else "Edit Farm Plot")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = plotName, onValueChange = { plotName = it; errorMsg = null }, label = { Text(tr(language, "खेत का नाम *", "Plot Name *")) }, singleLine = true, modifier = Modifier.testTag("plot_name_input"))
                OutlinedTextField(value = cropName, onValueChange = { cropName = it; errorMsg = null }, label = { Text(tr(language, "फसल का नाम *", "Crop Name *")) }, singleLine = true, modifier = Modifier.testTag("plot_crop_input"))
                OutlinedTextField(value = areaText, onValueChange = { areaText = sanitizeDecimalInput(it) }, label = { Text(tr(language, "क्षेत्रफल", "Land Area")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(LandUnit.entries, key = { it.code }) { u ->
                        FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.code) })
                    }
                }
                OutlinedTextField(value = sowingDate, onValueChange = { sowingDate = it }, label = { Text(tr(language, "बुवाई तिथि (YYYY-MM-DD)", "Sowing Date (YYYY-MM-DD)")) }, singleLine = true)
                OutlinedTextField(value = harvestDate, onValueChange = { harvestDate = it }, label = { Text(tr(language, "अनुमानित कटाई तिथि", "Expected Harvest Date")) }, singleLine = true)
                OutlinedTextField(value = expenses, onValueChange = { expenses = sanitizeDecimalInput(it) }, label = { Text(tr(language, "कुल खर्च (₹)", "Total Expenses (₹)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = harvestQty, onValueChange = { harvestQty = sanitizeDecimalInput(it) }, label = { Text(tr(language, "उपज मात्रा (क्विंटल)", "Harvest Quantity (Qtl)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = sellingPrice, onValueChange = { sellingPrice = sanitizeDecimalInput(it) }, label = { Text(tr(language, "बिक्री भाव (₹/क्विंटल)", "Selling Price (₹/Qtl)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it.take(500) }, label = { Text(tr(language, "नोट्स (वैकल्पिक)", "Notes (Optional)")) }, minLines = 2)
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        plotName.isBlank() -> errorMsg = tr(language, "कृपया खेत का नाम दर्ज करें", "Please enter a plot name")
                        cropName.isBlank() -> errorMsg = tr(language, "कृपया फसल का नाम दर्ज करें", "Please enter a crop name")
                        else -> {
                            val qty = harvestQty.toDoubleOrNull() ?: 0.0
                            val price = sellingPrice.toDoubleOrNull() ?: 0.0
                            onSave(
                                FarmPlot(
                                    id = initial?.id ?: "",
                                    plotName = plotName.trim(),
                                    landArea = (areaText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.01),
                                    landUnit = unit.code,
                                    cropName = cropName.trim(),
                                    sowingDate = sowingDate.trim().ifBlank { today },
                                    expectedHarvestDate = harvestDate.trim().ifBlank { today },
                                    harvestQuantityQtl = qty,
                                    sellingPricePerQtl = price,
                                    totalExpenses = expenses.toDoubleOrNull() ?: 0.0,
                                    estimatedIncome = qty * price,
                                    notes = notes.trim().ifBlank { null }
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.testTag("confirm_save_plot_button")
            ) {
                Text(tr(language, "सहेजें", "Save"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } }
    )
}

@Composable
private fun FarmExpenseDialog(
    language: AppLanguage,
    plots: List<FarmPlot>,
    onDismiss: () -> Unit,
    onSave: (FarmExpense) -> Unit
) {
    val today = remember { todayIsoDate() }
    var selectedPlot by remember(plots) { mutableStateOf(plots.firstOrNull()) }
    var category by remember { mutableStateOf("FERTILIZER") }
    var amountText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(today) }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val categories = remember { listOf("SEEDS", "FERTILIZER", "IRRIGATION", "LABOR", "MACHINERY", "PESTICIDE", "OTHER") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "नया खर्च जोड़ें", "Add Farm Expense")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (plots.isNotEmpty()) {
                    Text(tr(language, "खेत चुनें", "Select Plot"), style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(plots, key = { it.id }) { p ->
                            FilterChip(selected = selectedPlot?.id == p.id, onClick = { selectedPlot = p }, label = { Text(p.plotName) })
                        }
                    }
                }
                Text(tr(language, "श्रेणी", "Category"), style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories, key = { it }) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = amountText, onValueChange = { amountText = sanitizeDecimalInput(it); errorMsg = null }, label = { Text(tr(language, "राशि (₹) *", "Amount (₹) *")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text(tr(language, "तिथि", "Date")) }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(tr(language, "विवरण (वैकल्पिक)", "Note (Optional)")) }, singleLine = true)
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (amt <= 0.0) {
                    errorMsg = tr(language, "कृपया सही राशि दर्ज करें", "Please enter a valid amount greater than 0")
                } else {
                    onSave(
                        FarmExpense(
                            plotId = selectedPlot?.id ?: "general",
                            plotName = selectedPlot?.plotName ?: "General Farm",
                            category = category,
                            amountInr = amt,
                            dateText = dateText.trim().ifBlank { today },
                            note = note.trim().ifBlank { null }
                        )
                    )
                }
            }) { Text(tr(language, "जोड़ें", "Add")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } }
    )
}

@Composable
private fun FarmActivityDialog(
    language: AppLanguage,
    plots: List<FarmPlot>,
    onDismiss: () -> Unit,
    onSave: (FarmActivity) -> Unit
) {
    val today = remember { todayIsoDate() }
    var selectedPlot by remember(plots) { mutableStateOf(plots.firstOrNull()) }
    var actType by remember { mutableStateOf("IRRIGATION") }
    var title by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(today) }
    var detail by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val types = remember { listOf("SOWING", "FERTILIZER", "IRRIGATION", "PEST_CONTROL", "HARVEST", "OTHER") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "फसल गतिविधि जोड़ें", "Add Crop Activity")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (plots.isNotEmpty()) {
                    Text(tr(language, "खेत चुनें", "Select Plot"), style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(plots, key = { it.id }) { p ->
                            FilterChip(selected = selectedPlot?.id == p.id, onClick = { selectedPlot = p }, label = { Text(p.plotName) })
                        }
                    }
                }
                Text(tr(language, "गतिविधि प्रकार", "Activity Type"), style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(types, key = { it }) { t ->
                        FilterChip(selected = actType == t, onClick = { actType = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it; errorMsg = null }, label = { Text(tr(language, "गतिविधि शीर्षक *", "Activity Title *")) }, singleLine = true)
                OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text(tr(language, "तिथि", "Date")) }, singleLine = true)
                OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text(tr(language, "मात्रा / विवरण (जैसे 2 बोरी यूरिया)", "Quantity / Detail")) }, singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it.take(400) }, label = { Text(tr(language, "अतिरिक्त नोट्स (वैकल्पिक)", "Notes (Optional)")) }, minLines = 2)
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) {
                    errorMsg = tr(language, "कृपया गतिविधि का शीर्षक दर्ज करें", "Please enter an activity title")
                } else {
                    onSave(
                        FarmActivity(
                            plotId = selectedPlot?.id ?: "general",
                            plotName = selectedPlot?.plotName ?: "My Farm",
                            activityType = actType,
                            title = title.trim(),
                            dateText = dateText.trim().ifBlank { today },
                            quantityOrDetail = detail.trim().ifBlank { null },
                            notes = notes.trim().ifBlank { null },
                            completed = false
                        )
                    )
                }
            }) { Text(tr(language, "सहेजें", "Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } }
    )
}
