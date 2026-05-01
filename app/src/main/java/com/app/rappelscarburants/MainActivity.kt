package com.app.rappelscarburants

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.app.rappelscarburants.ui.Screen
import com.app.rappelscarburants.ui.carburants.CarburantsScreen
import com.app.rappelscarburants.ui.dashboard.DashboardScreen
import com.app.rappelscarburants.ui.onboarding.OnboardingScreen
import com.app.rappelscarburants.ui.rappels.AddTaskScreen
import com.app.rappelscarburants.ui.rappels.RappelsScreen
import com.app.rappelscarburants.ui.theme.TannydroidTheme
import com.app.rappelscarburants.util.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val onboardingDone = runBlocking { userPreferences.onboardingDone.first() }
        val startDestination = if (onboardingDone) Screen.Dashboard.route else Screen.Onboarding.route

        setContent {
            TannydroidTheme {
                Surface(Modifier.fillMaxSize()) {
                    AppNavGraph(startDestination = startDestination)
                }
            }
        }
    }
}

@Composable
fun AppNavGraph(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(onFinished = {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToRappels = { navController.navigate(Screen.Rappels.route) },
                onNavigateToCarburants = { navController.navigate(Screen.Carburants.route) }
            )
        }

        composable(Screen.Rappels.route) {
            RappelsScreen(
                onNavigateToAddTask = { navController.navigate(Screen.AddTask.createRoute()) },
                onNavigateToTask = { taskId -> navController.navigate(Screen.AddTask.createRoute(taskId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "add_task?taskId={taskId}",
            arguments = listOf(navArgument("taskId") {
                type = NavType.LongType; defaultValue = -1L
            })
        ) {
            AddTaskScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Carburants.route) {
            CarburantsScreen(onBack = { navController.popBackStack() })
        }
    }
}
