package com.sontoloyo.lolot.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sontoloyo.lolot.data.AppState
import com.sontoloyo.lolot.data.Video
import java.util.Locale

/** 1240 -> "1,2 rb", 2_500_000 -> "2,5 jt" */
fun formatCount(n: Int): String {
    val id = Locale("id", "ID")
    return when {
        n < 1_000 -> n.toString()
        n < 1_000_000 -> String.format(id, "%.1f", n / 1_000.0).removeSuffix(",0") + " rb"
        else -> String.format(id, "%.1f", n / 1_000_000.0).removeSuffix(",0") + " jt"
    }
}

private val avatarColors = listOf(
    Color(0xFF7C5CFF), Color(0xFFFF4D6D), Color(0xFF00B894),
    Color(0xFFFFB400), Color(0xFF0984E3), Color(0xFFE17055)
)

fun colorFor(key: String): Color = avatarColors[(key.hashCode() and Int.MAX_VALUE) % avatarColors.size]

@Composable
fun Avatar(username: String, displayName: String, size: Dp, modifier: Modifier = Modifier) {
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(colorFor(username)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.45f).sp
        )
    }
}

/** Kartu kecil untuk grid pencarian/profil. Tidak memakai thumbnail agar ringan. */
@Composable
fun VideoTile(
    video: Video,
    state: AppState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val base = colorFor(video.id)
    Box(
        modifier = modifier
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(base.copy(alpha = 0.9f), Color(0xFF111111))))
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = video.caption.ifEmpty { "@" + video.authorUsername },
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "@" + video.authorUsername,
                color = Color(0xFFDDDDDD),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "♥ " + formatCount(state.likesOf(video)),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
