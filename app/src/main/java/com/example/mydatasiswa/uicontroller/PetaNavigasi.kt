package com.example.mydatasiswa.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mydatasiswa.uicontroller.route.DestinasiEntry
import com.example.mydatasiswa.uicontroller.route.DestinasiHome
import com.example.mydatasiswa.uicontroller.view.EntrySiswaScreen
import com.example.mydatasiswa.uicontroller.view.HomeScreen
import com.example.mydatasiswa.uicontroller.viewmodel.HomeViewModel
import com.example.mydatasiswa.uicontroller.viewmodel.PenyediaViewModel

@Composable
fun DataSiswaApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = DestinasiHome.route,
        modifier = modifier
    ) {
        composable(route = DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                }
            )
        }
        composable(route = DestinasiEntry.route) {
            val homeEntry = remember(navController) {
                navController.getBackStackEntry(DestinasiHome.route)
            }
            val homeViewModel: HomeViewModel = viewModel(
                viewModelStoreOwner = homeEntry,
                factory = PenyediaViewModel.Factory
            )
            EntrySiswaScreen(
                navigateBack = { navController.popBackStack() },
                onSaveCompleted = homeViewModel::loadSiswa
            )
        }
    }
}
