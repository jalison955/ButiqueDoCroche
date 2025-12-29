package com.jalison955.butiquedocroche.model

import com.google.firebase.firestore.DocumentId

data class Produto(
    @DocumentId
    var id: String = "", // O ID pode voltar para o construtor!

    var nome: String = "",
    var categoria: String = "",
    var preco: Double = 0.0,
    var cor: String = "-",
    var estoque: Int = 1,
    var unidade: String = "Unidade",
    var tamanho: String = "-",
    var marca: String = "-",
    var descricao: String = "-",
    var imagens: List<String> = listOf("")
)






