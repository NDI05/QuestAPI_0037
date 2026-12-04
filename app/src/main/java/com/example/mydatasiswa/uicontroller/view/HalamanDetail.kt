package com.example.mydatasiswa.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mydatasiswa.R
import com.example.mydatasiswa.uicontroller.viewmodel.DetailViewModel
import com.example.mydatasiswa.uicontroller.viewmodel.PenyediaViewModel
import com.example.mydatasiswa.uicontroller.viewmodel.StatusUIDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(navigateBack: () -> Unit, navigateToEdit: (Int) -> Unit, onDeleted: () -> Unit, viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)) {
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(viewModel.deleted) { if (viewModel.deleted) onDeleted() }
    Scaffold(topBar = { SiswaTopAppBar(stringResource(R.string.detail_siswa), true, navigateUp = navigateBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (val state = viewModel.status) {
                StatusUIDetail.Loading -> CircularProgressIndicator()
                StatusUIDetail.Error -> { Text(stringResource(R.string.gagal)); Button(onClick = viewModel::load) { Text(stringResource(R.string.retry)) } }
                is StatusUIDetail.Success -> {
                    Text(state.siswa.nama, style = MaterialTheme.typography.headlineSmall)
                    Text(stringResource(R.string.address_label, state.siswa.alamat))
                    Text(stringResource(R.string.phone_label, state.siswa.telpon))
                    Button(onClick = { navigateToEdit(state.siswa.id) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.edit_siswa)) }
                    OutlinedButton(onClick = { confirm = true }, enabled = !viewModel.deleting, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.hapus_siswa)) }
                    if (viewModel.deleteError) Text(stringResource(R.string.delete_error), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text(stringResource(R.string.konfirmasi_hapus)) }, confirmButton = { TextButton(onClick = { confirm = false; viewModel.delete() }) { Text(stringResource(R.string.hapus_siswa)) } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.batal)) } })
}
