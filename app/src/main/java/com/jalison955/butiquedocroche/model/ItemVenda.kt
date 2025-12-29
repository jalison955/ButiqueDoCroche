package com.jalison955.butiquedocroche.model

data class ItemVenda(
    val produto: Produto,
    var quantidade: Int = 1 // Começa com 1 por padrão
) {
    val precoTotal: Double
        get() = produto.preco * quantidade
}