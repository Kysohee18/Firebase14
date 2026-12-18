package com.example.firebase14.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase14.R
import com.example.firebase14.view.route.DestinasiEdit
import com.example.firebase14.viewmodel.EditViewModel
import com.example.firebase14.viewmodel.PenyediaViewModel
import com.example.firebase14.viewmodel.StatusDetailSiswa
import com.example.firebase14.viewmodel.StatusSimpan

@Composable
fun EditSiswaScreen(
    navigateBack: () -> Unit,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val status = viewModel.statusSimpan
    BackHandler(enabled = status == StatusSimpan.Menyimpan) { }
    LaunchedEffect(status) {
        if (status == StatusSimpan.Berhasil) navigateBack()
    }

    Scaffold(topBar = {
        SiswaTopAppBar(stringResource(DestinasiEdit.titleRes), navigateBack, status != StatusSimpan.Menyimpan)
    }) { padding ->
        val bodyModifier = Modifier.padding(padding).fillMaxSize()
        when (viewModel.statusDetail) {
            StatusDetailSiswa.Memuat -> LoadingScreen(bodyModifier)
            StatusDetailSiswa.Gagal -> ErrorScreen(viewModel::loadSiswa, bodyModifier)
            StatusDetailSiswa.TidakDitemukan -> PesanTengah(R.string.siswa_tidak_ditemukan, bodyModifier)
            is StatusDetailSiswa.Siap -> FormSiswa(
                viewModel.uiStateSiswa,
                status,
                viewModel::updateUiState,
                viewModel::editSiswa,
                Modifier.padding(padding)
            )
        }
    }
}
