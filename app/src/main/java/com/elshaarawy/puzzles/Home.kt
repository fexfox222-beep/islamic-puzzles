package com.elshaarawy.puzzles

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(open: (Screen) -> Unit) {
    val pulse by rememberInfiniteTransition(label = "home").animateFloat(
        0.96f, 1.04f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "pulse"
    )
    val uri = LocalUriHandler.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Lantern(Modifier.size(170.dp))
        Text("فانوس نونو", Modifier.graphicsScale(pulse), color = Purple, fontSize = 48.sp, fontWeight = FontWeight.Black)
        Text("العب واتعلّم مع نونو", color = Ink, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        GameButton("🏆  من سيربح المليون", Modifier.fillMaxWidth(), Purple) { open(Screen.Quiz) }
        GameButton("🖼️  خمّن الصورة", Modifier.fillMaxWidth(), Pink) { open(Screen.Riddles) }
        GameButton("🧩  الكلمات المتقاطعة", Modifier.fillMaxWidth(), Orange) { open(Screen.Crossword) }
        GameButton("🔤  رتّب الآية", Modifier.fillMaxWidth(), Good) { open(Screen.Order) }
        GameButton("🃏  لعبة الذاكرة", Modifier.fillMaxWidth(), Blue) { open(Screen.Memory) }
        Spacer(Modifier.height(24.dp))
        Text("تطوير: أحمد الشعراوي", color = Ink, fontSize = 15.sp)
        GameButton("نص القرآن: مشروع تنزيل tanzil.net", color = Paper) { uri.openUri("https://tanzil.net") }
    }
}
