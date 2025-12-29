package com.jalison955.butiquedocroche.utils

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import java.lang.ref.WeakReference
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.pow

class DecimalMaskTextWatcher(
    editText: EditText,
    // 1. Novo parâmetro para casas decimais
    private val decimalPlaces: Int,
    private val onValueChanged: (Double) -> Unit
) : TextWatcher {

    private val editTextWeakReference: WeakReference<EditText> = WeakReference(editText)
    // 2. Cria o padrão de formatação dinamicamente
    private val df: DecimalFormat

    // 3. Fator para dividir com base nas casas decimais (100 para 2 casas, 10 para 1 casa)
    private val divisor = 10.0.pow(decimalPlaces).toLong()

    init {
        val pattern = if (decimalPlaces > 0) {
            "#,##0." + "0".repeat(decimalPlaces)
        } else {
            "#,##0"
        }
        df = DecimalFormat(pattern, DecimalFormatSymbols(Locale("pt", "BR")))
        df.isGroupingUsed = false
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(editable: Editable?) {
        val editText = editTextWeakReference.get() ?: return
        editText.removeTextChangedListener(this)

        val cleanString = editable.toString().replace("[^\\d]".toRegex(), "")

        val parsedValue: Double
        if (cleanString.isNotEmpty()) {
            // 4. Usa o divisor dinâmico
            parsedValue = cleanString.toDouble() / divisor
            val formatted = df.format(parsedValue)
            editText.setText(formatted)
            editText.setSelection(formatted.length)
        } else {
            parsedValue = 0.0
            editText.text.clear()
        }

        onValueChanged(parsedValue)

        editText.addTextChangedListener(this)
    }
}


