package com.kebulalfarid.management.ui.owner.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

object OwnerFormatters {

    private val rupiahFormat: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 0
        }
    }

    private val numberFormat: NumberFormat by lazy {
        NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
            maximumFractionDigits = 2
        }
    }

    fun rupiah(amount: Double): String {
        val formatted = rupiahFormat.format(amount)
        return formatted.replace("Rp", "Rp ").replace("Rp  ", "Rp ")
    }

    fun rupiahCompact(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000 -> "${sign}Rp %.1fM".format(Locale("id", "ID"), absVal / 1_000_000_000)
            absVal >= 1_000_000 -> "${sign}Rp %.1fJt".format(Locale("id", "ID"), absVal / 1_000_000)
            absVal >= 1_000 -> "${sign}Rp %.0fRb".format(Locale("id", "ID"), absVal / 1_000)
            else -> rupiah(amount)
        }
    }

    fun number(value: Double): String = numberFormat.format(value)

    fun dateId(raw: String?): String {
        if (raw.isNullOrBlank()) return "-"
        return try {
            val clean = raw.take(10)
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val out = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
            val parsed = parser.parse(clean)
            if (parsed != null) out.format(parsed) else raw
        } catch (_: Exception) {
            raw
        }
    }
}
