package com.openlane.theblock.app.detail.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.app.find.domain.PhotoUrl
import com.openlane.theblock.core.presentation.WatchButton
import com.openlane.theblock.core.presentation.vehicleTitle
import com.openlane.theblock.ui.theme.PillNavy
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import kotlinx.coroutines.launch

@Composable
fun PhotoHeader(
    title: String,
    photos: List<PhotoUrl>,
    isSold: Boolean,
    isWatched: Boolean,
    onBack: () -> Unit,
    onWatchToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { photos.size }
    val scope = rememberCoroutineScope()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(PhotoHeaderHeight)
            .background(colorScheme.surfaceContainerHighest),
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val description = stringResource(R.string.photo_of, title, page + 1, photos.size)
            AsyncImage(
                model = photos[page].value,
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Darkens the top of any photo so the white status bar icons stay readable on light images.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TopScrimHeight)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent))),
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            IconButton(
                onClick = onBack,
                colors = IconButtonDefaults.iconButtonColors(containerColor = colorScheme.surface.copy(alpha = 0.94f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .shadow(4.dp, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = colorScheme.secondary)
            }
            WatchButton(title = title, isWatched = isWatched, onClick = onWatchToggle)
        }
        if (isSold) {
            Text(
                text = stringResource(R.string.sold),
                style = typography.labelMedium,
                color = colorScheme.onError,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
                    .background(colorScheme.error, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        if (photos.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
            ) {
                repeat(photos.size) { index ->
                    val selected = index == pagerState.currentPage
                    val width by animateDpAsState(if (selected) 20.dp else 8.dp, label = "dot")
                    val description = stringResource(R.string.photo_number, index + 1)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = 24.dp, height = 48.dp)
                            .clip(CircleShape)
                            .clickable { scope.launch { pagerState.animateScrollToPage(index) } }
                            .semantics { contentDescription = description },
                    ) {
                        Box(
                            Modifier
                                .width(width)
                                .height(8.dp)
                                .background(Color.White.copy(alpha = if (selected) 1f else 0.55f), CircleShape),
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.photo_count, pagerState.currentPage + 1, photos.size),
                style = typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .background(PillNavy, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

val PhotoHeaderHeight = 272.dp
private val TopScrimHeight = 120.dp

@PreviewLightDark
@Composable
private fun PhotoHeaderPreview() {
    TheBlockAppTheme {
        PhotoHeader(
            title = vehicleTitle(PreviewDetail.live.vehicle),
            photos = PreviewDetail.live.vehicle.photos,
            isSold = false,
            isWatched = true,
            onBack = {},
            onWatchToggle = {},
        )
    }
}
