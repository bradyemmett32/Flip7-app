package com.flip7.scorekeeper.ui.detail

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PlayerGameHistoryEntry(
    val game: Game,
    val finalScore: Int,
    val placement: Int,
    val opponentNames: List<String>,
    val dateFormatted: String
)

data class PlayerDetailUiState(
    val player: Player? = null,
    val totalGames: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val totalPoints: Int = 0,
    val winRate: Float = 0f,
    val gameHistory: List<PlayerGameHistoryEntry> = emptyList(),
    val isEditingName: Boolean = false,
    val editNameValue: String = "",
    val nameEditError: String? = null,
    val isLoading: Boolean = true
)

class PlayerDetailViewModel(
    private val playerId: Long,
    private val playerRepository: PlayerRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerDetailUiState())
    val uiState: StateFlow<PlayerDetailUiState> = _uiState.asStateFlow()

    private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    init {
        viewModelScope.launch {
            loadPlayerDetail()
        }
    }

    private suspend fun loadPlayerDetail() {
        val player = playerRepository.getPlayerById(playerId) ?: return
        val allGames = gameRepository.allGames.first()
        val gamePlayers = gameRepository.getGamePlayersForPlayer(playerId).first()
        val allPlayers = playerRepository.allPlayers.first()
        val playerMap = allPlayers.associateBy { it.id }

        val wins = gamePlayers.count { it.placement == 1 }
        val totalGames = gamePlayers.size
        val losses = totalGames - wins
        val totalPoints = gamePlayers.sumOf { it.finalScore }
        val winRate = if (totalGames > 0) wins.toFloat() / totalGames.toFloat() else 0f

        val gameMap = allGames.associateBy { it.id }

        val allGameIds = gamePlayers.map { it.gameId }
        val allGpByGame = gameRepository.getGamePlayersForGames(allGameIds).groupBy { it.gameId }

        val history = gamePlayers
            .sortedByDescending { gp -> gameMap[gp.gameId]?.startedAt ?: 0L }
            .mapNotNull { gp ->
                val game = gameMap[gp.gameId] ?: return@mapNotNull null
                val allGpInGame = allGpByGame[gp.gameId] ?: emptyList()
                val opponentNames = allGpInGame
                    .filter { it.playerId != playerId }
                    .mapNotNull { playerMap[it.playerId]?.name }
                PlayerGameHistoryEntry(
                    game = game,
                    finalScore = gp.finalScore,
                    placement = gp.placement,
                    opponentNames = opponentNames,
                    dateFormatted = dateFormatter.format(Date(game.startedAt))
                )
            }

        _uiState.update {
            PlayerDetailUiState(
                player = player,
                totalGames = totalGames,
                wins = wins,
                losses = losses,
                totalPoints = totalPoints,
                winRate = winRate,
                gameHistory = history,
                editNameValue = player.name,
                isLoading = false
            )
        }
    }

    fun startEditingName() {
        _uiState.update { it.copy(isEditingName = true, editNameValue = it.player?.name ?: "") }
    }

    fun onEditNameChange(name: String) {
        _uiState.update { it.copy(editNameValue = name, nameEditError = null) }
    }

    fun cancelEditingName() {
        _uiState.update { it.copy(isEditingName = false, nameEditError = null) }
    }

    fun savePlayerName() {
        val newName = _uiState.value.editNameValue.trim()
        if (newName.isBlank()) {
            _uiState.update { it.copy(nameEditError = "Name cannot be empty") }
            return
        }
        viewModelScope.launch {
            val player = _uiState.value.player ?: return@launch
            playerRepository.updatePlayer(player.copy(name = newName))
            _uiState.update { it.copy(player = player.copy(name = newName), isEditingName = false) }
        }
    }

    companion object {
        fun factory(
            playerId: Long,
            playerRepository: PlayerRepository,
            gameRepository: GameRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PlayerDetailViewModel(playerId, playerRepository, gameRepository) as T
        }
    }
}
