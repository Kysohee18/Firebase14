package com.example.firebase14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase14.repository.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.example.firebase14.modeldata.DetailSiswa
import com.example.firebase14.modeldata.UIStateSiswa
import com.example.firebase14.modeldata.isValid
import com.example.firebase14.modeldata.toDataSiswa

class EntryViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var statusSimpan by mutableStateOf(StatusSimpan.Siap)
        private set

    fun updateUiState(detailSiswa: DetailSiswa) {
        if (statusSimpan == StatusSimpan.Menyimpan) return
        uiStateSiswa = UIStateSiswa(detailSiswa, detailSiswa.isValid())
        statusSimpan = StatusSimpan.Siap
    }

    fun addSiswa() {
        if (!uiStateSiswa.isEntryValid || statusSimpan == StatusSimpan.Menyimpan) return
        statusSimpan = StatusSimpan.Menyimpan
        viewModelScope.launch {
            statusSimpan = try {
                repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
                StatusSimpan.Berhasil
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                StatusSimpan.Gagal
            }
        }
    }
}
