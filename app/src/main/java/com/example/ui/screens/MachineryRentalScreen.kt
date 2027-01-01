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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.model.FarmerProfile
import com.example.data.model.MachineryCategory
import com.example.data.model.MachineryListing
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
fun MachineryRentalScreen(
    language: AppLanguage,
    currentUserId: String,
    isAdmin: Boolean,
    profile: FarmerProfile?,
    activeLocation: ActiveMarketLocation,
    locationFilter: FarmServiceLocationFilter,
    pagedState: PagedListUiState<MachineryListing>,
    savedIds: Set<String>,
    onLoadInitial: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onLocationFilterChange: (FarmServiceLocationFilter) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onSaveMachinery: (MachineryListing, Boolean, () -> Unit) -> Unit,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onSubmitEnquiry: (ServiceEnquiry, () -> Unit) -> Unit,
    onToggleSave: (SavedServiceItem) -> Unit,
    onReportListing: (ServiceListingReport, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) { onLoadInitial() }

    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var onlyAvailable by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var enquiryTarget by remember { mutableStateOf<MachineryListing?>(null) }
    var reportTarget by remember { mutableStateOf<MachineryListing?>(null) }

    val rankedItems = remember(pagedState.items, locationFilter, activeLocation, categoryFilter, onlyAvailable) {
        FarmServicesFilterEngine.filterAndRankMachinery(
            listings = pagedState.items,
            filter = locationFilter,
            activeLocation = activeLocation,
            machineryCategoryFilter = categoryFilter,
            onlyAvailable = onlyAvailable
        )
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "कृषि मशीनरी किराया", "Machinery Rental"),
                subtitle = tr(language, "ट्रैक्टर, हार्वेस्टर, रोटावेटर व अन्य उपकरण", "Tractors, harvesters, rotavators & equipment"),
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = FieldGreen,
                contentColor = Color.White,
                modifier = Modifier.testTag("machinery_register_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = tr(language, "मशीनरी सूचीबद्ध करें", "List Machinery"))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("machinery_rental_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "machinery_location_bar") {
                FarmServiceLocationFilterBar(
                    language = language,
                    filter = locationFilter,
                    activeLocation = activeLocation,
                    searchPlaceholderHi = "ट्रैक्टर, हार्वेस्टर, ब्रांड या जिला खोजें...",
                    searchPlaceholderEn = "Search tractor, harvester, model or district...",
                    onFilterChange = onLocationFilterChange,
                    onUseDeviceLocation = onUseDeviceLocation
                )
            }

            item(key = "machinery_category_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = categoryFilter == null,
                            onClick = { categoryFilter = null },
                            label = { Text(tr(language, "सभी मशीनरी", "All Machinery")) }
                        )
                    }
                    items(MachineryCategory.entries) { cat ->
                        FilterChip(
                            selected = categoryFilter == cat.name,
                            onClick = { categoryFilter = if (categoryFilter == cat.name) null else cat.name },
                            label = { Text(tr(language, cat.labelHi, cat.labelEn)) }
                        )
                    }
                }
            }

            item(key = "machinery_avail_filter") {
                FilterChip(
                    selected = onlyAvailable,
                    onClick = { onlyAvailable = !onlyAvailable },
                    label = { Text(tr(language, "केवल उपलब्ध मशीनरी दिखाएं", "Available Now Only")) }
                )
            }

            if (pagedState.isLoading && pagedState.items.isEmpty()) {
                item(key = "machinery_loading") {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FieldGreen)
                    }
                }
            } else if (pagedState.errorMessage != null && pagedState.items.isEmpty()) {
                item(key = "machinery_error") {
                    EmptyStateCard(
                        icon = Icons.Default.Agriculture,
                        title = tr(language, "डेटा लोड नहीं हो सका", "Could not load machinery listings"),
                        subtitle = pagedState.errorMessage,
                        actionLabel = tr(language, "पुनः प्रयास करें", "Retry"),
                        onAction = onRefresh
                    )
                }
            } else if (rankedItems.isEmpty()) {
                item(key = "machinery_empty") {
                    EmptyStateCard(
                        icon = Icons.Default.Agriculture,
                        title = tr(language, "इस क्षेत्र में कोई मशीनरी नहीं मिली", "No machinery found nearby"),
                        subtitle = tr(
                            language,
                            "श्रेणी या स्थान फ़िल्टर बदलें, या अपनी कृषि मशीनरी किराए के लिए सूचीबद्ध करें।",
                            "Try changing machinery type or location filters, or list your own equipment for rent."
                        ),
                        actionLabel = tr(language, "मशीनरी सूचीबद्ध करें", "List Your Equipment"),
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(rankedItems, key = { it.item.id }) { ranked ->
                    MachineryListingCard(
                        language = language,
                        ranked = ranked,
                        isSaved = savedIds.contains(ranked.item.id),
                        isOwnListing = ranked.item.providerUserId == currentUserId,
                        onEnquire = { enquiryTarget = ranked.item },
                        onToggleSave = {
                            onToggleSave(
                                SavedServiceItem(
                                    listingId = ranked.item.id,
                                    serviceCategory = FarmServiceType.MACHINERY_RENTAL.name,
                                    listingTitle = ranked.item.title,
                                    providerName = ranked.item.providerName,
                                    locationSummary = ranked.item.locationSummary,
                                    priceSummary = formatMachineryPrimaryRate(language, ranked.item)
                                )
                            )
                        },
                        onReport = { reportTarget = ranked.item }
                    )
                }
                item(key = "machinery_pagination") {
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

    if (showCreateDialog) {
        MachineryListingEditorDialog(
            language = language,
            profile = profile,
            onCompressPhoto = onCompressPhoto,
            onDismiss = { showCreateDialog = false },
            onSave = { item ->
                onSaveMachinery(item, isAdmin) { showCreateDialog = false }
            }
        )
    }

    enquiryTarget?.let { target ->
        EnquirySubmitDialog(
            language = language,
            serviceType = FarmServiceType.MACHINERY_RENTAL,
            listingId = target.id,
            listingTitle = target.title,
            providerUserId = target.providerUserId,
            providerName = target.providerName,
            profile = profile,
            quantityLabelHi = "क्षेत्रफल / घंटे / दिन (जैसे 4 एकड़ या 5 घंटे)",
            quantityLabelEn = "Area / Hours / Days (e.g. 4 acres or 5 hours)",
            onDismiss = { enquiryTarget = null },
            onSubmit = { enq -> onSubmitEnquiry(enq) { enquiryTarget = null } }
        )
    }

    reportTarget?.let { target ->
        ReportListingDialog(
            language = language,
            serviceType = FarmServiceType.MACHINERY_RENTAL,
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
private fun MachineryListingCard(
    language: AppLanguage,
    ranked: RankedServiceItem<MachineryListing>,
    isSaved: Boolean,
    isOwnListing: Boolean,
    onEnquire: () -> Unit,
    onToggleSave: () -> Unit,
    onReport: () -> Unit
) {
    val item = ranked.item
    val cat = MachineryCategory.fromRaw(item.machineryCategory)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("machinery_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                FarmServiceListingImage(
                    imageSource = item.images.firstOrNull(),
                    fallbackDrawableRes = R.drawable.img_service_machinery_1798745938696,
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
                        extraBadgeText = tr(language, cat.labelHi, cat.labelEn)
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Text(
                        text = listOf(item.providerName, item.horsepowerOrSpec).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Text(item.description, style = MaterialTheme.typography.bodySmall)
            }

            // Multi-unit rental rate strip (per hour / day / acre)
            Surface(color = MintSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RateMetricColumn(
                        label = tr(language, "प्रति घंटा", "Per Hour"),
                        amount = item.ratePerHourInr,
                        modifier = Modifier.weight(1f)
                    )
                    RateMetricColumn(
                        label = tr(language, "प्रति दिन", "Per Day"),
                        amount = item.ratePerDayInr,
                        modifier = Modifier.weight(1f)
                    )
                    RateMetricColumn(
                        label = tr(language, "प्रति एकड़", "Per Acre"),
                        amount = item.ratePerAcreInr,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (item.includesOperator) {
                    InfoBadge(
                        text = tr(language, "ड्राइवर सहित", "With Operator"),
                        containerColor = HarvestGoldContainer,
                        contentColor = DeepAmber
                    )
                }
                if (item.includesFuel) {
                    InfoBadge(
                        text = tr(language, "डीज़ल सहित", "Fuel Included"),
                        containerColor = HarvestGoldContainer,
                        contentColor = DeepAmber
                    )
                }
                if (item.brandModel.isNotBlank()) {
                    InfoBadge(text = item.brandModel, containerColor = MintSurface, contentColor = ForestGreen)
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
                Text(item.contactHint, style = MaterialTheme.typography.labelSmall, color = ForestGreen)
            }

            ServiceCardActionStrip(
                language = language,
                isSaved = isSaved,
                isOwnListing = isOwnListing,
                primaryLabelHi = "किराया पूछताछ भेजें",
                primaryLabelEn = "Request Rental Enquiry",
                onPrimaryClick = onEnquire,
                onToggleSave = onToggleSave,
                onReport = onReport,
                primaryTestTag = "machinery_enquire_${item.id}"
            )
        }
    }
}

@Composable
private fun RateMetricColumn(label: String, amount: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (amount > 0) "₹${amount.toInt()}" else "—",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreen
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen.copy(alpha = 0.8f)
        )
    }
}

private fun formatMachineryPrimaryRate(language: AppLanguage, item: MachineryListing): String = when {
    item.primaryPricingUnit == "PER_ACRE" && item.ratePerAcreInr > 0 -> "₹${item.ratePerAcreInr.toInt()}/${tr(language, "एकड़", "acre")}"
    item.primaryPricingUnit == "PER_DAY" && item.ratePerDayInr > 0 -> "₹${item.ratePerDayInr.toInt()}/${tr(language, "दिन", "day")}"
    item.ratePerHourInr > 0 -> "₹${item.ratePerHourInr.toInt()}/${tr(language, "घंटा", "hr")}"
    else -> tr(language, "पूछताछ पर दर", "Rate on Enquiry")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MachineryListingEditorDialog(
    language: AppLanguage,
    profile: FarmerProfile?,
    existing: MachineryListing? = null,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (MachineryListing) -> Unit
) {
    var category by remember { mutableStateOf(existing?.let { MachineryCategory.fromRaw(it.machineryCategory) } ?: MachineryCategory.TRACTOR) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var providerName by remember { mutableStateOf(existing?.providerName ?: profile?.farmerName.orEmpty()) }
    var brandModel by remember { mutableStateOf(existing?.brandModel.orEmpty()) }
    var spec by remember { mutableStateOf(existing?.horsepowerOrSpec.orEmpty()) }
    var perHour by remember { mutableStateOf((existing?.ratePerHourInr ?: 750.0).toInt().toString()) }
    var perDay by remember { mutableStateOf((existing?.ratePerDayInr ?: 5500.0).toInt().toString()) }
    var perAcre by remember { mutableStateOf((existing?.ratePerAcreInr ?: 1200.0).toInt().toString()) }
    var primaryUnit by remember { mutableStateOf(existing?.primaryPricingUnit ?: "PER_HOUR") }
    var includesOperator by remember { mutableStateOf(existing?.includesOperator ?: true) }
    var includesFuel by remember { mutableStateOf(existing?.includesFuel ?: false) }
    var state by remember { mutableStateOf(existing?.state ?: profile?.state.orEmpty()) }
    var district by remember { mutableStateOf(existing?.district ?: profile?.district.orEmpty()) }
    var tehsil by remember { mutableStateOf(existing?.tehsil.orEmpty()) }
    var village by remember { mutableStateOf(existing?.village ?: profile?.village.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var contactHint by remember { mutableStateOf(existing?.contactHint ?: "Submit enquiry to confirm slot") }
    var images by remember { mutableStateOf(existing?.images.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "कृषि मशीनरी सूचीबद्ध करें", "List Agricultural Machinery"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(tr(language, "मशीनरी श्रेणी", "Machinery Category"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MachineryCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(tr(language, cat.labelHi, cat.labelEn)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text(tr(language, "शीर्षक *", "Listing Title *")) },
                    placeholder = { Text("e.g. Mahindra 575 DI + 7ft Rotavator") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = providerName,
                    onValueChange = { providerName = it },
                    label = { Text(tr(language, "मालिक / सेवा प्रदाता का नाम *", "Owner / Provider Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brandModel,
                        onValueChange = { brandModel = it },
                        label = { Text(tr(language, "ब्रांड / मॉडल", "Brand / Model")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = spec,
                        onValueChange = { spec = it },
                        label = { Text(tr(language, "HP / विवरण", "HP / Spec")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = perHour,
                        onValueChange = { perHour = it.filter { c -> c.isDigit() } },
                        label = { Text("₹/Hr") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = perDay,
                        onValueChange = { perDay = it.filter { c -> c.isDigit() } },
                        label = { Text("₹/Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = perAcre,
                        onValueChange = { perAcre = it.filter { c -> c.isDigit() } },
                        label = { Text("₹/Acre") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PER_HOUR" to "Per Hour", "PER_DAY" to "Per Day", "PER_ACRE" to "Per Acre").forEach { (code, lbl) ->
                        FilterChip(
                            selected = primaryUnit == code,
                            onClick = { primaryUnit = code },
                            label = { Text(lbl) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(language, "ऑपरेटर / ड्राइवर शामिल", "Includes Operator"))
                    Switch(checked = includesOperator, onCheckedChange = { includesOperator = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(language, "ईंधन / डीज़ल शामिल", "Includes Fuel"))
                    Switch(checked = includesFuel, onCheckedChange = { includesFuel = it })
                }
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
                    label = { Text(tr(language, "संपर्क नोट", "Contact Note")) },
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
                        errorMsg = tr(language, "शीर्षक, मालिक का नाम, राज्य और जिला अनिवार्य हैं।", "Title, owner name, state and district are required.")
                        return@Button
                    }
                    onSave(
                        (existing ?: MachineryListing()).copy(
                            providerName = providerName.trim(),
                            title = title.trim(),
                            description = description.trim(),
                            machineryCategory = category.name,
                            brandModel = brandModel.trim(),
                            horsepowerOrSpec = spec.trim(),
                            ratePerHourInr = perHour.toDoubleOrNull() ?: 0.0,
                            ratePerDayInr = perDay.toDoubleOrNull() ?: 0.0,
                            ratePerAcreInr = perAcre.toDoubleOrNull() ?: 0.0,
                            primaryPricingUnit = primaryUnit,
                            includesOperator = includesOperator,
                            includesFuel = includesFuel,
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
                modifier = Modifier.testTag("machinery_save_btn")
            ) { Text(tr(language, "सहेजें", "Publish")) }
        }
    )
}
