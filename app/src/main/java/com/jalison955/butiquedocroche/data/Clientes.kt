package com.jalison955.butiquedocroche.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.jalison955.butiquedocroche.model.Cliente
import com.jalison955.butiquedocroche.model.ClienteItem

object Clientes {

    private var cache: List<ClienteItem>? = null

    fun getClientes(callback: (List<ClienteItem>) -> Unit) {
        if (cache != null) {
            callback(cache!!)
            return
        }

        val db = Firebase.firestore

        db.collection("clientes")
            .get()
            .addOnSuccessListener { documents ->
                val clientes = mutableListOf<ClienteItem>()
                for (document in documents) {
                    val data = document.data
                    val cliente = Cliente(
                        document.id as String,
                        data["nome"] as String,
                        data["telefone"] as String,
                        data["sexo"] as String,
                        data["aniversario"] as String,
                        data["ehWhatsapp"] as Boolean,
                        data["imagem"] as String,
                        data["totalGasto"] as Double
                    )

                    clientes.add(ClienteItem(cliente))
                }
                cache = clientes
                callback(clientes)
            }
            .addOnFailureListener { exception ->
                Log.i("ErroLeitura", "Erro ao buscar clientes")
                callback(emptyList())
            }
    }

    fun clearCache() {
        cache = null
    }
}