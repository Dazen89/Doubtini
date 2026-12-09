package it.dos.doubtini.ui.products

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.domain.ProductSort
import it.dos.doubtini.ui.browse.*
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.components.*

@Composable
fun ProductsScreen(state: BrowseState, model: BrowseViewModel, onOpen: (String) -> Unit) {
    BrowseList("products_list") {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.products_description), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SearchField(state.criteria.productQuery,
                    onValueChange = { value -> model.change { it.copy(productQuery = value) } },
                    label = stringResource(R.string.search_products),
                    modifier = Modifier.fillMaxWidth().testTag("product_search"))
                CategoryChips(state.criteria.category) { value -> model.change { it.copy(category = value) } }
                val sorts = listOf(MenuChoice("NAME", stringResource(R.string.sort_name), ProductSort.NAME),
                    MenuChoice("AVERAGE", stringResource(R.string.sort_average), ProductSort.AVERAGE),
                    MenuChoice("COUNT", stringResource(R.string.sort_count), ProductSort.COUNT))
                ChoiceMenu(stringResource(R.string.sort_label), sorts.first { it.value == state.criteria.sort }.label,
                    sorts, "product_sort") { value -> model.change { it.copy(sort = value) } }
            }
        }
        if (state.index.products.isEmpty()) item {
            EmptyState(R.drawable.ic_products, stringResource(R.string.products_empty_title),
                stringResource(R.string.products_empty_description))
        } else if (state.products.isEmpty()) item {
            NoResults { model.change { it.copy(productQuery = "", category = null, sort = ProductSort.NAME) } }
        } else items(state.products, key = { it.product.id }) { row -> ProductCard(row, state.productPhotos[row.product.id], model) { onOpen(row.product.id) } }
    }
}
