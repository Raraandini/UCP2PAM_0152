package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken

class UnauthorizedException(message: String = "Sesi habis atau tidak terautentikasi. Silakan login kembali.") :
    Exception(message)

class HewanRepository(private val apiService: ApiService) {

    private val gson = Gson()

    suspend fun getAllHewan(search: String? = null): Result<List<Hewan>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getAllHewan(query)

            if (response.isSuccessful) {
                val list = parseHewanList(response.body())
                Result.success(list)
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(UnauthorizedException())
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memuat data hewan (Kode ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Network Error"}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)

            if (response.isSuccessful) {
                val hewan = parseSingleHewan(response.body())
                if (hewan != null) {
                    Result.success(hewan)
                } else {
                    Result.failure(Exception("Data hewan tidak ditemukan."))
                }
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(UnauthorizedException())
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal mengambil detail hewan (Kode ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Network Error"}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan?> {
        return try {
            val response = apiService.createHewan(request)

            if (response.isSuccessful) {
                Result.success(parseSingleHewan(response.body()))
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(UnauthorizedException())
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal menambahkan hewan (Kode ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Network Error"}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan?> {
        return try {
            val response = apiService.updateHewan(id, request)

            if (response.isSuccessful) {
                Result.success(parseSingleHewan(response.body()))
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(UnauthorizedException())
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memperbarui data hewan (Kode ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Network Error"}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteHewan(id)

            if (response.isSuccessful) {
                Result.success(Unit)
            } else if (response.code() == 401 || response.code() == 403) {
                Result.failure(UnauthorizedException())
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string())
                    ?: "Gagal menghapus data hewan (Kode ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage ?: "Network Error"}"))
        }
    }

    private fun parseHewanList(element: JsonElement?): List<Hewan> {
        if (element == null || element.isJsonNull) return emptyList()
        val listType = object : TypeToken<List<Hewan>>() {}.type

        return when {
            element.isJsonArray -> gson.fromJson(element, listType)
            element.isJsonObject -> {
                val obj = element.asJsonObject
                val arrayNode = when {
                    obj.has("data") && obj.get("data").isJsonArray -> obj.get("data")
                    obj.has("data") && obj.get("data").isJsonObject -> {
                        val inner = obj.getAsJsonObject("data")
                        when {
                            inner.has("rows") && inner.get("rows").isJsonArray -> inner.get("rows")
                            inner.has("hewan") && inner.get("hewan").isJsonArray -> inner.get("hewan")
                            inner.has("items") && inner.get("items").isJsonArray -> inner.get("items")
                            else -> null
                        }
                    }
                    obj.has("hewan") && obj.get("hewan").isJsonArray -> obj.get("hewan")
                    obj.has("rows") && obj.get("rows").isJsonArray -> obj.get("rows")
                    else -> null
                }
                if (arrayNode != null) gson.fromJson(arrayNode, listType) else emptyList()
            }
            else -> emptyList()
        }
    }

    private fun parseSingleHewan(element: JsonElement?): Hewan? {
        if (element == null || !element.isJsonObject) return null
        val obj = element.asJsonObject
        val target = when {
            obj.has("data") && obj.get("data").isJsonObject -> obj.getAsJsonObject("data")
            obj.has("hewan") && obj.get("hewan").isJsonObject -> obj.getAsJsonObject("hewan")
            obj.has("id") || obj.has("nama") -> obj
            else -> null
        }
        return target?.let { gson.fromJson(it, Hewan::class.java) }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val element = JsonParser.parseString(errorBody)
            if (element.isJsonObject) {
                val obj = element.asJsonObject
                when {
                    obj.has("message") && obj.get("message").isJsonPrimitive ->
                        obj.get("message").asString
                    obj.has("error") && obj.get("error").isJsonPrimitive ->
                        obj.get("error").asString
                    else -> null
                }
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
