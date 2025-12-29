package com.jalison955.butiquedocroche.model

import com.google.firebase.firestore.DocumentId

data class CodigoProd (
    @DocumentId
    var categoria: String = "",
    var proximo: Long = 1
)