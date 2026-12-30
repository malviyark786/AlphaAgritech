package com.example

import com.example.data.location.ResolvedDeviceLocation
import com.example.data.model.CropListing
import com.example.data.model.FarmerProfile
import com.example.data.model.SeedData
import com.example.domain.MarketLocationMatcher
import com.example.domain.MarketLocationSource
import com.example.domain.ProximityTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketLocationMatcherTest {

    @Test
    fun seedData_coversAll36IndianStatesAndUnionTerritories() {
        assertEquals(36, SeedData.indianStates.size)
        val coveredStates = SeedData.districts.map { it.state }.toSet()
        SeedData.indianStates.forEach { state ->
            assertTrue("Missing district hub for $state", state in coveredStates)
        }
    }

    @Test
    fun resolveActiveLocation_followsStrict3TierPriority() {
        val deviceLoc = ResolvedDeviceLocation("Maharashtra", "Nashik", "Nashik", 19.9975, 73.7898)
        val profile = FarmerProfile(state = "Punjab", district = "Ludhiana", village = "Khanna")

        // Tier 1: Device location takes precedence over profile
        val fromDevice = MarketLocationMatcher.resolveActiveLocation(deviceLoc, profile)
        assertEquals(MarketLocationSource.DEVICE_LOCATION, fromDevice.source)
        assertEquals("Nashik", fromDevice.district)
        assertEquals("Maharashtra", fromDevice.state)

        // Tier 2: When permission/device location missing, falls back to profile location
        val fromProfile = MarketLocationMatcher.resolveActiveLocation(null, profile)
        assertEquals(MarketLocationSource.PROFILE_LOCATION, fromProfile.source)
        assertEquals("Ludhiana", fromProfile.district)
        assertEquals("Punjab", fromProfile.state)

        // Tier 3: When neither permission nor profile location exists, shows All India
        val allIndia = MarketLocationMatcher.resolveActiveLocation(null, null)
        assertEquals(MarketLocationSource.ALL_INDIA, allIndia.source)
    }

    @Test
    fun rankCropListings_ordersNearbyDistrictThenStateThenRestOfIndia() {
        val profile = FarmerProfile(state = "Maharashtra", district = "Pune", village = "Baramati")
        val activeLoc = MarketLocationMatcher.resolveActiveLocation(null, profile)

        val listings = listOf(
            CropListing(id = "assam", cropName = "Ginger", state = "Assam", district = "Guwahati"),
            CropListing(id = "mh_other", cropName = "Cotton", state = "Maharashtra", district = "Nagpur"),
            CropListing(id = "pune", cropName = "Tomato", state = "Maharashtra", district = "Pune"),
            CropListing(id = "nashik", cropName = "Onion", state = "Maharashtra", district = "Nashik")
        )

        val ranked = MarketLocationMatcher.rankCropListings(listings, activeLoc)
        assertEquals("pune", ranked[0].item.id)
        assertEquals(ProximityTier.SAME_DISTRICT, ranked[0].tier)
        // Nashik is ~165km from Pune -> NEARBY_RADIUS
        assertEquals("nashik", ranked[1].item.id)
        assertEquals(ProximityTier.NEARBY_RADIUS, ranked[1].tier)
        // Nagpur is same state but >500km -> SAME_STATE
        assertEquals("mh_other", ranked[2].item.id)
        assertEquals(ProximityTier.SAME_STATE, ranked[2].tier)
        // Assam -> OTHER_INDIA
        assertEquals("assam", ranked[3].item.id)
        assertEquals(ProximityTier.OTHER_INDIA, ranked[3].tier)
    }

    @Test
    fun normalizeIndianState_handlesCommonAliases() {
        assertEquals("Delhi", MarketLocationMatcher.normalizeIndianState("NCT of Delhi"))
        assertEquals("Odisha", MarketLocationMatcher.normalizeIndianState("Orissa"))
        assertEquals("Jammu & Kashmir", MarketLocationMatcher.normalizeIndianState("Jammu and Kashmir"))
        assertEquals("Puducherry", MarketLocationMatcher.normalizeIndianState("Pondicherry"))
    }
}
