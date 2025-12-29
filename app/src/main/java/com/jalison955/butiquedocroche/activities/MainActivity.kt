package com.jalison955.butiquedocroche.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import com.jalison955.butiquedocroche.R;

class MainActivity: BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

   fun abrirApp(view: View) {
        val id = view.id

        if (id == R.id.textProdutos)
            startActivity(Intent(this, ProdutosActivity::class.java))
        else if (id == R.id.textClientes)
            startActivity(Intent(this, ClientesActivity::class.java))
        else if (id == R.id.textVendas)
            startActivity(Intent(this, VendasActivity::class.java))
    }
}