package com.flip7.scorekeeper.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flip7.scorekeeper.data.db.entities.Game
import com.flip7.scorekeeper.data.db.entities.GamePlayer
import com.flip7.scorekeeper.data.db.entities.Player
import com.flip7.scorekeeper.data.repository.GameRepository
import com.flip7.scorekeeper.data.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameSetupUiState(
    val availablePlayers: List<Player> = emptyList(),
    /** Ordered list of selected player IDs (preserves selection order for tiebreaking) */
    val selectedPlayerIds: List<Long> = emptyList(),
    val newPlayerName: String = "",
    val nameError: String? = null,
    /** Non-null once a game has been created — navigate to ActiveGameScreen */
    val startedGameId: Long? = null
)

class GameSetupViewModel(
    private val playerRepository: PlayerRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameSetupUiState())
    val uiState: StateFlow<GameSetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            playerRepository.activePlayers.collect { players ->
                _uiState.update { it.copy(availablePlayers = players) }
            }
        }
    }

    fun onNewPlayerNameChange(name: String) {
        _uiState.update { it.copy(newPlayerName = name, nameError = null) }
    }

    fun togglePlayerSelection(playerId: Long) {
        _uiState.update { state ->
            val selected = state.selectedPlayerIds.toMutableList()
            if (selected.contains(playerId)) {
                selected.remove(playerId)
            } else if (selected.size < 8) {
                selected.add(playerId)
            }
            state.copy(selectedPlayerIds = selected)
        }
    }

    fun addNewPlayer() {
        val name = _uiState.value.newPlayerName.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(nameError = "Name cannot be empty") }
            return
        }
        if (_uiState.value.availablePlayers.any { it.name.equals(name, ignoreCase = true) }) {
            _uiState.update { it.copy(nameError = "A player with this name already exists") }
            return
        }
        viewModelScope.launch {
            val newId = playerRepository.insertPlayer(Player(name = name))
            _uiState.update { state ->
                val selected = state.selectedPlayerIds.toMutableList()
                if (selected.size < 8) selected.add(newId)
                state.copy(
                    newPlayerName = "",
                    nameError = null,
                    selectedPlayerIds = selected
                )
            }
        }
    }

    fun startGame() {
        val selectedIds = _uiState.value.selectedPlayerIds
        if (selectedIds.size < 2) return

        viewModelScope.launch {
            val gameId = gameRepository.insertGame(Game())
            val gamePlayers = selectedIds.mapIndexed { index, playerId ->
                GamePlayer(gameId = gameId, playerId = playerId, selectionOrder = index)
            }
            gameRepository.insertGamePlayers(gamePlayers)
            _uiState.update { it.copy(startedGameId = gameId) }
        }
    }

    fun onNavigatedToGame() {
        _uiState.update { it.copy(startedGameId = null) }
    }

    companion object {
        fun factory(
            playerRepository: PlayerRepository,
            gameRepository: GameRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GameSetupViewModel(playerRepository, gameRepository) as T
        }
    }
}
