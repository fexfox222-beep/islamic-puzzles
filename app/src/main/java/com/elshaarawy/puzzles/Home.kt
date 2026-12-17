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
        Spacer(Modifier.height(32.dp))
        Text("رحلة النور", Modifier.graphicsScale(pulse), color = Gold, fontSize = 46.sp, fontWeight = FontWeight.Black)
        Text("ألغاز وأسئلة إسلامية", color = Cream, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        GameButton("🏆  من سيربح المليون", Modifier.fillMaxWidth()) { open(Screen.Quiz) }
        GameButton("🖼️  ألغاز الصور", Modifier.fillMaxWidth()) { open(Screen.Riddles) }
        GameButton("🧩  الكلمات المتقاطعة", Modifier.fillMaxWidth()) { open(Screen.Crossword) }
        Spacer(Modifier.height(24.dp))
        Text("تطوير: أحمد الشعراوي", color = Cream, fontSize = 15.sp)
        GameButton("نص القرآن: مشروع تنزيل tanzil.net") { uri.openUri("https://tanzil.net") }
    }
}
