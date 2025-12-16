import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun WhiteFogOverlay(
    modifier: Modifier = Modifier,
    edgeFogWidth: Dp = 36.dp,      // left/right fade width
    verticalFogHeight: Dp = 26.dp, // top/bottom fade height
    fogAlpha: Float = 0.65f,       // overall strength
    corner: Dp = 16.dp
) {
    val fogColor = MaterialTheme.colorScheme.background
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .drawWithContent {
                // We’re an overlay; nothing to draw beneath, but keep this for safety.
                drawContent()

                val edge = edgeFogWidth.toPx()
                val vH = verticalFogHeight.toPx()
                val a = fogAlpha

                // LEFT: gradient spans exactly the left band [0, edge]
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(fogColor.copy(alpha = a), Color.Transparent),
                        startX = 0f,
                        endX = edge
                    ),
                    size = Size(edge, size.height)
                )

                // RIGHT: gradient spans [width - edge, width]
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, fogColor.copy(alpha = a)),
                        startX = size.width - edge,
                        endX = size.width
                    ),
                    topLeft = Offset(size.width - edge, 0f),
                    size = Size(edge, size.height)
                )

                // TOP: gradient spans [0, vH]
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(fogColor.copy(alpha = a * 0.9f), Color.Transparent),
                        startY = 0f,
                        endY = vH
                    ),
                    size = Size(size.width, vH)
                )

                // BOTTOM: gradient spans [height - vH, height]
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, fogColor.copy(alpha = a * 0.9f)),
                        startY = size.height - vH,
                        endY = size.height
                    ),
                    topLeft = Offset(0f, size.height - vH),
                    size = Size(size.width, vH)
                )
            }
    )
}
