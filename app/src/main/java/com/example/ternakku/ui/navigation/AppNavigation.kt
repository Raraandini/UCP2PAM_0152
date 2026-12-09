package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.screens.DashboardScreen
import com.example.ternakku.ui.screens.HewanDetailScreen
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HewanListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.screens.SplashScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.AuthViewModelFactory
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModelFactory

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val HEWAN_LIST = "hewan_list"
    const val HEWAN_ADD = "hewan_add"
    const val HEWAN_DETAIL = "hewan_detail/{hewanId}"
    const val HEWAN_EDIT = "hewan_edit/{hewanId}"

    fun detailRoute(id: Int) = "hewan_detail/$id"
    fun editRoute(id: Int) = "hewan_edit/$id"
}

@Composable
fun AppNavigation(
    authRepository: AuthRepository,
    hewanRepository: HewanRepository
) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModelFactory(hewanRepository)
    )

    val authState by authViewModel.uiState.collectAsState()
    val hewanState by hewanViewModel.uiState.collectAsState()

    LaunchedEffect(hewanState.isUnauthorized) {
        if (hewanState.isUnauthorized) {
            authViewModel.logout()
            hewanViewModel.resetUnauthorized()
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = hewanViewModel,
                username = authState.username,
                onNavigateToList = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAdd = { navController.navigate(Routes.HEWAN_ADD) },
                onHewanClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HEWAN_LIST) {
            HewanListScreen(
                viewModel = hewanViewModel,
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.DASHBOARD) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onAddClick = { navController.navigate(Routes.HEWAN_ADD) },
                onHewanClick = { id -> navController.navigate(Routes.detailRoute(id)) }
            )
        }

        composable(Routes.HEWAN_ADD) {
            HewanFormScreen(
                hewanId = null,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            HewanDetailScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.editRoute(id)) }
            )
        }

        composable(
            route = Routes.HEWAN_EDIT,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            HewanFormScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}