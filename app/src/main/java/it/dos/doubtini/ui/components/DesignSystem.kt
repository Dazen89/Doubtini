package it.dos.doubtini.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import it.dos.doubtini.R
import kotlin.math.cos
import kotlin.math.sin

object Space {
    val unit = 4.dp
    val small = 8.dp
    val medium = 16.dp
    val large = 24.dp
}

@Composable
fun BrandLogo(modifier: Modifier = Modifier, full: Boolean = false) {
    val dark = MaterialTheme.colorScheme.background.luminance() < .5f
    val resource = when {
        full && dark -> R.drawable.brand_full_dark
        full -> R.drawable.brand_full
        dark -> R.drawable.brand_horizontal_dark
        else -> R.drawable.brand_horizontal
    }
    Image(painterResource(resource),
        stringResource(R.string.app_name), modifier)
}

@Composable
fun AmberChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true,
    colors: SelectableChipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer),
) {
    FilterChip(selected, onClick, label, modifier.heightIn(min = 48.dp), enabled = enabled,
        leadingIcon = if (selected) { { Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp)) } } else null,
        colors = colors, shape = MaterialTheme.shapes.small,
        border = FilterChipDefaults.filterChipBorder(enabled, selected,
            borderColor = MaterialTheme.colorScheme.outline, selectedBorderColor = MaterialTheme.colorScheme.primary))
}

@Composable
fun AmberButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit) {
    Button(onClick, modifier.heightIn(min = 48.dp), enabled = enabled,
        shape = MaterialTheme.shapes.medium, contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp), content = content)
}

@Composable
fun QuietButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit) {
    OutlinedButton(onClick, modifier.heightIn(min = 48.dp), enabled = enabled,
        shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), content = content)
}

@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(value, onValueChange, modifier, label = { Text(label) }, singleLine = true,
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface))
}

/** Five decorative stars; the enclosing component owns the spoken numeric rating. */
@Composable
fun RatingStars(rating: Double?, modifier: Modifier = Modifier, starSize: Dp = 18.dp) {
    val active = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    Canvas(modifier.width(starSize * 5 + 16.dp).height(starSize).clearAndSetSemantics { }) {
        val side = starSize.toPx()
        repeat(5) { index ->
            val left = index * (side + 4.dp.toPx())
            val path = Path().apply {
                repeat(10) { point ->
                    val angle = -Math.PI / 2 + point * Math.PI / 5
                    val radius = side * if (point % 2 == 0) .47f else .22f
                    val x = left + side / 2 + cos(angle).toFloat() * radius
                    val y = side / 2 + sin(angle).toFloat() * radius
                    if (point == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(path, outline, style = Stroke(width = 1.2.dp.toPx()))
            val fraction = starFraction(rating, index)
            if (fraction > 0) clipRect(left, 0f, left + side * fraction, size.height) { drawPath(path, active) }
        }
    }
}

internal fun starFraction(rating: Double?, index: Int): Float =
    ((rating ?: 0.0) - index).coerceIn(0.0, 1.0).toFloat()

@Composable
fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}
