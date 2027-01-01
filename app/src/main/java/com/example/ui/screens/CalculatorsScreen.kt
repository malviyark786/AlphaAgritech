package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmActivity
import com.example.data.model.FarmExpense
import com.example.data.model.FarmPlot
import com.example.data.model.MandiPrice
import com.example.data.model.SavedCalculation
import com.example.data.model.UiState
import com.example.domain.ActiveMarketLocation
import com.example.domain.FarmingCalculatorEngine
import com.example.domain.LandUnit
import com.example.domain.MarketLocationSource
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KisanTopBar
import com.example.ui.components.sanitizeDecimalInput
import com.example.ui.components.todayIsoDate
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.MintSurface
import java.util.Locale

private enum class CalculatorTab(val titleHi: String, val titleEn: String) {
    REVENUE_PROFIT("आय व लाभ", "Revenue & Profit"),
    LAND("भूमि इकाई", "Land Area"),
    SEED("बीज मात्रा", "Seed"),
    FERTILIZER("खाद / NPK", "Fertilizer"),
    IRRIGATION("सिंचाई जल", "Irrigation"),
    EXPENSE("खेती खर्च", "Expenses"),
    INCOME("फसल आय", "Crop Income"),
    PROFIT_LOSS("लाभ-हानि", "Profit & Loss"),
    SAVED("सहेजे गए", "Saved")
}

private sealed interface CalculatorFarmDraft {
    data class ExpenseDraft(
        val category: String,
        val amountInr: Double,
        val note: String
    ) : CalculatorFarmDraft

    data class ActivityDraft(
        val activityType: String,
        val title: String,
        val quantityOrDetail: String,
        val notes: String
    ) : CalculatorFarmDraft

    data class PlotDraft(
        val landArea: Double,
        val landUnit: LandUnit,
        val cropName: String = "",
        val harvestQuantityQtl: Double = 0.0,
        val sellingPricePerQtl: Double = 0.0,
        val totalExpenses: Double = 0.0,
        val notes: String = ""
    ) : CalculatorFarmDraft
}

