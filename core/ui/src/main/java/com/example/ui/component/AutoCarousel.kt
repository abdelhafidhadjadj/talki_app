package com.example.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive

@Composable
fun DualCarousels(
    topImages: List<Int>,
    bottomImages: List<Int>,
    modifier: Modifier = Modifier,
    heightEach: Dp = 118.dp,
    gap: Dp = 8.dp,
    outerHorizontalPadding: Dp = 0.dp,
    tileCorner: Dp = 12.dp,
    topSpeedDpPerSec: Dp = 22.dp,    // plus petit => plus doux
    bottomSpeedDpPerSec: Dp = 22.dp,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = outerHorizontalPadding)
    ) {
        autoScrollRow(
            images = topImages,
            height = heightEach,
            visibleTiles = 3,
            gap = gap,
            tileCorner = tileCorner,
            speedDpPerSec = topSpeedDpPerSec,
            reverse = false,          // haut: gauche -> droite
            vignetteAlpha = 0.22f
        )
        Spacer(Modifier.height(gap))
        autoScrollRow(
            images = bottomImages,
            height = heightEach,
            visibleTiles = 3,
            gap = gap,
            tileCorner = tileCorner,
            speedDpPerSec = bottomSpeedDpPerSec,
            reverse = true,           // bas: droite -> gauche
            vignetteAlpha = 0.22f
        )
    }
}

@Composable
private fun autoScrollRow(
    @DrawableRes images: List<Int>,
    height: Dp,
    visibleTiles: Int,
    gap: Dp,
    tileCorner: Dp,
    speedDpPerSec: Dp,
    reverse: Boolean,
    vignetteAlpha: Float,
    modifier: Modifier = Modifier,
) {
    if (images.isEmpty()) return

    val base = remember(images) { images.toList() }
    val repeated = remember(base) { List(4) { base }.flatten() }  // répéter pour la boucle
    val dataSize = base.size
    val startIndex = remember { (repeated.size / 2 / dataSize) * dataSize }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val density = LocalDensity.current
    val speedPxPerSec = with(density) { speedDpPerSec.toPx() }
    val direction = if (reverse) -1f else 1f
    val fogColor = MaterialTheme.colorScheme.background
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawWithContent {
                drawContent()
                // voile blanc doux aux coins + haut (comme la maquette)
                val r = minOf(size.width, size.height) * 0.45f
                val brush = Brush.radialGradient(
                    colors = listOf(fogColor.copy(alpha = vignetteAlpha), Color.Transparent)
                )
                drawCircle(brush, radius = r, center = Offset(0f, 0f))
                drawCircle(brush, radius = r, center = Offset(size.width, 0f))
                drawCircle(brush, radius = r, center = Offset(0f, size.height))
                drawCircle(brush, radius = r, center = Offset(size.width, size.height))
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to fogColor.copy(alpha = vignetteAlpha * 0.9f),
                        0.35f to Color.Transparent
                    )
                )
            }
    ) {
        val totalGap = gap * (visibleTiles - 1)
        val tileWidth = (maxWidth - totalGap) / visibleTiles

        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(gap),
            userScrollEnabled = false
        ) {
            items(repeated.size) { i ->
                Image(
                    painter = painterResource(repeated[i]),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(tileWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(tileCorner))
                        .background(MaterialTheme.colorScheme.background)
                )
            }
        }
    }

    // Défilement continu : on récupère le temps avec withFrameNanos,
    // puis on appelle scrollBy/scrollToItem *après* (dans la coroutine).
    LaunchedEffect(speedPxPerSec, reverse, images) {
        val centerStart = (repeated.size / 2 / dataSize) * dataSize
        var lastTime = 0L

        while (isActive) {
            val deltaPx: Float = withFrameNanos { now ->
                val dt = if (lastTime == 0L) 0f else (now - lastTime) / 1_000_000_000f
                lastTime = now
                direction * speedPxPerSec * dt
            }

            if (deltaPx != 0f) {
                listState.scrollBy(deltaPx)

                val idx = listState.firstVisibleItemIndex
                val off = listState.firstVisibleItemScrollOffset
                if (idx < dataSize || idx > repeated.size - dataSize) {
                    val normalizedIdx =
                        centerStart + ((idx % dataSize + dataSize) % dataSize)
                    listState.scrollToItem(normalizedIdx, off)
                }
            }
        }
    }
}
