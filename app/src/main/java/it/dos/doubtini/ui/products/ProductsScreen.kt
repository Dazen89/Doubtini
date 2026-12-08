package it.dos.doubtini.ui.products

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.ScreenContent

@Composable
fun ProductsScreen() {
    ScreenContent {
        Text(stringResource(R.string.products_description),
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EmptyState(R.drawable.ic_products, stringResource(R.string.products_empty_title),
            stringResource(R.string.products_empty_description))
    }
}