@Composable
fun CalculatorsScreen(
    language: AppLanguage,
    savedCalcsState: UiState<List<SavedCalculation>>,
    farmPlots: List<FarmPlot> = emptyList(),
    mandiPrices: List<MandiPrice> = emptyList(),
    activeLocation: ActiveMarketLocation = ActiveMarketLocation(source = MarketLocationSource.ALL_INDIA),
    onSaveCalculation: (SavedCalculation) -> Unit,
    onDeleteCalculation: (String) -> Unit,
    onLogExpenseToFarm: (FarmExpense, () -> Unit) -> Unit = { _, done -> done() },
    onAddActivityToFarm: (FarmActivity, () -> Unit) -> Unit = { _, done -> done() },
    onSavePlotToFarm: (FarmPlot, () -> Unit) -> Unit = { _, done -> done() },
    onBack: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    var activeTab by remember { mutableStateOf(CalculatorTab.REVENUE_PROFIT) }
    var selectedUnit by remember { mutableStateOf(LandUnit.ACRE) }
    var activeDraft by remember { mutableStateOf<CalculatorFarmDraft?>(null) }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "कृषि कैलकुलेटर (8 उपकरण)", "Farming Calculators"),
                subtitle = tr(language, "गणना सीधे 'मेरा खेत' में सहेजें", "Send results directly to My Farm"),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CalculatorTab.entries, key = { it.name }) { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        leadingIcon = if (tab == CalculatorTab.SAVED) {
                            { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(if (isEn) tab.titleEn else tab.titleHi) },
                        modifier = Modifier.testTag("calc_tab_${tab.name.lowercase()}")
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (activeTab != CalculatorTab.PROFIT_LOSS && activeTab != CalculatorTab.SAVED) {
                    item {
                        Text(
                            text = tr(language, "भूमि की इकाई चुनें", "Select Land Unit"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LandUnit.entries, key = { it.code }) { unit ->
                                FilterChip(
                                    selected = selectedUnit == unit,
                                    onClick = { selectedUnit = unit },
                                    label = { Text(if (isEn) unit.labelEn else unit.labelHi) }
                                )
                            }
                        }
                    }
                }

                when (activeTab) {
                    CalculatorTab.REVENUE_PROFIT -> item {
                        CropRevenueProfitCard(
                            language = language,
                            unit = selectedUnit,
                            mandiPrices = mandiPrices,
                            activeLocation = activeLocation,
                            onSave = onSaveCalculation,
                            onPushPlotToFarm = { cropName, landArea, landUnit, harvestQty, pricePerQtl, totalExp, notes ->
                                activeDraft = CalculatorFarmDraft.PlotDraft(
                                    landArea = landArea,
                                    landUnit = landUnit,
                                    cropName = cropName,
                                    harvestQuantityQtl = harvestQty,
                                    sellingPricePerQtl = pricePerQtl,
                                    totalExpenses = totalExp,
                                    notes = notes
                                )
                            }
                        )
                    }
                    CalculatorTab.LAND -> item {
                        LandConverterCard(language, selectedUnit, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.SEED -> item {
                        SeedCalculatorCard(language, selectedUnit, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.FERTILIZER -> item {
                        FertilizerCalculatorCard(language, selectedUnit, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.IRRIGATION -> item {
                        IrrigationCalculatorCard(language, selectedUnit, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.EXPENSE -> item {
                        ExpenseCalculatorCard(language, selectedUnit, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.INCOME -> item {
                        IncomeCalculatorCard(language, selectedUnit, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.PROFIT_LOSS -> item {
                        ProfitLossCalculatorCard(language, onSaveCalculation) { draft -> activeDraft = draft }
                    }
                    CalculatorTab.SAVED -> {
                        when (savedCalcsState) {
                            is UiState.Loading -> item(key = "saved_loading") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                            is UiState.Error -> item(key = "saved_error") {
                                EmptyStateCard(
                                    icon = Icons.Default.Calculate,
                                    title = tr(language, "गणना लोड नहीं हो सकी", "Unable to load saved calculations"),
                                    subtitle = savedCalcsState.message
                                )
                            }
                            is UiState.Success -> {
                                val saved = savedCalcsState.data
                                if (saved.isEmpty()) {
                                    item(key = "saved_empty") {
                                        EmptyStateCard(
                                            icon = Icons.Default.Calculate,
                                            title = tr(language, "कोई सहेजी गई गणना नहीं", "No saved calculations yet"),
                                            subtitle = tr(language, "किसी भी कैलकुलेटर में 'परिणाम सहेजें' दबाएं", "Tap 'Save Result' in any calculator to keep records")
                                        )
                                    }
                                } else {
                                    items(saved, key = { it.id }) { item ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(item.inputsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(item.resultSummary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                }
                                                IconButton(onClick = { onDeleteCalculation(item.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertRed)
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

    // Direct Push-to-My-Farm Confirmation Dialog
    activeDraft?.let { draft ->
        SendToMyFarmDialog(
            language = language,
            draft = draft,
            farmPlots = farmPlots,
            onDismiss = { activeDraft = null },
            onLogExpense = { exp ->
                onLogExpenseToFarm(exp) { activeDraft = null }
            },
            onAddActivity = { act ->
                onAddActivityToFarm(act) { activeDraft = null }
            },
            onSavePlot = { plot ->
                onSavePlotToFarm(plot) { activeDraft = null }
            }
        )
    }
}

@Composable
private fun SendToMyFarmDialog(
    language: AppLanguage,
    draft: CalculatorFarmDraft,
    farmPlots: List<FarmPlot>,
    onDismiss: () -> Unit,
    onLogExpense: (FarmExpense) -> Unit,
    onAddActivity: (FarmActivity) -> Unit,
    onSavePlot: (FarmPlot) -> Unit
) {
    val today = remember { todayIsoDate() }
    var selectedPlot by remember(farmPlots) { mutableStateOf(farmPlots.firstOrNull()) }

    when (draft) {
        is CalculatorFarmDraft.ExpenseDraft -> {
            var amountText by remember(draft) { mutableStateOf(FarmingCalculatorEngine.format2(draft.amountInr)) }
            var note by remember(draft) { mutableStateOf(draft.note) }
            var dateText by remember { mutableStateOf(today) }
            var err by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(tr(language, "मेरे खेत में खर्च जोड़ें", "Log Expense to My Farm")) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (farmPlots.isNotEmpty()) {
                            Text(tr(language, "खेत चुनें", "Select Farm Plot"), style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(farmPlots, key = { it.id }) { p ->
                                    FilterChip(selected = selectedPlot?.id == p.id, onClick = { selectedPlot = p }, label = { Text(p.plotName) })
                                }
                            }
                        }
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = sanitizeDecimalInput(it); err = null },
                            label = { Text(tr(language, "राशि (₹) *", "Amount (₹) *")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text(tr(language, "तिथि", "Date")) }, singleLine = true)
                        OutlinedTextField(value = note, onValueChange = { note = it.take(300) }, label = { Text(tr(language, "विवरण", "Note")) }, minLines = 2)
                        if (!err.isNullOrBlank()) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0) {
                            err = tr(language, "सही राशि दर्ज करें", "Enter an amount greater than 0")
                        } else {
                            onLogExpense(
                                FarmExpense(
                                    plotId = selectedPlot?.id ?: "general",
                                    plotName = selectedPlot?.plotName ?: "General Farm",
                                    category = draft.category,
                                    amountInr = amt,
                                    dateText = dateText.trim().ifBlank { today },
                                    note = note.trim().ifBlank { null }
                                )
                            )
                        }
                    }) { Text(tr(language, "खर्च सहेजें", "Save Expense")) }
                },
                dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } }
            )
        }

        is CalculatorFarmDraft.ActivityDraft -> {
            var title by remember(draft) { mutableStateOf(draft.title) }
            var detail by remember(draft) { mutableStateOf(draft.quantityOrDetail) }
            var dateText by remember { mutableStateOf(today) }
            var notes by remember(draft) { mutableStateOf(draft.notes) }
            var err by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(tr(language, "खेत कैलेंडर में कार्य जोड़ें", "Schedule Task in My Farm")) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (farmPlots.isNotEmpty()) {
                            Text(tr(language, "खेत चुनें", "Select Farm Plot"), style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(farmPlots, key = { it.id }) { p ->
                                    FilterChip(selected = selectedPlot?.id == p.id, onClick = { selectedPlot = p }, label = { Text(p.plotName) })
                                }
                            }
                        }
                        OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text(tr(language, "कार्य शीर्षक *", "Task Title *")) }, singleLine = true)
                        OutlinedTextField(value = dateText, onValueChange = { dateText = it }, label = { Text(tr(language, "तिथि", "Scheduled Date")) }, singleLine = true)
                        OutlinedTextField(value = detail, onValueChange = { detail = it.take(160) }, label = { Text(tr(language, "मात्रा / विवरण", "Quantity / Detail")) }, singleLine = true)
                        OutlinedTextField(value = notes, onValueChange = { notes = it.take(400) }, label = { Text(tr(language, "नोट्स", "Notes")) }, minLines = 2)
                        if (!err.isNullOrBlank()) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (title.isBlank()) {
                            err = tr(language, "शीर्षक दर्ज करें", "Enter task title")
                        } else {
                            onAddActivity(
                                FarmActivity(
                                    plotId = selectedPlot?.id ?: "general",
                                    plotName = selectedPlot?.plotName ?: "My Farm",
                                    activityType = draft.activityType,
                                    title = title.trim(),
                                    dateText = dateText.trim().ifBlank { today },
                                    quantityOrDetail = detail.trim().ifBlank { null },
                                    notes = notes.trim().ifBlank { null },
                                    completed = false
                                )
                            )
                        }
                    }) { Text(tr(language, "कैलेंडर में जोड़ें", "Add Task")) }
                },
                dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } }
            )
        }

        is CalculatorFarmDraft.PlotDraft -> {
            var plotName by remember { mutableStateOf("") }
            var cropName by remember(draft) { mutableStateOf(draft.cropName) }
            var err by remember { mutableStateOf<String?>(null) }

            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(tr(language, "मेरे खेत में नया प्लॉट बनाएं", "Create Farm Plot from Result")) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = plotName, onValueChange = { plotName = it; err = null }, label = { Text(tr(language, "खेत का नाम *", "Plot Name *")) }, singleLine = true)
                        OutlinedTextField(value = cropName, onValueChange = { cropName = it; err = null }, label = { Text(tr(language, "फसल का नाम *", "Crop Name *")) }, singleLine = true)
                        Surface(color = MintSurface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "${tr(language, "क्षेत्रफल", "Area")}: ${FarmingCalculatorEngine.format2(draft.landArea)} ${draft.landUnit.code}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                if (draft.harvestQuantityQtl > 0) {
                                    Text(
                                        "${tr(language, "अनुमानित उपज", "Expected Yield")}: ${FarmingCalculatorEngine.format2(draft.harvestQuantityQtl)} Qtl @ ₹${draft.sellingPricePerQtl.toInt()}/Qtl",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreen
                                    )
                                }
                                if (draft.totalExpenses > 0) {
                                    Text(
                                        "${tr(language, "कुल खर्च", "Total Cost")}: ${FarmingCalculatorEngine.formatInr(draft.totalExpenses)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForestGreen
                                    )
                                }
                            }
                        }
                        if (!err.isNullOrBlank()) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        when {
                            plotName.isBlank() -> err = tr(language, "खेत का नाम दर्ज करें", "Enter plot name")
                            cropName.isBlank() -> err = tr(language, "फसल का नाम दर्ज करें", "Enter crop name")
                            else -> onSavePlot(
                                FarmPlot(
                                    plotName = plotName.trim(),
                                    landArea = draft.landArea.coerceAtLeast(0.01),
                                    landUnit = draft.landUnit.code,
                                    cropName = cropName.trim(),
                                    sowingDate = today,
                                    expectedHarvestDate = today,
                                    harvestQuantityQtl = draft.harvestQuantityQtl,
                                    sellingPricePerQtl = draft.sellingPricePerQtl,
                                    totalExpenses = draft.totalExpenses,
                                    estimatedIncome = draft.harvestQuantityQtl * draft.sellingPricePerQtl,
                                    notes = draft.notes.ifBlank { null }
                                )
                            )
                        }
                    }) { Text(tr(language, "प्लॉट सहेजें", "Save Plot")) }
                },
                dismissButton = { TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) } }
            )
        }
    }
}

