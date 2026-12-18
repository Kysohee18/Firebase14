package com.example.firebase14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase14.repository.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.example.firebase14.modeldata.Siswa
import kotlinx.coroutines.Job

sealed interface StatusDetailSiswa {
    data object Memuat : StatusDetailSiswa
    data object TidakDitemukan : StatusDetailSiswa
    data object Gagal : StatusDetailSiswa
    data class Siap(val siswa: Siswa) : StatusDetailSiswa
}

class DetailViewModel(
    private val id: Long,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {
    var statusDetail: StatusDetailSiswa by mutableStateOf(StatusDetailSiswa.Memuat)
        private set

    var statusHapus by mutableStateOf(StatusSimpan.Siap)
        private set

    private var loadJob: Job? = null

    fun loadSiswa() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusDetail = StatusDetailSiswa.Memuat
            statusDetail = try {
                val siswa = repositorySiswa.getSatuSiswa(id)
                if (siswa == null) StatusDetailSiswa.TidakDitemukan else StatusDetailSiswa.Siap(siswa)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                StatusDetailSiswa.Gagal
            }
        }
    }

    fun hapusSiswa() {
        if (statusDetail !is StatusDetailSiswa.Siap || statusHapus == StatusSimpan.Menyimpan) return
        statusHapus = StatusSimpan.Menyimpan
        viewModelScope.launch {
            statusHapus = try {
                repositorySiswa.hapusSatuSiswa(id)
                StatusSimpan.Berhasil
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                StatusSimpan.Gagal
            }
        }
    }
}
