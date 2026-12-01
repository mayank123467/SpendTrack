package com.mayank.spendtrack.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mayank.spendtrack.data.AppPrefs
import com.mayank.spendtrack.data.ExpenseDao
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.isSystemInDarkTheme

@Composable
fun SpendTrackApp(dao: ExpenseDao, prefs: AppPrefs) {
    SpendTrackTheme(dark = isSystemInDarkTheme()) {
        val nav = rememberNavController()
        var tab by rememberSaveable { mutableStateOf("dashboard") }
        val tabs = listOf("dashboard" to "Dashboard", "transactions" to "History", "settings" to "Settings")
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar {
                    tabs.forEach { (r, label) ->
                        NavigationBarItem(selected = tab == r, onClick = { tab = r; nav.navigate(r) { popUpTo("dashboard") { inclusive = false }; launchSingleTop = true } }, label = { Text(label) }, icon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Home, contentDescription = label) })
                    }
                    NavigationBarItem(selected = false, onClick = { nav.navigate("add") { launchSingleTop = true } }, label = { Text("Add") }, icon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "Add") })
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad)) {
                NavHost(navController = nav, startDestination = "dashboard") {
                    composable("dashboard") { tab = "dashboard"; DashboardScreen(dao = dao, prefs = prefs) }
                    composable("transactions") { tab = "transactions"; TransactionsScreen(dao = dao) }
                    composable("settings") { tab = "settings"; SettingsScreen(dao = dao, prefs = prefs) }
                    composable("add") { AddEditScreen(dao = dao, onDone = { nav.popBackStack() }) }
                    composable("edit/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { back ->
                        val id = back.arguments?.getLong("id") ?: 0L
                        AddEditScreen(dao = dao, editId = id, onDone = { nav.popBackStack() })
                    }
                }
            }
        }
    }
}
