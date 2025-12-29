package com.jalison955.butiquedocroche.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.jalison955.butiquedocroche.model.CodigoProd

object CodigosProd {

    private const val TAG = "CodigosProd"
    private val db = Firebase.firestore
    /*
     * Busca o próximo número de código disponível para uma categoria específica.
     * @param categoria O nome da categoria (ex: "amigurumis").
     * @param callback Uma função que será chamada com o número do próximo código, ou null se falhar.
     */
    fun getProximoCodigo(categoria: String, callback: (proximoCodigo: Long?) -> Unit) {
        // O ID do documento é o próprio nome da categoria para acesso rápido
        db.collection("codigos_prod").document(categoria)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    // Converte o documento para nossa data class
                    val codigoProd = document.toObject(CodigoProd::class.java)
                    val proximo = codigoProd?.proximo
                    Log.d(TAG, "Próximo código para '$categoria' é $proximo")
                    callback(proximo)
                } else {
                    Log.w(TAG, "Documento de código para a categoria '$categoria' não encontrado.")
                    // Você pode decidir criar um novo aqui se desejar, ou apenas falhar.
                    // Ex: criarNovoContador(categoria, callback)
                    callback(null)
                }
            }
            .addOnFailureListener { exception ->
                Log.e(TAG, "Erro ao buscar próximo código para '$categoria'", exception)
                callback(null)
            }
    }

    /**
     * Incrementa o contador 'proximo' para uma categoria específica no Firestore.
     * Esta função deve ser chamada APÓS o produto ser salvo com sucesso.
     *
     * @param categoria O nome da categoria a ser incrementada.
     */
    fun incrementarCodigo(categoria: String) {
        db.collection("codigos_prod").document(categoria)
            .update("proximo", FieldValue.increment(1))
            .addOnSuccessListener {
                Log.d(TAG, "Código para a categoria '$categoria' incrementado com sucesso.")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Falha ao incrementar código para a categoria '$categoria'", e)
                // Aqui você pode implementar uma lógica de retentativa ou log de erro.
            }
    }

    /*
     * Função auxiliar opcional para criar um novo contador se uma categoria não existir.
     *
    private fun criarNovoContador(categoria: String, callback: (proximoCodigo: Long?) -> Unit) {
        val novoCodigoProd = CodigoProd(categoria = categoria, proximo = 1L)
        collectionRef.document(categoria).set(novoCodigoProd)
            .addOnSuccessListener {
                Log.d(TAG, "Novo contador para a categoria '$categoria' criado.")
                callback(1L)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Falha ao criar novo contador para '$categoria'", e)
                callback(null)
            }
    }
    */
}
