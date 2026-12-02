package com.betafy.presentation.navigation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.betafy.presentation.navigation.model.NavigationBottomModel

@Composable
fun NavigationScreen(
    profileContent: @Composable () -> Unit,
    searchContent: @Composable ((Boolean, String) -> Unit, () -> Unit) -> Unit,
    publicProfileContent: @Composable (Boolean, String, () -> Unit, () -> Unit) -> Unit,
    userName: String = "",
    chatsUnread: Int = 0,
    bell: (@Composable (NavigationBottomModel, (String) -> Unit) -> Unit)? = null,
    matchContent: @Composable () -> Unit = { PlaceholderScreen("Мэтч") },
    chatsContent: @Composable (String?, Int) -> Unit = { _, _ -> PlaceholderScreen("Чаты") },
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentItem = NavigationBottomModel.getNavItems()
        .firstOrNull { it.route == currentRoute } ?: NavigationBottomModel.Search
    val showTabs = currentRoute == null || NavigationBottomModel.getNavItems().any { it.route == currentRoute }
    val openProfileTab: () -> Unit = {
        navController.navigate(NavigationBottomModel.Profile.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    var chatMatchId by remember { mutableStateOf<String?>(null) }
    var chatToken by remember { mutableStateOf(0) }

    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showTabs && !keyboardOpen) AppBottomBar(navController, chatsUnread)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showTabs) ScreenHeader(
                item = currentItem,
                userName = userName,
                bell = bell?.let { slot ->
                    {
                        slot(currentItem) { matchId ->
                            chatMatchId = matchId
                            chatToken += 1
                            navController.navigate(NavigationBottomModel.Chats.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                }
            )

            NavHost(
                navController = navController,
                startDestination = NavigationBottomModel.Search.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(NavigationBottomModel.Search.route) {
                    searchContent({ reader, uid ->
                        val role = if (reader) "reader" else "writer"
                        navController.navigate("search/$role/${android.net.Uri.encode(uid)}")
                    }, openProfileTab)
                }
                listOf("reader", "writer").forEach { role ->
                    composable("search/$role/{uid}") { entry ->
                        publicProfileContent(
                            role == "reader",
                            entry.arguments?.getString("uid").orEmpty(),
                            { navController.popBackStack() },
                            openProfileTab
                        )
                    }
                }
                composable(NavigationBottomModel.Match.route) { matchContent() }
                composable(NavigationBottomModel.Chats.route) { chatsContent(chatMatchId, chatToken) }
                composable(NavigationBottomModel.Profile.route) { profileContent() }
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
