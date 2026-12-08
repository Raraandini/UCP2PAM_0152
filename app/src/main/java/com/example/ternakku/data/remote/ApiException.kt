package com.example.ternakku.data.remote

open class ApiException(
    val statusCode: Int,
    override val message: String
) : Exception(message)

class UnauthorizedException(
    message: String = "Sesi berakhir atau tidak terautentikasi. Silakan masuk kembali."
) : ApiException(401, message)

class NetworkException(
    message: String = "Tidak dapat terhubung ke server. Pastikan backend berjalan."
) : ApiException(0, message)
