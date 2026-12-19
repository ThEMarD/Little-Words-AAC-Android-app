package com.littlewords.aac.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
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
    Canvas(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Sage)
    ) {
        val u = this.size.width / 108f
        // Match the launcher icon: the visible adaptive icon is the central
        // 72 of 108 units, so scale the artwork by 108/72.
        scale(1.35f) {
            // Book cover
            drawPath(
                Path().apply {
                    moveTo(27 * u, 57 * u)
                    cubicTo(36 * u, 53 * u, 45 * u, 53 * u, 54 * u, 58 * u)
                    cubicTo(63 * u, 53 * u, 72 * u, 53 * u, 81 * u, 57 * u)
                    lineTo(81 * u, 78 * u)
                    cubicTo(72 * u, 74 * u, 63 * u, 74 * u, 54 * u, 79 * u)
                    cubicTo(45 * u, 74 * u, 36 * u, 74 * u, 27 * u, 78 * u)
                    close()
                },
                color = Terracotta
            )
            // Left page
            drawPath(
                Path().apply {
                    moveTo(30 * u, 55 * u)
                    cubicTo(37 * u, 52 * u, 45 * u, 52 * u, 51 * u, 56 * u)
                    lineTo(51 * u, 76 * u)
                    cubicTo(45 * u, 73 * u, 37 * u, 73 * u, 30 * u, 75.5f * u)
                    close()
                },
                color = Ivory
            )
            // Right page
            drawPath(
                Path().apply {
                    moveTo(78 * u, 55 * u)
                    cubicTo(71 * u, 52 * u, 63 * u, 52 * u, 57 * u, 56 * u)
                    lineTo(57 * u, 76 * u)
                    cubicTo(63 * u, 73 * u, 71 * u, 73 * u, 78 * u, 75.5f * u)
                    close()
                },
                color = Ivory
            )
            // Word lines
            val lineStyle = Stroke(width = 2.2f * u, cap = StrokeCap.Round)
            listOf(
                floatArrayOf(34f, 61f, 38f, 60f, 42f, 60f, 47f, 61.5f),
                floatArrayOf(34f, 67f, 38f, 66f, 42f, 66f, 47f, 67.5f),
                floatArrayOf(74f, 61f, 70f, 60f, 66f, 60f, 61f, 61.5f),
                floatArrayOf(74f, 67f, 70f, 66f, 66f, 66f, 61f, 67.5f)
            ).forEach { p ->
                drawPath(
                    Path().apply {
                        moveTo(p[0] * u, p[1] * u)
                        cubicTo(p[2] * u, p[3] * u, p[4] * u, p[5] * u, p[6] * u, p[7] * u)
                    },
                    color = Sage,
                    style = lineStyle
                )
            }
            // Sound arcs
            val arcStyle = Stroke(width = 5f * u, cap = StrokeCap.Round)
            drawPath(
                Path().apply {
                    moveTo(45 * u, 46 * u)
                    cubicTo(49 * u, 41 * u, 59 * u, 41 * u, 63 * u, 46 * u)
                },
                color = Honey,
                style = arcStyle
            )
            drawPath(
                Path().apply {
                    moveTo(38 * u, 40 * u)
                    cubicTo(45 * u, 31 * u, 63 * u, 31 * u, 70 * u, 40 * u)
                },
                color = Ivory,
                style = arcStyle
            )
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
