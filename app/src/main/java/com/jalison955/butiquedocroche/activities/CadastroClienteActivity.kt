package com.jalison955.butiquedocroche.activities

import android.os.Bundle
import android.util.Log
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.core.widget.addTextChangedListener
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.data.Clientes
import com.jalison955.butiquedocroche.model.Cliente
import com.jalison955.butiquedocroche.utils.DateTextWatcher
import com.jalison955.butiquedocroche.utils.PhoneTextWatcher

class CadastroClienteActivity : BaseActivity() {

    private lateinit var nome: TextInputEditText
    private lateinit var sexo: AutoCompleteTextView
    private lateinit var aniversario: TextInputEditText
    private lateinit var fone: TextInputEditText
    private lateinit var ehWhats: AutoCompleteTextView
    private lateinit var buttonCadastrar: AppCompatButton
    private lateinit var buttonCancelar: Button

    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_cliente)

        inicializarComponentes()

        setupActionBar("Cadastro de Cliente", getDrawable(R.color.cliente))

        buttonCadastrar.setOnClickListener {
            if (camposValidos()) {
                val cliente = Cliente(
                    nome = nome.text.toString(),
                    sexo = if (sexo.text.toString().isNotBlank()) sexo.text.toString() else "-",
                    aniversario = if (aniversario.text.toString().isNotBlank()) aniversario.text.toString() else "-",
                    telefone = fone.text.toString(),
                    ehWhatsapp = if (ehWhats.text.toString() == "Sim") true else false,
                )

                salvarClienteNoFirestore(cliente)
            }
        }

        buttonCancelar.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        setupDropdown(listOf("Masculino", "Feminino", "Outro"), R.id.autoCompleteSexo) {
            sexo.setText(it, false)
            sexo.error = null
        }
        setupDropdown(listOf("Sim", "Não"), R.id.autoCompleteWhats) {
            ehWhats.setText(it, false)
            ehWhats.error = null
        }
    }


    private fun inicializarComponentes() {
        nome = findViewById(R.id.edit_text_nome_cli)
        sexo = findViewById(R.id.autoCompleteSexo)
        aniversario = findViewById(R.id.edit_text_aniversario)
        // APLIQUE A MÁSCARA
        aniversario.addTextChangedListener(DateTextWatcher(aniversario))
        fone = findViewById(R.id.edit_text_telefone)
        // APLIQUE A MÁSCARA
        fone.addTextChangedListener(PhoneTextWatcher(fone))
        ehWhats = findViewById(R.id.autoCompleteWhats)
        buttonCadastrar = findViewById(R.id.button_cad_cli)
        buttonCancelar = findViewById(R.id.button_cancelar_cli)
    }

    private fun camposValidos(): Boolean {
        var camposValidos = true

        if (nome.text.isNullOrBlank()) {
            nome.error = "Campo obrigatório"
            camposValidos = false
        }
        if (fone.text.isNullOrBlank()) {
            fone.error = "Campo obrigatório"
            camposValidos = false
        }
        if (ehWhats.text.isNullOrBlank()) {
            ehWhats.error = "Campo obrigatório"
            camposValidos = false
        }

        if (!aniversario.text.isNullOrBlank()) {
            val data = aniversario.text.toString()

            if (data.length != 5) {
                aniversario.error = "Data inválida"
                camposValidos = false
            } else {
                val dia = data.take(2).toIntOrNull() ?: 0
                val mes = data.takeLast(2).toIntOrNull() ?: 0

                Log.d("aniversario", "dia: $dia, mes: $mes")

                if (
                    (dia < 1 || mes < 1 || mes > 12) ||
                    (mes == 2 && dia > 29) ||
                    (mes == 4 || mes == 6 || mes == 9 || mes == 11 && dia > 30) ||
                    (mes == 1 || mes == 3 || mes == 5 || mes == 7 || mes == 8 || mes == 10 || mes == 12 && dia > 31)
                ) {
                    aniversario.error = "Data inválida"
                    camposValidos = false
                }
            }

        }

        if (!camposValidos)
            Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show()

        return camposValidos
    }

    private fun salvarClienteNoFirestore(cliente: Cliente) {
        // Define a coleção "produtos" e usa o 'id' do produto como o ID do documento
        db.collection("clientes")
            .add(cliente)
            .addOnSuccessListener {
                Toast.makeText(this, "Cliente cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                Clientes.clearCache()

                //setResult(RESULT_OK, intent)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Falha ao cadastrar: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}