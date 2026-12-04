package utils

fun readNonNegativeDouble(prompt: String = ""): Double {
    while (true) {
        val value = readNextDouble(prompt)
        if (isNonNegative(value)) return value
        println("Please enter a value of 0 or more.")
    }
}

fun readNonNegativeInt(prompt: String = ""): Int {
    while (true) {
        val value = readNextInt(prompt)
        if (isNonNegative(value)) return value
        println("Please enter a value of 0 or more.")
    }
}

fun readValidGenre(prompt: String = ""): String {
    while (true) {
        val genre = findValidGenre(readNextLine(prompt))
        if (genre != null) return genre
        println("Genre must be one of: ${validGenres.joinToString(", ")}")
    }
}

fun readValidRating(prompt: String = ""): Double {
    while (true) {
        val value = readNextDouble(prompt)
        if (isBetween(value, 0.0, 10.0)) return value
        println("Rating must be between 0 and 10.")
    }
}

fun readValidAgeRating(prompt: String = ""): Char {
    while (true) {
        val value = readNextChar(prompt)
        if (isValidAgeRating(value)) return value.uppercaseChar()
        println("Age rating must be one of: ${validAgeRatings.joinToString(", ")}")
    }
}

fun readValidYear(prompt: String = ""): Int {
    while (true) {
        val value = readNextInt(prompt)
        if (isValidReleaseYear(value)) return value
        println("Please enter a valid release year (1970 to now).")
    }
}