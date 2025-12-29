package com.jalison955.butiquedocroche.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.DialogFragment
import com.jalison955.butiquedocroche.R
import com.jalison955.butiquedocroche.utils.DecimalMaskTextWatcher
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoMoeda
import com.jalison955.butiquedocroche.utils.NumberFormats.formatoPorcentagem

class DescontoDialogFragment : DialogFragment() {

    // 1. Interface para comunicar o resultado para a Activity
    interface DescontoDialogListener {
        fun onDescontoAplicado(valor: Double, tipo: TipoDesconto)
    }

    enum class TipoDesconto {
        VALOR, PORCENTAGEM
    }

    companion object {
        private const val ARG_SUBTOTAL = "subtotal"

        fun newInstance(subtotal: Double): DescontoDialogFragment {
            val fragment = DescontoDialogFragment()
            val args = Bundle()
            args.putDouble(ARG_SUBTOTAL, subtotal)
            fragment.arguments = args
            return fragment
        }
    }

    // Propriedade para guardar o subtotal
    private var subtotal: Double = 0.0

    private var descontoValido = true

    private var listener: DescontoDialogListener? = null

    fun setDescontoDialogListener(listener: DescontoDialogListener) {
        this.listener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Infla o layout para este fragment
        return inflater.inflate(R.layout.dialog_desconto, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Encontra os componentes do layout do dialog
        val radioGroup = view.findViewById<RadioGroup>(R.id.radio_group_tipo_desconto)
        val radioReais = view.findViewById<RadioButton>(R.id.radio_button_reais)
        val editTextValor = view.findViewById<EditText>(R.id.edit_text_valor_desconto)
        val btnCancelar = view.findViewById<Button>(R.id.button_cancelar_desconto)
        val btnAplicar = view.findViewById<AppCompatButton>(R.id.button_aplicar_desconto)
        val textReal = view.findViewById<TextView>(R.id.text_real)
        val textPercentual = view.findViewById<TextView>(R.id.text_percentual)
        val textSubtotalDialog = view.findViewById<TextView>(R.id.text_subtotal_dialog)
        val textSimbolo = view.findViewById<TextView>(R.id.text_simbolo)
        val textAlerta = view.findViewById<TextView>(R.id.text_alerta)

        // --- LÓGICA DE MÁSCARA ---
        // Função para atualizar os textos de preview (R$ e %)
        fun atualizarPreview(valorDigitado: Double) {
            editTextValor.setTextColor(resources.getColor(R.color.black, null))
            textAlerta.visibility = View.GONE
            descontoValido = true
            if (radioReais.isChecked) {
                if (valorDigitado > subtotal) {
                    editTextValor.setTextColor(resources.getColor(R.color.primaria, null))
                    textAlerta.visibility = View.VISIBLE
                    textAlerta.text = "O desconto não pode ser maior que o subtotal."
                    descontoValido = false
                }

                val percentualCalculado = if (subtotal > 0) (valorDigitado / subtotal) * 100 else 0.0
                textPercentual.text = formatoPorcentagem(percentualCalculado)
            } else {
                if (valorDigitado > 100.0) {
                    editTextValor.setTextColor(resources.getColor(R.color.primaria, null))
                    textAlerta.visibility = View.VISIBLE
                    textAlerta.text = "O desconto não pode ser maior que 100%"
                    descontoValido = false
                }

                val valorCalculado = subtotal * (valorDigitado / 100.0)
                textReal.text = formatoMoeda(valorCalculado)
            }
        }

        // 1. Crie DUAS instâncias da máscara, uma para cada caso.
        val maskValor = DecimalMaskTextWatcher(editTextValor, 2) { valorNumerico ->
            atualizarPreview(valorNumerico)
        }
        val maskPercentual = DecimalMaskTextWatcher(editTextValor, 1) { valorNumerico ->
            atualizarPreview(valorNumerico)
        }

        // 2. Adiciona ou remove a máscara CORRETA dependendo do tipo de desconto selecionado
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            editTextValor.text.clear() // Limpa o campo ao trocar

            if (checkedId == R.id.radio_button_reais) {
                // Configura para VALOR
                editTextValor.removeTextChangedListener(maskPercentual) // Remove a máscara antiga
                editTextValor.addTextChangedListener(maskValor)       // Adiciona a máscara nova
                editTextValor.hint = "0,00"
                textReal.visibility = View.GONE
                textPercentual.visibility = View.VISIBLE
                textSimbolo.text = "R$"
            } else {
                // Configura para PORCENTAGEM
                editTextValor.removeTextChangedListener(maskValor)      // Remove a máscara antiga
                editTextValor.addTextChangedListener(maskPercentual)  // Adiciona a máscara nova
                editTextValor.hint = "0,0"
                textReal.visibility = View.VISIBLE
                textPercentual.visibility = View.GONE
                textSimbolo.text = "%"
            }
            atualizarPreview(0.0) // Zera os previews
        }

        // 3. Aplica a máscara inicial (de valor)
        editTextValor.addTextChangedListener(maskValor)

        // Configuração inicial da visibilidade
        radioGroup.check(R.id.radio_button_reais) // Começa com Reais selecionado
        textSubtotalDialog.text = formatoMoeda(subtotal)
        atualizarPreview(0.0)
        textReal.visibility = View.GONE
        textPercentual.visibility = View.VISIBLE

        btnCancelar.setOnClickListener {
            dismiss() // Fecha o dialog
        }

        // Listener do botão Aplicar ajustado
        btnAplicar.setOnClickListener {
            val valorTexto = editTextValor.text.toString()
            if (valorTexto.isBlank()) {
                Toast.makeText(context, "Por favor, insira um valor", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Converte o valor para Double, tratando a vírgula do formato pt-BR
            val valorDesconto = valorTexto.replace(',', '.').toDoubleOrNull()
            if (valorDesconto == null || !descontoValido) {
                Toast.makeText(context, "Valor inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val tipoSelecionado = if (radioReais.isChecked) TipoDesconto.VALOR else TipoDesconto.PORCENTAGEM
            listener?.onDescontoAplicado(valorDesconto, tipoSelecionado)
            dismiss()
        }
    }

    // Opcional: Define um estilo para o dialog para remover a barra de título padrão
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Pega o subtotal passado nos argumentos
        arguments?.let {
            subtotal = it.getDouble(ARG_SUBTOTAL)
        }
        // Estilo do Dialog
        setStyle(STYLE_NO_TITLE, android.R.style.Theme_DeviceDefault_Light_Dialog_MinWidth)
    }
}