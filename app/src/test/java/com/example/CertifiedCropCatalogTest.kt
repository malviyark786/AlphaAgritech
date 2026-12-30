package com.example

import com.example.data.model.CertifiedCropCatalog
import com.example.data.model.CropGuide
import com.example.data.model.SeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CertifiedCropCatalogTest {

    @Test
    fun allCertifiedCropGuidesComplyWithFirestoreRulesAndCompleteness() {
        val guides = CertifiedCropCatalog.allGuides
        val validCategoryIds = SeedData.defaultCategories.map { it.id }.toSet()

        assertTrue("Expected at least 17 pan-India certified crops", guides.size >= 17)
        assertEquals("Crop guide IDs must be unique", guides.size, guides.map { it.id }.toSet().size)

        // Ensure all 7 categories have at least 2 certified crops
        validCategoryIds.forEach { catId ->
            val count = guides.count { it.categoryId == catId }
            assertTrue("Category $catId should have at least 2 certified crops, found $count", count >= 2)
        }

        guides.forEach { g ->
            assertTrue("${g.id}: invalid category ${g.categoryId}", g.categoryId in validCategoryIds)
            assertTrue("${g.id}: id matches Firestore regex", g.id.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$")))

            // Non-empty bilingual check across all 12 agronomic sections
            assertTrue("${g.id}: cropNameEn", g.cropNameEn.length in 1..100)
            assertTrue("${g.id}: cropNameHi", g.cropNameHi.length in 1..100)
            assertTrue("${g.id}: introductionEn (${g.introductionEn.length})", g.introductionEn.length in 1..2000)
            assertTrue("${g.id}: introductionHi (${g.introductionHi.length})", g.introductionHi.length in 1..2000)
            assertTrue("${g.id}: climateEn (${g.climateEn.length})", g.climateEn.length in 1..1000)
            assertTrue("${g.id}: climateHi (${g.climateHi.length})", g.climateHi.length in 1..1000)
            assertTrue("${g.id}: soilEn (${g.soilEn.length})", g.soilEn.length in 1..1000)
            assertTrue("${g.id}: soilHi (${g.soilHi.length})", g.soilHi.length in 1..1000)
            assertTrue("${g.id}: sowingSeasonEn (${g.sowingSeasonEn.length})", g.sowingSeasonEn.length in 1..500)
            assertTrue("${g.id}: sowingSeasonHi (${g.sowingSeasonHi.length})", g.sowingSeasonHi.length in 1..500)
            assertTrue("${g.id}: seedRequirementEn (${g.seedRequirementEn.length})", g.seedRequirementEn.length in 1..600)
            assertTrue("${g.id}: seedRequirementHi (${g.seedRequirementHi.length})", g.seedRequirementHi.length in 1..600)
            assertTrue("${g.id}: cultivationEn (${g.cultivationEn.length})", g.cultivationEn.length in 1..2500)
            assertTrue("${g.id}: cultivationHi (${g.cultivationHi.length})", g.cultivationHi.length in 1..2500)
            assertTrue("${g.id}: fertilizerEn (${g.fertilizerEn.length})", g.fertilizerEn.length in 1..1500)
            assertTrue("${g.id}: fertilizerHi (${g.fertilizerHi.length})", g.fertilizerHi.length in 1..1500)
            assertTrue("${g.id}: irrigationEn (${g.irrigationEn.length})", g.irrigationEn.length in 1..1200)
            assertTrue("${g.id}: irrigationHi (${g.irrigationHi.length})", g.irrigationHi.length in 1..1200)
            assertTrue("${g.id}: pestDiseaseEn (${g.pestDiseaseEn.length})", g.pestDiseaseEn.length in 1..1500)
            assertTrue("${g.id}: pestDiseaseHi (${g.pestDiseaseHi.length})", g.pestDiseaseHi.length in 1..1500)
            assertTrue("${g.id}: harvestingEn (${g.harvestingEn.length})", g.harvestingEn.length in 1..1200)
            assertTrue("${g.id}: harvestingHi (${g.harvestingHi.length})", g.harvestingHi.length in 1..1200)
            assertTrue("${g.id}: storageEn (${g.storageEn.length})", g.storageEn.length in 1..1200)
            assertTrue("${g.id}: storageHi (${g.storageHi.length})", g.storageHi.length in 1..1200)
            assertTrue("${g.id}: estimatedExpenseEn (${g.estimatedExpenseEn.length})", g.estimatedExpenseEn.length in 1..600)
            assertTrue("${g.id}: estimatedExpenseHi (${g.estimatedExpenseHi.length})", g.estimatedExpenseHi.length in 1..600)

            // Certified authority check
            assertTrue("${g.id}: must cite ICAR certified authority", g.introductionEn.contains("ICAR"))
            assertTrue("${g.id}: Hindi guide must cite ICAR certified authority", g.introductionHi.contains("ICAR"))
        }
    }

    @Test
    fun mergeWithRemoteGuidesUpgradesLegacySeedAndPreservesAdminEdits() {
        val legacyWheat = CropGuide(
            id = "wheat_rabi",
            categoryId = "cereals",
            cropNameEn = "Wheat",
            cropNameHi = "गेहूं",
            introductionEn = "Wheat is India's most important Rabi cereal crop, grown extensively across Uttar Pradesh, Punjab, Haryana, and Madhya Pradesh."
        )
        val customEditedPaddy = CropGuide(
            id = "paddy_kharif",
            categoryId = "cereals",
            cropNameEn = "Paddy Custom Admin",
            cropNameHi = "धान कस्टम",
            introductionEn = "Custom regional advisory authored by admin."
        )
        val brandNewAdminCrop = CropGuide(
            id = "jowar_custom",
            categoryId = "cereals",
            cropNameEn = "Sorghum (Jowar)",
            cropNameHi = "ज्वार",
            introductionEn = "ICAR-IIMR certified sorghum guide."
        )

        val merged = CertifiedCropCatalog.mergeWithRemoteGuides(
            listOf(legacyWheat, customEditedPaddy, brandNewAdminCrop)
        )

        // Legacy unmodified wheat is upgraded to certified ICAR-IIWBR guide
        val wheat = merged.first { it.id == "wheat_rabi" }
        assertTrue(wheat.introductionEn.contains("ICAR-IIWBR"))

        // Admin-edited paddy is strictly preserved
        val paddy = merged.first { it.id == "paddy_kharif" }
        assertEquals("Paddy Custom Admin", paddy.cropNameEn)

        // Brand-new admin crop is included
        assertTrue(merged.any { it.id == "jowar_custom" })

        // Newly added certified crops (e.g., Cotton, Soybean, Potato, Banana, Chilli) are also present
        assertTrue(merged.any { it.id == "cotton_cash" })
        assertTrue(merged.any { it.id == "soybean_oilseed" })
        assertTrue(merged.any { it.id == "potato_veg" })
        assertTrue(merged.any { it.id == "banana_fruit" })
        assertTrue(merged.any { it.id == "chilli_spice" })
        assertEquals(CertifiedCropCatalog.allGuides.size + 1, merged.size)
    }
}
