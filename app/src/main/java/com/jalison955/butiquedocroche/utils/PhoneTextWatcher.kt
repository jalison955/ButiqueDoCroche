package com.jalison955.butiquedocroche.utils

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class PhoneTextWatcher(private val editText: EditText) : TextWatcher {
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
        var formattedStr = ""
        var lastIndex = 0

        if (cleanStr.length > 0) {
            formattedStr += "("
        }

        if (cleanStr.length >= 2) {
            formattedStr += cleanStr.substring(0, 2) + ")"
            lastIndex = 2
        } else if (cleanStr.isNotEmpty()) {
            formattedStr += cleanStr
            lastIndex = cleanStr.length
        }

        if (cleanStr.length > 2) {
            formattedStr += " " + cleanStr.substring(2, minOf(7, cleanStr.length))
            lastIndex = minOf(7, cleanStr.length)
        }

        if (cleanStr.length > 7) {
            formattedStr += "-" + cleanStr.substring(7, minOf(11, cleanStr.length))
            lastIndex = minOf(11, cleanStr.length)
        }

        oldText = formattedStr
        editText.setText(formattedStr)
        editText.setSelection(editText.text.length)

        isUpdating = false
    }
}
