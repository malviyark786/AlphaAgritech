package com.example

import com.example.domain.FarmingCalculatorEngine
import com.example.domain.LandUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmingCalculatorEngineTest {

    @Test
    fun landAreaConversion_hectareToAcresAndRegionalUnits() {
        val result = FarmingCalculatorEngine.convertLand(1.0, LandUnit.HECTARE)
        assertEquals(2.47105, result.acres, 0.001)
        assertEquals(1.0, result.hectares, 0.0001)
        assertEquals(10000.0, result.sqMeters, 0.01)
        assertTrue(result.bighaPucca > 3.9 && result.bighaPucca < 4.0)
        assertTrue(result.guntha > 98.8 && result.guntha < 98.9)
    }

    @Test
    fun seedRequirementCalculator_computesTotalKgAndCost() {
        val res = FarmingCalculatorEngine.calculateSeedRequirement(
            areaValue = 2.0,
            unit = LandUnit.ACRE,
            seedRateKgPerAcre = 40.0,
            seedPricePerKg = 50.0
        )
        assertEquals(2.0, res.areaAcres, 0.001)
        assertEquals(80.0, res.totalSeedKg, 0.001)
        assertEquals(4000.0, res.estimatedSeedCostInr, 0.01)
    }

    @Test
    fun fertilizerCalculator_computesDapUreaAndMopBagsAccurately() {
        // 1 Acre with 50 kg N, 23 kg P2O5, 18 kg K2O:
        // DAP = 23 / 0.46 = 50 kg (1.0 bag), supplies 9 kg N
        // Remaining N = 41 kg -> Urea = 41 / 0.46 = 89.13 kg (1.7826 bags)
        // MOP = 18 / 0.60 = 30 kg (0.6 bags)
        val res = FarmingCalculatorEngine.calculateFertilizerRequirement(
            areaValue = 1.0,
            unit = LandUnit.ACRE,
            targetNKgPerAcre = 50.0,
            targetPKgPerAcre = 23.0,
            targetKKgPerAcre = 18.0
        )
        assertEquals(50.0, res.dapKg, 0.01)
        assertEquals(1.0, res.dapBags50Kg, 0.01)
        assertEquals(89.13, res.ureaKg, 0.05)
        assertEquals(30.0, res.mopKg, 0.01)
        assertEquals(0.6, res.mopBags50Kg, 0.01)
    }

    @Test
    fun irrigationWaterEstimator_computesLitersAndPumpHours() {
        val res = FarmingCalculatorEngine.calculateIrrigationWater(
            areaValue = 1.0,
            unit = LandUnit.ACRE,
            waterDepthMm = 50.0,
            pumpFlowLitersPerMinute = 200.0
        )
        // 1 acre = 4046.8564 sq m * 50 mm = 202,342.82 liters
        assertEquals(202342.82, res.totalLiters, 1.0)
        // 200 L/min = 12,000 L/hr -> ~16.86 hours
        assertEquals(16.86, res.pumpHoursRequired, 0.05)
    }

    @Test
    fun expenseIncomeAndProfitLossCalculators_computeNetRoiAndBreakEven() {
        val exp = FarmingCalculatorEngine.calculateFarmingExpenses(
            areaValue = 2.0,
            unit = LandUnit.ACRE,
            seedCost = 4000.0,
            fertilizerCost = 6000.0,
            irrigationCost = 3000.0,
            laborCost = 10000.0,
            machineryCost = 5000.0,
            otherCost = 2000.0
        )
        assertEquals(30000.0, exp.totalExpenseInr, 0.01)
        assertEquals(15000.0, exp.costPerAcreInr, 0.01)

        val income = FarmingCalculatorEngine.calculateCropIncome(
            areaValue = 2.0,
            unit = LandUnit.ACRE,
            yieldQtlPerAcre = 20.0,
            pricePerQtl = 2500.0
        )
        assertEquals(40.0, income.totalYieldQtl, 0.01)
        assertEquals(100000.0, income.grossIncomeInr, 0.01)

        val pnl = FarmingCalculatorEngine.calculateProfitAndLoss(
            totalYieldQtl = 40.0,
            sellingPricePerQtl = 2500.0,
            totalExpenseInr = 30000.0
        )
        assertEquals(70000.0, pnl.netProfitInr, 0.01)
        assertEquals(233.33, pnl.roiPercent, 0.05)
        assertEquals(750.0, pnl.breakEvenPricePerQtl, 0.01)
    }

    @Test
    fun cropRevenueAndProfitCalculator_computesRevenueProfitBreakEvenAndRoi() {
        // 2 Acres Wheat: 20 Qtl/acre @ ₹2,500/Qtl -> 40 Qtl, ₹1,00,000 gross revenue
        // Expenses: ₹18,000/acre * 2 + ₹4,000 transport = ₹40,000 total (₹20,000/acre)
        // Net Profit: ₹60,000 (₹30,000/acre), ROI: 150%, Margin: 60%
        // Break-even Price: ₹1,000/Qtl, Break-even Yield: 8 Qtl/acre
        val res = FarmingCalculatorEngine.calculateCropRevenueAndProfit(
            areaValue = 2.0,
            unit = LandUnit.ACRE,
            yieldQtlPerAcre = 20.0,
            mandiPricePerQtl = 2500.0,
            estimatedExpensePerAcre = 18000.0,
            extraFixedExpenseInr = 4000.0
        )
        assertEquals(2.0, res.areaAcres, 0.001)
        assertEquals(40.0, res.totalYieldQtl, 0.01)
        assertEquals(100000.0, res.grossRevenueInr, 0.01)
        assertEquals(50000.0, res.revenuePerAcreInr, 0.01)
        assertEquals(40000.0, res.totalExpenseInr, 0.01)
        assertEquals(20000.0, res.expensePerAcreInr, 0.01)
        assertEquals(60000.0, res.netProfitInr, 0.01)
        assertEquals(30000.0, res.netProfitPerAcreInr, 0.01)
        assertEquals(150.0, res.roiPercent, 0.01)
        assertEquals(60.0, res.profitMarginPercent, 0.01)
        assertEquals(1000.0, res.breakEvenPricePerQtl, 0.01)
        assertEquals(8.0, res.breakEvenYieldQtlPerAcre, 0.01)
    }

    @Test
    fun cropRevenueAndProfitCalculator_handlesLossAndHectareConversionAndBenchmarks() {
        val loss = FarmingCalculatorEngine.calculateCropRevenueAndProfit(
            areaValue = 1.0,
            unit = LandUnit.HECTARE,
            yieldQtlPerAcre = 8.0,
            mandiPricePerQtl = 1200.0,
            estimatedExpensePerAcre = 15000.0
        )
        assertEquals(2.47105, loss.areaAcres, 0.001)
        assertTrue(loss.netProfitInr < 0.0)
        assertTrue(loss.roiPercent < 0.0)
        assertEquals(1875.0, loss.breakEvenPricePerQtl, 0.05)

        val wheatBench = FarmingCalculatorEngine.benchmarkForCrop("Wheat (Sharbati)")
        assertTrue(wheatBench != null && wheatBench.typicalYieldQtlPerAcre == 20.0)
    }
}
