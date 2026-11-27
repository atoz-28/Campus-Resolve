
package com.campusresolve.app.ui.screens.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.campusresolve.app.ui.navigation.Screen
import com.campusresolve.app.viewModel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    authViewModel: AuthViewModel

) {

    LaunchedEffect(Unit) {
        delay(1500)

        if (!authViewModel.isLogin()) {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Splash.route) {
                    inclusive = true
                }
            }
            return@LaunchedEffect
        }

        authViewModel.resolveCurrentRole { role ->
            val destination = when (role) {
                "admin" -> Screen.Dashboard.route
                "student" -> Screen.Home.route
                else -> Screen.Login.route
            }
            navController.navigate(destination) {
                popUpTo(Screen.Splash.route) {
                    inclusive = true
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "CampusResolve",
            style = MaterialTheme.typography.headlineMedium
        )

        CircularProgressIndicator()
    }
}
