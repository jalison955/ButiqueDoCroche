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
import com.jalison955.butiquedocroche.activities.DetalhesClienteActivity
import com.jalison955.butiquedocroche.model.Cliente
import com.jalison955.butiquedocroche.model.ClienteItem
import com.jalison955.butiquedocroche.model.Filtro

class ClienteAdapter (
    clientes: List<ClienteItem>,
    private val selectCliente: Boolean
): BaseAdapter<ClienteItem, ClienteAdapter.ClienteViewHolder>(clientes), Filtro {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val itemView = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)

        return ClienteViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = listaFiltrada[position].cliente
        val context = holder.itemView.context

        holder.imageCliente.setImageResource(R.drawable.cliente_icon)
        holder.textNomeCliente.text = cliente.nome
        holder.textTelefoneCliente.text = cliente.telefone
        holder.buttonSelectCliente.visibility = if (selectCliente) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalhesClienteActivity::class.java).apply {
                putExtra("CLIENTE_ID", cliente.id)
            }

            context.startActivity(intent)
        }

        holder.buttonSelectCliente.setOnClickListener {
            if (context is Activity) {
                val returnIntent = Intent() // servirá como "pacote de dados" de retorno

                returnIntent.putExtra("CLIENTE_ID", cliente.id)
                context.setResult(Activity.RESULT_OK, returnIntent) // Defina o resultado como "OK"

                Toast.makeText(
                    context,
                    "Cliente ${cliente.nome} ${if (cliente.sexo == "Masculino") "selecionado" else "selecionada"}",
                    Toast.LENGTH_SHORT
                ).show()

                context.finish()
            }
        }
    }

    inner class ClienteViewHolder(itemView: View): ViewHolder(itemView) {
        val imageCliente = itemView.findViewById<ImageView>(R.id.image_cliente)
        val textNomeCliente = itemView.findViewById<TextView>(R.id.text_nome_cliente)
        val textTelefoneCliente = itemView.findViewById<TextView>(R.id.text_telefone_cliente)
        val buttonSelectCliente = itemView.findViewById<ImageButton>(R.id.button_envia_cli)

    }
}