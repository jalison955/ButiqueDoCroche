package com.jalison955.butiquedocroche.utils // Você pode escolher outro pacote, como 'helpers'

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda
import java.lang.ref.WeakReference
import java.math.BigDecimal

class MoneyTextWatcher(editText: EditText) : TextWatcher {

    private val editTextWeakReference: WeakReference<EditText> = WeakReference(editText)

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        // Não precisamos fazer nada aqui
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        // Não precisamos fazer nada aqui
    }

    override fun afterTextChanged(editable: Editable?) {
        val editText = editTextWeakReference.get() ?: return

        // Remove o listener para evitar um loop infinito durante a formatação
        editText.removeTextChangedListener(this)

        // 1. Limpa a string de entrada, mantendo apenas os dígitos
        val cleanString = editable.toString().replace("[R$,.\\s]".toRegex(), "")

        // 2. Converte a string limpa para um BigDecimal, dividindo por 100 para ter os centavos
        val parsed = if (cleanString.isEmpty()) {
            BigDecimal.ZERO
        } else {
            BigDecimal(cleanString).divide(BigDecimal(100), 2, BigDecimal.ROUND_FLOOR)
        }

        // 3. Formata o BigDecimal para o formato de moeda (ex: R$ 1.234,56)
        val formatted = formatoMoeda(parsed.toDouble())

        // 4. Atualiza o texto do EditText com o valor formatado
        editText.setText(formatted)
        editText.setSelection(formatted.length) // Move o cursor para o final

        // Adiciona o listener de volta
        editText.addTextChangedListener(this)
    }
}
