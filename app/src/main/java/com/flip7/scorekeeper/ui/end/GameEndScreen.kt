package com.flip7.scorekeeper.ui.end

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flip7.scorekeeper.Flip7Application
import com.flip7.scorekeeper.data.db.entities.EndReason
import com.flip7.scorekeeper.ui.theme.BonusGold
import com.flip7.scorekeeper.ui.theme.GoldAccent
import com.flip7.scorekeeper.ui.theme.GoldLight
import com.flip7.scorekeeper.ui.theme.TurquoisePrimary

@Composable
fun GameEndScreen(
    gameId: Long,
    onDone: () -> Unit,
    application: Flip7Application,
    viewModel: GameEndViewModel = viewModel(
        key = "game_end_$gameId",
        factory = GameEndViewModel.factory(gameId, application.gameRepository, application.playerRepository)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = TurquoisePrimary)
            }
            return@Surface
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(Modifier.height(32.dp)) }

            // Trophy / winner announcement
            item {
                WinnerBanner(
                    winnerName = uiState.winner?.name ?: "—",
                    isCompleted = uiState.game?.endReason == EndReason.COMPLETED,
                    isTiebreaker = uiState.isTiebreaker
                )
            }

            // Tiebreaker note
            if (uiState.isTiebreaker) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Tiebreaker applied — winner determined by turn order (first selected player wins).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Final standings header
            item {
                Text(
                    "Final Standings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            itemsIndexed(uiState.standings) { _, standing ->
                StandingRow(standing = standing)
            }

            // Done button
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Done", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun WinnerBanner(winnerName: String, isCompleted: Boolean, isTiebreaker: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "trophy")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "trophyScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = "Winner",
            tint = GoldAccent,
            modifier = Modifier
                .size(80.dp)
                .scale(scale)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (isCompleted) "Winner!" else "Game Over!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = winnerName,
            style = MaterialTheme.typography.displaySmall,
            color = GoldAccent,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.ExtraBold
        )
        if (isCompleted) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "reached 200 points!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StandingRow(standing: PlayerStanding) {
    val placementColors = listOf(GoldAccent, Color(0xFFB0BEC5), Color(0xFFCD7F32))
    val placementColor = placementColors.getOrElse(standing.placement - 1) {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (standing.isWinner) Modifier.border(
                    2.dp,
                    GoldAccent,
                    RoundedCornerShape(12.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Placement badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = placementColor.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
                    .border(1.dp, placementColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${standing.placement}",
                    style = MaterialTheme.typography.labelMedium,
                    color = placementColor,
                    fontWeight = FontWeight.Bold
                )
            }

            // Name + bonus indicator
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = standing.player.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (standing.isWinner) GoldAccent
                                else MaterialTheme.colorScheme.onSurface
                    )
                    if (standing.hadFlip7Bonus) {
                        Spacer(Modifier.size(6.dp))
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Had Flip 7",
                            tint = BonusGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (standing.isWinner) {
                    Text("Winner", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                }
            }

            // Final score
            Text(
                text = "${standing.finalScore} pts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (standing.isWinner) GoldAccent else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
