package it.dos.doubtini.ui.browse

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import it.dos.doubtini.ui.components.*
import it.dos.doubtini.ui.experience.*
import java.util.Locale

fun formatAverage(value: Double) = String.format(Locale.ITALIAN, "%.1f", value)

@Composable
fun BrowseList(tag: String, content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxSize().testTag(tag),
            contentPadding = PaddingValues(start = Space.medium, end = Space.medium, top = Space.medium, bottom = Space.large),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable fun SectionHeading(text: String) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).semantics { heading() })
        Box(Modifier.size(24.dp, 1.dp).background(MaterialTheme.colorScheme.primary))
    }
}

data class MenuChoice<T>(val key: String, val label: String, val value: T)

@Composable
fun CategoryChips(category: ProductCategory?, onSelect: (ProductCategory?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("category_chips")) {
        item { AmberChip(selected = category == null, onClick = { onSelect(null) },
            label = { Text(stringResource(R.string.all_categories)) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("category_chip_ALL")) }
        items(ProductCategory.entries) { item ->
            AmberChip(selected = category == item, onClick = { onSelect(item) },
                label = { Text(stringResource(item.labelResource())) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("category_chip_${item.name}"))
        }
    }
}

@Composable
fun <T> ChoiceMenu(label: String, selectedLabel: String, choices: List<MenuChoice<T>>,
    tag: String, enabled: Boolean = true, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        QuietButton(onClick = { expanded = true }, enabled = enabled,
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
            RatingStars(average)
            Text(stringResource(if (context) R.string.context_average else R.string.average_display, formatAverage(average)),
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag("${tag}_average"))
            statistics.latestRating?.let {
                Text(stringResource(if (context) R.string.context_latest else R.string.latest_display, formatAverage(it)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("${tag}_latest"))
            }
        }
        Text(stringResource(R.string.experience_count, statistics.experienceCount), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("${tag}_count"))
    }
}

fun ProductContextStatistics.toRatings() = RatingStatistics(experienceCount, averageRating,
    latestExperienceId, latestRating, latestConsumedAt)

@Composable
fun ProductCard(row: ProductOverview, photo: String? = null, model: BrowseViewModel? = null, onOpen: () -> Unit) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("product_${row.product.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DrinkThumbnail(photo, row.product.category, model)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(row.product.name, style = MaterialTheme.typography.titleMedium)
            Text(listOfNotNull(stringResource(row.product.category.labelResource()), row.product.producer).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            RatingSummary(row.statistics, "product_${row.product.id}_statistics")
            }
        }
    }
}

@Composable
fun VenueCard(row: VenueOverview, nearby: Boolean = false, onOpen: () -> Unit) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("venue_${row.venue.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(painterResource(R.drawable.ic_venues), null, Modifier.padding(14.dp).size(28.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(row.venue.name, style = MaterialTheme.typography.titleMedium)
            if (nearby) Text(stringResource(R.string.geo_nearby), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            Text(stringResource(R.string.experience_count, row.statistics.experienceCount), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.venue_product_count, row.statistics.productCount), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private data class ThumbnailState(val loading: Boolean = true, val bitmap: Bitmap? = null)

@Composable
fun DrinkThumbnail(name: String?, category: ProductCategory, model: BrowseViewModel?, modifier: Modifier = Modifier.size(64.dp),
    contentScale: ContentScale = ContentScale.Crop) {
    val thumbnail by produceState(ThumbnailState(loading = name != null), name, model) {
        value = ThumbnailState(loading = false, bitmap = if (name != null) model?.thumbnail(name) else null)
    }
    Box(modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
        when {
            thumbnail.loading -> CircularProgressIndicator(Modifier.size(24.dp))
            thumbnail.bitmap != null -> Image(thumbnail.bitmap!!.asImageBitmap(), stringResource(R.string.photo_thumbnail),
                Modifier.fillMaxSize(), contentScale = contentScale)
            else -> Icon(painterResource(categoryIcon(category)),
                stringResource(if (name != null) R.string.photo_thumbnail_unavailable else category.labelResource()),
                Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ExperienceCard(row: ExperienceEntry, model: BrowseViewModel, hero: Boolean = false, onOpen: () -> Unit) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("diary_entry_${row.experience.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val name = row.experience.photoPath
            DrinkThumbnail(name, row.product.category, model, Modifier.width(if (hero) 104.dp else 64.dp).height(if (hero) 152.dp else 80.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(row.product.name, style = if (hero) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium)
                Text(row.venue?.name ?: stringResource(R.string.no_venue), style = MaterialTheme.typography.bodyMedium)
                Text(formatConsumption(row.experience.consumedAt), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                RatingStars(row.experience.rating / 2.0)
                Text(stringResource(R.string.rating_display, formatRating(row.experience.rating)),
                    color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                row.experience.notes?.let { Text(it, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                if (name != null) Text(stringResource(R.string.entry_with_photo), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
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
