package com.techvehicle.app.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class LocationPermissionStatus {
    UNKNOWN,
    GRANTED,
    DENIED
}

data class UserGeoLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float? = null,
    val area: String = "",
    val city: String = "",
    val state: String = "",
    val pinCode: String = "",
    val formattedAddress: String = "",
    val shortLabel: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isLiveGps: Boolean = true
)

data class LiveLocationState(
    val permissionStatus: LocationPermissionStatus = LocationPermissionStatus.UNKNOWN,
    val isDetecting: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val currentLocation: UserGeoLocation? = null,
    val errorMessage: String? = null
)

object DistanceCalculator {
    private const val EARTH_RADIUS_KM = 6371.0

    fun calculateDistanceKm(
        startLat: Double,
        startLng: Double,
        endLat: Double,
        endLng: Double
    ): Double {
        val dLat = Math.toRadians(endLat - startLat)
        val dLng = Math.toRadians(endLng - startLng)
        val rStartLat = Math.toRadians(startLat)
        val rEndLat = Math.toRadians(endLat)

        val a = sin(dLat / 2.0).pow(2) +
            cos(rStartLat) * cos(rEndLat) * sin(dLng / 2.0).pow(2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        val rawKm = EARTH_RADIUS_KM * c
        return (rawKm * 10.0).roundToInt() / 10.0
    }

    fun formatDistance(distanceKm: Double): String {
        return if (distanceKm < 1.0) {
            val meters = (distanceKm * 1000).roundToInt().coerceAtLeast(50)
            "$meters m"
        } else {
            val rounded = (distanceKm * 10.0).roundToInt() / 10.0
            "$rounded km"
        }
    }
}

class LiveLocationService(private val context: Context) {

    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    fun isLocationEnabled(): Boolean {
        val lm = locationManager ?: return false
        return runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    suspend fun getBestLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        val lm = locationManager ?: return null
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }

        var best: Location? = null
        providers.forEach { provider ->
            runCatching {
                if (lm.allProviders.contains(provider)) {
                    val candidate = lm.getLastKnownLocation(provider)
                    if (candidate != null && (best == null || candidate.time > (best?.time ?: 0L))) {
                        best = candidate
                    }
                }
            }
        }
        return best
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): Location? {
        if (!hasLocationPermission()) return null
        val lm = locationManager ?: return null

        val preferredProvider = when {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                lm.allProviders.contains(LocationManager.FUSED_PROVIDER) &&
                lm.isProviderEnabled(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        } ?: return getBestLastKnownLocation()

        return suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }

            runCatching {
                LocationManagerCompat.getCurrentLocation(
                    lm,
                    preferredProvider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) {
                        cont.resume(location)
                    }
                }
            }.onFailure { error ->
                Log.w(TAG, "getCurrentLocation failed for $preferredProvider", error)
                if (cont.isActive) cont.resume(null)
            }
        } ?: getBestLastKnownLocation()
    }

    @SuppressLint("MissingPermission")
    fun observeLocationUpdates(
        minTimeMs: Long = 15_000L,
        minDistanceM: Float = 50f
    ): Flow<Location> = callbackFlow {
        val lm = locationManager
        if (!hasLocationPermission() || lm == null) {
            close()
            return@callbackFlow
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                trySend(location)
            }

            @Deprecated("Deprecated in Android API 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        val candidates = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER
        ).filter { provider ->
            runCatching { lm.allProviders.contains(provider) && lm.isProviderEnabled(provider) }.getOrDefault(false)
        }

        candidates.forEach { provider ->
            runCatching {
                lm.requestLocationUpdates(
                    provider,
                    minTimeMs,
                    minDistanceM,
                    listener,
                    Looper.getMainLooper()
                )
            }.onFailure { err ->
                Log.w(TAG, "Unable to attach LocationListener to $provider", err)
            }
        }

        awaitClose {
            runCatching { lm.removeUpdates(listener) }
        }
    }

    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
        accuracyMeters: Float? = null
    ): UserGeoLocation {
        val address = runCatching {
            if (!Geocoder.isPresent()) {
                null
            } else {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }

                                override fun onError(errorMessage: String?) {
                                    Log.w(TAG, "Geocoder error: $errorMessage")
                                    if (cont.isActive) cont.resume(null)
                                }
                            }
                        )
                    }
                } else {
                    withContext(Dispatchers.IO) {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                    }
                }
            }
        }.onFailure { err ->
            Log.w(TAG, "Reverse geocoding failed", err)
        }.getOrNull()

        return buildGeoLocationFromAddress(
            latitude = latitude,
            longitude = longitude,
            accuracyMeters = accuracyMeters,
            address = address
        )
    }

    companion object {
        private const val TAG = "LiveLocationService"

        fun buildGeoLocationFromAddress(
            latitude: Double,
            longitude: Double,
            accuracyMeters: Float?,
            address: Address?
        ): UserGeoLocation {
            val area = address?.subLocality?.trim().orEmpty()
                .ifBlank { address?.thoroughfare?.trim().orEmpty() }
                .ifBlank { address?.featureName?.trim().orEmpty().takeIf { !it.matches(Regex("^[-+0-9.,\\s]+$")) }.orEmpty() }
            val city = address?.locality?.trim().orEmpty()
                .ifBlank { address?.subAdminArea?.trim().orEmpty() }
            val state = address?.adminArea?.trim().orEmpty()
            val pinCode = address?.postalCode?.trim().orEmpty()

            val parts = listOf(area, city, state, pinCode).filter { it.isNotBlank() }.distinct()
            val formattedAddress = if (parts.isNotEmpty()) {
                val base = listOf(area, city, state).filter { it.isNotBlank() }.distinct().joinToString(", ")
                if (pinCode.isNotBlank()) "$base - $pinCode" else base
            } else {
                formatCoordinateString(latitude, longitude)
            }

            val shortParts = listOf(area, city).filter { it.isNotBlank() }.distinct()
            val shortLabel = when {
                shortParts.isNotEmpty() && pinCode.isNotBlank() -> "${shortParts.joinToString(", ")} • $pinCode"
                shortParts.isNotEmpty() -> shortParts.joinToString(", ")
                city.isNotBlank() -> city
                state.isNotBlank() -> state
                else -> formatCoordinateString(latitude, longitude)
            }

            return UserGeoLocation(
                latitude = latitude,
                longitude = longitude,
                accuracyMeters = accuracyMeters,
                area = area,
                city = city,
                state = state,
                pinCode = pinCode,
                formattedAddress = formattedAddress,
                shortLabel = shortLabel,
                updatedAtMillis = System.currentTimeMillis(),
                isLiveGps = true
            )
        }

        fun formatCoordinateString(latitude: Double, longitude: Double): String {
            val latHem = if (latitude >= 0) "N" else "S"
            val lngHem = if (longitude >= 0) "E" else "W"
            return String.format(
                Locale.US,
                "GPS: %.4f° %s, %.4f° %s",
                kotlin.math.abs(latitude),
                latHem,
                kotlin.math.abs(longitude),
                lngHem
            )
        }
    }
}
