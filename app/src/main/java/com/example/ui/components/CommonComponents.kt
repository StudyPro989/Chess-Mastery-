package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LastPage
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.chess.MoveClassification
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.data.AiCoachProvider
import com.example.ui.theme.BoardSizePreset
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
import com.example.ui.theme.JetBrainsMonoFontFamily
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
                            Text("Keys & Models", color = ChampagneGold, maxLines = 1)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiKeysConfigDialog(
    initialGroqKey: String,
    initialGeminiKey: String,
    firebaseConfigured: Boolean,
    onSave: (groqKey: String, geminiKey: String) -> Unit,
    onDismiss: () -> Unit,
    selectedGroqModel: String = "llama-3.3-70b-versatile",
    selectedGeminiModel: String = "gemini-2.5-flash",
    loadedGroqModels: List<String> = emptyList(),
    loadedGeminiModels: List<String> = emptyList(),
    isLoadingGroqModels: Boolean = false,
    isLoadingGeminiModels: Boolean = false,
    modelLoadMessage: String? = null,
    onLoadModels: ((AiCoachProvider, String) -> Unit)? = null,
    onSelectModel: ((AiCoachProvider, String) -> Unit)? = null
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
            Text("AI Coach Keys & Models", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (firebaseConfigured) {
                        "Enter API keys or tap Load Models to fetch and choose your active Groq and Gemini models."
                    } else {
                        "Paste your Groq or Gemini API key, then tap Load Models to choose a model for live coaching."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey
                )

                if (!modelLoadMessage.isNullOrBlank()) {
                    Surface(
                        color = DeepGoldContainer,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = modelLoadMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // GROQ SECTION
                Text("GROQ KEY & MODEL", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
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

                if (onLoadModels != null) {
                    OutlinedButton(
                        onClick = { onLoadModels(AiCoachProvider.GROQ, groqInput.trim()) },
                        enabled = !isLoadingGroqModels,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("load_groq_models_button")
                    ) {
                        if (isLoadingGroqModels) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MetallicGold)
                            Spacer(Modifier.width(8.dp))
                            Text("Loading Groq Models...", color = ChampagneGold)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = "Load Groq Models", tint = MetallicGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Load Groq Models", color = ChampagneGold)
                        }
                    }
                }

                if (loadedGroqModels.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        loadedGroqModels.take(10).forEach { modelId ->
                            val selected = modelId == selectedGroqModel
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectModel?.invoke(AiCoachProvider.GROQ, modelId) },
                                label = { Text(modelId, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("groq_model_chip_$modelId"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGoldContainer,
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                }

                // GEMINI SECTION
                Spacer(Modifier.height(2.dp))
                Text("GEMINI KEY & MODEL", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                OutlinedTextField(
                    value = geminiInput,
                    onValueChange = { geminiInput = it },
                    label = { Text("Gemini API Key (AIza...)") },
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

                if (onLoadModels != null) {
                    OutlinedButton(
                        onClick = { onLoadModels(AiCoachProvider.GEMINI, geminiInput.trim()) },
                        enabled = !isLoadingGeminiModels,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("load_gemini_models_button")
                    ) {
                        if (isLoadingGeminiModels) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MetallicGold)
                            Spacer(Modifier.width(8.dp))
                            Text("Loading Gemini Models...", color = ChampagneGold)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = "Load Gemini Models", tint = MetallicGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Load Gemini Models", color = ChampagneGold)
                        }
                    }
                }

                if (loadedGeminiModels.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        loadedGeminiModels.take(10).forEach { modelId ->
                            val selected = modelId == selectedGeminiModel
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectModel?.invoke(AiCoachProvider.GEMINI, modelId) },
                                label = { Text(modelId, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("gemini_model_chip_$modelId"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGoldContainer,
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                }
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
                Text("Close", color = WarmGrey)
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
    onDismiss: () -> Unit,
    currentBoardSize: BoardSizePreset? = null,
    onSelectBoardSize: ((BoardSizePreset) -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSlate,
        title = {
            Text("Board Appearance & Size", style = MaterialTheme.typography.headlineSmall, color = IvoryText)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (currentBoardSize != null && onSelectBoardSize != null) {
                    Text("BOARD SIZE COMFORT", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoardSizePreset.entries.forEach { preset ->
                            val selected = preset == currentBoardSize
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectBoardSize(preset) },
                                label = { Text(preset.displayName, maxLines = 1) },
                                modifier = Modifier.weight(1f).testTag("board_size_${preset.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGoldContainer,
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("BOARD THEME", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                }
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
    onGoogleSignIn: () -> Unit,
    firebaseAvailable: Boolean = true,
    onLocalSignUp: ((name: String, email: String, skillLevel: String) -> Unit)? = null
) {
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("Beginner") }
    var localError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, Color(0xFF13151B), ObsidianBlack)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("auth_screen"),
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
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(DeepGoldContainer)
                    .border(1.5.dp, MetallicGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_chess_emblem),
                    contentDescription = "Chess Mastery Academy emblem",
                    modifier = Modifier.size(64.dp).clip(CircleShape)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "CHESS MASTERY ACADEMY • SIGN UP & SIGN IN",
                style = MaterialTheme.typography.labelMedium,
                color = MetallicGold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Learn How to Think, Not Just What Move to Play",
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (firebaseAvailable) {
                    "Sign up or sign in with your Google account to save your mastery roadmap, puzzle rating, completed lessons, and post-game AI coaching across devices."
                } else {
                    "Create your Chess Mastery profile to personalize your training roadmap, puzzle rating, and saved games on this device."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = WarmGrey,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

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

            val displayError = localError ?: errorMessage
            if (!displayError.isNullOrBlank()) {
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
                        Text(displayError, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            if (firebaseAvailable) {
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
                        Text("Sign Up / Continue with Google", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "New players are automatically signed up on first Google sign-in.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrey,
                    textAlign = TextAlign.Center
                )
            } else {
                AcademyCard(accentBorder = false, modifier = Modifier.fillMaxWidth()) {
                    Text("CREATE YOUR ACCOUNT", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            localError = null
                        },
                        label = { Text("Your Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("signup_name_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email (optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("signup_email_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Starting Skill Level", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Beginner", "Intermediate", "Club").forEach { level ->
                            FilterChip(
                                selected = selectedLevel == level,
                                onClick = { selectedLevel = level },
                                label = { Text(level) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGoldContainer,
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val trimmed = nameInput.trim()
                            if (trimmed.isBlank()) {
                                localError = "Please enter your name to create your Chess Mastery account."
                            } else {
                                localError = null
                                onLocalSignUp?.invoke(trimmed, emailInput.trim(), selectedLevel)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("create_account_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MetallicGold,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Text("Create Account & Start", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun VerticalEvalBar(
    scoreCpWhite: Int,
    mateInMoves: Int? = null,
    flipped: Boolean = false,
    modifier: Modifier = Modifier
) {
    val targetWhiteFraction = remember(scoreCpWhite, mateInMoves) {
        when {
            mateInMoves != null && mateInMoves > 0 -> 0.96f
            mateInMoves != null && mateInMoves < 0 -> 0.04f
            else -> ((scoreCpWhite.coerceIn(-1000, 1000) + 1000f) / 2000f).coerceIn(0.05f, 0.95f)
        }
    }
    val whiteFraction by animateFloatAsState(
        targetValue = targetWhiteFraction,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
        label = "eval_bar_fraction"
    )
    val label = remember(scoreCpWhite, mateInMoves) {
        when {
            mateInMoves != null && mateInMoves > 0 -> "M$mateInMoves"
            mateInMoves != null && mateInMoves < 0 -> "M${-mateInMoves}"
            else -> {
                val pawns = kotlin.math.abs(scoreCpWhite) / 100.0
                "%.1f".format(pawns)
            }
        }
    }
    val whiteAdvantage = (mateInMoves != null && mateInMoves > 0) || (mateInMoves == null && scoreCpWhite >= 0)
    // When board is not flipped, White sits at bottom and Black sits at top (standard Chess.com orientation)
    val topFraction = (if (!flipped) (1f - whiteFraction) else whiteFraction).coerceIn(0.001f, 0.999f)
    val bottomFraction = (1f - topFraction).coerceIn(0.001f, 0.999f)
    val topColor = if (!flipped) Color(0xFF151820) else IvoryText
    val bottomColor = if (!flipped) IvoryText else Color(0xFF151820)

    Column(
        modifier = modifier
            .width(24.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (topFraction > 0.001f) {
            Box(
                modifier = Modifier
                    .weight(topFraction)
                    .fillMaxWidth()
                    .background(topColor),
                contentAlignment = Alignment.TopCenter
            ) {
                if (!whiteAdvantage) {
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!flipped) IvoryText else ObsidianBlack,
                        modifier = Modifier.padding(top = 4.dp),
                        maxLines = 1
                    )
                }
            }
        }
        if (bottomFraction > 0.001f) {
            Box(
                modifier = Modifier
                    .weight(bottomFraction)
                    .fillMaxWidth()
                    .background(bottomColor),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (whiteAdvantage) {
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!flipped) ObsidianBlack else IvoryText,
                        modifier = Modifier.padding(bottom = 4.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerBoardStrip(
    name: String,
    subtitle: String,
    pieceColor: PieceColor,
    isBot: Boolean,
    isActiveTurn: Boolean,
    capturedPieces: List<Piece>,
    materialLead: Int,
    statusBadge: String? = null,
    clockText: String? = null,
    isLowTime: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isActiveTurn) ElevatedGraphite else CharcoalSlate,
        border = BorderStroke(1.dp, if (isActiveTurn) MetallicGold.copy(alpha = 0.65f) else HairlineBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (pieceColor == PieceColor.WHITE) IvoryText else Color(0xFF1A1D24))
                        .border(1.dp, MetallicGold.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBot) Icons.Filled.SmartToy else Icons.Filled.Person,
                        contentDescription = name,
                        tint = if (pieceColor == PieceColor.WHITE) ObsidianBlack else ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                maxLines = 1
                            )
                        }
                    }
                    if (capturedPieces.isNotEmpty() || materialLead > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            capturedPieces.take(12).forEach { cap ->
                                ChessPieceIcon(piece = cap, modifier = Modifier.size(14.dp))
                            }
                            if (materialLead > 0) {
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "+$materialLead",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EvalBest,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!statusBadge.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DeepGoldContainer,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = statusBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (!clockText.isNullOrBlank()) {
                    val clockColor = when {
                        isLowTime && isActiveTurn -> EvalBlunder
                        isActiveTurn -> MetallicGold
                        else -> WarmGrey
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActiveTurn) Color(0xFF151820) else CharcoalSlate,
                        border = BorderStroke(1.dp, clockColor.copy(alpha = if (isActiveTurn) 0.85f else 0.4f))
                    ) {
                        Text(
                            text = clockText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = clockColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (isActiveTurn) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MetallicGold)
                    )
                }
            }
        }
    }
}

@Composable
fun BoardTransportControls(
    canStepBack: Boolean,
    canStepForward: Boolean,
    canUndo: Boolean,
    onFirst: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onLast: () -> Unit,
    onUndo: () -> Unit,
    onFlip: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CharcoalSlate,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.IconButton(
                onClick = onFirst,
                enabled = canStepBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Filled.FirstPage,
                    contentDescription = "First position",
                    tint = if (canStepBack) IvoryText else WarmGrey.copy(alpha = 0.35f)
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onPrev,
                enabled = canStepBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous move",
                    tint = if (canStepBack) IvoryText else WarmGrey.copy(alpha = 0.35f)
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onNext,
                enabled = canStepForward,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next move",
                    tint = if (canStepForward) IvoryText else WarmGrey.copy(alpha = 0.35f)
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onLast,
                enabled = canStepForward,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.LastPage,
                    contentDescription = "Live position",
                    tint = if (canStepForward) IvoryText else WarmGrey.copy(alpha = 0.35f)
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier.size(48.dp).testTag("play_undo_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo move",
                    tint = if (canUndo) ChampagneGold else WarmGrey.copy(alpha = 0.35f)
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onFlip,
                modifier = Modifier.size(48.dp).testTag("play_flip_button")
            ) {
                Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Flip board", tint = IvoryText)
            }
            androidx.compose.material3.IconButton(
                onClick = onNewGame,
                modifier = Modifier.size(48.dp).testTag("play_restart_button")
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "New game", tint = MetallicGold)
            }
        }
    }
}

