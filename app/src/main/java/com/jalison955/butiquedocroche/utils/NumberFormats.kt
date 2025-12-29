package com.jalison955.butiquedocroche.utils

import java.text.NumberFormat
import java.util.Locale

object NumberFormats {
    fun formatoDecimal(valor: Double): String {
        return String.format(Locale("pt", "BR"), "%.2f", valor)
    }

    fun formatoPorcentagem(valor: Double): String {
        return String.format(Locale("pt", "BR"), "%.2f%%", valor)
    }

    fun formatoMoeda(valor: Double): String {
        return NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(valor)
    }
}