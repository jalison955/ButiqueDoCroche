package com.jalison955.butiquedocroche.utils

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class DateTextWatcher(private val editText: EditText) : TextWatcher {
    private var isUpdating = false
    private var oldText = ""

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        // Não é necessário
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        // Não é necessário
    }

    override fun afterTextChanged(s: Editable?) {
        val str = s.toString()
        if (isUpdating || str == oldText) {
            return
        }

        isUpdating = true

        val cleanStr = str.filter { it.isDigit() }
        var formattedStr = cleanStr

        if (cleanStr.length >= 2) {
            formattedStr = cleanStr.substring(0, 2) + "/" + cleanStr.substring(2)
        }

        if (cleanStr.length > 4) {
            formattedStr = formattedStr.substring(0, 5)
        }

        oldText = formattedStr
        editText.setText(formattedStr)
        editText.setSelection(editText.text.length)

        isUpdating = false
    }
}
