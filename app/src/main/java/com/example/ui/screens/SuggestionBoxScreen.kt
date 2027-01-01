package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FarmerProfile
import com.example.data.model.Suggestion
import com.example.data.model.SuggestionCategory
import com.example.data.model.SuggestionStatus
import com.example.data.model.UiState
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.KisanTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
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
fun SuggestionBoxScreen(
    language: AppLanguage,
    profile: FarmerProfile?,
    suggestionsState: UiState<List<Suggestion>>,
    onSubmitSuggestion: (
        category: String,
        title: String,
        description: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteSuggestion: (String) -> Unit
) {
    val isEn = language == AppLanguage.EN
    var selectedCategory by remember { mutableStateOf(SuggestionCategory.FEATURE_REQUEST) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Suggestion?>(null) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            KisanTopBar(
                title = tr(language, "सुझाव पेटी", "Suggestion Box"),
                subtitle = tr(
                    language,
                    "प्रतिक्रिया और नई सुविधाओं के सुझाव सीधे भेजें",
                    "Share feedback & feature requests with AlphaAgritech"
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("suggestion_box_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner Card
            item(key = "suggestion_hero") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MintSurface),
                    border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ForestGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = tr(language, "सुझाव पेटी", "Suggestion Box"),
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr(language, "आपकी आवाज़ से बेहतर बनता है ऐप", "Help Shape AlphaAgritech"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            Text(
                                text = tr(
                                    language,
                                    "कोई नई सुविधा, नई फसल गाइड, स्थानीय मंडी या सुधार का सुझाव दें — एडमिन टीम हर सुझाव की समीक्षा करती है।",
                                    "Request a new feature, local mandi, crop guide, or improvement — our team reviews every submission."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreen.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Submission Form Card
            item(key = "suggestion_form_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = tr(language, "नया सुझाव या प्रतिक्रिया लिखें", "Submit Feedback or Feature Request"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )

                        Text(
                            text = tr(language, "श्रेणी चुनें", "Select Category"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SuggestionCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(if (isEn) cat.labelEn else cat.labelHi) },
                                    modifier = Modifier.testTag("suggestion_cat_${cat.name.lowercase()}")
                                )
                            }
                        }

                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                if (it.length <= 120) {
                                    title = it
                                    formError = null
                                }
                            },
                            label = { Text(tr(language, "सुझाव का शीर्षक *", "Suggestion Title *")) },
                            placeholder = {
                                Text(
                                    tr(
                                        language,
                                        "उदा. नज़दीकी मिट्टी जांच केंद्र जोड़ें",
                                        "e.g. Add nearby soil testing lab finder"
                                    )
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("suggestion_title_input")
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = {
                                if (it.length <= 2000) {
                                    description = it
                                    formError = null
                                }
                            },
                            label = { Text(tr(language, "विस्तृत विवरण *", "Details & How It Helps *")) },
                            placeholder = {
                                Text(
                                    tr(
                                        language,
                                        "बताएं कि यह सुविधा या सुधार आपकी खेती में कैसे मदद करेगा...",
                                        "Describe your idea, feedback, or feature request in detail..."
                                    )
                                )
                            },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("suggestion_description_input")
                        )

                        if (profile != null && profile.district.isNotBlank()) {
                            Text(
                                text = tr(
                                    language,
                                    "भेजने वाला: ${profile.farmerName.ifBlank { "किसान" }} • ${profile.district}, ${profile.state}",
                                    "Submitting as: ${profile.farmerName.ifBlank { "Farmer" }} • ${profile.district}, ${profile.state}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!formError.isNullOrBlank()) {
                            Text(
                                text = formError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = AlertRed,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Button(
                            onClick = {
                                val cleanTitle = title.trim()
                                val cleanDesc = description.trim()
                                when {
                                    cleanTitle.length < 3 -> {
                                        formError = tr(
                                            language,
                                            "कृपया कम से कम 3 अक्षरों का शीर्षक लिखें।",
                                            "Please enter a title of at least 3 characters."
                                        )
                                    }
                                    cleanDesc.length < 6 -> {
                                        formError = tr(
                                            language,
                                            "कृपया कम से कम 6 अक्षरों में विवरण लिखें।",
                                            "Please share at least 6 characters of details."
                                        )
                                    }
                                    !isSubmitting -> {
                                        isSubmitting = true
                                        onSubmitSuggestion(selectedCategory.name, cleanTitle, cleanDesc) {
                                            title = ""
                                            description = ""
                                            selectedCategory = SuggestionCategory.FEATURE_REQUEST
                                            isSubmitting = false
                                        }
                                        // Safety reset in case of validation/network failure where onDone isn't invoked
                                        isSubmitting = false
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_suggestion_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tr(language, "सुझाव भेजें", "Submit Suggestion"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // My Submitted Suggestions History
            item(key = "my_suggestions_header") {
                val count = (suggestionsState as? UiState.Success)?.data?.size ?: 0
                SectionHeader(
                    title = tr(language, "मेरे भेजे गए सुझाव ($count)", "My Submitted Suggestions ($count)")
                )
            }

            when (suggestionsState) {
                is UiState.Loading -> {
                    item(key = "suggestions_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = FieldGreen)
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "suggestions_error") {
                        EmptyStateCard(
                            icon = Icons.Default.Lightbulb,
                            title = tr(language, "सुझाव लोड नहीं हो सके", "Unable to Load Suggestions"),
                            subtitle = suggestionsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val items = suggestionsState.data
                    if (items.isEmpty()) {
                        item(key = "suggestions_empty") {
                            EmptyStateCard(
                                icon = Icons.Default.Lightbulb,
                                title = tr(language, "अभी तक कोई सुझाव नहीं भेजा गया", "No Suggestions Yet"),
                                subtitle = tr(
                                    language,
                                    "ऊपर दिए गए फॉर्म से अपना पहला सुझाव या फीचर अनुरोध भेजें और यहाँ उसकी लाइव स्थिति देखें।",
                                    "Submit your first idea or feedback above and track live updates from the AlphaAgritech team here."
                                )
                            )
                        }
                    } else {
                        items(items, key = { it.id }) { suggestion ->
                            FarmerSuggestionCard(
                                language = language,
                                suggestion = suggestion,
                                dateText = suggestion.createdAt?.toDate()?.let { dateFormatter.format(it) }.orEmpty(),
                                onDeleteClick = { pendingDelete = suggestion }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(tr(language, "सुझाव हटाएं?", "Remove Suggestion?")) },
            text = {
                Text(
                    tr(
                        language,
                        "क्या आप \"${target.title}\" को अपनी सुझाव सूची से हटाना चाहते हैं?",
                        "Are you sure you want to remove \"${target.title}\"?"
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSuggestion(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text(tr(language, "हटाएं", "Remove"), color = AlertRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(tr(language, "रद्द करें", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun FarmerSuggestionCard(
    language: AppLanguage,
    suggestion: Suggestion,
    dateText: String,
    onDeleteClick: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val cat = SuggestionCategory.fromRaw(suggestion.category)
    val status = SuggestionStatus.fromRaw(suggestion.status)
    val (statusBg, statusFg) = suggestionStatusColors(status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("suggestion_item_${suggestion.id}"),
        shape = RoundedCornerShape(18.dp),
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    InfoBadge(
                        text = if (isEn) cat.labelEn else cat.labelHi,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    InfoBadge(
                        text = if (isEn) status.labelEn else status.labelHi,
                        containerColor = statusBg,
                        contentColor = statusFg
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_suggestion_${suggestion.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = tr(language, "सुझाव हटाएं", "Remove suggestion"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = suggestion.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = suggestion.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (dateText.isNotBlank()) {
                Text(
                    text = tr(language, "भेजा गया: $dateText", "Submitted: $dateText"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!suggestion.adminResponse.isNullOrBlank()) {
                Surface(
                    color = MintSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FieldGreen.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (status == SuggestionStatus.IMPLEMENTED) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.MarkChatRead
                            },
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = tr(language, "AlphaAgritech टीम का उत्तर", "AlphaAgritech Team Response"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen
                            )
                            Text(
                                text = suggestion.adminResponse,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForestGreen.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun suggestionStatusColors(status: SuggestionStatus): Pair<Color, Color> = when (status) {
    SuggestionStatus.NEW -> HarvestGoldContainer to DeepAmber
    SuggestionStatus.UNDER_REVIEW -> SkyBlueContainer to SkyBlue
    SuggestionStatus.PLANNED -> SkyBlueContainer to ForestGreen
    SuggestionStatus.IMPLEMENTED -> MintSurface to ForestGreen
    SuggestionStatus.DECLINED -> AlertRedContainer to AlertRed
}
