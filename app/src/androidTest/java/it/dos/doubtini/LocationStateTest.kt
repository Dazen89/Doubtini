package it.dos.doubtini

import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.location.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

internal class SyntheticRecognitionPreferences(initial: Boolean = false) : RecognitionPreferences {
    val value = MutableStateFlow(initial)
    var failWrite = false
    override val enabled: Flow<Boolean> = value
    override suspend fun setEnabled(enabled: Boolean) {
        if (failWrite) throw IOException("Synthetic preference failure")
        value.value = enabled
    }
}
internal class SyntheticLocationGateway : LocationGateway {
    var access = LocationPermission.PRECISE
    val calls = AtomicInteger()
    val canceled = AtomicInteger()
    var next: suspend () -> LocationFix? = { LocationFix(0.0,0.0,10.0,android.os.SystemClock.elapsedRealtimeNanos()) }
    override fun permission() = access
    override suspend fun currentFix(): LocationFix? {
        calls.incrementAndGet()
        try { return next() } catch (error: CancellationException) { canceled.incrementAndGet(); throw error }
    }
}

@RunWith(AndroidJUnit4::class)
class LocationStateTest {
    private val gateway = SyntheticLocationGateway()
    private val preferences = SyntheticRecognitionPreferences()
    private val a = Venue("Locale A sintetico",latitude = 0.0,longitude = 0.0)
    private val b = Venue("Locale B sintetico",latitude = 0.0,longitude = 0.0001)
    private val venues = MutableStateFlow(listOf(a))
    private val stores = mutableListOf<ViewModelStore>()
    private var now = 500_000_000_000L
    private fun main(block: () -> Unit) = InstrumentationRegistry.getInstrumentation().runOnMainSync(block)
    private fun model(prefs: RecognitionPreferences = preferences): GeolocationViewModel {
        gateway.next = { LocationFix(0.0,0.0,10.0,now) }
        lateinit var model: GeolocationViewModel
        main {
            model = GeolocationViewModel(gateway,prefs,venues) { now }
            ViewModelStore().also { it.put("geo",model); stores.add(it) }
        }
        return model
    }
    private suspend fun await(model: GeolocationViewModel, predicate: (GeolocationState) -> Boolean) =
        withTimeout(10_000) { model.state.first(predicate) }
    @After fun cleanup() = main { stores.forEach { it.clear() } }

