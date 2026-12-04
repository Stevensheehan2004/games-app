package utils

fun isBetween(value: Int, min: Int, max: Int): Boolean = value in min..max

fun isBetween(value: Double, min: Double, max: Double): Boolean = value in min..max

fun isNonNegative(value: Int): Boolean = value >= 0

fun isNonNegative(value: Double): Boolean = value >= 0.0