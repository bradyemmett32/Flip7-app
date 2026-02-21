package com.flip7.scorekeeper.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flip7.scorekeeper.Flip7Application
import com.flip7.scorekeeper.ui.detail.PlayerDetailScreen
import com.flip7.scorekeeper.ui.end.GameEndScreen
import com.flip7.scorekeeper.ui.game.ActiveGameScreen
import com.flip7.scorekeeper.ui.home.HomeScreen
import com.flip7.scorekeeper.ui.setup.GameSetupScreen
import com.flip7.scorekeeper.ui.stats.PlayerStatsScreen

private object Routes {
    const val HOME = "home"
    const val GAME_SETUP = "game_setup"
    const val ACTIVE_GAME = "active_game/{gameId}"
    const val GAME_END = "game_end/{gameId}"
    const val PLAYER_STATS = "player_stats"
    const val PLAYER_DETAIL = "player_detail/{playerId}"

    fun activeGame(gameId: Long) = "active_game/$gameId"
    fun gameEnd(gameId: Long) = "game_end/$gameId"
    fun playerDetail(playerId: Long) = "player_detail/$playerId"
}

@Composable
fun Flip7NavGraph() {
    val navController = rememberNavController()
    val application = LocalContext.current.applicationContext as Flip7Application

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNewGame = { navController.navigate(Routes.GAME_SETUP) },
                onPlayerStats = { navController.navigate(Routes.PLAYER_STATS) },
                application = application
            )
        }

        composable(Routes.GAME_SETUP) {
            GameSetupScreen(
                onBack = { navController.popBackStack() },
                onGameStarted = { gameId ->
                    navController.navigate(Routes.activeGame(gameId)) {
                        popUpTo(Routes.GAME_SETUP) { inclusive = true }
                    }
                },
                application = application
            )
        }

        composable(
            route = Routes.ACTIVE_GAME,
            arguments = listOf(navArgument("gameId") { type = NavType.LongType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getLong("gameId") ?: return@composable
            ActiveGameScreen(
                gameId = gameId,
                onGameEnd = { completedGameId ->
                    navController.navigate(Routes.gameEnd(completedGameId)) {
                        popUpTo(Routes.activeGame(gameId)) { inclusive = true }
                    }
                },
                application = application
            )
        }

        composable(
            route = Routes.GAME_END,
            arguments = listOf(navArgument("gameId") { type = NavType.LongType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getLong("gameId") ?: return@composable
            GameEndScreen(
                gameId = gameId,
                onDone = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                application = application
            )
        }

        composable(Routes.PLAYER_STATS) {
            PlayerStatsScreen(
                onBack = { navController.popBackStack() },
                onPlayerSelected = { playerId ->
                    navController.navigate(Routes.playerDetail(playerId))
                },
                application = application
            )
        }

        composable(
            route = Routes.PLAYER_DETAIL,
            arguments = listOf(navArgument("playerId") { type = NavType.LongType })
        ) { backStackEntry ->
            val playerId = backStackEntry.arguments?.getLong("playerId") ?: return@composable
            PlayerDetailScreen(
                playerId = playerId,
                onBack = { navController.popBackStack() },
                application = application
            )
        }
    }
}
