package it.dos.doubtini.ui.location

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.dos.doubtini.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class GeolocationState(
    val enabled: Boolean? = null, val preferenceError: Boolean = false, val savingPreference: Boolean = false,
    val status: GeoStatus = GeoStatus.DISABLED, val candidates: List<VenueCandidate> = emptyList(),
    val selectedVenueId: String? = null, val captureOwner: String? = null, val captureStatus: GeoStatus? = null,
)

class GeolocationViewModel(
    private val gateway: LocationGateway, private val preferences: RecognitionPreferences,
    venues: Flow<List<Venue>>, private val nowNanos: () -> Long = SystemClock::elapsedRealtimeNanos,
) : ViewModel() {
    private val _state = MutableStateFlow(GeolocationState())
    val state = _state.asStateFlow()
    private var foreground = false
    private var knownVenues: List<Venue> = emptyList()
    private var fix: LocationFix? = null
    private var manualSelection: String? = null
    private var request: Job? = null
    private var expiry: Job? = null
    private var preferenceObservation: Job? = null
    private var generation = 0L
    private var captureOwner: String? = null
    private var denied = false

    init {
        retryPreferences()
        viewModelScope.launch {
            try { venues.collect { knownVenues = it; if (fix != null) evaluate() } }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { fix = null; _state.update { it.copy(status = GeoStatus.UNAVAILABLE,
                candidates = emptyList(), selectedVenueId = null) } }
        }
    }
    fun permission() = gateway.permission()
    fun retryPreferences() {
        preferenceObservation?.cancel()
        preferenceObservation = viewModelScope.launch {
            try {
                preferences.enabled.collect { enabled ->
                    val changed = _state.value.enabled != enabled || _state.value.preferenceError
                    _state.update { it.copy(enabled = enabled, preferenceError = false) }
                    if (!enabled) disableAutomatic() else if (changed && foreground) refresh()
                }
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) { preferenceFailure() }
        }
    }
    fun setEnabled(enabled: Boolean) {
        if (_state.value.savingPreference) return
        if (!enabled) { _state.update { it.copy(enabled = false) }; disableAutomatic() }
        _state.update { it.copy(savingPreference = true) }
        viewModelScope.launch {
            try { preferences.setEnabled(enabled) }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { preferenceFailure() }
            finally { _state.update { it.copy(savingPreference = false) } }
        }
    }
    private fun preferenceFailure() {
        _state.update { it.copy(enabled = false, preferenceError = true) }; disableAutomatic()
    }
    fun onForeground() {
        if (foreground) return
        foreground = true
        if (_state.value.enabled == true) refresh()
    }
    fun onBackground() {
        foreground = false; generation++; request?.cancel(); expiry?.cancel()
        fix = null; manualSelection = null
        _state.update { it.copy(status = if (it.enabled == true) GeoStatus.PAUSED else GeoStatus.DISABLED,
            candidates = emptyList(), selectedVenueId = null,
            captureStatus = if (it.captureStatus == GeoStatus.CHECKING) GeoStatus.PAUSED else it.captureStatus) }
    }
    private fun disableAutomatic() {
        if (captureOwner == null) { generation++; request?.cancel() }
        expiry?.cancel(); fix = null; manualSelection = null
        _state.update { it.copy(status = GeoStatus.DISABLED, candidates = emptyList(), selectedVenueId = null) }
    }
    fun permissionsChanged() { denied = gateway.permission() == LocationPermission.NONE; refresh() }
    fun refresh() {
        if (!foreground || _state.value.enabled != true || _state.value.preferenceError) return
        if (captureOwner != null && request?.isActive == true) return
        start(null, null)
    }
    fun capture(owner: String, onReady: (LocationFix) -> Unit) {
        if (!foreground) return
        if (captureOwner == owner && request?.isActive == true) return
        start(owner, onReady)
    }
    private fun start(owner: String?, onReady: ((LocationFix) -> Unit)?) {
        generation++; val token = generation
        request?.cancel(); expiry?.cancel(); captureOwner = owner
        if (owner == null) { fix = null; manualSelection = null }
        fun status(value: GeoStatus) {
            _state.update { if (owner == null) it.copy(status = value, candidates = emptyList(), selectedVenueId = null)
                else it.copy(captureOwner = owner, captureStatus = value) }
        }
        val permission = gateway.permission()
        if (permission != LocationPermission.PRECISE) {
            status(if (permission == LocationPermission.APPROXIMATE) GeoStatus.APPROXIMATE
                else if (owner != null || denied) GeoStatus.DENIED else GeoStatus.PERMISSION_REQUIRED)
            captureOwner = null
            if (owner != null && _state.value.enabled == true) {
                fix = null
                _state.update { it.copy(status = if (permission == LocationPermission.APPROXIMATE) GeoStatus.APPROXIMATE else GeoStatus.DENIED,
                    candidates = emptyList(), selectedVenueId = null) }
            }
            return
        }
        status(GeoStatus.CHECKING)
        request = viewModelScope.launch {
            try {
                val next = withTimeoutOrNull(LocationPolicy.REQUEST_TIMEOUT_MILLIS) { gateway.currentFix() }
                if (!foreground || generation != token) return@launch
                val issue = LocationRules.issue(next, gateway.permission(), nowNanos())
                if (owner != null) {
                    if (issue == null) onReady?.invoke(checkNotNull(next))
                    status(issue ?: GeoStatus.SELECTED)
                }
                if (_state.value.enabled == true) {
                    fix = next
                    if (next != null) evaluate() else _state.update { it.copy(status = issue ?: GeoStatus.UNAVAILABLE,
                        candidates = emptyList(), selectedVenueId = null) }
                }
            } catch (error: CancellationException) { throw error }
            catch (_: SecurityException) { status(GeoStatus.DENIED); fix = null
                if (_state.value.enabled == true) _state.update { it.copy(status = GeoStatus.DENIED, candidates = emptyList(), selectedVenueId = null) } }
            catch (_: Exception) { status(GeoStatus.UNAVAILABLE); fix = null
                if (_state.value.enabled == true) _state.update { it.copy(status = GeoStatus.UNAVAILABLE, candidates = emptyList(), selectedVenueId = null) } }
            finally { if (generation == token) captureOwner = null }
        }
    }
    fun cancelCapture(owner: String) {
        if (captureOwner == owner) { generation++; request?.cancel(); captureOwner = null }
        if (_state.value.captureOwner == owner) _state.update { it.copy(captureOwner = null, captureStatus = null) }
        if (_state.value.enabled == true && fix != null) evaluate()
    }
    fun evaluate() {
        if (!foreground || _state.value.enabled != true) return
        val result = LocationRules.recognize(fix, gateway.permission(), nowNanos(), knownVenues)
        val usable = result.status in setOf(GeoStatus.NO_CANDIDATES, GeoStatus.SINGLE, GeoStatus.MULTIPLE)
        if (!usable) fix = null
        val selected = manualSelection?.takeIf { id -> result.candidates.any { it.venueId == id } }
            ?: result.candidates.singleOrNull()?.venueId
        _state.update { it.copy(status = if (manualSelection == selected && selected != null) GeoStatus.SELECTED else result.status,
            candidates = result.candidates, selectedVenueId = selected) }
        expiry?.cancel()
        fix?.let { current ->
            val remaining = LocationPolicy.MAX_AGE_NANOS - (nowNanos() - current.elapsedRealtimeNanos)
            if (usable) expiry = viewModelScope.launch {
                delay(maxOf(1, remaining / 1_000_000 + 1)); evaluate()
            }
        }
    }
    fun selectCandidate(id: String) {
        evaluate()
        if (_state.value.candidates.any { it.venueId == id }) { manualSelection = id; evaluate() }
    }
    fun suggestedVenueId(): String? {
        if (!foreground || _state.value.enabled != true ||
            LocationRules.issue(fix, gateway.permission(), nowNanos()) != null) return null
        return _state.value.selectedVenueId
    }
}
