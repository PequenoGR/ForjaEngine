package com.forjaengine.editor.projects

import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date

fun formatDateTime(epochMs: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(epochMs))

fun formatDecimal(value: Float): String {
    val safe = if (value == 0f) 0f else value
    val format = NumberFormat.getNumberInstance()
    format.minimumFractionDigits = 0
    format.maximumFractionDigits = 2
    format.isGroupingUsed = false
    return format.format(safe.toDouble())
}

fun parseDecimalInput(raw: String): Float? =
    raw.trim().replace(',', '.').toFloatOrNull()?.takeIf { it.isFinite() }
