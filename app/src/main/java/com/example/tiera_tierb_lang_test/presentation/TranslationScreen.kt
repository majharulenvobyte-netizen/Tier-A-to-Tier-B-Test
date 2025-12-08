package com.example.tiera_tierb_lang_test.presentation

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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

/**
 * Main Translation Screen composable
 */
@Composable
fun TranslationScreen(
    viewModel: TranslationViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    
    // Show toast when copy is triggered
    LaunchedEffect(uiState.showCopiedToast) {
        if (uiState.showCopiedToast) {
            Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
        }
    }
    
    TranslationScreenContent(
        uiState = uiState,
        onApiKeyChange = viewModel::onApiKeyChange,
        onToggleApiKeyVisibility = viewModel::toggleApiKeyVisibility,
        onSourceTextChange = viewModel::onSourceTextChange,
        onTierALanguageChange = viewModel::onTierALanguageChange,
        onTierBLanguageChange = viewModel::onTierBLanguageChange,
        onTranslate = viewModel::translate,
        onClear = viewModel::clearAll,
        onCheckAccuracy = viewModel::checkAccuracy,
        onCopyTranslation = {
            clipboardManager.setText(AnnotatedString(uiState.translatedText))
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
    onSourceTextChange: (String) -> Unit,
    onTierALanguageChange: (TierALanguage) -> Unit,
    onTierBLanguageChange: (TierBLanguage) -> Unit,
    onTranslate: () -> Unit,
    onClear: () -> Unit,
    onCheckAccuracy: () -> Unit,
    onCopyTranslation: () -> Unit,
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
                text = "Translation Quality Tester",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFa0a0a0)
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // API Key Card
            GlassmorphicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "API Configuration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.apiKey,
                        onValueChange = onApiKeyChange,
                        label = { Text("Gemini API Key", color = Color(0xFFa0a0a0)) },
                        visualTransformation = if (uiState.showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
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
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Language Selection Card
            GlassmorphicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Language Selection",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Tier A Dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "From (Tier A)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF4fc3f7)
                            )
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
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        // Arrow
                        Text(
                            text = "→",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFF4fc3f7),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        // Tier B Dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "To (Tier B)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFff6b6b)
                            )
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
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Source Text Card
            GlassmorphicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Source Text",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        if (uiState.sourceText.isNotEmpty()) {
                            IconButton(onClick = onClear) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = Color(0xFFa0a0a0)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.sourceText,
                        onValueChange = onSourceTextChange,
                        placeholder = { Text("Enter text to translate...", color = Color(0xFF606060)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        colors = textFieldColors(),
                        maxLines = 5
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Translate Button
            Button(
                onClick = onTranslate,
                enabled = !uiState.isLoading && !uiState.isCheckingAccuracy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4fc3f7),
                    contentColor = Color(0xFF1a1a2e)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color(0xFF1a1a2e),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Translating...", fontWeight = FontWeight.Bold)
                } else {
                    Text("🚀 Translate", fontWeight = FontWeight.Bold)
                }
            }
            
            // Error Display
            AnimatedVisibility(visible = uiState.error != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x40ff6b6b)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "⚠️ ${uiState.error}",
                        color = Color(0xFFff6b6b),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Translation Result Card with Copy Button
            AnimatedVisibility(visible = uiState.translatedText.isNotEmpty()) {
                GlassmorphicCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✨ Translation Result",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4fc3f7)
                            )
                            CopyButton(onClick = onCopyTranslation)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiState.translatedText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Check Accuracy Button
                        OutlinedButton(
                            onClick = onCheckAccuracy,
                            enabled = !uiState.isCheckingAccuracy && !uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFffd93d)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (uiState.isCheckingAccuracy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFFffd93d),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Checking Accuracy...")
                            } else {
                                Text("🔍 Check Translation Accuracy")
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Accuracy Result Card
            AnimatedVisibility(visible = uiState.accuracyPercentage != null) {
                GlassmorphicCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Accuracy Percentage Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📊 Accuracy Score",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFffd93d)
                            )
                            CopyButton(onClick = onCopyAccuracy)
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Big Accuracy Display
                        uiState.accuracyPercentage?.let { accuracy ->
                            val accuracyColor = when {
                                accuracy >= 80f -> Color(0xFF4ade80) // Green
                                accuracy >= 60f -> Color(0xFFffd93d) // Yellow
                                accuracy >= 40f -> Color(0xFFfb923c) // Orange
                                else -> Color(0xFFf87171) // Red
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "%.1f".format(accuracy),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accuracyColor
                                )
                                Text(
                                    text = "%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accuracyColor
                                )
                            }
                            
                            Text(
                                text = when {
                                    accuracy >= 80f -> "Excellent Translation Quality"
                                    accuracy >= 60f -> "Good Translation Quality"
                                    accuracy >= 40f -> "Fair Translation Quality"
                                    else -> "Poor Translation Quality"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = accuracyColor,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Back Translation Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🔄 Back Translation",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFa0a0a0)
                            )
                            CopyButton(onClick = onCopyBackTranslation)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            color = Color(0x20FFFFFF),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = uiState.backTranslation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFe0e0e0),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "ℹ️ Accuracy is calculated by translating back to the source language and comparing similarity",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF808080)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Language Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    emoji = "🅰️",
                    count = TierALanguage.entries.size,
                    label = "Tier A Languages"
                )
                StatCard(
                    emoji = "🅱️",
                    count = TierBLanguage.entries.size,
                    label = "Tier B Languages"
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CopyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color(0x30FFFFFF),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = "📋 Copy",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        color = Color(0x30FFFFFF),
        shape = RoundedCornerShape(20.dp)
    ) {
        content()
    }
}

@Composable
fun LanguageDropdown(
    selectedLanguage: String,
    languages: List<String>,
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = selectedLanguage,
                modifier = Modifier.weight(1f),
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Expand"
            )
        }
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .height(300.dp)
                .background(Color(0xFF1a1a2e))
        ) {
            languages.forEach { language ->
                DropdownMenuItem(
                    text = { 
                        Text(
                            text = language, 
                            color = if (language == selectedLanguage) Color(0xFF4fc3f7) else Color.White
                        ) 
                    },
                    onClick = {
                        onLanguageSelected(language)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun StatCard(
    emoji: String,
    count: Int,
    label: String
) {
    Surface(
        color = Color(0x20FFFFFF),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFa0a0a0)
            )
        }
    }
}

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = Color(0xFF4fc3f7),
    focusedBorderColor = Color(0xFF4fc3f7),
    unfocusedBorderColor = Color(0x50FFFFFF),
    focusedLabelColor = Color(0xFF4fc3f7),
    unfocusedLabelColor = Color(0xFFa0a0a0)
)
