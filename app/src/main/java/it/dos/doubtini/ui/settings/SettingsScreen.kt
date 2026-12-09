package it.dos.doubtini.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.ScreenContent
import it.dos.doubtini.ui.theme.ThemeMode
import it.dos.doubtini.ui.location.*
import it.dos.doubtini.domain.GeoStatus

@Composable
fun SettingsScreen(themeMode: ThemeMode, onThemeModeChange: (ThemeMode) -> Unit,
    geoState: GeolocationState = GeolocationState(), onRecognitionChange: (Boolean) -> Unit = {},
    onPermission: () -> Unit = {}, onRetryPreferences: () -> Unit = {}) {
    ScreenContent(reserveActionSpace = false) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.theme_title), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.theme_description),
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.selectableGroup().padding(vertical = 8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .selectable(
                                selected = mode == themeMode,
                                role = Role.RadioButton,
                                onClick = { onThemeModeChange(mode) },
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == themeMode, onClick = null)
                        Text(
                            stringResource(when (mode) {
                                ThemeMode.SYSTEM -> R.string.theme_system
                                ThemeMode.LIGHT -> R.string.theme_light
                                ThemeMode.DARK -> R.string.theme_dark
                            }),
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.geo_title), style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.geo_switch), modifier = Modifier.weight(1f))
                val description = stringResource(R.string.geo_switch)
                Switch(checked = geoState.enabled == true, onCheckedChange = onRecognitionChange,
                    enabled = geoState.enabled != null && !geoState.savingPreference && !geoState.preferenceError,
                    modifier = Modifier.testTag("recognition_switch").semantics { contentDescription = description })
            }
            Text(stringResource(R.string.geo_privacy))
            if (geoState.preferenceError) {
                Text(stringResource(R.string.geo_preference_error), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onRetryPreferences) { Text(stringResource(R.string.retry_action)) }
            } else if (geoState.enabled == true) {
                Text(stringResource(geoState.status.messageResource()))
                if (geoState.status in setOf(GeoStatus.PERMISSION_REQUIRED, GeoStatus.DENIED, GeoStatus.APPROXIMATE)) {
                    TextButton(onClick = onPermission, modifier = Modifier.testTag("grant_location_permission")) {
                        Text(stringResource(R.string.geo_grant_permission))
                    }
                    AndroidPermissionSettings()
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.about_title), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() })
            Text(stringResource(R.string.app_version_label, stringResource(R.string.app_version)))
            Text(stringResource(R.string.local_storage_description),
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