    @Test fun optInAndPermissionAreIndependentAndDenialNeverStartsSensors() = runBlocking {
        gateway.access = LocationPermission.NONE
        val model = model(); await(model) { it.enabled == false }
        main { model.onForeground(); model.refresh() }; assertEquals(0,gateway.calls.get())
        main { model.setEnabled(true) }; await(model) { it.status == GeoStatus.PERMISSION_REQUIRED }
        main { model.permissionsChanged(); model.onForeground() }
        await(model) { it.status == GeoStatus.DENIED }; assertEquals(0,gateway.calls.get())
        assertNull(model.suggestedVenueId())
    }
    @Test fun foregroundEntryRequestsOnceAndBackgroundClearsTheSuggestion() = runBlocking {
        preferences.value.value = true
        val model = model(); await(model) { it.enabled == true }
        assertEquals(0,gateway.calls.get())
        main { model.onForeground() }; await(model) { it.status == GeoStatus.SINGLE }
        main { model.onForeground(); model.onForeground() }; assertEquals(1,gateway.calls.get())
        assertEquals(a.id,model.suggestedVenueId())
        main { model.onBackground() }; assertNull(model.suggestedVenueId()); assertTrue(model.state.value.candidates.isEmpty())
        main { model.onForeground() }; await(model) { it.status == GeoStatus.SINGLE }
        assertEquals(2,gateway.calls.get())
    }
    @Test fun approximateAndRevokedPermissionsCannotReuseAnEarlierSuggestion() = runBlocking {
        preferences.value.value = true; gateway.access = LocationPermission.APPROXIMATE
        val model = model(); main { model.onForeground() }
        await(model) { it.status == GeoStatus.APPROXIMATE }; assertEquals(0,gateway.calls.get())
        gateway.access = LocationPermission.PRECISE
        main { model.permissionsChanged() }; await(model) { it.status == GeoStatus.SINGLE }
        gateway.access = LocationPermission.NONE
        assertNull(model.suggestedVenueId())
        main { model.onBackground(); model.onForeground() }
        await(model) { it.status == GeoStatus.PERMISSION_REQUIRED }; assertNull(model.state.value.selectedVenueId)
    }
    @Test fun disablingDuringPendingRequestRejectsEvenALateNonCooperativeResult() = runBlocking {
        preferences.value.value = true
        val model = model(); await(model) { it.enabled == true }
        val gate = CompletableDeferred<LocationFix?>()
        gateway.next = { withContext(NonCancellable) { gate.await() } }
        main { model.onForeground() }; await(model) { it.status == GeoStatus.CHECKING }
        main { model.setEnabled(false) }; await(model) { !it.savingPreference && it.enabled == false }
        gate.complete(LocationFix(0.0,0.0,10.0,now)); main { }
        assertEquals(GeoStatus.DISABLED,model.state.value.status); assertNull(model.suggestedVenueId())
        main { model.onBackground(); model.onForeground(); model.refresh() }
        assertEquals(1,gateway.calls.get())
    }
    @Test fun backgroundCancelsExplicitCaptureAndAllowsNoOutsideForegroundRequest() = runBlocking {
        val model = model(); await(model) { it.enabled == false }
        var attached = false
        main { model.capture("synthetic-owner") { attached = true } }; assertEquals(0,gateway.calls.get())
        gateway.next = { awaitCancellation() }
        main { model.onForeground(); model.capture("synthetic-owner") { attached = true } }
        await(model) { it.captureStatus == GeoStatus.CHECKING }
        main { model.onBackground() }
        await(model) { it.captureStatus == GeoStatus.PAUSED }
        withTimeout(10_000) { while (gateway.canceled.get() != 1) yield() }
        assertFalse(attached); assertEquals(1,gateway.calls.get())
    }
    @Test fun ambiguityRequiresSelectionAndExpiredFixDoesNotRequestAnotherAutomatically() = runBlocking {
        preferences.value.value = true; venues.value = listOf(a,b)
        val model = model(); main { model.onForeground() }
        await(model) { it.status == GeoStatus.MULTIPLE }; assertNull(model.suggestedVenueId())
        main { model.selectCandidate(b.id) }; await(model) { it.status == GeoStatus.SELECTED }
        assertEquals(b.id,model.suggestedVenueId())
        now += LocationPolicy.MAX_AGE_NANOS + 1
        main { model.evaluate() }; await(model) { it.status == GeoStatus.STALE }
        assertNull(model.suggestedVenueId()); assertEquals(1,gateway.calls.get())
    }
    @Test fun preferenceFailuresFailClosedAndCanBeReadAgainWithoutResettingData() = runBlocking {
        preferences.failWrite = true
        val model = model(); await(model) { it.enabled == false }
        main { model.onForeground(); model.setEnabled(true) }
        await(model) { it.preferenceError && !it.savingPreference }
        main { model.refresh() }; assertEquals(0,gateway.calls.get()); assertFalse(preferences.value.value)
        main { model.retryPreferences() }; await(model) { !it.preferenceError && it.enabled == false }
        val broken = object : RecognitionPreferences {
            override val enabled = flow<Boolean> { throw IOException("Synthetic preference read failure") }
            override suspend fun setEnabled(enabled: Boolean) = Unit
        }
        val unreadable = model(broken); await(unreadable) { it.preferenceError }
        assertEquals(0,gateway.calls.get())
    }
    @Test fun unavailableImpreciseAndRevocationDuringCaptureDoNotAttachCoordinates() = runBlocking {
        val model = model(); await(model) { it.enabled == false }; main { model.onForeground() }
        var attached = false
        gateway.next = { null }
        main { model.capture("synthetic") { attached = true } }; await(model) { it.captureStatus == GeoStatus.UNAVAILABLE }
        gateway.next = { LocationFix(0.0,0.0,500.0,now) }
        main { model.capture("synthetic") { attached = true } }; await(model) { it.captureStatus == GeoStatus.IMPRECISE }
        gateway.next = { gateway.access = LocationPermission.NONE; LocationFix(0.0,0.0,10.0,now) }
        main { model.capture("synthetic") { attached = true } }; await(model) { it.captureStatus == GeoStatus.DENIED }
        assertFalse(attached)
    }
    @Test fun failedDisableStillStopsPendingSensorsForTheCurrentSession() = runBlocking {
        preferences.value.value = true
        val model = model(); await(model) { it.enabled == true }
        gateway.next = { awaitCancellation() }
        main { model.onForeground() }; await(model) { it.status == GeoStatus.CHECKING }
        preferences.failWrite = true
        main { model.setEnabled(false) }; await(model) { it.preferenceError && !it.savingPreference }
        assertTrue(preferences.value.value) // Failed disk write, explicitly reported to the user.
        assertEquals(false,model.state.value.enabled)
        main { model.onBackground(); model.onForeground(); model.refresh() }
        assertEquals(1,gateway.calls.get()); assertNull(model.suggestedVenueId())
    }
    @Test fun evenANoCandidatesResultExpiresWithoutStartingAnotherRequest() = runBlocking {
        preferences.value.value = true
        venues.value = listOf(a.copy(latitude = 1.0,longitude = 1.0))
        val model = model(); await(model) { it.enabled == true }
        gateway.next = { LocationFix(0.0,0.0,10.0,now - LocationPolicy.MAX_AGE_NANOS + 100_000_000) }
        main { model.onForeground() }; await(model) { it.status == GeoStatus.NO_CANDIDATES }
        main { now += 200_000_000 }
        await(model) { it.status == GeoStatus.STALE }
        assertEquals(1,gateway.calls.get()); assertNull(model.suggestedVenueId())
    }
}
