package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FarmServiceType
import com.example.data.model.FarmServicesCatalog
import com.example.data.model.FarmerProfile
import com.example.data.model.LabourListing
import com.example.data.model.LabourListingMode
import com.example.data.model.SavedServiceItem
import com.example.data.model.ServiceEnquiry
import com.example.data.model.ServiceListingReport
import com.example.domain.ActiveMarketLocation
import com.example.domain.FarmServiceLocationFilter
import com.example.domain.FarmServicesFilterEngine
import com.example.domain.RankedServiceItem
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.viewmodel.PagedListUiState

@Composable
fun LabourConnectScreen(
    language: AppLanguage,
    currentUserId: String,
    isAdmin: Boolean,
    profile: FarmerProfile?,
    activeLocation: ActiveMarketLocation,
    locationFilter: FarmServiceLocationFilter,
    pagedState: PagedListUiState<LabourListing>,
    savedIds: Set<String>,
    onLoadInitial: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onLocationFilterChange: (FarmServiceLocationFilter) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onSaveListing: (LabourListing, Boolean, () -> Unit) -> Unit,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onSubmitEnquiry: (ServiceEnquiry, () -> Unit) -> Unit,
    onToggleSave: (SavedServiceItem) -> Unit,
    onReportListing: (ServiceListingReport, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) { onLoadInitial() }

    var modeFilter by remember { mutableStateOf<String?>(null) }
    var workCategoryFilter by remember { mutableStateOf<String?>(null) }
    var showCreateMode by remember { mutableStateOf<LabourListingMode?>(null) }
    var enquiryTarget by remember { mutableStateOf<LabourListing?>(null) }
    var reportTarget by remember { mutableStateOf<LabourListing?>(null) }

    val rankedItems = remember(pagedState.items, locationFilter, activeLocation, modeFilter, workCategoryFilter) {
        FarmServicesFilterEngine.filterAndRankLabour(
            listings = pagedState.items,
            filter = locationFilter,
            activeLocation = activeLocation,
            listingModeFilter = modeFilter,
            workCategoryFilter = workCategoryFilter
        )
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "कृषि श्रमिक सेवा", "Labour Connect"),
                subtitle = tr(language, "कृषि श्रमिक खोजें या आवश्यकता पोस्ट करें", "Find farm workers & post labour needs"),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("labour_connect_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "labour_quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showCreateMode = LabourListingMode.LABOUR_REQUIREMENT },
                        colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("labour_post_need_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr(language, "श्रमिक मांग पोस्ट", "Post Requirement"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showCreateMode = LabourListingMode.WORKER_AVAILABLE },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("labour_register_worker_btn")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tr(language, "श्रमिक पंजीकरण", "Offer Labour"), maxLines = 1)
                    }
                }
            }

            item(key = "labour_location_bar") {
                FarmServiceLocationFilterBar(
                    language = language,
                    filter = locationFilter,
                    activeLocation = activeLocation,
                    searchPlaceholderHi = "श्रमिक, कौशल, गाँव या जिला खोजें...",
                    searchPlaceholderEn = "Search workers, skills, village or district...",
                    onFilterChange = onLocationFilterChange,
                    onUseDeviceLocation = onUseDeviceLocation
                )
            }

            item(key = "labour_mode_chips") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = modeFilter == null,
                        onClick = { modeFilter = null },
                        label = { Text(tr(language, "सभी", "All")) }
                    )
                    FilterChip(
                        selected = modeFilter == LabourListingMode.WORKER_AVAILABLE.name,
                        onClick = { modeFilter = LabourListingMode.WORKER_AVAILABLE.name },
                        label = { Text(tr(language, "श्रमिक उपलब्ध", "Workers")) }
                    )
                    FilterChip(
                        selected = modeFilter == LabourListingMode.LABOUR_REQUIREMENT.name,
                        onClick = { modeFilter = LabourListingMode.LABOUR_REQUIREMENT.name },
                        label = { Text(tr(language, "काम उपलब्ध", "Requirements")) }
                    )
                }
            }

            item(key = "labour_category_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = workCategoryFilter == null,
                            onClick = { workCategoryFilter = null },
                            label = { Text(tr(language, "सभी कार्य", "All Work")) }
                        )
                    }
                    items(FarmServicesCatalog.labourWorkCategories) { cat ->
                        FilterChip(
                            selected = workCategoryFilter == cat,
                            onClick = { workCategoryFilter = if (workCategoryFilter == cat) null else cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (pagedState.isLoading && pagedState.items.isEmpty()) {
                item(key = "labour_loading") {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FieldGreen)
                    }
                }
            } else if (pagedState.errorMessage != null && pagedState.items.isEmpty()) {
                item(key = "labour_error") {
                    EmptyStateCard(
                        icon = Icons.Default.Groups,
                        title = tr(language, "डेटा लोड नहीं हो सका", "Could not load listings"),
                        subtitle = pagedState.errorMessage,
                        actionLabel = tr(language, "पुनः प्रयास करें", "Retry"),
                        onAction = onRefresh
                    )
                }
            } else if (rankedItems.isEmpty()) {
                item(key = "labour_empty") {
                    EmptyStateCard(
                        icon = Icons.Default.Groups,
                        title = tr(language, "इस क्षेत्र में कोई श्रमिक सूची नहीं मिली", "No labour listings found nearby"),
                        subtitle = tr(
                            language,
                            "फ़िल्टर बदलें या अपनी श्रमिक आवश्यकता / उपलब्धता स्वयं पोस्ट करें।",
                            "Try widening location filters or post your labour requirement or availability."
                        ),
                        actionLabel = tr(language, "श्रमिक आवश्यकता पोस्ट करें", "Post Requirement"),
                        onAction = { showCreateMode = LabourListingMode.LABOUR_REQUIREMENT }
                    )
                }
            } else {
                items(rankedItems, key = { it.item.id }) { ranked ->
                    LabourListingCard(
                        language = language,
                        ranked = ranked,
                        isSaved = savedIds.contains(ranked.item.id),
                        isOwnListing = ranked.item.providerUserId == currentUserId,
                        onEnquire = { enquiryTarget = ranked.item },
                        onToggleSave = {
                            onToggleSave(
                                SavedServiceItem(
                                    listingId = ranked.item.id,
                                    serviceCategory = FarmServiceType.LABOUR_CONNECT.name,
                                    listingTitle = ranked.item.title,
                                    providerName = ranked.item.providerName,
                                    locationSummary = ranked.item.locationSummary,
                                    priceSummary = formatLabourWage(language, ranked.item)
                                )
                            )
                        },
                        onReport = { reportTarget = ranked.item }
                    )
                }
                item(key = "labour_pagination") {
                    PaginationFooter(
                        language = language,
                        hasMore = pagedState.hasMore,
                        isLoadingMore = pagedState.isLoadingMore,
                        onLoadMore = onLoadMore
                    )
                }
            }
        }
    }

    showCreateMode?.let { mode ->
        LabourListingEditorDialog(
            language = language,
            initialMode = mode,
            profile = profile,
            onCompressPhoto = onCompressPhoto,
            onDismiss = { showCreateMode = null },
            onSave = { listing ->
                onSaveListing(listing, isAdmin) { showCreateMode = null }
            }
        )
    }

    enquiryTarget?.let { target ->
        EnquirySubmitDialog(
            language = language,
            serviceType = FarmServiceType.LABOUR_CONNECT,
            listingId = target.id,
            listingTitle = target.title,
            providerUserId = target.providerUserId,
            providerName = target.providerName,
            profile = profile,
            quantityLabelHi = "आवश्यक श्रमिक व दिन (जैसे 6 श्रमिक, 3 दिन)",
            quantityLabelEn = "Workers & Duration (e.g. 6 workers, 3 days)",
            onDismiss = { enquiryTarget = null },
            onSubmit = { enq -> onSubmitEnquiry(enq) { enquiryTarget = null } }
        )
    }

    reportTarget?.let { target ->
        ReportListingDialog(
            language = language,
            serviceType = FarmServiceType.LABOUR_CONNECT,
            listingId = target.id,
            listingTitle = target.title,
            reporterName = profile?.farmerName ?: "Farmer",
            onDismiss = { reportTarget = null },
            onSubmit = { rep -> onReportListing(rep) { reportTarget = null } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabourListingCard(
    language: AppLanguage,
    ranked: RankedServiceItem<LabourListing>,
    isSaved: Boolean,
    isOwnListing: Boolean,
    onEnquire: () -> Unit,
    onToggleSave: () -> Unit,
    onReport: () -> Unit
) {
    val item = ranked.item
    val mode = LabourListingMode.fromRaw(item.listingMode)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("labour_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                FarmServiceListingImage(
                    imageSource = item.images.firstOrNull(),
                    fallbackDrawableRes = R.drawable.img_service_labour_1798745938283,
                    contentDescription = item.title,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ServiceListingBadgesRow(
                        language = language,
                        verificationStatus = item.verificationStatus,
                        featured = item.featured,
                        sponsored = item.sponsored,
                        sponsoredLabel = item.sponsoredLabel,
                        availabilityStatus = item.availabilityStatus,
                        distanceKm = ranked.distanceKm,
                        extraBadgeText = tr(language, mode.labelHi, mode.labelEn)
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Text(
                        text = "${item.providerName} • ${item.workCategory}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(color = MintSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = formatLabourWage(language, item),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ForestGreen
                        )
                        Text(
                            text = tr(
                                language,
                                "${item.workersCount} श्रमिक • ${item.workDate.ifBlank { "तुरंत उपलब्ध" }}",
                                "${item.workersCount} workers • ${item.workDate.ifBlank { "Immediate" }}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen.copy(alpha = 0.85f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.workCategory,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ForestGreen
                        )
                    }
                }
            }

            if (item.skills.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.skills.forEach { skill ->
                        InfoBadge(text = skill, containerColor = HarvestGoldContainer, contentColor = DeepAmber)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.locationSummary.ifBlank { "${item.district}, ${item.state}" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.contactHint.isNotBlank()) {
                Text(
                    text = item.contactHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen
                )
            }

            ServiceCardActionStrip(
                language = language,
                isSaved = isSaved,
                isOwnListing = isOwnListing,
                primaryLabelHi = "कार्य पूछताछ भेजें",
                primaryLabelEn = "Submit Work Enquiry",
                onPrimaryClick = onEnquire,
                onToggleSave = onToggleSave,
                onReport = onReport,
                primaryTestTag = "labour_enquire_${item.id}"
            )
        }
    }
}

private fun formatLabourWage(language: AppLanguage, item: LabourListing): String = when (item.pricingType) {
    "NEGOTIABLE" -> tr(language, "बातचीत योग्य (Negotiable)", "Negotiable Rate")
    "PER_ACRE" -> "₹${item.priceAmountInr.toInt()} / ${tr(language, "एकड़", "acre")}"
    else -> "₹${item.priceAmountInr.toInt()} / ${tr(language, "दिन", "day")}"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabourListingEditorDialog(
    language: AppLanguage,
    initialMode: LabourListingMode,
    profile: FarmerProfile?,
    existing: LabourListing? = null,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (LabourListing) -> Unit
) {
    var mode by remember { mutableStateOf(existing?.let { LabourListingMode.fromRaw(it.listingMode) } ?: initialMode) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var providerName by remember { mutableStateOf(existing?.providerName ?: profile?.farmerName.orEmpty()) }
    var workCategory by remember { mutableStateOf(existing?.workCategory ?: FarmServicesCatalog.labourWorkCategories.first()) }
    var skillsText by remember { mutableStateOf(existing?.skills?.joinToString(", ").orEmpty()) }
    var workersCount by remember { mutableStateOf((existing?.workersCount ?: 4).toString()) }
    var workDate by remember { mutableStateOf(existing?.workDate ?: "Immediate") }
    var pricingType by remember { mutableStateOf(existing?.pricingType ?: "DAILY_WAGE") }
    var wageText by remember { mutableStateOf(if ((existing?.priceAmountInr ?: 0.0) > 0) existing!!.priceAmountInr.toInt().toString() else "450") }
    var state by remember { mutableStateOf(existing?.state ?: profile?.state.orEmpty()) }
    var district by remember { mutableStateOf(existing?.district ?: profile?.district.orEmpty()) }
    var tehsil by remember { mutableStateOf(existing?.tehsil.orEmpty()) }
    var village by remember { mutableStateOf(existing?.village ?: profile?.village.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var contactHint by remember { mutableStateOf(existing?.contactHint ?: "Contact via Enquiry • 7 AM - 7 PM") }
    var images by remember { mutableStateOf(existing?.images.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (mode == LabourListingMode.LABOUR_REQUIREMENT) {
                    tr(language, "श्रमिक आवश्यकता पोस्ट करें", "Post Labour Requirement")
                } else {
                    tr(language, "श्रमिक उपलब्धता पंजीकृत करें", "Publish Worker Availability")
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabourListingMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(tr(language, m.labelHi, m.labelEn)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text(tr(language, "शीर्षक *", "Listing Title *")) },
                    placeholder = { Text("e.g. 6 Wheat Harvesting Workers Needed") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = providerName,
                    onValueChange = { providerName = it },
                    label = { Text(tr(language, "नाम / समूह का नाम *", "Your / Group Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(tr(language, "कार्य श्रेणी", "Work Category"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FarmServicesCatalog.labourWorkCategories.forEach { cat ->
                        FilterChip(
                            selected = workCategory == cat,
                            onClick = { workCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = workersCount,
                        onValueChange = { workersCount = it.filter { c -> c.isDigit() } },
                        label = { Text(tr(language, "श्रमिक संख्या *", "Workers *")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = workDate,
                        onValueChange = { workDate = it },
                        label = { Text(tr(language, "कार्य तिथि", "Work Date")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DAILY_WAGE" to "Daily Wage", "PER_ACRE" to "Per Acre", "NEGOTIABLE" to "Negotiable").forEach { (code, lbl) ->
                        FilterChip(
                            selected = pricingType == code,
                            onClick = { pricingType = code },
                            label = { Text(lbl) }
                        )
                    }
                }
                if (pricingType != "NEGOTIABLE") {
                    OutlinedTextField(
                        value = wageText,
                        onValueChange = { wageText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(tr(language, "दैनिक / प्रति एकड़ दर (₹)", "Wage / Rate (₹)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = skillsText,
                    onValueChange = { skillsText = it },
                    label = { Text(tr(language, "कौशल (कॉमा से अलग)", "Skills (comma separated)")) },
                    placeholder = { Text("Harvesting, Sowing, Spraying") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text(tr(language, "राज्य *", "State *")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text(tr(language, "जिला *", "District *")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tehsil,
                        onValueChange = { tehsil = it },
                        label = { Text(tr(language, "तहसील", "Tehsil")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        label = { Text(tr(language, "गाँव", "Village")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr(language, "विवरण", "Description")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contactHint,
                    onValueChange = { contactHint = it },
                    label = { Text(tr(language, "संपर्क समय / नोट", "Contact Window / Note")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickerRow(
                    language = language,
                    images = images,
                    onPickUri = { uri -> onCompressPhoto(uri) { b64 -> images = (images + b64).take(3) } },
                    onRemoveAt = { idx -> images = images.filterIndexed { i, _ -> i != idx } }
                )
                errorMsg?.let { Text(it, color = AlertRed, style = MaterialTheme.typography.labelSmall) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length < 3 || providerName.trim().length < 2 || state.trim().length < 2 || district.trim().length < 2) {
                        errorMsg = tr(language, "शीर्षक, नाम, राज्य और जिला अनिवार्य हैं।", "Title, Name, State and District are required.")
                        return@Button
                    }
                    val amount = if (pricingType == "NEGOTIABLE") 0.0 else (wageText.toDoubleOrNull() ?: 0.0)
                    val unit = when (pricingType) {
                        "PER_ACRE" -> "per_acre"
                        "NEGOTIABLE" -> "negotiable"
                        else -> "per_day"
                    }
                    onSave(
                        (existing ?: LabourListing()).copy(
                            providerName = providerName.trim(),
                            listingMode = mode.name,
                            title = title.trim(),
                            description = description.trim(),
                            workCategory = workCategory,
                            skills = skillsText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            workersCount = (workersCount.toIntOrNull() ?: 1).coerceIn(1, 500),
                            workDate = workDate.trim(),
                            pricingType = pricingType,
                            priceAmountInr = amount,
                            pricingUnit = unit,
                            state = state.trim(),
                            district = district.trim(),
                            tehsil = tehsil.trim(),
                            village = village.trim(),
                            contactHint = contactHint.trim(),
                            images = images
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                modifier = Modifier.testTag("labour_save_btn")
            ) { Text(tr(language, "सहेजें", "Publish")) }
        }
    )
}
