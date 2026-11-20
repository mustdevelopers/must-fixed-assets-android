package mw.ac.must.fixedassets.ui

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Currency shown on costs (Malawi Kwacha). */
const val CURRENCY = "MWK"

object Formats {
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    /** 20 Nov 2026 */
    fun date(value: LocalDate): String = value.format(dateFormatter)

    /** MWK 1,250,000 */
    fun money(amount: Long): String = "$CURRENCY ${NumberFormat.getIntegerInstance(Locale.US).format(amount)}"
}
