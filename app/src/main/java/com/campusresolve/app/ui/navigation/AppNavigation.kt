package com.campusresolve.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.campusresolve.app.data.model.IssueFactory
import com.campusresolve.app.data.repository.AuthRepository
import com.campusresolve.app.data.repository.FirestoreIssueRepository
import com.campusresolve.app.ui.components.NavigationGlyph
import com.campusresolve.app.ui.screens.admin.AdminScreen
import com.campusresolve.app.ui.screens.auth.LoginScreen
import com.campusresolve.app.ui.screens.auth.RegisterScreen
import com.campusresolve.app.ui.screens.dashboard.DashboardScreen
import com.campusresolve.app.ui.screens.home.HomeScreen
import com.campusresolve.app.ui.screens.profile.ProfileScreen
import com.campusresolve.app.ui.screens.reports.CreateIssueScreen
import com.campusresolve.app.ui.screens.reports.ReportDetailsScreen
import com.campusresolve.app.ui.screens.reports.ReportsScreen
import com.campusresolve.app.ui.screens.splash.SplashScreen
import com.campusresolve.app.ui.theme.CampusMuted
import com.campusresolve.app.ui.theme.CampusNavy
import com.campusresolve.app.ui.theme.CampusTeal
import com.campusresolve.app.viewModel.AuthViewModel
import com.campusresolve.app.viewModel.IssueViewModel

@Composable
private fun navColors() = NavigationBarItemDefaults.colors(
    indicatorColor = CampusTeal.copy(alpha = .15f),
    selectedIconColor = CampusNavy,
    selectedTextColor = CampusNavy,
    unselectedIconColor = CampusMuted,
    unselectedTextColor = CampusMuted
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val issueRepository = FirestoreIssueRepository()
    val authRepository = AuthRepository()
    val factory = IssueFactory(issueRepository, authRepository)
    val issueViewModel: IssueViewModel = viewModel(factory = factory)
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val currentRole by authViewModel.currentRole.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val reports by issueViewModel.issues.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(currentUser, currentRole) {
        issueViewModel.observeIssues(uid = if (currentUser == null) null else authViewModel.currentUid(), role = currentRole)
    }
    LaunchedEffect(currentRoute, currentRole) {
        if (currentRoute == Screen.Admin.route && currentRole != "admin") {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Admin.route) { inclusive = true }
                launchSingleTop = true
            }
        } else if (currentRoute == Screen.Home.route && currentRole == "admin") {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val showBottomBar = currentRoute in setOf(Screen.Home.route, Screen.Dashboard.route, Screen.Reports.route, Screen.Admin.route, Screen.Profile.route)
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        NavHost(navController, startDestination = Screen.Splash.route, Modifier.weight(1f)) {
            composable(Screen.Splash.route) { SplashScreen(navController, authViewModel) }
            composable(Screen.Login.route) {
                LoginScreen(authViewModel, onLoginSuccess = {
                    val destination = if (currentRole == "admin") Screen.Dashboard.route else Screen.Home.route
                    navController.navigate(destination) { popUpTo(Screen.Login.route) { inclusive = true } }
                }, onRegisterClick = { navController.navigate(Screen.Register.route) })
            }
            composable(Screen.Register.route) {
                RegisterScreen(authViewModel, onRegisterSuccess = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) { popUpTo(Screen.Register.route) { inclusive = true } }
                }, onLoginClick = { navController.popBackStack() })
            }
            composable(Screen.Home.route) {
                HomeScreen(issueViewModel, onReportIssue = { navController.navigate(Screen.CreateIssue.route) },
                    onMyReports = { navController.navigate(Screen.Reports.route) },
                    onReportSelected = { id -> navController.navigate(Screen.ReportDetails.createRoute(id)) })
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(issueViewModel, currentRole) { id -> navController.navigate(Screen.ReportDetails.createRoute(id)) }
            }
            composable(Screen.Reports.route) {
                ReportsScreen(issueViewModel) { id -> navController.navigate(Screen.ReportDetails.createRoute(id)) }
            }
            composable(Screen.ReportDetails.route, arguments = listOf(navArgument("reportId") { type = NavType.StringType })) { entry ->
                ReportDetailsScreen(entry.arguments?.getString("reportId").orEmpty(), issueViewModel, currentRole == "admin",
                    onBack = { navController.popBackStack() })
            }
            composable(Screen.CreateIssue.route) { CreateIssueScreen(issueViewModel) { navController.popBackStack() } }
            composable(Screen.Profile.route) {
                ProfileScreen(email = authViewModel.getLoginUser(), role = currentRole, reportCount = reports.size, onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                })
            }
            composable(Screen.Admin.route) {
                AdminScreen(issueViewModel) { id -> navController.navigate(Screen.ReportDetails.createRoute(id)) }
            }
        }

        if (showBottomBar) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = androidx.compose.ui.unit.Dp(0f)) {
                if (currentRole == "admin") {
                    NavItem(currentRoute == Screen.Dashboard.route, "dashboard", "Dashboard") {
                        navController.navigate(Screen.Dashboard.route) { launchSingleTop = true }
                    }
                    NavItem(currentRoute == Screen.Admin.route, "reports", "Reports") {
                        navController.navigate(Screen.Admin.route) { launchSingleTop = true }
                    }
                } else {
                    NavItem(currentRoute == Screen.Home.route, "home", "Home") {
                        navController.navigate(Screen.Home.route) { launchSingleTop = true }
                    }
                    NavItem(currentRoute == Screen.Dashboard.route, "dashboard", "Activity") {
                        navController.navigate(Screen.Dashboard.route) { launchSingleTop = true }
                    }
                    NavItem(currentRoute == Screen.Reports.route, "reports", "Reports") {
                        navController.navigate(Screen.Reports.route) { launchSingleTop = true }
                    }
                }
                NavItem(currentRoute == Screen.Profile.route, "profile", "Profile") {
                    navController.navigate(Screen.Profile.route) { launchSingleTop = true }
                }
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(selected:Boolean,kind:String,label:String,onClick:()->Unit) {
    NavigationBarItem(
        selected=selected,
        onClick=onClick,
        icon={NavigationGlyph(kind,if(selected)CampusNavy else CampusMuted)},
        label={Text(label)},
        colors=navColors()
    )
}
