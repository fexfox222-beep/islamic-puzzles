package com.elshaarawy.puzzles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class Screen { Home, Quiz, Riddles, Crossword, Order, Memory }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Orange, onBackground = Ink, onSurface = Ink)) {
                val quranFont = remember { FontFamily(Font("fonts/quran.ttf", assets)) }
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                    LocalQuranFont provides quranFont
                ) { App() }
            }
        }
    }
}

@Composable
fun App() {
    var screen by remember { mutableStateOf(Screen.Home) }
    val context = LocalContext.current
    val quran = remember { Quran(context) }
    val home = { screen = Screen.Home }
    BackHandler(enabled = screen != Screen.Home) { home() }

    Box(Modifier.fillMaxSize()) {
        SkyBackground()
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.9f)) togetherWith
                    fadeOut(tween(200))
            },
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            label = "screen"
        ) { current ->
            when (current) {
                Screen.Home -> HomeScreen { screen = it }
                Screen.Quiz -> QuizScreen(context, quran, home)
                Screen.Riddles -> RiddleScreen(context, home)
                Screen.Crossword -> CrosswordScreen(context, home)
                Screen.Order -> OrderScreen(context, quran, home)
                Screen.Memory -> MemoryScreen(context, home)
            }
        }
    }
}
