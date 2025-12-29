package com.jalison955.butiquedocroche.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.activities.DetalhesProdutoActivity
import com.jalison955.butiquedocroche.data.Carrinho
import com.jalison955.butiquedocroche.model.Filtro
import com.jalison955.butiquedocroche.model.ProdutoItem
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class ProdutoAdapter(
    produtos: List<ProdutoItem>,
    private val selectProduto: Boolean
): BaseAdapter<ProdutoItem, ProdutoAdapter.ProdutoViewHolder>(produtos), Filtro {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdutoViewHolder {
        val itemView = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_produto, parent, false)

        return ProdutoViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ProdutoViewHolder, position: Int) {
        val produto = listaFiltrada[position].produto
        val context = holder.itemView.context

        holder.imageProduto.setImageResource(R.drawable.produto_icon)
        holder.textNomeProd.text = produto.nome
        holder.textCodProd.text = "Cód: " + produto.id
        holder.textCorProd.text = "Cor: " + produto.cor
        holder.textTamanhoProd.text = "Tam: " + produto.tamanho
        holder.textPrecoProd.text = formatoMoeda(produto.preco) //reutiliza a instancia (renderização na tela mais rápida)
        holder.textEstoqueProd.text = "Estoque: " + produto.estoque.toString()
        holder.buttonSelectProduto.visibility = if (selectProduto) View.VISIBLE else View.GONE

        // 1. Clique no item inteiro para abrir DetalhesProdutoActivity
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalhesProdutoActivity::class.java).apply {
                putExtra("PRODUTO_ID", produto.id)
            }

            context.startActivity(intent)
        }

        // 2. Clique no botão para abrir produto em VendasActivity
        holder.buttonSelectProduto.setOnClickListener {
            if (produto.estoque > 0) {
                if (Carrinho.adicionarProduto(produto)) {
                    Toast.makeText(
                        context,
                        "${produto.nome} adicionado ao carrinho",
                        Toast.LENGTH_SHORT
                    ).show()

                    if (context is Activity) {
                        context.finish()
                    }
                } else {
                    Toast.makeText(context, "Estoque máximo atingido", Toast.LENGTH_SHORT)
                        .show()
                }
            } else {
                Toast.makeText(context, "Produto sem estoque", Toast.LENGTH_SHORT).show()
            }
        }
    }

    inner class ProdutoViewHolder(itemView: View): ViewHolder(itemView) {
        val imageProduto = itemView.findViewById<ImageView>(R.id.image_produto)
        val textNomeProd = itemView.findViewById<TextView>(R.id.text_nome_prod)
        val textCodProd = itemView.findViewById<TextView>(R.id.text_cod_prod)
        val textPrecoProd = itemView.findViewById<TextView>(R.id.text_preco_prod)
        val textEstoqueProd = itemView.findViewById<TextView>(R.id.text_estoque_prod)
        val textTamanhoProd = itemView.findViewById<TextView>(R.id.text_tamanho_prod)
        val textCorProd = itemView.findViewById<TextView>(R.id.text_cor_prod)
        val buttonSelectProduto = itemView.findViewById<ImageButton>(R.id.button_envia_prod)
    }
}