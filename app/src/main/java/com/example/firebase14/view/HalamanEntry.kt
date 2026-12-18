package com.example.firebase14.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase14.R
import com.example.firebase14.modeldata.UIStateSiswa
import com.example.firebase14.modeldata.DetailSiswa
import com.example.firebase14.view.route.DestinasiEntry
import com.example.firebase14.viewmodel.EntryViewModel
import com.example.firebase14.viewmodel.PenyediaViewModel
import com.example.firebase14.viewmodel.StatusSimpan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrySiswaScreen(
    navigateBack: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val status = viewModel.statusSimpan
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    BackHandler(enabled = status == StatusSimpan.Menyimpan) { }
    LaunchedEffect(status) {
        if (status == StatusSimpan.Berhasil) navigateBack()
    }

    Scaffold(modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection), topBar = {
        SiswaTopAppBarDenganScroll(stringResource(DestinasiEntry.titleRes), navigateBack, status != StatusSimpan.Menyimpan, scrollBehavior)
    }) { padding ->
        val enabled = status == StatusSimpan.Siap || status == StatusSimpan.Gagal
        Column(
            Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
        ) {
            FormSiswa(viewModel.uiStateSiswa, status, viewModel::updateUiState, Modifier.fillMaxWidth())
            Button(
                onClick = viewModel::addSiswa,
                enabled = enabled && viewModel.uiStateSiswa.isEntryValid,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small
            ) {
                val label = if (status == StatusSimpan.Menyimpan) R.string.menyimpan else R.string.btn_submit
                Text(stringResource(label))
            }
        }
    }
}

@Composable
internal fun FormSiswa(
    uiState: UIStateSiswa,
    status: StatusSimpan,
    onValueChange: (DetailSiswa) -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiState.detailSiswa
    val enabled = status == StatusSimpan.Siap || status == StatusSimpan.Gagal
    Column(
        modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detail.nama,
            onValueChange = { onValueChange(detail.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detail.alamat,
            onValueChange = { onValueChange(detail.copy(alamat = it)) },
            label = { Text(stringResource(R.string.alamat)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detail.telpon,
            onValueChange = { onValueChange(detail.copy(telpon = it)) },
            label = { Text(stringResource(R.string.telpon)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        if (enabled) {
            Text(
                stringResource(R.string.required_field),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_medium))
            )
        }
        HorizontalDivider(
            thickness = dimensionResource(R.dimen.padding_small),
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))
        )
        if (status == StatusSimpan.Gagal) {
            Text(stringResource(R.string.gagal_simpan), color = MaterialTheme.colorScheme.error)
        }
    }
}
