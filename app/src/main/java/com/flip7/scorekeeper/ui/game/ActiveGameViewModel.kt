package com.flip7.scorekeeper.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flip7.scorekeeper.data.db.entities.EndReason
import com.flip7.scorekeeper.data.db.entities.GamePlayer
import com.flip7.scorekeeper.data.db.entities.RoundEntry
import com.flip7.scorekeeper.data.repository.GameRepository
import com.flip7.scorekeeper.data.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerRoundState(
    val playerId: Long,
    val playerName: String,
    val currentScore: Int,
    val selectionOrder: Int,
    val roundInput: String = "0",
    val isFlip7Bonus: Boolean = false,
    val inputError: Boolean = false
)

data class ActiveGameUiState(
    val gameId: Long = 0L,
    val roundNumber: Int = 1,
    /** Players in selection order — used for round entry UI */
    val playerStates: List<PlayerRoundState> = emptyList(),
    /** Players sorted by score desc (tiebreak: selection order asc) — used for scoreboard */
    val sortedPlayerStates: List<PlayerRoundState> = emptyList(),
    val canUndo: Boolean = false,
    val showEndGameDialog: Boolean = false,
    /** True while a round submission coroutine is in flight — prevents double-submit */
    val isSubmitting: Boolean = false,
    /** When non-null, navigate to GameEndScreen with this gameId */
    val completedGameId: Long? = null
)

