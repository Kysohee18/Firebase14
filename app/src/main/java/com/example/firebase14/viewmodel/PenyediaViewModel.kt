package com.example.firebase14.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.firebase14.repository.AplikasiDataSiswa
import com.example.firebase14.view.route.DestinasiDetail
import com.example.firebase14.view.route.DestinasiEdit

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(repository()) }
        initializer { EntryViewModel(repository()) }
        initializer {
            DetailViewModel(checkNotNull(createSavedStateHandle()[DestinasiDetail.itemIdArg]), repository())
        }
        initializer {
            EditViewModel(checkNotNull(createSavedStateHandle()[DestinasiEdit.itemIdArg]), repository())
        }
    }

    private fun CreationExtras.repository() =
        (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiDataSiswa)
            .container.repositorySiswa
}
