package com.flip7.scorekeeper.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.flip7.scorekeeper.data.db.entities.RoundEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface RoundEntryDao {

    @Query("SELECT * FROM round_entries WHERE gameId = :gameId ORDER BY roundNumber ASC, playerId ASC")
    fun getRoundEntriesForGame(gameId: Long): Flow<List<RoundEntry>>

    @Query("SELECT * FROM round_entries WHERE gameId = :gameId ORDER BY roundNumber ASC, playerId ASC")
    suspend fun getRoundEntriesForGameSync(gameId: Long): List<RoundEntry>

    @Query("SELECT * FROM round_entries WHERE gameId = :gameId AND playerId = :playerId ORDER BY roundNumber DESC LIMIT 1")
    suspend fun getLatestRoundEntryForPlayer(gameId: Long, playerId: Long): RoundEntry?

    @Query("SELECT MAX(roundNumber) FROM round_entries WHERE gameId = :gameId")
    suspend fun getMaxRoundNumber(gameId: Long): Int?

    @Query("DELETE FROM round_entries WHERE gameId = :gameId AND roundNumber = :roundNumber")
    suspend fun deleteRoundEntries(gameId: Long, roundNumber: Int)

    @Insert
    suspend fun insertRoundEntries(roundEntries: List<RoundEntry>)

    @Query("SELECT * FROM round_entries WHERE gameId = :gameId AND playerId = :playerId ORDER BY roundNumber ASC")
    fun getRoundEntriesForPlayerInGame(gameId: Long, playerId: Long): Flow<List<RoundEntry>>
}