@Composable
private fun NumericField(label: String, value: String, onValueChange: (String) -> Unit, tag: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(sanitizeDecimalInput(it)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}

@Composable
private fun ResultBox(
    language: AppLanguage,
    lines: List<String>,
    onSave: () -> Unit,
    farmActionLabel: String,
    onSendToFarm: () -> Unit
) {
    Surface(
        color = MintSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(language, "गणना परिणाम", "Calculated Result"),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
            lines.forEach { line ->
                Text(line, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ForestGreen)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().testTag("save_calc_result_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr(language, "परिणाम सहेजें", "Save Result"))
            }
            OutlinedButton(
                onClick = onSendToFarm,
                modifier = Modifier.fillMaxWidth().testTag("send_calc_to_farm_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, ForestGreen)
            ) {
                Icon(Icons.Default.Agriculture, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(farmActionLabel, color = ForestGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LandConverterCard(
    language: AppLanguage,
    unit: LandUnit,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var areaText by remember { mutableStateOf("2") }
    val area = areaText.toDoubleOrNull() ?: 0.0
    val res = FarmingCalculatorEngine.convertLand(area, unit)
    val lines = listOf(
        "${tr(language, "एकड़ (Acre)", "Acres")}: ${FarmingCalculatorEngine.format2(res.acres)}",
        "${tr(language, "हेक्टेयर (Hectare)", "Hectares")}: ${FarmingCalculatorEngine.format2(res.hectares)}",
        "${tr(language, "बीघा (पक्का)", "Bigha (Pucca)")}: ${FarmingCalculatorEngine.format2(res.bighaPucca)}",
        "${tr(language, "गुंठा (Guntha)", "Guntha")}: ${FarmingCalculatorEngine.format2(res.guntha)}",
        "${tr(language, "कनाल (Kanal)", "Kanal")}: ${FarmingCalculatorEngine.format2(res.kanal)}",
        "${tr(language, "सेंट (Cent)", "Cent")}: ${FarmingCalculatorEngine.format2(res.cent)}",
        "${tr(language, "वर्ग फीट", "Sq. Feet")}: ${FarmingCalculatorEngine.format2(res.sqFeet)}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NumericField(tr(language, "भूमि क्षेत्र दर्ज करें (${unit.labelHi})", "Enter Area (${unit.labelEn})"), areaText, { areaText = it }, "calc_land_input")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "LAND_CONVERTER",
                        title = tr(language, "भूमि रूपांतरण", "Land Area Conversion"),
                        inputsSummary = "$area ${unit.code}",
                        resultSummary = "${FarmingCalculatorEngine.format2(res.acres)} Acre | ${FarmingCalculatorEngine.format2(res.hectares)} Ha | ${FarmingCalculatorEngine.format2(res.bighaPucca)} Bigha"
                    )
                )
            },
            farmActionLabel = tr(language, "इस क्षेत्र से नया खेत प्लॉट बनाएं", "Create Farm Plot from Area"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.PlotDraft(
                        landArea = area.coerceAtLeast(0.1),
                        landUnit = unit,
                        notes = "${FarmingCalculatorEngine.format2(res.acres)} Acre (${FarmingCalculatorEngine.format2(res.hectares)} Ha)"
                    )
                )
            }
        )
    }
}

@Composable
private fun SeedCalculatorCard(
    language: AppLanguage,
    unit: LandUnit,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var areaText by remember { mutableStateOf("2") }
    var rateText by remember { mutableStateOf("40") }
    var priceText by remember { mutableStateOf("55") }
    val res = FarmingCalculatorEngine.calculateSeedRequirement(
        areaText.toDoubleOrNull() ?: 0.0, unit, rateText.toDoubleOrNull() ?: 0.0, priceText.toDoubleOrNull() ?: 0.0
    )
    val lines = listOf(
        "${tr(language, "कुल क्षेत्र", "Total Area")}: ${FarmingCalculatorEngine.format2(res.areaAcres)} ${tr(language, "एकड़", "Acres")}",
        "${tr(language, "कुल आवश्यक बीज", "Total Seed Required")}: ${FarmingCalculatorEngine.format2(res.totalSeedKg)} kg",
        "${tr(language, "अनुमानित बीज लागत", "Estimated Seed Cost")}: ${FarmingCalculatorEngine.formatInr(res.estimatedSeedCostInr)}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericField(tr(language, "क्षेत्र (${unit.labelHi})", "Land Area (${unit.labelEn})"), areaText, { areaText = it }, "calc_seed_area")
        NumericField(tr(language, "बीज दर (किग्रा/एकड़)", "Seed Rate (kg/acre)"), rateText, { rateText = it }, "calc_seed_rate")
        NumericField(tr(language, "बीज मूल्य (₹/किग्रा)", "Seed Price (₹/kg)"), priceText, { priceText = it }, "calc_seed_price")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "SEED",
                        title = tr(language, "बीज गणना", "Seed Requirement"),
                        inputsSummary = "${areaText} ${unit.code} @ ${rateText} kg/acre",
                        resultSummary = "${FarmingCalculatorEngine.format2(res.totalSeedKg)} kg (${FarmingCalculatorEngine.formatInr(res.estimatedSeedCostInr)})"
                    )
                )
            },
            farmActionLabel = tr(language, "बीज खर्च को 'मेरा खेत' में जोड़ें", "Log Seed Cost to My Farm"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.ExpenseDraft(
                        category = "SEEDS",
                        amountInr = res.estimatedSeedCostInr,
                        note = "${FarmingCalculatorEngine.format2(res.totalSeedKg)} kg seed ($areaText ${unit.code} @ ₹$priceText/kg)"
                    )
                )
            }
        )
    }
}

