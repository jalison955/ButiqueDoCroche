package com.jalison955.butiquedocroche.data

import com.jalison955.butiquedocroche.model.ItemVenda
import com.jalison955.butiquedocroche.model.Produto

object Carrinho {
    // A lista de produtos do carrinho. Ela é mutável e persiste durante a execução do app.
    val itensVenda: MutableList<ItemVenda> = mutableListOf()

    val totalVenda: Double
        get() = itensVenda.sumOf { it.precoTotal }

    val totalItens: Int
        get() = itensVenda.sumOf { it.quantidade }

    fun adicionarProduto(produto: Produto): Boolean {
        var adicionado = true
        // Verifica se um item com o mesmo produto (usando o ID) já existe na lista
        val itemExistente = itensVenda.find { it.produto.id == produto.id }

        if (itemExistente != null) {
            // Se o item já existe, apenas incrementa a quantidade
            if (itemExistente.quantidade < produto.estoque) {
                itemExistente.quantidade++
            }
            else {
                adicionado = false
            }
        } else {
            // Se é um produto novo, cria um novo ItemVenda e o adiciona à lista
            itensVenda.add(ItemVenda(produto = produto, quantidade = 1))
        }

        return adicionado
    }

    fun removerProduto(position: Int) {
        if (position >= 0 && position < itensVenda.size) {
            itensVenda.removeAt(position)
        }
    }

    // Funções para incrementar e decrementar a quantidade de um item específico
    fun incrementarQuantidade(position: Int) {
        if (position >= 0 && position < itensVenda.size) {
            val item = itensVenda[position]
            // Opcional: verificar se a quantidade não excede o estoque
            if (item.quantidade < item.produto.estoque) {
                item.quantidade++
            }
        }
    }

    fun decrementarQuantidade(position: Int) {
        if (position >= 0 && position < itensVenda.size) {
            val item = itensVenda[position]
            if (item.quantidade > 1) {
                item.quantidade--
            } else {

            }
        }
    }

    fun limparCarrinho() {
       itensVenda.clear()
    }
}