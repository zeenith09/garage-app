package io.github.zeenith09.garage.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

// Thin scrollbar on the right edge of a LazyColumn. It shows while scrolling and fades out after.
fun Modifier.lazyScrollbar(state: LazyListState, color: Color): Modifier = composed {
  val scrolling = state.isScrollInProgress
  val alpha by animateFloatAsState(
    targetValue = if (scrolling) 1f else 0f,
    animationSpec = tween(
      durationMillis = if (scrolling) 120 else 500,
      delayMillis = if (scrolling) 0 else 600,
    ),
    label = "scrollbarAlpha",
  )
  drawWithContent {
    drawContent()
    if (alpha > 0f) drawScrollbar(state, color.copy(alpha = alpha))
  }
}

// Estimates the thumb from the visible item count. Good enough for lists of different row heights.
private fun DrawScope.drawScrollbar(state: LazyListState, color: Color) {
  val total = state.layoutInfo.totalItemsCount
  val visible = state.layoutInfo.visibleItemsInfo.size
  if (total == 0 || visible >= total) return
  val thumbHeight = (size.height * visible / total).coerceAtLeast(32.dp.toPx())
  val scrollRange = (total - visible).toFloat()
  val fraction = (state.firstVisibleItemIndex / scrollRange).coerceIn(0f, 1f)
  val thumbWidth = 4.dp.toPx()
  drawRoundRect(
    color = color,
    topLeft = Offset(size.width - thumbWidth, (size.height - thumbHeight) * fraction),
    size = Size(thumbWidth, thumbHeight),
    cornerRadius = CornerRadius(thumbWidth / 2),
  )
}