@Composable
private fun FertilizerCalculatorCard(
    language: AppLanguage,
    unit: LandUnit,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var areaText by remember { mutableStateOf("2") }
    var nText by remember { mutableStateOf("50") }
    var pText by remember { mutableStateOf("25") }
    var kText by remember { mutableStateOf("15") }
    val res = FarmingCalculatorEngine.calculateFertilizerRequirement(
        areaText.toDoubleOrNull() ?: 0.0, unit,
        nText.toDoubleOrNull() ?: 0.0, pText.toDoubleOrNull() ?: 0.0, kText.toDoubleOrNull() ?: 0.0
    )
    val lines = listOf(
        "${tr(language, "यूरिया (46% N)", "Urea (46% N)")}: ${FarmingCalculatorEngine.format2(res.ureaKg)} kg (${FarmingCalculatorEngine.format2(res.ureaBags50Kg)} ${tr(language, "बोरी", "bags")})",
        "${tr(language, "डीएपी (18-46-0)", "DAP (18-46-0)")}: ${FarmingCalculatorEngine.format2(res.dapKg)} kg (${FarmingCalculatorEngine.format2(res.dapBags50Kg)} ${tr(language, "बोरी", "bags")})",
        "${tr(language, "पोटाश / MOP (60% K)", "MOP (60% K)")}: ${FarmingCalculatorEngine.format2(res.mopKg)} kg (${FarmingCalculatorEngine.format2(res.mopBags50Kg)} ${tr(language, "बोरी", "bags")})"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericField(tr(language, "क्षेत्र (${unit.labelHi})", "Land Area (${unit.labelEn})"), areaText, { areaText = it }, "calc_fert_area")
        NumericField(tr(language, "नाइट्रोजन N (किग्रा/एकड़)", "Target Nitrogen N (kg/acre)"), nText, { nText = it }, "calc_fert_n")
        NumericField(tr(language, "फास्फोरस P2O5 (किग्रा/एकड़)", "Target Phosphorus P (kg/acre)"), pText, { pText = it }, "calc_fert_p")
        NumericField(tr(language, "पोटाश K2O (किग्रा/एकड़)", "Target Potash K (kg/acre)"), kText, { kText = it }, "calc_fert_k")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "FERTILIZER",
                        title = tr(language, "उर्वरक (NPK) गणना", "Fertilizer NPK Calculation"),
                        inputsSummary = "$areaText ${unit.code} • NPK $nText:$pText:$kText",
                        resultSummary = "Urea ${FarmingCalculatorEngine.format2(res.ureaBags50Kg)} bags | DAP ${FarmingCalculatorEngine.format2(res.dapBags50Kg)} bags | MOP ${FarmingCalculatorEngine.format2(res.mopBags50Kg)} bags"
                    )
                )
            },
            farmActionLabel = tr(language, "खाद खुराक को खेत कैलेंडर में जोड़ें", "Schedule NPK Dose in My Farm"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.ActivityDraft(
                        activityType = "FERTILIZER",
                        title = tr(language, "संतुलित NPK उर्वरक प्रयोग", "Apply Balanced NPK Fertilizer"),
                        quantityOrDetail = "Urea ${FarmingCalculatorEngine.format2(res.ureaBags50Kg)} bags, DAP ${FarmingCalculatorEngine.format2(res.dapBags50Kg)} bags, MOP ${FarmingCalculatorEngine.format2(res.mopBags50Kg)} bags",
                        notes = "Calculated for $areaText ${unit.code} (NPK $nText:$pText:$kText kg/acre)"
                    )
                )
            }
        )
    }
}

