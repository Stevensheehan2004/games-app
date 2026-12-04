package utils

import java.time.Year

val validGenres = listOf("Action", "Puzzle", "Racing", "Platformer", "Strategy")

val validAgeRatings = listOf('E', 'T', 'M')

fun findValidGenre(genre: String): String? =
    validGenres.find { it.equals(genre.trim(), ignoreCase = true) }

fun isValidAgeRating(rating: Char): Boolean = rating.uppercaseChar() in validAgeRatings

fun isValidReleaseYear(year: Int): Boolean = isBetween(year, 1970, Year.now().value)