package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DefaultTimetableSeed
import com.example.data.TimetableSlotEntity
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentPeach
import com.example.ui.theme.AccentPeriwinkle
import com.example.ui.theme.AuroraPeach
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.BorderGlassBright
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardActiveBottom
import com.example.ui.theme.CardActiveTop
import com.example.ui.theme.CardLabBottom
import com.example.ui.theme.CardLabTop
import com.example.ui.theme.CardSurfaceBottom
import com.example.ui.theme.CardSurfaceTop
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private fun buildSlopedCardPath(size: Size, density: Density): Path {
    val w = size.width
    val h = size.height
    val r = with(density) { 26.dp.toPx() }.coerceAtMost(h * 0.28f)
    val rightDrop = h * 0.24f

    return Path().apply {
        moveTo(0f, r)
        cubicTo(0f, r * 0.3f, r * 0.32f, 0f, r * 1.15f, r * 0.04f)
        cubicTo(
            w * 0.36f, h * 0.06f,
            w * 0.68f, rightDrop * 0.78f,
            w - r * 0.95f, rightDrop
        )
        cubicTo(
            w - r * 0.25f, rightDrop + r * 0.08f,
            w, rightDrop + r * 0.42f,
            w, rightDrop + r * 1.05f
        )
        lineTo(w, h - r)
        cubicTo(w, h - r * 0.38f, w - r * 0.38f, h, w - r, h)
        lineTo(r, h)
        cubicTo(r * 0.38f, h, 0f, h - r * 0.38f, 0f, h - r)
        close()
    }
}

private object SlopedCardShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = Outline.Generic(buildSlopedCardPath(size, density))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SlopedClassCard(
    slot: TimetableSlotEntity,
    isLive: Boolean,
    isNext: Boolean,
    showDayBadge: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    val (heroTime, amPm) = remember(slot.startMinutes) {
        DefaultTimetableSeed.formatHeroDigits(slot.startMinutes)
    }
    val endFormatted = remember(slot.endMinutes) {
        DefaultTimetableSeed.formatTime12Hour(slot.endMinutes)
    }
    val durationText = remember(slot.startMinutes, slot.endMinutes) {
        DefaultTimetableSeed.formatDuration(slot.startMinutes, slot.endMinutes)
    }
    val teacherShort = remember(slot.teacherName) {
        slot.teacherName.removePrefix("Prof. ")
    }

    val gradientColors = when {
        isLive -> listOf(CardActiveTop, CardActiveBottom)
        slot.isLab -> listOf(CardLabTop, CardLabBottom)
        else -> listOf(CardSurfaceTop, CardSurfaceBottom)
    }

    val topRimColor = when {
        isLive -> AccentLime.copy(alpha = 0.62f)
        isNext -> AccentPeach.copy(alpha = 0.42f)
        else -> BorderGlassBright
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .testTag("class_card_${slot.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(SlopedCardShape)
                .drawWithCache {
                    val path = buildSlopedCardPath(size, this)
                    val bgBrush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.85f, size.height)
                    )
                    val topLeftCenter = Offset(size.width * 0.16f, size.height * 0.12f)
                    val topLeftRadius = size.width * 0.56f
                    val topLeftGlow = Brush.radialGradient(
                        colors = listOf(
                            (if (isLive) AuroraViolet else Color.White)
                                .copy(alpha = if (isLive) 0.28f else 0.06f),
                            Color.Transparent
                        ),
                        center = topLeftCenter,
                        radius = topLeftRadius
                    )
                    val accentCenter = Offset(size.width * 0.88f, size.height * 0.28f)
                    val accentRadius = size.width * 0.44f
                    val accentGlow = if (isLive || isNext) {
                        Brush.radialGradient(
                            colors = listOf(
                                (if (isLive) AccentLime else AuroraPeach).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = accentCenter,
                            radius = accentRadius
                        )
                    } else null
                    val rimBrush = Brush.verticalGradient(
                        colors = listOf(
                            topRimColor,
                            Color.White.copy(alpha = 0.04f)
                        )
                    )
                    val rimStroke = Stroke(width = if (isLive) 1.6.dp.toPx() else 1.1.dp.toPx())

                    onDrawBehind {
                        drawPath(path = path, brush = bgBrush)
                        drawCircle(brush = topLeftGlow, radius = topLeftRadius, center = topLeftCenter)
                        if (accentGlow != null) {
                            drawCircle(brush = accentGlow, radius = accentRadius, center = accentCenter)
                        }
                        drawPath(path = path, brush = rimBrush, style = rimStroke)
                    }
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.18f)),
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongPress()
                    }
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Big Hero Start Time + AM/PM + Status badge
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(end = 90.dp)
                ) {
                    Text(
                        text = heroTime,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 48.sp,
                            lineHeight = 50.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.padding(top = 6.dp)) {
                        Text(
                            text = amPm,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLive) AccentLime else AccentPeriwinkle
                        )
                        if (isLive || isNext || showDayBadge) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val pillText = when {
                                isLive -> "LIVE"
                                isNext -> "NEXT"
                                else -> DefaultTimetableSeed.dayShortName(slot.dayOfWeek).uppercase()
                            }
                            val pillColor = when {
                                isLive -> AccentLime
                                isNext -> Color.White.copy(alpha = 0.12f)
                                else -> Color.White.copy(alpha = 0.10f)
                            }
                            val pillTextColor = when {
                                isLive -> OnAccentDark
                                isNext -> AccentEmerald
                                else -> TextPrimary
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(pillColor)
                                    .then(
                                        if (!isLive) {
                                            Modifier.border(
                                                0.8.dp,
                                                if (isNext) AccentEmerald.copy(alpha = 0.45f) else BorderHairline,
                                                RoundedCornerShape(10.dp)
                                            )
                                        } else Modifier
                                    )
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                if (isLive) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(OnAccentDark)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = pillText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = pillTextColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Middle muted metadata line + crisp outlined section badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ends $endFormatted  ·  $durationText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(0.9.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = slot.section,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom row: Subject Code + Subject Name (left) & Teacher Name (right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = 0.09f))
                                .border(0.8.dp, BorderHairline, RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = slot.subjectCode,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isLive) AccentLime else TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = slot.subjectName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = teacherShort,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isLive || isNext) AccentEmerald else AccentPeach,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        FloatingSubjectEmblem(
            subjectCode = slot.subjectCode,
            isLab = slot.isLab,
            size = 90.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 12.dp)
        )
    }
}
