package it.dos.doubtini.ui.experience

import android.os.Bundle
import it.dos.doubtini.domain.ProductCategory

internal fun ExperienceDraft.toBundle() = Bundle().apply {
    putString("experienceId", experienceId)
    putString("ownerId", ownerId)
    putString("newProductId", newProductId)
    putString("newVenueId", newVenueId)
    putString("productQuery", productQuery)
    putString("selectedProductId", selectedProductId)
    putString("producer", producer)
    putString("ingredients", ingredients)
    putString("vintage", vintage)
    putString("subtype", subtype)
    putString("style", style)
    putString("aging", aging)
    putString("productNotes", productNotes)
    putString("venueQuery", venueQuery)
    putString("selectedVenueId", selectedVenueId)
    venueLatitude?.let { putDouble("venueLatitude", it) }
    venueLongitude?.let { putDouble("venueLongitude", it) }
    putBoolean("suggestedVenue", suggestedVenue)
    putString("price", price)
    putString("notes", notes)
    putString("stagedPhotoName", stagedPhotoName)
    putBoolean("createProduct", createProduct)
    putBoolean("createVenue", createVenue)
    putBoolean("extraExpanded", extraExpanded)
    putBoolean("dirty", dirty)
    putLong("startedAt", startedAt)
    putLong("consumedAt", consumedAt)
    putInt("rating", rating ?: 0)
    putString("category", category?.name)
    putString("photoAction", photoAction.name)
}

internal fun draftFromBundle(bundle: Bundle) = ExperienceDraft(
    experienceId = bundle.getString("experienceId") ?: java.util.UUID.randomUUID().toString(),
    ownerId = bundle.getString("ownerId") ?: java.util.UUID.randomUUID().toString(),
    newProductId = bundle.getString("newProductId") ?: java.util.UUID.randomUUID().toString(),
    newVenueId = bundle.getString("newVenueId") ?: java.util.UUID.randomUUID().toString(),
    productQuery = bundle.getString("productQuery").orEmpty(),
    selectedProductId = bundle.getString("selectedProductId"),
    producer = bundle.getString("producer").orEmpty(),
    ingredients = bundle.getString("ingredients").orEmpty(),
    vintage = bundle.getString("vintage").orEmpty(),
    subtype = bundle.getString("subtype").orEmpty(),
    style = bundle.getString("style").orEmpty(),
    aging = bundle.getString("aging").orEmpty(),
    productNotes = bundle.getString("productNotes").orEmpty(),
    venueQuery = bundle.getString("venueQuery").orEmpty(),
    selectedVenueId = bundle.getString("selectedVenueId"),
    venueLatitude = if (bundle.containsKey("venueLatitude")) bundle.getDouble("venueLatitude") else null,
    venueLongitude = if (bundle.containsKey("venueLongitude")) bundle.getDouble("venueLongitude") else null,
    suggestedVenue = bundle.getBoolean("suggestedVenue"),
    price = bundle.getString("price").orEmpty(),
    notes = bundle.getString("notes").orEmpty(),
    stagedPhotoName = bundle.getString("stagedPhotoName"),
    createProduct = bundle.getBoolean("createProduct"),
    createVenue = bundle.getBoolean("createVenue"),
    extraExpanded = bundle.getBoolean("extraExpanded"),
    dirty = bundle.getBoolean("dirty"),
    startedAt = bundle.getLong("startedAt"),
    consumedAt = bundle.getLong("consumedAt"),
    rating = bundle.getInt("rating").takeIf { it in 2..10 },
    category = bundle.getString("category")?.let { runCatching { ProductCategory.valueOf(it) }.getOrNull() },
    photoAction = bundle.getString("photoAction")?.let {
        runCatching { DraftPhotoAction.valueOf(it) }.getOrDefault(DraftPhotoAction.KEEP)
    } ?: DraftPhotoAction.KEEP,
)
