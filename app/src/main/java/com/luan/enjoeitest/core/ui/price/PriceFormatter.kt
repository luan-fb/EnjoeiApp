package com.luan.enjoeitest.core.ui.price

import java.text.NumberFormat
import java.util.Locale


fun Double.toBrlCurrency(): String {
    val localePtBr = Locale.forLanguageTag("pt-BR")
    val formatter = NumberFormat.getCurrencyInstance(localePtBr).apply {
        if (this@toBrlCurrency % 1.0 == 0.0) {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        } else {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    return formatter.format(this)
}