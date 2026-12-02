package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LessonStatus
import com.example.ui.components.AcademyCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.WarmGrey
import com.example.ui.viewmodel.AcademyUiState

enum class AcademySubModule {
    HUB, MIND_MAP, OPENINGS, CHECKMATE, TACTICS, ENDGAME, ROADMAP, LIBRARY
}

@Composable
fun AcademyHubScreen(
    uiState: AcademyUiState,
    onSelectModule: (AcademySubModule) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedTopics = uiState.lessonProgress.values.count { it.resolvedStatus() == LessonStatus.COMPLETED }
    val totalTopics = uiState.allTopics.size

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideTablet = maxWidth >= 880.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("academy_hub_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()) {
                    Text("CHESS MASTERY ACADEMY", style = MaterialTheme.typography.labelMedium, color = MetallicGold)
                    Text("Training Curriculum", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                    Text(
                        "$completedTopics of $totalTopics core mastery topics verified",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmGrey
                    )
                }
            }

            item {
                AcademyModuleCard(
                    title = "Interactive Chess Mind Map",
                    subtitle = "Explore all 8 Chess Mastery branches from Openings to Game Analysis",
                    badge = "CHESS MASTERY ROADMAP",
                    icon = Icons.Filled.AccountTree,
                    accent = true,
                    onClick = { onSelectModule(AcademySubModule.MIND_MAP) },
                    modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth(),
                    tag = "hub_mind_map"
                )
            }

            if (isWideTablet) {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                    ) {
                        AcademyModuleCard(
                            title = "Opening Explorer",
                            subtitle = "16 White & Black systems, plans, traps & quizzes",
                            badge = "16 REPERTOIRES",
                            icon = Icons.Filled.Explore,
                            onClick = { onSelectModule(AcademySubModule.OPENINGS) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_openings"
                        )
                        AcademyModuleCard(
                            title = "Tactical Trainer",
                            subtitle = "Puzzle Rush, Sandbox & special tactics across 13 themes",
                            badge = "${uiState.profile.puzzlesSolved} SOLVED",
                            icon = Icons.Filled.Bolt,
                            onClick = { onSelectModule(AcademySubModule.TACTICS) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_tactics"
                        )
                        AcademyModuleCard(
                            title = "Checkmate Academy",
                            subtitle = "12 classic patterns, forced mates & defense drills",
                            badge = "${uiState.profile.checkmatesSolved} MATES",
                            icon = Icons.Filled.MilitaryTech,
                            onClick = { onSelectModule(AcademySubModule.CHECKMATE) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_checkmate"
                        )
                    }
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                    ) {
                        AcademyModuleCard(
                            title = "Endgame Mastery",
                            subtitle = "Opposition, Lucena, Philidor & minor-piece drills",
                            badge = "${uiState.profile.endgamesCompleted} DRILLS",
                            icon = Icons.Filled.Flag,
                            onClick = { onSelectModule(AcademySubModule.ENDGAME) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_endgame"
                        )
                        AcademyModuleCard(
                            title = "10-Phase Roadmap",
                            subtitle = "Structured progression unlocked by real exercises",
                            badge = "PHASES 1–10",
                            icon = Icons.Filled.Route,
                            onClick = { onSelectModule(AcademySubModule.ROADMAP) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_roadmap"
                        )
                        AcademyModuleCard(
                            title = "Knowledge Library",
                            subtitle = "Searchable concepts with live interactive drills",
                            badge = "CONCEPTS",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            onClick = { onSelectModule(AcademySubModule.LIBRARY) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_library"
                        )
                    }
                }
            } else {
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                    ) {
                        AcademyModuleCard(
                            title = "Opening Explorer",
                            subtitle = "16 White & Black systems, plans, traps & quizzes",
                            badge = "16 REPERTOIRES",
                            icon = Icons.Filled.Explore,
                            onClick = { onSelectModule(AcademySubModule.OPENINGS) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_openings"
                        )
                        AcademyModuleCard(
                            title = "Tactical Trainer",
                            subtitle = "Puzzle Rush, Sandbox & special tactics across 13 themes",
                            badge = "${uiState.profile.puzzlesSolved} SOLVED",
                            icon = Icons.Filled.Bolt,
                            onClick = { onSelectModule(AcademySubModule.TACTICS) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_tactics"
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                    ) {
                        AcademyModuleCard(
                            title = "Checkmate Academy",
                            subtitle = "12 classic patterns, forced mates & defense drills",
                            badge = "${uiState.profile.checkmatesSolved} MATES",
                            icon = Icons.Filled.MilitaryTech,
                            onClick = { onSelectModule(AcademySubModule.CHECKMATE) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_checkmate"
                        )
                        AcademyModuleCard(
                            title = "Endgame Mastery",
                            subtitle = "Opposition, Lucena, Philidor & minor-piece drills",
                            badge = "${uiState.profile.endgamesCompleted} DRILLS",
                            icon = Icons.Filled.Flag,
                            onClick = { onSelectModule(AcademySubModule.ENDGAME) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_endgame"
                        )
                    }
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.widthIn(max = 1040.dp).fillMaxWidth()
                    ) {
                        AcademyModuleCard(
                            title = "10-Phase Roadmap",
                            subtitle = "Structured progression unlocked by real exercises",
                            badge = "PHASES 1–10",
                            icon = Icons.Filled.Route,
                            onClick = { onSelectModule(AcademySubModule.ROADMAP) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_roadmap"
                        )
                        AcademyModuleCard(
                            title = "Knowledge Library",
                            subtitle = "Searchable concepts with live interactive drills",
                            badge = "CONCEPTS",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            onClick = { onSelectModule(AcademySubModule.LIBRARY) },
                            modifier = Modifier.weight(1f),
                            tag = "hub_library"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyModuleCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    tag: String
) {
    AcademyCard(
        accentBorder = accent,
        onClick = onClick,
        modifier = modifier.testTag(tag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, tint = MetallicGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(badge, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
        }
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WarmGrey)
    }
}
