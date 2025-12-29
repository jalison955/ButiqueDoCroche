package com.jalison955.butiquedocroche.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.adapters.ProdutoAdapter
import com.jalison955.butiquedocroche.data.Produtos.getProdutos
import com.jalison955.butiquedocroche.model.ProdutoItem

class ProdutosActivity : BaseActivity() {

    private lateinit var produtoAdapter: ProdutoAdapter
    private lateinit var rvProdutos: RecyclerView

    private var selectProduto = false
    private var produtosFiltro = listOf<ProdutoItem>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produtos)

        setupActionBar("Produtos", getDrawable(R.color.produto))

        val buttonAddProduto = findViewById<AppCompatButton>(R.id.button_add_produto)
        val textSubtitulo = findViewById<TextView>(R.id.textSubtitulo)



        selectProduto = intent.getBooleanExtra("SELECT", false)
        rvProdutos = findViewById(R.id.rv_produtos)

        if (selectProduto) {
            buttonAddProduto.visibility = View.GONE
            textSubtitulo.text = "Em estoque"

        }

        carregarProdutos()

        buttonAddProduto.setOnClickListener {
            val intent = Intent(this, CadastroProdutoActivity::class.java)
            startActivity(intent)
        }
    }

    //logo após cadastrar um produto, atualiza a lista de produtos
    override fun onRestart() {
        super.onRestart()

        carregarProdutos()
    }

    private fun carregarProdutos() {
        getProdutos { produtos ->
            produtosFiltro =
                if (selectProduto)
                    produtos.filter { it.produto.estoque > 0 }
                else produtos

            produtoAdapter = ProdutoAdapter(produtosFiltro, selectProduto)
            setupRecyclerView(rvProdutos, produtoAdapter)
            invalidateOptionsMenu()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (::produtoAdapter.isInitialized) {
            setupSearchMenu(menu!!, R.drawable.borda_pesquisa_prod, produtoAdapter)
        }

        return super.onCreateOptionsMenu(menu)
    }
}