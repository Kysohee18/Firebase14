package com.example.firebase14.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase14.R
import com.example.firebase14.view.route.DestinasiHome
import com.example.firebase14.viewmodel.HomeViewModel
import com.example.firebase14.viewmodel.PenyediaViewModel
import com.example.firebase14.viewmodel.StatusUiSiswa

@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LifecycleResumeEffect(viewModel) {
        viewModel.loadSiswa()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = { SiswaTopAppBar(stringResource(DestinasiHome.titleRes)) },
        floatingActionButton = {
            FloatingActionButton(onClick = navigateToItemEntry) {
                Icon(painterResource(R.drawable.ic_tambah), stringResource(R.string.entry_siswa))
            }
        }
    ) { padding ->
        val bodyModifier = Modifier.padding(padding).fillMaxSize()
        when (val status = viewModel.statusUiSiswa) {
            StatusUiSiswa.Loading -> LoadingScreen(bodyModifier)
            StatusUiSiswa.Error -> ErrorScreen(viewModel::loadSiswa, bodyModifier)
            is StatusUiSiswa.Success -> if (status.siswa.isEmpty()) {
                PesanTengah(R.string.deskripsi_no_item, bodyModifier)
            } else {
                LazyColumn(
                    modifier = bodyModifier,
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    items(status.siswa, key = { it.id }) { siswa ->
                        Card(
                            onClick = { navigateToItemDetail(siswa.id) },
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                Modifier.padding(dimensionResource(R.dimen.padding_large)),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(siswa.nama, style = MaterialTheme.typography.titleLarge)
                                Text(siswa.alamat)
                                Text(siswa.telpon)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        CircularProgressIndicator()
        Text(stringResource(R.string.loading))
    }
}

@Composable
internal fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(stringResource(R.string.gagal))
        Button(onClick = retryAction) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
internal fun PesanTengah(pesan: Int, modifier: Modifier = Modifier) {
    Box(modifier.padding(24.dp), contentAlignment = Alignment.Center) {
        Text(stringResource(pesan), textAlign = TextAlign.Center)
    }
}
