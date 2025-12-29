package com.jalison955.butiquedocroche.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.adapters.VendaAdapter
import com.jalison955.butiquedocroche.data.Carrinho
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class VendasActivity : BaseActivity(), VendaAdapter.OnCarrinhoChangedListener {

    private lateinit var vendaAdapter: VendaAdapter
    private lateinit var rvVendas: RecyclerView
    private lateinit var textTotalItens: TextView
    private lateinit var textTotalVenda: TextView
    private lateinit var buttonAddProduto: ImageButton
    private lateinit var buttonResumoVenda: AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vendas)

        setupActionBar("Nova Venda", getDrawable(R.color.venda))

        inicializarComponentes()

        vendaAdapter = VendaAdapter(Carrinho.itensVenda)
        vendaAdapter.setOnCarrinhoChangedListener(this)

        setupRecyclerView(rvVendas, vendaAdapter)

        buttonAddProduto.setOnClickListener {
            val intent = Intent(this, ProdutosActivity::class.java).apply {
                putExtra("SELECT", true)
            }

            startActivity(intent)
        }

        buttonResumoVenda.setOnClickListener {
            if (Carrinho.itensVenda.isEmpty()) {
                Toast.makeText(this, "Adicione produtos antes de prosseguir.", Toast.LENGTH_SHORT).show()
            }
            else {
                val intent = Intent(this, ResumoVendaActivity::class.java)

                startActivity(intent)
            }
        }

        atualizarTotais()
    }

    override fun onCarrinhoChanged() {
        atualizarTotais()
    }

    private fun atualizarTotais() {
        val totalVenda = Carrinho.totalVenda
        val itens = Carrinho.totalItens

        textTotalItens.text = itens.toString() + if (itens < 2) " item" else " itens"
        textTotalVenda.text = formatoMoeda(totalVenda)
    }

    override fun onResume() {
        super.onResume()
        // Notifica o adapter que os dados podem ter mudado
        vendaAdapter.notifyDataSetChanged()
        atualizarTotais()

    }

    private fun inicializarComponentes() {
        buttonAddProduto = findViewById(R.id.button_add_produto)
        buttonResumoVenda = findViewById(R.id.button_continua_venda)
        textTotalItens = findViewById(R.id.text_total_itens)
        textTotalVenda = findViewById(R.id.text_total_venda)
        rvVendas = findViewById(R.id.rv_vendas)
    }
}