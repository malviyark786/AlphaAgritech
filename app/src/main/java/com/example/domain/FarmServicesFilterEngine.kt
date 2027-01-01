package com.example.domain

import com.example.data.model.EnquiryStatus
import com.example.data.model.LabourListing
import com.example.data.model.MachineryListing
import com.example.data.model.ServiceEnquiry
import com.example.data.model.StorageFacility

data class FarmServiceLocationFilter(
    val state: String = "",
    val district: String = "",
    val tehsil: String = "",
    val village: String = "",
    val maxDistanceKm: Int? = null,
    val searchQuery: String = ""
) {
    val hasManualLocationFilter: Boolean
        get() = state.isNotBlank() || district.isNotBlank() || tehsil.isNotBlank() || village.isNotBlank() || maxDistanceKm != null

    val summaryLabel: String
        get() = listOf(village, tehsil, district, state)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

data class RankedServiceItem<T>(
    val item: T,
    val tier: ProximityTier,
    val distanceKm: Int?
)

data class DistrictServiceStat(
    val state: String,
    val district: String,
    val labourCount: Int,
    val storageCount: Int,
    val machineryCount: Int,
    val totalCount: Int
)

object FarmServicesFilterEngine {

    fun defaultFilterFromLocation(activeLocation: ActiveMarketLocation): FarmServiceLocationFilter =
        FarmServiceLocationFilter(
            state = "",
            district = "",
            tehsil = "",
            village = "",
            maxDistanceKm = null,
            searchQuery = ""
        )

    fun effectiveSearchLocation(
        filter: FarmServiceLocationFilter,
        activeLocation: ActiveMarketLocation
    ): ActiveMarketLocation {
        val state = filter.state.ifBlank { activeLocation.state }
        val district = filter.district.ifBlank { activeLocation.district }
        val village = filter.village.ifBlank { activeLocation.locality }
        if (state.isBlank() && district.isBlank() && activeLocation.latitude == null) {
            return ActiveMarketLocation(MarketLocationSource.ALL_INDIA)
        }
        val hub = if (filter.district.isNotBlank() || filter.state.isNotBlank()) {
            MarketLocationMatcher.findMatchingHub(state, district)
        } else null
        return ActiveMarketLocation(
            source = activeLocation.source,
            state = MarketLocationMatcher.normalizeIndianState(state),
            district = district.trim(),
            locality = village.trim(),
            latitude = hub?.lat ?: activeLocation.latitude,
            longitude = hub?.lon ?: activeLocation.longitude
        )
    }

    fun filterAndRankLabour(
        listings: List<LabourListing>,
        filter: FarmServiceLocationFilter,
        activeLocation: ActiveMarketLocation,
        listingModeFilter: String? = null,
        workCategoryFilter: String? = null
    ): List<RankedServiceItem<LabourListing>> {
        val refLoc = effectiveSearchLocation(filter, activeLocation)
        val q = filter.searchQuery.trim()
        return listings
            .asSequence()
            .filter { item ->
                (listingModeFilter.isNullOrBlank() || item.listingMode.equals(listingModeFilter, ignoreCase = true)) &&
                    (workCategoryFilter.isNullOrBlank() || item.workCategory.equals(workCategoryFilter, ignoreCase = true)) &&
                    matchesLocationFilters(item.state, item.district, item.tehsil, item.village, filter) &&
                    (q.isEmpty() || matchesQuery(
                        q,
                        item.title,
                        item.providerName,
                        item.workCategory,
                        item.description,
                        item.village,
                        item.tehsil,
                        item.district,
                        item.state,
                        item.skills.joinToString(" ")
                    ))
            }
            .map { item ->
                val (tier, dist) = MarketLocationMatcher.evaluateProximity(
                    targetState = item.state,
                    targetDistrict = item.district,
                    targetVillage = item.village,
                    activeLocation = refLoc
                )
                RankedServiceItem(item, tier, dist)
            }
            .filter { ranked ->
                val maxKm = filter.maxDistanceKm
                if (maxKm == null) true
                else ranked.tier == ProximityTier.SAME_DISTRICT || (ranked.distanceKm != null && ranked.distanceKm <= maxKm)
            }
            .sortedWith(
                compareBy<RankedServiceItem<LabourListing>> { it.tier.rank }
                    .thenBy { if (it.item.sponsored || it.item.featured) 0 else 1 }
                    .thenBy { it.distanceKm ?: Int.MAX_VALUE }
                    .thenByDescending { it.item.createdAt?.seconds ?: 0L }
            )
            .toList()
    }

    fun filterAndRankStorage(
        facilities: List<StorageFacility>,
        filter: FarmServiceLocationFilter,
        activeLocation: ActiveMarketLocation,
        storageCategoryFilter: String? = null,
        cropTypeFilter: String? = null
    ): List<RankedServiceItem<StorageFacility>> {
        val refLoc = effectiveSearchLocation(filter, activeLocation)
        val q = filter.searchQuery.trim()
        return facilities
            .asSequence()
            .filter { item ->
                (storageCategoryFilter.isNullOrBlank() || item.storageCategory.equals(storageCategoryFilter, ignoreCase = true)) &&
                    (cropTypeFilter.isNullOrBlank() || item.supportedCrops.any { it.equals(cropTypeFilter, ignoreCase = true) || it.contains(cropTypeFilter, ignoreCase = true) }) &&
                    matchesLocationFilters(item.state, item.district, item.tehsil, item.village, filter) &&
                    (q.isEmpty() || matchesQuery(
                        q,
                        item.title,
                        item.providerName,
                        item.address,
                        item.description,
                        item.village,
                        item.tehsil,
                        item.district,
                        item.state,
                        item.supportedCrops.joinToString(" ")
                    ))
            }
            .map { item ->
                val (tier, dist) = MarketLocationMatcher.evaluateProximity(
                    targetState = item.state,
                    targetDistrict = item.district,
                    targetVillage = item.village,
                    activeLocation = refLoc
                )
                RankedServiceItem(item, tier, dist)
            }
            .filter { ranked ->
                val maxKm = filter.maxDistanceKm
                if (maxKm == null) true
                else ranked.tier == ProximityTier.SAME_DISTRICT || (ranked.distanceKm != null && ranked.distanceKm <= maxKm)
            }
            .sortedWith(
                compareBy<RankedServiceItem<StorageFacility>> { it.tier.rank }
                    .thenBy { if (it.item.sponsored || it.item.featured) 0 else 1 }
                    .thenBy { if (it.item.capacityVerified) 0 else 1 }
                    .thenBy { it.distanceKm ?: Int.MAX_VALUE }
                    .thenByDescending { it.item.createdAt?.seconds ?: 0L }
            )
            .toList()
    }

    fun filterAndRankMachinery(
        listings: List<MachineryListing>,
        filter: FarmServiceLocationFilter,
        activeLocation: ActiveMarketLocation,
        machineryCategoryFilter: String? = null,
        onlyAvailable: Boolean = false
    ): List<RankedServiceItem<MachineryListing>> {
        val refLoc = effectiveSearchLocation(filter, activeLocation)
        val q = filter.searchQuery.trim()
        return listings
            .asSequence()
            .filter { item ->
                (machineryCategoryFilter.isNullOrBlank() || item.machineryCategory.equals(machineryCategoryFilter, ignoreCase = true)) &&
                    (!onlyAvailable || item.availabilityStatus.equals("AVAILABLE", ignoreCase = true)) &&
                    matchesLocationFilters(item.state, item.district, item.tehsil, item.village, filter) &&
                    (q.isEmpty() || matchesQuery(
                        q,
                        item.title,
                        item.providerName,
                        item.brandModel,
                        item.horsepowerOrSpec,
                        item.machineryCategory,
                        item.description,
                        item.village,
                        item.tehsil,
                        item.district,
                        item.state
                    ))
            }
            .map { item ->
                val (tier, dist) = MarketLocationMatcher.evaluateProximity(
                    targetState = item.state,
                    targetDistrict = item.district,
                    targetVillage = item.village,
                    activeLocation = refLoc
                )
                RankedServiceItem(item, tier, dist)
            }
            .filter { ranked ->
                val maxKm = filter.maxDistanceKm
                if (maxKm == null) true
                else ranked.tier == ProximityTier.SAME_DISTRICT || (ranked.distanceKm != null && ranked.distanceKm <= maxKm)
            }
            .sortedWith(
                compareBy<RankedServiceItem<MachineryListing>> { it.tier.rank }
                    .thenBy { if (it.item.sponsored || it.item.featured) 0 else 1 }
                    .thenBy { if (it.item.availabilityStatus == "AVAILABLE") 0 else 1 }
                    .thenBy { it.distanceKm ?: Int.MAX_VALUE }
                    .thenByDescending { it.item.createdAt?.seconds ?: 0L }
            )
            .toList()
    }

    /**
     * Prevents duplicate active enquiries from the same farmer for the same listing.
     */
    fun hasActiveDuplicateEnquiry(
        existingEnquiries: List<ServiceEnquiry>,
        listingId: String,
        farmerUserId: String
    ): Boolean {
        return existingEnquiries.any { enq ->
            enq.listingId == listingId &&
                enq.farmerUserId == farmerUserId &&
                !EnquiryStatus.fromRaw(enq.status).isTerminal
        }
    }

    fun computeDistrictStats(
        labour: List<LabourListing>,
        storage: List<StorageFacility>,
        machinery: List<MachineryListing>
    ): List<DistrictServiceStat> {
        data class Key(val state: String, val district: String)
        val counts = mutableMapOf<Key, Triple<Int, Int, Int>>()

        labour.forEach { l ->
            val key = Key(l.state.trim(), l.district.trim())
            val cur = counts[key] ?: Triple(0, 0, 0)
            counts[key] = Triple(cur.first + 1, cur.second, cur.third)
        }
        storage.forEach { s ->
            val key = Key(s.state.trim(), s.district.trim())
            val cur = counts[key] ?: Triple(0, 0, 0)
            counts[key] = Triple(cur.first, cur.second + 1, cur.third)
        }
        machinery.forEach { m ->
            val key = Key(m.state.trim(), m.district.trim())
            val cur = counts[key] ?: Triple(0, 0, 0)
            counts[key] = Triple(cur.first, cur.second, cur.third + 1)
        }

        return counts.entries
            .filter { it.key.district.isNotBlank() || it.key.state.isNotBlank() }
            .map { (k, v) ->
                DistrictServiceStat(
                    state = k.state,
                    district = k.district,
                    labourCount = v.first,
                    storageCount = v.second,
                    machineryCount = v.third,
                    totalCount = v.first + v.second + v.third
                )
            }
            .sortedByDescending { it.totalCount }
    }

    private fun matchesLocationFilters(
        state: String,
        district: String,
        tehsil: String,
        village: String,
        filter: FarmServiceLocationFilter
    ): Boolean {
        if (filter.state.isNotBlank()) {
            val normTarget = MarketLocationMatcher.normalizeIndianState(state)
            val normFilter = MarketLocationMatcher.normalizeIndianState(filter.state)
            if (!normTarget.equals(normFilter, ignoreCase = true)) return false
        }
        if (filter.district.isNotBlank() && !district.contains(filter.district.trim(), ignoreCase = true)) {
            return false
        }
        if (filter.tehsil.isNotBlank() && !tehsil.contains(filter.tehsil.trim(), ignoreCase = true)) {
            return false
        }
        if (filter.village.isNotBlank() && !village.contains(filter.village.trim(), ignoreCase = true)) {
            return false
        }
        return true
    }

    private fun matchesQuery(query: String, vararg fields: String): Boolean {
        return fields.any { it.contains(query, ignoreCase = true) }
    }
}
