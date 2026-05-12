package com.example.poetryapp

import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.poetryapp.Data.PoemRepository
import com.example.poetryapp.Models.Poem
import com.example.poetryapp.ui.screens.*
import com.example.poetryapp.ui.theme.*
import kotlinx.coroutines.delay
import java.util.*

import android.content.Context
import android.content.res.Configuration

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val lang = prefs.getString("language", "kn") ?: "kn"
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Force English for Login/Splash initially as per request
        // For subsequent restores, use the stored preference
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val lang = if (savedInstanceState == null) "en" else (prefs.getString("language", "kn") ?: "kn")
        setAppLocale(lang)

        tts = TextToSpeech(this, this)
        setContent {
            KavyaKanajaTheme {
                val repository = PoemRepository(LocalContext.current)
                val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(repository))
                var isPlaying by remember { mutableStateOf(false) }

                MainNavigation(
                    viewModel = viewModel,
                    isPlaying = isPlaying,
                    onPlayAudio = { poem -> 
                        handlePlayPauseRequest(poem) { playing -> isPlaying = playing } 
                    },
                    onLanguageChange = { langCode ->
                        setAppLocale(langCode)
                        getSharedPreferences("settings", MODE_PRIVATE).edit().putString("language", langCode).apply()
                    }
                )
            }
        }
    }

    private fun setAppLocale(langCode: String) {
        val locale = Locale(langCode)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("kn", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            isTtsReady = true
        }
    }

    private fun handlePlayPauseRequest(poem: Poem, onStateChange: (Boolean) -> Unit) {
        if (mediaPlayer?.isPlaying == true || tts?.isSpeaking == true) {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            tts?.stop()
            onStateChange(false)
            return
        }

        // Try to play from raw resources first
        val fileName = poem.audioFileName.substringBeforeLast(".")
        val resId = resources.getIdentifier(fileName, "raw", packageName)
        
        if (resId != 0) {
            try {
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer.create(this, resId)
                mediaPlayer?.setOnCompletionListener { 
                    onStateChange(false)
                    mediaPlayer?.release()
                    mediaPlayer = null
                }
                mediaPlayer?.start()
                onStateChange(true)
            } catch (e: Exception) {
                Toast.makeText(this, "Error playing audio file", Toast.LENGTH_SHORT).show()
                useTtsFallback(poem, onStateChange)
            }
        } else {
            useTtsFallback(poem, onStateChange)
        }
    }

    private fun useTtsFallback(poem: Poem, onStateChange: (Boolean) -> Unit) {
        if (isTtsReady) {
            val result = tts?.speak(poem.contentKn, TextToSpeech.QUEUE_FLUSH, null, "PoemTTS")
            if (result == TextToSpeech.SUCCESS) {
                onStateChange(true)
            } else {
                Toast.makeText(this, "Speech engine failed", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "No audio file or speech engine available", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release(); tts?.stop(); tts?.shutdown()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(
    viewModel: MainViewModel,
    isPlaying: Boolean,
    onPlayAudio: (Poem) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in listOf("home", "poets", "poets_corner", "profile", "settings")) {
                BottomNavBar(navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(padding)
        ) {
            composable("splash") {
                SplashScreen {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { email ->
                        onLanguageChange("kn") // Switch to Kannada after login
                        viewModel.updateUserInfo(email.substringBefore("@"), email)
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToSignup = { navController.navigate("signup") }
                )
            }
            composable("signup") {
                SignUpScreen(
                    onSignUpSuccess = { name, email ->
                        onLanguageChange("kn") // Switch to Kannada after signup
                        viewModel.updateUserInfo(name, email)
                        navController.navigate("home") {
                            popUpTo("signup") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable("home") {
                val featuredPoem by viewModel.poemOfTheDay.collectAsState()
                val poems by viewModel.allPoems.collectAsState()
                
                HomeScreen(
                    featuredPoem = featuredPoem,
                    poems = poems,
                    onPoemClick = { id -> navController.navigate("poem_detail/$id") }
                )
            }
            composable("poets") {
                val poets by viewModel.poets.collectAsState()
                PoetsCornerScreen(
                    poets = poets,
                    onBack = { navController.popBackStack() },
                    onPoetClick = { poet -> navController.navigate("poet_poems/${poet.name}") }
                )
            }
            composable("poets_corner") {
                val poets by viewModel.poets.collectAsState()
                PoetBioListScreen(
                    poets = poets,
                    onPoetClick = { poet -> navController.navigate("poet_biography/${poet.name}") }
                )
            }
            composable("poet_biography/{poetName}") { backStackEntry ->
                val poetName = backStackEntry.arguments?.getString("poetName") ?: ""
                val poets by viewModel.poets.collectAsState()
                val poet = poets.find { it.name == poetName }
                poet?.let {
                    PoetBioScreen(it, onBack = { navController.popBackStack() })
                }
            }
            composable("poet_poems/{poetName}") { backStackEntry ->
                val poetName = backStackEntry.arguments?.getString("poetName") ?: ""
                val poems by viewModel.allPoems.collectAsState()
                val poetPoems = poems.filter { it.poet == poetName }
                val context = LocalContext.current
                val isKannada = context.resources.configuration.locales[0].language == "kn"
                val poetKn = poetPoems.firstOrNull()?.poetKn ?: poetName
                val displayPoetName = if (isKannada) poetKn else poetName
                
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(stringResource(R.string.poems_by, displayPoetName)) },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                                }
                            }
                        )
                    }
                ) { p ->
                    LazyColumn(modifier = Modifier.padding(p).fillMaxSize()) {
                        items(poetPoems) { poem ->
                            PoemListItem(poem, isKannada) { navController.navigate("poem_detail/${poem.id}") }
                        }
                    }
                }
            }
            composable("profile") {
                val userName by viewModel.userName.collectAsState()
                val userEmail by viewModel.userEmail.collectAsState()
                ProfileScreen(
                    userName = userName,
                    userEmail = userEmail,
                    onLogout = {
                        onLanguageChange("en") // Reset to English on logout
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
            composable("settings") {
                SettingsScreen()
            }
            composable("poem_detail/{poemId}", arguments = listOf(navArgument("poemId") { type = NavType.IntType })) { 
                val id = it.arguments?.getInt("poemId") ?: -1
                LaunchedEffect(id) { viewModel.loadPoemById(id) }
                val currentPoem by viewModel.currentPoem.collectAsState()
                currentPoem?.let { p -> 
                    PoemDetailScreen(p, isPlaying, onBack = { navController.popBackStack() }, onPlayAudio) 
                }
            }
            // Additional routes can be added here
        }
    }
}

@Composable
fun BottomNavBar(navController: androidx.navigation.NavController) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val items = listOf(
            Triple(stringResource(R.string.home), "home", Icons.Default.Home),
            Triple(stringResource(R.string.explore), "poets", Icons.Default.Explore),
            Triple(stringResource(R.string.poet_bio), "poets_corner", Icons.Default.MenuBook),
            Triple(stringResource(R.string.profile), "profile", Icons.Default.Person),
            Triple(stringResource(R.string.settings), "settings", Icons.Default.Settings)
        )

        items.forEach { (label, route, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryColor,
                    selectedTextColor = PrimaryColor,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = PrimaryColor.copy(alpha = 0.1f)
                )
            )
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) { delay(1500); onTimeout() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(GradientStart, GradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(130.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 20.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("KK", fontSize = 60.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryColor)
                }
            }
            Spacer(Modifier.height(30.dp))
            Text(stringResource(R.string.app_name), fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                stringResource(R.string.slogan),
                color = Color.White.copy(0.7f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
        }
    }
}

class MainViewModelFactory(private val repository: PoemRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) return MainViewModel(repository) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
