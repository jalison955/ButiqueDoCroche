package com.jalison955.butiquedocroche.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import java.util.Date

data class Comprovante (
    var data: Date,
    var cliente: String,
    var itensVendidos: List<ItemVenda>,
    var valorTotal: Double,
    var desconto: Double = 0.0,
    var formaPagamento: String,

)