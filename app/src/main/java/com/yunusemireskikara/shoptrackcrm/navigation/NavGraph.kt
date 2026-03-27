package com.yunusemireskikara.shoptrackcrm.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.auth.LoginScreen
import com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.customer.AddCustomerScreen
import com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.customer.CustomerDetailScreen
import com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.customer.CustomerListScreen
import com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.home.HomeScreen


@Composable
fun NavGraph(startDestination: String) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onCustomersClick = {
                    navController.navigate(Screen.CustomerList.route)
                },
                onAddCustomerClick = {
                    navController.navigate(Screen.AddCustomer.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.CustomerList.route) {
            CustomerListScreen(  navController = navController)
        }
        composable(Screen.AddCustomer.route) {
            AddCustomerScreen(navController)
        }
        composable(
            route = Screen.CustomerDetail.route,
            arguments = listOf(
                navArgument("customerId") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val customerId =
                backStackEntry.arguments?.getString("customerId") ?: ""

            CustomerDetailScreen(
                customerId = customerId,
                navController = navController
            )
        }

    }
}