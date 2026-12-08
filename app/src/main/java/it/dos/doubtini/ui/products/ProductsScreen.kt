package it.dos.doubtini.ui.products

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import it.dos.doubtini.R
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.ScreenContent

@Composable
fun ProductsScreen(hasProducts: Boolean = false, onOpenDiary: () -> Unit = {}) {
    ScreenContent {
        Text(stringResource(R.string.products_description),
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        EmptyState(R.drawable.ic_products,
            stringResource(if (hasProducts) R.string.product_archive_title else R.string.products_empty_title),
            stringResource(if (hasProducts) R.string.product_archive_description else R.string.products_empty_description))
        if (hasProducts) OutlinedButton(onClick = onOpenDiary) { Text(stringResource(R.string.diary_open)) }
    }
}
