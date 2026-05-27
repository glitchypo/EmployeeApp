package com.android.employeeapp.navigation


import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.android.employeeapp.ui.*
import com.android.employeeapp.util.SecureStorage
import com.android.employeeapp.viewmodel.AuthViewModel
import com.android.employeeapp.ui.theme.LoginScreen
import com.android.employeeapp.ui.theme.EmployeeListScreen
import com.android.employeeapp.ui.theme.AddEditScreen
import com.android.employeeapp.ui.theme.DetailScreen

object Routes {
    const val LOGIN = "login"
    const val EMPLOYEE_LIST = "employee_list"
    const val ADD_EMPLOYEE = "add_employee"
    const val DETAIL_EMPLOYEE = "employee_detail/{empId}"
    const val EDIT_EMPLOYEE = "employee_edit/{empId}"

    fun detailRoute(id: Int) = "employee_detail/$id"
    fun editRoute(id: Int) = "employee_edit/$id"
}

@Composable
fun AppNavGraph() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    val isLoggedIn = SecureStorage.isLoggedIn(context)
    val startDestination = if (isLoggedIn) Routes.EMPLOYEE_LIST else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // SCREEN LOGIN
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.EMPLOYEE_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // SCREEN DAFTAR KARYAWAN
        composable(Routes.EMPLOYEE_LIST) {
            EmployeeListScreen(
                onAddClick = { navController.navigate(Routes.ADD_EMPLOYEE) },
                onDetailClick = { empId -> navController.navigate(Routes.detailRoute(empId)) },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.EMPLOYEE_LIST) { inclusive = true }
                        }
                    }
                }
            )
        }

        // SCREEN TAMBAH KARYAWAN
        composable(Routes.ADD_EMPLOYEE) {
            AddEditScreen(
                employeeId = null,
                onBack = { navController.popBackStack() }
            )
        }

        // SCREEN DETAIL KARYAWAN
        composable(
            route = Routes.DETAIL_EMPLOYEE,
            arguments = listOf(navArgument("empId") { type = NavType.IntType })
        ) { backStackEntry ->
            val empId = backStackEntry.arguments?.getInt("empId") ?: 0
            DetailScreen(
                employeeId = empId,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.editRoute(empId)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        // SCREEN EDIT KARYAWAN
        composable(
            route = Routes.EDIT_EMPLOYEE,
            arguments = listOf(navArgument("empId") { type = NavType.IntType })
        ) { backStackEntry ->
            val empId = backStackEntry.arguments?.getInt("empId") ?: 0
            AddEditScreen(
                employeeId = empId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}