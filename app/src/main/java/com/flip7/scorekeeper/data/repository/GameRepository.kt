package com.flip7.scorekeeper.data.repository

import com.flip7.scorekeeper.data.db.dao.GameDao
import com.flip7.scorekeeper.data.db.dao.GamePlayerDao
import com.flip7.scorekeeper.data.db.dao.RoundEntryDao
import com.flip7.scorekeeper.data.db.entities.Game
import com.flip7.scorekeeper.data.db.entities.GamePlayer
import com.flip7.scorekeeper.data.db.entities.RoundEntry
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val gameDao: GameDao,
    private val gamePlayerDao: GamePlayerDao,
    private val roundEntryDao: RoundEntryDao
) {
    val allGames: Flow<List<Game>> = gameDao.getAllGames()

    val latestGame: Flow<Game?> = gameDao.getLatestGame()

    suspend fun getGameById(id: Long): Game? = gameDao.getGameById(id)

    suspend fun insertGame(game: Game): Long = gameDao.insertGame(game)

    suspend fun updateGame(game: Game) = gameDao.updateGame(game)

    // --- GamePlayer ---

    fun getGamePlayersForGame(gameId: Long): Flow<List<GamePlayer>> =
        gamePlayerDao.getGamePlayersForGame(gameId)

    suspend fun getGamePlayersForGameSync(gameId: Long): List<GamePlayer> =
        gamePlayerDao.getGamePlayersForGameSync(gameId)

    fun getGamePlayersForPlayer(playerId: Long): Flow<List<GamePlayer>> =
        gamePlayerDao.getGamePlayersForPlayer(playerId)

    suspend fun insertGamePlayers(gamePlayers: List<GamePlayer>) =
        gamePlayerDao.insertGamePlayers(gamePlayers)

    suspend fun updateGamePlayer(gamePlayer: GamePlayer) =
        gamePlayerDao.updateGamePlayer(gamePlayer)

    suspend fun updateGamePlayers(gamePlayers: List<GamePlayer>) =
        gamePlayerDao.updateGamePlayers(gamePlayers)

    suspend fun getGamePlayersForGames(gameIds: List<Long>): List<GamePlayer> =
        gamePlayerDao.getGamePlayersForGames(gameIds)

    // --- RoundEntry ---

    fun getRoundEntriesForGame(gameId: Long): Flow<List<RoundEntry>> =
        roundEntryDao.getRoundEntriesForGame(gameId)

    suspend fun getRoundEntriesForGameSync(gameId: Long): List<RoundEntry> =
        roundEntryDao.getRoundEntriesForGameSync(gameId)

    suspend fun getMaxRoundNumber(gameId: Long): Int? =
        roundEntryDao.getMaxRoundNumber(gameId)

    suspend fun deleteRoundEntries(gameId: Long, roundNumber: Int) =
        roundEntryDao.deleteRoundEntries(gameId, roundNumber)

    suspend fun insertRoundEntries(roundEntries: List<RoundEntry>) =
        roundEntryDao.insertRoundEntries(roundEntries)

    @Transaction
    suspend fun finalizeGame(game: Game, updatedPlayers: List<GamePlayer>) {
        gamePlayerDao.updateGamePlayers(updatedPlayers)
        gameDao.updateGame(game)
    }
}
