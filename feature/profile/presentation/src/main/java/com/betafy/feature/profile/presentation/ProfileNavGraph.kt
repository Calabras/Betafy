package com.betafy.feature.profile.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.betafy.feature.profile.presentation.profileEdit.ProfileEditRoute

/**
 * Вызовите из вашего NavHost: profileDestinations(navController)
 *
 * MY_PROFILE_ROUTE — ваш существующий маршрут экрана «Мой профиль».
 * Замените onOpenSettings / onLogout / onOpenFaq на свои реализации.
 */
fun NavGraphBuilder.profileDestinations(
    navController: NavController,
    myProfileRoute: String,
    onOpenSettings: () -> Unit,
    onOpenFaq: () -> Unit,
    onLogout: () -> Unit
) {
    composable(myProfileRoute) {
        MyProfileRoute(
            onCreateReader = { navController.navigate(ProfileRoutes.create(ProfileKind.READER)) },
            onCreateWriter = { navController.navigate(ProfileRoutes.create(ProfileKind.WRITER)) },
            onOpenReaderSettings = { navController.navigate(ProfileRoutes.edit(ProfileKind.READER)) },
            onOpenWriterSettings = { navController.navigate(ProfileRoutes.edit(ProfileKind.WRITER)) },
            onOpenSettings = onOpenSettings,
            onOpenFaq = onOpenFaq,
            onLogout = onLogout
        )
    }

    // Один маршрут и для создания, и для редактирования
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
            onDone = { navController.popBackStack() }
        )
    }
}