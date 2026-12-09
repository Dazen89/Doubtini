package it.dos.doubtini.ui.browse

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import it.dos.doubtini.domain.*
import it.dos.doubtini.ui.components.EmptyState
import it.dos.doubtini.ui.experience.*
import java.util.Locale

fun formatAverage(value: Double) = String.format(Locale.ITALIAN, "%.1f", value)

@Composable
fun BrowseList(tag: String, reserveActionSpace: Boolean = true, content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxSize().testTag(tag),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp,
                bottom = if (reserveActionSpace) 112.dp else 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
    }
}

@Composable fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

data class MenuChoice<T>(val key: String, val label: String, val value: T)

@Composable
fun <T> ChoiceMenu(label: String, selectedLabel: String, choices: List<MenuChoice<T>>,
    tag: String, enabled: Boolean = true, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled,
            modifier = Modifier.fillMaxWidth().testTag(tag)) { Text("$label: $selectedLabel") }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }, modifier = Modifier.heightIn(max = 360.dp)) {
            choices.forEach { choice ->
                DropdownMenuItem(text = { Text(choice.label) },
                    onClick = { expanded = false; onSelect(choice.value) },
                    modifier = Modifier.testTag("${tag}_${choice.key}"))
            }
        }
    }
}

@Composable
fun CategoryMenu(category: ProductCategory?, onSelect: (ProductCategory?) -> Unit) {
    val choices = listOf(MenuChoice<ProductCategory?>("ALL", stringResource(R.string.all_categories), null)) +
        ProductCategory.entries.map { MenuChoice<ProductCategory?>(it.name, stringResource(it.labelResource()), it) }
    ChoiceMenu(stringResource(R.string.filter_category),
        category?.let { stringResource(it.labelResource()) } ?: stringResource(R.string.all_categories),
        choices, "filter_category", onSelect = onSelect)
}

@Composable
fun RatingSummary(statistics: RatingStatistics, tag: String, context: Boolean = false) {
    Column(Modifier.testTag(tag), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val average = statistics.averageRating
        if (average == null) Text(stringResource(R.string.no_experiences))
        else {
            Text(stringResource(if (context) R.string.context_average else R.string.average_display, formatAverage(average)),
                color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.testTag("${tag}_average"))
            statistics.latestRating?.let {
                Text(stringResource(if (context) R.string.context_latest else R.string.latest_display, formatAverage(it)),
                    modifier = Modifier.testTag("${tag}_latest"))
            }
        }
        Text(stringResource(R.string.experience_count, statistics.experienceCount), modifier = Modifier.testTag("${tag}_count"))
    }
}

fun ProductContextStatistics.toRatings() = RatingStatistics(experienceCount, averageRating,
    latestExperienceId, latestRating, latestConsumedAt)

@Composable
fun ProductCard(row: ProductOverview, onOpen: () -> Unit) {
    OutlinedCard(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("product_${row.product.id}")) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(row.product.name, style = MaterialTheme.typography.titleMedium)
            Text(listOfNotNull(stringResource(row.product.category.labelResource()), row.product.producer).joinToString(" · "))
            RatingSummary(row.statistics, "product_${row.product.id}_statistics")
        }
    }
}

@Composable
fun VenueCard(row: VenueOverview, nearby: Boolean = false, onOpen: () -> Unit) {
    OutlinedCard(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("venue_${row.venue.id}")) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(row.venue.name, style = MaterialTheme.typography.titleMedium)
            if (nearby) Text(stringResource(R.string.geo_nearby))
            Text(stringResource(R.string.experience_count, row.statistics.experienceCount))
            Text(stringResource(R.string.venue_product_count, row.statistics.productCount))
        }
    }
}

private data class ThumbnailState(val loading: Boolean = true, val bitmap: Bitmap? = null)

@Composable
fun ExperienceCard(row: ExperienceEntry, model: BrowseViewModel, onOpen: () -> Unit) {
    OutlinedCard(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("diary_entry_${row.experience.id}")) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val name = row.experience.photoPath
            if (name != null) {
                val thumbnail by produceState(ThumbnailState(), name, model) {
                    value = ThumbnailState(loading = false, bitmap = model.thumbnail(name))
                }
                Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                    when {
                        thumbnail.loading -> CircularProgressIndicator(Modifier.size(24.dp))
                        thumbnail.bitmap != null -> Image(thumbnail.bitmap!!.asImageBitmap(),
                            stringResource(R.string.photo_thumbnail), Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop)
                        else -> Icon(painterResource(categoryIcon(row.product.category)),
                            stringResource(R.string.photo_thumbnail_unavailable), Modifier.size(32.dp))
                    }
                }
            } else Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(painterResource(categoryIcon(row.product.category)), stringResource(row.product.category.labelResource()))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(row.product.name, style = MaterialTheme.typography.titleMedium)
                Text(row.venue?.name ?: stringResource(R.string.no_venue))
                Text(formatConsumption(row.experience.consumedAt))
                Text(stringResource(R.string.rating_display, formatRating(row.experience.rating)),
                    color = MaterialTheme.colorScheme.tertiary)
                row.experience.notes?.let { Text(it, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                if (name != null) Text(stringResource(R.string.entry_with_photo))
            }
        }
    }
}

fun categoryIcon(category: ProductCategory) = when (category) {
    ProductCategory.WINE -> R.drawable.ic_products
    ProductCategory.COCKTAIL -> R.drawable.ic_cocktail
    ProductCategory.BEER -> R.drawable.ic_beer
    ProductCategory.SPIRIT -> R.drawable.ic_spirit
    ProductCategory.NON_ALCOHOLIC -> R.drawable.ic_non_alcoholic
    ProductCategory.OTHER -> R.drawable.ic_other_drink
}

@Composable
fun NoResults(onReset: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmptyState(R.drawable.ic_diary, stringResource(R.string.no_results_title), stringResource(R.string.no_results_description))
        TextButton(onClick = onReset, modifier = Modifier.testTag("reset_filters")) { Text(stringResource(R.string.reset_filters)) }
    }
}

@Composable
fun ProductInformation(product: Product) {
    Text(product.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.testTag("catalog_product_name"))
    Text(stringResource(product.category.labelResource()), style = MaterialTheme.typography.titleMedium)
    val fields = listOf(
        (if (product.category == ProductCategory.BEER) R.string.brewery_label else R.string.producer_label) to product.producer,
        R.string.ingredients_label to product.ingredients, R.string.vintage_label to product.vintage,
        R.string.subtype_label to product.productSubtype, R.string.style_label to product.style,
        R.string.aging_label to product.aging, R.string.product_notes_label to product.notes)
    fields.forEach { (label, value) -> if (value != null) Text("${stringResource(label)}: $value") }
}
