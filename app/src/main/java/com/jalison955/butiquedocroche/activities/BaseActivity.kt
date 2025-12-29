package com.jalison955.butiquedocroche.activities

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.model.Filtro
import com.jalison955.butiquedocroche.model.Id

abstract class BaseActivity : AppCompatActivity() {

    fun setupActionBar(title: String, background: Drawable?) {
        // Acessa a supportActionBar da Activity onde a função foi chamada
        supportActionBar?.apply {
            // Define o título
            this.title = title
            // Define o fundo
            setBackgroundDrawable(background)
            // Habilita a exibição do botão "Up" (seta de voltar)
            setDisplayHomeAsUpEnabled(true)
        }
    }
//---------------------------------------------------------------------------------------------------
    fun <U : RecyclerView.ViewHolder> setupRecyclerView(
        recyclerView: RecyclerView,
        adapter: RecyclerView.Adapter<U>
    ) {
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
//---------------------------------------------------------------------------------------------------
    fun <T: Id>getItemLista(lista: List<T>, putExtra: String): T? {
        val lista = lista
        val itemId = intent.getStringExtra(putExtra)
        if (itemId != null) {
            return lista.find { it.id == itemId }
        }
        return null
    }
//---------------------------------------------------------------------------------------------------
    fun setupSearchMenu(
        menu: Menu,
        fundoEditText: Int,
        adapter: Filtro
    ) {
        menuInflater.inflate(R.menu.pesquisa_menu, menu)

        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView
        val searchEditText = searchView?.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)

        searchView?.queryHint = "Pesquisar..."

        searchEditText?.setBackgroundResource(fundoEditText)
        searchEditText?.setHintTextColor(ContextCompat.getColor(this, R.color.cinza_fundo))
        searchEditText?.setTextColor(Color.WHITE)
        searchEditText?.setPadding(30, 0, 0, 0) // Define o padding
        searchEditText?.setHintTextColor(getResources().getColor(R.color.cinza_fundo, null)) // Define a cor do texto do hint
        searchEditText?.setTextColor(Color.WHITE) // Define a cor do texto digitado

        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean { // Chamado quando botao confirma é pressionado
                adapter.filter(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean { // Chamado quando cada letra é digitada
                adapter.filter(newText)
                return true
            }
        })
    }
//---------------------------------------------------------------------------------------------------
    fun setupDropdown(
        opcaoList: List<String>,
        dropdown: Int,
        onItemSelected: (selectedItem: String) -> Unit
    ) {
        val opcoes = opcaoList
        val autoCompleteTextView = findViewById<AutoCompleteTextView>(dropdown)
        val adapter = ArrayAdapter(this, R.layout.dropdown_item_layout, opcoes)

        autoCompleteTextView.setAdapter(adapter)
        autoCompleteTextView.setDropDownBackgroundResource(R.color.white)

        autoCompleteTextView.setOnItemClickListener { parent, view, position, id ->
            onItemSelected(parent.getItemAtPosition(position).toString())
        }
    }
//---------------------------------------------------------------------------------------------------
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

}