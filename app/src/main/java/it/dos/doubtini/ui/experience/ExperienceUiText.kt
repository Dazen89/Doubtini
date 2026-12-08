package it.dos.doubtini.ui.experience

import androidx.annotation.StringRes
import it.dos.doubtini.R
import it.dos.doubtini.domain.ProductCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@StringRes
fun ProductCategory.labelResource(): Int = when (this) {
    ProductCategory.COCKTAIL -> R.string.category_cocktail
    ProductCategory.WINE -> R.string.category_wine
    ProductCategory.BEER -> R.string.category_beer
    ProductCategory.SPIRIT -> R.string.category_spirit
    ProductCategory.NON_ALCOHOLIC -> R.string.category_non_alcoholic
    ProductCategory.OTHER -> R.string.category_other
}

@StringRes
fun EditorIssue.messageResource(): Int = when (this) {
    EditorIssue.PRODUCT -> R.string.error_product
    EditorIssue.CATEGORY -> R.string.error_category
    EditorIssue.RATING -> R.string.error_rating
    EditorIssue.VENUE -> R.string.error_venue
    EditorIssue.PRICE -> R.string.error_price
    EditorIssue.PHOTO -> R.string.error_photo
    EditorIssue.LOAD -> R.string.error_load
    EditorIssue.SAVE -> R.string.error_save
    EditorIssue.CONFLICT -> R.string.error_conflict
    EditorIssue.NOT_FOUND -> R.string.error_not_found
}

fun formatRating(rating: Int) = if (rating % 2 == 0) (rating / 2).toString() else "${rating / 2},5"
fun formatConsumption(value: Long) = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALIAN).format(Date(value))
fun formatDate(value: Long) = SimpleDateFormat("dd/MM/yyyy", Locale.ITALIAN).format(Date(value))
fun formatTime(value: Long) = SimpleDateFormat("HH:mm", Locale.ITALIAN).format(Date(value))
