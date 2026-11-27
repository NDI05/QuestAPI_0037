package com.example.mydatasiswa.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mydatasiswa.modeldata.DataSiswa
import com.example.mydatasiswa.repositori.RepositoryDataSiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class DetailSiswa(
    val nama: String = "",
    val alamat: String = "",
    val telpon: String = ""
) {
    fun toDataSiswa() = DataSiswa(nama = nama.trim(), alamat = alamat.trim(), telpon = telpon.trim())
}

data class UIStateSiswa(
    val detailSiswa: DetailSiswa = DetailSiswa(),
    val isEntryValid: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submissionCompleted: Boolean = false
)

class EntryViewModel(
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa),
            isSubmitting = uiStateSiswa.isSubmitting
        )
    }

    fun addSiswa() {
        val detailSiswa = uiStateSiswa.detailSiswa
        if (!validasiInput(detailSiswa) || uiStateSiswa.isSubmitting) return

        viewModelScope.launch {
            uiStateSiswa = uiStateSiswa.copy(isSubmitting = true, errorMessage = null)
            try {
                val response = repositoryDataSiswa.postDataSiswa(detailSiswa.toDataSiswa())
                uiStateSiswa = if (response.isSuccessful) {
                    uiStateSiswa.copy(isSubmitting = false, submissionCompleted = true)
                } else {
                    uiStateSiswa.copy(
                        isSubmitting = false,
                        errorMessage = "Data belum berhasil disimpan. Coba lagi."
                    )
                }
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                uiStateSiswa = uiStateSiswa.copy(
                    isSubmitting = false,
                    errorMessage = "Server tidak dapat dihubungi. Periksa koneksi lalu coba lagi."
                )
            }
        }
    }

    fun consumeSubmissionCompleted() {
        uiStateSiswa = uiStateSiswa.copy(submissionCompleted = false)
    }

    private fun validasiInput(detailSiswa: DetailSiswa): Boolean =
        detailSiswa.nama.isNotBlank() &&
            detailSiswa.alamat.isNotBlank() &&
            detailSiswa.telpon.length == 13 &&
            detailSiswa.telpon.all { it.isDigit() }
}
