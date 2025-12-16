package com.example.ui.component


import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun CollageCarousel(
    pages: List<List<Int>>,               // each inner list = 6 drawables (will pad/crop)
    height: Dp = 260.dp,
    outerCorner: Dp = 18.dp,
    tileCorner: Dp = 12.dp,
    gap: Dp = 8.dp,
    autoScrollMs: Long = 3000L,
    modifier: Modifier = Modifier
) {
    if (pages.isEmpty()) return

    val pagerState = rememberPagerState { pages.size }

    // auto-scroll
    LaunchedEffect(pagerState.pageCount) {
        while (true) {
            delay(autoScrollMs)
            val next = (pagerState.currentPage + 1) % pagerState.pageCount
            pagerState.animateScrollToPage(next)        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(outerCorner))
        ) { page ->
            CollageMosaic(
                images = pages[page].ensureSix(),
                gap = gap,
                tileCorner = tileCorner,
                // subtle white vignette like your mock
                vignetteAlpha = 0.22f
            )
        }

        Spacer(Modifier.height(8.dp))
        Dots(
            total = pages.size,
            selected = pagerState.currentPage,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun CollageMosaic(
    @DrawableRes images: List<Int>,
    gap: Dp,
    tileCorner: Dp,
    vignetteAlpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent {
                drawContent()

                // soft white “fog” in corners (like the screenshot)
                val r = minOf(size.width, size.height) * 0.45f
                val brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = vignetteAlpha), Color.Transparent)
                )
                drawCircle(brush, radius = r, center = Offset(0f, 0f))
                drawCircle(brush, radius = r, center = Offset(size.width, 0f))
                drawCircle(brush, radius = r, center = Offset(0f, size.height))
                drawCircle(brush, radius = r, center = Offset(size.width, size.height))

                // very light top fade to match the mock
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = vignetteAlpha * 0.9f),
                        0.35f to Color.Transparent
                    )
                )
            }
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.weight(1f)) {
                CollageTile(images[0], Modifier.weight(1f), tileCorner)
                Spacer(Modifier.width(gap))
                CollageTile(images[1], Modifier.weight(1f), tileCorner)
                Spacer(Modifier.width(gap))
                CollageTile(images[2], Modifier.weight(1f), tileCorner)
            }
            Spacer(Modifier.height(gap))
            Row(Modifier.weight(1f)) {
                CollageTile(images[3], Modifier.weight(1f), tileCorner)
                Spacer(Modifier.width(gap))
                CollageTile(images[4], Modifier.weight(1f), tileCorner)
                Spacer(Modifier.width(gap))
                CollageTile(images[5], Modifier.weight(1f), tileCorner)
            }
        }
    }
}

@Composable
private fun CollageTile(
    @DrawableRes id: Int,
    modifier: Modifier,
    corner: Dp
) {
    Image(
        painter = painterResource(id),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

private fun List<Int>.ensureSix(): List<Int> {
    if (isEmpty()) return this
    val out = take(6).toMutableList()
    while (out.size < 6) out += this[out.size % size]
    return out
}

@Composable
private fun Dots(total: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { i ->
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (i == selected) 8.dp else 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (i == selected)
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                    )
            )
        }
    }
}
