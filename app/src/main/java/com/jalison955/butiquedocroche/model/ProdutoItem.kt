package com.jalison955.butiquedocroche.model

class ProdutoItem(
    val produto: Produto // Contém o objeto de dados puro
) : Id, Pesquisa {

    // Delegamos a chamada para o objeto 'produto' interno.
    override val id: String
        get() = produto.id

    override fun getCamposPesquisa(): String {
        // A lógica de pesquisa agora usa os campos do 'produto' interno.
        return with(produto) {
            "$id $nome $categoria $cor $descricao $marca".lowercase()
        }
    }
}