package com.example.poetryapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.poetryapp.R
import com.example.poetryapp.Models.Poem
import com.example.poetryapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    featuredPoem: Poem?,
    poems: List<Poem>,
    onPoemClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val isKannada = context.resources.configuration.locales[0].language == "kn"
    
    val categories = listOf(
        "Patriotic" to R.string.cat_patriotic,
        "Democratic" to R.string.cat_democratic,
        "Devotional" to R.string.cat_devotional,
        "Social" to R.string.cat_social,
        "Literature" to R.string.cat_literature
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Language Note
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PrimaryColor.copy(alpha = 0.05f)
        ) {
            Text(
                text = "If kannada is not your primary language, kindly switch to English mode, under settings.",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        }

        // App Title - Centered and Bold Brown
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = PrimaryColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Poem of the Day Section
            item {
                Text(
                    text = stringResource(R.string.poem_of_the_day),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryColor,
                    modifier = Modifier.padding(start = 24.dp, top = 8.dp, bottom = 12.dp)
                )
                featuredPoem?.let {
                    FeaturedCard(it, isKannada) { onPoemClick(it.id) }
                }
            }

            // Categories Section
            categories.forEach { (catKey, stringResId) ->
                val categoryPoems = poems.filter { it.category.equals(catKey, ignoreCase = true) }
                if (categoryPoems.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(stringResId),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryColor,
                            modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 12.dp)
                        )
                    }
                    items(categoryPoems) { poem ->
                        PoemListItem(poem, isKannada) { onPoemClick(poem.id) }
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedCard(poem: Poem, isKannada: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(horizontal = 24.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GradientStart, GradientEnd)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.featured),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isKannada) poem.titleKn else poem.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.by_author, if (isKannada) poem.poetKn else poem.poet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun PoemListItem(poem: Poem, isKannada: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = when(poem.category) {
                    "Patriotic" -> CategoryPatriotic
                    "Devotional" -> CategoryDevotional
                    "Social" -> CategorySocial
                    "Democratic" -> CategoryDemocratic
                    "Literature" -> CategoryLiterature
                    else -> CategoryPatriotic
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val initial = if (isKannada) poem.titleKn.take(1) else poem.title.take(1)
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = if (isKannada) poem.titleKn else poem.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isKannada) poem.poetKn else poem.poet,
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftGrey
                )
            }
        }
    }
}
