package com.sureshift.expenses.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sureshift.expenses.ui.screens.BackupScreen
import com.sureshift.expenses.ui.screens.BookingDetailScreen
import com.sureshift.expenses.ui.screens.BookingFormScreen
import com.sureshift.expenses.ui.screens.BookingListScreen
import com.sureshift.expenses.ui.screens.ExpenseFormScreen
import com.sureshift.expenses.ui.screens.ExpenseListScreen
import com.sureshift.expenses.ui.screens.HomeScreen
import com.sureshift.expenses.ui.screens.MastersScreen
import com.sureshift.expenses.ui.screens.MoreScreen
import com.sureshift.expenses.ui.screens.ReportsScreen

object Routes {
    const val HOME = "home"
    const val BOOKINGS = "bookings"
    const val EXPENSES = "expenses"
    const val REPORTS = "reports"
    const val MORE = "more"

    const val BOOKING_NEW = "booking_new"
    const val BOOKING_DETAIL = "booking_detail"
    const val BOOKING_EDIT = "booking_edit"
    const val EXPENSE_NEW = "expense_new"
    const val EXPENSE_EDIT = "expense_edit"
    const val MASTERS = "masters"
    const val BACKUP = "backup"

    fun bookingDetail(id: Long) = "$BOOKING_DETAIL/$id"
    fun bookingEdit(id: Long) = "$BOOKING_EDIT/$id"
    fun expenseNew(bookingId: Long? = null) = "$EXPENSE_NEW?bookingId=${bookingId ?: -1L}"
    fun expenseEdit(id: Long) = "$EXPENSE_EDIT/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "Home", Icons.Filled.Home),
    Tab(Routes.BOOKINGS, "Jobs", Icons.Filled.LocalShipping),
    Tab(Routes.EXPENSES, "Kharcha", Icons.Filled.ReceiptLong),
    Tab(Routes.REPORTS, "Reports", Icons.Filled.Assessment),
    Tab(Routes.MORE, "More", Icons.Filled.MoreHoriz),
)

@Composable
private fun BottomBar(navController: NavHostController) {
    val entry by navController.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
            )
        }
    }
}

@Composable
fun KharchaNavGraph() {
    val navController = rememberNavController()
    val bottomBar: @Composable () -> Unit = { BottomBar(navController) }

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                bottomBar = bottomBar,
                onAddBooking = { navController.navigate(Routes.BOOKING_NEW) },
                onAddExpense = { navController.navigate(Routes.expenseNew()) },
                onOpenBooking = { navController.navigate(Routes.bookingDetail(it)) },
                onSeeJobs = { navController.navigate(Routes.BOOKINGS) },
                onSeeReports = { navController.navigate(Routes.REPORTS) },
            )
        }

        composable(Routes.BOOKINGS) {
            BookingListScreen(
                bottomBar = bottomBar,
                onAdd = { navController.navigate(Routes.BOOKING_NEW) },
                onOpen = { navController.navigate(Routes.bookingDetail(it)) },
            )
        }

        composable(Routes.EXPENSES) {
            ExpenseListScreen(
                bottomBar = bottomBar,
                onAdd = { navController.navigate(Routes.expenseNew()) },
                onOpen = { navController.navigate(Routes.expenseEdit(it)) },
            )
        }

        composable(Routes.REPORTS) {
            ReportsScreen(bottomBar = bottomBar)
        }

        composable(Routes.MORE) {
            MoreScreen(
                bottomBar = bottomBar,
                onMasters = { navController.navigate(Routes.MASTERS) },
                onBackup = { navController.navigate(Routes.BACKUP) },
            )
        }

        composable(Routes.BOOKING_NEW) {
            BookingFormScreen(bookingId = null, onDone = { navController.popBackStack() })
        }

        composable(
            route = "${Routes.BOOKING_EDIT}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            BookingFormScreen(
                bookingId = entry.arguments?.getLong("id"),
                onDone = { navController.popBackStack() },
            )
        }

        composable(
            route = "${Routes.BOOKING_DETAIL}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            BookingDetailScreen(
                bookingId = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.bookingEdit(id)) },
                onAddExpense = { navController.navigate(Routes.expenseNew(id)) },
                onOpenExpense = { navController.navigate(Routes.expenseEdit(it)) },
            )
        }

        composable(
            route = "${Routes.EXPENSE_NEW}?bookingId={bookingId}",
            arguments = listOf(
                navArgument("bookingId") { type = NavType.LongType; defaultValue = -1L },
            ),
        ) { entry ->
            val bookingId = entry.arguments?.getLong("bookingId") ?: -1L
            ExpenseFormScreen(
                expenseId = null,
                presetBookingId = bookingId.takeIf { it > 0 },
                onDone = { navController.popBackStack() },
            )
        }

        composable(
            route = "${Routes.EXPENSE_EDIT}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            ExpenseFormScreen(
                expenseId = entry.arguments?.getLong("id"),
                presetBookingId = null,
                onDone = { navController.popBackStack() },
            )
        }

        composable(Routes.MASTERS) {
            MastersScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.BACKUP) {
            BackupScreen(onBack = { navController.popBackStack() })
        }
    }
}
