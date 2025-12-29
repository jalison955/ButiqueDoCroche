package com.jalison955.butiquedocroche.adapters

import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.jalison955.butiquedocroche.model.Filtro
import com.jalison955.butiquedocroche.model.Pesquisa

abstract class BaseAdapter<T: Pesquisa, VH: ViewHolder>(
    listaOriginal: List<T>,
): Adapter<VH>(), Filtro {

    private val listaFixa: List<T> = ArrayList(listaOriginal)
    protected var listaFiltrada: MutableList<T> = ArrayList(listaOriginal)

    override fun getItemCount(): Int = listaFiltrada.size

    override fun filter(query: String?) {
        // Limpa a lista de exibição atual para prepará-la para os novos resultados.
        listaFiltrada.clear()

        if (query.isNullOrBlank()) {
            listaFiltrada.addAll(listaFixa)
        } else {
            val filterPattern = query.lowercase().trim()

            val listaPesquisa = listaFixa.filter {
                it.getCamposPesquisa().contains(filterPattern)
            }

            listaFiltrada.addAll(listaPesquisa)
        }
        // Notifica o RecyclerView que os dados mudaram e a tela deve ser redesenhada.
        notifyDataSetChanged()
    }

}