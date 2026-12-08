package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenDataStore
import com.example.ternakku.data.model.AuthResult
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiException
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.NetworkException
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenDataStore: TokenDataStore
) {

    suspend fun login(identifier: String, password: String): Result<AuthResult> {
        return try {
            val trimmed = identifier.trim()
            val response = apiService.login(
                LoginRequest(
                    username = trimmed,
                    email = trimmed,
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val token = extractToken(body)
                if (!token.isNullOrBlank()) {
                    val username = extractUsername(body) ?: trimmed
                    tokenDataStore.saveSession(token, username)
                    Result.success(
                        AuthResult(
                            token = token,
                            username = username,
                            message = extractMessage(body) ?: "Login berhasil"
                        )
                    )
                } else {
                    Result.failure(ApiException(response.code(), "Token JWT tidak ditemukan pada respons server."))
                }
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Login gagal (Kode ${response.code()}). Periksa kembali kredensial."
                Result.failure(ApiException(response.code(), msg))
            }
        } catch (_: IOException) {
            Result.failure(NetworkException())
        } catch (e: Exception) {
            Result.failure(ApiException(0, e.message ?: "Terjadi kesalahan saat masuk."))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                Result.success(extractMessage(response.body()) ?: "Registrasi berhasil. Silakan masuk.")
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Registrasi gagal (Kode ${response.code()})."
                Result.failure(ApiException(response.code(), msg))
            }
        } catch (_: IOException) {
            Result.failure(NetworkException())
        } catch (e: Exception) {
            Result.failure(ApiException(0, e.message ?: "Terjadi kesalahan saat mendaftar."))
        }
    }

    suspend fun isLoggedIn(): Boolean = !tokenDataStore.getToken().isNullOrBlank()

    suspend fun getUsername(): String = tokenDataStore.getUsername().orEmpty()

    suspend fun logout() {
        tokenDataStore.clearSession()
    }

    private fun extractToken(element: JsonElement?): String? {
        if (element == null || !element.isJsonObject) return null
        val obj = element.asJsonObject
        val keys = listOf("token", "accessToken", "access_token")
        for (key in keys) {
            if (obj.has(key) && obj.get(key).isJsonPrimitive) {
                return obj.get(key).asString
            }
        }
        if (obj.has("data") && obj.get("data").isJsonObject) {
            val dataObj = obj.getAsJsonObject("data")
            for (key in keys) {
                if (dataObj.has(key) && dataObj.get(key).isJsonPrimitive) {
                    return dataObj.get(key).asString
                }
            }
        }
        return null
    }

    private fun extractUsername(element: JsonElement?): String? {
        if (element == null || !element.isJsonObject) return null
        val obj = element.asJsonObject
        val dataObj = obj.get("data")?.takeIf { it.isJsonObject }?.asJsonObject
        val sources = listOfNotNull(
            obj,
            dataObj,
            obj.get("user")?.takeIf { it.isJsonObject }?.asJsonObject,
            obj.get("account")?.takeIf { it.isJsonObject }?.asJsonObject,
            dataObj?.get("user")?.takeIf { it.isJsonObject }?.asJsonObject,
            dataObj?.get("account")?.takeIf { it.isJsonObject }?.asJsonObject
        )
        for (src in sources) {
            if (src.has("username") && src.get("username").isJsonPrimitive) {
                return src.get("username").asString
            }
        }
        return null
    }

    private fun extractMessage(element: JsonElement?): String? {
        if (element == null || !element.isJsonObject) return null
        val obj = element.asJsonObject
        return if (obj.has("message") && obj.get("message").isJsonPrimitive) {
            obj.get("message").asString
        } else {
            null
        }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val obj = JsonParser.parseString(errorBody).asJsonObject
            when {
                obj.has("message") && obj.get("message").isJsonPrimitive -> obj.get("message").asString
                obj.has("error") && obj.get("error").isJsonPrimitive -> obj.get("error").asString
                obj.has("errors") && obj.get("errors").isJsonArray -> {
                    val arr = obj.getAsJsonArray("errors")
                    if (arr.size() > 0 && arr[0].isJsonObject) {
                        val first = arr[0].asJsonObject
                        when {
                            first.has("msg") -> first.get("msg").asString
                            first.has("message") -> first.get("message").asString
                            else -> null
                        }
                    } else {
                        null
                    }
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}