@Composable
private fun IrrigationCalculatorCard(
    language: AppLanguage,
    unit: LandUnit,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var areaText by remember { mutableStateOf("1") }
    var depthText by remember { mutableStateOf("50") }
    var flowText by remember { mutableStateOf("300") }
    val flowLpm = flowText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 100.0
    val res = FarmingCalculatorEngine.calculateIrrigationWater(
        areaText.toDoubleOrNull() ?: 0.0, unit,
        depthText.toDoubleOrNull() ?: 0.0, flowLpm
    )
    val litersFormatted = String.format(Locale.US, "%,.0f", res.totalLiters)
    val lines = listOf(
        "${tr(language, "कुल आवश्यक पानी", "Total Water Needed")}: $litersFormatted ${tr(language, "लीटर", "Liters")}",
        "${tr(language, "पंप चलाने का समय", "Estimated Pump Runtime")}: ${FarmingCalculatorEngine.format2(res.pumpHoursRequired)} ${tr(language, "घंटे", "Hours")}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericField(tr(language, "क्षेत्र (${unit.labelHi})", "Land Area (${unit.labelEn})"), areaText, { areaText = it }, "calc_irr_area")
        NumericField(tr(language, "पानी की गहराई (मिमी / mm)", "Water Depth (mm)"), depthText, { depthText = it }, "calc_irr_depth")
        NumericField(tr(language, "पंप प्रवाह दर (लीटर/मिनट)", "Pump Flow Rate (Liters/min)"), flowText, { flowText = it }, "calc_irr_flow")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "IRRIGATION",
                        title = tr(language, "सिंचाई जल अनुमान", "Irrigation Water Estimate"),
                        inputsSummary = "$areaText ${unit.code}, ${depthText}mm depth, ${flowLpm.toInt()} L/min",
                        resultSummary = "$litersFormatted L • ${FarmingCalculatorEngine.format2(res.pumpHoursRequired)} hrs"
                    )
                )
            },
            farmActionLabel = tr(language, "सिंचाई कार्य को खेत कैलेंडर में जोड़ें", "Schedule Irrigation in My Farm"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.ActivityDraft(
                        activityType = "IRRIGATION",
                        title = tr(language, "निर्धारित खेत सिंचाई", "Scheduled Field Irrigation"),
                        quantityOrDetail = "$litersFormatted L (${FarmingCalculatorEngine.format2(res.pumpHoursRequired)} hrs pump)",
                        notes = "Depth ${depthText}mm for $areaText ${unit.code} @ ${flowLpm.toInt()} L/min"
                    )
                )
            }
        )
    }
}

