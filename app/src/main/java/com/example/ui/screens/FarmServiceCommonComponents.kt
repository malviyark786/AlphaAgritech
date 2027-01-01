package com.example.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.EnquiryStatus
import com.example.data.model.FarmServiceType
import com.example.data.model.FarmerProfile
import com.example.data.model.SeedData
import com.example.data.model.ServiceEnquiry
import com.example.data.model.ServiceListingReport
import com.example.data.model.VerificationStatus
import com.example.domain.ActiveMarketLocation
import com.example.domain.FarmServiceLocationFilter
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.InfoBadge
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
fun FarmServiceListingImage(
    imageSource: String?,
    fallbackDrawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = remember(imageSource) {
        if (imageSource != null && imageSource.startsWith("data:image")) {
            val base64Part = imageSource.substringAfter(",", "")
            if (base64Part.isNotEmpty()) {
                runCatching {
                    val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                }.getOrNull()
            } else null
        } else null
    }

    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else if (!imageSource.isNullOrBlank() && imageSource.startsWith("http")) {
        AsyncImage(
            model = imageSource,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = fallbackDrawableRes,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FarmServiceLocationFilterBar(
    language: AppLanguage,
    filter: FarmServiceLocationFilter,
    activeLocation: ActiveMarketLocation,
    searchPlaceholderHi: String,
    searchPlaceholderEn: String,
    onFilterChange: (FarmServiceLocationFilter) -> Unit,
    onUseDeviceLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLocationDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = filter.searchQuery,
            onValueChange = { onFilterChange(filter.copy(searchQuery = it)) },
            placeholder = { Text(tr(language, searchPlaceholderHi, searchPlaceholderEn)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ForestGreen) },
            trailingIcon = {
                if (filter.searchQuery.isNotBlank()) {
                    IconButton(onClick = { onFilterChange(filter.copy(searchQuery = "")) }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("farm_service_search_input")
        )

        Surface(
            color = MintSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        val activeLabel = when {
                            filter.summaryLabel.isNotBlank() -> filter.summaryLabel
                            activeLocation.displayLabel.isNotBlank() -> activeLocation.displayLabel
                            else -> tr(language, "संपूर्ण भारत (सभी क्षेत्र)", "All India (No location filter)")
                        }
                        Text(
                            text = activeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val distNote = filter.maxDistanceKm?.let {
                            tr(language, "दूरी सीमा: $it किमी", "Within $it km")
                        } ?: tr(
                            language,
                            "सहेजे गए स्थान से प्राथमिकता • मैन्युअल फ़िल्टर उपलब्ध",
                            "Prioritized by saved location • Manual filter available"
                        )
                        Text(
                            text = distNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreen.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onUseDeviceLocation,
                    modifier = Modifier.testTag("farm_service_gps_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = tr(language, "अनुमानित लोकेशन लें", "Use approximate device location"),
                        tint = FieldGreen
                    )
                }
                IconButton(
                    onClick = { showLocationDialog = true },
                    modifier = Modifier.testTag("farm_service_filter_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = tr(language, "स्थान व दूरी फ़िल्टर", "Location and distance filters"),
                        tint = ForestGreen
                    )
                }
            }
        }
    }

    if (showLocationDialog) {
        LocationFilterDialog(
            language = language,
            initial = filter,
            onDismiss = { showLocationDialog = false },
            onApply = { updated ->
                onFilterChange(updated)
                showLocationDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocationFilterDialog(
    language: AppLanguage,
    initial: FarmServiceLocationFilter,
    onDismiss: () -> Unit,
    onApply: (FarmServiceLocationFilter) -> Unit
) {
    var state by remember { mutableStateOf(initial.state) }
    var district by remember { mutableStateOf(initial.district) }
    var tehsil by remember { mutableStateOf(initial.tehsil) }
    var village by remember { mutableStateOf(initial.village) }
    var maxDistance by remember { mutableStateOf(initial.maxDistanceKm) }
    val distanceOptions = listOf(null, 25, 50, 100, 200)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "स्थान व दूरी फ़िल्टर", "Location & Distance Filters"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state,
                    onValueChange = { state = it },
                    label = { Text(tr(language, "राज्य (State)", "State")) },
                    placeholder = { Text("e.g. Uttar Pradesh, Madhya Pradesh") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SeedData.indianStates.take(6).forEach { quickState ->
                        FilterChip(
                            selected = state.equals(quickState, ignoreCase = true),
                            onClick = { state = if (state.equals(quickState, ignoreCase = true)) "" else quickState },
                            label = { Text(quickState, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text(tr(language, "जिला (District)", "District")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tehsil,
                    onValueChange = { tehsil = it },
                    label = { Text(tr(language, "तहसील (Tehsil)", "Tehsil")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text(tr(language, "गाँव (Village)", "Village")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = tr(language, "अधिकतम दूरी (किमी)", "Maximum Distance"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    distanceOptions.forEach { km ->
                        FilterChip(
                            selected = maxDistance == km,
                            onClick = { maxDistance = km },
                            label = {
                                Text(
                                    if (km == null) tr(language, "सभी", "Any")
                                    else "$km km"
                                )
                            }
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onApply(FarmServiceLocationFilter(searchQuery = initial.searchQuery))
                }
            ) { Text(tr(language, "रीसेट", "Reset")) }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(
                        initial.copy(
                            state = state.trim(),
                            district = district.trim(),
                            tehsil = tehsil.trim(),
                            village = village.trim(),
                            maxDistanceKm = maxDistance
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen)
            ) { Text(tr(language, "लागू करें", "Apply")) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceListingBadgesRow(
    language: AppLanguage,
    verificationStatus: String,
    featured: Boolean,
    sponsored: Boolean,
    sponsoredLabel: String,
    availabilityStatus: String,
    distanceKm: Int?,
    extraBadgeText: String? = null
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (sponsored) {
            InfoBadge(
                text = sponsoredLabel.ifBlank { tr(language, "प्रायोजित", "Sponsored") },
                containerColor = HarvestGoldContainer,
                contentColor = DeepAmber
            )
        }
        if (featured && !sponsored) {
            InfoBadge(
                text = tr(language, "प्रमुख सेवा", "Featured"),
                containerColor = HarvestGoldContainer,
                contentColor = DeepAmber
            )
        }
        if (verificationStatus == VerificationStatus.APPROVED.name) {
            Surface(color = MintSurface, shape = RoundedCornerShape(999.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = ForestGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = tr(language, "सत्यापित", "Verified"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                }
            }
        } else {
            val st = VerificationStatus.fromRaw(verificationStatus)
            InfoBadge(
                text = tr(language, st.labelHi, st.labelEn),
                containerColor = HarvestGoldContainer,
                contentColor = DeepAmber
            )
        }
        val availBg = if (availabilityStatus == "AVAILABLE") MintSurface else AlertRedContainer
        val availTint = if (availabilityStatus == "AVAILABLE") ForestGreen else AlertRed
        InfoBadge(text = availabilityStatus, containerColor = availBg, contentColor = availTint)
        if (distanceKm != null) {
            InfoBadge(
                text = "~$distanceKm km",
                containerColor = SkyBlueContainer,
                contentColor = SkyBlue
            )
        }
        if (!extraBadgeText.isNullOrBlank()) {
            InfoBadge(text = extraBadgeText, containerColor = MintSurface, contentColor = ForestGreen)
        }
    }
}

@Composable
fun ServiceCardActionStrip(
    language: AppLanguage,
    isSaved: Boolean,
    isOwnListing: Boolean,
    primaryLabelHi: String,
    primaryLabelEn: String,
    onPrimaryClick: () -> Unit,
    onToggleSave: () -> Unit,
    onReport: () -> Unit,
    primaryTestTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Button(
            onClick = onPrimaryClick,
            enabled = !isOwnListing,
            colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .testTag(primaryTestTag)
        ) {
            Text(
                text = if (isOwnListing) {
                    tr(language, "आपकी सूची", "Your Listing")
                } else {
                    tr(language, primaryLabelHi, primaryLabelEn)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onToggleSave) {
            Icon(
                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = tr(language, "पसंदीदा में सहेजें", "Save favourite"),
                tint = if (isSaved) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!isOwnListing) {
            IconButton(onClick = onReport) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = tr(language, "रिपोर्ट करें", "Report listing"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EnquirySubmitDialog(
    language: AppLanguage,
    serviceType: FarmServiceType,
    listingId: String,
    listingTitle: String,
    providerUserId: String,
    providerName: String,
    profile: FarmerProfile?,
    quantityLabelHi: String,
    quantityLabelEn: String,
    onDismiss: () -> Unit,
    onSubmit: (ServiceEnquiry) -> Unit
) {
    var farmerName by remember { mutableStateOf(profile?.farmerName.orEmpty()) }
    var farmerPhone by remember { mutableStateOf(profile?.mobileNumber.orEmpty()) }
    var farmerLocation by remember {
        mutableStateOf(
            listOf(profile?.village.orEmpty(), profile?.district.orEmpty(), profile?.state.orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(", ")
        )
    }
    var preferredDate by remember { mutableStateOf("") }
    var quantityOrDuration by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(tr(language, "सेवा पूछताछ भेजें", "Submit Service Enquiry"), fontWeight = FontWeight.Bold)
                Text(
                    text = "$listingTitle • $providerName",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForestGreen,
                    maxLines = 2
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(color = HarvestGoldContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = tr(
                            language,
                            "नोट: पूछताछ भेजना बुकिंग की पुष्टि नहीं है। प्रदाता द्वारा स्वीकार किए जाने पर ही सेवा पक्की मानी जाएगी।",
                            "Note: Submitting an enquiry does not confirm a booking until the provider accepts."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepAmber,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                OutlinedTextField(
                    value = farmerName,
                    onValueChange = { farmerName = it },
                    label = { Text(tr(language, "आपका नाम *", "Your Name *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = farmerPhone,
                    onValueChange = { farmerPhone = it },
                    label = { Text(tr(language, "संपर्क नंबर (केवल प्रदाता को दिखेगा)", "Contact Phone (Shared only with provider)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = farmerLocation,
                    onValueChange = { farmerLocation = it },
                    label = { Text(tr(language, "गाँव / जिला", "Village / District")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = preferredDate,
                    onValueChange = { preferredDate = it },
                    label = { Text(tr(language, "पसंदीदा तिथि (जैसे 15 Nov)", "Preferred Date (e.g. 15 Nov)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quantityOrDuration,
                    onValueChange = { quantityOrDuration = it },
                    label = { Text(tr(language, quantityLabelHi, quantityLabelEn)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it; errorText = null },
                    label = { Text(tr(language, "आवश्यकता विवरण *", "Requirement Details *")) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let {
                    Text(it, color = AlertRed, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(language, "रद्द करें", "Cancel")) }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (farmerName.trim().length < 2 || message.trim().length < 3) {
                        errorText = tr(language, "कृपया नाम और आवश्यकता विवरण भरें।", "Please enter your name and requirement details.")
                        return@Button
                    }
                    onSubmit(
                        ServiceEnquiry(
                            listingId = listingId,
                            serviceCategory = serviceType.name,
                            listingTitle = listingTitle,
                            farmerName = farmerName.trim(),
                            farmerPhone = farmerPhone.trim(),
                            providerUserId = providerUserId,
                            providerName = providerName,
                            farmerLocation = farmerLocation.trim(),
                            preferredDate = preferredDate.trim(),
                            quantityOrDuration = quantityOrDuration.trim(),
                            message = message.trim(),
                            status = EnquiryStatus.PENDING.name
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                modifier = Modifier.testTag("submit_enquiry_confirm_btn")
            ) { Text(tr(language, "पूछताछ भेजें", "Send Enquiry")) }
        }
    )
}

@Composable
fun ReportListingDialog(
    language: AppLanguage,
    serviceType: FarmServiceType,
    listingId: String,
    listingTitle: String,
    reporterName: String,
    onDismiss: () -> Unit,
    onSubmit: (ServiceListingReport) -> Unit
) {
    val reasons = listOf(
        "Fake or misleading pricing",
        "Incorrect location or availability",
        "Spam or inappropriate content",
        "Provider unresponsive / suspicious"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(language, "सूची की रिपोर्ट करें", "Report Listing"), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(listingTitle, style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                reasons.forEach { reason ->
                    FilterChip(
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        label = { Text(reason) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text(tr(language, "अतिरिक्त जानकारी (वैकल्पिक)", "Additional Details (Optional)")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(language, "बंद करें", "Cancel")) }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        ServiceListingReport(
                            reporterName = reporterName.ifBlank { "Farmer" },
                            listingId = listingId,
                            serviceCategory = serviceType.name,
                            listingTitle = listingTitle,
                            reason = selectedReason,
                            details = details.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
            ) { Text(tr(language, "रिपोर्ट भेजें", "Submit Report")) }
        }
    )
}

@Composable
fun PhotoPickerRow(
    language: AppLanguage,
    images: List<String>,
    onPickUri: (Uri) -> Unit,
    onRemoveAt: (Int) -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickUri(uri)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr(language, "फ़ोटो (${images.size}/3)", "Photos (${images.size}/3)"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = images.size < 3,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr(language, "फ़ोटो जोड़ें", "Add Photo"))
            }
        }
        if (images.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                images.forEachIndexed { idx, img ->
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        FarmServiceListingImage(
                            imageSource = img,
                            fallbackDrawableRes = com.example.R.drawable.img_service_machinery_1798745938696,
                            contentDescription = "Selected photo ${idx + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { onRemoveAt(idx) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaginationFooter(
    language: AppLanguage,
    hasMore: Boolean,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit
) {
    if (isLoadingMore) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), color = FieldGreen)
        }
    } else if (hasMore) {
        OutlinedButton(
            onClick = onLoadMore,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("farm_services_load_more_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(tr(language, "और सेवाएं लोड करें", "Load More Services"))
        }
    }
}

@Composable
fun EnquiryStatusPill(language: AppLanguage, rawStatus: String) {
    val st = EnquiryStatus.fromRaw(rawStatus)
    val (bg, fg) = when (st) {
        EnquiryStatus.PENDING -> HarvestGoldContainer to DeepAmber
        EnquiryStatus.ACCEPTED, EnquiryStatus.COMPLETED -> MintSurface to ForestGreen
        EnquiryStatus.CONTACTED -> SkyBlueContainer to SkyBlue
        EnquiryStatus.REJECTED, EnquiryStatus.CANCELLED -> AlertRedContainer to AlertRed
    }
    InfoBadge(text = tr(language, st.labelHi, st.labelEn), containerColor = bg, contentColor = fg)
}
