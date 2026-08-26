package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.home.CitizenMainScreen
import com.example.ui.screens.home.RecyclerMainScreen
import com.example.viewmodel.AuthState
import com.example.viewmodel.AuthViewModel

object Routes {
    const val LOGIN = "login"
    const val CITIZEN_HOME = "citizen_home"
    const val RECYCLER_HOME = "recycler_home"
    const val LIVE_CHAT = "live_chat"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.authState.collectAsState()

    val startDestination = when (val state = authState) {
        is AuthState.Authenticated -> {
            if (state.user.role == "CITIZEN") Routes.CITIZEN_HOME else Routes.RECYCLER_HOME
        }
        else -> Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(authViewModel = authViewModel)
        }
        composable(Routes.CITIZEN_HOME) {
            CitizenMainScreen(authViewModel = authViewModel, onNavigateToChat = { navController.navigate(Routes.LIVE_CHAT) })
        }
        composable(Routes.RECYCLER_HOME) {
            RecyclerMainScreen(authViewModel = authViewModel)
        }
        composable(Routes.LIVE_CHAT) {
            com.example.ui.screens.home.LiveChatScreen()
        }
    }
}
