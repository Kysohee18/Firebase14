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

sealed interface StatusUiSiswa {
    data object Loading : StatusUiSiswa
    data object Error : StatusUiSiswa
    data class Success(val siswa: List<Siswa>) : StatusUiSiswa
}

class HomeViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {
    var statusUiSiswa: StatusUiSiswa by mutableStateOf(StatusUiSiswa.Loading)
        private set

    private var loadJob: Job? = null

    fun loadSiswa() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusUiSiswa = StatusUiSiswa.Loading
            statusUiSiswa = try {
                StatusUiSiswa.Success(repositorySiswa.getDataSiswa())
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                StatusUiSiswa.Error
            }
        }
    }
}
