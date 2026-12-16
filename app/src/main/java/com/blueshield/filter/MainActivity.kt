package com.blueshield.filter

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.blueshield.filter.model.Screen
import com.blueshield.filter.service.FilterService
import com.blueshield.filter.ui.MainViewModel
import com.blueshield.filter.ui.components.BottomNavBar
import com.blueshield.filter.ui.screen.*
import com.blueshield.filter.ui.theme.BlueShieldTheme

/**
 * Activity principal do aplicativo BlueShield
 */
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            BlueShieldTheme {
                var showSplash by remember { mutableStateOf(true) }
                
                if (showSplash) {
                    SplashScreen(onTimeout = { showSplash = false })
                } else {
                    MainApp()
                }
            }
        }
    }
    
    @Composable
    private fun MainApp() {
        val navController = rememberNavController()
        
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        
        val currentScreen = when (currentRoute) {
            Screen.Schedule.name -> Screen.Schedule
            Screen.SleepTips.name -> Screen.SleepTips
            Screen.Settings.name -> Screen.Settings
            else -> Screen.Filter
        }
        
        Scaffold(
            bottomBar = {
                BottomNavBar(
                    currentScreen = currentScreen,
                    onNavigate = { screen ->
                        navController.navigate(screen.name) {
                            popUpTo(Screen.Filter.name) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Filter.name,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Filter.name) {
                    MainScreen(
                        viewModel = viewModel,
                        onRequestAccessibilityPermission = { requestAccessibilityPermission() },
                        onOpenXiaomiAutostart = { openXiaomiAutostartSettings() },
                        onRequestIgnoreBatteryOptimization = { requestIgnoreBatteryOptimization() }
                    )
                }
                
                composable(Screen.Schedule.name) {
                    ScheduleScreen(viewModel = viewModel)
                }
                
                composable(Screen.SleepTips.name) {
                    SleepTipsScreen()
                }
                
                composable(Screen.Settings.name) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onOpenXiaomiAutostart = { openXiaomiAutostartSettings() },
                        onRequestIgnoreBatteryOptimization = { requestIgnoreBatteryOptimization() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateAccessibilityStatus(isAccessibilityEnabled())
    }

    private fun isAccessibilityEnabled(): Boolean {
        if (FilterService.isAccessibilityConnected) return true
        val expectedComponentName = ComponentName(this, FilterService::class.java)
        val enabledServices = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            val enabledComponent = ComponentName.unflattenFromString(colonSplitter.next())
            if (enabledComponent != null && enabledComponent == expectedComponentName) return true
        }
        return false
    }

    private fun requestAccessibilityPermission() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    private fun openXiaomiAutostartSettings() {
        try {
            startActivity(Intent().apply {
                component = ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    private fun requestIgnoreBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                    startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                }
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
        }
    }
}
