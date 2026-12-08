package com.griffith.travelogue.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MINIMUM_YEAR = 1900
private const val MAXIMUM_YEAR = 2100

// Formats numeric input into DD/MM/YYYY.
// Example: 10112026 becomes 10/11/2026.
fun formatDateInput(input: String): String {

    val digits = input
        .filter { it.isDigit() }
        .take(8)

    return when {
        digits.length <= 2 -> digits

        digits.length <= 4 -> {
            "${digits.take(2)}/${digits.drop(2)}"
        }

        else -> {
            "${digits.take(2)}/" +
                    "${digits.substring(2, 4)}/" +
                    digits.drop(4)
        }
    }
}

// Validates real calendar dates between 1900 and 2100.
fun parseDate(date: String): Date? {

    if (date.length != 10) {
        return null
    }

    val year = date.takeLast(4).toIntOrNull()

    if (year == null || year !in MINIMUM_YEAR..MAXIMUM_YEAR) {
        return null
    }

    val formatter = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    )

    formatter.isLenient = false

    return try {
        formatter.parse(date)
    } catch (exception: Exception) {
        null
    }
}