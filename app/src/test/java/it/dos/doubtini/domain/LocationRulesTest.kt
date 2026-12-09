package it.dos.doubtini.domain

import org.junit.Assert.*
import org.junit.Test

class LocationRulesTest {
    private val now = 500_000_000_000L
    private val fix = LocationFix(0.0, 0.0, 10.0, now)
    private fun venue(lon: Double? = 0.0) = Venue("Locale sintetico", latitude = lon?.let { 0.0 }, longitude = lon)
    private fun recognize(f: LocationFix? = fix, venues: List<Venue> = listOf(venue()),
        permission: LocationPermission = LocationPermission.PRECISE) = LocationRules.recognize(f,permission,now,venues)

    @Test fun haversineDistanceIsSymmetricAndHandlesDatelinePolesAndAntipodes() {
        assertEquals(0.0,LocationRules.distanceMeters(0.0,0.0,0.0,0.0),0.0)
        assertEquals(111_194.93,LocationRules.distanceMeters(0.0,0.0,0.0,1.0),0.1)
        assertEquals(LocationRules.distanceMeters(1.0,2.0,3.0,4.0),LocationRules.distanceMeters(3.0,4.0,1.0,2.0),0.00001)
        assertTrue(LocationRules.distanceMeters(0.0,179.999,0.0,-179.999) < 225)
        assertTrue(LocationRules.distanceMeters(90.0,0.0,90.0,180.0) < 0.001)
        assertEquals(Math.PI * 6_371_000,LocationRules.distanceMeters(0.0,0.0,0.0,180.0),0.01)
    }
    @Test fun coordinatesMustBeFiniteAndInWgs84Ranges() {
        assertTrue(LocationRules.validCoordinates(-90.0,180.0))
        listOf(Double.NaN,Double.POSITIVE_INFINITY,91.0).forEach { assertFalse(LocationRules.validCoordinates(it,0.0)) }
        assertFalse(LocationRules.validCoordinates(0.0,-181.0))
    }
    @Test fun singleCompatibleVenueIsOnlyASuggestion() {
        val venue = venue(); val result = recognize(venues = listOf(venue))
        assertEquals(GeoStatus.SINGLE,result.status); assertEquals(venue.id,result.candidates.single().venueId)
    }
    @Test fun adjacentAndHomonymousVenuesRemainAmbiguousEvenWhenOneIsCloser() {
        val a = venue(); val b = venue(0.0001)
        val result = recognize(venues = listOf(b,a))
        assertEquals(GeoStatus.MULTIPLE,result.status)
        assertEquals(listOf(a.id,b.id),result.candidates.map { it.venueId })
    }
    @Test fun accuracyExpandsCompatibilityWithinACappedUsableRange() {
        val nearby = venue(0.0006) // About 67 synthetic metres from origin.
        assertEquals(GeoStatus.NO_CANDIDATES,recognize(venues = listOf(nearby)).status)
        assertEquals(GeoStatus.SINGLE,recognize(fix.copy(accuracyMeters = 30.0),listOf(nearby)).status)
        assertEquals(GeoStatus.IMPRECISE,recognize(fix.copy(accuracyMeters = 50.01)).status)
        assertEquals(GeoStatus.SINGLE,recognize(fix.copy(accuracyMeters = 50.0)).status)
    }
    @Test fun missingCoordinatesAndDistantVenuesDoNotBecomeCandidates() {
        assertEquals(GeoStatus.NO_CANDIDATES,recognize(venues = listOf(venue(null),venue(1.0))).status)
        assertEquals(GeoStatus.NO_CANDIDATES,recognize(venues = emptyList()).status)
    }
    @Test fun staleFutureAndInvalidFixesAreDistinctFromNoCandidates() {
        assertEquals(GeoStatus.STALE,recognize(fix.copy(elapsedRealtimeNanos = now - LocationPolicy.MAX_AGE_NANOS - 1)).status)
        assertEquals(GeoStatus.SINGLE,recognize(fix.copy(elapsedRealtimeNanos = now - LocationPolicy.MAX_AGE_NANOS)).status)
        assertEquals(GeoStatus.STALE,recognize(fix.copy(elapsedRealtimeNanos = now + 1)).status)
        assertEquals(GeoStatus.STALE,recognize(fix.copy(elapsedRealtimeNanos = 0)).status)
        assertEquals(GeoStatus.UNAVAILABLE,recognize(null).status)
        assertEquals(GeoStatus.UNAVAILABLE,recognize(fix.copy(latitude = Double.NaN)).status)
    }
    @Test fun noPermissionAndApproximateNeverRecognizeEvenWithApparentlyAccurateFix() {
        assertEquals(GeoStatus.DENIED,recognize(permission = LocationPermission.NONE).status)
        assertEquals(GeoStatus.APPROXIMATE,recognize(permission = LocationPermission.APPROXIMATE).status)
    }
    @Test fun invalidAccuracyIsRejected() {
        listOf(0.0,-1.0,Double.NaN,Double.POSITIVE_INFINITY).forEach {
            assertEquals(GeoStatus.IMPRECISE,recognize(fix.copy(accuracyMeters = it)).status)
        }
    }
    @Test fun newVenueCoordinatesAreOptionalAndCannotOverwriteAnExistingVenue() {
        val product = Product("Bevanda sintetica",ProductCategory.WINE)
        val old = venue(0.1)
        val draft = it.dos.doubtini.ui.experience.ExperienceDraft(selectedProductId = product.id,rating = 9,
            venueQuery = "Nuovo sintetico",createVenue = true,venueLatitude = 0.0,venueLongitude = 0.0)
        val rules = it.dos.doubtini.ui.experience.ExperienceFormRules
        assertEquals(0.0,rules.validate(draft,listOf(product),emptyList(),null).command!!.newVenue!!.latitude!!,0.0)
        val existing = rules.validate(draft.copy(createVenue = false,selectedVenueId = old.id),listOf(product),listOf(old),null).command!!
        assertNull(existing.newVenue); assertEquals(old.id,existing.experience.venueId)
        assertNull(rules.validate(draft.copy(venueLatitude = null,venueLongitude = null),listOf(product),emptyList(),null).command!!.newVenue!!.latitude)
        assertNull(rules.validate(draft.copy(venueLongitude = null),listOf(product),emptyList(),null).command)
    }
}
