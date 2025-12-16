package com.example.chat.domain.model

data class EncryptionPreferences(
    val defaultMethod: EncryptionMethod = EncryptionMethod.CAESAR,
    val caesarShift: Int = 3,
    val vigenereKey: String = "SECRET",
    val transpositionRails: Int = 3,
    val rsaPublicKey: String? = null
)