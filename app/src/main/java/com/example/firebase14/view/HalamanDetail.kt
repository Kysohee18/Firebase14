package com.example.firebase14.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase14.R
import com.example.firebase14.view.route.DestinasiDetail
import com.example.firebase14.viewmodel.DetailViewModel
import com.example.firebase14.viewmodel.PenyediaViewModel
import com.example.firebase14.viewmodel.StatusDetailSiswa
import com.example.firebase14.viewmodel.StatusSimpan

@Composable
fun DetailSiswaScreen(
    navigateBack: () -> Unit,
    navigateToEdit: (Long) -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusHapus = viewModel.statusHapus
    val sibuk = statusHapus == StatusSimpan.Menyimpan
    var konfirmasi by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(viewModel) {
        viewModel.loadSiswa()
        onPauseOrDispose { }
    }
    BackHandler(enabled = sibuk) { }
    LaunchedEffect(statusHapus) {
        if (statusHapus == StatusSimpan.Berhasil) navigateBack()
    }

    Scaffold(topBar = {
        SiswaTopAppBar(stringResource(DestinasiDetail.titleRes), navigateBack, !sibuk)
    }) { padding ->
        val bodyModifier = Modifier.padding(padding).fillMaxSize()
        when (val status = viewModel.statusDetail) {
            StatusDetailSiswa.Memuat -> LoadingScreen(bodyModifier)
            StatusDetailSiswa.Gagal -> ErrorScreen(viewModel::loadSiswa, bodyModifier)
            StatusDetailSiswa.TidakDitemukan -> PesanTengah(R.string.siswa_tidak_ditemukan, bodyModifier)
            is StatusDetailSiswa.Siap -> {
                val siswa = status.siswa
                Column(
                    bodyModifier.verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.padding_large)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    InfoSiswa(R.string.nama, siswa.nama)
                    InfoSiswa(R.string.alamat, siswa.alamat)
                    InfoSiswa(R.string.telpon, siswa.telpon)
                    Button(
                        onClick = { navigateToEdit(siswa.id) },
                        enabled = !sibuk,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.update)) }
                    OutlinedButton(
                        onClick = { konfirmasi = true },
                        enabled = !sibuk,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val label = if (sibuk) R.string.menghapus else R.string.delete
                        Text(stringResource(label), color = MaterialTheme.colorScheme.error)
                    }
                    if (statusHapus == StatusSimpan.Gagal) {
                        Text(stringResource(R.string.gagal_hapus), color = MaterialTheme.colorScheme.error)
                    }
                }
                if (konfirmasi) {
                    AlertDialog(
                        onDismissRequest = { konfirmasi = false },
                        title = { Text(stringResource(R.string.attention)) },
                        text = { Text(stringResource(R.string.tanya, siswa.nama)) },
                        confirmButton = {
                            TextButton(onClick = {
                                konfirmasi = false
                                viewModel.hapusSiswa()
                            }) { Text(stringResource(R.string.delete)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { konfirmasi = false }) {
                                Text(stringResource(R.string.no))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoSiswa(label: Int, nilai: String) {
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
        Text(nilai, style = MaterialTheme.typography.bodyLarge)
    }
}
