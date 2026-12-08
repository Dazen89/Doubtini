package it.dos.doubtini.domain

import java.util.UUID

object DataValidation {
    fun id(value: String) {
        require(runCatching { UUID.fromString(value).toString() == value }.getOrDefault(false)) {
            "Invalid UUID"
        }
    }

    private fun timestamps(createdAt: Long, updatedAt: Long) {
        require(updatedAt >= createdAt) { "Invalid timestamps" }
    }

    private fun optional(value: String?) = value?.trim()?.takeIf { it.isNotEmpty() }

    fun product(value: Product): Product {
        id(value.id)
        timestamps(value.createdAt, value.updatedAt)
        val p = value.copy(
            name = value.name.trim(), producer = optional(value.producer),
            ingredients = optional(value.ingredients), vintage = optional(value.vintage),
            productSubtype = optional(value.productSubtype), style = optional(value.style),
            aging = optional(value.aging), notes = optional(value.notes),
        )
        require(p.name.isNotBlank()) { "Product name is required" }
        val allowed = when (p.category) {
            ProductCategory.COCKTAIL -> setOf("ingredients")
            ProductCategory.WINE -> setOf("producer", "vintage", "productSubtype")
            ProductCategory.BEER -> setOf("producer", "style")
            ProductCategory.SPIRIT -> setOf("producer", "aging")
            ProductCategory.NON_ALCOHOLIC -> setOf("producer", "productSubtype")
            ProductCategory.OTHER -> setOf("notes")
        }
        val fields = mapOf(
            "producer" to p.producer, "ingredients" to p.ingredients, "vintage" to p.vintage,
            "productSubtype" to p.productSubtype, "style" to p.style,
            "aging" to p.aging, "notes" to p.notes,
        )
        require(fields.all { (key, field) -> field == null || key in allowed }) {
            "Product attributes do not match category"
        }
        return p
    }

    fun venue(value: Venue): Venue {
        id(value.id)
        timestamps(value.createdAt, value.updatedAt)
        require(value.name.isNotBlank()) { "Venue name is required" }
        val lat = value.latitude
        val lon = value.longitude
        require((lat == null && lon == null) ||
            (lat != null && lon != null && lat.isFinite() && lon.isFinite() &&
                lat in -90.0..90.0 && lon in -180.0..180.0)) { "Invalid coordinates" }
        return value.copy(name = value.name.trim())
    }

    fun experience(value: Experience): Experience {
        id(value.id)
        id(value.productId)
        value.venueId?.let(::id)
        timestamps(value.createdAt, value.updatedAt)
        require(value.rating in 2..10) { "Rating must be between 2 and 10 half-stars" }
        require(value.priceCents == null || value.priceCents >= 0) { "Invalid price" }
        require(value.photoPath == null || ManagedPhoto.isValidName(value.photoPath)) { "Invalid photo reference" }
        // consumedAt is intentionally independent from insertion/update time.
        return value.copy(notes = optional(value.notes))
    }
}
