package com.reportacampus.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.reportacampus.app.data.local.Session
import com.reportacampus.app.data.local.TokenStore
import com.reportacampus.app.ui.detail.ReportDetailScreen
import com.reportacampus.app.ui.login.LoginScreen
import com.reportacampus.app.ui.newreport.NewReportScreen
import com.reportacampus.app.ui.register.RegisterScreen
import com.reportacampus.app.ui.reports.ReportListScreen
import kotlinx.coroutines.flow.map

// Nombres de las pantallas (rutas)
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REPORTS = "reports"
    const val DETAIL = "report/{id}"
    const val NEW_REPORT = "new_report"

    fun detail(id: Int) = "report/$id"
}

private const val REFRESH_KEY = "refresh"

// Mientras se lee DataStore todavia no sabemos si hay sesion
private sealed interface SessionState {
    data object Loading : SessionState
    data class Ready(val session: Session?) : SessionState
}

@Composable
fun AppNavHost(tokenStore: TokenStore) {
    val sessionFlow = remember(tokenStore) { tokenStore.session.map { SessionState.Ready(it) } }
    val sessionState by sessionFlow.collectAsStateWithLifecycle(initialValue = SessionState.Loading)

    val ready = sessionState as? SessionState.Ready
    if (ready == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    val loggedIn = ready.session != null
    val navController = rememberNavController()
    // si ya hay token guardado se entra directo a la lista
    val startDestination = remember { if (loggedIn) Routes.REPORTS else Routes.LOGIN }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    // Cuando inicia o se cierra la sesion (login, logout o un 401 de la API) se cambia de pantalla solo
    LaunchedEffect(loggedIn, currentRoute) {
        if (currentRoute == null) return@LaunchedEffect
        val onAuthScreen = currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER
        if (loggedIn && onAuthScreen) {
            navController.navigate(Routes.REPORTS) { popUpTo(0) }
        } else if (!loggedIn && !onAuthScreen) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(onGoToRegister = { navController.navigate(Routes.REGISTER) })
        }

        composable(Routes.REGISTER) {
            RegisterScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.REPORTS) { entry ->
            val refresh by entry.savedStateHandle.getStateFlow(REFRESH_KEY, false).collectAsStateWithLifecycle()
            ReportListScreen(
                refreshRequested = refresh,
                onRefreshHandled = { entry.savedStateHandle[REFRESH_KEY] = false },
                onOpenReport = { id -> navController.navigate(Routes.detail(id)) },
                onNewReport = { navController.navigate(Routes.NEW_REPORT) },
            )
        }

        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 0
            ReportDetailScreen(
                reportId = id,
                onBack = { navController.popBackStack() },
                onDeleted = { navController.backToListAndRefresh() },
                // si el admin cambia el estado, la lista se recarga al regresar
                onStatusChanged = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(REFRESH_KEY, true)
                },
            )
        }

        composable(Routes.NEW_REPORT) {
            NewReportScreen(
                onBack = { navController.popBackStack() },
                onCreated = { navController.backToListAndRefresh() },
            )
        }
    }
}

// Regresa a la lista y le avisa que tiene que recargar
private fun NavHostController.backToListAndRefresh() {
    previousBackStackEntry?.savedStateHandle?.set(REFRESH_KEY, true)
    popBackStack()
}
