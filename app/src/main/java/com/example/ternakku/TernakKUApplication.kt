package com.example.ternakku

import android.app.Application
import com.example.ternakku.data.local.TokenDataStore
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class TernakKUApplication : Application() {

    val tokenDataStore: TokenDataStore by lazy {
        TokenDataStore(applicationContext)
    }

    val apiService by lazy {
        ApiClient.create(tokenDataStore)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenDataStore)
    }

    val hewanRepository: HewanRepository by lazy {
        HewanRepository(apiService)
    }
}