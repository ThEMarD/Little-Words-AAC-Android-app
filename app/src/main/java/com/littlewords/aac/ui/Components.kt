package com.littlewords.aac.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlewords.aac.data.AacSymbol
import java.io.File

private val EmojiLabels = mapOf(
    "⭐" to "Star",
    "👵" to "Grandma",
    "👴" to "Grandpa",
    "👶" to "Baby",
    "🧒" to "Child",
    "👩" to "Woman",
    "👨" to "Man",
    "👪" to "Family",
    "🐶" to "Dog",
    "🐱" to "Cat",
    "🐰" to "Rabbit",
    "🧸" to "Teddy bear",
    "🍎" to "Apple",
    "🍼" to "Bottle",
    "🚗" to "Car",
    "🎵" to "Music",
    "🏊" to "Swim",
    "🌈" to "Rainbow",
    "💛" to "Yellow heart",
    "🏫" to "School",
    "🛝" to "Slide",
    "📁" to "Folder",
    "🏠" to "Home",
    "🛏️" to "Bed",
    "📚" to "Books"
)

internal fun emojiLabel(emoji: String): String = EmojiLabels[emoji] ?: "Picture"

@Composable
fun BrandMark(size: Dp = 40.dp) {
    val dot = size * 0.15f
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Sage),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(size * 0.07f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(dot).clip(CircleShape).background(Ivory))
            Box(Modifier.size(dot).clip(CircleShape).background(Honey))
            Box(Modifier.size(dot).clip(CircleShape).background(Ivory))
        }
    }
}

@Composable
fun SymbolVisual(
    symbol: AacSymbol,
    emojiSize: Int = 40,
    corner: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(symbol.photoPath) {
        val path = symbol.photoPath
        if (path.isNullOrBlank()) {
            null
        } else {
            runCatching {
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
            }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(corner))
        )
    } else {
        Text(
            text = symbol.emoji,
            fontSize = emojiSize.sp,
            lineHeight = (emojiSize * 1.15f).sp,
            modifier = Modifier.clearAndSetSemantics { }
        )
    }
}

@Composable
fun SmallTag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SageSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Sage
        )
    }
}
