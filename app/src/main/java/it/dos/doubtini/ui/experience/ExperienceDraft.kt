package it.dos.doubtini.ui.experience

import it.dos.doubtini.domain.*
import java.math.BigDecimal
import java.util.UUID

enum class DraftPhotoAction { KEEP, REMOVE, REPLACE }
enum class EditorIssue { PRODUCT, CATEGORY, RATING, VENUE, PRICE, PHOTO, LOAD, SAVE, CONFLICT, NOT_FOUND }
enum class DraftField {
    PRODUCT_QUERY, VENUE_QUERY, PRODUCER, INGREDIENTS, VINTAGE, SUBTYPE, STYLE, AGING,
    PRODUCT_NOTES, PRICE, NOTES,
}

data class ExperienceDraft(
    val experienceId: String = UUID.randomUUID().toString(),
    val ownerId: String = UUID.randomUUID().toString(),
    val newProductId: String = UUID.randomUUID().toString(),
    val newVenueId: String = UUID.randomUUID().toString(),
    val startedAt: Long = System.currentTimeMillis(),
    val productQuery: String = "",
    val selectedProductId: String? = null,
    val createProduct: Boolean = false,
    val category: ProductCategory? = null,
    val producer: String = "",
    val ingredients: String = "",
    val vintage: String = "",
    val subtype: String = "",
    val style: String = "",
    val aging: String = "",
    val productNotes: String = "",
    val venueQuery: String = "",
    val selectedVenueId: String? = null,
    val createVenue: Boolean = false,
    val venueLatitude: Double? = null,
    val venueLongitude: Double? = null,
    val suggestedVenue: Boolean = false,
    val rating: Int? = null,
    val consumedAt: Long = startedAt,
    val price: String = "",
    val notes: String = "",
    val extraExpanded: Boolean = false,
    val photoAction: DraftPhotoAction = DraftPhotoAction.KEEP,
    val stagedPhotoName: String? = null,
    val dirty: Boolean = false,
)

data class ExperienceCommand(
    val experience: Experience,
    val newProduct: Product?,
    val newVenue: Venue?,
    val photoChange: PhotoChange,
)
data class DraftValidation(val command: ExperienceCommand?, val errors: Set<EditorIssue>)

object ExperienceFormRules {
    fun productSuggestions(query: String, products: List<Product>) = if (query.isBlank()) emptyList()
        else products.filter {
            it.name.contains(query.trim(), ignoreCase = true) ||
                it.producer?.contains(query.trim(), ignoreCase = true) == true
        }

    fun venueSuggestions(query: String, venues: List<Venue>) = if (query.isBlank()) emptyList()
        else venues.filter { it.name.contains(query.trim(), ignoreCase = true) }

    fun parsePrice(input: String): Long? {
        val value = input.trim()
        if (value.isEmpty()) return null
        require(Regex("[0-9]+([,.][0-9]{1,2})?").matches(value)) { "Invalid decimal price" }
        return BigDecimal(value.replace(',', '.')).movePointRight(2).longValueExact()
    }

    fun formatPrice(cents: Long?) = cents?.let {
        BigDecimal.valueOf(it, 2).toPlainString().replace('.', ',')
    }.orEmpty()

    fun validate(
        draft: ExperienceDraft, products: List<Product>, venues: List<Venue>, original: Experience?,
    ): DraftValidation {
        val errors = mutableSetOf<EditorIssue>()
        val selected = products.firstOrNull { it.id == draft.selectedProductId }
        if (draft.createProduct) {
            if (draft.productQuery.isBlank()) errors.add(EditorIssue.PRODUCT)
            if (draft.category == null) errors.add(EditorIssue.CATEGORY)
        } else if (selected == null) errors.add(EditorIssue.PRODUCT)
        if (draft.rating == null || draft.rating !in 2..10) errors.add(EditorIssue.RATING)
        val selectedVenue = venues.firstOrNull { it.id == draft.selectedVenueId }
        if (draft.createVenue && ((draft.venueLatitude == null) != (draft.venueLongitude == null) ||
                (draft.venueLatitude != null && !LocationRules.validCoordinates(draft.venueLatitude, draft.venueLongitude!!)))) {
            errors.add(EditorIssue.VENUE)
        }
        if ((draft.createVenue && draft.venueQuery.isBlank()) ||
            (!draft.createVenue && draft.venueQuery.isNotBlank() && selectedVenue == null)) {
            errors.add(EditorIssue.VENUE)
        }
        val price = try { parsePrice(draft.price) } catch (_: Exception) {
            errors.add(EditorIssue.PRICE); null
        }
        if (draft.photoAction == DraftPhotoAction.REPLACE &&
            (draft.stagedPhotoName == null || !ManagedPhoto.isValidName(draft.stagedPhotoName))) {
            errors.add(EditorIssue.PHOTO)
        }
        if (errors.isNotEmpty()) return DraftValidation(null, errors)
        val category = draft.category
        val newProduct = if (draft.createProduct) Product(
            id = draft.newProductId, name = draft.productQuery, category = category!!,
            producer = draft.producer.takeIf { category in setOf(ProductCategory.WINE, ProductCategory.BEER,
                ProductCategory.SPIRIT, ProductCategory.NON_ALCOHOLIC) },
            ingredients = draft.ingredients.takeIf { category == ProductCategory.COCKTAIL },
            vintage = draft.vintage.takeIf { category == ProductCategory.WINE },
            productSubtype = draft.subtype.takeIf { category in setOf(ProductCategory.WINE, ProductCategory.NON_ALCOHOLIC) },
            style = draft.style.takeIf { category == ProductCategory.BEER },
            aging = draft.aging.takeIf { category == ProductCategory.SPIRIT },
            notes = draft.productNotes.takeIf { category == ProductCategory.OTHER },
            createdAt = draft.startedAt,
        ) else null
        val newVenue = if (draft.createVenue) Venue(
            id = draft.newVenueId, name = draft.venueQuery, createdAt = draft.startedAt,
            latitude = draft.venueLatitude, longitude = draft.venueLongitude,
        ) else null
        val experience = Experience(
            id = draft.experienceId, productId = newProduct?.id ?: selected!!.id,
            venueId = newVenue?.id ?: selectedVenue?.id, consumedAt = draft.consumedAt,
            rating = draft.rating!!, priceCents = price, notes = draft.notes,
            photoPath = original?.photoPath, createdAt = original?.createdAt ?: draft.startedAt,
            updatedAt = original?.updatedAt ?: draft.startedAt,
        )
        val change = when (draft.photoAction) {
            DraftPhotoAction.KEEP -> PhotoChange.Keep
            DraftPhotoAction.REMOVE -> PhotoChange.Remove
            DraftPhotoAction.REPLACE -> PhotoChange.Replace(StagedPhoto(draft.ownerId, draft.stagedPhotoName!!))
        }
        return DraftValidation(ExperienceCommand(experience, newProduct, newVenue, change), emptySet())
    }
}
