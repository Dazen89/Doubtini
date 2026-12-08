package it.dos.doubtini.ui.experience

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.ScreenContent

@Composable
fun NewExperienceScreen(onBack: () -> Unit) {
    ScreenContent(reserveActionSpace = false) {
        EmptyState(
            R.drawable.ic_add,
            stringResource(R.string.experience_empty_title),
            stringResource(R.string.experience_empty_description),
        )
        Text(
            stringResource(R.string.experience_unavailable),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.return_to_section))
        }
    }
}
