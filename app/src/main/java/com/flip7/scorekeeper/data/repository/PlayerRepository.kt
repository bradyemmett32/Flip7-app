package com.flip7.scorekeeper.data.repository

import com.flip7.scorekeeper.data.db.dao.PlayerDao
import com.flip7.scorekeeper.data.db.entities.Player
import kotlinx.coroutines.flow.Flow

class PlayerRepository(private val playerDao: PlayerDao) {

    val activePlayers: Flow<List<Player>> = playerDao.getActivePlayers()

    val allPlayers: Flow<List<Player>> = playerDao.getAllPlayers()

    suspend fun getPlayerById(id: Long): Player? = playerDao.getPlayerById(id)

    suspend fun getPlayersByIds(ids: List<Long>): List<Player> = playerDao.getPlayersByIds(ids)

    suspend fun insertPlayer(player: Player): Long = playerDao.insertPlayer(player)

    suspend fun updatePlayer(player: Player) = playerDao.updatePlayer(player)

    suspend fun softDeletePlayer(id: Long) = playerDao.softDeletePlayer(id)
}
