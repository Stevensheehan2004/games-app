package utils

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Year

class UtilsTest {

    @Nested
    inner class NumberUtilityTests {

        @Test
        fun `isBetween returns true for a value inside the range`() {
            assertTrue(isBetween(5, 1, 10))
        }

        @Test
        fun `isBetween includes the boundaries`() {
            assertTrue(isBetween(1, 1, 10))
            assertTrue(isBetween(10, 1, 10))
        }

        @Test
        fun `isBetween returns false below the range`() {
            assertFalse(isBetween(0, 1, 10))
        }

        @Test
        fun `isBetween returns false above the range`() {
            assertFalse(isBetween(11, 1, 10))
        }

        @Test
        fun `isBetween works with doubles`() {
            assertTrue(isBetween(7.5, 0.0, 10.0))
            assertFalse(isBetween(10.1, 0.0, 10.0))
        }

        @Test
        fun `isNonNegative accepts zero and positive numbers`() {
            assertTrue(isNonNegative(0))
            assertTrue(isNonNegative(5))
            assertTrue(isNonNegative(0.0))
            assertTrue(isNonNegative(2.5))
        }

        @Test
        fun `isNonNegative rejects negative numbers`() {
            assertFalse(isNonNegative(-1))
            assertFalse(isNonNegative(-0.5))
        }
    }

    @Nested
    inner class ValidateGameTests {

        @Test
        fun `findValidGenre returns the genre for an exact match`() {
            assertEquals("Action", findValidGenre("Action"))
        }

        @Test
        fun `findValidGenre ignores case and returns the standard name`() {
            assertEquals("Puzzle", findValidGenre("puzzle"))
        }

        @Test
        fun `findValidGenre trims surrounding spaces`() {
            assertEquals("Racing", findValidGenre("  Racing "))
        }

        @Test
        fun `findValidGenre returns null for an unknown genre`() {
            assertNull(findValidGenre("Horror"))
        }

        @Test
        fun `isValidAgeRating accepts E T and M in either case`() {
            assertTrue(isValidAgeRating('E'))
            assertTrue(isValidAgeRating('t'))
            assertTrue(isValidAgeRating('M'))
        }

        @Test
        fun `isValidAgeRating rejects other letters`() {
            assertFalse(isValidAgeRating('X'))
            assertFalse(isValidAgeRating('5'))
        }

        @Test
        fun `isValidReleaseYear accepts years in range`() {
            assertTrue(isValidReleaseYear(1970))
            assertTrue(isValidReleaseYear(2020))
            assertTrue(isValidReleaseYear(Year.now().value))
        }

        @Test
        fun `isValidReleaseYear rejects years before 1970 and in the future`() {
            assertFalse(isValidReleaseYear(1969))
            assertFalse(isValidReleaseYear(Year.now().value + 1))
        }
    }
}