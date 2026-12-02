package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Calendar
import com.example.curriculum.MindMapTopic
import com.example.data.SavedGame
import com.example.ui.components.AcademyCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.SoftGraphite
import com.example.ui.theme.WarmGrey
import com.example.ui.viewmodel.AcademyUiState
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    uiState: AcademyUiState,
    onContinueLearning: (MindMapTopic) -> Unit,
    onOpenMindMap: () -> Unit,
    onOpenThinkCoach: () -> Unit,
    onOpenPlayGame: () -> Unit,
    onOpenDailyPuzzle: () -> Unit,
    onAnalyzeSavedGame: (SavedGame) -> Unit,
    modifier: Modifier = Modifier,
    onRetrySync: (() -> Unit)? = null
) {
    val profile = uiState.profile
    val recommended = uiState.recommendedNextTopic
    val (improvedSummary, attentionSummary) = uiState.dailyImprovementSummary
    val targetFraction = if (profile.dailyTargetMinutes > 0) {
        (profile.todayMinutes.toFloat() / profile.dailyTargetMinutes.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val remainingMinutes = (profile.dailyTargetMinutes - profile.todayMinutes).coerceAtLeast(0L)
    var showQuickStartTip by rememberSaveable { mutableStateOf(true) }
    val greetingPrefix = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Welcome back"
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("dashboard_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                    Text(
                        text = "$greetingPrefix, ${profile.displayName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MetallicGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chess Mastery Academy",
                                style = MaterialTheme.typography.headlineMedium,
                                color = IvoryText
                            )
                            Text(
                                text = "${profile.chessLevel} • Ready for a few smart moves?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChampagneGold
                            )
                        }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DeepGoldContainer,
                                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = "AI Coach",
                                        tint = MetallicGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = uiState.aiProvider.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = EvalBlunder.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, EvalBlunder.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth().testTag("cloud_sync_error_banner")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = "Cloud sync error", tint = EvalBlunder)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Cloud Sync Warning: ${uiState.errorMessage}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IvoryText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (onRetrySync != null) {
                                GoldOutlinedButton(
                                    text = "Retry Cloud Sync",
                                    onClick = onRetrySync,
                                    testTag = "retry_cloud_sync_button"
                                )
                            }
                        }
                    }
                }
            }

            // Friendly Getting Started Guide for quick orientation
            item {
                AnimatedVisibility(visible = showQuickStartTip) {
                    AcademyCard(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = "Quick start tip",
                                    tint = MetallicGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "How to grow fastest here",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampagneGold
                                )
                            }
                            IconButton(
                                onClick = { showQuickStartTip = false },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Dismiss tip",
                                    tint = WarmGrey,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "Explore topics visually in the Mind Map, practice your 7-step thinking routine in Coach, and review your matches in Play.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGrey
                        )
                    }
                }
            }

            // Recommended Next Lesson + Continue Learning Hero Card
            item {
                AcademyCard(
                    accentBorder = true,
                    modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()
                ) {
                    Text("SUGGESTED NEXT STEP", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                    Spacer(Modifier.height(6.dp))
                    Text(recommended.title, style = MaterialTheme.typography.headlineSmall, color = IvoryText)
                    Spacer(Modifier.height(4.dp))
                    Text(recommended.summary, style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldPrimaryButton(
                            text = "Continue Learning",
                            onClick = { onContinueLearning(recommended) },
                            modifier = Modifier.weight(1f),
                            testTag = "continue_learning_button"
                        )
                        GoldOutlinedButton(
                            text = "Mind Map",
                            onClick = onOpenMindMap,
                            testTag = "dashboard_mind_map_button"
                        )
                    }
                }
            }

            // Daily Target, Learning Streak, Total Training Time
            item {
                AcademyCard(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Training Target", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(
                            "${profile.todayMinutes} / ${profile.dailyTargetMinutes} min",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (remainingMinutes == 0L) {
                            "Daily goal reached — great consistency today!"
                        } else {
                            "$remainingMinutes min left to hit today's goal — every puzzle counts."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (remainingMinutes == 0L) EvalBest else WarmGrey
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { targetFraction },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = MetallicGold,
                        trackColor = SoftGraphite
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadge(
                            icon = Icons.Filled.LocalFireDepartment,
                            label = "Streak",
                            value = "${profile.learningStreakDays}d",
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            icon = Icons.Filled.Schedule,
                            label = "Total Time",
                            value = "${profile.totalTrainingMinutes}m",
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            icon = Icons.Filled.EmojiEvents,
                            label = "Puzzle Rating*",
                            value = "${profile.puzzleRating}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "*Your in-app tactical progress score (separate from official FIDE Elo).",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmGrey
                    )
                }
            }

            // Opening Prep + Endgame Progress
            item {
                Row(
                    modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AcademyCard(modifier = Modifier.weight(1f)) {
                        Text("OPENING PREP", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${(uiState.openingCompletionRatio * 100).roundToInt()}%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { uiState.openingCompletionRatio },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = MetallicGold,
                            trackColor = SoftGraphite
                        )
                    }
                    AcademyCard(modifier = Modifier.weight(1f)) {
                        Text("ENDGAME MASTERY", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${(uiState.endgameCompletionRatio * 100).roundToInt()}%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { uiState.endgameCompletionRatio },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = EvalBest,
                            trackColor = SoftGraphite
                        )
                    }
                }
            }

            // Quick Access Training Hub
            item {
                Column(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                    Text("Jump Straight Into Training", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Spacer(Modifier.height(8.dp))
                    if (isWide) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            QuickActionTile("Mind Map", "Visual roadmap", Icons.Filled.AccountTree, onOpenMindMap, Modifier.weight(1f), "quick_mind_map")
                            QuickActionTile("Think Coach", "7-step guide", Icons.Filled.Psychology, onOpenThinkCoach, Modifier.weight(1f), "quick_think_coach")
                            QuickActionTile("Play & Games", "360, 3-Check & AI", Icons.Filled.SportsEsports, onOpenPlayGame, Modifier.weight(1f), "quick_play_game")
                            QuickActionTile("Daily Puzzle", "Spot tactics", Icons.Filled.Bolt, onOpenDailyPuzzle, Modifier.weight(1f), "quick_daily_puzzle")
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                QuickActionTile("Mind Map", "Visual roadmap", Icons.Filled.AccountTree, onOpenMindMap, Modifier.weight(1f), "quick_mind_map")
                                QuickActionTile("Think Coach", "7-step guide", Icons.Filled.Psychology, onOpenThinkCoach, Modifier.weight(1f), "quick_think_coach")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                QuickActionTile("Play & Games", "360, 3-Check & AI", Icons.Filled.SportsEsports, onOpenPlayGame, Modifier.weight(1f), "quick_play_game")
                                QuickActionTile("Daily Puzzle", "Spot tactics", Icons.Filled.Bolt, onOpenDailyPuzzle, Modifier.weight(1f), "quick_daily_puzzle")
                            }
                        }
                    }
                }
            }

            // Daily Improvement Summary
            item {
                AcademyCard(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = "Daily summary", tint = MetallicGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Daily Improvement Summary", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("WHAT IMPROVED", style = MaterialTheme.typography.labelSmall, color = EvalBest)
                    Spacer(Modifier.height(2.dp))
                    Text(improvedSummary, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                    Spacer(Modifier.height(10.dp))
                    Text("NEEDS ATTENTION", style = MaterialTheme.typography.labelSmall, color = EvalInaccuracy)
                    Spacer(Modifier.height(2.dp))
                    Text(attentionSummary, style = MaterialTheme.typography.bodyMedium, color = WarmGrey)
                }
            }

            // Recent Games
            item {
                AcademyCard(modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Games", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text("${uiState.savedGames.size} saved", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                    }
                    Spacer(Modifier.height(10.dp))
                    if (uiState.savedGames.isEmpty()) {
                        Text(
                            text = "No completed games analyzed yet. Play a practice game vs Academy AI or import a PGN to build your review log.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmGrey
                        )
                        Spacer(Modifier.height(10.dp))
                        GoldOutlinedButton(
                            text = "Play First Practice Game",
                            onClick = onOpenPlayGame,
                            testTag = "empty_recent_play_button"
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.savedGames.take(4).forEach { game ->
                                Surface(
                                    onClick = { onAnalyzeSavedGame(game) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = ElevatedGraphite,
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "vs AI (${game.aiStyle}, ${game.aiElo} est.) • ${game.result}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = IvoryText
                                            )
                                            Text(
                                                text = game.analysisSummary.ifBlank { game.terminationReason },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WarmGrey,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "${game.accuracyPercent}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MetallicGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ElevatedGraphite,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = label, tint = MetallicGold, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = WarmGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = IvoryText, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    AcademyCard(
        onClick = onClick,
        modifier = modifier.testTag(tag)
    ) {
        Icon(icon, contentDescription = title, tint = MetallicGold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = IvoryText)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
    }
}
