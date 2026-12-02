package com.betafy.betafyapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.betafy.feature.chats.presentation.ChatsScreen
import com.betafy.feature.chats.presentation.ChatsViewModel
import com.betafy.feature.auth.presentation.LoginScreen
import com.betafy.feature.auth.presentation.RegisterScreen
import com.betafy.feature.auth.presentation.SessionViewModel
import com.betafy.feature.match.presentation.MatchScreen
import com.betafy.feature.match.presentation.MatchViewModel
import com.betafy.feature.notification.presentation.NotificationBell
import com.betafy.feature.notification.presentation.NotificationInboxViewModel
import com.betafy.feature.notification.presentation.NotificationKinds
import com.betafy.feature.profile.presentation.MyProfileRoute
import com.betafy.feature.profile.presentation.ProfileKind
import com.betafy.feature.profile.presentation.ProfileRoutes
import com.betafy.feature.profile.presentation.WorkRoutes
import com.betafy.feature.profile.presentation.addWork.AddWorkRoute
import com.betafy.feature.profile.presentation.profileEdit.ProfileEditRoute
import com.betafy.feature.search.presentation.SearchScreen
import com.betafy.feature.search.presentation.SearchViewModel
import com.betafy.feature.search.presentation.PublicProfileScreen
import com.betafy.feature.search.domain.SearchRole
import com.betafy.feature.splash.presentation.SplashScreen
import com.betafy.presentation.navigation.screen.NavigationScreen
import com.betafy.presentation.navigation.screen.colors
import kotlinx.coroutines.delay

private const val SPLASH = "splash"
private const val LOGIN = "login"
private const val REGISTER = "register"
private const val HOME = "home"

private const val REGISTERED_KEY = "registered"

private const val SPLASH_DURATION = 5000L

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val session: SessionViewModel = hiltViewModel()
    val inbox: NotificationInboxViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = SPLASH
    ) {

        // ====================================================
        // SPLASH SCREEN
        // ====================================================

        composable(SPLASH) {

            LaunchedEffect(Unit) {
                // Ждём завершения анимации заставки.
                delay(SPLASH_DURATION)

                // Проверяем авторизацию после заставки.
                val destination = if (session.isLoggedIn()) {
                    HOME
                } else {
                    LOGIN
                }

                navController.navigate(destination) {
                    popUpTo(SPLASH) {
                        inclusive = true
                    }

                    launchSingleTop = true
                }
            }

            SplashScreen()
        }

        // ====================================================
        // LOGIN
        // ====================================================

        composable(LOGIN) { entry ->

            val registered by entry.savedStateHandle
                .getStateFlow(REGISTERED_KEY, false)
                .collectAsStateWithLifecycle()

            LoginScreen(
                onAuthorized = {
                    navController.navigate(HOME) {
                        popUpTo(LOGIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onRegisterClick = {
                    navController.navigate(REGISTER)
                },

                registered = registered
            )
        }

        // ====================================================
        // REGISTER
        // ====================================================

        composable(REGISTER) {

            RegisterScreen(
                onRegistered = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(REGISTERED_KEY, true)

                    navController.popBackStack()
                },

                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // ====================================================
        // HOME
        // ====================================================

        composable(HOME) {
            val matching: MatchViewModel = hiltViewModel()
            val chats: ChatsViewModel = hiltViewModel()
            val userName by session.username.collectAsStateWithLifecycle()
            val chatState by chats.state.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            LaunchedEffect(chats) {
                chats.incoming.collect { event ->
                    val userId = session.currentUserId().orEmpty()
                    val nick = event.peerUsername
                    val text = if (nick.isBlank()) {
                        "Вам написал ${event.peerName}"
                    } else {
                        "Вам написал ${event.peerName} (@$nick)"
                    }
                    inbox.signal(userId, NotificationKinds.MESSAGE, text, event.matchId)
                }
            }
            LaunchedEffect(lifecycleOwner) {
                lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    val userId = session.currentUserId()
                    chats.start(userId.orEmpty())
                    inbox.open(userId.orEmpty())
                    session.refreshUsername()
                    matching.deliverIncoming(userId.orEmpty()) { matchId, text ->
                        inbox.ensure(userId.orEmpty(), NotificationKinds.INTEREST, text, matchId)
                    }
                }
            }

            val search: SearchViewModel = hiltViewModel()
            val uid = session.currentUserId().orEmpty()
            NavigationScreen(
                searchContent = { open, profile ->
                    SearchScreen(search, uid, { open(it.role == SearchRole.READER, it.uid) }, profile)
                },
                publicProfileContent = { reader, profileUid, back, profile ->
                    PublicProfileScreen(search, if (reader) SearchRole.READER else SearchRole.AUTHOR, profileUid, uid, back, profile)
                },
                userName = userName,
                chatsUnread = chatState.unread,
                profileContent = {
                    MyProfileRoute(
                        onLogout = {
                            session.signOut()
                            navController.navigate(LOGIN) {
                                popUpTo(HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onCreateReader = { navController.navigate(ProfileRoutes.create(ProfileKind.READER)) },
                        onCreateWriter = { navController.navigate(ProfileRoutes.create(ProfileKind.WRITER)) },
                        onOpenReaderSettings = { navController.navigate(ProfileRoutes.edit(ProfileKind.READER)) },
                        onOpenWriterSettings = { navController.navigate(ProfileRoutes.edit(ProfileKind.WRITER)) },
                        onAddWork = { navController.navigate(WorkRoutes.ADD) }
                    )
                },
                matchContent = {
                    MatchScreen(userId = session.currentUserId().orEmpty())
                },
                chatsContent = { matchId, token ->
                    ChatsScreen(
                        userId = session.currentUserId().orEmpty(),
                        focusMatchId = matchId,
                        focusToken = token,
                        viewModel = chats
                    )
                },
                bell = { item, openChat ->
                    NotificationBell(
                        accent = item.accent.colors().accent,
                        viewModel = inbox,
                        onWrite = openChat
                    )
                }
            )
        }

        composable(
            route = ProfileRoutes.PATTERN,
            arguments = listOf(
                navArgument(ProfileRoutes.ARG_KIND) { type = NavType.StringType },
                navArgument(ProfileRoutes.ARG_EDIT) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) {
            ProfileEditRoute(
                onBack = { navController.popBackStack() },
                onDone = { message ->
                    inbox.record(session.currentUserId().orEmpty(), NotificationKinds.PROFILE, message)
                    navController.popBackStack()
                }
            )
        }

        composable(WorkRoutes.ADD) {
            AddWorkRoute(
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }
    }
}
