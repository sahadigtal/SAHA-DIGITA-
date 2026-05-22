package com.example.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.TealDark
import com.example.ui.components.TealPrimary
import com.example.ui.screens.AddEditJobScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PdfPreviewScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.TodoListScreen
import com.example.viewmodel.AuthViewModel
import com.example.viewmodel.JobViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentUser by authViewModel.currentUser.collectAsState()

    // Determine if the current screen supports the bottom navigation bar (exclude authentication onboarding)
    val showBottomBar = currentRoute != null && 
            currentRoute != Screen.Login.route && 
            currentRoute != Screen.Register.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Dashboard.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            // Start at Login if no active persistent user, else jump directly to Dashboard!
            startDestination = if (currentUser != null) Screen.Dashboard.route else Screen.Login.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Auth Onboarding Screens
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // Core Views
            composable(Screen.Dashboard.route) {
                val userName = currentUser?.name ?: "Rekan Kerja"
                DashboardScreen(
                    viewModel = jobViewModel,
                    userName = userName,
                    onNavigateToAddJob = {
                        navController.navigate(Screen.AddEditJob.createRoute(null))
                    },
                    onNavigateToJobDetail = { jobId ->
                        navController.navigate(Screen.JobDetail.createRoute(jobId))
                    },
                    onNavigateToTodoList = {
                        navController.navigate(Screen.TodoList.route)
                    }
                )
            }

            composable(
                route = Screen.AddEditJob.route,
                arguments = listOf(navArgument("jobId") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId")
                AddEditJobScreen(
                    viewModel = jobViewModel,
                    jobId = if (jobId.isNullOrBlank()) null else jobId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.JobDetail.route) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                JobDetailScreen(
                    viewModel = jobViewModel,
                    jobId = jobId,
                    onNavigateToEdit = { id ->
                        navController.navigate(Screen.AddEditJob.createRoute(id))
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.TodoList.route) {
                TodoListScreen(
                    viewModel = jobViewModel,
                    onNavigateToCreateJobFromTodo = {
                        // Prefilled to-do is completed and starts Job Form
                        navController.navigate(Screen.AddEditJob.createRoute(null))
                    }
                )
            }

            composable(Screen.Gallery.route) {
                GalleryScreen(viewModel = jobViewModel)
            }

            composable(Screen.Report.route) {
                val name = currentUser?.name ?: "Pengguna"
                ReportScreen(
                    viewModel = jobViewModel,
                    userName = name,
                    onNavigateToPdfPreview = {
                        navController.navigate(Screen.PdfPreview.route)
                    }
                )
            }

            composable(Screen.PdfPreview.route) {
                PdfPreviewScreen(
                    viewModel = jobViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = TealDark
    ) {
        // Tab 1: Dashboard
        NavigationBarItem(
            modifier = Modifier.testTag("nav_dashboard_tab"),
            selected = currentRoute == Screen.Dashboard.route,
            onClick = { onNavigate(Screen.Dashboard.route) },
            label = { Text("Dashboard", fontSize = 10.sp) },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color(0xFFE0F2F1)
            )
        )

        // Tab 2: Daily Job
        val isJobTabSelected = currentRoute?.startsWith("add_edit_job") == true
        NavigationBarItem(
            modifier = Modifier.testTag("nav_jobs_tab"),
            selected = isJobTabSelected,
            onClick = { onNavigate(Screen.AddEditJob.createRoute(null)) },
            label = { Text("Log Kerja", fontSize = 10.sp) },
            icon = { Icon(Icons.Default.AddCircle, contentDescription = "Log Kerja") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color(0xFFE0F2F1)
            )
        )

        // Tab 3: To-Do
        NavigationBarItem(
            modifier = Modifier.testTag("nav_todo_tab"),
            selected = currentRoute == Screen.TodoList.route,
            onClick = { onNavigate(Screen.TodoList.route) },
            label = { Text("To-Do", fontSize = 10.sp) },
            icon = { Icon(Icons.Default.FormatListBulleted, contentDescription = "To-Do") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color(0xFFE0F2F1)
            )
        )

        // Tab 4: Galeri
        NavigationBarItem(
            modifier = Modifier.testTag("nav_gallery_tab"),
            selected = currentRoute == Screen.Gallery.route,
            onClick = { onNavigate(Screen.Gallery.route) },
            label = { Text("Galeri", fontSize = 10.sp) },
            icon = { Icon(Icons.Default.Image, contentDescription = "Galeri") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color(0xFFE0F2F1)
            )
        )

        // Tab 5: Profil/Settings
        NavigationBarItem(
            modifier = Modifier.testTag("nav_profile_tab"),
            selected = currentRoute == Screen.Profile.route,
            onClick = { onNavigate(Screen.Profile.route) },
            label = { Text("Profil", fontSize = 10.sp) },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = TealPrimary,
                selectedTextColor = TealPrimary,
                indicatorColor = Color(0xFFE0F2F1)
            )
        )
    }
}
