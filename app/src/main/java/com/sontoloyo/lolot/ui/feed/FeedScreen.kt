package com.sontoloyo.lolot.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sontoloyo.lolot.R
import com.sontoloyo.lolot.data.AppState
import com.sontoloyo.lolot.data.Video
import com.sontoloyo.lolot.ui.LolotViewModel

private const val TAB_FOLLOWING = 0
private const val TAB_FOR_YOU = 1

@Composable
fun FeedScreen(state: AppState, vm: LolotViewModel) {
    var tab by rememberSaveable { mutableStateOf(TAB_FOR_YOU) }

    val videos = remember(state.videos, state.followedUsers, tab) {
        if (tab == TAB_FOLLOWING) state.videos.filter { it.authorUsername in state.followedUsers }
        else state.videos
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // key(tab): setiap tab punya posisi halaman sendiri.
        key(tab) {
            FeedPager(videos = videos, state = state, vm = vm, emptyRes = if (tab == TAB_FOLLOWING) R.string.feed_empty_following else R.string.feed_empty)
        }

        FeedTabs(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 8.dp)
        )
    }
}

@Composable
private fun FeedPager(videos: List<Video>, state: AppState, vm: LolotViewModel, emptyRes: Int) {
    if (videos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(emptyRes),
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 40.dp)
            )
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { videos.size })
    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 0,
        key = { index -> videos[index].id }
    ) { page ->
        VideoPage(
            video = videos[page],
            state = state,
            vm = vm,
            isCurrent = pagerState.currentPage == page
        )
    }
}

@Composable
private fun FeedTabs(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FeedTab(R.string.tab_following, selected == TAB_FOLLOWING) { onSelect(TAB_FOLLOWING) }
        FeedTab(R.string.tab_for_you, selected == TAB_FOR_YOU) { onSelect(TAB_FOR_YOU) }
    }
}

@Composable
private fun FeedTab(labelRes: Int, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(labelRes),
            color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            style = MaterialTheme.typography.titleMedium
        )
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(28.dp)
                .height(3.dp)
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}
