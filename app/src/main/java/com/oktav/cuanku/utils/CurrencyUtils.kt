package com.oktav.cuanku.utils

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(number: Double): String {
    val localeID = Locale("in", "ID")
    val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
    return formatRupiah.format(number).replace("Rp", "Rp ")
}
