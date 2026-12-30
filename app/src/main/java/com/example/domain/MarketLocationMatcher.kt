package com.example.domain

import com.example.data.location.ResolvedDeviceLocation
import com.example.data.model.CropListing
import com.example.data.model.DistrictLocation
import com.example.data.model.EquipmentListing
import com.example.data.model.FarmerProfile
import com.example.data.model.MandiPrice
import com.example.data.model.SeedData
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class MarketLocationSource {
    DEVICE_LOCATION,
    PROFILE_LOCATION,
    ALL_INDIA
}

data class ActiveMarketLocation(
    val source: MarketLocationSource,
    val state: String = "",
    val district: String = "",
    val locality: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val displayLabel: String
        get() = listOf(district, state).filter { it.isNotBlank() }.distinct().joinToString(", ")

    val hasSpecificLocation: Boolean
        get() = state.isNotBlank() || district.isNotBlank() || (latitude != null && longitude != null)
}

enum class ProximityTier(val rank: Int) {
    SAME_DISTRICT(0),
    NEARBY_RADIUS(1),
    SAME_STATE(2),
    OTHER_INDIA(3)
}

data class RankedListing<T>(
    val item: T,
    val tier: ProximityTier,
    val distanceKm: Int? = null
) {
    val isSuggestedNearby: Boolean
        get() = tier == ProximityTier.SAME_DISTRICT ||
            tier == ProximityTier.NEARBY_RADIUS ||
            tier == ProximityTier.SAME_STATE
}

object MarketLocationMatcher {

    private const val NEARBY_RADIUS_KM = 180.0

    private val stateAliases: Map<String, String> = mapOf(
        "nct of delhi" to "Delhi",
        "national capital territory of delhi" to "Delhi",
        "new delhi" to "Delhi",
        "orissa" to "Odisha",
        "jammu and kashmir" to "Jammu & Kashmir",
        "andaman and nicobar islands" to "Andaman & Nicobar Islands",
        "andaman and nicobar" to "Andaman & Nicobar Islands",
        "dadra and nagar haveli and daman and diu" to "Dadra & Nagar Haveli and Daman & Diu",
        "dadra and nagar haveli" to "Dadra & Nagar Haveli and Daman & Diu",
        "daman and diu" to "Dadra & Nagar Haveli and Daman & Diu",
        "pondicherry" to "Puducherry",
        "uttaranchal" to "Uttarakhand",
        "chattisgarh" to "Chhattisgarh"
    )

    fun normalizeIndianState(raw: String): String {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        val lower = cleaned.lowercase()
        stateAliases[lower]?.let { return it }
        SeedData.indianStates.firstOrNull { it.equals(cleaned, ignoreCase = true) }?.let { return it }
        SeedData.indianStates.firstOrNull {
            lower.contains(it.lowercase()) || it.lowercase().contains(lower)
        }?.let { return it }
        return cleaned
    }

    /**
     * Resolves active market location with strict priority:
     * 1. Device location (if permission granted & resolved)
     * 2. Farmer's saved Profile location (if permission not granted or unavailable)
     * 3. All India (shows all listings without location bias)
     */
    fun resolveActiveLocation(
        deviceLocation: ResolvedDeviceLocation?,
        profile: FarmerProfile?
    ): ActiveMarketLocation {
        if (deviceLocation != null && (deviceLocation.state.isNotBlank() || deviceLocation.district.isNotBlank())) {
            return ActiveMarketLocation(
                source = MarketLocationSource.DEVICE_LOCATION,
                state = normalizeIndianState(deviceLocation.state),
                district = deviceLocation.district.trim(),
                locality = deviceLocation.locality.trim(),
                latitude = deviceLocation.latitude,
                longitude = deviceLocation.longitude
            )
        }

        val profileState = normalizeIndianState(profile?.state.orEmpty())
        val profileDistrict = profile?.district.orEmpty().trim()
        val profileVillage = profile?.village.orEmpty().trim()
        if (profileState.isNotBlank() || profileDistrict.isNotBlank()) {
            val hub = findMatchingHub(profileState, profileDistrict)
            return ActiveMarketLocation(
                source = MarketLocationSource.PROFILE_LOCATION,
                state = profileState,
                district = profileDistrict,
                locality = profileVillage,
                latitude = hub?.lat,
                longitude = hub?.lon
            )
        }

        return ActiveMarketLocation(source = MarketLocationSource.ALL_INDIA)
    }

