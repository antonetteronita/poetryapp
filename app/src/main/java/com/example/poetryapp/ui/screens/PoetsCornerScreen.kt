package com.example.poetryapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.centerAlignedTopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.poetryapp.R
import com.example.poetryapp.Models.Poet
import com.example.poetryapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoetsCornerScreen(
    poets: List<Poet>,
    onBack: () -> Unit,
    onPoetClick: (Poet) -> Unit
) {
    val context = LocalContext.current
    val isKannada = context.resources.configuration.locales[0].language == "kn"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.poets_corner), style = MaterialTheme.typography.titleMedium) },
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
                .padding(padding),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.great_poets),
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryColor,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            items(poets) { poet ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPoetClick(poet) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            color = PrimaryColor
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val initial = if (isKannada) poet.nameKn.take(1) else poet.name.take(1)
                                Text(
                                    text = initial,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(20.dp))
                        Column {
                            Text(
                                text = if (isKannada) poet.nameKn else poet.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryColor
                            )
                            Text(
                                text = stringResource(R.string.view_collection),
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
