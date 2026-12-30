package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CropListing
import com.example.data.model.EquipmentListing
import com.example.data.model.SeedData
import com.example.domain.ActiveMarketLocation
import com.example.domain.MarketLocationSource
import com.example.domain.ProximityTier
import com.example.domain.RankedListing
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.InfoBadge
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface

@Composable
fun MarketplaceLocationBar(
    language: AppLanguage,
    activeLocation: ActiveMarketLocation,
    isResolvingLocation: Boolean,
    onRequestLiveLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bgColor, accentColor, icon, headline, subtitle) = when (activeLocation.source) {
        MarketLocationSource.DEVICE_LOCATION -> Quintuple(
            MintSurface,
            ForestGreen,
            Icons.Default.MyLocation,
            tr(language, "नज़दीकी पहले: ${activeLocation.displayLabel}", "Nearby first: ${activeLocation.displayLabel}"),
            tr(language, "लाइव लोकेशन सक्रिय • अखिल भारतीय बाज़ार", "Live location active • All-India Market")
        )
        MarketLocationSource.PROFILE_LOCATION -> Quintuple(
            HarvestGoldContainer,
            DeepAmber,
            Icons.Default.LocationOn,
            tr(language, "प्रोफ़ाइल लोकेशन पहले: ${activeLocation.displayLabel}", "Profile location first: ${activeLocation.displayLabel}"),
            tr(language, "लोकेशन अनुमति बंद — प्रोफ़ाइल स्थान के अनुसार सुझाव", "Location permission off — using your profile location")
        )
        MarketLocationSource.ALL_INDIA -> Quintuple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Default.Public,
            tr(language, "अखिल भारतीय बाज़ार (सभी राज्य)", "All-India Market (All States)"),
            tr(language, "नज़दीकी सुझाव के लिए लोकेशन अनुमति दें", "Allow location for nearby suggestions first")
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("marketplace_location_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isResolvingLocation) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = accentColor
                )
            } else if (activeLocation.source == MarketLocationSource.DEVICE_LOCATION) {
                IconButton(
                    onClick = onRequestLiveLocation,
                    modifier = Modifier.testTag("marketplace_refresh_location_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = tr(language, "लोकेशन रीफ्रेश करें", "Refresh location"),
                        tint = accentColor
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onRequestLiveLocation,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("marketplace_enable_location_btn")
                ) {
                    Text(
                        text = tr(language, "नज़दीकी चालू करें", "Use Live GPS"),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

@Composable
fun ProximityTierBadge(
    language: AppLanguage,
    tier: ProximityTier,
    distanceKm: Int?,
    stateName: String
) {
    val (label, containerColor, contentColor) = when (tier) {
        ProximityTier.SAME_DISTRICT -> Triple(
            tr(language, "नज़दीकी • आपका जिला", "Nearby • Your District"),
            MintSurface,
            ForestGreen
        )
        ProximityTier.NEARBY_RADIUS -> Triple(
            if (distanceKm != null) tr(language, "नज़दीकी (~$distanceKm किमी)", "Nearby (~$distanceKm km)")
            else tr(language, "नज़दीकी क्षेत्र", "Nearby"),
            MintSurface,
            ForestGreen
        )
        ProximityTier.SAME_STATE -> Triple(
            tr(language, "आपका राज्य", "Your State"),
            HarvestGoldContainer,
            DeepAmber
        )
        ProximityTier.OTHER_INDIA -> Triple(
            stateName.ifBlank { tr(language, "भारत", "All India") },
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    InfoBadge(text = label, containerColor = containerColor, contentColor = contentColor)
}

@Composable
fun NearbyCropSuggestionsStrip(
    language: AppLanguage,
    currentUserId: String,
    activeLocation: ActiveMarketLocation,
    suggestions: List<RankedListing<CropListing>>,
    onMessageSeller: (CropListing) -> Unit
) {
    if (suggestions.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = tr(
                language,
                "आपके नज़दीक सुझाव (${activeLocation.displayLabel.ifBlank { "भारत" }})",
                "Suggested Near You (${activeLocation.displayLabel.ifBlank { "India" }})"
            ),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(suggestions.take(6), key = { "sug_crop_${it.item.id}" }) { ranked ->
                val item = ranked.item
                val isOwner = item.ownerId == currentUserId
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isOwner) { onMessageSeller(item) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MintSurface.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProximityTierBadge(language, ranked.tier, ranked.distanceKm, item.state)
                        Text(
                            text = item.cropName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "₹${item.expectedPricePerQtl.toInt()}/Qtl • ${item.quantityQtl} Qtl",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${item.district}, ${item.state}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isOwner) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = FieldGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(language, "1-से-1 चैट करें", "1-to-1 Chat"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = FieldGreen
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
fun NearbyEquipmentSuggestionsStrip(
    language: AppLanguage,
    currentUserId: String,
    activeLocation: ActiveMarketLocation,
    suggestions: List<RankedListing<EquipmentListing>>,
    onMessageOwner: (EquipmentListing) -> Unit
) {
    if (suggestions.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = tr(
                language,
                "आपके नज़दीक कृषि यंत्र (${activeLocation.displayLabel.ifBlank { "भारत" }})",
                "Equipment Near You (${activeLocation.displayLabel.ifBlank { "India" }})"
            ),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(suggestions.take(6), key = { "sug_eq_${it.item.id}" }) { ranked ->
                val eq = ranked.item
                val isOwner = eq.ownerId == currentUserId
                Card(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isOwner) { onMessageOwner(eq) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = HarvestGoldContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, DeepAmber.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProximityTierBadge(language, ranked.tier, ranked.distanceKm, eq.state)
                        Text(
                            text = eq.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "₹${eq.hourlyRateInr.toInt()}/hr • ₹${eq.dailyRateInr.toInt()}/day",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${eq.district}, ${eq.state}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isOwner) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = FieldGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = tr(language, "1-से-1 बुकिंग चैट", "1-to-1 Booking Chat"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = FieldGreen
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndianStateDropdownField(
    language: AppLanguage,
    selectedState: String,
    onSelectState: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedState,
            onValueChange = {},
            readOnly = true,
            label = { Text(tr(language, "राज्य / केंद्र शासित प्रदेश *", "State / Union Territory *")) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            SeedData.indianStates.forEach { stateName ->
                DropdownMenuItem(
                    text = { Text(stateName) },
                    onClick = {
                        onSelectState(stateName)
                        expanded = false
                    }
                )
            }
        }
    }
}
