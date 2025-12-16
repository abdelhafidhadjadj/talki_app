package com.example.chat.data.remote.model.response

import com.google.gson.annotations.SerializedName

data class EncryptionPreferencesResponse(
    @SerializedName("default_method")
    val defaultMethod: String? = "caesar",

    @SerializedName("caesar_shift")
    val caesarShift: Int? = 3,

    @SerializedName("vigenere_key")
    val vigenereKey: String? = "SECRET",

    @SerializedName("transposition_rails")
    val transpositionRails: Int? = 3,

    @SerializedName("substitution_map")
    val substitutionMap: Any? = null
)