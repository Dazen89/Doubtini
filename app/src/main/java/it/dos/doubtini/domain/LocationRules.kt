package it.dos.doubtini.domain

import kotlinx.coroutines.flow.Flow
import kotlin.math.*

enum class LocationPermission { NONE, APPROXIMATE, PRECISE }
data class LocationFix(val latitude: Double, val longitude: Double, val accuracyMeters: Double,
    val elapsedRealtimeNanos: Long)

interface LocationGateway {
    fun permission(): LocationPermission
    suspend fun currentFix(): LocationFix?
}
interface RecognitionPreferences {
    val enabled: Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)
}

/** Alpha tuning values, deliberately in one place. A compatible venue is never proof of presence. */
object LocationPolicy {
    const val SEARCH_RADIUS_METERS = 40.0
    const val MAX_ACCURACY_METERS = 50.0
    const val MAX_AGE_NANOS = 120_000_000_000L
    const val REQUEST_TIMEOUT_MILLIS = 12_000L
    const val PROVIDER_TIMEOUT_MILLIS = 10_000L
}

enum class GeoStatus { DISABLED, CHECKING, PERMISSION_REQUIRED, DENIED, APPROXIMATE, IMPRECISE,
    STALE, UNAVAILABLE, NO_CANDIDATES, SINGLE, MULTIPLE, SELECTED, PAUSED }
data class VenueCandidate(val venueId: String, val distanceMeters: Double)
data class VenueRecognition(val status: GeoStatus, val candidates: List<VenueCandidate> = emptyList())

object LocationRules {
    fun validCoordinates(latitude: Double, longitude: Double) =
        latitude.isFinite() && longitude.isFinite() && latitude in -90.0..90.0 && longitude in -180.0..180.0

    fun issue(fix: LocationFix?, permission: LocationPermission, nowNanos: Long): GeoStatus? = when {
        permission == LocationPermission.NONE -> GeoStatus.DENIED
        permission == LocationPermission.APPROXIMATE -> GeoStatus.APPROXIMATE
        fix == null || !validCoordinates(fix.latitude, fix.longitude) -> GeoStatus.UNAVAILABLE
        fix.elapsedRealtimeNanos <= 0 || fix.elapsedRealtimeNanos > nowNanos ||
            nowNanos - fix.elapsedRealtimeNanos > LocationPolicy.MAX_AGE_NANOS -> GeoStatus.STALE
        !fix.accuracyMeters.isFinite() || fix.accuracyMeters <= 0 ||
            fix.accuracyMeters > LocationPolicy.MAX_ACCURACY_METERS -> GeoStatus.IMPRECISE
        else -> null
    }

    fun distanceMeters(latitude: Double, longitude: Double, otherLatitude: Double, otherLongitude: Double): Double {
        require(validCoordinates(latitude, longitude) && validCoordinates(otherLatitude, otherLongitude))
        val lat1 = Math.toRadians(latitude); val lat2 = Math.toRadians(otherLatitude)
        val dLat = lat2 - lat1; val dLon = Math.toRadians(otherLongitude - longitude)
        val a = (sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)).coerceIn(0.0, 1.0)
        return 6_371_000.0 * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    fun recognize(fix: LocationFix?, permission: LocationPermission, nowNanos: Long, venues: List<Venue>): VenueRecognition {
        issue(fix, permission, nowNanos)?.let { return VenueRecognition(it) }
        val valid = checkNotNull(fix)
        val candidates = venues.mapNotNull { venue ->
            val lat = venue.latitude ?: return@mapNotNull null
            val lon = venue.longitude ?: return@mapNotNull null
            if (!validCoordinates(lat, lon)) return@mapNotNull null
            val distance = distanceMeters(valid.latitude, valid.longitude, lat, lon)
            if (distance <= LocationPolicy.SEARCH_RADIUS_METERS + valid.accuracyMeters)
                VenueCandidate(venue.id, distance) else null
        }.sortedWith(compareBy<VenueCandidate> { it.distanceMeters }.thenBy { it.venueId })
        return VenueRecognition(when (candidates.size) { 0 -> GeoStatus.NO_CANDIDATES; 1 -> GeoStatus.SINGLE
            else -> GeoStatus.MULTIPLE }, candidates)
    }
}
