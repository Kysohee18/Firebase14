package com.example.firebase14.view.controllNavigasi

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.firebase14.view.DetailSiswaScreen
import com.example.firebase14.view.EditSiswaScreen
import com.example.firebase14.view.EntrySiswaScreen
import com.example.firebase14.view.HomeScreen
import com.example.firebase14.view.route.DestinasiDetail
import com.example.firebase14.view.route.DestinasiEdit
import com.example.firebase14.view.route.DestinasiEntry
import com.example.firebase14.view.route.DestinasiHome

@Composable
fun DataSiswaApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navigateBack: () -> Unit = { navController.popBackStack() }

    NavHost(navController, DestinasiHome.route, modifier) {
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) { launchSingleTop = true } },
                navigateToItemDetail = { id ->
                    navController.navigate(DestinasiDetail.buatRute(id)) { launchSingleTop = true }
                }
            )
        }
        composable(DestinasiEntry.route) {
            EntrySiswaScreen(navigateBack)
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.LongType })
        ) {
            DetailSiswaScreen(
                navigateBack = navigateBack,
                navigateToEdit = { id ->
                    navController.navigate(DestinasiEdit.buatRute(id)) { launchSingleTop = true }
                }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.LongType })
        ) {
            EditSiswaScreen(navigateBack)
        }
    }
}
