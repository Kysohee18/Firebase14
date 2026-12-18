package com.example.firebase14.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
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
            is StatusDetailSiswa.Siap -> {
                val enabled = status == StatusSimpan.Siap || status == StatusSimpan.Gagal
                Column(
                    Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
                ) {
                    FormSiswa(viewModel.uiStateSiswa, status, viewModel::updateUiState, Modifier.fillMaxWidth())
                    Button(
                        onClick = viewModel::editSiswa,
                        enabled = enabled && viewModel.uiStateSiswa.isEntryValid,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small
                    ) {
                        val label = if (status == StatusSimpan.Menyimpan) R.string.menyimpan else R.string.update
                        Text(stringResource(label))
                    }
                }
            }
        }
    }
}