@Composable
private fun ExpenseCalculatorCard(
    language: AppLanguage,
    unit: LandUnit,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var areaText by remember { mutableStateOf("2") }
    var seedText by remember { mutableStateOf("3500") }
    var fertText by remember { mutableStateOf("4500") }
    var irrText by remember { mutableStateOf("2000") }
    var laborText by remember { mutableStateOf("8000") }
    var machText by remember { mutableStateOf("5000") }
    var otherText by remember { mutableStateOf("1500") }
    val res = FarmingCalculatorEngine.calculateFarmingExpenses(
        areaText.toDoubleOrNull() ?: 0.0, unit,
        seedText.toDoubleOrNull() ?: 0.0, fertText.toDoubleOrNull() ?: 0.0,
        irrText.toDoubleOrNull() ?: 0.0, laborText.toDoubleOrNull() ?: 0.0,
        machText.toDoubleOrNull() ?: 0.0, otherText.toDoubleOrNull() ?: 0.0
    )
    val lines = listOf(
        "${tr(language, "कुल खेती खर्च", "Total Farming Expense")}: ${FarmingCalculatorEngine.formatInr(res.totalExpenseInr)}",
        "${tr(language, "प्रति एकड़ लागत", "Cost per Acre")}: ${FarmingCalculatorEngine.formatInr(res.costPerAcreInr)}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericField(tr(language, "क्षेत्र (${unit.labelHi})", "Land Area (${unit.labelEn})"), areaText, { areaText = it }, "calc_exp_area")
        NumericField(tr(language, "बीज खर्च (₹)", "Seed Cost (₹)"), seedText, { seedText = it }, "calc_exp_seed")
        NumericField(tr(language, "खाद/दवा खर्च (₹)", "Fertilizer & Pesticide (₹)"), fertText, { fertText = it }, "calc_exp_fert")
        NumericField(tr(language, "सिंचाई खर्च (₹)", "Irrigation Cost (₹)"), irrText, { irrText = it }, "calc_exp_irr")
        NumericField(tr(language, "मज़दूरी खर्च (₹)", "Labor Cost (₹)"), laborText, { laborText = it }, "calc_exp_labor")
        NumericField(tr(language, "ट्रैक्टर/मशीनरी (₹)", "Machinery Cost (₹)"), machText, { machText = it }, "calc_exp_mach")
        NumericField(tr(language, "अन्य खर्च (₹)", "Other Cost (₹)"), otherText, { otherText = it }, "calc_exp_other")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "EXPENSE",
                        title = tr(language, "खेती खर्च गणना", "Farming Expense Breakdown"),
                        inputsSummary = "$areaText ${unit.code}",
                        resultSummary = "Total ${FarmingCalculatorEngine.formatInr(res.totalExpenseInr)} (${FarmingCalculatorEngine.formatInr(res.costPerAcreInr)}/acre)"
                    )
                )
            },
            farmActionLabel = tr(language, "कुल खर्च 'मेरा खेत' में जोड़ें", "Log Total Expense to My Farm"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.ExpenseDraft(
                        category = "OTHER",
                        amountInr = res.totalExpenseInr,
                        note = "Season budget ($areaText ${unit.code}): Seed ₹$seedText, Fert ₹$fertText, Labor ₹$laborText, Mach ₹$machText"
                    )
                )
            }
        )
    }
}

