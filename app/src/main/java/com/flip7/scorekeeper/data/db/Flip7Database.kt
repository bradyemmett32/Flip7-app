package com.flip7.scorekeeper.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.flip7.scorekeeper.data.db.dao.GameDao
import com.flip7.scorekeeper.data.db.dao.GamePlayerDao
import com.flip7.scorekeeper.data.db.dao.PlayerDao
import com.flip7.scorekeeper.data.db.dao.RoundEntryDao
import com.flip7.scorekeeper.data.db.entities.Game
import com.flip7.scorekeeper.data.db.entities.GamePlayer
import com.flip7.scorekeeper.data.db.entities.Player
import com.flip7.scorekeeper.data.db.entities.RoundEntry

@Database(
    entities = [Player::class, Game::class, GamePlayer::class, RoundEntry::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class Flip7Database : RoomDatabase() {

    abstract fun playerDao(): PlayerDao
    abstract fun gameDao(): GameDao
    abstract fun gamePlayerDao(): GamePlayerDao
    abstract fun roundEntryDao(): RoundEntryDao

    companion object {
        @Volatile
        private var INSTANCE: Flip7Database? = null

        fun getDatabase(context: Context): Flip7Database {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Flip7Database::class.java,
                    "flip7_database"
                )
                    // Add migrations here as the schema evolves:
                    // .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
