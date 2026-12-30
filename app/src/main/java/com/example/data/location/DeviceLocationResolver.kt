package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.example.data.model.SeedData
import com.example.domain.MarketLocationMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedDeviceLocation(
    val state: String,
    val district: String,
    val locality: String,
    val latitude: Double,
    val longitude: Double
)

object DeviceLocationResolver {

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun resolveCurrentLocation(context: Context): ResolvedDeviceLocation? {
        if (!hasCoarseLocationPermission(context)) return null
        val appContext = context.applicationContext
        val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val location = getBestLastKnownLocation(locationManager)
            ?: requestFreshCoarseLocation(appContext, locationManager)
            ?: return null

        return reverseGeocode(appContext, location.latitude, location.longitude)
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(locationManager: LocationManager): Location? {
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val candidate = runCatching {
                if (locationManager.isProviderEnabled(provider) || provider == LocationManager.PASSIVE_PROVIDER) {
                    locationManager.getLastKnownLocation(provider)
                } else {
                    null
                }
            }.getOrNull()
            if (candidate != null) {
                if (best == null || candidate.time > best.time) {
                    best = candidate
                }
            }
        }
        return best
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshCoarseLocation(
        context: Context,
        locationManager: LocationManager
    ): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val provider = when {
            runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                LocationManager.NETWORK_PROVIDER
            runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                LocationManager.GPS_PROVIDER
            else -> return null
        }
        return withTimeoutOrNull(6000L) {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    locationManager.getCurrentLocation(
                        provider,
                        signal,
                        ContextCompat.getMainExecutor(context)
                    ) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    private suspend fun reverseGeocode(
        context: Context,
        lat: Double,
        lon: Double
    ): ResolvedDeviceLocation {
        val address = fetchGeocoderAddress(context, lat, lon)
        if (address != null) {
            val rawState = address.adminArea.orEmpty().trim()
            val rawDistrict = (address.subAdminArea ?: address.locality ?: address.subLocality).orEmpty().trim()
            val locality = (address.locality ?: address.subLocality ?: rawDistrict).trim()
            val normalizedState = MarketLocationMatcher.normalizeIndianState(rawState)
            val cleanDistrict = rawDistrict
                .removeSuffix(" District")
                .removeSuffix(" district")
                .trim()
            if (normalizedState.isNotBlank() || cleanDistrict.isNotBlank()) {
                return ResolvedDeviceLocation(
                    state = normalizedState.ifBlank {
                        MarketLocationMatcher.findNearestDistrict(lat, lon)?.state.orEmpty()
                    },
                    district = cleanDistrict.ifBlank {
                        MarketLocationMatcher.findNearestDistrict(lat, lon)?.district.orEmpty()
                    },
                    locality = locality,
                    latitude = lat,
                    longitude = lon
                )
            }
        }

        // Fallback to nearest All-India agricultural hub if Geocoder is unavailable offline
        val nearest = MarketLocationMatcher.findNearestDistrict(lat, lon)
        return ResolvedDeviceLocation(
            state = nearest?.state ?: SeedData.indianStates.first(),
            district = nearest?.district ?: "",
            locality = nearest?.district ?: "",
            latitude = lat,
            longitude = lon
        )
    }

    private suspend fun fetchGeocoderAddress(
        context: Context,
        lat: Double,
        lon: Double
    ): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.ENGLISH)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(4000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (cont.isActive) cont.resume(addresses.firstOrNull())
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(null)
                            }
                        })
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
            }
        }
    }
}
