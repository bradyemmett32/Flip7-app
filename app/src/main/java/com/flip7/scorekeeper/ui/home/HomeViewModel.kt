package com.flip7.scorekeeper.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flip7.scorekeeper.data.db.entities.Game
import com.flip7.scorekeeper.data.db.entities.Player
import com.flip7.scorekeeper.data.repository.GameRepository
import com.flip7.scorekeeper.data.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LatestGameSummary(
    val game: Game,
    val winner: Player?,
    val playerCount: Int
)

data class HomeUiState(
    val latestGameSummary: LatestGameSummary? = null,
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val gameRepository: GameRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                gameRepository.latestGame,
                playerRepository.allPlayers,
                gameRepository.allGames
            ) { latestGame, allPlayers, _ ->
                if (latestGame == null) {
                    HomeUiState(isLoading = false)
                } else {
                    val winner = latestGame.winnerId?.let { wId ->
                        allPlayers.firstOrNull { it.id == wId }
                    }
                    val playerCount = gameRepository.getGamePlayersForGameSync(latestGame.id).size
                    HomeUiState(
                        latestGameSummary = LatestGameSummary(latestGame, winner, playerCount),
                        isLoading = false
                    )
                }
            }.collect { state ->
                _uiState.update { state }
            }
        }
    }

    companion object {
        fun factory(
            gameRepository: GameRepository,
            playerRepository: PlayerRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(gameRepository, playerRepository) as T
        }
    }
}
