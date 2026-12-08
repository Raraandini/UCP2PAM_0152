package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.UnauthorizedException
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val hewanList: List<Hewan> = emptyList(),
    val filteredList: List<Hewan> = emptyList(),
    val selectedHewan: Hewan? = null,
    val searchQuery: String = "",
    val statusFilter: String = "semua",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccess: Boolean = false,
    val actionMessage: String? = null,
    val isUnauthorized: Boolean = false
)

class HewanViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadHewan(search: String? = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getAllHewan(search)
            result.onSuccess { list ->
                _uiState.update { state ->
                    state.copy(
                        hewanList = list,
                        filteredList = applyFilters(list, state.searchQuery, state.statusFilter),
                        isLoading = false
                    )
                }
            }.onFailure { error ->
                handleFailure(error)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredList = applyFilters(state.hewanList, query, state.statusFilter)
            )
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadHewan(query)
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { state ->
            state.copy(
                statusFilter = status,
                filteredList = applyFilters(state.hewanList, state.searchQuery, status)
            )
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getHewanById(id)
            result.onSuccess { hewan ->
                _uiState.update { it.copy(selectedHewan = hewan, isLoading = false) }
            }.onFailure { error ->
                val cached = _uiState.value.hewanList.find { it.id == id }
                if (cached != null && error !is UnauthorizedException) {
                    _uiState.update { it.copy(selectedHewan = cached, isLoading = false) }
                } else {
                    handleFailure(error)
                }
            }
        }
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateInput(nama, jenis, tanggalLahir, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().takeIf { it.isNotEmpty() },
            harga = hargaText.trim().toInt(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = false) }
            val result = repository.createHewan(request)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        actionSuccess = true,
                        actionMessage = "Data ternak berhasil disimpan."
                    )
                }
                loadHewan()
            }.onFailure { error ->
                handleFailure(error)
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validationError = validateInput(nama, jenis, tanggalLahir, hargaText)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().takeIf { it.isNotEmpty() },
            harga = hargaText.trim().toInt(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = false) }
            val result = repository.updateHewan(id, request)
            result.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        selectedHewan = updated ?: it.selectedHewan,
                        actionSuccess = true,
                        actionMessage = "Perubahan berhasil disimpan."
                    )
                }
                loadHewan()
            }.onFailure { error ->
                handleFailure(error)
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = false) }
            val result = repository.deleteHewan(id)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        selectedHewan = null,
                        actionSuccess = true,
                        actionMessage = "Data ternak berhasil dihapus."
                    )
                }
                loadHewan()
            }.onFailure { error ->
                handleFailure(error)
            }
        }
    }

    fun resetActionState() {
        _uiState.update { it.copy(actionSuccess = false, actionMessage = null, errorMessage = null) }
    }

    fun resetUnauthorized() {
        _uiState.update { it.copy(isUnauthorized = false) }
    }

    private fun validateInput(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String
    ): String? {
        if (nama.isBlank()) return "Nama ternak wajib diisi."
        if (jenis.isBlank()) return "Jenis ternak wajib diisi."
        val harga = hargaText.trim().toIntOrNull()
        if (harga == null || harga <= 0) return "Harga harus berupa angka lebih dari 0."
        val tgl = tanggalLahir.trim()
        if (tgl.isNotEmpty() && !Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tgl)) {
            return "Format tanggal lahir harus YYYY-MM-DD."
        }
        return null
    }

    private fun applyFilters(list: List<Hewan>, query: String, statusFilter: String): List<Hewan> {
        val q = query.trim()
        return list.filter { hewan ->
            val matchStatus = statusFilter.equals("semua", ignoreCase = true) ||
                    hewan.status.equals(statusFilter, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                    hewan.nama.contains(q, ignoreCase = true) ||
                    hewan.jenis.contains(q, ignoreCase = true) ||
                    hewan.status.contains(q, ignoreCase = true)
            matchStatus && matchQuery
        }
    }

    private fun handleFailure(error: Throwable) {
        if (error is UnauthorizedException) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSubmitting = false,
                    isUnauthorized = true,
                    errorMessage = error.message
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSubmitting = false,
                    errorMessage = error.message ?: "Terjadi kesalahan."
                )
            }
        }
    }
}