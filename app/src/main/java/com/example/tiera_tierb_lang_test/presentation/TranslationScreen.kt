package com.example.tiera_tierb_lang_test.presentation

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.tiera_tierb_lang_test.data.model.TierALanguage
import com.example.tiera_tierb_lang_test.data.model.TierBLanguage
import com.example.tiera_tierb_lang_test.data.remote.ModelStatus

@Composable
fun TranslationScreen(
    viewModel: TranslationViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    
    LaunchedEffect(uiState.showCopiedToast) {
        if (uiState.showCopiedToast) {
            Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
        }
    }
    
    TranslationScreenContent(
        uiState = uiState,
        onApiKeyChange = viewModel::onApiKeyChange,
        onToggleApiKeyVisibility = viewModel::toggleApiKeyVisibility,
        onToggleApiKeySection = viewModel::toggleApiKeySection,
        onSourceTextChange = viewModel::onSourceTextChange,
        onTierALanguageChange = viewModel::onTierALanguageChange,
        onTierBLanguageChange = viewModel::onTierBLanguageChange,
        onTranslate = viewModel::translate,
        onClear = viewModel::clearAll,
        onCheckAccuracy = viewModel::checkAccuracy,
        onCopyGemini = {
            clipboardManager.setText(AnnotatedString(uiState.geminiTranslation))
            viewModel.showCopiedToast()
        },
        onCopyMLKit = {
            clipboardManager.setText(AnnotatedString(uiState.mlKitTranslation))
            viewModel.showCopiedToast()
        },
        onCopyBackTranslation = {
            clipboardManager.setText(AnnotatedString(uiState.backTranslation))
            viewModel.showCopiedToast()
        },
        onCopyAccuracy = {
            val accuracyText = "${uiState.accuracyPercentage?.let { "%.1f".format(it) } ?: "N/A"}%"
            clipboardManager.setText(AnnotatedString(accuracyText))
            viewModel.showCopiedToast()
        },
        modifier = modifier
    )
}

