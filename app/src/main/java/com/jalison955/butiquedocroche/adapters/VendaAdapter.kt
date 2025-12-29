package com.jalison955.butiquedocroche.adapters

import android.content.Intent
import android.icu.text.NumberFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.activities.DetalhesProdutoActivity
import com.jalison955.butiquedocroche.data.Carrinho
import com.jalison955.butiquedocroche.model.ItemVenda
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda
import java.util.Locale

class VendaAdapter(
    private val itensVenda: MutableList<ItemVenda>
): Adapter<VendaAdapter.VendaViewHolder>() {

    // --- PASSO 1.1: DEFINIR A INTERFACE DE CALLBACK ---
    interface OnCarrinhoChangedListener {
        fun onCarrinhoChanged()
    }

    private var listener: OnCarrinhoChangedListener? = null

    // --- PASSO 1.2: CRIAR UM MÉTODO PARA REGISTRAR O LISTENER ---
    fun setOnCarrinhoChangedListener(listener: OnCarrinhoChangedListener) {
        this.listener = listener
    }

    // cria uma instância de NumberFormat para formatar o preço
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VendaViewHolder {
        val itemView = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_venda, parent, false)

        return VendaViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: VendaViewHolder, position: Int) {
        val itemVenda = itensVenda[position]
        val produto = itemVenda.produto
        val context = holder.itemView.context

        holder.imageVenda.setImageResource(R.drawable.produto_icon)
        holder.textNomeVenda.text = produto.nome
        holder.textCorTamVenda.text = produto.cor + " / " + produto.tamanho
        holder.textQtdVenda.text = itemVenda.quantidade.toString()
        holder.textPrecoUnitVenda.text = formatoMoeda(produto.preco)
        holder.textPrecoTotalVenda.text = formatoMoeda(itemVenda.precoTotal)
        holder.textEstoqueVenda.text = "Estoque: " + produto.estoque.toString()

        // 1. Clique no item inteiro para abrir DetalhesProdutoActivity
        holder.layoutDetalhes.setOnClickListener {
            val intent = Intent(context, DetalhesProdutoActivity::class.java).apply {
                putExtra("PRODUTO_ID", produto.id)
            }

            context.startActivity(intent)
        }

        // Lógica para excluir o item inteiro da venda
        holder.buttonExcluirVenda.setOnClickListener {
            // A posição pode mudar, então é mais seguro buscar o adapterPosition
            val currentPosition = holder.absoluteAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                Carrinho.removerProduto(currentPosition)
                notifyItemRemoved(currentPosition)
                notifyItemRangeChanged(currentPosition, itemCount)

                listener?.onCarrinhoChanged() // <-- CHAMA O CALLBACK
            }
        }

        // Lógica para incrementar quantidade
        holder.buttonIncrementar.setOnClickListener {
            val currentPosition = holder.absoluteAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                // Pega o item atual para poder verificar o estoque
                val item = itensVenda[currentPosition]

                // 1. VERIFICA A CONDIÇÃO PRIMEIRO
                if (item.quantidade < item.produto.estoque) {
                    // 2. SE A CONDIÇÃO FOR VERDADEIRA, INCREMENTA E ATUALIZA
                    Carrinho.incrementarQuantidade(currentPosition)
                    notifyItemChanged(currentPosition)
                } else {
                    // 3. SE A CONDIÇÃO FOR FALSA, MOSTRA O TOAST
                    Toast.makeText(
                        holder.itemView.context,
                        "Estoque máximo atingido",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                // 4. ATUALIZA OS TOTAIS EM AMBOS OS CASOS (o valor só muda no sucesso)
                listener?.onCarrinhoChanged()
            }
        }

        // Lógica para decrementar quantidade
        holder.buttonDecrementar.setOnClickListener {
            val currentPosition = holder.absoluteAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                val itemAntes = itensVenda[currentPosition]
                val quantidadeAntes = itemAntes.quantidade

                Carrinho.decrementarQuantidade(currentPosition)

                if (quantidadeAntes > 1) {
                    // A quantidade apenas diminuiu, então atualizamos o item
                    notifyItemChanged(currentPosition)
                }

                listener?.onCarrinhoChanged() // <-- CHAMA O CALLBACK
            }
        }
    }

    override fun getItemCount(): Int {
        return itensVenda.size
    }

    inner class VendaViewHolder(itemView: View): ViewHolder(itemView) {
        val imageVenda = itemView.findViewById<ImageView>(R.id.image_venda)
        val textNomeVenda = itemView.findViewById<TextView>(R.id.text_nome_venda)
        val textCorTamVenda = itemView.findViewById<TextView>(R.id.text_cor_tam_venda)
        val buttonExcluirVenda = itemView.findViewById<ImageView>(R.id.button_excluir_venda)
        val textEstoqueVenda = itemView.findViewById<TextView>(R.id.text_estoque_venda)
        val textPrecoUnitVenda = itemView.findViewById<TextView>(R.id.text_preco_unit_venda)
        val textPrecoTotalVenda = itemView.findViewById<TextView>(R.id.text_preco_total_venda)
        val textQtdVenda = itemView.findViewById<TextView>(R.id.tex_qtd_venda)
        val buttonIncrementar: TextView = itemView.findViewById(R.id.text_incrementar) // Botão "+"
        val buttonDecrementar: TextView = itemView.findViewById(R.id.text_decrementar) // Botão "-"
        val layoutDetalhes: View = itemView.findViewById(R.id.layout_detalhes)
    }
}