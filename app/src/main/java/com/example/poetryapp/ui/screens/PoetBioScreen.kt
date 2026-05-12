package com.example.poetryapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poetryapp.Models.Poet
import com.example.poetryapp.R
import com.example.poetryapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoetBioScreen(
    poet: Poet,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isKannada = context.resources.configuration.locales[0].language == "kn"
    val displayName = if (isKannada) poet.nameKn else poet.name
    val displayBio = if (isKannada) poet.biographyKn else poet.biography

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(displayName, style = MaterialTheme.typography.titleMedium) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Profile Image Placeholder
            Surface(
                modifier = Modifier.size(120.dp).align(Alignment.CenterHorizontally),
                shape = CircleShape,
                color = PrimaryColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val initial = if (isKannada) poet.nameKn.take(1) else poet.name.take(1)
                    Text(
                        text = initial,
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = displayName,
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Biography Section
            Text(
                text = stringResource(R.string.biography),
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = displayBio,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 28.sp,
                color = DeepInk
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Famous Works
            if (poet.famousWorks.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.famous_works),
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                poet.famousWorks.forEach { work ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor)
                    ) {
                        Text(
                            text = work,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
