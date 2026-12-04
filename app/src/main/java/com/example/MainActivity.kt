package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderCategory
import com.example.ui.LifeTrackViewModel
import com.example.ui.components.GladiatorTopBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DietTrackerScreen
import com.example.ui.screens.FeeReminderScreen
import com.example.ui.screens.GymScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WaterTrackerScreen
import com.example.ui.theme.GladiatorGold
import com.example.ui.theme.LifeTrackTheme

object LifeTrackRoutes {
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_WATER = "water"
    const val ROUTE_DIET = "diet"
    const val ROUTE_GYM = "gym"
    const val ROUTE_FEES = "fees"
    const val ROUTE_SETTINGS = "settings"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val subtitle: String,
)

private val CORE_DESTINATIONS = listOf(
    NavDestinationItem(
        route = LifeTrackRoutes.ROUTE_DASHBOARD,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        subtitle = "THE GLADIATOR • DAILY HUB",
    ),
    NavDestinationItem(
        route = LifeTrackRoutes.ROUTE_WATER,
        label = "Water",
        selectedIcon = Icons.Filled.WaterDrop,
        unselectedIcon = Icons.Outlined.WaterDrop,
        subtitle = "HYDRATION EVERY 30 MIN • UNTIL 8 PM",
    ),
    NavDestinationItem(
        route = LifeTrackRoutes.ROUTE_DIET,
        label = "Diet",
        selectedIcon = Icons.Filled.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant,
        subtitle = "NUTRITION EVERY 2 HRS • 7 AM – 7 PM",
    ),
    NavDestinationItem(
        route = LifeTrackRoutes.ROUTE_GYM,
        label = "Gym",
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        subtitle = "GLADIATOR TRAINING SCHEDULE",
    ),
    NavDestinationItem(
        route = LifeTrackRoutes.ROUTE_FEES,
        label = "Fees",
        selectedIcon = Icons.Filled.Payments,
        unselectedIcon = Icons.Outlined.Payments,
        subtitle = "MONTHLY FEE • 1st – 5th REMINDER",
    ),
)

