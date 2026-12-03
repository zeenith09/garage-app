package io.github.zeenith09.garage.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

// Paths are drawn in a 24x24 viewport and tinted at the call site.
// Palette and Settings come from the Material Icons library so they match standard Android iconography.
object GarageIcons {
    val ArrowBack = icon("ArrowBack", "M20 11H7.8l5.6-5.6L12 4l-8 8 8 8 1.4-1.4L7.8 13H20z")
    val Search = icon("Search", "M10.5 3a7.5 7.5 0 1 0 4.6 13.4l4.7 4.7 1.4-1.4-4.7-4.7A7.5 7.5 0 0 0 10.5 3zm0 2a5.5 5.5 0 1 1 0 11 5.5 5.5 0 0 1 0-11z")
    val Star = icon("Star", "M12 2.5l2.9 6.2 6.6.7-5 4.5 1.5 6.6L12 17.3l-6 3.2 1.5-6.6-5-4.5 6.6-.7z")
    val StarOutline = icon("StarOutline", "M12 4.2l2.2 4.8 5.2.5-3.9 3.5 1.1 5.1L12 15.5l-4.6 2.6 1.1-5.1-3.9-3.5 5.2-.5z", stroke = true)
    val Car = icon("Car", "M5 11l1.5-4.5A2 2 0 0 1 8.4 5h7.2a2 2 0 0 1 1.9 1.5L19 11v6a1 1 0 0 1-1 1h-1a1 1 0 0 1-1-1v-1H8v1a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1z")
    val Folder = icon("Folder", "M3 6a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z")
    val Plus = icon("Plus", "M11 5h2v6h6v2h-6v6h-2v-6H5v-2h6z")
    val Settings: ImageVector = Icons.Outlined.Settings
    val Palette: ImageVector = Icons.Outlined.Palette
    val Chevron = icon("Chevron", "M9 6l6 6-6 6-1.4-1.4L12.2 12 7.6 7.4z")
    val Close = icon("Close", "M6.4 5L5 6.4 10.6 12 5 17.6 6.4 19 12 13.4 17.6 19 19 17.6 13.4 12 19 6.4 17.6 5 12 10.6z")
    val Delete = icon("Delete", "M7 7h10l-1 13H8zM9 4h6l1 2h3v2H5V6h3z")
    val Move = icon("Move", "M7 7h11.2l-2.6-2.6L17 3l5 5-5 5-1.4-1.4 2.6-2.6H7zM17 17H5.8l2.6 2.6L7 21l-5-5 5-5 1.4 1.4-2.6 2.6H17z")
    val Check = icon("Check", "M9 16.2L4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4z")
    val Garage = icon("Garage", "M3 10.5L12 4l9 6.5V20h-6v-5H9v5H3z")
}

private fun icon(name: String, pathData: String, stroke: Boolean = false): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        fill = if (stroke) null else SolidColor(Color.Black),
        stroke = if (stroke) SolidColor(Color.Black) else null,
        strokeLineWidth = 1.8f,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