@Composable
private fun IncomeCalculatorCard(
    language: AppLanguage,
    unit: LandUnit,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var areaText by remember { mutableStateOf("2") }
    var yieldText by remember { mutableStateOf("20") }
    var priceText by remember { mutableStateOf("2450") }
    val areaVal = areaText.toDoubleOrNull() ?: 0.0
    val priceVal = priceText.toDoubleOrNull() ?: 0.0
    val res = FarmingCalculatorEngine.calculateCropIncome(
        areaVal, unit,
        yieldText.toDoubleOrNull() ?: 0.0, priceVal
    )
    val lines = listOf(
        "${tr(language, "कुल अनुमानित उपज", "Total Expected Yield")}: ${FarmingCalculatorEngine.format2(res.totalYieldQtl)} ${tr(language, "क्विंटल", "Qtl")}",
        "${tr(language, "कुल फसल आय", "Gross Crop Income")}: ${FarmingCalculatorEngine.formatInr(res.grossIncomeInr)}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericField(tr(language, "क्षेत्र (${unit.labelHi})", "Land Area (${unit.labelEn})"), areaText, { areaText = it }, "calc_inc_area")
        NumericField(tr(language, "उपज (क्विंटल/एकड़)", "Yield (Quintals/acre)"), yieldText, { yieldText = it }, "calc_inc_yield")
        NumericField(tr(language, "मंडी भाव (₹/क्विंटल)", "Selling Price (₹/Quintal)"), priceText, { priceText = it }, "calc_inc_price")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "INCOME",
                        title = tr(language, "फसल आय गणना", "Crop Income Estimate"),
                        inputsSummary = "$areaText ${unit.code} • ${yieldText} qtl/acre @ ₹$priceText",
                        resultSummary = "${FarmingCalculatorEngine.format2(res.totalYieldQtl)} Qtl -> ${FarmingCalculatorEngine.formatInr(res.grossIncomeInr)}"
                    )
                )
            },
            farmActionLabel = tr(language, "आय अनुमान से नया खेत प्लॉट बनाएं", "Save as Farm Plot Estimate"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.PlotDraft(
                        landArea = areaVal.coerceAtLeast(0.1),
                        landUnit = unit,
                        harvestQuantityQtl = res.totalYieldQtl,
                        sellingPricePerQtl = priceVal,
                        notes = "Estimated gross income ${FarmingCalculatorEngine.formatInr(res.grossIncomeInr)}"
                    )
                )
            }
        )
    }
}