@Composable
fun TranslationScreenContent(
    uiState: TranslationUiState,
    onApiKeyChange: (String) -> Unit,
    onToggleApiKeyVisibility: () -> Unit,
    onToggleApiKeySection: () -> Unit,
    onSourceTextChange: (String) -> Unit,
    onTierALanguageChange: (TierALanguage) -> Unit,
    onTierBLanguageChange: (TierBLanguage) -> Unit,
    onTranslate: () -> Unit,
    onClear: () -> Unit,
    onCheckAccuracy: () -> Unit,
    onCopyGemini: () -> Unit,
    onCopyMLKit: () -> Unit,
    onCopyBackTranslation: () -> Unit,
    onCopyAccuracy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e),
                        Color(0xFF16213e),
                        Color(0xFF0f3460)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "🌐 Tier A → Tier B",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Dual Translation (Gemini + ML Kit)",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFa0a0a0)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Collapsible API Key Section
            GlassmorphicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleApiKeySection() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚙️ API Configuration (Optional)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Icon(
                            imageVector = if (uiState.showApiKeySection) 
                                Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Toggle",
                            tint = Color.White
                        )
                    }
                    
                    AnimatedVisibility(
                        visible = uiState.showApiKeySection,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Default API key is pre-configured. Change if needed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF808080)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = uiState.apiKey,
                                onValueChange = onApiKeyChange,
                                label = { Text("Gemini API Key", color = Color(0xFFa0a0a0)) },
                                visualTransformation = if (uiState.showApiKey) 
                                    VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = textFieldColors(),
                                trailingIcon = {
                                    IconButton(onClick = onToggleApiKeyVisibility) {
                                        Text(
                                            text = if (uiState.showApiKey) "🙈" else "👁️",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                },
                                singleLine = true
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Language Selection
            GlassmorphicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Language Selection",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    
                    // ML Kit support indicator
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.isMLKitSupported) "✅ ML Kit supported" else "⚠️ ML Kit not available",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isMLKitSupported) Color(0xFF4ade80) else Color(0xFFfb923c)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("From (Tier A)", style = MaterialTheme.typography.labelMedium, color = Color(0xFF4fc3f7))
                            Spacer(modifier = Modifier.height(4.dp))
                            LanguageDropdown(
                                selectedLanguage = uiState.selectedTierA.displayName,
                                languages = TierALanguage.entries.map { it.displayName },
                                onLanguageSelected = { displayName ->
                                    TierALanguage.entries.find { it.displayName == displayName }
                                        ?.let(onTierALanguageChange)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("→", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF4fc3f7),
                            modifier = Modifier.align(Alignment.CenterVertically))
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text("To (Tier B)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFff6b6b))
                            Spacer(modifier = Modifier.height(4.dp))
                            LanguageDropdown(
                                selectedLanguage = uiState.selectedTierB.displayName,
                                languages = TierBLanguage.entries.map { it.displayName },
                                onLanguageSelected = { displayName ->
                                    TierBLanguage.entries.find { it.displayName == displayName }
                                        ?.let(onTierBLanguageChange)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Source Text
            GlassmorphicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Source Text", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold, color = Color.White)
                        if (uiState.sourceText.isNotEmpty()) {
                            IconButton(onClick = onClear) {
                                Icon(Icons.Default.Clear, "Clear", tint = Color(0xFFa0a0a0))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.sourceText,
                        onValueChange = onSourceTextChange,
                        placeholder = { Text("Enter text to translate...", color = Color(0xFF606060)) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        colors = textFieldColors(),
                        maxLines = 4
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Translate Button
            Button(
                onClick = onTranslate,
                enabled = !uiState.isLoading && !uiState.isCheckingAccuracy,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4fc3f7),
                    contentColor = Color(0xFF1a1a2e)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(Modifier.size(24.dp), Color(0xFF1a1a2e), 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Translating...", fontWeight = FontWeight.Bold)
                } else {
                    Text("🚀 Translate with Both", fontWeight = FontWeight.Bold)
                }
            }
            
            // Error
            AnimatedVisibility(visible = uiState.error != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x40ff6b6b)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("⚠️ ${uiState.error}", color = Color(0xFFff6b6b),
                        modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Dual Results - Side by side on larger screens, stacked on smaller
            AnimatedVisibility(visible = uiState.geminiTranslation.isNotEmpty() || uiState.mlKitTranslation.isNotEmpty()) {
                Column {
                    // Gemini Result
                    TranslationResultCard(
                        title = "🤖 Gemini Flash 2.5 Lite",
                        translation = uiState.geminiTranslation,
                        color = Color(0xFF4fc3f7),
                        onCopy = onCopyGemini,
                        showAccuracyButton = true,
                        onCheckAccuracy = onCheckAccuracy,
                        isCheckingAccuracy = uiState.isCheckingAccuracy,
                        isLoading = uiState.isLoading
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // ML Kit Result
                    TranslationResultCard(
                        title = "📱 ML Kit (On-Device)",
                        translation = uiState.mlKitTranslation.ifBlank { 
                            when (uiState.mlKitModelStatus) {
                                ModelStatus.NOT_SUPPORTED -> "Language not supported by ML Kit"
                                ModelStatus.DOWNLOADING -> "Downloading model..."
                                ModelStatus.ERROR -> "Translation failed"
                                else -> ""
                            }
                        },
                        color = Color(0xFF9c27b0),
                        onCopy = if (uiState.mlKitTranslation.isNotBlank() && 
                            uiState.mlKitModelStatus != ModelStatus.ERROR) onCopyMLKit else null,
                        modelStatus = uiState.mlKitModelStatus
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Accuracy Result
            AnimatedVisibility(visible = uiState.accuracyPercentage != null) {
                AccuracyCard(
                    accuracyPercentage = uiState.accuracyPercentage ?: 0f,
                    backTranslation = uiState.backTranslation,
                    onCopyAccuracy = onCopyAccuracy,
                    onCopyBackTranslation = onCopyBackTranslation
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Stats
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatCard("🅰️", TierALanguage.entries.size, "Tier A")
                StatCard("🅱️", TierBLanguage.entries.size, "Tier B")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun TranslationResultCard(
    title: String,
    translation: String,
    color: Color,
    onCopy: (() -> Unit)?,
    modelStatus: ModelStatus? = null,
    showAccuracyButton: Boolean = false,
    onCheckAccuracy: (() -> Unit)? = null,
    isCheckingAccuracy: Boolean = false,
    isLoading: Boolean = false
) {
    GlassmorphicCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = color)
                    if (modelStatus == ModelStatus.DOWNLOADING) {
                        Spacer(Modifier.width(8.dp))
                        CircularProgressIndicator(Modifier.size(16.dp), color, 2.dp)
                    }
                }
                if (onCopy != null && translation.isNotBlank()) {
                    CopyButton(onClick = onCopy)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = translation.ifBlank { "Waiting for translation..." },
                style = MaterialTheme.typography.bodyLarge,
                color = if (translation.isBlank() || modelStatus == ModelStatus.NOT_SUPPORTED) 
                    Color(0xFF808080) else Color.White
            )
            
            if (showAccuracyButton && translation.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onCheckAccuracy?.invoke() },
                    enabled = !isCheckingAccuracy && !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFffd93d)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCheckingAccuracy) {
                        CircularProgressIndicator(Modifier.size(20.dp), Color(0xFFffd93d), 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Checking...")
                    } else {
                        Text("🔍 Check Accuracy")
                    }
                }
            }
        }
    }
}

@Composable
fun AccuracyCard(
    accuracyPercentage: Float,
    backTranslation: String,
    onCopyAccuracy: () -> Unit,
    onCopyBackTranslation: () -> Unit
) {
    val accuracyColor = when {
        accuracyPercentage >= 80f -> Color(0xFF4ade80)
        accuracyPercentage >= 60f -> Color(0xFFffd93d)
        accuracyPercentage >= 40f -> Color(0xFFfb923c)
        else -> Color(0xFFf87171)
    }
    
    GlassmorphicCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("📊 Accuracy Score", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = Color(0xFFffd93d))
                CopyButton(onClick = onCopyAccuracy)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
                Text("%.1f".format(accuracyPercentage), style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold, color = accuracyColor)
                Text("%", style = MaterialTheme.typography.headlineSmall, color = accuracyColor)
            }
            
            Text(
                when {
                    accuracyPercentage >= 80f -> "Excellent"
                    accuracyPercentage >= 60f -> "Good"
                    accuracyPercentage >= 40f -> "Fair"
                    else -> "Poor"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = accuracyColor,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("🔄 Back Translation", style = MaterialTheme.typography.titleSmall, color = Color(0xFFa0a0a0))
                CopyButton(onClick = onCopyBackTranslation)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Surface(color = Color(0x20FFFFFF), shape = RoundedCornerShape(8.dp)) {
                Text(backTranslation, style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFe0e0e0), modifier = Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
fun CopyButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, color = Color(0x30FFFFFF), shape = RoundedCornerShape(8.dp), modifier = modifier) {
        Text("📋", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

@Composable
fun GlassmorphicCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
        color = Color(0x30FFFFFF), shape = RoundedCornerShape(16.dp)) { content() }
}

@Composable
fun LanguageDropdown(selectedLanguage: String, languages: List<String>, 
    onLanguageSelected: (String) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    
    Box(modifier = modifier) {
        OutlinedButton(onClick = { expanded = true }, Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            shape = RoundedCornerShape(12.dp)) {
            Text(selectedLanguage, Modifier.weight(1f), maxLines = 1)
            Icon(Icons.Default.KeyboardArrowDown, "Expand")
        }
        
        DropdownMenu(expanded, { expanded = false }, Modifier.height(300.dp).background(Color(0xFF1a1a2e))) {
            languages.forEach { lang ->
                DropdownMenuItem(
                    text = { Text(lang, color = if (lang == selectedLanguage) Color(0xFF4fc3f7) else Color.White) },
                    onClick = { onLanguageSelected(lang); expanded = false }
                )
            }
        }
    }
}

@Composable
fun StatCard(emoji: String, count: Int, label: String) {
    Surface(color = Color(0x20FFFFFF), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, style = MaterialTheme.typography.headlineSmall)
            Text("$count", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFFa0a0a0))
        }
    }
}

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    cursorColor = Color(0xFF4fc3f7), focusedBorderColor = Color(0xFF4fc3f7),
    unfocusedBorderColor = Color(0x50FFFFFF), focusedLabelColor = Color(0xFF4fc3f7),
    unfocusedLabelColor = Color(0xFFa0a0a0)
)
