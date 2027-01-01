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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warehouse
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
import com.example.data.model.SavedServiceItem
import com.example.data.model.ServiceEnquiry
import com.example.data.model.ServiceListingReport
import com.example.data.model.StorageCategory
import com.example.data.model.StorageFacility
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
fun StorageFinderScreen(
    language: AppLanguage,
    currentUserId: String,
    isAdmin: Boolean,
    profile: FarmerProfile?,
    activeLocation: ActiveMarketLocation,
    locationFilter: FarmServiceLocationFilter,
    pagedState: PagedListUiState<StorageFacility>,
    savedIds: Set<String>,
    onLoadInitial: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onLocationFilterChange: (FarmServiceLocationFilter) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onSaveFacility: (StorageFacility, Boolean, () -> Unit) -> Unit,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onSubmitEnquiry: (ServiceEnquiry, () -> Unit) -> Unit,
    onToggleSave: (SavedServiceItem) -> Unit,
    onReportListing: (ServiceListingReport, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) { onLoadInitial() }

    var storageCategoryFilter by remember { mutableStateOf<String?>(null) }
    var cropFilter by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var enquiryTarget by remember { mutableStateOf<StorageFacility?>(null) }
    var reportTarget by remember { mutableStateOf<StorageFacility?>(null) }

    val rankedItems = remember(pagedState.items, locationFilter, activeLocation, storageCategoryFilter, cropFilter) {
        FarmServicesFilterEngine.filterAndRankStorage(
            facilities = pagedState.items,
            filter = locationFilter,
            activeLocation = activeLocation,
            storageCategoryFilter = storageCategoryFilter,
            cropTypeFilter = cropFilter
        )
    }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "भंडारण व कोल्ड स्टोरेज", "Storage Finder"),
                subtitle = tr(language, "नज़दीकी गोदाम व कोल्ड स्टोरेज खोजें", "Warehouses & cold storage facilities"),
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = FieldGreen,
                contentColor = Color.White,
                modifier = Modifier.testTag("storage_register_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = tr(language, "भंडारण सुविधा जोड़ें", "Register Storage Facility"))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("storage_finder_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "storage_location_bar") {
                FarmServiceLocationFilterBar(
                    language = language,
                    filter = locationFilter,
                    activeLocation = activeLocation,
                    searchPlaceholderHi = "गोदाम, कोल्ड स्टोरेज, फसल या जिला खोजें...",
                    searchPlaceholderEn = "Search warehouse, cold storage, crop or district...",
                    onFilterChange = onLocationFilterChange,
                    onUseDeviceLocation = onUseDeviceLocation
                )
            }

            item(key = "storage_category_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = storageCategoryFilter == null,
                            onClick = { storageCategoryFilter = null },
                            label = { Text(tr(language, "सभी प्रकार", "All Types")) }
                        )
                    }
                    items(StorageCategory.entries) { cat ->
                        FilterChip(
                            selected = storageCategoryFilter == cat.name,
                            onClick = {
                                storageCategoryFilter = if (storageCategoryFilter == cat.name) null else cat.name
                            },
                            label = { Text(tr(language, cat.labelHi, cat.labelEn)) }
                        )
                    }
                }
            }

            item(key = "storage_crop_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = cropFilter == null,
                            onClick = { cropFilter = null },
                            label = { Text(tr(language, "सभी फसलें", "All Crops")) }
                        )
                    }
                    items(FarmServicesCatalog.storageCropTypes) { crop ->
                        FilterChip(
                            selected = cropFilter == crop,
                            onClick = { cropFilter = if (cropFilter == crop) null else crop },
                            label = { Text(crop) }
                        )
                    }
                }
            }

            if (pagedState.isLoading && pagedState.items.isEmpty()) {
                item(key = "storage_loading") {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FieldGreen)
                    }
                }
            } else if (pagedState.errorMessage != null && pagedState.items.isEmpty()) {
                item(key = "storage_error") {
                    EmptyStateCard(
                        icon = Icons.Default.Warehouse,
                        title = tr(language, "डेटा लोड नहीं हो सका", "Could not load storage facilities"),
                        subtitle = pagedState.errorMessage,
                        actionLabel = tr(language, "पुनः प्रयास करें", "Retry"),
                        onAction = onRefresh
                    )
                }
            } else if (rankedItems.isEmpty()) {
                item(key = "storage_empty") {
                    EmptyStateCard(
                        icon = Icons.Default.Warehouse,
                        title = tr(language, "इस क्षेत्र में कोई भंडारण सुविधा नहीं मिली", "No storage facilities found nearby"),
                        subtitle = tr(
                            language,
                            "फ़सल या जिला फ़िल्टर बदलें, या अपना गोदाम / कोल्ड स्टोरेज पंजीकृत करें।",
                            "Adjust crop or district filters, or register your warehouse or cold storage facility."
                        ),
                        actionLabel = tr(language, "सुविधा पंजीकृत करें", "Register Facility"),
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(rankedItems, key = { it.item.id }) { ranked ->
                    StorageFacilityCard(
                        language = language,
                        ranked = ranked,
                        isSaved = savedIds.contains(ranked.item.id),
                        isOwnListing = ranked.item.providerUserId == currentUserId,
                        onEnquire = { enquiryTarget = ranked.item },
                        onToggleSave = {
                            onToggleSave(
                                SavedServiceItem(
                                    listingId = ranked.item.id,
                                    serviceCategory = FarmServiceType.STORAGE_FINDER.name,
                                    listingTitle = ranked.item.title,
                                    providerName = ranked.item.providerName,
                                    locationSummary = ranked.item.locationSummary,
                                    priceSummary = formatStoragePrice(language, ranked.item)
                                )
                            )
                        },
                        onReport = { reportTarget = ranked.item }
                    )
                }
                item(key = "storage_pagination") {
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
        StorageFacilityEditorDialog(
            language = language,
            profile = profile,
            onCompressPhoto = onCompressPhoto,
            onDismiss = { showCreateDialog = false },
            onSave = { fac ->
                onSaveFacility(fac, isAdmin) { showCreateDialog = false }
            }
        )
    }

    enquiryTarget?.let { target ->
        EnquirySubmitDialog(
            language = language,
            serviceType = FarmServiceType.STORAGE_FINDER,
            listingId = target.id,
            listingTitle = target.title,
            providerUserId = target.providerUserId,
            providerName = target.providerName,
            profile = profile,
            quantityLabelHi = "फसल व मात्रा (जैसे 80 क्विंटल आलू / 3 माह)",
            quantityLabelEn = "Crop & Quantity (e.g. 80 Quintals Potato, 3 months)",
            onDismiss = { enquiryTarget = null },
            onSubmit = { enq -> onSubmitEnquiry(enq) { enquiryTarget = null } }
        )
    }

    reportTarget?.let { target ->
        ReportListingDialog(
            language = language,
            serviceType = FarmServiceType.STORAGE_FINDER,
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
private fun StorageFacilityCard(
    language: AppLanguage,
    ranked: RankedServiceItem<StorageFacility>,
    isSaved: Boolean,
    isOwnListing: Boolean,
    onEnquire: () -> Unit,
    onToggleSave: () -> Unit,
    onReport: () -> Unit
) {
    val item = ranked.item
    val cat = StorageCategory.fromRaw(item.storageCategory)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("storage_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                FarmServiceListingImage(
                    imageSource = item.images.firstOrNull(),
                    fallbackDrawableRes = R.drawable.img_service_storage_1798745938833,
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
                        text = item.providerName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (item.description.isNotBlank()) {
                Text(item.description, style = MaterialTheme.typography.bodySmall)
            }

            Surface(color = MintSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = formatStoragePrice(language, item),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestGreen
                    )
                    if (item.capacityVerified) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tr(
                                    language,
                                    "सत्यापित उपलब्ध क्षमता: ${item.availableCapacityMt.toInt()} MT (कुल ${item.totalCapacityMt.toInt()} MT)",
                                    "Verified Available Capacity: ${item.availableCapacityMt.toInt()} MT (of ${item.totalCapacityMt.toInt()} MT)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ForestGreen
                            )
                        }
                    } else {
                        Text(
                            text = tr(
                                language,
                                "उपलब्ध क्षमता पूछताछ पर पुष्टि की जाएगी",
                                "Available capacity confirmed upon enquiry"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            if (item.supportedCrops.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.supportedCrops.forEach { crop ->
                        InfoBadge(text = crop, containerColor = HarvestGoldContainer, contentColor = DeepAmber)
                    }
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = FieldGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${item.address} • ${item.district}, ${item.state}",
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
                primaryLabelHi = "भंडारण पूछताछ भेजें",
                primaryLabelEn = "Submit Storage Enquiry",
                onPrimaryClick = onEnquire,
                onToggleSave = onToggleSave,
                onReport = onReport,
                primaryTestTag = "storage_enquire_${item.id}"
            )
        }
    }
}

private fun formatStoragePrice(language: AppLanguage, item: StorageFacility): String {
    if (item.pricingUnit == "NEGOTIABLE" || item.priceAmountInr <= 0.0) {
        return tr(language, "शुल्क बातचीत योग्य", "Charges Negotiable")
    }
    val unitLabel = FarmServicesCatalog.storagePricingUnits
        .firstOrNull { it.first == item.pricingUnit }?.second ?: "₹ / Quintal / Month"
    return "₹${item.priceAmountInr.toInt()} (${unitLabel.removePrefix("₹ ")})"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StorageFacilityEditorDialog(
    language: AppLanguage,
    profile: FarmerProfile?,
    existing: StorageFacility? = null,
    onCompressPhoto: (Uri, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (StorageFacility) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var providerName by remember { mutableStateOf(existing?.providerName ?: profile?.farmerName.orEmpty()) }
    var category by remember { mutableStateOf(existing?.let { StorageCategory.fromRaw(it.storageCategory) } ?: StorageCategory.COLD_STORAGE) }
    var selectedCrops by remember { mutableStateOf(existing?.supportedCrops?.toSet() ?: setOf("Wheat", "Potato")) }
    var totalCap by remember { mutableStateOf((existing?.totalCapacityMt ?: 2000.0).toInt().toString()) }
    var availCap by remember { mutableStateOf((existing?.availableCapacityMt ?: 500.0).toInt().toString()) }
    var priceText by remember { mutableStateOf((existing?.priceAmountInr ?: 120.0).toInt().toString()) }
    var pricingUnit by remember { mutableStateOf(existing?.pricingUnit ?: "PER_QUINTAL_MONTH") }
    var address by remember { mutableStateOf(existing?.address.orEmpty()) }
    var state by remember { mutableStateOf(existing?.state ?: profile?.state.orEmpty()) }
    var district by remember { mutableStateOf(existing?.district ?: profile?.district.orEmpty()) }
    var tehsil by remember { mutableStateOf(existing?.tehsil.orEmpty()) }
    var village by remember { mutableStateOf(existing?.village ?: profile?.village.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var contactHint by remember { mutableStateOf(existing?.contactHint ?: "Office hours 9 AM - 6 PM • Submit enquiry") }
    var images by remember { mutableStateOf(existing?.images.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "भंडारण सुविधा पंजीकृत करें", "Register Storage Facility"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text(tr(language, "गोदाम / कोल्ड स्टोरेज का नाम *", "Facility Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = providerName,
                    onValueChange = { providerName = it },
                    label = { Text(tr(language, "संचालक / कंपनी का नाम *", "Operator / Provider Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(tr(language, "भंडारण प्रकार", "Storage Category"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StorageCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(tr(language, cat.labelHi, cat.labelEn)) }
                        )
                    }
                }
                Text(tr(language, "समर्थित फसलें", "Supported Crops"), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FarmServicesCatalog.storageCropTypes.forEach { crop ->
                        val active = crop in selectedCrops
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedCrops = if (active) selectedCrops - crop else selectedCrops + crop
                            },
                            label = { Text(crop) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = totalCap,
                        onValueChange = { totalCap = it.filter { c -> c.isDigit() } },
                        label = { Text(tr(language, "कुल क्षमता (MT)", "Total MT")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = availCap,
                        onValueChange = { availCap = it.filter { c -> c.isDigit() } },
                        label = { Text(tr(language, "उपलब्ध (MT)", "Avail MT")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(tr(language, "भंडारण शुल्क (₹)", "Storage Charge (₹)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FarmServicesCatalog.storagePricingUnits.forEach { (code, lbl) ->
                        FilterChip(
                            selected = pricingUnit == code,
                            onClick = { pricingUnit = code },
                            label = { Text(lbl) }
                        )
                    }
                }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; errorMsg = null },
                    label = { Text(tr(language, "पूरा पता *", "Full Address *")) },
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
                        label = { Text(tr(language, "गाँव / क्षेत्र", "Village / Town")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr(language, "सुविधा विवरण", "Facility Description")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contactHint,
                    onValueChange = { contactHint = it },
                    label = { Text(tr(language, "संपर्क समय / नोट", "Contact Note")) },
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
                    if (title.trim().length < 3 || providerName.trim().length < 2 || address.trim().length < 2 || state.trim().length < 2 || district.trim().length < 2) {
                        errorMsg = tr(language, "नाम, पता, राज्य और जिला अनिवार्य हैं।", "Facility name, operator, address, state and district are required.")
                        return@Button
                    }
                    onSave(
                        (existing ?: StorageFacility()).copy(
                            providerName = providerName.trim(),
                            title = title.trim(),
                            description = description.trim(),
                            storageCategory = category.name,
                            supportedCrops = selectedCrops.toList().ifEmpty { listOf("Wheat") },
                            totalCapacityMt = totalCap.toDoubleOrNull() ?: 0.0,
                            availableCapacityMt = availCap.toDoubleOrNull() ?: 0.0,
                            priceAmountInr = if (pricingUnit == "NEGOTIABLE") 0.0 else (priceText.toDoubleOrNull() ?: 0.0),
                            pricingUnit = pricingUnit,
                            address = address.trim(),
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
                modifier = Modifier.testTag("storage_save_btn")
            ) { Text(tr(language, "सहेजें", "Publish")) }
        }
    )
}
