package com.jalison955.butiquedocroche.activities

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.adapters.ComprovanteAdapter
import com.jalison955.butiquedocroche.data.Carrinho
import com.jalison955.butiquedocroche.data.Comprovantes
import com.jalison955.butiquedocroche.model.Comprovante
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class ComprovanteVendaActivity : BaseActivity() {

    private lateinit var nomeCliente: TextView
    private lateinit var rvComprovante: RecyclerView
    private lateinit var subtotal: TextView
    private lateinit var desconto: TextView
    private lateinit var total: TextView
    private lateinit var formaPagamento: TextView
    private lateinit var dataCompra: TextView
    private lateinit var horaCompra: TextView

    private lateinit var comprovante: Comprovante

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comprovante_venda)

        setupActionBar("Comprovante de Venda", getDrawable(R.color.venda))

        inicializarComponentes()

        nomeCliente.text = comprovante.cliente
        subtotal.text = formatoMoeda(comprovante.valorTotal)
        desconto.text = formatoMoeda(comprovante.desconto)
        total.text = formatoMoeda(comprovante.valorTotal - comprovante.desconto)
        formaPagamento.text = comprovante.formaPagamento

        setupRecyclerView(rvComprovante, ComprovanteAdapter(Comprovantes.comprovante.itensVendidos))
    }

    fun inicializarComponentes(){
        nomeCliente = findViewById(R.id.text_cliente_comprovante)
        rvComprovante = findViewById(R.id.rv_comprovante)
        subtotal = findViewById(R.id.text_subtotal_comprovante)
        desconto = findViewById(R.id.text_desc_comprovante)
        total = findViewById(R.id.text_total_comprovante)
        formaPagamento = findViewById(R.id.text_forma_pag_comprovante)
        comprovante = Comprovantes.comprovante
    }

}