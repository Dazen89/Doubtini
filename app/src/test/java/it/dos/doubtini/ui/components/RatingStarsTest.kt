package it.dos.doubtini.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class RatingStarsTest {
    @Test fun noRatingHasNoFilledStars() {
        repeat(5) { assertEquals(0f, starFraction(null, it)) }
    }
    @Test fun everySelectableHalfStepHasTheExactVisualValue() {
        (2..10).forEach { value ->
            val fills = (0..4).map { starFraction(value / 2.0, it) }
            assertEquals(value / 2f, fills.sum())
            if (value % 2 == 1) assertEquals(.5f, fills[value / 2])
        }
    }
    @Test fun averagesKeepTheirFractionWithoutChangingTheStoredRating() {
        assertEquals(.25f, starFraction(4.25, 4))
        assertEquals(1f, starFraction(5.0, 4))
    }
}
