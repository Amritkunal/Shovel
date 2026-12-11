package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentPeach
import com.example.ui.theme.AccentPeriwinkle
import com.example.ui.theme.ObsidianBase

@Immutable
data class SubjectVisualStyle(
    val icon: ImageVector,
    val primaryGlow: Color,
    val iconTint: Color
)

fun subjectVisualStyle(subjectCode: String, isLab: Boolean): SubjectVisualStyle {
    return when (subjectCode.uppercase()) {
        "SM" -> SubjectVisualStyle(
            icon = Icons.Rounded.Layers,
            primaryGlow = AccentPeach,
            iconTint = Color(0xFFFCE7DF)
        )
        "SA" -> SubjectVisualStyle(
            icon = Icons.Rounded.AccountBalance,
            primaryGlow = AccentLime,
            iconTint = Color(0xFFF6FDC8)
        )
        "VPCA" -> SubjectVisualStyle(
            icon = Icons.Rounded.Functions,
            primaryGlow = AccentPeriwinkle,
            iconTint = Color(0xFFECE8FF)
        )
        "WRE" -> SubjectVisualStyle(
            icon = Icons.Rounded.WaterDrop,
            primaryGlow = AccentEmerald,
            iconTint = Color(0xFFD8FCEC)
        )
        "I4T" -> SubjectVisualStyle(
            icon = Icons.Rounded.Memory,
            primaryGlow = AccentLime,
            iconTint = Color(0xFFF6FDC8)
        )
        "HASS-II" -> SubjectVisualStyle(
            icon = Icons.Rounded.AutoStories,
            primaryGlow = AccentPeach,
            iconTint = Color(0xFFFDE9E2)
        )
        "SMLAB" -> SubjectVisualStyle(
            icon = Icons.Rounded.Science,
            primaryGlow = AccentPeach,
            iconTint = Color(0xFFFDE6DC)
        )
        "FMLAB" -> SubjectVisualStyle(
            icon = Icons.Rounded.Waves,
            primaryGlow = AccentEmerald,
            iconTint = Color(0xFFD6FCE9)
        )
        "SFWLAB" -> SubjectVisualStyle(
            icon = Icons.Rounded.Explore,
            primaryGlow = AccentPeriwinkle,
            iconTint = Color(0xFFEEEAFF)
        )
        "WSSUD" -> SubjectVisualStyle(
            icon = Icons.Rounded.WaterDrop,
            primaryGlow = AccentEmerald,
            iconTint = Color(0xFFD8FCEC)
        )
        else -> SubjectVisualStyle(
            icon = if (isLab) Icons.Rounded.Science else Icons.Rounded.School,
            primaryGlow = AccentPeriwinkle,
            iconTint = Color(0xFFFFFFFF)
        )
    }
}

/**
 * Dark luxury neumorphic glass orb emblem cached via drawWithCache
 * so scrolling at 60/120fps allocates zero Brush/Offset objects per frame.
 */
@Composable
fun FloatingSubjectEmblem(
    subjectCode: String,
    isLab: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val style = remember(subjectCode, isLab) { subjectVisualStyle(subjectCode, isLab) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .size(size)
                .drawWithCache {
                    val w = this.size.width
                    val h = this.size.height
                    val cx = w * 0.5f
                    val cy = h * 0.52f
                    val mainRadius = w * 0.36f
                    val center = Offset(cx, cy)
                    val shadowCenter = Offset(cx + w * 0.02f, cy + h * 0.05f)
                    val highlightCenter = Offset(cx - mainRadius * 0.28f, cy - mainRadius * 0.30f)
                    val dotCenter = Offset(cx + mainRadius * 0.84f, cy - mainRadius * 0.68f)

                    val haloBrush = Brush.radialGradient(
                        colors = listOf(
                            style.primaryGlow.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = w * 0.52f
                    )
                    val orbBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF333648),
                            Color(0xFF1B1D28),
                            Color(0xFF101118)
                        ),
                        center = Offset(cx - mainRadius * 0.32f, cy - mainRadius * 0.34f),
                        radius = mainRadius * 1.48f
                    )
                    val tintBrush = Brush.radialGradient(
                        colors = listOf(
                            style.primaryGlow.copy(alpha = 0.26f),
                            Color.Transparent
                        ),
                        center = Offset(cx - mainRadius * 0.30f, cy - mainRadius * 0.32f),
                        radius = mainRadius * 0.72f
                    )
                    val rimBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            style.primaryGlow.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.04f)
                        ),
                        start = Offset(cx - mainRadius, cy - mainRadius),
                        end = Offset(cx + mainRadius, cy + mainRadius)
                    )
                    val rimStroke = Stroke(width = 1.25.dp.toPx())
                    val shadowColor = Color.Black.copy(alpha = 0.55f)
                    val dotColor = style.primaryGlow.copy(alpha = 0.85f)

                    onDrawBehind {
                        drawCircle(brush = haloBrush, radius = w * 0.52f, center = center)
                        drawCircle(color = shadowColor, radius = mainRadius * 1.03f, center = shadowCenter)
                        drawCircle(brush = orbBrush, radius = mainRadius, center = center)
                        drawCircle(brush = tintBrush, radius = mainRadius * 0.70f, center = highlightCenter)
                        drawCircle(brush = rimBrush, radius = mainRadius, center = center, style = rimStroke)
                        drawCircle(color = dotColor, radius = w * 0.036f, center = dotCenter)
                    }
                }
        )

        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.iconTint,
            modifier = Modifier.size(size * 0.32f)
        )
    }
}

@Composable
fun MiniSubjectEmblem(
    subjectCode: String,
    isLab: Boolean,
    invertedOnBright: Boolean = false,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    val style = remember(subjectCode, isLab) { subjectVisualStyle(subjectCode, isLab) }
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .size(size)
                .drawWithCache {
                    val r = this.size.minDimension * 0.46f
                    val fillBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF2B2D3D), Color(0xFF171822))
                    )
                    val rimBrush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.04f))
                    )
                    val rimStroke = Stroke(width = 1.dp.toPx())
                    val invertedBg = ObsidianBase.copy(alpha = 0.12f)

                    onDrawBehind {
                        if (invertedOnBright) {
                            drawCircle(color = invertedBg, radius = r)
                        } else {
                            drawCircle(brush = fillBrush, radius = r)
                            drawCircle(brush = rimBrush, radius = r, style = rimStroke)
                        }
                    }
                }
        )
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = if (invertedOnBright) ObsidianBase else style.iconTint,
            modifier = Modifier.size(size * 0.46f)
        )
    }
}
