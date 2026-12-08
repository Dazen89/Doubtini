package it.dos.doubtini.ui.experience

import it.dos.doubtini.domain.*
import org.junit.Assert.*
import org.junit.Test

class ExperienceFormRulesTest {
    private val product = Product("Vino sintetico", ProductCategory.WINE, producer = "Produttore fittizio")
    private val venue = Venue("Locale sintetico")
    private fun valid() = ExperienceDraft(productQuery = product.name, selectedProductId = product.id, rating = 9)
    private fun validate(draft: ExperienceDraft, original: Experience? = null) =
        ExperienceFormRules.validate(draft, listOf(product), listOf(venue), original)

    @Test fun noRatingOrProductIsPreselected() {
        val draft = ExperienceDraft()
        assertNull(draft.rating)
        assertEquals(draft.startedAt, draft.consumedAt)
        assertEquals(setOf(EditorIssue.PRODUCT, EditorIssue.RATING), validate(draft).errors)
    }
    @Test fun newProductRequiresNameAndExplicitCategory() {
        assertTrue(EditorIssue.CATEGORY in validate(valid().copy(selectedProductId = null, createProduct = true)).errors)
        assertTrue(EditorIssue.PRODUCT in validate(valid().copy(productQuery = "  ", createProduct = true,
            category = ProductCategory.WINE)).errors)
    }
    @Test fun allNineHalfStarRatingsAndNoOtherValuesAreAccepted() {
        (2..10).forEach { assertNotNull(validate(valid().copy(rating = it)).command) }
        listOf(-1, 0, 1, 11).forEach { assertTrue(EditorIssue.RATING in validate(valid().copy(rating = it)).errors) }
    }
    @Test fun existingProductDoesNotRequestOrOverwriteItsIdentity() {
        val command = validate(valid().copy(producer = "non applicare", ingredients = "non applicare")).command!!
        assertNull(command.newProduct)
        assertEquals(product.id, command.experience.productId)
    }
    @Test fun categoryFieldsAreOptionalAndOnlyRelevantFieldsArePersisted() {
        ProductCategory.entries.forEach { category ->
            val draft = valid().copy(createProduct = true, selectedProductId = null, category = category,
                producer = "Fittizio", ingredients = "Ingredienti sintetici", vintage = "2024", subtype = "Tipo",
                style = "Stile", aging = "Età", productNotes = "Nota")
            val value = validate(draft).command!!.newProduct!!
            assertEquals(category == ProductCategory.COCKTAIL, value.ingredients != null)
            assertEquals(category == ProductCategory.WINE, value.vintage != null)
            assertEquals(category == ProductCategory.BEER, value.style != null)
            assertEquals(category == ProductCategory.SPIRIT, value.aging != null)
            assertEquals(category == ProductCategory.OTHER, value.notes != null)
            assertEquals(category in setOf(ProductCategory.WINE, ProductCategory.NON_ALCOHOLIC), value.productSubtype != null)
        }
    }
    @Test fun venueCanBeAbsentExistingOrExplicitlyNewAndHomonymsStaySeparate() {
        assertNull(validate(valid()).command!!.experience.venueId)
        assertEquals(venue.id, validate(valid().copy(venueQuery = venue.name, selectedVenueId = venue.id))
            .command!!.experience.venueId)
        val command = validate(valid().copy(venueQuery = venue.name, createVenue = true)).command!!
        assertNotEquals(venue.id, command.newVenue!!.id)
        assertNull(command.newVenue.latitude)
        assertTrue(EditorIssue.VENUE in validate(valid().copy(venueQuery = "non selezionato")).errors)
    }
    @Test fun autocompleteIsPartialCaseInsensitiveAndIncludesProducerWithoutMergingHomonyms() {
        val sameName = product.copy(id = java.util.UUID.randomUUID().toString())
        assertEquals(2, ExperienceFormRules.productSuggestions("SINTET", listOf(product, sameName)).size)
        assertEquals(listOf(product), ExperienceFormRules.productSuggestions("FITTIZIO", listOf(product)))
        assertEquals(listOf(venue), ExperienceFormRules.venueSuggestions("SINTET", listOf(venue)))
        assertTrue(ExperienceFormRules.productSuggestions(" ", listOf(product)).isEmpty())
    }
    @Test fun pricesUseExactCentsAndRejectAmbiguousOrOverflowingInputs() {
        assertNull(ExperienceFormRules.parsePrice(" "))
        mapOf("0" to 0L, "4,5" to 450L, "4.50" to 450L, "12" to 1200L,
            "92233720368547758,07" to Long.MAX_VALUE).forEach { (text, cents) ->
            assertEquals(cents, ExperienceFormRules.parsePrice(text))
            assertEquals(cents, ExperienceFormRules.parsePrice(ExperienceFormRules.formatPrice(cents)))
        }
        listOf("-1", "1,234", "1.000,00", "1e2", "NaN", "92233720368547758,08").forEach {
            assertTrue(EditorIssue.PRICE in validate(valid().copy(price = it)).errors)
        }
    }
    @Test fun commandKeepsStableIdsAndOriginalCreationPhotoAndVersionOnEdit() {
        val draft = valid().copy(createProduct = true, category = ProductCategory.BEER,
            createVenue = true, venueQuery = "Nuovo sintetico", notes = "Nota fittizia")
        assertEquals(validate(draft).command, validate(draft).command)
        val old = Experience(productId = product.id, rating = 6, consumedAt = 1234,
            createdAt = 100, updatedAt = 200, photoPath = java.util.UUID.randomUUID().toString() + ".jpg")
        val updated = validate(valid().copy(experienceId = old.id), old).command!!.experience
        assertEquals(old.createdAt, updated.createdAt)
        assertEquals(old.updatedAt, updated.updatedAt)
        assertEquals(old.photoPath, updated.photoPath)
    }
    @Test fun photosRequireManagedNamesRatherThanPathsOrUris() {
        listOf("../a.jpg", "content://image", "/photo.jpg", "synthetic.jpg").forEach {
            assertTrue(EditorIssue.PHOTO in validate(valid().copy(photoAction = DraftPhotoAction.REPLACE,
                stagedPhotoName = it)).errors)
        }
        val draft = valid().copy(photoAction = DraftPhotoAction.REPLACE,
            stagedPhotoName = java.util.UUID.randomUUID().toString() + ".jpg")
        assertTrue(validate(draft).command!!.photoChange is PhotoChange.Replace)
    }
}