    fun rankCropListings(
        listings: List<CropListing>,
        activeLocation: ActiveMarketLocation
    ): List<RankedListing<CropListing>> {
        if (!activeLocation.hasSpecificLocation) {
            return listings.map { RankedListing(it, ProximityTier.OTHER_INDIA, null) }
        }
        return listings
            .map { item ->
                val (tier, dist) = evaluateProximity(
                    targetState = item.state,
                    targetDistrict = item.district,
                    targetVillage = item.village,
                    activeLocation = activeLocation
                )
                RankedListing(item, tier, dist)
            }
            .sortedWith(
                compareBy<RankedListing<CropListing>> { it.tier.rank }
                    .thenBy { it.distanceKm ?: Int.MAX_VALUE }
                    .thenByDescending { it.item.createdAt?.seconds ?: 0L }
            )
    }

    fun rankEquipmentListings(
        listings: List<EquipmentListing>,
        activeLocation: ActiveMarketLocation
    ): List<RankedListing<EquipmentListing>> {
        if (!activeLocation.hasSpecificLocation) {
            return listings.map { RankedListing(it, ProximityTier.OTHER_INDIA, null) }
        }
        return listings
            .map { item ->
                val (tier, dist) = evaluateProximity(
                    targetState = item.state,
                    targetDistrict = item.district,
                    targetVillage = "",
                    activeLocation = activeLocation
                )
                RankedListing(item, tier, dist)
            }
            .sortedWith(
                compareBy<RankedListing<EquipmentListing>> { it.tier.rank }
                    .thenBy { it.distanceKm ?: Int.MAX_VALUE }
                    .thenByDescending { it.item.createdAt?.seconds ?: 0L }
            )
    }

    fun rankMandiPrices(
        prices: List<MandiPrice>,
        activeLocation: ActiveMarketLocation
    ): List<MandiPrice> {
        if (!activeLocation.hasSpecificLocation) return prices
        return prices.sortedWith(
            compareBy<MandiPrice> { p ->
                evaluateProximity(p.state, p.district, p.mandiName, activeLocation).first.rank
            }.thenBy { p ->
                evaluateProximity(p.state, p.district, p.mandiName, activeLocation).second ?: Int.MAX_VALUE
            }
        )
    }

    fun evaluateProximity(
        targetState: String,
        targetDistrict: String,
        targetVillage: String,
        activeLocation: ActiveMarketLocation
    ): Pair<ProximityTier, Int?> {
        val normTargetState = normalizeIndianState(targetState)
        val normTargetDistrict = targetDistrict.trim()
        val normTargetVillage = targetVillage.trim()

        val userState = activeLocation.state
        val userDistrict = activeLocation.district
        val userLocality = activeLocation.locality

        val targetHub = findMatchingHub(normTargetState, normTargetDistrict)
        val distanceKm = if (
            activeLocation.latitude != null &&
            activeLocation.longitude != null &&
            targetHub != null
        ) {
            haversineKm(activeLocation.latitude, activeLocation.longitude, targetHub.lat, targetHub.lon).roundToInt()
        } else {
            null
        }

        val sameDistrict = userDistrict.isNotBlank() && (
            normTargetDistrict.equals(userDistrict, ignoreCase = true) ||
                normTargetDistrict.contains(userDistrict, ignoreCase = true) ||
                userDistrict.contains(normTargetDistrict, ignoreCase = true) ||
                (userLocality.isNotBlank() && normTargetVillage.equals(userLocality, ignoreCase = true))
            )

        if (sameDistrict) {
            return ProximityTier.SAME_DISTRICT to distanceKm
        }

        if (distanceKm != null && distanceKm <= NEARBY_RADIUS_KM) {
            return ProximityTier.NEARBY_RADIUS to distanceKm
        }

        val sameState = userState.isNotBlank() && normTargetState.equals(userState, ignoreCase = true)
        if (sameState) {
            return ProximityTier.SAME_STATE to distanceKm
        }

        return ProximityTier.OTHER_INDIA to distanceKm
    }

    fun findMatchingHub(state: String, district: String): DistrictLocation? {
        if (district.isNotBlank()) {
            SeedData.districts.firstOrNull {
                it.district.equals(district, ignoreCase = true)
            }?.let { return it }
            SeedData.districts.firstOrNull {
                it.district.contains(district, ignoreCase = true) ||
                    district.contains(it.district, ignoreCase = true)
            }?.let { return it }
        }
        if (state.isNotBlank()) {
            SeedData.districts.firstOrNull {
                it.state.equals(state, ignoreCase = true)
            }?.let { return it }
        }
        return null
    }

    fun findNearestDistrict(lat: Double, lon: Double): DistrictLocation? {
        return SeedData.districts.minByOrNull { hub ->
            haversineKm(lat, lon, hub.lat, hub.lon)
        }
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
