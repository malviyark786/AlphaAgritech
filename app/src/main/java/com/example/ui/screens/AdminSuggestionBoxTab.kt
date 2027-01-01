package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Suggestion
import com.example.data.model.SuggestionCategory
import com.example.data.model.SuggestionStatus
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSuggestionBoxTab(
    suggestionsState: UiState<List<Suggestion>>,
    onUpdateSuggestion: (suggestionId: String, status: String, adminResponse: String) -> Unit,
    onDeleteSuggestion: (suggestionId: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var deletingSuggestion by remember { mutableStateOf<Suggestion?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val allSuggestions = (suggestionsState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(allSuggestions, searchQuery, statusFilter, categoryFilter) {
        val q = searchQuery.trim()
        allSuggestions.filter { s ->
            (statusFilter == null || s.status == statusFilter) &&
                (categoryFilter == null || s.category == categoryFilter) &&
                (q.isEmpty() ||
                    s.title.contains(q, ignoreCase = true) ||
                    s.description.contains(q, ignoreCase = true) ||
                    s.farmerName.contains(q, ignoreCase = true) ||
                    (s.farmerLocation?.contains(q, ignoreCase = true) == true) ||
                    (s.adminResponse?.contains(q, ignoreCase = true) == true))
        }
    }

    val newCount = allSuggestions.count { it.status == SuggestionStatus.NEW.name }
    val plannedCount = allSuggestions.count { it.status == SuggestionStatus.PLANNED.name }
    val implementedCount = allSuggestions.count { it.status == SuggestionStatus.IMPLEMENTED.name }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_suggestion_box_tab")
    ) {
        // Clickable KPI Strip for quick filtering
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionKpiPill(
                label = "Total",
                value = allSuggestions.size.toString(),
                bg = MintSurface,
                fg = ForestGreen,
                selected = statusFilter == null,
                onClick = { statusFilter = null },
                modifier = Modifier.weight(1f).testTag("admin_sug_kpi_total")
            )
            SuggestionKpiPill(
                label = "New",
                value = newCount.toString(),
                bg = HarvestGoldContainer,
                fg = DeepAmber,
                selected = statusFilter == SuggestionStatus.NEW.name,
                onClick = {
                    statusFilter = if (statusFilter == SuggestionStatus.NEW.name) null else SuggestionStatus.NEW.name
                },
                modifier = Modifier.weight(1f).testTag("admin_sug_kpi_new")
            )
            SuggestionKpiPill(
                label = "Planned",
                value = plannedCount.toString(),
                bg = SkyBlueContainer,
                fg = SkyBlue,
                selected = statusFilter == SuggestionStatus.PLANNED.name,
                onClick = {
                    statusFilter = if (statusFilter == SuggestionStatus.PLANNED.name) null else SuggestionStatus.PLANNED.name
                },
                modifier = Modifier.weight(1f).testTag("admin_sug_kpi_planned")
            )
            SuggestionKpiPill(
                label = "Live",
                value = implementedCount.toString(),
                bg = MintSurface,
                fg = FieldGreen,
                selected = statusFilter == SuggestionStatus.IMPLEMENTED.name,
                onClick = {
                    statusFilter = if (statusFilter == SuggestionStatus.IMPLEMENTED.name) null else SuggestionStatus.IMPLEMENTED.name
                },
                modifier = Modifier.weight(1f).testTag("admin_sug_kpi_live")
            )
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search feedback by title, farmer, district, or note...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search suggestions") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("admin_suggestions_search_input")
        )

        // Status filter row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("All Status (${allSuggestions.size})") }
                )
            }
            items(SuggestionStatus.entries) { st ->
                val count = allSuggestions.count { it.status == st.name }
                FilterChip(
                    selected = statusFilter == st.name,
                    onClick = { statusFilter = if (statusFilter == st.name) null else st.name },
                    label = { Text("${st.labelEn} ($count)") }
                )
            }
        }

        // Category filter row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = categoryFilter == null,
                    onClick = { categoryFilter = null },
                    label = { Text("All Categories") }
                )
            }
            items(SuggestionCategory.entries) { cat ->
                FilterChip(
                    selected = categoryFilter == cat.name,
                    onClick = { categoryFilter = if (categoryFilter == cat.name) null else cat.name },
                    label = { Text(cat.labelEn) }
                )
            }
        }

        when (suggestionsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = FieldGreen)
            }
            is UiState.Error -> EmptyStateCard(
                icon = Icons.Default.Lightbulb,
                title = "Error Loading Suggestions",
                subtitle = suggestionsState.message,
                modifier = Modifier.padding(16.dp)
            )
            is UiState.Success -> if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Lightbulb,
                    title = "No Suggestions Match",
                    subtitle = if (allSuggestions.isEmpty()) {
                        "Farmer feedback and feature requests submitted from the Suggestion Box tab will appear here live."
                    } else {
                        "Try clearing your search or status/category filters."
                    },
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        AdminSuggestionCard(
                            item = item,
                            dateText = item.createdAt?.toDate()?.let { dateFormatter.format(it) }.orEmpty(),
                            onUpdateSuggestion = onUpdateSuggestion,
                            onRequestDelete = { deletingSuggestion = item }
                        )
                    }
                }
            }
        }
    }

    deletingSuggestion?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingSuggestion = null },
            title = { Text("Delete Suggestion?") },
            text = { Text("Permanently remove \"${target.title}\" from Firestore?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSuggestion(target.id)
                        deletingSuggestion = null
                    }
                ) { Text("Delete", color = AlertRed) }
            },
            dismissButton = {
                TextButton(onClick = { deletingSuggestion = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminSuggestionCard(
    item: Suggestion,
    dateText: String,
    onUpdateSuggestion: (suggestionId: String, status: String, adminResponse: String) -> Unit,
    onRequestDelete: () -> Unit
) {
    val cat = SuggestionCategory.fromRaw(item.category)
    val currentStatus = SuggestionStatus.fromRaw(item.status)
    val (statusBg, statusFg) = suggestionStatusColors(currentStatus)

    var noteText by remember(item.id, item.adminResponse) {
        mutableStateOf(item.adminResponse.orEmpty())
    }
    val hasNoteChanges = noteText.trim() != item.adminResponse.orEmpty().trim()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_suggestion_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(
                    text = cat.labelEn,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        text = currentStatus.labelEn,
                        containerColor = statusBg,
                        contentColor = statusFg
                    )
                    IconButton(
                        onClick = onRequestDelete,
                        modifier = Modifier.testTag("admin_delete_suggestion_${item.id}")
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete suggestion",
                            tint = AlertRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = buildString {
                    append("From: ${item.farmerName}")
                    if (!item.farmerLocation.isNullOrBlank()) append(" • ${item.farmerLocation}")
                    if (dateText.isNotBlank()) append(" • $dateText")
                },
                style = MaterialTheme.typography.labelMedium,
                color = ForestGreen
            )

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 1-Click Direct Status Controls
            Text(
                text = "Update Status (1-Click)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SuggestionStatus.entries.forEach { st ->
                    val isSelected = currentStatus == st
                    val (chipBg, chipFg) = suggestionStatusColors(st)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                onUpdateSuggestion(item.id, st.name, noteText.trim())
                            }
                        },
                        label = {
                            Text(
                                text = st.labelEn,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipBg,
                            selectedLabelColor = chipFg,
                            selectedLeadingIconColor = chipFg
                        ),
                        modifier = Modifier.testTag("admin_quick_status_${item.id}_${st.name}")
                    )
                }
            }

            // Inline Admin Notes / Reply
            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 1000) noteText = it },
                label = { Text("Admin Notes / Reply to Farmer") },
                placeholder = { Text("Add notes or a reply visible to the farmer...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_note_input_${item.id}")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        hasNoteChanges -> "Unsaved note changes"
                        !item.adminResponse.isNullOrBlank() -> "Note synced to farmer"
                        else -> "Optional note (up to 1000 chars)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasNoteChanges) DeepAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        onUpdateSuggestion(item.id, currentStatus.name, noteText.trim())
                    },
                    enabled = hasNoteChanges,
                    colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("admin_save_note_${item.id}")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Note")
                }
            }
        }
    }
}

@Composable
private fun SuggestionKpiPill(
    label: String,
    value: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) BorderStroke(1.5.dp, fg) else null
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = fg)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}
