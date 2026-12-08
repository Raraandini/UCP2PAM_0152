package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class RegisterRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class Account(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("email")
    val email: String? = null
)

data class AuthResult(
    val token: String,
    val username: String,
    val message: String = "Login berhasil"
)

data class Hewan(
    @SerializedName("id")
    val id: Int = 0,
    @SerializedName("nama")
    val nama: String = "",
    @SerializedName("jenis")
    val jenis: String = "",
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    @SerializedName("harga")
    val harga: Int = 0,
    @SerializedName("status")
    val status: String = "tersedia"
)

data class HewanRequest(
    @SerializedName("nama")
    val nama: String,
    @SerializedName("jenis")
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    @SerializedName("harga")
    val harga: Int,
    @SerializedName("status")
    val status: String = "tersedia"
)
