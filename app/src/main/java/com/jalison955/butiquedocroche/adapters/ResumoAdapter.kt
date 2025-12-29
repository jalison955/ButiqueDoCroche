package com.jalison955.butiquedocroche.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.model.ItemVenda
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class ResumoAdapter (
    private val itensVenda: List<ItemVenda>
    ): Adapter<ResumoAdapter.ResumoViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResumoViewHolder {
            val itemView = LayoutInflater
                .from(parent.context)
                .inflate(R.layout.item_resumo, parent, false)

            return ResumoViewHolder(itemView)
        }

        override fun onBindViewHolder(holder: ResumoViewHolder, position: Int) {
            val itemVenda = itensVenda[position]
            val produto = itemVenda.produto

            holder.qtdeResumo.text = itemVenda.quantidade.toString() + "x"
            holder.descrResumo.text = itemVenda.produto.nome + " (" + itemVenda.produto.cor + " / " + itemVenda.produto.tamanho + ")"
            holder.totalResumo.text = formatoMoeda(itemVenda.precoTotal)
        }

        override fun getItemCount(): Int {
            return itensVenda.size
        }

        inner class ResumoViewHolder(itemView: View): ViewHolder(itemView) {
            val qtdeResumo: TextView = itemView.findViewById(R.id.text_qtd_resumo)
            val descrResumo: TextView = itemView.findViewById(R.id.text_descr_resumo)
            val totalResumo: TextView = itemView.findViewById(R.id.text_total_resumo)
        }
}