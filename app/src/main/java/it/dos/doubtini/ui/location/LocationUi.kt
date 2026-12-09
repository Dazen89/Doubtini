package it.dos.doubtini.ui.location

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import it.dos.doubtini.R
import it.dos.doubtini.domain.GeoStatus

@Composable
fun BindForegroundLocation(model: GeolocationViewModel) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, model) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) model.onForeground()
            if (event == Lifecycle.Event.ON_STOP) model.onBackground()
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) model.onForeground()
        onDispose { owner.lifecycle.removeObserver(observer); model.onBackground() }
    }
}

@Composable
fun rememberLocationPermissionRequest(onResult: () -> Unit): () -> Unit {
    val current by rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { current() }
    return { launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }
}

@Composable
fun AndroidPermissionSettings() {
    val context = LocalContext.current
    TextButton(onClick = {
        runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"))) }
    }, modifier = Modifier.testTag("android_location_settings")) { Text(stringResource(R.string.geo_android_settings)) }
}

fun GeoStatus.messageResource() = when (this) {
    GeoStatus.DISABLED -> R.string.geo_disabled
    GeoStatus.CHECKING -> R.string.geo_checking
    GeoStatus.PERMISSION_REQUIRED -> R.string.geo_permission_required
    GeoStatus.DENIED -> R.string.geo_denied
    GeoStatus.APPROXIMATE -> R.string.geo_approximate
    GeoStatus.IMPRECISE -> R.string.geo_imprecise
    GeoStatus.STALE -> R.string.geo_stale
    GeoStatus.UNAVAILABLE -> R.string.geo_unavailable
    GeoStatus.NO_CANDIDATES -> R.string.geo_no_candidates
    GeoStatus.SINGLE -> R.string.geo_single
    GeoStatus.MULTIPLE -> R.string.geo_multiple
    GeoStatus.SELECTED -> R.string.geo_selected
    GeoStatus.PAUSED -> R.string.geo_paused
}
