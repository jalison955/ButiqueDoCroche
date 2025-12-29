package com.jalison955.butiquedocroche.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import java.util.Date

data class Venda (
    @get:Exclude
    var itensCarrinho: List<ItemVenda>,

    @DocumentId
    var id: String? = "",
    var clienteId: String = "00000",
    var formaPagamento: String,
    var valorTotal: Double = 0.0,
    var desconto: Double = 0.0,
    var observacao: String = ""
) {
    var data: Date = Date()

    lateinit var itensVendidos: List<ItemVendido>

    init {
        itensVendidos = itensCarrinho.map { itemVenda ->
            ItemVendido(
                produtoId = itemVenda.produto.id,
                quantidade = itemVenda.quantidade,
                valorUnitario = itemVenda.produto.preco
            )
        }
    }
}