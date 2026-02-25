package com.jenn.rickandmorty.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jenn.rickandmorty.presentation.characters.CharactersScreen
import com.jenn.rickandmorty.presentation.detail.CharacterDetailScreen

sealed class Screen(val route: String) {
    data object Characters : Screen("characters")
    data object CharacterDetail : Screen("characters/{characterId}") {
        fun createRoute(id: Int) = "characters/$id"
    }
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Characters.route
    ) {
        composable(Screen.Characters.route) {
            CharactersScreen(
                onCharacterClick = { id ->
                    navController.navigate(Screen.CharacterDetail.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.CharacterDetail.route,
            arguments = listOf(navArgument("characterId") { type = NavType.IntType })
        ) {
            CharacterDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
