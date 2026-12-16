package com.blueshield.filter.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blueshield.filter.R
import com.blueshield.filter.model.Screen
import com.blueshield.filter.ui.theme.*

@Composable
fun BottomNavBar(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.height(80.dp),
        containerColor = SurfaceContainerHigh,  // #262454
        tonalElevation = 0.dp
    ) {
        // Filtro
        NavigationBarItem(
            selected = currentScreen == Screen.Filter,
            onClick = { onNavigate(Screen.Filter) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_shield_moon),
                    contentDescription = "Filtro",
                    tint = if (currentScreen == Screen.Filter) Secondary else OnSurfaceVariant,  // #4EDEA3 : #D8C3AD
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Filtro",
                    color = if (currentScreen == Screen.Filter) Secondary else OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold  // 800
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = androidx.compose.ui.graphics.Color.Transparent
            )
        )
        
        // Agenda
        NavigationBarItem(
            selected = currentScreen == Screen.Schedule,
            onClick = { onNavigate(Screen.Schedule) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_schedule),
                    contentDescription = "Agendamento",
                    tint = if (currentScreen == Screen.Schedule) Secondary else OnSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Agenda",
                    color = if (currentScreen == Screen.Schedule) Secondary else OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = androidx.compose.ui.graphics.Color.Transparent
            )
        )
        
        // Dicas
        NavigationBarItem(
            selected = currentScreen == Screen.SleepTips,
            onClick = { onNavigate(Screen.SleepTips) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_psychology_alt),
                    contentDescription = "Dicas",
                    tint = if (currentScreen == Screen.SleepTips) Secondary else OnSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Dicas",
                    color = if (currentScreen == Screen.SleepTips) Secondary else OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = androidx.compose.ui.graphics.Color.Transparent
            )
        )
        
        // Config
        NavigationBarItem(
            selected = currentScreen == Screen.Settings,
            onClick = { onNavigate(Screen.Settings) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = "Configurações",
                    tint = if (currentScreen == Screen.Settings) Secondary else OnSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Config",
                    color = if (currentScreen == Screen.Settings) Secondary else OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = androidx.compose.ui.graphics.Color.Transparent
            )
        )
    }
}
