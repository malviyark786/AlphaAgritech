package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Complaint
import com.example.data.model.CropCategory
import com.example.data.model.CropGuide
import com.example.data.model.GovernmentScheme
import com.example.data.model.MandiPrice
import com.example.data.model.NotificationItem
import com.example.ui.components.sanitizeDecimalInput
import com.example.ui.components.todayIsoDate

@Composable
internal fun AdminCropGuideEditorDialog(
    initial: CropGuide?,
    categories: List<CropCategory>,
    onDismiss: () -> Unit,
    onSave: (CropGuide) -> Unit
) {
    val key = initial?.id ?: "new"
    var editLangTab by remember { mutableIntStateOf(0) } // 0 = English, 1 = Hindi
    var categoryId by remember(key) { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: "cereals") }
    var nameEn by remember(key) { mutableStateOf(initial?.cropNameEn.orEmpty()) }
    var nameHi by remember(key) { mutableStateOf(initial?.cropNameHi.orEmpty()) }
    var introEn by remember(key) { mutableStateOf(initial?.introductionEn.orEmpty()) }
    var introHi by remember(key) { mutableStateOf(initial?.introductionHi.orEmpty()) }
    var climateEn by remember(key) { mutableStateOf(initial?.climateEn.orEmpty()) }
    var climateHi by remember(key) { mutableStateOf(initial?.climateHi.orEmpty()) }
    var soilEn by remember(key) { mutableStateOf(initial?.soilEn.orEmpty()) }
    var soilHi by remember(key) { mutableStateOf(initial?.soilHi.orEmpty()) }
    var sowingEn by remember(key) { mutableStateOf(initial?.sowingSeasonEn.orEmpty()) }
    var sowingHi by remember(key) { mutableStateOf(initial?.sowingSeasonHi.orEmpty()) }
    var seedEn by remember(key) { mutableStateOf(initial?.seedRequirementEn.orEmpty()) }
    var seedHi by remember(key) { mutableStateOf(initial?.seedRequirementHi.orEmpty()) }
    var cultivationEn by remember(key) { mutableStateOf(initial?.cultivationEn.orEmpty()) }
    var cultivationHi by remember(key) { mutableStateOf(initial?.cultivationHi.orEmpty()) }
    var fertilizerEn by remember(key) { mutableStateOf(initial?.fertilizerEn.orEmpty()) }
    var fertilizerHi by remember(key) { mutableStateOf(initial?.fertilizerHi.orEmpty()) }
    var irrigationEn by remember(key) { mutableStateOf(initial?.irrigationEn.orEmpty()) }
    var irrigationHi by remember(key) { mutableStateOf(initial?.irrigationHi.orEmpty()) }
    var pestEn by remember(key) { mutableStateOf(initial?.pestDiseaseEn.orEmpty()) }
    var pestHi by remember(key) { mutableStateOf(initial?.pestDiseaseHi.orEmpty()) }
    var harvestEn by remember(key) { mutableStateOf(initial?.harvestingEn.orEmpty()) }
    var harvestHi by remember(key) { mutableStateOf(initial?.harvestingHi.orEmpty()) }
    var storageEn by remember(key) { mutableStateOf(initial?.storageEn.orEmpty()) }
    var storageHi by remember(key) { mutableStateOf(initial?.storageHi.orEmpty()) }
    var expenseEn by remember(key) { mutableStateOf(initial?.estimatedExpenseEn.orEmpty()) }
    var expenseHi by remember(key) { mutableStateOf(initial?.estimatedExpenseHi.orEmpty()) }
    var imageUrl by remember(key) { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var published by remember(key) { mutableStateOf(initial?.published ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Crop Guide" else "Edit Crop Guide") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories, key = { it.id }) { c ->
                        FilterChip(
                            selected = categoryId == c.id,
                            onClick = { categoryId = c.id },
                            label = { Text(c.nameEn) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = editLangTab == 0,
                        onClick = { editLangTab = 0 },
                        label = { Text("English Fields") }
                    )
                    FilterChip(
                        selected = editLangTab == 1,
                        onClick = { editLangTab = 1 },
                        label = { Text("हिन्दी (Hindi Fields)") }
                    )
                }

                if (editLangTab == 0) {
                    OutlinedTextField(value = nameEn, onValueChange = { nameEn = it; formError = null }, label = { Text("Crop Name (English) *") }, singleLine = true)
                    OutlinedTextField(value = introEn, onValueChange = { introEn = it; formError = null }, label = { Text("Introduction (English) *") }, minLines = 2)
                    OutlinedTextField(value = climateEn, onValueChange = { climateEn = it }, label = { Text("Climate (EN)") })
                    OutlinedTextField(value = soilEn, onValueChange = { soilEn = it }, label = { Text("Soil Requirements (EN)") })
                    OutlinedTextField(value = sowingEn, onValueChange = { sowingEn = it }, label = { Text("Sowing Season (EN)") })
                    OutlinedTextField(value = seedEn, onValueChange = { seedEn = it }, label = { Text("Seed Requirement (EN)") })
                    OutlinedTextField(value = cultivationEn, onValueChange = { cultivationEn = it }, label = { Text("Cultivation Procedure (EN)") })
                    OutlinedTextField(value = fertilizerEn, onValueChange = { fertilizerEn = it }, label = { Text("Fertilizer Guidance (EN)") })
                    OutlinedTextField(value = irrigationEn, onValueChange = { irrigationEn = it }, label = { Text("Irrigation (EN)") })
                    OutlinedTextField(value = pestEn, onValueChange = { pestEn = it }, label = { Text("Pest & Disease (EN)") })
                    OutlinedTextField(value = harvestEn, onValueChange = { harvestEn = it }, label = { Text("Harvesting (EN)") })
                    OutlinedTextField(value = storageEn, onValueChange = { storageEn = it }, label = { Text("Storage (EN)") })
                    OutlinedTextField(value = expenseEn, onValueChange = { expenseEn = it }, label = { Text("Estimated Expense & Yield (EN)") })
                    OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Cover Image URL (Optional)") }, singleLine = true)
                } else {
                    OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("फसल का नाम (Hindi)") }, singleLine = true)
                    OutlinedTextField(value = introHi, onValueChange = { introHi = it }, label = { Text("परिचय (Hindi)") }, minLines = 2)
                    OutlinedTextField(value = climateHi, onValueChange = { climateHi = it }, label = { Text("जलवायु (Hindi)") })
                    OutlinedTextField(value = soilHi, onValueChange = { soilHi = it }, label = { Text("मिट्टी की आवश्यकता (Hindi)") })
                    OutlinedTextField(value = sowingHi, onValueChange = { sowingHi = it }, label = { Text("बुवाई का समय (Hindi)") })
                    OutlinedTextField(value = seedHi, onValueChange = { seedHi = it }, label = { Text("बीज की मात्रा (Hindi)") })
                    OutlinedTextField(value = cultivationHi, onValueChange = { cultivationHi = it }, label = { Text("खेती की विधि (Hindi)") })
                    OutlinedTextField(value = fertilizerHi, onValueChange = { fertilizerHi = it }, label = { Text("उर्वरक प्रबंधन (Hindi)") })
                    OutlinedTextField(value = irrigationHi, onValueChange = { irrigationHi = it }, label = { Text("सिंचाई प्रबंधन (Hindi)") })
                    OutlinedTextField(value = pestHi, onValueChange = { pestHi = it }, label = { Text("कीट एवं रोग नियंत्रण (Hindi)") })
                    OutlinedTextField(value = harvestHi, onValueChange = { harvestHi = it }, label = { Text("कटाई (Hindi)") })
                    OutlinedTextField(value = storageHi, onValueChange = { storageHi = it }, label = { Text("भंडारण (Hindi)") })
                    OutlinedTextField(value = expenseHi, onValueChange = { expenseHi = it }, label = { Text("अनुमानित खर्च व उपज (Hindi)") })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Published Live to Farmers", fontWeight = FontWeight.SemiBold)
                    Switch(checked = published, onCheckedChange = { published = it })
                }
                if (!formError.isNullOrBlank()) {
                    Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        nameEn.trim().isEmpty() -> {
                            editLangTab = 0
                            formError = "Enter Crop Name (English)"
                        }
                        introEn.trim().isEmpty() -> {
                            editLangTab = 0
                            formError = "Enter Introduction (English)"
                        }
                        else -> onSave(
                            (initial ?: CropGuide()).copy(
                                categoryId = categoryId,
                                cropNameEn = nameEn.trim(),
                                cropNameHi = nameHi.trim().ifBlank { nameEn.trim() },
                                introductionEn = introEn.trim(),
                                introductionHi = introHi.trim().ifBlank { introEn.trim() },
                                climateEn = climateEn.trim(),
                                climateHi = climateHi.trim().ifBlank { climateEn.trim() },
                                soilEn = soilEn.trim(),
                                soilHi = soilHi.trim().ifBlank { soilEn.trim() },
                                sowingSeasonEn = sowingEn.trim(),
                                sowingSeasonHi = sowingHi.trim().ifBlank { sowingEn.trim() },
                                seedRequirementEn = seedEn.trim(),
                                seedRequirementHi = seedHi.trim().ifBlank { seedEn.trim() },
                                cultivationEn = cultivationEn.trim(),
                                cultivationHi = cultivationHi.trim().ifBlank { cultivationEn.trim() },
                                fertilizerEn = fertilizerEn.trim(),
                                fertilizerHi = fertilizerHi.trim().ifBlank { fertilizerEn.trim() },
                                irrigationEn = irrigationEn.trim(),
                                irrigationHi = irrigationHi.trim().ifBlank { irrigationEn.trim() },
                                pestDiseaseEn = pestEn.trim(),
                                pestDiseaseHi = pestHi.trim().ifBlank { pestEn.trim() },
                                harvestingEn = harvestEn.trim(),
                                harvestingHi = harvestHi.trim().ifBlank { harvestEn.trim() },
                                storageEn = storageEn.trim(),
                                storageHi = storageHi.trim().ifBlank { storageEn.trim() },
                                estimatedExpenseEn = expenseEn.trim(),
                                estimatedExpenseHi = expenseHi.trim().ifBlank { expenseEn.trim() },
                                imageUrl = imageUrl.trim().takeIf { it.isNotBlank() },
                                published = published
                            )
                        )
                    }
                }
            ) { Text("Save & Sync") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
internal fun AdminMandiPriceEditorDialog(
    initial: MandiPrice?,
    onDismiss: () -> Unit,
    onSave: (MandiPrice) -> Unit
) {
    val key = initial?.id ?: "new"
    val today = remember { todayIsoDate() }
    var state by remember(key) { mutableStateOf(initial?.state ?: "Uttar Pradesh") }
    var district by remember(key) { mutableStateOf(initial?.district.orEmpty()) }
    var mandiName by remember(key) { mutableStateOf(initial?.mandiName.orEmpty()) }
    var cropEn by remember(key) { mutableStateOf(initial?.cropNameEn.orEmpty()) }
    var cropHi by remember(key) { mutableStateOf(initial?.cropNameHi.orEmpty()) }
    var minPrice by remember(key) { mutableStateOf(initial?.minPrice?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
    var modalPrice by remember(key) { mutableStateOf(initial?.modalPrice?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
    var maxPrice by remember(key) { mutableStateOf(initial?.maxPrice?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
    var arrivalQty by remember(key) { mutableStateOf(initial?.arrivalQtyQtl?.takeIf { it > 0 }?.toInt()?.toString() ?: "500") }
    var marketDate by remember(key) { mutableStateOf(initial?.marketDate?.ifBlank { today } ?: today) }
    var dataSource by remember(key) { mutableStateOf(initial?.dataSource?.ifBlank { "Agmarknet / eNAM Reference" } ?: "Agmarknet / eNAM Reference") }
    var demoData by remember(key) { mutableStateOf(initial?.demoData ?: false) }
    var active by remember(key) { mutableStateOf(initial?.active ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Mandi Rate" else "Edit Mandi Rate") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = cropEn, onValueChange = { cropEn = it; formError = null }, label = { Text("Crop Name (English) *") }, singleLine = true)
                OutlinedTextField(value = cropHi, onValueChange = { cropHi = it }, label = { Text("Crop Name (Hindi)") }, singleLine = true)
                OutlinedTextField(value = mandiName, onValueChange = { mandiName = it; formError = null }, label = { Text("Mandi Name *") }, singleLine = true)
                OutlinedTextField(value = district, onValueChange = { district = it; formError = null }, label = { Text("District *") }, singleLine = true)
                OutlinedTextField(value = state, onValueChange = { state = it; formError = null }, label = { Text("State *") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = minPrice,
                        onValueChange = { minPrice = sanitizeDecimalInput(it); formError = null },
                        label = { Text("Min ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = modalPrice,
                        onValueChange = { modalPrice = sanitizeDecimalInput(it); formError = null },
                        label = { Text("Modal ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxPrice,
                        onValueChange = { maxPrice = sanitizeDecimalInput(it); formError = null },
                        label = { Text("Max ₹ *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = arrivalQty,
                    onValueChange = { arrivalQty = sanitizeDecimalInput(it) },
                    label = { Text("Arrival Quantity (Qtl)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(value = marketDate, onValueChange = { marketDate = it }, label = { Text("Market Date (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(value = dataSource, onValueChange = { dataSource = it }, label = { Text("Data Source") }, singleLine = true)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mark as Demo / Reference Data")
                    Switch(checked = demoData, onCheckedChange = { demoData = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active (Visible to Farmers)", fontWeight = FontWeight.SemiBold)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                if (!formError.isNullOrBlank()) {
                    Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val minVal = minPrice.toDoubleOrNull()
                    val modalVal = modalPrice.toDoubleOrNull()
                    val maxVal = maxPrice.toDoubleOrNull()
                    when {
                        cropEn.trim().isEmpty() -> formError = "Enter crop name (English)"
                        mandiName.trim().length < 2 -> formError = "Enter mandi name (min 2 chars)"
                        district.trim().length < 2 -> formError = "Enter district (min 2 chars)"
                        state.trim().length < 2 -> formError = "Enter state (min 2 chars)"
                        minVal == null || modalVal == null || maxVal == null -> formError = "Enter valid numeric Min, Modal, and Max prices"
                        maxVal < minVal -> formError = "Max price must be greater than or equal to Min price"
                        else -> onSave(
                            (initial ?: MandiPrice()).copy(
                                state = state.trim(),
                                district = district.trim(),
                                mandiName = mandiName.trim(),
                                cropNameEn = cropEn.trim(),
                                cropNameHi = cropHi.trim().ifBlank { cropEn.trim() },
                                minPrice = minVal,
                                maxPrice = maxVal,
                                modalPrice = modalVal,
                                arrivalQtyQtl = arrivalQty.toDoubleOrNull() ?: 0.0,
                                marketDate = marketDate.trim().ifBlank { today },
                                dataSource = dataSource.trim().ifBlank { "Agmarknet / eNAM Reference" },
                                demoData = demoData,
                                active = active
                            )
                        )
                    }
                }
            ) { Text("Save Rate") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun AdminSchemeEditorDialog(
    initial: GovernmentScheme?,
    onDismiss: () -> Unit,
    onSave: (GovernmentScheme) -> Unit
) {
    val key = initial?.id ?: "new"
    val today = remember { todayIsoDate() }
    var editLangTab by remember { mutableIntStateOf(0) }
    var nameEn by remember(key) { mutableStateOf(initial?.nameEn.orEmpty()) }
    var nameHi by remember(key) { mutableStateOf(initial?.nameHi.orEmpty()) }
    var descEn by remember(key) { mutableStateOf(initial?.descriptionEn.orEmpty()) }
    var descHi by remember(key) { mutableStateOf(initial?.descriptionHi.orEmpty()) }
    var eligEn by remember(key) { mutableStateOf(initial?.eligibilityEn.orEmpty()) }
    var eligHi by remember(key) { mutableStateOf(initial?.eligibilityHi.orEmpty()) }
    var benefitsEn by remember(key) { mutableStateOf(initial?.benefitsEn.orEmpty()) }
    var benefitsHi by remember(key) { mutableStateOf(initial?.benefitsHi.orEmpty()) }
    var docsEn by remember(key) { mutableStateOf(initial?.documentsEn.orEmpty()) }
    var docsHi by remember(key) { mutableStateOf(initial?.documentsHi.orEmpty()) }
    var processEn by remember(key) { mutableStateOf(initial?.applicationProcessEn.orEmpty()) }
    var processHi by remember(key) { mutableStateOf(initial?.applicationProcessHi.orEmpty()) }
    var officialUrl by remember(key) { mutableStateOf(initial?.officialUrl.orEmpty()) }
    var stateApp by remember(key) { mutableStateOf(initial?.stateApplicability?.ifBlank { "All India" } ?: "All India") }
    var verifiedDate by remember(key) { mutableStateOf(initial?.lastVerifiedDate?.ifBlank { today } ?: today) }
    var active by remember(key) { mutableStateOf(initial?.active ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Government Scheme" else "Edit Government Scheme") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = editLangTab == 0, onClick = { editLangTab = 0 }, label = { Text("English Fields") })
                    FilterChip(selected = editLangTab == 1, onClick = { editLangTab = 1 }, label = { Text("हिन्दी (Hindi Fields)") })
                }

                if (editLangTab == 0) {
                    OutlinedTextField(value = nameEn, onValueChange = { nameEn = it; formError = null }, label = { Text("Scheme Name (English) *") }, singleLine = true)
                    OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Description (EN)") }, minLines = 2)
                    OutlinedTextField(value = eligEn, onValueChange = { eligEn = it }, label = { Text("Eligibility (EN)") }, minLines = 2)
                    OutlinedTextField(value = benefitsEn, onValueChange = { benefitsEn = it }, label = { Text("Key Benefits (EN)") }, minLines = 2)
                    OutlinedTextField(value = docsEn, onValueChange = { docsEn = it }, label = { Text("Required Documents (EN)") }, minLines = 2)
                    OutlinedTextField(value = processEn, onValueChange = { processEn = it }, label = { Text("Application Process (EN)") }, minLines = 2)
                    OutlinedTextField(value = officialUrl, onValueChange = { officialUrl = it }, label = { Text("Official Portal URL (https://...)") }, singleLine = true)
                    OutlinedTextField(value = stateApp, onValueChange = { stateApp = it; formError = null }, label = { Text("State Applicability *") }, singleLine = true)
                    OutlinedTextField(value = verifiedDate, onValueChange = { verifiedDate = it }, label = { Text("Last Verified Date (YYYY-MM-DD)") }, singleLine = true)
                } else {
                    OutlinedTextField(value = nameHi, onValueChange = { nameHi = it }, label = { Text("योजना का नाम (Hindi)") }, singleLine = true)
                    OutlinedTextField(value = descHi, onValueChange = { descHi = it }, label = { Text("विवरण (Hindi)") }, minLines = 2)
                    OutlinedTextField(value = eligHi, onValueChange = { eligHi = it }, label = { Text("पात्रता (Hindi)") }, minLines = 2)
                    OutlinedTextField(value = benefitsHi, onValueChange = { benefitsHi = it }, label = { Text("प्रमुख लाभ (Hindi)") }, minLines = 2)
                    OutlinedTextField(value = docsHi, onValueChange = { docsHi = it }, label = { Text("आवश्यक दस्तावेज़ (Hindi)") }, minLines = 2)
                    OutlinedTextField(value = processHi, onValueChange = { processHi = it }, label = { Text("आवेदन प्रक्रिया (Hindi)") }, minLines = 2)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active (Visible to Farmers)", fontWeight = FontWeight.SemiBold)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                if (!formError.isNullOrBlank()) {
                    Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        nameEn.trim().length < 2 -> {
                            editLangTab = 0
                            formError = "Enter Scheme Name in English (min 2 chars)"
                        }
                        stateApp.trim().length < 2 -> {
                            editLangTab = 0
                            formError = "Enter State Applicability (min 2 chars)"
                        }
                        else -> onSave(
                            (initial ?: GovernmentScheme()).copy(
                                nameEn = nameEn.trim(),
                                nameHi = nameHi.trim().ifBlank { nameEn.trim() },
                                descriptionEn = descEn.trim(),
                                descriptionHi = descHi.trim().ifBlank { descEn.trim() },
                                eligibilityEn = eligEn.trim(),
                                eligibilityHi = eligHi.trim().ifBlank { eligEn.trim() },
                                benefitsEn = benefitsEn.trim(),
                                benefitsHi = benefitsHi.trim().ifBlank { benefitsEn.trim() },
                                documentsEn = docsEn.trim(),
                                documentsHi = docsHi.trim().ifBlank { docsEn.trim() },
                                applicationProcessEn = processEn.trim(),
                                applicationProcessHi = processHi.trim().ifBlank { processEn.trim() },
                                officialUrl = officialUrl.trim(),
                                stateApplicability = stateApp.trim().ifBlank { "All India" },
                                lastVerifiedDate = verifiedDate.trim().ifBlank { today },
                                active = active
                            )
                        )
                    }
                }
            ) { Text("Save Scheme") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun AdminNotificationEditorDialog(
    onDismiss: () -> Unit,
    onPublish: (NotificationItem) -> Unit
) {
    var titleEn by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var bodyEn by remember { mutableStateOf("") }
    var bodyHi by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ADVISORY") }
    var targetState by remember { mutableStateOf("All India") }
    var formError by remember { mutableStateOf<String?>(null) }
    val categories = remember { listOf("ADVISORY", "SCHEME", "WEATHER", "MARKET") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Broadcast Notification") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories, key = { it }) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it; formError = null }, label = { Text("Title (English) *") }, singleLine = true)
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (Hindi)") }, singleLine = true)
                OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it; formError = null }, label = { Text("Message (English) *") }, minLines = 2)
                OutlinedTextField(value = bodyHi, onValueChange = { bodyHi = it }, label = { Text("Message (Hindi)") }, minLines = 2)
                OutlinedTextField(value = targetState, onValueChange = { targetState = it }, label = { Text("Target State") }, singleLine = true)
                if (!formError.isNullOrBlank()) {
                    Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        titleEn.trim().length < 2 -> formError = "Enter notification title (min 2 chars)"
                        bodyEn.trim().length < 2 -> formError = "Enter notification message (min 2 chars)"
                        else -> onPublish(
                            NotificationItem(
                                titleEn = titleEn.trim(),
                                titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                                bodyEn = bodyEn.trim(),
                                bodyHi = bodyHi.trim().ifBlank { bodyEn.trim() },
                                category = category,
                                targetState = targetState.trim().ifBlank { "All India" },
                                active = true
                            )
                        )
                    }
                }
            ) { Text("Broadcast") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun AdminResolveComplaintDialog(
    complaint: Complaint,
    onDismiss: () -> Unit,
    onUpdate: (String, String) -> Unit
) {
    var status by remember(complaint.id) { mutableStateOf(if (complaint.status == "OPEN") "RESOLVED" else complaint.status) }
    var note by remember(complaint.id) { mutableStateOf(complaint.adminNote.orEmpty()) }
    val statuses = remember { listOf("OPEN", "IN_PROGRESS", "RESOLVED") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Support Request") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(complaint.subject, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(statuses, key = { it }) { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Admin Resolution Note") },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onUpdate(status, note) }) { Text("Save Status") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
