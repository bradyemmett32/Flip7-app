package com.flip7.scorekeeper.ui.end

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flip7.scorekeeper.data.db.entities.EndReason
import com.flip7.scorekeeper.data.db.entities.Game
import com.flip7.scorekeeper.data.db.entities.Player
import com.flip7.scorekeeper.data.repository.GameRepository
import com.flip7.scorekeeper.data.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerStanding(
    val player: Player,
    val finalScore: Int,
    val placement: Int,
    val isWinner: Boolean,
    val hadFlip7Bonus: Boolean
)

data class GameEndUiState(
    val game: Game? = null,
    val winner: Player? = null,
    val standings: List<PlayerStanding> = emptyList(),
    val isTiebreaker: Boolean = false,
    val isLoading: Boolean = true
)

class GameEndViewModel(
    private val gameId: Long,
    private val gameRepository: GameRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameEndUiState())
    val uiState: StateFlow<GameEndUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadGameEnd()
        }
    }

    private suspend fun loadGameEnd() {
        val game = gameRepository.getGameById(gameId) ?: return
        val gamePlayers = gameRepository.getGamePlayersForGameSync(gameId)
        val playerIds = gamePlayers.map { it.playerId }
        val players = playerRepository.getPlayersByIds(playerIds).associateBy { it.id }
        val roundEntries = gameRepository.getRoundEntriesForGameSync(gameId)

        // Check if there was a tiebreaker (multiple players with the same top score)
        val topScore = gamePlayers.maxOfOrNull { it.finalScore } ?: 0
        val topScorers = gamePlayers.count { it.finalScore == topScore }
        val isTiebreaker = topScorers > 1 && game.endReason == EndReason.EARLY_END

        // Check which players had Flip7 bonus in any round
        val playersWithBonus = roundEntries.filter { it.isFlip7Bonus }.map { it.playerId }.toSet()

        val standings = gamePlayers
            .sortedWith(compareBy({ it.placement }, { it.selectionOrder }))
            .map { gp ->
                PlayerStanding(
                    player = players[gp.playerId] ?: Player(id = gp.playerId, name = "Unknown"),
                    finalScore = gp.finalScore,
                    placement = gp.placement,
                    isWinner = gp.playerId == game.winnerId,
                    hadFlip7Bonus = gp.playerId in playersWithBonus
                )
            }

        val winner = game.winnerId?.let { players[it] }

        _uiState.update {
            GameEndUiState(
                game = game,
                winner = winner,
                standings = standings,
                isTiebreaker = isTiebreaker,
                isLoading = false
            )
        }
    }

    companion object {
        fun factory(
            gameId: Long,
            gameRepository: GameRepository,
            playerRepository: PlayerRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GameEndViewModel(gameId, gameRepository, playerRepository) as T
        }
    }
}
