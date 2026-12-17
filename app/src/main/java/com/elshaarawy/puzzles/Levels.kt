package com.elshaarawy.puzzles

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** بيحفظ آخر مرحلة اتحلت. */
class Progress(context: Context, private val key: String) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
    var done: Int
        get() = prefs.getInt(key, 0)
        set(value) { if (value > done) prefs.edit().putInt(key, value).apply() }
}

@Composable
fun LevelMap(title: String, count: Int, done: Int, onBack: () -> Unit, open: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TopBar(title, onBack)
        LazyVerticalGrid(
            GridCells.Fixed(4),
            state = rememberLazyGridState(initialFirstVisibleItemIndex = (done - 4).coerceAtLeast(0)),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(count) { i ->
                GameButton(
                    if (i < done) "${i + 1}\n⭐" else if (i == done) "${i + 1}\n▶" else "${i + 1}\n🔒",
                    color = if (i < done) Good else if (i == done) Orange else Blue,
                    enabled = i <= done
                ) { open(i) }
            }
        }
    }
}
