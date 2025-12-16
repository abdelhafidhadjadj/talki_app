package com.example.chat.domain.model

enum class EncryptionMethod(val displayName: String) {
    CAESAR("Caesar Cipher"),
    VIGENERE("Vigenère Cipher"),
    TRANSPOSITION("Transposition"),
    RSA("RSA Encryption"),
    HYBRID("Hybrid Encryption"),
    NONE("No Encryption");

    companion object {
        fun fromString(value: String?): EncryptionMethod {
            return entries.find {
                it.name.equals(value, ignoreCase = true)
            } ?: NONE
        }
    }
}