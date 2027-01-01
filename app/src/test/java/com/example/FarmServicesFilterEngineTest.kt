package com.example

import com.example.data.model.EnquiryStatus
import com.example.data.model.LabourListing
import com.example.data.model.LabourListingMode
import com.example.data.model.MachineryCategory
import com.example.data.model.MachineryListing
import com.example.data.model.ServiceEnquiry
import com.example.data.model.StorageCategory
import com.example.data.model.StorageFacility
import com.example.domain.ActiveMarketLocation
import com.example.domain.FarmServiceLocationFilter
import com.example.domain.FarmServicesFilterEngine
import com.example.domain.MarketLocationSource
import com.example.domain.ProximityTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmServicesFilterEngineTest {

    private val lucknowProfileLocation = ActiveMarketLocation(
        source = MarketLocationSource.PROFILE_LOCATION,
        state = "Uttar Pradesh",
        district = "Lucknow",
        locality = "Nigoha",
        latitude = 26.8467,
        longitude = 80.9462
    )

    @Test
    fun labourRankingPrioritizesSameDistrictAndSponsoredWithinTier() {
        val listings = listOf(
            LabourListing(
                id = "pb_1",
                title = "Punjab Team",
                state = "Punjab",
                district = "Ludhiana",
                village = "Mullanpur",
                workCategory = "Harvesting",
                sponsored = true
            ),
            LabourListing(
                id = "lko_regular",
                title = "Lucknow Local Team",
                state = "Uttar Pradesh",
                district = "Lucknow",
                village = "Nigoha",
                workCategory = "Harvesting",
                sponsored = false,
                featured = false
            ),
            LabourListing(
                id = "lko_sponsored",
                title = "Lucknow Sponsored Team",
                state = "Uttar Pradesh",
                district = "Lucknow",
                village = "Gosainganj",
                workCategory = "Harvesting",
                sponsored = true
            )
        )

        val ranked = FarmServicesFilterEngine.filterAndRankLabour(
            listings = listings,
            filter = FarmServiceLocationFilter(),
            activeLocation = lucknowProfileLocation
        )

        assertEquals(3, ranked.size)
        assertEquals("lko_sponsored", ranked[0].item.id)
        assertEquals(ProximityTier.SAME_DISTRICT, ranked[0].tier)
        assertEquals("lko_regular", ranked[1].item.id)
        assertEquals(ProximityTier.SAME_DISTRICT, ranked[1].tier)
        assertEquals("pb_1", ranked[2].item.id)
    }

    @Test
    fun labourFiltersByManualLocationModeAndWorkCategory() {
        val listings = listOf(
            LabourListing(
                id = "req_1",
                listingMode = LabourListingMode.LABOUR_REQUIREMENT.name,
                workCategory = "Sowing & Transplanting",
                state = "Uttar Pradesh",
                district = "Lucknow",
                tehsil = "Mohanlalganj",
                village = "Nigoha"
            ),
            LabourListing(
                id = "avail_1",
                listingMode = LabourListingMode.WORKER_AVAILABLE.name,
                workCategory = "Harvesting",
                state = "Uttar Pradesh",
                district = "Lucknow",
                tehsil = "Mohanlalganj",
                village = "Nigoha"
            ),
            LabourListing(
                id = "avail_other_tehsil",
                listingMode = LabourListingMode.WORKER_AVAILABLE.name,
                workCategory = "Harvesting",
                state = "Uttar Pradesh",
                district = "Lucknow",
                tehsil = "Bakshi Ka Talab",
                village = "Itaunja"
            )
        )

        val filter = FarmServiceLocationFilter(
            state = "Uttar Pradesh",
            district = "Lucknow",
            tehsil = "Mohanlalganj",
            village = "Nigoha"
        )

        val workers = FarmServicesFilterEngine.filterAndRankLabour(
            listings = listings,
            filter = filter,
            activeLocation = lucknowProfileLocation,
            listingModeFilter = LabourListingMode.WORKER_AVAILABLE.name,
            workCategoryFilter = "Harvesting"
        )

        assertEquals(1, workers.size)
        assertEquals("avail_1", workers.first().item.id)
    }

    @Test
    fun storageFiltersByCategoryCropAndDistanceAndPrioritizesVerifiedCapacity() {
        val facilities = listOf(
            StorageFacility(
                id = "lko_unverified",
                title = "Lucknow Cold Store A",
                storageCategory = StorageCategory.COLD_STORAGE.name,
                supportedCrops = listOf("Potato", "Vegetables"),
                capacityVerified = false,
                state = "Uttar Pradesh",
                district = "Lucknow",
                village = "Itaunja"
            ),
            StorageFacility(
                id = "lko_verified",
                title = "Lucknow Cold Store B",
                storageCategory = StorageCategory.COLD_STORAGE.name,
                supportedCrops = listOf("Potato", "Fruits"),
                capacityVerified = true,
                state = "Uttar Pradesh",
                district = "Lucknow",
                village = "Nigoha"
            ),
            StorageFacility(
                id = "nashik_far",
                title = "Nashik Cold Store",
                storageCategory = StorageCategory.COLD_STORAGE.name,
                supportedCrops = listOf("Potato", "Onion"),
                capacityVerified = true,
                state = "Maharashtra",
                district = "Nashik",
                village = "Pimpalgaon"
            ),
            StorageFacility(
                id = "lko_warehouse",
                title = "Lucknow Grain Warehouse",
                storageCategory = StorageCategory.WAREHOUSE.name,
                supportedCrops = listOf("Wheat", "Rice"),
                capacityVerified = true,
                state = "Uttar Pradesh",
                district = "Lucknow"
            )
        )

        val ranked = FarmServicesFilterEngine.filterAndRankStorage(
            facilities = facilities,
            filter = FarmServiceLocationFilter(maxDistanceKm = 100),
            activeLocation = lucknowProfileLocation,
            storageCategoryFilter = StorageCategory.COLD_STORAGE.name,
            cropTypeFilter = "Potato"
        )

        assertEquals(2, ranked.size)
        assertEquals("lko_verified", ranked[0].item.id)
        assertEquals("lko_unverified", ranked[1].item.id)
    }

    @Test
    fun machineryFiltersByCategoryAndAvailability() {
        val machines = listOf(
            MachineryListing(
                id = "rot_avail",
                title = "Rotavator Available",
                machineryCategory = MachineryCategory.ROTAVATOR.name,
                availabilityStatus = "AVAILABLE",
                state = "Uttar Pradesh",
                district = "Lucknow"
            ),
            MachineryListing(
                id = "rot_busy",
                title = "Rotavator Busy",
                machineryCategory = MachineryCategory.ROTAVATOR.name,
                availabilityStatus = "BUSY",
                state = "Uttar Pradesh",
                district = "Lucknow"
            ),
            MachineryListing(
                id = "harv_avail",
                title = "Harvester Available",
                machineryCategory = MachineryCategory.HARVESTER.name,
                availabilityStatus = "AVAILABLE",
                state = "Uttar Pradesh",
                district = "Lucknow"
            )
        )

        val result = FarmServicesFilterEngine.filterAndRankMachinery(
            listings = machines,
            filter = FarmServiceLocationFilter(),
            activeLocation = lucknowProfileLocation,
            machineryCategoryFilter = MachineryCategory.ROTAVATOR.name,
            onlyAvailable = true
        )

        assertEquals(1, result.size)
        assertEquals("rot_avail", result.first().item.id)
    }

    @Test
    fun duplicateEnquiryGuardBlocksActiveStatusesAndAllowsTerminalStatuses() {
        val farmerId = "farmer_1"
        val listingId = "listing_1"

        val activeEnquiries = listOf(
            ServiceEnquiry(id = "e1", listingId = listingId, farmerUserId = farmerId, status = EnquiryStatus.PENDING.name),
            ServiceEnquiry(id = "e2", listingId = "listing_2", farmerUserId = farmerId, status = EnquiryStatus.ACCEPTED.name),
            ServiceEnquiry(id = "e3", listingId = "listing_3", farmerUserId = farmerId, status = EnquiryStatus.CONTACTED.name)
        )

        assertTrue(FarmServicesFilterEngine.hasActiveDuplicateEnquiry(activeEnquiries, listingId, farmerId))
        assertTrue(FarmServicesFilterEngine.hasActiveDuplicateEnquiry(activeEnquiries, "listing_2", farmerId))
        assertTrue(FarmServicesFilterEngine.hasActiveDuplicateEnquiry(activeEnquiries, "listing_3", farmerId))
        assertFalse(FarmServicesFilterEngine.hasActiveDuplicateEnquiry(activeEnquiries, listingId, "other_farmer"))

        val terminalEnquiries = listOf(
            ServiceEnquiry(id = "t1", listingId = listingId, farmerUserId = farmerId, status = EnquiryStatus.CANCELLED.name),
            ServiceEnquiry(id = "t2", listingId = listingId, farmerUserId = farmerId, status = EnquiryStatus.REJECTED.name),
            ServiceEnquiry(id = "t3", listingId = listingId, farmerUserId = farmerId, status = EnquiryStatus.COMPLETED.name)
        )

        assertFalse(FarmServicesFilterEngine.hasActiveDuplicateEnquiry(terminalEnquiries, listingId, farmerId))
    }

    @Test
    fun districtStatsAggregatesCountsAndSortsDescending() {
        val stats = FarmServicesFilterEngine.computeDistrictStats(
            labour = listOf(
                LabourListing(state = "Uttar Pradesh", district = "Lucknow"),
                LabourListing(state = "Madhya Pradesh", district = "Indore")
            ),
            storage = listOf(
                StorageFacility(state = "Uttar Pradesh", district = "Lucknow"),
                StorageFacility(state = "Uttar Pradesh", district = "Lucknow")
            ),
            machinery = listOf(
                MachineryListing(state = "Uttar Pradesh", district = "Lucknow"),
                MachineryListing(state = "Punjab", district = "Ludhiana")
            )
        )

        assertEquals(3, stats.size)
        assertEquals("Lucknow", stats[0].district)
        assertEquals(1, stats[0].labourCount)
        assertEquals(2, stats[0].storageCount)
        assertEquals(1, stats[0].machineryCount)
        assertEquals(4, stats[0].totalCount)
    }
}
