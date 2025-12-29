package com.jalison955.butiquedocroche.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.model.ItemVenda
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoDecimal
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class ComprovanteAdapter (
    private val itensVenda: List<ItemVenda>
    ): Adapter<ComprovanteAdapter.ComprovanteViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):ComprovanteViewHolder {
            val itemView = LayoutInflater
                .from(parent.context)
                .inflate(R.layout.item_comprovante, parent, false)

            return ComprovanteViewHolder(itemView)
        }

        override fun onBindViewHolder(holder: ComprovanteViewHolder, position: Int) {
            val itemVenda = itensVenda[position]
            val produto = itemVenda.produto

            holder.qtdeComprovante.text = itemVenda.quantidade.toString() + " x"
            holder.codigoComprovante.text = produto.id
            holder.descrComprovante.text = produto.nome + " (" + produto.cor + " / " + produto.tamanho + ")"
            holder.unitarioComprovante.text = formatoDecimal(produto.preco)
            holder.totalComprovante.text = formatoMoeda(itemVenda.precoTotal)
        }

        override fun getItemCount(): Int {
            return itensVenda.size
        }

        inner class ComprovanteViewHolder(itemView: View): ViewHolder(itemView) {
            val codigoComprovante: TextView = itemView.findViewById(R.id.text_codigo_comprovante)
            val qtdeComprovante: TextView = itemView.findViewById(R.id.text_qtd_comprovante)
            val descrComprovante: TextView = itemView.findViewById(R.id.text_descr_comprovante)
            val unitarioComprovante: TextView = itemView.findViewById(R.id.text_unitario_comprovante)
            val totalComprovante: TextView = itemView.findViewById(R.id.text_total_comprovante)
        }
}