package com.example.domain

enum class LandUnit(
    val code: String,
    val labelEn: String,
    val labelHi: String,
    val sqMetersPerUnit: Double
) {
    ACRE("ACRE", "Acre", "एकड़", 4046.8564),
    HECTARE("HECTARE", "Hectare", "हेक्टेयर", 10000.0),
    BIGHA_PUCCA("BIGHA", "Bigha (Pucca - UP/RJ/MP)", "बीघा (पक्का)", 2529.285),
    GUNTHA("GUNTHA", "Guntha (MH/KA/GJ)", "गुंठा", 101.1714),
    KANAL("KANAL", "Kanal (PB/HR)", "कनाल", 505.857),
    CENT("CENT", "Cent (South India)", "सेंट", 40.4686);

    companion object {
        fun fromCode(code: String?): LandUnit =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACRE
    }
}

data class LandConversionResult(
    val acres: Double,
    val hectares: Double,
    val bighaPucca: Double,
    val guntha: Double,
    val kanal: Double,
    val cent: Double,
    val sqMeters: Double,
    val sqFeet: Double
)

data class SeedCalcResult(
    val areaAcres: Double,
    val totalSeedKg: Double,
    val estimatedSeedCostInr: Double
)

data class FertilizerCalcResult(
    val areaAcres: Double,
    val ureaBags50Kg: Double,
    val dapBags50Kg: Double,
    val mopBags50Kg: Double,
    val ureaKg: Double,
    val dapKg: Double,
    val mopKg: Double
)

data class IrrigationCalcResult(
    val areaAcres: Double,
    val totalLiters: Double,
    val pumpHoursRequired: Double
)

data class ExpenseCalcResult(
    val totalExpenseInr: Double,
    val costPerAcreInr: Double
)

data class CropIncomeResult(
    val totalYieldQtl: Double,
    val grossIncomeInr: Double
)

data class ProfitLossResult(
    val totalIncomeInr: Double,
    val totalExpenseInr: Double,
    val netProfitInr: Double,
    val roiPercent: Double,
    val breakEvenPricePerQtl: Double
)

data class CropRevenueProfitResult(
    val areaAcres: Double,
    val totalYieldQtl: Double,
    val mandiPricePerQtl: Double,
    val grossRevenueInr: Double,
    val revenuePerAcreInr: Double,
    val totalExpenseInr: Double,
    val expensePerAcreInr: Double,
    val netProfitInr: Double,
    val netProfitPerAcreInr: Double,
    val roiPercent: Double,
    val profitMarginPercent: Double,
    val breakEvenPricePerQtl: Double,
    val breakEvenYieldQtlPerAcre: Double
)

data class CropRevenueBenchmark(
    val cropKey: String,
    val typicalYieldQtlPerAcre: Double,
    val typicalExpensePerAcreInr: Double
)

object FarmingCalculatorEngine {

    fun convertLand(value: Double, fromUnit: LandUnit): LandConversionResult {
        val safeValue = value.coerceAtLeast(0.0)
        val sqMeters = safeValue * fromUnit.sqMetersPerUnit
        return LandConversionResult(
            acres = sqMeters / LandUnit.ACRE.sqMetersPerUnit,
            hectares = sqMeters / LandUnit.HECTARE.sqMetersPerUnit,
            bighaPucca = sqMeters / LandUnit.BIGHA_PUCCA.sqMetersPerUnit,
            guntha = sqMeters / LandUnit.GUNTHA.sqMetersPerUnit,
            kanal = sqMeters / LandUnit.KANAL.sqMetersPerUnit,
            cent = sqMeters / LandUnit.CENT.sqMetersPerUnit,
            sqMeters = sqMeters,
            sqFeet = sqMeters * 10.7639104
        )
    }

    fun toAcres(value: Double, unit: LandUnit): Double =
        convertLand(value, unit).acres

    fun calculateSeedRequirement(
        areaValue: Double,
        unit: LandUnit,
        seedRateKgPerAcre: Double,
        seedPricePerKg: Double
    ): SeedCalcResult {
        val acres = toAcres(areaValue, unit)
        val totalKg = acres * seedRateKgPerAcre.coerceAtLeast(0.0)
        val cost = totalKg * seedPricePerKg.coerceAtLeast(0.0)
        return SeedCalcResult(acres, totalKg, cost)
    }

