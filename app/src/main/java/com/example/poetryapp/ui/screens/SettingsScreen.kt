package com.example.poetryapp.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.poetryapp.R
import com.example.poetryapp.ui.theme.*
import java.util.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val config = context.resources.configuration
    val currentLang = if (config.locales[0].language == "kn") "Kannada" else "English"
    var language by remember { mutableStateOf(currentLang) }

    fun updateLocale(langCode: String) {
        val locale = Locale(langCode)
        Locale.setDefault(locale)
        val resources = context.resources
        val configuration = resources.configuration
        configuration.setLocale(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)
        
        // Save preference
        val prefs = context.getSharedPreferences("settings", Activity.MODE_PRIVATE)
        prefs.edit().putString("language", langCode).apply()
        
        // Restart activity to apply changes
        (context as? Activity)?.recreate()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppBackground)
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium,
            color = PrimaryColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Text(
            text = stringResource(R.string.app_language),
            style = MaterialTheme.typography.titleMedium,
            color = DeepInk,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("English", style = MaterialTheme.typography.bodyLarge)
                    RadioButton(
                        selected = language == "English", 
                        onClick = { 
                            if (language != "English") {
                                language = "English"
                                updateLocale("en")
                            }
                        }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("ಕನ್ನಡ", style = MaterialTheme.typography.bodyLarge)
                    RadioButton(
                        selected = language == "Kannada", 
                        onClick = { 
                            if (language != "Kannada") {
                                language = "Kannada"
                                updateLocale("kn")
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.essence),
            style = MaterialTheme.typography.titleMedium,
            color = DeepInk,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor)
        ) {
            Text(
                text = stringResource(R.string.essence_description),
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = SoftGrey,
                lineHeight = 22.sp
            )
        }
    }
}
