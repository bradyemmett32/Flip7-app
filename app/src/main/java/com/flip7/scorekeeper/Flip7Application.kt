package com.flip7.scorekeeper

import android.app.Application
import com.flip7.scorekeeper.data.db.Flip7Database
import com.flip7.scorekeeper.data.repository.GameRepository
import com.flip7.scorekeeper.data.repository.PlayerRepository

class Flip7Application : Application() {

    val database by lazy { Flip7Database.getDatabase(this) }

    val playerRepository by lazy { PlayerRepository(database.playerDao()) }

    val gameRepository by lazy {
        GameRepository(
            database,
            database.gameDao(),
            database.gamePlayerDao(),
            database.roundEntryDao()
        )
    }
}
