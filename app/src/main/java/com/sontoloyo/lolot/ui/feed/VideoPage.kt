package com.sontoloyo.lolot.ui.feed

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sontoloyo.lolot.R
import com.sontoloyo.lolot.data.AppState
import com.sontoloyo.lolot.data.Video
import com.sontoloyo.lolot.ui.LolotViewModel
import com.sontoloyo.lolot.ui.components.Avatar
import com.sontoloyo.lolot.ui.components.formatCount
import com.sontoloyo.lolot.ui.theme.LolotLike
import kotlinx.coroutines.delay

/**
 * Satu halaman video layar penuh: pemutar + tombol suka/komentar/bagikan + info kreator.
 * Ketuk = jeda/lanjut, ketuk dua kali = suka.
 */
@Composable
fun VideoPage(
    video: Video,
    state: AppState,
    vm: LolotViewModel,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var userPaused by remember(video.id) { mutableStateOf(false) }
    var showHeart by remember(video.id) { mutableStateOf(false) }
    var showComments by remember(video.id) { mutableStateOf(false) }

    val liked = video.id in state.likedIds
    val likedNow by rememberUpdatedState(liked)
    val isMine = video.isLocal
    val following = video.authorUsername in state.followedUsers

    // Kembali ke keadaan putar saat halaman ini ditinggalkan lalu dikunjungi lagi.
    LaunchedEffect(isCurrent) { if (!isCurrent) userPaused = false }
    LaunchedEffect(showHeart) {
        if (showHeart) {
            delay(700)
            showHeart = false
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (isCurrent) {
            VideoPlayer(url = video.videoUrl, play = !userPaused, soundOn = state.soundOn)
        }

        // Lapisan gestur ketuk / ketuk dua kali.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(video.id) {
                    detectTapGestures(
                        onTap = { userPaused = !userPaused },
                        onDoubleTap = {
                            if (!likedNow) vm.toggleLike(video)
                            showHeart = true
                        }
                    )
                }
        )

        // Bayangan di bagian bawah agar teks mudah dibaca.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(260.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
        )

        if (isCurrent && userPaused) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.Center).size(84.dp)
            )
        }

        AnimatedVisibility(
            visible = showHeart,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn() + scaleIn(initialScale = 0.5f),
            exit = fadeOut()
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = LolotLike,
                modifier = Modifier.size(110.dp)
            )
        }

        // Info kreator dan deskripsi (kiri bawah).
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 88.dp, bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "@" + video.authorUsername,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (!isMine) {
                    Text(
                        text = stringResource(if (following) R.string.following else R.string.follow),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                            .clickable { vm.toggleFollow(video.authorUsername) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            if (video.caption.isNotEmpty()) {
                Text(
                    text = video.caption,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        // Tombol aksi (kanan bawah).
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Avatar(username = video.authorUsername, displayName = video.authorName, size = 48.dp)
            ActionButton(
                icon = Icons.Filled.Favorite,
                tint = if (liked) LolotLike else Color.White,
                label = formatCount(state.likesOf(video)),
                description = stringResource(R.string.like),
                onClick = { vm.toggleLike(video) }
            )
            ActionButton(
                icon = Icons.AutoMirrored.Filled.Comment,
                tint = Color.White,
                label = formatCount(state.commentCountOf(video)),
                description = stringResource(R.string.comment),
                onClick = { showComments = true }
            )
            ActionButton(
                icon = Icons.Filled.Share,
                tint = Color.White,
                label = formatCount(video.shareCount),
                description = stringResource(R.string.share),
                onClick = {
                    val body = context.getString(
                        R.string.share_text,
                        video.caption + " — @" + video.authorUsername
                    )
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    val chooser = Intent.createChooser(send, context.getString(R.string.share_chooser))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(chooser)
                }
            )
        }
    }

    if (showComments) {
        CommentsSheet(video = video, state = state, vm = vm, onDismiss = { showComments = false })
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    tint: Color,
    label: String,
    description: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
            Icon(imageVector = icon, contentDescription = description, tint = tint, modifier = Modifier.size(34.dp))
        }
        Text(text = label, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

/** Menampilkan satu video layar penuh di atas layar lain (dipakai dari Cari dan Profil). */
@Composable
fun VideoViewerDialog(
    video: Video,
    state: AppState,
    vm: LolotViewModel,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            VideoPage(video = video, state = state, vm = vm, isCurrent = true)
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = Color.White
                )
            }
        }
    }
}
