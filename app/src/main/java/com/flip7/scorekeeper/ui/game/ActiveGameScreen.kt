package com.flip7.scorekeeper.ui.game

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flip7.scorekeeper.Flip7Application
import com.flip7.scorekeeper.ui.theme.BonusGold
import com.flip7.scorekeeper.ui.theme.GoldAccent
import com.flip7.scorekeeper.ui.theme.TurquoisePrimary

private const val WIN_SCORE = 200

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveGameScreen(
    gameId: Long,
    onGameEnd: (Long) -> Unit,
    application: Flip7Application,
    viewModel: ActiveGameViewModel = viewModel(
        key = "active_game_$gameId",
        factory = ActiveGameViewModel.factory(gameId, application.gameRepository, application.playerRepository)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.completedGameId) {
        uiState.completedGameId?.let { id ->
            viewModel.onNavigatedToGameEnd()
            onGameEnd(id)
        }
    }

    if (uiState.showEndGameDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissEndGameDialog,
            title = { Text("End Game?") },
            text = {
                Text("The player with the most points will be declared the winner. Ties are broken by turn order.")
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmEndGameEarly,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) { Text("End Game") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissEndGameDialog) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Round ${uiState.roundNumber}", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(
                        onClick = viewModel::undoLastRound,
                        enabled = uiState.canUndo
                    ) {
                        Icon(
                            Icons.Filled.Undo,
                            contentDescription = "Undo Last Round",
                            tint = if (uiState.canUndo) MaterialTheme.colorScheme.primary
                                   else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val focusRequesters = remember(uiState.playerStates.size) {
            List(uiState.playerStates.size) { FocusRequester() }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Scoreboard section
            item {
                Text(
                    "Scoreboard",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(uiState.sortedPlayerStates, key = { "score_${it.playerId}" }) { ps ->
                val isLeader = uiState.sortedPlayerStates.firstOrNull()?.playerId == ps.playerId
                ScoreboardRow(ps = ps, isLeader = isLeader)
            }

            // Divider
            item {
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Text(
                    "Round ${uiState.roundNumber} Entry",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Round entry per player
            itemsIndexed(uiState.playerStates, key = { _, ps -> "entry_${ps.playerId}" }) { index, ps ->
                RoundEntryRow(
                    ps = ps,
                    onInputChange = { viewModel.onRoundInputChange(ps.playerId, it) },
                    onFlip7Toggle = { viewModel.onFlip7BonusToggle(ps.playerId) },
                    focusRequester = focusRequesters[index],
                    nextFocusRequester = focusRequesters.getOrNull(index + 1)
                )
            }

            // Submit & End Game
            item {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = viewModel::submitRound,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Submit Round", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = viewModel::showEndGameDialog,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.tertiary
                    )
                ) {
                    Text("End Game Early")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ScoreboardRow(ps: PlayerRoundState, isLeader: Boolean) {
    val progress = (ps.currentScore.toFloat() / WIN_SCORE).coerceIn(0f, 1f)
    val leaderBg by animateColorAsState(
        targetValue = if (isLeader) GoldAccent.copy(alpha = 0.15f) else Color.Transparent,
        animationSpec = tween(300),
        label = "leaderBg"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isLeader) Modifier.border(
                    width = 1.5.dp,
                    color = GoldAccent,
                    shape = RoundedCornerShape(12.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = leaderBg.let {
            if (isLeader) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
            else MaterialTheme.colorScheme.surfaceVariant
        })
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLeader) {
                Icon(
                    Icons.Filled.EmojiEvents,
                    contentDescription = "Leader",
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ps.playerName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isLeader) GoldAccent else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = if (isLeader) GoldAccent else TurquoisePrimary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "${ps.currentScore}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isLeader) GoldAccent else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/$WIN_SCORE",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RoundEntryRow(
    ps: PlayerRoundState,
    onInputChange: (String) -> Unit,
    onFlip7Toggle: () -> Unit,
    focusRequester: FocusRequester,
    nextFocusRequester: FocusRequester?
) {
    val bonusBg by animateColorAsState(
        targetValue = if (ps.isFlip7Bonus) BonusGold.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(300),
        label = "bonusBg"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (ps.isFlip7Bonus) Modifier.border(
                    2.dp,
                    BonusGold,
                    RoundedCornerShape(12.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (ps.isFlip7Bonus)
                MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bonusBg, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Player name
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (ps.isFlip7Bonus) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = BonusGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = ps.playerName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (ps.isFlip7Bonus) BonusGold
                                    else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Total: ${ps.currentScore}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Points input
                OutlinedTextField(
                    value = ps.roundInput,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .width(80.dp)
                        .focusRequester(focusRequester),
                    label = { Text("Pts", style = MaterialTheme.typography.labelSmall) },
                    isError = ps.inputError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = if (nextFocusRequester != null) ImeAction.Next else ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { nextFocusRequester?.requestFocus() }
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                // Flip7 bonus checkbox
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Flip 7",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ps.isFlip7Bonus) BonusGold
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Checkbox(
                        checked = ps.isFlip7Bonus,
                        onCheckedChange = { onFlip7Toggle() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BonusGold,
                            checkmarkColor = Color.Black
                        )
                    )
                }
            }
        }
    }
}
