package com.jalison955.butiquedocroche.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.jalison955.butiquedocroche.model.Produto
import com.jalison955.butiquedocroche.model.ProdutoItem

object Produtos {

    private var cache: List<ProdutoItem>? = null

    fun getProdutos(callback: (List<ProdutoItem>) -> Unit) {
        if (cache != null) {
            callback(cache!!)
            return
        }

        val db = Firebase.firestore

        db.collection("produtos")
            .get()
            .addOnSuccessListener { documents ->
                val produtos = mutableListOf<ProdutoItem>()
                for (document in documents) {
                    val data = document.data
                    val produto = Produto(
                        document.id as String,
                        data["nome"] as String,
                        data["categoria"] as String,
                        data["preco"] as Double,
                        data["cor"] as String,
                        (data["estoque"] as Long).toInt(),
                        data["unidade"] as String,
                        data["tamanho"] as String,
                        data["marca"] as String,
                        data["descricao"] as String,
                        listOf(""),
                    )

                    produtos.add(ProdutoItem(produto))
                }
                cache = produtos
                callback(produtos)
            }
            .addOnFailureListener { exception ->
                Log.i("ErroLeitura", "Erro ao buscar produtos")
                callback(emptyList())
            }
    }

    fun clearCache() {
        cache = null
    }
}