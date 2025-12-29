package com.jalison955.butiquedocroche.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.adapters.ResumoAdapter
import com.jalison955.butiquedocroche.data.Carrinho
import com.jalison955.butiquedocroche.data.Clientes
import com.jalison955.butiquedocroche.data.Clientes.getClientes
import com.jalison955.butiquedocroche.data.Comprovantes
import com.jalison955.butiquedocroche.data.OpcoesDropdown.getOpcoesDropdown
import com.jalison955.butiquedocroche.data.Produtos
import com.jalison955.butiquedocroche.fragments.DescontoDialogFragment
import com.jalison955.butiquedocroche.model.Cliente
import com.jalison955.butiquedocroche.model.Produto
import com.jalison955.butiquedocroche.model.Venda
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoPorcentagem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ResumoVendaActivity : BaseActivity(), DescontoDialogFragment.DescontoDialogListener {

    private lateinit var textSubtotal: TextView
    private lateinit var textDescValor: TextView
    private lateinit var textDescPercent: TextView
    private lateinit var textTotal: TextView
    private lateinit var formaPagto: AutoCompleteTextView
    private lateinit var editObservacao: TextInputEditText
    private lateinit var buttonDesconto: ImageButton
    private lateinit var buttonConfirmaVenda: AppCompatButton
    private lateinit var buttonCancelarVenda: AppCompatButton
    private lateinit var textClienteVenda: TextView
    private lateinit var buttonSelectCli: ImageButton
    private lateinit var rvResumo: RecyclerView

    var clienteSelecionado: Cliente? = null

    // registrar para receber o resultado
    private val selecionarClienteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // bloco executado quando retornar um resultado
        if (result.resultCode == RESULT_OK) {
            val clienteId = result.data?.getStringExtra("CLIENTE_ID")
            if (clienteId != null) {
                if (clienteId == "00000") {
                    textClienteVenda.text = "Cliente não identificado"
                    textClienteVenda.error = null
                } else {
                    getClientes { clientes ->
                        val clienteItem = clientes.find { it.cliente.id == clienteId }
                        clienteSelecionado = clienteItem?.cliente

                        if (clienteSelecionado != null) {
                            textClienteVenda.text = clienteSelecionado?.nome
                            textClienteVenda.error = null
                        }
                    }
                }
            }
        }
    }

    private var subtotal = 0.0
    private var descontoEmValor = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resumo_venda)

        if (Carrinho.itensVenda.isEmpty()) {
            finish()
        }

        setupActionBar("Resumo da Venda", getDrawable(R.color.venda))

        inicializarComponentes()

        setupRecyclerView(rvResumo, ResumoAdapter(Carrinho.itensVenda))

        subtotal = Carrinho.totalVenda
        textSubtotal.text = formatoMoeda(subtotal)
        textTotal.text = formatoMoeda(subtotal)

        buttonDesconto.setOnClickListener {
            // ... use o novo metodo fábrica para passar o subtotal
            val dialog = DescontoDialogFragment.newInstance(subtotal)
            dialog.setDescontoDialogListener(this)
            dialog.show(supportFragmentManager, "DescontoDialogFragment")
        }

        buttonConfirmaVenda.setOnClickListener {
            if (camposValidos()) {
                val novaVenda = Venda(
                    itensCarrinho = Carrinho.itensVenda,
                    clienteId = clienteSelecionado?.id ?: "00000",
                    valorTotal = subtotal,
                    formaPagamento = formaPagto.text.toString(),
                    desconto = descontoEmValor,
                    observacao = editObservacao.text.toString()
                )

                finalizarVenda(novaVenda)
            }
        }

        buttonCancelarVenda.setOnClickListener {
            Carrinho.limparCarrinho()
            finish()
        }

        buttonSelectCli.setOnClickListener {
            val intent = Intent(this, ClientesActivity::class.java).apply {
                putExtra("SELECT", true)
            }

            selecionarClienteLauncher.launch(intent)
        }

        atualizarResumoFinanceiro()
    }

    override fun onRestart()
    {
        super.onRestart()

        if (Carrinho.itensVenda.isEmpty()) {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        var nomesFormaPagto = mutableListOf<String>()

        getOpcoesDropdown("formas_pagmento") { formasPagto -> formasPagto.forEach { formaPagto -> nomesFormaPagto.add(formaPagto) } }

        setupDropdown(nomesFormaPagto, R.id.autoCompleteFormaPagto) {
            formaPagto.setText(it, false)
            formaPagto.error = null
        }
    }

    private fun camposValidos(): Boolean {
        var camposValidos = true
        if (formaPagto.text.isNullOrBlank()) {
            formaPagto.error = "Campo obrigatório"
            camposValidos = false
        }

        if (textClienteVenda.text == "Selecione o cliente") {
            textClienteVenda.error = "Campo obrigatório"
            camposValidos = false
        }

        if (!camposValidos)
            Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show()

        return camposValidos
    }

    // 3. Implemente o metodo da interface para receber os dados do dialog
    override fun onDescontoAplicado(valor: Double, tipo: DescontoDialogFragment.TipoDesconto) {
        when (tipo) {
            DescontoDialogFragment.TipoDesconto.VALOR -> {
                descontoEmValor = valor
            }
            DescontoDialogFragment.TipoDesconto.PORCENTAGEM -> {
                descontoEmValor = subtotal * (valor / 100.0)
            }
        }

        atualizarResumoFinanceiro()
    }

    private fun atualizarResumoFinanceiro() {
        val total = subtotal - descontoEmValor

        textDescValor.text = formatoMoeda(descontoEmValor)
        textTotal.text = formatoMoeda(total)

        val percentualDesconto = if (subtotal > 0) (descontoEmValor / subtotal) * 100 else 0.0

        if (percentualDesconto > 0) {
            textDescPercent.text = formatoPorcentagem(percentualDesconto)
            textDescPercent.visibility = View.VISIBLE
        } else {
            textDescPercent.visibility = View.GONE
        }
    }

    // função para tratar de finalização de venda e salvamento no firestore
    private fun finalizarVenda(venda: Venda) {
        val db = Firebase.firestore

        // Usamos Coroutines para rodar a transação fora da thread principal, evitando travamentos.
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // runTransaction executa todo o bloco de código de forma atômica.
                db.runTransaction { transaction ->
                    // --- PASSO 1: DEFINIR REFERÊNCIAS ---
                    // Referência para o documento do cliente que será atualizado.
                    val clienteRef = db.collection("clientes").document(venda.clienteId)

                    // Referência para o novo documento da venda que será criado.
                    val novaVendaRef =
                        db.collection("vendas").document() // Firestore gera o ID aqui

                    // Vamos ler todos os produtos e verificar o estoque ANTES de escrever qualquer coisa.
                    val produtosParaAtualizar = mutableListOf<Triple<DocumentReference, Produto, Int>>()

                    for (itemVendido in venda.itensVendidos) {
                        val produtoRef = db.collection("produtos").document(itemVendido.produtoId)
                        val snapshotProduto = transaction.get(produtoRef) // LEITURA
                        val produtoAtual = snapshotProduto.toObject(Produto::class.java)
                            ?: throw Exception("Produto com ID ${itemVendido.produtoId} não encontrado.")

                        // Verifica o estoque
                        if (produtoAtual.estoque < itemVendido.quantidade) {
                            throw Exception("Estoque insuficiente para: ${produtoAtual.nome}")
                        }

                        // Calcula o novo estoque
                        val novoEstoque = produtoAtual.estoque - itemVendido.quantidade

                        // Armazena as informações para a etapa de escrita, mas NÃO escreve ainda.
                        produtosParaAtualizar.add(Triple(produtoRef, produtoAtual, novoEstoque))
                    }

                    // Ao final deste loop, TODAS as leituras necessárias foram feitas.

                    // PASSO 2 (Revisado): DAR BAIXA NO ESTOQUE
                    for ((produtoRef, _, novoEstoque) in produtosParaAtualizar) {
                        transaction.update(produtoRef, "estoque", novoEstoque) // ESCRITA
                    }

                    // --- PASSO 3: ATUALIZAR O CLIENTE ---
                    if (venda.clienteId!="00000") {
                        // Adiciona o valor desta venda ao totalGasto do cliente.
                        transaction.update(
                            clienteRef,
                            "totalGasto",
                            FieldValue.increment(venda.valorTotal - venda.desconto)
                        )
                        // Adiciona o ID da nova venda à lista de compras do cliente.
                        transaction.update(
                            clienteRef,
                            "compras",
                            FieldValue.arrayUnion(novaVendaRef.id)
                        )
                    }

                    // --- PASSO 4: SALVAR A VENDA ---
                    // Define o ID no nosso objeto de venda para consistência
                    venda.id = novaVendaRef.id
                    // Salva o objeto de Venda no novo documento.
                    transaction.set(novaVendaRef, venda)

                    // Se chegarmos aqui sem exceções, a transação está pronta para ser commitada.
                    // Não é necessário retornar nada (retorna null implicitamente).

                }.await() // Espera a transação ser concluída

                // --- SUCESSO ---
                // Se chegou aqui, tudo deu certo!
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@ResumoVendaActivity,
                        "Venda finalizada com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val nomeCliente = clienteSelecionado?.nome ?: "-"
                    // Usar toList() para passar uma cópia da lista e não uma referência.
                    Comprovantes.criarComprovante(venda, nomeCliente, Carrinho.itensVenda.toList())

                    Clientes.clearCache()
                    Produtos.clearCache() // Limpa o cache para buscar os dados atualizados do cliente
                    Carrinho.limparCarrinho() // Limpa o carrinho após a venda
                    startActivity( Intent(this@ResumoVendaActivity, ComprovanteVendaActivity::class.java) ) // Fecha a tela de venda e passa o ID da venda para o comprovante.
                }

            } catch (e: Exception) {
                // --- FALHA ---
                // Se qualquer passo dentro da transação lançar uma exceção, o Firestore desfaz
                // TODAS as operações. O estoque não é alterado, o cliente não é atualizado, e a venda não é salva.
                withContext(Dispatchers.Main) {
                    Log.e("FinalizarVenda", "Falha na transação: ${e.message}")
                    Toast.makeText(
                        this@ResumoVendaActivity,
                        "Erro ao finalizar a venda",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun inicializarComponentes() {
        textSubtotal = findViewById(R.id.text_subtotal)
        textDescValor = findViewById(R.id.text_desc_valor)
        textDescPercent = findViewById(R.id.text_desc_percent)
        textTotal = findViewById(R.id.text_total)
        formaPagto = findViewById(R.id.autoCompleteFormaPagto)
        editObservacao = findViewById(R.id.edit_text_observacao)
        buttonDesconto = findViewById(R.id.button_selec_desconto)
        buttonConfirmaVenda = findViewById(R.id.button_confirma_venda)
        buttonCancelarVenda = findViewById(R.id.button_cancela_venda)
        textClienteVenda = findViewById(R.id.text_cliente_venda)
        buttonSelectCli = findViewById(R.id.button_selec_cli)
        rvResumo = findViewById(R.id.rv_resumo)

    }
}