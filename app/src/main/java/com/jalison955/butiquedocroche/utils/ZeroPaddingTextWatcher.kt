package com.jalison955.butiquedocroche.utils

import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.widget.EditText
import androidx.core.widget.addTextChangedListener
import java.lang.ref.WeakReference

class ZeroPaddingTextWatcher(editText: EditText, private val limit: Int) : TextWatcher {

    // Use WeakReference para evitar vazamentos de memória (boa prática)
    private val editTextWeakReference: WeakReference<EditText> = WeakReference(editText)

    init {
        editText.filters = arrayOf(InputFilter.LengthFilter(limit))
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(s: Editable?) {
        // 1. Obtenha a referência real do EditText
        val editText = editTextWeakReference.get() ?: return
        val originalText = s.toString()
        val cleanText = originalText.filter { it.isDigit() }

        if (originalText != cleanText) {
            // 2. Agora podemos acessar selectionEnd e setSelection a partir do EditText
            val selection = editText.selectionEnd

            // Remove o listener para evitar um loop infinito ao chamar setText
            editText.removeTextChangedListener(this)
            editText.setText(cleanText)
            // Tenta restaurar a posição do cursor
            editText.setSelection(minOf(selection, cleanText.length))
            // Adiciona o listener de volta
            editText.addTextChangedListener(this)
        }
    }
}
