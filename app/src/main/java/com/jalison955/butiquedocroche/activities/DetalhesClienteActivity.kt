package com.jalison955.butiquedocroche.activities

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.data.Clientes.getClientes
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda

class DetalhesClienteActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_cliente)

        val imageDetalhe = findViewById<ImageView>(R.id.image_det_cli)
        val textNomeDet = findViewById<TextView>(R.id.text_nome_det_cli)
        val textTelefoneDet = findViewById<TextView>(R.id.text_fone_det_cli)
        val textEhWhatsDet = findViewById<TextView>(R.id.text_eh_whats_det_cli)
        val textGastoDet = findViewById<TextView>(R.id.text_gastos_det_cli)
        val textSexoDet = findViewById<TextView>(R.id.text_sexo_det_cli)
        val textAniversarioDet = findViewById<TextView>(R.id.text_aniversario_det_cli)

        setupActionBar("Detalhes do Cliente", getDrawable(R.color.cliente))

        getClientes { clientes ->
            val cliente = getItemLista(clientes, "CLIENTE_ID")?.cliente

            if (cliente != null) {
                imageDetalhe.setImageResource(R.drawable.cliente_icon)
                textNomeDet.text = cliente.nome
                textTelefoneDet.text = cliente.telefone
                textEhWhatsDet.text = if (cliente.ehWhatsapp) "Sim" else "Não"
                textGastoDet.text = formatoMoeda(cliente.totalGasto)
                textSexoDet.text = cliente.sexo
                textAniversarioDet.text = cliente.aniversario
            }
        }
    }
}