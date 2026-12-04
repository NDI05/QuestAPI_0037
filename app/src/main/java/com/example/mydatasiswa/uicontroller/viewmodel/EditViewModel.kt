package com.example.mydatasiswa.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mydatasiswa.modeldata.DataSiswa
import com.example.mydatasiswa.repositori.RepositoryDataSiswa
import com.example.mydatasiswa.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(savedStateHandle: SavedStateHandle, private val repository: RepositoryDataSiswa) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])
    var detail by mutableStateOf(DetailSiswa())
        private set
    var loading by mutableStateOf(true)
        private set
    var loadError by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var saveError by mutableStateOf(false)
        private set
    var saved by mutableStateOf(false)
        private set
    val valid: Boolean get() = detail.nama.isNotBlank() && detail.alamat.isNotBlank() && detail.telpon.length == 13 && detail.telpon.all(Char::isDigit)

    init { load() }

    fun load() {
        viewModelScope.launch {
            loading = true
            loadError = false
            try {
                val siswa = repository.getSatuSiswa(id)
                detail = DetailSiswa(siswa.nama, siswa.alamat, siswa.telpon)
            } catch (e: Exception) { if (e is CancellationException) throw e; loadError = true }
            finally { loading = false }
        }
    }

    fun update(value: DetailSiswa) { detail = value; saveError = false }

    fun save() {
        if (!valid || saving) return
        viewModelScope.launch {
            saving = true
            saveError = false
            try {
                val data = DataSiswa(id, detail.nama.trim(), detail.alamat.trim(), detail.telpon.trim())
                saved = repository.editSatuSiswa(id, data).isSuccessful
                saveError = !saved
            } catch (e: Exception) { if (e is CancellationException) throw e; saveError = true }
            finally { saving = false }
        }
    }
}
