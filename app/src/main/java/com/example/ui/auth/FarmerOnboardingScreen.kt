package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.FarmerProfile
import com.example.data.model.SeedData
import com.example.domain.LandUnit
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.KisanTopBar
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.sanitizeDecimalInput

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FarmerRegistrationScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    userId: String,
    userEmail: String?,
    defaultName: String,
    existingProfile: FarmerProfile? = null,
    onBack: (() -> Unit)? = null,
    onSave: (FarmerProfile, Boolean) -> Unit
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val isNew = existingProfile == null
    val profileKey = existingProfile?.id ?: "new"
    var farmerName by remember(profileKey) { mutableStateOf(existingProfile?.farmerName?.ifBlank { defaultName } ?: defaultName) }
    var mobileNumber by remember(profileKey) { mutableStateOf(existingProfile?.mobileNumber ?: "") }
    var state by remember(profileKey) { mutableStateOf(existingProfile?.state?.ifBlank { "Uttar Pradesh" } ?: "Uttar Pradesh") }
    var district by remember(profileKey) { mutableStateOf(existingProfile?.district ?: "") }
    var village by remember(profileKey) { mutableStateOf(existingProfile?.village ?: "") }
    var pinCode by remember(profileKey) { mutableStateOf(existingProfile?.pinCode ?: "") }
    var preferredLang by remember(profileKey) { mutableStateOf(AppLanguage.fromCode(existingProfile?.preferredLanguage ?: language.code)) }
    var landAreaText by remember(profileKey) { mutableStateOf(existingProfile?.landArea?.toString() ?: "") }
    var selectedUnit by remember(profileKey) { mutableStateOf(LandUnit.fromCode(existingProfile?.landUnit)) }
    var selectedCrops by remember(profileKey) { mutableStateOf(existingProfile?.cropPreferences?.toSet() ?: emptySet()) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var stateMenuExpanded by remember { mutableStateOf(false) }

    val cropOptions = remember {
        listOf("Wheat / गेहूं", "Paddy / धान", "Chana / चना", "Mustard / सरसों", "Tomato / टमाटर", "Sugarcane / गन्ना", "Cotton / कपास", "Potato / आलू")
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(
                    language,
                    if (isNew) "किसान पंजीकरण" else "प्रोफ़ाइल संपादित करें",
                    if (isNew) "Farmer Registration" else "Edit Farmer Profile"
                ),
                subtitle = tr(language, "कोई पहचान पत्र आवश्यक नहीं", "No identity documents required"),
                onBack = onBack,
                actions = {
                    LanguageToggleChip(currentLanguage = language, onToggle = onLanguageChange)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(
                            language,
                            "आपका राज्य, जिला और गांव जोड़ने से आपको सटीक मौसम, मंडी भाव और स्थानीय सरकारी योजनाओं की जानकारी मिलेगी।",
                            "Adding your state, district, and village helps personalize weather forecasts, mandi prices, and regional schemes."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                OutlinedTextField(
                    value = farmerName,
                    onValueChange = { farmerName = it },
                    label = { Text(tr(language, "किसान का पूरा नाम *", "Farmer Full Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("farmer_name_input")
                )

                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { mobileNumber = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15) },
                    label = { Text(tr(language, "मोबाइल नंबर (10 अंक) *", "Mobile Number (10 digits) *")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("mobile_number_input")
                )

                ExposedDropdownMenuBox(
                    expanded = stateMenuExpanded,
                    onExpandedChange = { stateMenuExpanded = !stateMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = state,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(tr(language, "राज्य *", "State *")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                            .testTag("state_selector")
                    )
                    ExposedDropdownMenu(
                        expanded = stateMenuExpanded,
                        onDismissRequest = { stateMenuExpanded = false }
                    ) {
                        SeedData.indianStates.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = {
                                    state = st
                                    stateMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text(tr(language, "जिला *", "District *")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("district_input")
                    )
                    OutlinedTextField(
                        value = pinCode,
                        onValueChange = { pinCode = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text(tr(language, "पिन कोड *", "PIN Code *")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.85f).testTag("pincode_input")
                    )
                }

                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text(tr(language, "गांव / कस्बा *", "Village / Town *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("village_input")
                )

                Text(
                    text = tr(language, "पसंदीदा भाषा", "Preferred Language"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(AppLanguage.HI, AppLanguage.EN).forEach { langOpt ->
                        FilterChip(
                            selected = preferredLang == langOpt,
                            onClick = {
                                preferredLang = langOpt
                                onLanguageChange(langOpt)
                            },
                            label = { Text("${langOpt.nativeName} (${langOpt.englishName})") }
                        )
                    }
                }

                Text(
                    text = tr(language, "भूमि विवरण (वैकल्पिक)", "Land Details (Optional)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = landAreaText,
                        onValueChange = { landAreaText = sanitizeDecimalInput(it) },
                        label = { Text(tr(language, "कुल भूमि", "Total Area")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    FlowRow(
                        modifier = Modifier.weight(1.35f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LandUnit.entries.forEach { unit ->
                            FilterChip(
                                selected = selectedUnit == unit,
                                onClick = { selectedUnit = unit },
                                label = { Text(if (language == AppLanguage.EN) unit.labelEn.substringBefore(" ") else unit.labelHi.substringBefore(" ")) }
                            )
                        }
                    }
                }

                Text(
                    text = tr(language, "मुख्य फसलें (वैकल्पिक)", "Preferred Crops (Optional)"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    cropOptions.forEach { crop ->
                        val selected = crop in selectedCrops
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCrops = if (selected) selectedCrops - crop else (selectedCrops + crop).take(10).toSet()
                            },
                            label = { Text(crop) }
                        )
                    }
                }

                if (!validationError.isNullOrBlank()) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = {
                        val digits = mobileNumber.filter { it.isDigit() }
                        val pin = pinCode.filter { it.isDigit() }
                        when {
                            farmerName.trim().length < 2 ->
                                validationError = tr(language, "कृपया सही नाम दर्ज करें", "Please enter farmer name (min 2 characters)")
                            digits.length < 10 ->
                                validationError = tr(language, "कृपया 10 अंकों का मोबाइल नंबर दर्ज करें", "Please enter a valid 10-digit mobile number")
                            district.trim().length < 2 ->
                                validationError = tr(language, "कृपया अपना जिला दर्ज करें", "Please enter your district")
                            village.trim().isEmpty() ->
                                validationError = tr(language, "कृपया गांव का नाम दर्ज करें", "Please enter your village")
                            pin.length != 6 ->
                                validationError = tr(language, "कृपया 6 अंकों का पिन कोड दर्ज करें", "Please enter a valid 6-digit PIN code")
                            landAreaText.isNotBlank() && (landAreaText.toDoubleOrNull() == null || landAreaText.toDouble() < 0.0 || landAreaText.toDouble() > 100000.0) ->
                                validationError = tr(language, "कृपया सही भूमि क्षेत्रफल दर्ज करें", "Please enter a valid land area (0 - 100000)")
                            else -> {
                                validationError = null
                                onSave(
                                    FarmerProfile(
                                        id = userId,
                                        userId = userId,
                                        farmerName = farmerName.trim(),
                                        mobileNumber = mobileNumber.trim(),
                                        email = userEmail,
                                        state = state.trim(),
                                        district = district.trim(),
                                        village = village.trim(),
                                        pinCode = pin,
                                        preferredLanguage = preferredLang.code,
                                        landArea = landAreaText.toDoubleOrNull()?.coerceIn(0.0, 100000.0),
                                        landUnit = selectedUnit.code,
                                        cropPreferences = selectedCrops.toList()
                                    ),
                                    isNew
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_farmer_profile_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = tr(language, "प्रोफ़ाइल सहेजें और आगे बढ़ें", "Save Farmer Profile"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
