package com.jalison955.butiquedocroche.activities

import android.os.Bundle
import android.util.Log
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.data.CodigosProd.getProximoCodigo
import com.jalison955.butiquedocroche.data.CodigosProd.incrementarCodigo
import com.jalison955.butiquedocroche.data.OpcoesDropdown.getOpcoesDropdown
import com.jalison955.butiquedocroche.data.Produtos
import com.jalison955.butiquedocroche.model.Produto
import com.jalison955.butiquedocroche.utils.MoneyTextWatcher
import com.jalison955.butiquedocroche.utils.ZeroPaddingTextWatcher

class CadastroProdutoActivity : BaseActivity() {

    private lateinit var categoria: AutoCompleteTextView
    private lateinit var codigo: TextInputEditText
    private lateinit var nome: TextInputEditText
    private lateinit var preco: TextInputEditText
    private lateinit var marca: TextInputEditText
    private lateinit var cor: TextInputEditText
    private lateinit var tamanho: TextInputEditText
    private lateinit var estoque: TextInputEditText
    private lateinit var unidade: AutoCompleteTextView
    private lateinit var descricao: TextInputEditText
    private lateinit var buttonAddCodigo: ImageButton
    private lateinit var buttonCadastrar: AppCompatButton
    private lateinit var buttonCancelar: Button

