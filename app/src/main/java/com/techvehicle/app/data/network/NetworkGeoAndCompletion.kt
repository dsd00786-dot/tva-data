package com.techvehicle.app.data.network

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

object GeohashUtil {
    private const val BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"

    fun encode(latitude: Double, longitude: Double, precision: Int = 5): String {
        if (!latitude.isFinite() || !longitude.isFinite() || (latitude == 0.0 && longitude == 0.0)) {
            return ""
        }
        var latMin = -90.0
        var latMax = 90.0
        var lonMin = -180.0
        var lonMax = 180.0
        var isEven = true
        var bit = 0
        var ch = 0
        val out = StringBuilder()

        while (out.length < precision) {
            if (isEven) {
                val mid = (lonMin + lonMax) / 2.0
                if (longitude >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    lonMin = mid
                } else {
                    lonMax = mid
                }
            } else {
                val mid = (latMin + latMax) / 2.0
                if (latitude >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    latMin = mid
                } else {
                    latMax = mid
                }
            }
            isEven = !isEven
            if (bit < 4) {
                bit++
            } else {
                out.append(BASE32[ch])
                bit = 0
                ch = 0
            }
        }
        return out.toString()
    }

    /**
     * Rounds coordinates to 2 decimal places (~1.1 km) so public documents never reveal exact workshop/home pins.
     */
    fun roundApproxCoordinate(value: Double): Double {
        if (!value.isFinite() || value == 0.0) return 0.0
        return round(value * 100.0) / 100.0
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        if ((lat1 == 0.0 && lon1 == 0.0) || (lat2 == 0.0 && lon2 == 0.0)) return Double.MAX_VALUE
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return round(r * c * 10.0) / 10.0
    }
}

data class ProfileCompletionResult(
    val percentage: Int,
    val missingFields: List<String>
)

object ProfileCompletionCalculator {
    fun compute(input: ProfessionalDraftInput): ProfileCompletionResult {
        var score = 0
        val missing = mutableListOf<String>()

        if (input.fullName.trim().length >= 2) score += 10 else missing += "Full Name"
        if (input.photoUrl.isNotBlank()) score += 10 else missing += "Profile Photo"
        if (input.phoneVerified) score += 15 else missing += "Verified Mobile OTP"
        if (input.city.trim().isNotEmpty() && input.district.trim().isNotEmpty() &&
            input.state.trim().isNotEmpty() && input.pinCode.trim().length >= 6
        ) {
            score += 10
        } else {
            missing += "State / District / City / PIN"
        }
        if (input.privateAddress.trim().length >= 5) score += 5 else missing += "Private Workshop / Service Address"
        if (input.exactLatitude != 0.0 && input.exactLongitude != 0.0) score += 5 else missing += "GPS Service Location"
        if (input.experienceYears > 0) score += 5 else missing += "Years of Experience"
        if (input.languagesKnown.isNotEmpty()) score += 5 else missing += "Languages Known"
        if (input.shortDescription.trim().length >= 15) score += 10 else missing += "Short Professional Description"
        if (input.vehicleCategories.isNotEmpty()) score += 10 else missing += "Vehicle Categories"
        if (input.vehicleBrands.isNotEmpty()) score += 5 else missing += "Supported Brands"
        if (input.skills.isNotEmpty()) score += 10 else missing += "Technical Skills & Services"

        return ProfileCompletionResult(
            percentage = score.coerceIn(0, 100),
            missingFields = missing
        )
    }
}
