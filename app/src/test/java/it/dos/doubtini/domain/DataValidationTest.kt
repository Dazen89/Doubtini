package it.dos.doubtini.domain

import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class DataValidationTest {
    private val product = Product(name = "Bevanda sintetica", category = ProductCategory.WINE)
    private val venue = Venue(name = "Locale sintetico")
    private val experience = Experience(productId = product.id, consumedAt = 1_000L, rating = 7)

    @Test fun generatedIdsAreCanonicalAndDistinct() {
        val another = Product(name = "Bevanda sintetica", category = ProductCategory.WINE)
        assertEquals(product.id, UUID.fromString(product.id).toString())
        assertNotEquals(product.id, another.id)
        assertEquals(product.createdAt, product.updatedAt)
        DataValidation.id(venue.id)
        DataValidation.id(experience.id)
    }

    @Test fun malformedAndNonCanonicalIdsAreRejected() {
        listOf("", "not-an-id", "1-1-1-1-1", "00000000-0000-0000-0000-ABCDEFABCDEF").forEach {
            assertThrows(IllegalArgumentException::class.java) {
                DataValidation.id(it)
            }
        }
    }

    @Test fun everyCategoryNeedsOnlyItsName() {
        ProductCategory.entries.forEach {
            assertEquals(it, DataValidation.product(Product(name = "Sintetica", category = it)).category)
        }
    }

    @Test fun requiredNamesCannotBeWhitespace() {
        listOf("", " ", "\t\n", "\u2003").forEach { blank ->
            assertThrows(IllegalArgumentException::class.java) {
                DataValidation.product(product.copy(name = blank))
            }
            assertThrows(IllegalArgumentException::class.java) {
                DataValidation.venue(venue.copy(name = blank))
            }
        }
    }

    @Test fun namesAndOptionalTextAreNormalized() {
        val result = DataValidation.product(product.copy(name = "  Sintetica  ", producer = " ", vintage = " NV "))
        assertEquals("Sintetica", result.name)
        assertNull(result.producer)
        assertEquals("NV", result.vintage)
        assertEquals("Locale", DataValidation.venue(venue.copy(name = " Locale ")).name)
        assertNull(DataValidation.experience(experience.copy(notes = " ")).notes)
    }

    @Test fun categorySpecificFieldsAreAccepted() {
        val values = listOf(
            Product("Sintetico", ProductCategory.COCKTAIL, ingredients = "Ingredienti sintetici"),
            product.copy(producer = "Produttore sintetico", vintage = "NV", productSubtype = "Rosso"),
            Product("Sintetica", ProductCategory.BEER, producer = "Birrificio sintetico", style = "Stile"),
            Product("Sintetico", ProductCategory.SPIRIT, producer = "Produttore", aging = "Test"),
            Product("Sintetico", ProductCategory.NON_ALCOHOLIC, producer = "Produttore", productSubtype = "Test"),
            Product("Sintetico", ProductCategory.OTHER, notes = "Test"),
        )
        values.forEach { DataValidation.product(it) }
    }

    @Test fun irrelevantCategoryFieldsAreRejected() {
        listOf(product.copy(ingredients = "Test"), product.copy(style = "Test"),
            product.copy(aging = "Test"), product.copy(notes = "Test"),
            Product("Test", ProductCategory.COCKTAIL, producer = "Test")).forEach {
            assertThrows(IllegalArgumentException::class.java) { DataValidation.product(it) }
        }
    }

    @Test fun allNineHalfStarRatingsAreAccepted() {
        (2..10).forEach { assertEquals(it, DataValidation.experience(experience.copy(rating = it)).rating) }
    }

    @Test fun outOfRangeRatingsAreRejected() {
        listOf(Int.MIN_VALUE, 0, 1, 11, Int.MAX_VALUE).forEach {
            assertThrows(IllegalArgumentException::class.java) {
                DataValidation.experience(experience.copy(rating = it))
            }
        }
    }

    @Test fun priceIsOptionalOrNonNegativeIntegerCents() {
        listOf(null, 0L, 123L, Long.MAX_VALUE).forEach {
            assertEquals(it, DataValidation.experience(experience.copy(priceCents = it)).priceCents)
        }
        assertThrows(IllegalArgumentException::class.java) {
            DataValidation.experience(experience.copy(priceCents = -1L))
        }
    }

    @Test fun coordinatesAreOptionalAndBoundaryValuesAreValid() {
        DataValidation.venue(venue)
        DataValidation.venue(venue.copy(latitude = -90.0, longitude = -180.0))
        DataValidation.venue(venue.copy(latitude = 90.0, longitude = 180.0))
        DataValidation.venue(venue.copy(latitude = 0.0, longitude = 0.0))
    }

    @Test fun coordinatesMustBePairedFiniteAndInRange() {
        listOf(venue.copy(latitude = 0.0), venue.copy(longitude = 0.0),
            venue.copy(latitude = 90.1, longitude = 0.0),
            venue.copy(latitude = 0.0, longitude = -180.1),
            venue.copy(latitude = Double.NaN, longitude = 0.0),
            venue.copy(latitude = 0.0, longitude = Double.POSITIVE_INFINITY)).forEach {
            assertThrows(IllegalArgumentException::class.java) { DataValidation.venue(it) }
        }
    }

    @Test fun modificationCannotPrecedeCreation() {
        assertThrows(IllegalArgumentException::class.java) {
            DataValidation.product(product.copy(createdAt = 10L, updatedAt = 9L))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DataValidation.venue(venue.copy(createdAt = 10L, updatedAt = 9L))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DataValidation.experience(experience.copy(createdAt = 10L, updatedAt = 9L))
        }
    }

    @Test fun consumptionTimeIsIndependentFromCreationAndCanBeBackdated() {
        listOf(-1L, 0L, Long.MAX_VALUE).forEach {
            assertEquals(it, DataValidation.experience(experience.copy(consumedAt = it)).consumedAt)
        }
    }

    @Test fun photosUseOnlyManagedNamesAndRejectExternalPaths() {
        val name = UUID.randomUUID().toString() + ".jpg"
        assertEquals(name, DataValidation.experience(experience.copy(photoPath = name)).photoPath)
        listOf("synthetic.jpg", "../$name", "/$name", "content://synthetic/$name", name.uppercase()).forEach {
            assertThrows(IllegalArgumentException::class.java) {
                DataValidation.experience(experience.copy(photoPath = it))
            }
        }
    }
}
