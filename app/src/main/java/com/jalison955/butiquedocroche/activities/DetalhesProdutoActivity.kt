package com.jalison955.butiquedocroche.activities

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.data.Produtos.getProdutos
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class DetalhesProdutoActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_produto)

        val imageDetalhe = findViewById<ImageView>(R.id.image_det)
        val textNomeDet = findViewById<TextView>(R.id.text_nome_det)
        val textPrecoDet = findViewById<TextView>(R.id.text_preco_det)
        val textCodigoDet = findViewById<TextView>(R.id.text_codigo_det)
        val textCategoriaDet = findViewById<TextView>(R.id.text_categoria_det)
        val textMarcaDet = findViewById<TextView>(R.id.text_marca_det)
        val textTamanhoDet = findViewById<TextView>(R.id.text_tamanho_det)
        val textCorDet = findViewById<TextView>(R.id.text_cor_det)
        val textEstoqueDet = findViewById<TextView>(R.id.text_estoque_det)
        val textUnidadeDet = findViewById<TextView>(R.id.text_unidade_det)
        val textDescricaoDet = findViewById<TextView>(R.id.text_descricao_det)

        setupActionBar("Detalhes do Produto", getDrawable(R.color.produto))

        getProdutos { produtos ->
            val produto = getItemLista(produtos, "PRODUTO_ID")?.produto

            if (produto != null) {
                imageDetalhe.setImageResource(R.drawable.produto_icon)
                textNomeDet.text = produto.nome
                textPrecoDet.text = formatoMoeda(produto.preco)
                textCodigoDet.text = produto.id
                textCategoriaDet.text = produto.categoria.toString()
                textMarcaDet.text = produto.marca
                textTamanhoDet.text = produto.tamanho
                textCorDet.text = produto.cor
                textEstoqueDet.text = produto.estoque.toString()
                textUnidadeDet.text = produto.unidade
                textDescricaoDet.text = produto.descricao
            }
        }
    }
}