    /**
     * Standard Indian agronomy fertilizer conversion:
     * DAP contains 18% N and 46% P2O5.
     * Urea contains 46% N.
     * MOP contains 60% K2O.
     */
    fun calculateFertilizerRequirement(
        areaValue: Double,
        unit: LandUnit,
        targetNKgPerAcre: Double,
        targetPKgPerAcre: Double,
        targetKKgPerAcre: Double
    ): FertilizerCalcResult {
        val acres = toAcres(areaValue, unit)
        val totalN = acres * targetNKgPerAcre.coerceAtLeast(0.0)
        val totalP = acres * targetPKgPerAcre.coerceAtLeast(0.0)
        val totalK = acres * targetKKgPerAcre.coerceAtLeast(0.0)

        val dapKg = totalP / 0.46
        val nSuppliedByDap = dapKg * 0.18
        val remainingN = (totalN - nSuppliedByDap).coerceAtLeast(0.0)
        val ureaKg = remainingN / 0.46
        val mopKg = totalK / 0.60

        return FertilizerCalcResult(
            areaAcres = acres,
            ureaBags50Kg = ureaKg / 50.0,
            dapBags50Kg = dapKg / 50.0,
            mopBags50Kg = mopKg / 50.0,
            ureaKg = ureaKg,
            dapKg = dapKg,
            mopKg = mopKg
        )
    }

    /**
     * 1 mm water depth over 1 sq meter = 1 Liter.
     * 1 Acre = 4046.8564 sq meters -> 1 mm depth over 1 acre = 4046.86 Liters.
     */
    fun calculateIrrigationWater(
        areaValue: Double,
        unit: LandUnit,
        waterDepthMm: Double,
        pumpFlowLitersPerMinute: Double
    ): IrrigationCalcResult {
        val acres = toAcres(areaValue, unit)
        val sqMeters = acres * LandUnit.ACRE.sqMetersPerUnit
        val totalLiters = sqMeters * waterDepthMm.coerceAtLeast(0.0)
        val flowPerHour = (pumpFlowLitersPerMinute.coerceAtLeast(1.0)) * 60.0
        val hours = totalLiters / flowPerHour
        return IrrigationCalcResult(acres, totalLiters, hours)
    }

    fun calculateFarmingExpenses(
        areaValue: Double,
        unit: LandUnit,
        seedCost: Double,
        fertilizerCost: Double,
        irrigationCost: Double,
        laborCost: Double,
        machineryCost: Double,
        otherCost: Double
    ): ExpenseCalcResult {
        val acres = toAcres(areaValue, unit)
        val total = listOf(seedCost, fertilizerCost, irrigationCost, laborCost, machineryCost, otherCost)
            .sumOf { it.coerceAtLeast(0.0) }
        val perAcre = if (acres > 0.0) total / acres else 0.0
        return ExpenseCalcResult(total, perAcre)
    }

    fun calculateCropIncome(
        areaValue: Double,
        unit: LandUnit,
        yieldQtlPerAcre: Double,
        pricePerQtl: Double
    ): CropIncomeResult {
        val acres = toAcres(areaValue, unit)
        val totalYield = acres * yieldQtlPerAcre.coerceAtLeast(0.0)
        val grossIncome = totalYield * pricePerQtl.coerceAtLeast(0.0)
        return CropIncomeResult(totalYield, grossIncome)
    }

    fun calculateProfitAndLoss(
        totalYieldQtl: Double,
        sellingPricePerQtl: Double,
        totalExpenseInr: Double
    ): ProfitLossResult {
        val safeYield = totalYieldQtl.coerceAtLeast(0.0)
        val safePrice = sellingPricePerQtl.coerceAtLeast(0.0)
        val safeExpense = totalExpenseInr.coerceAtLeast(0.0)
        val income = safeYield * safePrice
        val net = income - safeExpense
        val roi = if (safeExpense > 0.0) (net / safeExpense) * 100.0 else 0.0
        val breakEven = if (safeYield > 0.0) safeExpense / safeYield else 0.0
        return ProfitLossResult(income, safeExpense, net, roi, breakEven)
    }

