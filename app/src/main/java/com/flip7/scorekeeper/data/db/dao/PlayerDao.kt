package com.flip7.scorekeeper.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.flip7.scorekeeper.data.db.entities.Player
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {

    @Query("SELECT * FROM players WHERE isActive = 1 ORDER BY createdAt ASC")
    fun getActivePlayers(): Flow<List<Player>>

    @Query("SELECT * FROM players ORDER BY createdAt ASC")
    fun getAllPlayers(): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE id = :id")
    suspend fun getPlayerById(id: Long): Player?

    @Query("SELECT * FROM players WHERE id IN (:ids)")
    suspend fun getPlayersByIds(ids: List<Long>): List<Player>

    @Insert
    suspend fun insertPlayer(player: Player): Long

    @Update
    suspend fun updatePlayer(player: Player)

    @Query("UPDATE players SET isActive = 0 WHERE id = :id")
    suspend fun softDeletePlayer(id: Long)
}
