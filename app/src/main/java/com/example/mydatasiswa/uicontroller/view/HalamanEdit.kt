package com.example.mydatasiswa.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mydatasiswa.R
import com.example.mydatasiswa.uicontroller.viewmodel.EditViewModel
import com.example.mydatasiswa.uicontroller.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSiswaScreen(navigateBack: () -> Unit, onSaved: () -> Unit, viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    LaunchedEffect(viewModel.saved) { if (viewModel.saved) onSaved() }
    Scaffold(topBar = { SiswaTopAppBar(stringResource(R.string.edit_siswa), true, navigateUp = navigateBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when {
                viewModel.loading -> CircularProgressIndicator()
                viewModel.loadError -> { Text(stringResource(R.string.gagal)); Button(onClick = viewModel::load) { Text(stringResource(R.string.retry)) } }
                else -> {
                    FormTambahSiswa(detailSiswa = viewModel.detail, onValueChange = viewModel::update)
                    if (viewModel.saveError) Text(stringResource(R.string.submit_error), color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::save, enabled = viewModel.valid && !viewModel.saving, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.btn_submit)) }
                }
            }
        }
    }
}
