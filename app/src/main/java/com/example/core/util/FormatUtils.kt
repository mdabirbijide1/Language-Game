package com.example.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.US)
    private val dateTimeFormatter = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US)

    fun formatDate(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "Unknown"
        return dateFormatter.format(Date(timestampMillis))
    }

    fun formatDateTime(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "Never"
        return dateTimeFormatter.format(Date(timestampMillis))
    }
}
