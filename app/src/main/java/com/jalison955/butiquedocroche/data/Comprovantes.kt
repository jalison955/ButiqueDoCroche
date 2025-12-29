package com.jalison955.butiquedocroche.data

import com.jalison955.butiquedocroche.model.Cliente
import com.jalison955.butiquedocroche.model.Comprovante
import com.jalison955.butiquedocroche.model.ItemVenda
import com.jalison955.butiquedocroche.model.Venda

object Comprovantes {
    lateinit var comprovante: Comprovante

    fun criarComprovante(venda: Venda, cliente: String, itensCarrinho: List<ItemVenda>) {
        comprovante = Comprovante(
            venda.data,
            cliente,
            itensCarrinho,
            venda.valorTotal,
            venda.desconto,
            venda.formaPagamento
        )
    }
}