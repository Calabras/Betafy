package com.betafy.presentation.navigation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.betafy.betafyapp.core.uikit.theme.extendedColors
import com.betafy.feature.profile.presentation.MyProfileRoute
import com.betafy.presentation.navigation.model.NavigationBottomModel

@Composable
fun NavigationScreen(
    onLogout: () -> Unit,
    onCreateReader: () -> Unit = {},
    onCreateWriter: () -> Unit = {},
    onOpenReaderSettings: () -> Unit = {},
    onOpenWriterSettings: () -> Unit = {},
    profileNotice: String = "",
    readerCreateEnabled: Boolean = true,
    writerCreateEnabled: Boolean = true,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentItem = NavigationBottomModel.getNavItems()
        .firstOrNull { it.route == currentRoute } ?: NavigationBottomModel.Search

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { AppBottomBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScreenHeader(item = currentItem)

            if (profileNotice.isNotBlank()) {
                val success = MaterialTheme.extendedColors.success
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = MaterialTheme.shapes.small,
                    color = success.colorContainer,
                    contentColor = success.onColorContainer
                ) {
                    Text(
                        text = profileNotice,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }

            NavHost(
                navController = navController,
                startDestination = NavigationBottomModel.Search.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(NavigationBottomModel.Search.route) { PlaceholderScreen("Поиск") }
                composable(NavigationBottomModel.Match.route) { PlaceholderScreen("Мэтч") }
                composable(NavigationBottomModel.Chats.route) { PlaceholderScreen("Чаты") }
                composable(NavigationBottomModel.Profile.route) {
                    MyProfileRoute(
                        onCreateReader = onCreateReader,
                        onCreateWriter = onCreateWriter,
                        onLogout = onLogout,
                        onOpenReaderSettings = onOpenReaderSettings,
                        onOpenWriterSettings = onOpenWriterSettings
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = MaterialTheme.colorScheme.onSurface)
    }
}