    /**
     * Unified Crop Revenue & Profit Estimator combining land area (converted to acres),
     * yield per acre, live/custom Mandi price per quintal, per-acre cultivation cost,
     * and optional fixed post-harvest/transport/mandi expenses.
     */
    fun calculateCropRevenueAndProfit(
        areaValue: Double,
        unit: LandUnit,
        yieldQtlPerAcre: Double,
        mandiPricePerQtl: Double,
        estimatedExpensePerAcre: Double,
        extraFixedExpenseInr: Double = 0.0
    ): CropRevenueProfitResult {
        val areaAcres = toAcres(areaValue, unit)
        val safeYieldPerAcre = yieldQtlPerAcre.coerceAtLeast(0.0)
        val safePrice = mandiPricePerQtl.coerceAtLeast(0.0)
        val safeExpensePerAcre = estimatedExpensePerAcre.coerceAtLeast(0.0)
        val safeExtra = extraFixedExpenseInr.coerceAtLeast(0.0)

        val totalYieldQtl = areaAcres * safeYieldPerAcre
        val grossRevenue = totalYieldQtl * safePrice
        val revenuePerAcre = safeYieldPerAcre * safePrice
        val totalExpense = (areaAcres * safeExpensePerAcre) + safeExtra
        val effectiveExpensePerAcre = if (areaAcres > 0.0) totalExpense / areaAcres else safeExpensePerAcre
        val netProfit = grossRevenue - totalExpense
        val netProfitPerAcre = if (areaAcres > 0.0) netProfit / areaAcres else 0.0
        val roiPct = if (totalExpense > 0.0) (netProfit / totalExpense) * 100.0 else 0.0
        val marginPct = if (grossRevenue > 0.0) (netProfit / grossRevenue) * 100.0 else 0.0
        val breakEvenPrice = if (totalYieldQtl > 0.0) totalExpense / totalYieldQtl else 0.0
        val breakEvenYield = if (safePrice > 0.0 && areaAcres > 0.0) effectiveExpensePerAcre / safePrice else 0.0

        return CropRevenueProfitResult(
            areaAcres = areaAcres,
            totalYieldQtl = totalYieldQtl,
            mandiPricePerQtl = safePrice,
            grossRevenueInr = grossRevenue,
            revenuePerAcreInr = revenuePerAcre,
            totalExpenseInr = totalExpense,
            expensePerAcreInr = effectiveExpensePerAcre,
            netProfitInr = netProfit,
            netProfitPerAcreInr = netProfitPerAcre,
            roiPercent = roiPct,
            profitMarginPercent = marginPct,
            breakEvenPricePerQtl = breakEvenPrice,
            breakEvenYieldQtlPerAcre = breakEvenYield
        )
    }

    private val cropBenchmarks = listOf(
        CropRevenueBenchmark("wheat", 20.0, 18000.0),
        CropRevenueBenchmark("paddy", 24.0, 22000.0),
        CropRevenueBenchmark("rice", 24.0, 22000.0),
        CropRevenueBenchmark("soybean", 9.0, 15000.0),
        CropRevenueBenchmark("cotton", 10.0, 26000.0),
        CropRevenueBenchmark("maize", 22.0, 17000.0),
        CropRevenueBenchmark("mustard", 8.0, 13000.0),
        CropRevenueBenchmark("gram", 8.0, 13500.0),
        CropRevenueBenchmark("chana", 8.0, 13500.0),
        CropRevenueBenchmark("tur", 7.0, 14000.0),
        CropRevenueBenchmark("arhar", 7.0, 14000.0),
        CropRevenueBenchmark("groundnut", 11.0, 21000.0),
        CropRevenueBenchmark("onion", 90.0, 48000.0),
        CropRevenueBenchmark("potato", 100.0, 52000.0),
        CropRevenueBenchmark("tomato", 120.0, 58000.0),
        CropRevenueBenchmark("sugarcane", 350.0, 55000.0),
        CropRevenueBenchmark("bajra", 11.0, 11500.0),
        CropRevenueBenchmark("jowar", 10.0, 12000.0),
        CropRevenueBenchmark("turmeric", 24.0, 62000.0),
        CropRevenueBenchmark("chilli", 16.0, 48000.0)
    )

    fun benchmarkForCrop(cropName: String): CropRevenueBenchmark? {
        val lower = cropName.trim().lowercase(java.util.Locale.US)
        if (lower.isEmpty()) return null
        return cropBenchmarks.firstOrNull { lower.contains(it.cropKey) }
    }

    fun format2(value: Double): String {
        val safe = if (value.isFinite()) value else 0.0
        return String.format(java.util.Locale.US, "%.2f", safe)
    }

    fun formatInr(value: Double): String {
        val safe = if (value.isFinite()) value.coerceIn(-999_999_999_999.0, 999_999_999_999.0) else 0.0
        return String.format(java.util.Locale.US, "₹%,d", kotlin.math.round(safe).toLong())
    }
}