class ActiveGameViewModel(
    private val gameId: Long,
    private val gameRepository: GameRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveGameUiState(gameId = gameId))
    val uiState: StateFlow<ActiveGameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadGameState()
        }
    }

    private suspend fun loadGameState() {
        val gamePlayers = gameRepository.getGamePlayersForGameSync(gameId)
        val playerIds = gamePlayers.map { it.playerId }
        val players = playerRepository.getPlayersByIds(playerIds).associateBy { it.id }
        val allEntries = gameRepository.getRoundEntriesForGameSync(gameId)
        val maxRound = gameRepository.getMaxRoundNumber(gameId) ?: 0
        val nextRound = maxRound + 1
        val canUndo = maxRound > 0

        // Compute each player's current running total from latest round entry
        val runningTotals = gamePlayers.associate { gp ->
            val latestEntry = allEntries
                .filter { it.playerId == gp.playerId }
                .maxByOrNull { it.roundNumber }
            gp.playerId to (latestEntry?.runningTotal ?: 0)
        }

        val playerStates = gamePlayers.map { gp ->
            PlayerRoundState(
                playerId = gp.playerId,
                playerName = players[gp.playerId]?.name ?: "Unknown",
                currentScore = runningTotals[gp.playerId] ?: 0,
                selectionOrder = gp.selectionOrder
            )
        }

        _uiState.update {
            it.copy(
                roundNumber = nextRound,
                playerStates = playerStates,
                sortedPlayerStates = playerStates.sortedWith(
                    compareByDescending<PlayerRoundState> { ps -> ps.currentScore }
                        .thenBy { ps -> ps.selectionOrder }
                ),
                canUndo = canUndo,
                isSubmitting = false
            )
        }
    }

    fun onRoundInputChange(playerId: Long, input: String) {
        _uiState.update { state ->
            val updated = state.playerStates.map { ps ->
                if (ps.playerId == playerId) ps.copy(roundInput = input, inputError = false) else ps
            }
            state.copy(playerStates = updated)
        }
    }

    fun onFlip7BonusToggle(playerId: Long) {
        _uiState.update { state ->
            val updated = state.playerStates.map { ps ->
                if (ps.playerId == playerId) ps.copy(isFlip7Bonus = !ps.isFlip7Bonus) else ps
            }
            state.copy(playerStates = updated)
        }
    }

    fun submitRound() {
        if (_uiState.value.isSubmitting) return
        val state = _uiState.value
        // Validate all inputs
        val parsed = state.playerStates.map { ps ->
            val points = ps.roundInput.trim().toIntOrNull()
            ps to points
        }
        val hasError = parsed.any { (_, p) -> p == null || p < 0 }
        if (hasError) {
            _uiState.update { s ->
                s.copy(playerStates = parsed.map { (ps, p) ->
                    ps.copy(inputError = p == null || p < 0)
                })
            }
            return
        }

        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val currentRound = state.roundNumber
            val entries = parsed.map { (ps, points) ->
                val newTotal = ps.currentScore + points!!
                RoundEntry(
                    gameId = gameId,
                    playerId = ps.playerId,
                    roundNumber = currentRound,
                    pointsEarned = points,
                    isFlip7Bonus = ps.isFlip7Bonus,
                    runningTotal = newTotal
                )
            }
            gameRepository.insertRoundEntries(entries)

            // Check win condition: any player at >= 200
            val newTotals = parsed.map { (ps, points) -> ps.playerId to ps.currentScore + points!! }
            val winners = newTotals.filter { (_, total) -> total >= 200 }
            if (winners.isNotEmpty()) {
                endGame(EndReason.COMPLETED, newTotals)
            } else {
                loadGameState()
            }
        }
    }

    fun undoLastRound() {
        viewModelScope.launch {
            val maxRound = gameRepository.getMaxRoundNumber(gameId) ?: return@launch
            if (maxRound < 1) return@launch
            gameRepository.deleteRoundEntries(gameId, maxRound)
            loadGameState()
        }
    }

    fun showEndGameDialog() {
        _uiState.update { it.copy(showEndGameDialog = true) }
    }

    fun dismissEndGameDialog() {
        _uiState.update { it.copy(showEndGameDialog = false) }
    }

    fun confirmEndGameEarly() {
        viewModelScope.launch {
            val state = _uiState.value
            val totals = state.playerStates.map { it.playerId to it.currentScore }
            endGame(EndReason.EARLY_END, totals)
        }
    }

    private suspend fun endGame(reason: EndReason, totals: List<Pair<Long, Int>>) {
        val gamePlayers = gameRepository.getGamePlayersForGameSync(gameId)
        val gpByPlayerId = gamePlayers.associateBy { it.playerId }

        // Sort by score desc, tiebreak by selectionOrder asc
        val ranked = totals.sortedWith(
            compareByDescending<Pair<Long, Int>> { (_, score) -> score }
                .thenBy { (playerId, _) -> gpByPlayerId[playerId]?.selectionOrder ?: Int.MAX_VALUE }
        )

        val winnerId = ranked.firstOrNull()?.first

        // Assign placements (handle tied scores → same placement)
        val updatedGamePlayers = mutableListOf<GamePlayer>()
        var placement = 1
        ranked.forEachIndexed { index, (playerId, score) ->
            val prevScore = if (index > 0) ranked[index - 1].second else null
            val actualPlacement = if (prevScore != null && score == prevScore) {
                updatedGamePlayers.last().placement
            } else {
                placement
            }
            val gp = gpByPlayerId[playerId]
            if (gp != null) {
                updatedGamePlayers.add(gp.copy(finalScore = score, placement = actualPlacement))
            }
            placement++
        }
        gameRepository.updateGamePlayers(updatedGamePlayers)

        val game = gameRepository.getGameById(gameId)
        if (game != null) {
            gameRepository.updateGame(
                game.copy(
                    endedAt = System.currentTimeMillis(),
                    endReason = reason,
                    winnerId = winnerId
                )
            )
        }

        _uiState.update { it.copy(showEndGameDialog = false, completedGameId = gameId) }
    }

    fun onNavigatedToGameEnd() {
        _uiState.update { it.copy(completedGameId = null) }
    }

    companion object {
        fun factory(
            gameId: Long,
            gameRepository: GameRepository,
            playerRepository: PlayerRepository
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ActiveGameViewModel(gameId, gameRepository, playerRepository) as T
        }
    }
}