private val ALL_DESTINATIONS = CORE_DESTINATIONS + NavDestinationItem(
    route = LifeTrackRoutes.ROUTE_SETTINGS,
    label = "Settings",
    selectedIcon = Icons.Filled.Settings,
    unselectedIcon = Icons.Outlined.Settings,
    subtitle = "PREFERENCES & ALERT CONTROLS",
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = resolveTargetRoute(intent)

        setContent {
            val viewModel: LifeTrackViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LifeTrackTheme(darkTheme = uiState.settings.darkThemeEnabled) {
                LifeTrackAppScaffold(
                    viewModel = viewModel,
                    initialRoute = initialRoute,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun resolveTargetRoute(intent: Intent?): String {
        val extra = intent?.getStringExtra(NotificationHelper.EXTRA_TARGET_ROUTE)
        return when (extra) {
            LifeTrackRoutes.ROUTE_WATER,
            LifeTrackRoutes.ROUTE_DIET,
            LifeTrackRoutes.ROUTE_GYM,
            LifeTrackRoutes.ROUTE_FEES,
            LifeTrackRoutes.ROUTE_SETTINGS -> extra
            else -> LifeTrackRoutes.ROUTE_DASHBOARD
        }
    }
}

@Composable
private fun LifeTrackAppScaffold(
    viewModel: LifeTrackViewModel,
    initialRoute: String,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: LifeTrackRoutes.ROUTE_DASHBOARD
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        viewModel.refreshPermissionStatus()
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshPermissionStatus()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissionStatus()
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navigateTo: (String) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentDestination = ALL_DESTINATIONS.firstOrNull { it.route == currentRoute }
        ?: ALL_DESTINATIONS.first()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                GladiatorTopBar(
                    title = if (currentRoute == LifeTrackRoutes.ROUTE_DASHBOARD) {
                        "LIFETRACK"
                    } else {
                        currentDestination.label.uppercase()
                    },
                    subtitle = currentDestination.subtitle,
                    onOpenSettings = { navigateTo(LifeTrackRoutes.ROUTE_SETTINGS) },
                    modifier = if (useNavigationRail) Modifier.statusBarsPadding() else Modifier,
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        CORE_DESTINATIONS.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GladiatorGold,
                                    selectedTextColor = GladiatorGold,
                                    indicatorColor = GladiatorGold.copy(alpha = 0.16f),
                                ),
                                modifier = Modifier.testTag("bottom_nav_${item.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        ALL_DESTINATIONS.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("rail_nav_${item.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = initialRoute,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(LifeTrackRoutes.ROUTE_DASHBOARD) {
                                DashboardScreen(
                                    uiState = uiState,
                                    onRequestNotificationPermission = requestNotificationPermission,
                                    onQuickAddWater = viewModel::addWater,
                                    onNavigateToRoute = navigateTo,
                                    onSendTestAlert = viewModel::sendTestNotification,
                                )
                            }
                            composable(LifeTrackRoutes.ROUTE_WATER) {
                                WaterTrackerScreen(
                                    uiState = uiState,
                                    onAddWater = viewModel::addWater,
                                    onDeleteLog = viewModel::deleteWaterLog,
                                    onToggleWaterReminder = { enabled ->
                                        viewModel.updateWaterSettings(enabled = enabled)
                                    },
                                    onSelectIntervalMinutes = { mins ->
                                        viewModel.updateWaterSettings(intervalMinutes = mins)
                                    },
                                    onSendTestNotification = {
                                        viewModel.sendTestNotification(ReminderCategory.WATER)
                                    },
                                )
                            }
                            composable(LifeTrackRoutes.ROUTE_DIET) {
                                DietTrackerScreen(
                                    uiState = uiState,
                                    onToggleMeal = viewModel::toggleDietMeal,
                                    onAddMeal = viewModel::addDietMeal,
                                    onDeleteMeal = viewModel::deleteDietMeal,
                                    onToggleDietReminder = { enabled ->
                                        viewModel.updateDietSettings(enabled = enabled)
                                    },
                                    onSendTestNotification = {
                                        viewModel.sendTestNotification(ReminderCategory.DIET)
                                    },
                                )
                            }
                            composable(LifeTrackRoutes.ROUTE_GYM) {
                                GymScheduleScreen(
                                    uiState = uiState,
                                    onToggleGymEnabled = viewModel::updateGymEnabled,
                                    onToggleGymHour = viewModel::toggleGymHour,
                                    onSelectAllGymHours = viewModel::selectAllGymHours,
                                    onAddWorkout = viewModel::addGymWorkout,
                                    onToggleWorkout = viewModel::toggleGymWorkout,
                                    onDeleteWorkout = viewModel::deleteGymWorkout,
                                    onSendTestNotification = {
                                        viewModel.sendTestNotification(ReminderCategory.GYM)
                                    },
                                )
                            }
                            composable(LifeTrackRoutes.ROUTE_FEES) {
                                FeeReminderScreen(
                                    uiState = uiState,
                                    onToggleFeePaid = viewModel::toggleFeePaid,
                                    onAddFeeMonth = viewModel::addFeeMonth,
                                    onToggleFeeReminder = { enabled ->
                                        viewModel.updateFeeSettings(enabled = enabled)
                                    },
                                    onSendTestNotification = {
                                        viewModel.sendTestNotification(ReminderCategory.FEES)
                                    },
                                )
                            }
                            composable(LifeTrackRoutes.ROUTE_SETTINGS) {
                                SettingsScreen(
                                    uiState = uiState,
                                    onRequestPermission = requestNotificationPermission,
                                    onUpdateMasterEnabled = viewModel::setMasterNotifications,
                                    onUpdateWaterCutoffHour = { hr ->
                                        viewModel.updateWaterSettings(endHour = hr)
                                    },
                                    onUpdateWaterGoalMl = { goal ->
                                        viewModel.updateWaterSettings(goalMl = goal)
                                    },
                                    onUpdateFeeAmount = { amt ->
                                        viewModel.updateFeeSettings(defaultAmountInr = amt)
                                    },
                                    onUpdateMemberName = viewModel::updateMemberName,
                                    onToggleDarkTheme = viewModel::setDarkTheme,
                                    onSendTestAlert = viewModel::sendTestNotification,
                                    onClearHistory = viewModel::clearNotificationHistory,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
