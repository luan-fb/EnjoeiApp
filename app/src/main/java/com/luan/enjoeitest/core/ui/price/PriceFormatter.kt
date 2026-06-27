package com.luan.enjoeitest.core.ui.price

import java.text.NumberFormat
import java.util.Locale


fun Double.toBrlCurrency(): String {
    val localePtBr = Locale.forLanguageTag("pt-BR")
    val formatter = NumberFormat.getCurrencyInstance(localePtBr)

    return formatter.format(this)
}