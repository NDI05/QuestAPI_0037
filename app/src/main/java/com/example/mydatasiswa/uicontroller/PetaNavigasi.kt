package com.example.mydatasiswa.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.mydatasiswa.uicontroller.route.DestinasiDetail
import com.example.mydatasiswa.uicontroller.route.DestinasiEdit
import com.example.mydatasiswa.uicontroller.view.DetailSiswaScreen
import com.example.mydatasiswa.uicontroller.view.EditSiswaScreen
import com.example.mydatasiswa.uicontroller.viewmodel.DetailViewModel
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
                },
                navigateToDetail = { id -> navController.navigate("${DestinasiDetail.route}/$id") }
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
        composable(DestinasiDetail.routeWithArgs, arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })) {
            val homeEntry = remember(navController) { navController.getBackStackEntry(DestinasiHome.route) }
            val homeViewModel: HomeViewModel = viewModel(viewModelStoreOwner = homeEntry, factory = PenyediaViewModel.Factory)
            DetailSiswaScreen(
                navigateBack = { navController.popBackStack() },
                navigateToEdit = { id -> navController.navigate("${DestinasiEdit.route}/$id") },
                onDeleted = { homeViewModel.loadSiswa(); navController.popBackStack() }
            )
        }
        composable(DestinasiEdit.routeWithArgs, arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })) {
            val detailEntry = remember(navController) { navController.previousBackStackEntry!! }
            val detailViewModel: DetailViewModel = viewModel(viewModelStoreOwner = detailEntry, factory = PenyediaViewModel.Factory)
            val homeEntry = remember(navController) { navController.getBackStackEntry(DestinasiHome.route) }
            val homeViewModel: HomeViewModel = viewModel(viewModelStoreOwner = homeEntry, factory = PenyediaViewModel.Factory)
            EditSiswaScreen(navigateBack = { navController.popBackStack() }, onSaved = {
                detailViewModel.load(); homeViewModel.loadSiswa(); navController.popBackStack()
            })
        }
    }
}
