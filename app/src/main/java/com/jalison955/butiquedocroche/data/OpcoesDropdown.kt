package com.jalison955.butiquedocroche.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

object OpcoesDropdown {

    fun getOpcoesDropdown(colecao: String, callback: (MutableList<String>) -> Unit) {
        val db = Firebase.firestore

        db.collection(colecao)
            .get()
            .addOnSuccessListener { documents ->
                val opcoes = mutableListOf<String>()
                for (document in documents) {
                    val data = document.data
                    val opcao = data["nome"] as String

                    opcoes.add(opcao)
                }
                callback(opcoes)
            }
            .addOnFailureListener { exception ->
                Log.i("ErroLeitura", "Erro ao buscar unidades")
                callback(emptyList<String>() as MutableList<String>)
            }
    }
}