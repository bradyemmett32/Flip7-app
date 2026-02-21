package com.flip7.scorekeeper.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flip7.scorekeeper.data.db.entities.Player
import com.flip7.scorekeeper.data.repository.GameRepository
import com.flip7.scorekeeper.data.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerSummary(
    val player: Player,
    val totalGames: Int,
    val wins: Int,
    val totalPoints: Int
)

data class PlayerStatsUiState(
    val playerSummaries: List<PlayerSummary> = emptyList(),
    val isLoading: Boolean = true,
    val showDeleteConfirmFor: Long? = null
)

class PlayerStatsViewModel(
    private val playerRepository: PlayerRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerStatsUiState())
    val uiState: StateFlow<PlayerStatsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            playerRepository.allPlayers.collect { players ->
                loadSummaries(players)
            }
        }
    }

    private suspend fun loadSummaries(players: List<Player>) {
        val summaries = players.map { player ->
            val gpList = gameRepository.getGamePlayersForPlayer(player.id).first()
            val wins = gpList.count { it.placement == 1 }
            val totalPoints = gpList.sumOf { it.finalScore }
            PlayerSummary(
                player = player,
                totalGames = gpList.size,
                wins = wins,
                totalPoints = totalPoints
            )
        }
        _uiState.update { it.copy(playerSummaries = summaries, isLoading = false) }
    }

    fun requestDeletePlayer(playerId: Long) {
        _uiState.update { it.copy(showDeleteConfirmFor = playerId) }
    }

    fun dismissDeleteConfirm() {
        _uiState.update { it.copy(showDeleteConfirmFor = null) }
    }

    fun confirmDeletePlayer(playerId: Long) {
        viewModelScope.launch {
            playerRepository.softDeletePlayer(playerId)
            _uiState.update { it.copy(showDeleteConfirmFor = null) }
        }
    }

    companion object {
        fun factory(
            playerRepository: PlayerRepository,
            gameRepository: GameRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PlayerStatsViewModel(playerRepository, gameRepository) as T
        }
    }
}
