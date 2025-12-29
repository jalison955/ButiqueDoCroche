package com.jalison955.butiquedocroche.model

import com.google.firebase.firestore.DocumentId

data class Cliente(
    @DocumentId
    var id: String? = null,

    var nome: String = "",
    var telefone: String = "",
    var sexo: String = "-",
    var aniversario: String = "-",
    var ehWhatsapp: Boolean = true,
    var imagem: String = "",
    var totalGasto: Double = 0.0,
    var compras: MutableList<String> = mutableListOf() // listas de id das compras realizadas (venda.id)
)