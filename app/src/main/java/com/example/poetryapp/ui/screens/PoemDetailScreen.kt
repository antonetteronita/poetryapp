package com.example.poetryapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.centerAlignedTopAppBarColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.poetryapp.R
import com.example.poetryapp.Models.Poem
import com.example.poetryapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PoemDetailScreen(
    poem: Poem,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlayAudio: (Poem) -> Unit
) {
    var selectedWord by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val isKannada = context.resources.configuration.locales[0].language == "kn"

    val displayTitle = if (isKannada) poem.titleKn else poem.title
    val displayPoet = if (isKannada) poem.poetKn else poem.poet
    val displayContent = if (isKannada) poem.contentKn else poem.content
    val displayEssence = if (isKannada) poem.bhavarthaKn else poem.bhavartha

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(displayTitle, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = AppBackground)
            )
        },
        containerColor = AppBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                // Poet Name
                Text(
                    text = "— $displayPoet —",
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentColor,
                    fontStyle = FontStyle.Italic
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Original Content Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceColor,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Interactive Poem Content
                        displayContent.split("\n").forEach { line ->
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                line.split(" ").forEach { word ->
                                    val cleanWord = word.trim().replace(Regex("[^a-zA-Z\\u0C80-\\u0CFF]"), "")
                                    val hasMeaning = poem.wordMeanings.containsKey(cleanWord)
                                    
                                    Text(
                                        text = word,
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .clickable(enabled = hasMeaning) { selectedWord = cleanWord },
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = if (hasMeaning) AccentColor else DeepInk,
                                            fontWeight = if (hasMeaning) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Audio Button
                        Button(
                            onClick = { onPlayAudio(poem) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlaying) AccentColor else PrimaryColor
                            )
                        ) {
                            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            val listenText = if (isKannada) "ಕವಿತೆಯನ್ನು ಆಲಿಸಿ" else "Listen to Poem"
                            val pauseText = if (isKannada) "ವಿರಾಮ" else "Pause Audio"
                            Text(if (isPlaying) pauseText else listenText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Translation in English Section (Always English Description per user request)
            if (poem.description.isNotEmpty()) {
                item {
                    SectionHeader("Translation in English")
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceColor
                    ) {
                        Text(
                            text = poem.description,
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = DeepInk,
                                lineHeight = 26.sp
                            ),
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            // Detailed Essence
            item {
                SectionHeader(if (isKannada) stringResource(R.string.essence_kn) else "Essence")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceColor
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = displayEssence,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                lineHeight = 26.sp
                            ),
                            textAlign = TextAlign.Justify
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (selectedWord != null) {
        AlertDialog(
            onDismissRequest = { selectedWord = null },
            title = { Text(selectedWord!!, fontWeight = FontWeight.Bold, color = PrimaryColor) },
            text = { Text(poem.wordMeanings[selectedWord] ?: "", fontSize = 16.sp) },
            confirmButton = {
                TextButton(onClick = { selectedWord = null }) {
                    Text(stringResource(R.string.close), color = AccentColor, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = SurfaceColor,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = PrimaryColor,
        modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
    )
}
