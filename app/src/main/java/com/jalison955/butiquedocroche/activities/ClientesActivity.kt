package com.jalison955.butiquedocroche.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.adapters.ClienteAdapter
import com.jalison955.butiquedocroche.adapters.ProdutoAdapter
import com.jalison955.butiquedocroche.data.Clientes.getClientes
import com.jalison955.butiquedocroche.data.Produtos.getProdutos

class ClientesActivity : BaseActivity() {

    private lateinit var clienteAdapter: ClienteAdapter
    private lateinit var rvClientes: RecyclerView


    private var selectCliente = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clientes)

        setupActionBar("Clientes", getDrawable(R.color.cliente))

        val buttonCadCliente = findViewById<AppCompatButton>(R.id.button_cad_cliente)
        val buttonSelectCliUndef = findViewById< ImageButton>(R.id.button_envia_cli_undef)
        val linearCliUndef = findViewById<View>(R.id.linear_cliente_undef)



        selectCliente = intent.getBooleanExtra("SELECT", false)
        rvClientes = findViewById(R.id.rv_clientes)

        if (selectCliente) {
            linearCliUndef.visibility = View.VISIBLE
        }

        getClientes { clientes ->
            clienteAdapter = ClienteAdapter(clientes, selectCliente)
            setupRecyclerView(rvClientes, clienteAdapter)
        }

        buttonCadCliente.setOnClickListener {
            startActivity(Intent(this, CadastroClienteActivity::class.java))
        }

        buttonSelectCliUndef.setOnClickListener {
            val intent = Intent(this, ResumoVendaActivity::class.java).apply {
                putExtra("CLIENTE_ID", "00000")
            }

            setResult(Activity.RESULT_OK, intent) // Defina o resultado como "OK"

            Toast.makeText(
                this,
                "Cliente sem identificação",
                Toast.LENGTH_SHORT
            ).show()

            finish()

        }
    }

    override fun onRestart() {
        super.onRestart()
        getClientes { clientes ->
            clienteAdapter = ClienteAdapter(clientes, selectCliente)
            setupRecyclerView(rvClientes, clienteAdapter)
            invalidateOptionsMenu()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        if (::clienteAdapter.isInitialized) {
            setupSearchMenu(menu!!, R.drawable.borda_pesquisa_cli, clienteAdapter)
        }

        return super.onCreateOptionsMenu(menu)
    }
}