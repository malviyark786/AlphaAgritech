package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MandiPrice
import com.example.data.model.SavedCalculation
import com.example.domain.ActiveMarketLocation
import com.example.domain.FarmingCalculatorEngine
import com.example.domain.LandUnit
import com.example.domain.MarketLocationMatcher
import com.example.i18n.AppLanguage
import com.example.i18n.tr
import com.example.ui.components.InfoBadge
import com.example.ui.components.sanitizeDecimalInput
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedContainer
import com.example.ui.theme.DeepAmber
import com.example.ui.theme.FieldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.HarvestGoldContainer
import com.example.ui.theme.MintSurface
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer
import kotlin.math.roundToInt

private enum class MandiRateTier { MIN, MODAL, MAX }

@Composable
fun CropRevenueProfitCard(
    language: AppLanguage,
    unit: LandUnit,
    mandiPrices: List<MandiPrice>,
    activeLocation: ActiveMarketLocation,
    onSave: (SavedCalculation) -> Unit,
    onPushPlotToFarm: (
        cropName: String,
        landArea: Double,
        landUnit: LandUnit,
        harvestQuantityQtl: Double,
        sellingPricePerQtl: Double,
        totalExpenses: Double,
        notes: String
    ) -> Unit
) {
    val isEn = language == AppLanguage.EN
    val rankedMandis = remember(mandiPrices, activeLocation) {
        MarketLocationMatcher.rankMandiPrices(mandiPrices, activeLocation).take(16)
    }

    val initialMandi = remember(rankedMandis) { rankedMandis.firstOrNull() }
    var selectedMandi by remember(initialMandi?.id) { mutableStateOf(initialMandi) }
    var rateTier by remember { mutableStateOf(MandiRateTier.MODAL) }
    var cropNameText by remember(initialMandi?.id) {
        mutableStateOf(
            initialMandi?.let { if (isEn) it.cropNameEn else it.cropNameHi }
                ?: if (isEn) "Wheat" else "गेहूँ"
        )
    }
    var areaText by remember { mutableStateOf("2") }
    var yieldPerAcreText by remember(initialMandi?.id) {
        val bench = initialMandi?.let { FarmingCalculatorEngine.benchmarkForCrop(it.cropNameEn) }
        mutableStateOf((bench?.typicalYieldQtlPerAcre ?: 20.0).toInt().toString())
    }
    var mandiPriceText by remember(initialMandi?.id) {
        mutableStateOf((initialMandi?.modalPrice ?: 2450.0).roundToInt().toString())
    }
    var expensePerAcreText by remember(initialMandi?.id) {
        val bench = initialMandi?.let { FarmingCalculatorEngine.benchmarkForCrop(it.cropNameEn) }
        mutableStateOf((bench?.typicalExpensePerAcreInr ?: 18000.0).roundToInt().toString())
    }
    var extraFixedExpenseText by remember { mutableStateOf("1500") }

    // Optional itemized per-acre cost breakdown
    var showExpenseBreakdown by remember { mutableStateOf(false) }
    var seedCostPerAcre by remember { mutableStateOf("2800") }
    var fertCostPerAcre by remember { mutableStateOf("4200") }
    var irrCostPerAcre by remember { mutableStateOf("2000") }
    var laborCostPerAcre by remember { mutableStateOf("5500") }
    var machCostPerAcre by remember { mutableStateOf("3500") }

    val effectiveExpensePerAcre = if (showExpenseBreakdown) {
        (seedCostPerAcre.toDoubleOrNull() ?: 0.0) +
            (fertCostPerAcre.toDoubleOrNull() ?: 0.0) +
            (irrCostPerAcre.toDoubleOrNull() ?: 0.0) +
            (laborCostPerAcre.toDoubleOrNull() ?: 0.0) +
            (machCostPerAcre.toDoubleOrNull() ?: 0.0)
    } else {
        expensePerAcreText.toDoubleOrNull() ?: 0.0
    }

    val areaVal = areaText.toDoubleOrNull() ?: 0.0
    val yieldVal = yieldPerAcreText.toDoubleOrNull() ?: 0.0
    val priceVal = mandiPriceText.toDoubleOrNull() ?: 0.0
    val extraVal = extraFixedExpenseText.toDoubleOrNull() ?: 0.0

    val result = FarmingCalculatorEngine.calculateCropRevenueAndProfit(
        areaValue = areaVal,
        unit = unit,
        yieldQtlPerAcre = yieldVal,
        mandiPricePerQtl = priceVal,
        estimatedExpensePerAcre = effectiveExpensePerAcre,
        extraFixedExpenseInr = extraVal
    )

    val dipResult = FarmingCalculatorEngine.calculateCropRevenueAndProfit(
        areaValue = areaVal,
        unit = unit,
        yieldQtlPerAcre = yieldVal,
        mandiPricePerQtl = priceVal * 0.90,
        estimatedExpensePerAcre = effectiveExpensePerAcre,
        extraFixedExpenseInr = extraVal
    )
    val riseResult = FarmingCalculatorEngine.calculateCropRevenueAndProfit(
        areaValue = areaVal,
        unit = unit,
        yieldQtlPerAcre = yieldVal,
        mandiPricePerQtl = priceVal * 1.10,
        estimatedExpensePerAcre = effectiveExpensePerAcre,
        extraFixedExpenseInr = extraVal
    )

    val isProfit = result.netProfitInr >= 0.0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1) Live Mandi Rate Picker
        if (rankedMandis.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(language, "लाइव मंडी भाव से चुनें", "Pick Live Mandi Rate"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (activeLocation.displayLabel.isNotBlank()) {
                            InfoBadge(
                                text = activeLocation.displayLabel,
                                containerColor = MintSurface,
                                contentColor = ForestGreen
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(rankedMandis, key = { it.id.ifBlank { "${it.cropNameEn}_${it.mandiName}" } }) { mandi ->
                            val selected = selectedMandi?.id == mandi.id && selectedMandi?.mandiName == mandi.mandiName
                            val cropLabel = if (isEn) mandi.cropNameEn else mandi.cropNameHi
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedMandi = mandi
                                    rateTier = MandiRateTier.MODAL
                                    cropNameText = cropLabel
                                    mandiPriceText = mandi.modalPrice.roundToInt().toString()
                                    val bench = FarmingCalculatorEngine.benchmarkForCrop(mandi.cropNameEn)
                                    if (bench != null) {
                                        yieldPerAcreText = bench.typicalYieldQtlPerAcre.roundToInt().toString()
                                        expensePerAcreText = bench.typicalExpensePerAcreInr.roundToInt().toString()
                                    }
                                },
                                label = {
                                    Text(
                                        text = "$cropLabel • ₹${mandi.modalPrice.roundToInt()} (${mandi.district})",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("rev_mandi_chip_${mandi.cropNameEn.lowercase()}")
                            )
                        }
                    }

                    // Min / Modal / Max quick toggle for selected Mandi
                    selectedMandi?.let { mandi ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = rateTier == MandiRateTier.MIN,
                                onClick = {
                                    rateTier = MandiRateTier.MIN
                                    mandiPriceText = mandi.minPrice.roundToInt().toString()
                                },
                                label = { Text("${tr(language, "न्यूनतम", "Min")} ₹${mandi.minPrice.roundToInt()}") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = rateTier == MandiRateTier.MODAL,
                                onClick = {
                                    rateTier = MandiRateTier.MODAL
                                    mandiPriceText = mandi.modalPrice.roundToInt().toString()
                                },
                                label = { Text("${tr(language, "मॉडल", "Modal")} ₹${mandi.modalPrice.roundToInt()}") },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = rateTier == MandiRateTier.MAX,
                                onClick = {
                                    rateTier = MandiRateTier.MAX
                                    mandiPriceText = mandi.maxPrice.roundToInt().toString()
                                },
                                label = { Text("${tr(language, "अधिकतम", "Max")} ₹${mandi.maxPrice.roundToInt()}") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2) Core Inputs (Crop, Area, Yield/Acre, Mandi Price, Estimated Expense)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = cropNameText,
                    onValueChange = { cropNameText = it.take(60) },
                    label = { Text(tr(language, "फसल का नाम", "Crop Name")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_rev_crop")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = areaText,
                        onValueChange = { areaText = sanitizeDecimalInput(it) },
                        label = { Text(tr(language, "क्षेत्र (${unit.labelHi})", "Area (${unit.labelEn})")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_rev_area")
                    )
                    OutlinedTextField(
                        value = yieldPerAcreText,
                        onValueChange = { yieldPerAcreText = sanitizeDecimalInput(it) },
                        label = { Text(tr(language, "उपज (क्विं./एकड़)", "Yield (Qtl/Acre)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_rev_yield")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = mandiPriceText,
                        onValueChange = { mandiPriceText = sanitizeDecimalInput(it) },
                        label = { Text(tr(language, "मंडी भाव (₹/क्विं.)", "Mandi Price (₹/Qtl)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_rev_price")
                    )
                    OutlinedTextField(
                        value = if (showExpenseBreakdown) effectiveExpensePerAcre.roundToInt().toString() else expensePerAcreText,
                        onValueChange = {
                            if (!showExpenseBreakdown) expensePerAcreText = sanitizeDecimalInput(it)
                        },
                        enabled = !showExpenseBreakdown,
                        label = { Text(tr(language, "खर्च (₹/एकड़)", "Expense (₹/Acre)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_rev_expense")
                    )
                }

                OutlinedTextField(
                    value = extraFixedExpenseText,
                    onValueChange = { extraFixedExpenseText = sanitizeDecimalInput(it) },
                    label = { Text(tr(language, "ढुलाई / मंडी खर्च (₹ कुल, वैकल्पिक)", "Transport / Mandi Charges (₹ Total, Optional)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_rev_extra_expense")
                )

                // Expandable per-acre itemized expense editor
                TextButton(
                    onClick = { showExpenseBreakdown = !showExpenseBreakdown },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_rev_toggle_breakdown")
                ) {
                    Icon(
                        imageVector = if (showExpenseBreakdown) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showExpenseBreakdown) {
                            tr(language, "विस्तृत खर्च बंद करें (सीधे ₹/एकड़ भरें)", "Hide Itemized Breakdown (Use Direct ₹/Acre)")
                        } else {
                            tr(language, "प्रति एकड़ खर्च का विवरण जोड़ें (बीज, खाद, मज़दूरी...)", "Itemize Per-Acre Expenses (Seed, Fert, Labor...)")
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }

                AnimatedVisibility(visible = showExpenseBreakdown) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = seedCostPerAcre,
                                onValueChange = { seedCostPerAcre = sanitizeDecimalInput(it) },
                                label = { Text(tr(language, "बीज (₹/एकड़)", "Seed (₹/ac)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = fertCostPerAcre,
                                onValueChange = { fertCostPerAcre = sanitizeDecimalInput(it) },
                                label = { Text(tr(language, "खाद/दवा (₹/एकड़)", "Fert/Spray (₹/ac)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = irrCostPerAcre,
                                onValueChange = { irrCostPerAcre = sanitizeDecimalInput(it) },
                                label = { Text(tr(language, "सिंचाई (₹/एकड़)", "Irrigation (₹/ac)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = laborCostPerAcre,
                                onValueChange = { laborCostPerAcre = sanitizeDecimalInput(it) },
                                label = { Text(tr(language, "मज़दूरी (₹/एकड़)", "Labor (₹/ac)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = machCostPerAcre,
                            onValueChange = { machCostPerAcre = sanitizeDecimalInput(it) },
                            label = { Text(tr(language, "ट्रैक्टर/कटाई मशीनरी (₹/एकड़)", "Machinery & Harvest (₹/acre)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 3) Hero Net Profit / Loss Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("calc_rev_result_card"),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            val gradientColors = if (isProfit) {
                listOf(ForestGreen, FieldGreen)
            } else {
                listOf(AlertRed, Color(0xFFB71C1C))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(gradientColors))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isProfit) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isProfit) {
                                tr(language, "अनुमानित शुद्ध लाभ", "Estimated Net Profit")
                            } else {
                                tr(language, "अनुमानित शुद्ध हानि", "Estimated Net Loss")
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "ROI ${FarmingCalculatorEngine.format2(result.roiPercent)}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = FarmingCalculatorEngine.formatInr(result.netProfitInr),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "${tr(language, "प्रति एकड़ शुद्ध लाभ", "Net per Acre")}: ${FarmingCalculatorEngine.formatInr(result.netProfitPerAcreInr)}  •  " +
                        "${tr(language, "मार्जिन", "Margin")}: ${FarmingCalculatorEngine.format2(result.profitMarginPercent)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold
                )

                // Cost vs Profit visual proportion bar
                val totalBarBase = result.grossRevenueInr.coerceAtLeast(result.totalExpenseInr).coerceAtLeast(1.0)
                val costRatio = (result.totalExpenseInr / totalBarBase).toFloat().coerceIn(0.05f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(costRatio)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(HarvestGold)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${tr(language, "कुल लागत", "Cost")}: ${FarmingCalculatorEngine.formatInr(result.totalExpenseInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "${tr(language, "कुल आय", "Revenue")}: ${FarmingCalculatorEngine.formatInr(result.grossRevenueInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4) Detailed Financial Breakdown & Break-even Analysis Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr(language, "विस्तृत आय-व्यय एवं ब्रेक-ईवन विश्लेषण", "Revenue, Cost & Break-even Breakdown"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                MetricPairRow(
                    label = tr(language, "कुल क्षेत्रफल व उपज", "Total Area & Expected Yield"),
                    value = "${FarmingCalculatorEngine.format2(result.areaAcres)} ${tr(language, "एकड़", "Ac")} • ${FarmingCalculatorEngine.format2(result.totalYieldQtl)} Qtl"
                )
                MetricPairRow(
                    label = tr(language, "कुल फसल आय (प्रति एकड़)", "Gross Revenue (Per Acre)"),
                    value = "${FarmingCalculatorEngine.formatInr(result.grossRevenueInr)} (${FarmingCalculatorEngine.formatInr(result.revenuePerAcreInr)}/ac)"
                )
                MetricPairRow(
                    label = tr(language, "कुल अनुमानित खर्च (प्रति एकड़)", "Total Est. Expense (Per Acre)"),
                    value = "${FarmingCalculatorEngine.formatInr(result.totalExpenseInr)} (${FarmingCalculatorEngine.formatInr(result.expensePerAcreInr)}/ac)"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                MetricPairRow(
                    label = tr(language, "ब्रेक-ईवन मंडी भाव", "Break-even Mandi Price"),
                    value = "${FarmingCalculatorEngine.formatInr(result.breakEvenPricePerQtl)} / Qtl",
                    highlight = DeepAmber
                )
                MetricPairRow(
                    label = tr(language, "ब्रेक-ईवन उपज", "Break-even Yield Needed"),
                    value = "${FarmingCalculatorEngine.format2(result.breakEvenYieldQtlPerAcre)} Qtl / ${tr(language, "एकड़", "Acre")}",
                    highlight = SkyBlue
                )

                // Mandi Price Sensitivity Strip (-10% / Current / +10%)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = tr(language, "मंडी भाव बदलाव पर लाभ अनुमान", "Profit Sensitivity to Mandi Price"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SensitivityChip(
                        title = "-10% (₹${(priceVal * 0.90).roundToInt()})",
                        profit = dipResult.netProfitInr,
                        bg = if (dipResult.netProfitInr >= 0) HarvestGoldContainer else AlertRedContainer,
                        fg = if (dipResult.netProfitInr >= 0) DeepAmber else AlertRed,
                        modifier = Modifier.weight(1f)
                    )
                    SensitivityChip(
                        title = "${tr(language, "वर्तमान", "Now")} (₹${priceVal.roundToInt()})",
                        profit = result.netProfitInr,
                        bg = if (isProfit) MintSurface else AlertRedContainer,
                        fg = if (isProfit) ForestGreen else AlertRed,
                        modifier = Modifier.weight(1f)
                    )
                    SensitivityChip(
                        title = "+10% (₹${(priceVal * 1.10).roundToInt()})",
                        profit = riseResult.netProfitInr,
                        bg = if (riseResult.netProfitInr >= 0) SkyBlueContainer else AlertRedContainer,
                        fg = if (riseResult.netProfitInr >= 0) SkyBlue else AlertRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        val crop = cropNameText.trim().ifBlank { tr(language, "फसल", "Crop") }
                        val mandiNote = selectedMandi?.let { " (${it.district})" }.orEmpty()
                        onSave(
                            SavedCalculation(
                                calculatorType = "REVENUE_PROFIT",
                                title = "$crop — ${tr(language, "फसल आय व लाभ", "Crop Revenue & Profit")}",
                                inputsSummary = "$areaText ${unit.code} • ${yieldPerAcreText} Qtl/ac @ ₹${priceVal.roundToInt()}/Qtl$mandiNote | Cost ${FarmingCalculatorEngine.formatInr(result.totalExpenseInr)}",
                                resultSummary = "${tr(language, "आय", "Rev")} ${FarmingCalculatorEngine.formatInr(result.grossRevenueInr)} | ${if (isProfit) tr(language, "लाभ", "Profit") else tr(language, "हानि", "Loss")} ${FarmingCalculatorEngine.formatInr(result.netProfitInr)} (ROI ${FarmingCalculatorEngine.format2(result.roiPercent)}%)"
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_revenue_profit_calc_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr(language, "परिणाम सहेजें", "Save Calculation"))
                }

                OutlinedButton(
                    onClick = {
                        val crop = cropNameText.trim().ifBlank { tr(language, "फसल", "Crop") }
                        val notes = "Yield ${FarmingCalculatorEngine.format2(yieldVal)} Qtl/ac @ ₹${priceVal.roundToInt()}/Qtl | " +
                            "Net ${FarmingCalculatorEngine.formatInr(result.netProfitInr)} (ROI ${FarmingCalculatorEngine.format2(result.roiPercent)}%)"
                        onPushPlotToFarm(
                            crop,
                            areaVal.coerceAtLeast(0.1),
                            unit,
                            result.totalYieldQtl,
                            priceVal,
                            result.totalExpenseInr,
                            notes
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_revenue_profit_to_farm_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, ForestGreen)
                ) {
                    Icon(Icons.Default.Agriculture, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr(language, "इस योजना से 'मेरा खेत' में प्लॉट बनाएं", "Save Crop Profit Plan to My Farm"),
                        color = ForestGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPairRow(
    label: String,
    value: String,
    highlight: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = highlight
        )
    }
}

@Composable
private fun SensitivityChip(
    title: String,
    profit: Double,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
                Text(
                    text = FarmingCalculatorEngine.formatInr(profit).removePrefix("₹"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
