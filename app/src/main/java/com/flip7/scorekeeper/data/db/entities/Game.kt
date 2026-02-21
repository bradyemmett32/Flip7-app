package com.flip7.scorekeeper.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EndReason {
    COMPLETED,
    EARLY_END
}

@Entity(tableName = "games")
data class Game(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long = System.currentTimeMillis(),
    val endedAt: Long? = null,
    val endReason: EndReason? = null,
    val winnerId: Long? = null
)
