package com.example.mydatasiswa.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mydatasiswa.modeldata.DataSiswa
import com.example.mydatasiswa.repositori.RepositoryDataSiswa
import com.example.mydatasiswa.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data object Loading : StatusUIDetail
    data object Error : StatusUIDetail
    data class Success(val siswa: DataSiswa) : StatusUIDetail
}

class DetailViewModel(savedStateHandle: SavedStateHandle, private val repository: RepositoryDataSiswa) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])
    var status by mutableStateOf<StatusUIDetail>(StatusUIDetail.Loading)
        private set
    var deleting by mutableStateOf(false)
        private set
    var deleteError by mutableStateOf(false)
        private set
    var deleted by mutableStateOf(false)
        private set

    init { load() }

    fun load() {
        viewModelScope.launch {
            status = StatusUIDetail.Loading
            status = try { StatusUIDetail.Success(repository.getSatuSiswa(id)) }
            catch (e: Exception) { if (e is CancellationException) throw e; StatusUIDetail.Error }
        }
    }

    fun delete() {
        if (deleting) return
        viewModelScope.launch {
            deleting = true
            deleteError = false
            try { deleted = repository.hapusSatuSiswa(id).isSuccessful; deleteError = !deleted }
            catch (e: Exception) { if (e is CancellationException) throw e; deleteError = true }
            finally { deleting = false }
        }
    }
}