    private val db = Firebase.firestore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_produto)

        inicializarComponentes()

        setupActionBar("Cadastro de Produto", getDrawable(R.color.produto))

        buttonAddCodigo.setOnClickListener {

            if (categoria.text.isNullOrBlank()) {
                Toast.makeText(this, "Selecione uma categoria", Toast.LENGTH_SHORT).show()
            } else {
                  // Pega a categoria do seu EditText/Spinner
                getProximoCodigo(categoria.text.toString().lowercase()) { proximoCodigo ->
                    if (proximoCodigo != null) {
                        // Formata o código do produto como você desejar
                        //val prefixo = categoriaSelecionada.take(3).uppercase()
                        val codigoFormatado = proximoCodigo.toString().padStart(10, '0')

                        // Atualiza o EditText do código do produto na tela
                        codigo.setText(codigoFormatado)
                        codigo.error = null
                    } else {
                        // Esconde o loading e mostra um erro
                        Toast.makeText(this, "Não foi possível gerar o código para esta categoria.", Toast.LENGTH_SHORT).show()
                    }
                }
            }

        }

        buttonCadastrar.setOnClickListener {
            if (camposValidos()) {
                // --- AJUSTE NA LEITURA DO PREÇO ---
                val precoString = preco.text.toString()
                // Limpa a string, deixando apenas dígitos e a vírgula para conversão
                val precoLimpo = precoString.replace("[R$\\s.]".toRegex(), "").replace(",", ".")

                val produto = Produto(
                    id = codigo.text.toString(),
                    nome = nome.text.toString(),
                    categoria = categoria.text.toString(),
                    preco = if (precoLimpo.isNotBlank()) precoLimpo.toDouble() else 0.0,
                    cor = if (cor.text.toString().isNotBlank()) cor.text.toString() else "-",
                    estoque = if (estoque.text.toString().isNotBlank()) estoque.text.toString().toInt() else 1,
                    unidade = if (unidade.text.toString().isNotBlank()) unidade.text.toString() else "Unidade",
                    tamanho = if (tamanho.text.toString().isNotBlank()) tamanho.text.toString() else "-",
                    marca = if (marca.text.toString().isNotBlank()) marca.text.toString() else "-",
                    descricao = if (descricao.text.toString().isNotBlank()) descricao.text.toString() else "-",
                    imagens = listOf(""),
                )

                salvarProdutoNoFirestore(produto)
            }
        }

        buttonCancelar.setOnClickListener {
            finish()
        }

    }

    override fun onResume() {
        super.onResume()

        var nomesCategoria = mutableListOf<String>()
        var nomesUnidade = mutableListOf<String>()

        getOpcoesDropdown("categorias"){ categorias -> categorias.forEach { categoria -> nomesCategoria.add(categoria) } }
        getOpcoesDropdown("unidades"){ unidades -> unidades.forEach { unidade -> nomesUnidade.add(unidade) } }

        setupDropdown(nomesCategoria,R.id.autoCompleteCategoria) {
            categoria.setText(it, false)
            categoria.error = null
        }
        setupDropdown(nomesUnidade,R.id.autoCompleteUnidade) {
            unidade.setText(it, false)
            unidade.error = null
        }
    }

    private fun inicializarComponentes() {
        categoria = findViewById(R.id.autoCompleteCategoria)
        codigo = findViewById(R.id.edit_text_codigo)
        // ADICIONE ESTA LINHA PARA APLICAR A MÁSCARA/LIMITE
        codigo.addTextChangedListener(ZeroPaddingTextWatcher(codigo, 10))
        // 2. ADICIONA O LISTENER DE FOCO QUE FARÁ A FORMATAÇÃO
        codigo.setOnFocusChangeListener { view, hasFocus ->
            val editText = view as EditText
            var text = editText.text.toString()

            if (hasFocus) {
                // QUANDO O USUÁRIO CLICA:
                // Remove os zeros da frente para que ele possa digitar o número naturalmente.
                if (text.isNotEmpty()) {
                    val numericValue = text.toLongOrNull()
                    if (numericValue != null && numericValue > 0) {
                        editText.setText(numericValue.toString())
                    } else {
                        editText.setText("") // Se for "0000000000" ou inválido, limpa o campo.
                    }
                    editText.setSelection(editText.text.length) // Move o cursor para o final
                }
            } else {
                // QUANDO O USUÁRIO SAI DO CAMPO:
                // Pega o que ele digitou e aplica a formatação com zeros.
                if (text.isNotEmpty()) {
                    val paddedText = text.padStart(10, '0')
                    editText.setText(paddedText)
                } else {
                    // Se o campo ficou vazio, preenche com zeros.
                    editText.setText("0".repeat(10))
                }
            }
        }

        // 3. (OPCIONAL MAS RECOMENDADO) Define o valor inicial no onCreate
        // Isso garante que o campo comece formatado ao abrir a tela.
        //codigo.setText("0".repeat(10))
        nome = findViewById(R.id.edit_text_nome)
        preco = findViewById(R.id.edit_text_preco)
        preco.addTextChangedListener(MoneyTextWatcher(preco))
        marca = findViewById(R.id.edit_text_marca)
        cor = findViewById(R.id.edit_text_cor)
        tamanho = findViewById(R.id.edit_text_tamanho)
        estoque = findViewById(R.id.edit_text_estoque)
        unidade = findViewById(R.id.autoCompleteUnidade)
        descricao = findViewById(R.id.edit_text_descricao)
        buttonAddCodigo = findViewById(R.id.button_add_codigo)
        buttonCadastrar = findViewById(R.id.button_add_produto)
        buttonCancelar = findViewById(R.id.button_cancelar_prod)
    }

    private fun camposValidos(): Boolean {
        var camposValidos = true
        if (categoria.text.isNullOrBlank()) {
            categoria.error = "Campo obrigatório"
            camposValidos = false
        }
        if (codigo.text.isNullOrBlank()) {
            codigo.error = "Campo obrigatório"
            camposValidos = false
        }
        if (nome.text.isNullOrBlank()) {
            nome.error = "Campo obrigatório"
            camposValidos = false
        }
        if (preco.text.isNullOrBlank()) {
            preco.error = "Campo obrigatório"
            camposValidos = false
        }
        if (estoque.text.isNullOrBlank()) {
            estoque.error = "Campo obrigatório"
            camposValidos = false
        }

        if (!camposValidos)
            Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show()

        return camposValidos
    }

    private fun salvarProdutoNoFirestore(produto: Produto) {
        // Define a coleção "produtos" e usa o 'id' do produto como o ID do documento
        db.collection("produtos").document(produto.id)
            .set(produto)
            .addOnSuccessListener {
                // Sucesso!
                incrementarCodigo(produto.categoria.lowercase())

                Toast.makeText(this, "Produto cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                Produtos.clearCache()

                // Opcional: retornar para a tela anteriorc
                //setResult(RESULT_OK, intent)
                finish()
            }
            .addOnFailureListener { e ->
                // Falha!
                Toast.makeText(this, "Falha ao cadastrar: ${e.message}", Toast.LENGTH_LONG).show()
                Log.i("Erro", "Falha ao cadastrar: ${e.message}")
            }
    }
}