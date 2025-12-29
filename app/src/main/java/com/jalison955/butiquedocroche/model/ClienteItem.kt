package com.jalison955.butiquedocroche.model

class ClienteItem(
    val cliente: Cliente // Contém o objeto de dados puro
) : Id, Pesquisa {
    // Delegamos a chamada para o objeto 'produto' interno.
    override val id: String
        get() = cliente.id ?: ""

    override fun getCamposPesquisa(): String {
        // A lógica de pesquisa agora usa os campos do 'cliente' interno.
        return with(cliente) {
            "$nome $sexo $telefone $aniversario".lowercase()
        }
    }
}