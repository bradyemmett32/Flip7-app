package com.flip7.scorekeeper.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.flip7.scorekeeper.data.db.entities.GamePlayer
import kotlinx.coroutines.flow.Flow

@Dao
interface GamePlayerDao {

    @Query("SELECT * FROM game_players WHERE gameId = :gameId ORDER BY selectionOrder ASC")
    fun getGamePlayersForGame(gameId: Long): Flow<List<GamePlayer>>

    @Query("SELECT * FROM game_players WHERE gameId = :gameId ORDER BY selectionOrder ASC")
    suspend fun getGamePlayersForGameSync(gameId: Long): List<GamePlayer>

    @Query("SELECT * FROM game_players WHERE playerId = :playerId ORDER BY gameId DESC")
    fun getGamePlayersForPlayer(playerId: Long): Flow<List<GamePlayer>>

    @Query("SELECT * FROM game_players WHERE gameId IN (:gameIds)")
    suspend fun getGamePlayersForGames(gameIds: List<Long>): List<GamePlayer>

    @Insert
    suspend fun insertGamePlayers(gamePlayers: List<GamePlayer>)

    @Update
    suspend fun updateGamePlayer(gamePlayer: GamePlayer)

    @Update
    suspend fun updateGamePlayers(gamePlayers: List<GamePlayer>)
}
