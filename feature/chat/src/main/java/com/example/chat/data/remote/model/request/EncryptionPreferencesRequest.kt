package com.example.chat.data.remote.model.request

import com.google.gson.annotations.SerializedName

data class EncryptionPreferencesRequest(
    @SerializedName("default_method")
    val defaultMethod: String,

    @SerializedName("caesar_shift")
    val caesarShift: Int,

    @SerializedName("vigenere_key")
    val vigenereKey: String,

    @SerializedName("transposition_rails")
    val transpositionRails: Int,

    @SerializedName("substitution_map")
    val substitutionMap: Any? = null
)