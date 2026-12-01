package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.AiDifficulty
import com.example.curriculum.MindMapTopic
import com.example.data.AiCoachProvider
import com.example.data.LessonStatus
import com.example.ui.components.AcademyCard
import com.example.ui.components.AiProviderToggle
import com.example.ui.components.BoardThemePickerDialog
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.WarmGrey
import com.example.ui.viewmodel.AcademyUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    uiState: AcademyUiState,
    onSelectBoardTheme: (ChessBoardTheme) -> Unit,
    onSelectAiProvider: (AiCoachProvider) -> Unit,
    onSelectDailyTarget: (Int) -> Unit,
    onStartRecommended: (MindMapTopic) -> Unit,
    onSignOut: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onOpenKeySettings: () -> Unit = {}
) {
    val profile = uiState.profile
    var showThemeDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        BoardThemePickerDialog(
            currentTheme = uiState.boardTheme,
            onSelectTheme = onSelectBoardTheme,
            onDismiss = { showThemeDialog = false }
        )
    }

    val puzzleSuccessPct = if (profile.puzzlesAttempted > 0) {
        ((profile.puzzlesSolved * 100f) / profile.puzzlesAttempted).toInt()
    } else 0
    val checkmatePct = if (profile.checkmatesAttempted > 0) {
        ((profile.checkmatesSolved * 100f) / profile.checkmatesAttempted).toInt()
    } else 0
    val completedTopics = uiState.lessonProgress.values.count { it.resolvedStatus() == LessonStatus.COMPLETED }
    val aiTier = AiDifficulty.fromTier(profile.aiDifficultyTier.toInt())

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("progress_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("PERSONAL PROGRESS TRACKER", style = MaterialTheme.typography.labelMedium, color = MetallicGold)
            Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = IvoryText)
            Text("Academy Rank: ${profile.chessLevel}", style = MaterialTheme.typography.bodyMedium, color = ChampagneGold)
        }

        // Core Stats Grid
        item {
            AcademyCard(accentBorder = true) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatColumn("Games W/L/D", "${profile.wins}/${profile.losses}/${profile.draws}")
                    StatColumn("AI Tier Reached", "${aiTier.tier}. ${aiTier.estimatedElo}")
                    StatColumn("Puzzle Rating*", "${profile.puzzleRating}")
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatColumn("Puzzle Success", "$puzzleSuccessPct%")
                    StatColumn("Checkmates", "$checkmatePct%")
                    StatColumn("Topics Verified", "$completedTopics/${uiState.allTopics.size}")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "*Academy Puzzle Rating reflects in-app tactical drills only and is not an official FIDE rating.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
            }
        }

        // Native Compose Canvas Trend Chart
        item {
            AcademyCard {
                Text("RECENT TACTICAL ACCURACY TREND", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Spacer(Modifier.height(10.dp))
                val points = remember(uiState.puzzleAttempts) {
                    val recent = uiState.puzzleAttempts.take(12).reversed()
                    if (recent.isEmpty()) listOf(0.55f, 0.65f, 0.72f, 0.80f)
                    else {
                        var running = 0.5f
                        recent.map { attempt ->
                            running = (running * 0.7f) + (if (attempt.solved) 0.3f else 0f)
                            running.coerceIn(0.1f, 1f)
                        }
                    }
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(96.dp)) {
                    val w = size.width
                    val h = size.height
                    // Baseline grid
                    drawLine(HairlineBorder, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
                    drawLine(HairlineBorder, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)
                    if (points.size >= 2) {
                        val path = Path()
                        points.forEachIndexed { idx, v ->
                            val x = (idx.toFloat() / (points.size - 1)) * w
                            val y = h - (v * (h * 0.85f)) - h * 0.05f
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color = MetallicGold, style = Stroke(width = 4f, cap = StrokeCap.Round))
                        points.forEachIndexed { idx, v ->
                            val x = (idx.toFloat() / (points.size - 1)) * w
                            val y = h - (v * (h * 0.85f)) - h * 0.05f
                            drawCircle(ChampagneGold, radius = 6f, center = Offset(x, y))
                        }
                    }
                }
                Text(
                    text = if (uiState.puzzleAttempts.isEmpty()) "Baseline curve shown — solve puzzles to plot live attempts." else "Last ${uiState.puzzleAttempts.take(12).size} recorded puzzle attempts",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
            }
        }

        // Strengths, Weaknesses & Next Recommendation
        item {
            AcademyCard {
                Text("MASTERED THEMES", style = MaterialTheme.typography.labelSmall, color = EvalBest)
                Spacer(Modifier.height(6.dp))
                if (profile.masteredTacticalThemes.isEmpty()) {
                    Text("Solve tactical puzzles without hints to earn theme mastery.", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        profile.masteredTacticalThemes.forEach { t ->
                            ThemeBadge(t, EvalBest)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("WEAKEST AREAS TO TRAIN", style = MaterialTheme.typography.labelSmall, color = EvalInaccuracy)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    profile.weakTacticalThemes.forEach { t ->
                        ThemeBadge(t, EvalInaccuracy)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("COMMON MISTAKES LOG", style = MaterialTheme.typography.labelSmall, color = EvalBlunder)
                profile.commonMistakes.forEach { m ->
                    Text("• $m", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                }
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = "Train Recommended: ${uiState.recommendedNextTopic.title}",
                    onClick = { onStartRecommended(uiState.recommendedNextTopic) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Academy Settings & Google Account
        item {
            AcademyCard {
                Text("ACADEMY SETTINGS", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                Spacer(Modifier.height(10.dp))
                Text("Chessboard Theme: ${uiState.boardTheme.displayName}", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                GoldOutlinedButton(
                    text = "Customize Chessboard Theme",
                    onClick = { showThemeDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "settings_board_theme_button"
                )
                Spacer(Modifier.height(12.dp))
                Text("AI Coach Engine", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                Spacer(Modifier.height(6.dp))
                AiProviderToggle(
                    selected = uiState.aiProvider,
                    groqConfigured = uiState.groqConfigured,
                    geminiConfigured = uiState.geminiConfigured,
                    onSelect = onSelectAiProvider,
                    onOpenKeySettings = onOpenKeySettings
                )
                Spacer(Modifier.height(8.dp))
                GoldOutlinedButton(
                    text = "Configure AI API Keys (Groq / Gemini)",
                    onClick = onOpenKeySettings,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "settings_ai_keys_button"
                )
                Spacer(Modifier.height(12.dp))
                Text("Daily Target (Minutes)", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 20, 30, 45).forEach { mins ->
                        FilterChip(
                            selected = profile.dailyTargetMinutes == mins.toLong(),
                            onClick = { onSelectDailyTarget(mins) },
                            label = { Text("${mins}m") }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (onSignOut != null) {
                    GoldOutlinedButton(
                        text = "Sign Out of Google Account",
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "sign_out_button"
                    )
                } else {
                    Text(
                        text = "On-device persistence active. Build from AI Studio or add GOOGLE_SERVICES_JSON to enable Google Sign-In & Cloud Sync.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmGrey
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        Text(value, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ThemeBadge(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = DeepGoldContainer.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}
