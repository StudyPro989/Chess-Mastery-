package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.MoveClassification
import com.example.data.AiCoachProvider
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSlate
import com.example.ui.theme.ChessBoardTheme
import com.example.ui.theme.ColorTokens
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.ElevatedGraphite
import com.example.ui.theme.EvalBest
import com.example.ui.theme.EvalBlunder
import com.example.ui.theme.EvalExcellent
import com.example.ui.theme.EvalGood
import com.example.ui.theme.EvalInaccuracy
import com.example.ui.theme.EvalMissed
import com.example.ui.theme.EvalMistake
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGraphite
import com.example.ui.theme.WarmGrey

@Composable
fun AcademyCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (accentBorder) ColorTokens.SubtleGoldBorder else HairlineBorder
    val containerColor = if (accentBorder) ElevatedGraphite else CharcoalSlate
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = if (accentBorder) 4.dp else 2.dp),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = if (accentBorder) 4.dp else 1.dp),
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .let { if (testTag.isNotBlank()) it.testTag(testTag) else it },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MetallicGold,
            contentColor = ObsidianBlack,
            disabledContainerColor = SoftGraphite,
            disabledContentColor = WarmGrey
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = ""
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .let { if (testTag.isNotBlank()) it.testTag(testTag) else it },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = if (enabled) 0.65f else 0.25f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EvalBar(
    scoreCpWhite: Int,
    mateInMoves: Int? = null,
    modifier: Modifier = Modifier
) {
    val whiteFraction = remember(scoreCpWhite, mateInMoves) {
        when {
            mateInMoves != null && mateInMoves > 0 -> 0.96f
            mateInMoves != null && mateInMoves < 0 -> 0.04f
            else -> ((scoreCpWhite.coerceIn(-1000, 1000) + 1000f) / 2000f).coerceIn(0.05f, 0.95f)
        }
    }
    val label = remember(scoreCpWhite, mateInMoves) {
        when {
            mateInMoves != null && mateInMoves > 0 -> "+M$mateInMoves"
            mateInMoves != null && mateInMoves < 0 -> "-M${-mateInMoves}"
            else -> {
                val pawns = scoreCpWhite / 100.0
                if (pawns >= 0) "+%.1f".format(pawns) else "%.1f".format(pawns)
            }
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(RoundedCornerShape(11.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(11.dp))
            .background(Color(0xFF1A1D24)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(whiteFraction)
                .fillMaxSize()
                .background(IvoryText)
        )
        if (1f - whiteFraction > 0.001f) {
            Box(
                modifier = Modifier
                    .weight(1f - whiteFraction)
                    .fillMaxSize()
                    .background(Color(0xFF151820))
            )
        }
    }
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Engine Eval (White POV)", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MetallicGold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiProviderToggle(
    selected: AiCoachProvider,
    groqConfigured: Boolean,
    onSelect: (AiCoachProvider) -> Unit,
    modifier: Modifier = Modifier,
    geminiConfigured: Boolean = true,
    onOpenKeySettings: (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AiCoachProvider.entries.forEach { provider ->
                val isSelected = selected == provider
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(provider) },
                    modifier = Modifier.testTag("ai_provider_${provider.name.lowercase()}"),
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (provider == AiCoachProvider.GEMINI) Icons.Filled.AutoAwesome else Icons.Filled.Bolt,
                                contentDescription = provider.displayName,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(provider.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepGoldContainer,
                        selectedLabelColor = ChampagneGold,
                        selectedLeadingIconColor = MetallicGold,
                        containerColor = ElevatedGraphite,
                        labelColor = WarmGrey
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = HairlineBorder,
                        selectedBorderColor = MetallicGold
                    )
                )
            }
            if (onOpenKeySettings != null) {
                FilterChip(
                    selected = false,
                    onClick = onOpenKeySettings,
                    modifier = Modifier.testTag("open_ai_keys_chip"),
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = "Configure AI Keys",
                                tint = MetallicGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("AI Keys", color = ChampagneGold, maxLines = 1)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedGraphite,
                        labelColor = ChampagneGold
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = MetallicGold.copy(alpha = 0.45f)
                    )
                )
            }
        }
        val missingWarning = when {
            selected == AiCoachProvider.GROQ && !groqConfigured ->
                "Groq key not set yet. Tap AI Keys to paste your Groq API key or switch to Gemini."
            selected == AiCoachProvider.GEMINI && !geminiConfigured ->
                "Gemini requires Firebase or a personal Gemini API key on standalone APKs. Tap AI Keys to configure."
            else -> null
        }
        if (missingWarning != null) {
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = missingWarning,
                    style = MaterialTheme.typography.bodySmall,
                    color = EvalInaccuracy,
                    modifier = Modifier.weight(1f)
                )
                if (onOpenKeySettings != null) {
                    TextButton(onClick = onOpenKeySettings) {
                        Text("Set Keys", color = MetallicGold)
                    }
                }
            }
        }
    }
}

