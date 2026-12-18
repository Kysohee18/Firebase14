package com.example.firebase14.view

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.firebase14.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiswaTopAppBar(title: String, navigateUp: (() -> Unit)? = null, canGoBack: Boolean = true) {
    SiswaTopAppBarDenganScroll(title, navigateUp, canGoBack, null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiswaTopAppBarDenganScroll(title: String, navigateUp: (() -> Unit)? = null, canGoBack: Boolean = true, scrollBehavior: TopAppBarScrollBehavior?) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        scrollBehavior = scrollBehavior,
        navigationIcon = {
            if (navigateUp != null) {
                IconButton(onClick = navigateUp, enabled = canGoBack) {
                    Icon(painterResource(R.drawable.ic_kembali), stringResource(R.string.back))
                }
            }
        }
    )
}
