package it.dos.doubtini.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import it.dos.doubtini.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AndroidLocationGateway(context: Context,
    private val providerNames: List<String> = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER),
) : LocationGateway {
    private val context = context.applicationContext
    private val manager = this.context.getSystemService(LocationManager::class.java)
    override fun permission(): LocationPermission = when {
        granted(Manifest.permission.ACCESS_FINE_LOCATION) -> LocationPermission.PRECISE
        granted(Manifest.permission.ACCESS_COARSE_LOCATION) -> LocationPermission.APPROXIMATE
        else -> LocationPermission.NONE
    }
    private fun granted(name: String) = ContextCompat.checkSelfPermission(context, name) == PackageManager.PERMISSION_GRANTED

    override suspend fun currentFix(): LocationFix? {
        if (permission() == LocationPermission.NONE) throw SecurityException("Location permission unavailable")
        val locationManager = manager ?: return null
        val providers = providerNames.filter { runCatching { locationManager.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) return null
        var best: LocationFix? = null
        // Leave time for the caller to receive an imprecise result before its overall deadline.
        withTimeoutOrNull(LocationPolicy.PROVIDER_TIMEOUT_MILLIS) {
            coroutineScope {
                val results = Channel<LocationFix?>(providers.size)
                val requests = providers.map { provider -> launch {
                    results.send(oneFix(locationManager, provider)?.let { location ->
                        LocationFix(location.latitude, location.longitude,
                            if (location.hasAccuracy()) location.accuracy.toDouble() else Double.NaN,
                            location.elapsedRealtimeNanos)
                    })
                } }
                try {
                    repeat(providers.size) {
                        val next = results.receive()
                        if (next != null) {
                            // Prefer a usable fix, then accuracy, without accepting stale data over fresh data.
                            val now = android.os.SystemClock.elapsedRealtimeNanos()
                            if (LocationRules.issue(next, permission(), now) == null) { best = next; return@coroutineScope }
                            if (best == null || (next.elapsedRealtimeNanos >= best!!.elapsedRealtimeNanos &&
                                    next.accuracyMeters < best!!.accuracyMeters)) best = next
                        }
                    }
                } finally { requests.forEach { it.cancel() }; results.close() }
            }
        }
        return best
    }

    @SuppressLint("MissingPermission") // Runtime checks above; revocation propagates to the ViewModel.
    private suspend fun oneFix(manager: LocationManager, provider: String): Location? = suspendCancellableCoroutine { continuation ->
        val signal = CancellationSignal()
        continuation.invokeOnCancellation { signal.cancel() }
        try {
            LocationManagerCompat.getCurrentLocation(manager, provider, signal, ContextCompat.getMainExecutor(context)) {
                if (continuation.isActive) continuation.resume(it)
            }
        } catch (error: SecurityException) { if (continuation.isActive) continuation.resumeWithException(error) }
        catch (_: IllegalArgumentException) { if (continuation.isActive) continuation.resume(null) }
    }
}
