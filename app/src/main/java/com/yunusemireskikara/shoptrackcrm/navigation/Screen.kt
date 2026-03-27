package com.yunusemireskikara.shoptrackcrm.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object CustomerList : Screen("customer_list")
    object AddCustomer : Screen("add_customer")

    object CustomerDetail : Screen("customer_detail/{customerId}") {
        fun passId(id: String) = "customer_detail/$id"
    }

}