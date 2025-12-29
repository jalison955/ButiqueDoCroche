/*
* kotlin usa inferência de tipos
* use var para variáveis e val para constantes
*
* Java usa var para inferência de tipos também
*
*
*
*
*
*
*
*
*
* */




/*
// Salvar um Produto no Firestore

// Supondo que você tenha uma referência à coleção "produtos"
// firestore.collection("produtos").add(produtoLinha)
//     .addOnSuccessListener { documentReference ->
//         Log.d("Firestore", "Produto adicionado com ID: ${documentReference.id}")
//         // Você pode querer atualizar o ID no seu objeto local produtoLinha.id = documentReference.id
//     }
//     .addOnFailureListener { e ->
//         Log.w("Firestore", "Erro ao adicionar produto", e)
//     }

/*private fun salvarProdutosMockadosNoFirestore() {
        getProdutos { produtosMockados ->
            val batch = db.batch()

            for (produtoItem in produtosMockados) {
                val produto = produtoItem.produto
                val docRef = db.collection("produtos").document(produto.id)
                batch.set(docRef, produto)
            }

            batch.commit()
                .addOnSuccessListener {
                    Log.d("CadastroProduto", "Produtos mockados salvos com sucesso!")
                    Toast.makeText(this, "Produtos mockados salvos com sucesso!", Toast.LENGTH_LONG).show()
                }
                .addOnFailureListener { e ->
                    Log.e("CadastroProduto", "Erro ao salvar produtos mockados", e)
                    Toast.makeText(this, "Erro ao salvar produtos mockados: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }*/

/*
// No Firestore, o documento produtoLinha se pareceria com algo assim:
{"id": "auto_gerado_pelo_firestore",
  "nome": "Linha de Algodão Fina",
  "categoria": "LINHAS", // O enum será salvo como String
  "imagens": ["url_imagem_linha1.jpg", "url_imagem_linha2.jpg"],
  "preco": 15.99,
  "detalhes": {
    "tipoDetalhe": "LINHA", // Campo chave!
    "corCodigo": "#FFC0CB",
    "corNome": "Rosa Bebê",
    "metragem": 200,
    "pesoGr": 50
  }
}
*/

/*
 * •Ao buscar um documento do Firestore, você receberá um DocumentSnapshot.
 * •Você pode convertê-lo diretamente para ProdutoImpl::class.java. No entanto, o campo detalhes
 * será um HashMap genérico.
 * •Você precisará inspecionar o campo tipoDetalhe dentro do mapa detalhes para então converter esse
 * mapa para a data class de detalhes correta.
 */

// Exemplo conceitual de leitura e desserialização
// firestore.collection("produtos").document("id_do_produto_especifico").get()
//    .addOnSuccessListener { documentSnapshot ->
//        if (documentSnapshot.exists()) {
//            val produtoMap = documentSnapshot.data // Isso é um Map<String, Any>
//
//            // Extrair campos comuns
//            val id = documentSnapshot.id
//            val nome = produtoMap?.get("nome") as String
//            val categoriaStr = produtoMap?.get("categoria") as String
//            val categoria = CategoriaProduto.valueOf(categoriaStr)
//            val imagens = produtoMap?.get("imagens") as List<String>
//            val preco = produtoMap?.get("preco") as Double
//
//            // Desserializar Detalhes
//            val detalhesMap = produtoMap?.get("detalhes") as? Map<String, Any>
//            var detalhesDoProduto: Detalhes = DetalhesGenerico(descricaoAdicional = "Detalhes não reconhecidos") // Fallback
//
//            detalhesMap?.let { details ->
//                when (details["tipoDetalhe"] as? String) {
//                    "LINHA" -> {
//                        detalhesDoProduto = DetalhesLinha(
//                            corCodigo = details["corCodigo"] as String,
//                            corNome = details["corNome"] as String,
//                            metragem = (details["metragem"] as Long).toInt(), // Firestore pode retornar números como Long
//                            pesoGr = (details["pesoGr"] as Long).toInt()
//                        )
//                    }
//                    "ROUPA" -> {
//                        detalhesDoProduto = DetalhesRoupa(
//                            corNome = details["corNome"] as String,
//                            tamanho = details["tamanho"] as String
//                        )
//                    }
//                    "AMIGURUMI" -> {
//                        detalhesDoProduto = DetalhesAmigurumi(
//                            personagem = details["personagem"] as String,
//                            corNome = details["corNome"] as String,
//                            alturaCm = details["alturaCm"] as Double,
//                            larguraCm = details["larguraCm"] as Double,
//                            profundidadeCm = details["profundidadeCm"] as Double
//                        )
//                    }
//                    // Adicione outros cases conforme necessário
//                }
//            }
//
//            val produtoRecuperado = ProdutoImpl(id, nome, categoria, imagens, preco, detalhesDoProduto)
//            // Use o produtoRecuperado
//
//        } else {
//            Log.d("Firestore", "Nenhum produto encontrado com esse ID")
//        }
//    }
//    .addOnFailureListener { e ->
//        Log.w("Firestore", "Erro ao buscar produto", e)
//    }

/* Considerações Adicionais:

// Você pode consultar campos dentro do mapa detalhes no Firestore, por ex:
firestore.collection("produtos").whereEqualTo("detalhes.corNome", "Azul")).

// Se você precisar de nomes diferentes no Firestore você pode usar a anotação @PropertyName
// Exemplo com @PropertyName
data class DetalhesLinha(
    @get:PropertyName("cor_codigo") @set:PropertyName("cor_codigo") var corCodigo: String,
    @get:PropertyName("cor_nome") @set:PropertyName("cor_nome") var corNome: String,
    // ...
    override val tipoDetalhe: String = "LINHA"
) : Detalhes

// Lembre-se de adicionar as dependências do Firestore ao seu projeto Android no arquivo
// build.gradle.kts (módulo app):
dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.0.0")) // Verifique a versão mais recente
    implementation("com.google.firebase:firebase-firestore-ktx")
    // ... outras dependências
}

*/