@Composable
fun AiKeysConfigDialog(
    initialGroqKey: String,
    initialGeminiKey: String,
    firebaseConfigured: Boolean,
    onSave: (groqKey: String, geminiKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var groqInput by remember(initialGroqKey) { mutableStateOf(initialGroqKey) }
    var geminiInput by remember(initialGeminiKey) { mutableStateOf(initialGeminiKey) }
    var showGroq by remember { mutableStateOf(false) }
    var showGemini by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("ai_keys_dialog"),
        containerColor = CharcoalSlate,
        title = {
            Text("AI Coach API Keys", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (firebaseConfigured) {
                        "Firebase Gemini is enabled. You can also enter a Groq key or a personal Gemini key (stored privately on this device) as a backup."
                    } else {
                        "Standalone APK mode detected: paste your Groq API key and/or Gemini API key below to enable live AI coaching on your device."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )

                OutlinedTextField(
                    value = groqInput,
                    onValueChange = { groqInput = it },
                    label = { Text("Groq API Key (gsk_...)") },
                    singleLine = true,
                    visualTransformation = if (showGroq) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        androidx.compose.material3.IconButton(onClick = { showGroq = !showGroq }) {
                            Icon(
                                imageVector = if (showGroq) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showGroq) "Hide Groq key" else "Show Groq key",
                                tint = WarmGrey
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("groq_key_input")
                )

                OutlinedTextField(
                    value = geminiInput,
                    onValueChange = { geminiInput = it },
                    label = { Text("Gemini API Key (AIza... optional if Firebase active)") },
                    singleLine = true,
                    visualTransformation = if (showGemini) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        androidx.compose.material3.IconButton(onClick = { showGemini = !showGemini }) {
                            Icon(
                                imageVector = if (showGemini) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showGemini) "Hide Gemini key" else "Show Gemini key",
                                tint = WarmGrey
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("gemini_key_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(groqInput.trim(), geminiInput.trim())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("save_ai_keys_button")
            ) {
                Text("Save Keys", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = WarmGrey)
            }
        }
    )
}

fun classificationColor(classification: MoveClassification): Color = when (classification) {
    MoveClassification.BEST -> EvalBest
    MoveClassification.EXCELLENT -> EvalExcellent
    MoveClassification.GOOD -> EvalGood
    MoveClassification.INACCURACY -> EvalInaccuracy
    MoveClassification.MISTAKE -> EvalMistake
    MoveClassification.BLUNDER -> EvalBlunder
    MoveClassification.MISSED_OPPORTUNITY -> EvalMissed
}

@Composable
fun BoardThemePickerDialog(
    currentTheme: ChessBoardTheme,
    onSelectTheme: (ChessBoardTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSlate,
        title = {
            Text("Board Theme", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ChessBoardTheme.entries.forEach { theme ->
                    val selected = theme == currentTheme
                    Surface(
                        onClick = {
                            onSelectTheme(theme)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) DeepGoldContainer else ElevatedGraphite,
                        border = BorderStroke(1.dp, if (selected) MetallicGold else HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_option_${theme.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Canvas(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp))) {
                                val half = size.minDimension / 2f
                                drawRect(theme.lightSquare, Offset.Zero, Size(half, half))
                                drawRect(theme.darkSquare, Offset(half, 0f), Size(half, half))
                                drawRect(theme.darkSquare, Offset(0f, half), Size(half, half))
                                drawRect(theme.lightSquare, Offset(half, half), Size(half, half))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = theme.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) ChampagneGold else IvoryText,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected theme", tint = MetallicGold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ChampagneGold)
            }
        }
    )
}

@Composable
fun PgnFenDialog(
    currentFen: String,
    currentPgn: String,
    onImportFen: (String) -> Unit,
    onImportPgn: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var inputText by remember { mutableStateOf(currentFen) }
    var mode by remember { mutableStateOf("FEN") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSlate,
        title = {
            Text("Import or Share Game (PGN / FEN)", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "FEN saves a single board position; PGN saves all game moves. Paste either below or tap Copy to share.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("FEN", "PGN").forEach { tab ->
                        val selected = mode == tab
                        FilterChip(
                            selected = selected,
                            onClick = {
                                mode = tab
                                inputText = if (tab == "FEN") currentFen else currentPgn
                            },
                            label = { Text(tab) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepGoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Paste or copy $mode") },
                    minLines = if (mode == "PGN") 5 else 2,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MetallicGold,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("pgn_fen_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { clipboard.setText(AnnotatedString(inputText)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    Button(
                        onClick = {
                            if (mode == "FEN") onImportFen(inputText) else onImportPgn(inputText)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = ObsidianBlack),
                        modifier = Modifier.weight(1f).testTag("load_pgn_fen_button")
                    ) {
                        Text("Load $mode")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = WarmGrey)
            }
        }
    )
}

@Composable
fun AuthScreen(
    isSigningIn: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, Color(0xFF13151B), ObsidianBlack)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(DeepGoldContainer)
                    .border(1.5.dp, MetallicGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_chess_emblem),
                    contentDescription = "Chess Mastery Academy emblem",
                    modifier = Modifier.size(68.dp).clip(CircleShape)
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "CHESS MASTERY ACADEMY",
                style = MaterialTheme.typography.labelMedium,
                color = MetallicGold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Learn How to Think, Not Just What Move to Play",
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Sign in with Google to sync your mastery roadmap, puzzle rating, completed lessons, and post-game AI coaching across devices.",
                style = MaterialTheme.typography.bodyMedium,
                color = WarmGrey,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))

            AcademyCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MetallicGold)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Structured 10-Phase Curriculum", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                        Text("16 Openings, 7-Step Thinking Coach, Tactics, Endgames & Full Game Analysis", style = MaterialTheme.typography.bodySmall, color = WarmGrey)
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = EvalBlunder.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, EvalBlunder.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ErrorOutline, contentDescription = "Sign-in error", tint = EvalBlunder)
                        Spacer(Modifier.width(10.dp))
                        Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onGoogleSignIn,
                enabled = !isSigningIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MetallicGold,
                    contentColor = ObsidianBlack
                )
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = ObsidianBlack
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Connecting to Academy...", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                } else {
                    Text("Continue with Google", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