@Composable
private fun ProfitLossCalculatorCard(
    language: AppLanguage,
    onSave: (SavedCalculation) -> Unit,
    onPushToFarm: (CalculatorFarmDraft) -> Unit
) {
    var totalYieldText by remember { mutableStateOf("40") }
    var priceText by remember { mutableStateOf("2450") }
    var expenseText by remember { mutableStateOf("34000") }
    val yieldVal = totalYieldText.toDoubleOrNull() ?: 0.0
    val priceVal = priceText.toDoubleOrNull() ?: 0.0
    val expenseVal = expenseText.toDoubleOrNull() ?: 0.0
    val res = FarmingCalculatorEngine.calculateProfitAndLoss(yieldVal, priceVal, expenseVal)
    val statusLabel = if (res.netProfitInr >= 0) tr(language, "शुद्ध लाभ", "Net Profit") else tr(language, "शुद्ध हानि", "Net Loss")
    val lines = listOf(
        "${tr(language, "कुल आय", "Total Income")}: ${FarmingCalculatorEngine.formatInr(res.totalIncomeInr)}",
        "${tr(language, "कुल खर्च", "Total Expense")}: ${FarmingCalculatorEngine.formatInr(res.totalExpenseInr)}",
        "$statusLabel: ${FarmingCalculatorEngine.formatInr(res.netProfitInr)} (ROI: ${FarmingCalculatorEngine.format2(res.roiPercent)}%)",
        "${tr(language, "लागत मूल्य (ब्रेक-ईवन)", "Break-even Price")}: ${FarmingCalculatorEngine.formatInr(res.breakEvenPricePerQtl)} / ${tr(language, "क्विंटल", "Qtl")}"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericField(tr(language, "कुल उपज (क्विंटल)", "Total Harvest (Quintals)"), totalYieldText, { totalYieldText = it }, "calc_pl_yield")
        NumericField(tr(language, "बिक्री भाव (₹/क्विंटल)", "Selling Price (₹/Quintal)"), priceText, { priceText = it }, "calc_pl_price")
        NumericField(tr(language, "कुल खेती खर्च (₹)", "Total Cultivation Cost (₹)"), expenseText, { expenseText = it }, "calc_pl_expense")
        ResultBox(
            language = language,
            lines = lines,
            onSave = {
                onSave(
                    SavedCalculation(
                        calculatorType = "PROFIT_LOSS",
                        title = tr(language, "लाभ-हानि विश्लेषण", "Profit & Loss Analysis"),
                        inputsSummary = "$totalYieldText Qtl @ ₹$priceText | Cost ₹$expenseText",
                        resultSummary = "$statusLabel: ${FarmingCalculatorEngine.formatInr(res.netProfitInr)} (ROI ${FarmingCalculatorEngine.format2(res.roiPercent)}%)"
                    )
                )
            },
            farmActionLabel = tr(language, "इस हिसाब से नया खेत प्लॉट बनाएं", "Create Plot with Profit Plan"),
            onSendToFarm = {
                onPushToFarm(
                    CalculatorFarmDraft.PlotDraft(
                        landArea = 1.0,
                        landUnit = LandUnit.ACRE,
                        harvestQuantityQtl = yieldVal,
                        sellingPricePerQtl = priceVal,
                        totalExpenses = expenseVal,
                        notes = "ROI ${FarmingCalculatorEngine.format2(res.roiPercent)}% | Break-even ${FarmingCalculatorEngine.formatInr(res.breakEvenPricePerQtl)}/Qtl"
                    )
                )
            }
        )
    }
}
