package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DefaultTimetableSeed
import com.example.data.TimetableSlotEntity
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentPeach
import com.example.ui.theme.AuroraPeach
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.BorderGlassBright
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurfaceBottom
import com.example.ui.theme.CardSurfaceTop
import com.example.ui.theme.DockArcGlow
import com.example.ui.theme.DockSurfaceBottom
import com.example.ui.theme.DockSurfaceTop
import com.example.ui.theme.GlassSheetBottom
import com.example.ui.theme.GlassSheetTop
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.PillSurfaceBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.DayScheduleSummary
import com.example.viewmodel.TimetableUiState
import kotlinx.coroutines.launch

/**
 * Silky 120fps GPU-accelerated bottom swipe-up panel + sculpted dock.
 *
 * Uses a single continuous `expandProgress` Animatable (0f = collapsed, 1f = expanded)
 * that tracks the user's finger 1:1 via `graphicsLayer { translationY }` with zero
 * layout passes or recompositions during dragging, then settles with velocity-preserving
 * spring physics.
 */
@Composable
fun BottomSwipeOverlay(
    uiState: TimetableUiState,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelectDay: (Int) -> Unit,
    onOpenTeacherSetup: () -> Unit,
    onEditSlot: (TimetableSlotEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Up Next, 1 = Weekly
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Default fallback height until measured (~312dp)
    val defaultBodyHeightPx = remember(density) { with(density) { 312.dp.toPx() } }
    var bodyHeightPx by remember { mutableFloatStateOf(defaultBodyHeightPx) }

    // Continuous 0f (collapsed) .. 1f (expanded) progress driven purely on GPU layer
    val expandProgress = remember { Animatable(if (isExpanded) 1f else 0f) }

    val sheetSpring = remember {
        spring<Float>(
            dampingRatio = 0.86f,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    // Synchronize external state changes (e.g., Back button press or card click) smoothly
    LaunchedEffect(isExpanded) {
        val target = if (isExpanded) 1f else 0f
        if (kotlin.math.abs(expandProgress.value - target) > 0.001f) {
            expandProgress.animateTo(targetValue = target, animationSpec = sheetSpring)
        }
    }

    val isScrimInteractive by remember {
        derivedStateOf { expandProgress.value > 0.02f }
    }
    val isBodyInteractive by remember {
        derivedStateOf { expandProgress.value > 0.55f }
    }
    val isVisuallyOpen by remember {
        derivedStateOf { expandProgress.value > 0.5f }
    }

    val settleTo: (Boolean, Float) -> Unit = remember(onExpandedChange, sheetSpring) {
        { expand, velocityPx ->
            onExpandedChange(expand)
            val safeHeight = bodyHeightPx.coerceAtLeast(1f)
            val progressVelocity = (-velocityPx / safeHeight).coerceIn(-12f, 12f)
            scope.launch {
                expandProgress.animateTo(
                    targetValue = if (expand) 1f else 0f,
                    initialVelocity = progressVelocity,
                    animationSpec = sheetSpring
                )
            }
        }
    }

    val draggableState = rememberDraggableState { deltaPx ->
        val safeHeight = bodyHeightPx.coerceAtLeast(1f)
        val next = (expandProgress.value - deltaPx / safeHeight).coerceIn(0f, 1f)
        scope.launch {
            expandProgress.snapTo(next)
        }
    }

    val onDragStoppedAction: suspend (Float) -> Unit = { velocityPx ->
        val shouldExpand = when {
            velocityPx < -320f -> true
            velocityPx > 320f -> false
            expandProgress.value > 0.34f -> true
            else -> false
        }
        settleTo(shouldExpand, velocityPx)
    }

    val sheetShape = remember { RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp) }
    val sheetBgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                GlassSheetTop.copy(alpha = 0.96f),
                GlassSheetBottom.copy(alpha = 0.99f)
            )
        )
    }
    val sheetBorderBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                BorderGlassBright,
                Color.Transparent
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        // 1. GPU-faded scrim behind the sliding panel (tracks finger 1:1 with zero recomposition)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = expandProgress.value * 0.58f }
                .background(Color.Black)
                .then(
                    if (isScrimInteractive) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            settleTo(false, 0f)
                        }
                    } else {
                        Modifier
                    }
                )
        )

        // 2. Slide-up frosted sheet positioned behind the permanent bottom dock.
        //    When expandProgress == 0f, bodyHeightPx is pushed smoothly below the dock edge
        //    so ONLY the slim top handle + next-class cue peeks right above the dock!
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = (1f - expandProgress.value) * bodyHeightPx
                }
                .clip(sheetShape)
                .background(sheetBgBrush)
                .border(width = 1.dp, brush = sheetBorderBrush, shape = sheetShape)
                .draggable(
                    orientation = Orientation.Vertical,
                    state = draggableState,
                    onDragStopped = { velocity -> onDragStoppedAction(velocity) }
                )
        ) {
            // Always-visible sleek swipe handle + 1-line next-class hint above the dock
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        settleTo(!isVisuallyOpen, 0f)
                    }
                    .padding(top = 10.dp, bottom = 10.dp)
                    .testTag("swipe_sheet_handle"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = null,
                            tint = AccentLime.copy(alpha = 0.92f),
                            modifier = Modifier
                                .size(15.dp)
                                .graphicsLayer {
                                    rotationZ = expandProgress.value * 180f
                                }
                        )
                        Text(
                            text = if (isVisuallyOpen) {
                                "Swipe down to close"
                            } else {
                                buildCompactNextBanner(uiState)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isVisuallyOpen) TextSecondary else AccentLime.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Pre-composed expandable body: zero cold-start jank, fades smoothly as it rises
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        if (size.height > 0) {
                            bodyHeightPx = size.height.toFloat()
                        }
                    }
                    .graphicsLayer {
                        alpha = (expandProgress.value * 1.35f).coerceIn(0f, 1f)
                    }
            ) {
                NextClassSpotlightCard(
                    uiState = uiState,
                    enabled = isBodyInteractive,
                    onJumpToNextDay = { day ->
                        onSelectDay(day)
                        settleTo(false, 0f)
                    },
                    onEditSlot = { slot ->
                        settleTo(false, 0f)
                        onEditSlot(slot)
                    },
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )

                // Tab Header Row: "Up Next" | "Weekly Schedule"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SheetTabLabel(
                        title = stringResource(R.string.tab_up_next),
                        selected = activeTab == 0,
                        enabled = isBodyInteractive,
                        onClick = { activeTab = 0 },
                        modifier = Modifier.testTag("tab_up_next")
                    )
                    SheetTabLabel(
                        title = stringResource(R.string.tab_weekly),
                        selected = activeTab == 1,
                        enabled = isBodyInteractive,
                        onClick = { activeTab = 1 },
                        modifier = Modifier.testTag("tab_weekly")
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderHairline)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Horizontal Glass Pill Carousel
                if (activeTab == 0) {
                    val pills = if (uiState.todayClasses.isNotEmpty()) {
                        uiState.todayClasses
                    } else {
                        uiState.dayClasses
                    }
                    if (pills.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_classes_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            userScrollEnabled = isBodyInteractive,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(pills, key = { it.id }) { slot ->
                                val isNow = uiState.currentClass?.id == slot.id
                                val isNext = uiState.currentClass == null && uiState.nextClass?.id == slot.id
                                ClassCapsulePill(
                                    slot = slot,
                                    isHighlighted = isNow || isNext,
                                    isNow = isNow,
                                    enabled = isBodyInteractive,
                                    onClick = {
                                        onSelectDay(slot.dayOfWeek)
                                        settleTo(false, 0f)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        userScrollEnabled = isBodyInteractive,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(uiState.weekSummary, key = { it.dayOfWeek }) { summary ->
                            DayCapsulePill(
                                summary = summary,
                                isSelected = summary.dayOfWeek == uiState.selectedDay,
                                isToday = summary.dayOfWeek == uiState.todayDayOfWeek && !uiState.isWeekend,
                                enabled = isBodyInteractive,
                                onClick = {
                                    onSelectDay(summary.dayOfWeek)
                                    settleTo(false, 0f)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Reserves space beneath the drawer body for the anchored dock
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(74.dp)
            )
        }

        // 3. Permanently anchored Sculpted Obsidian Bottom Dock with ONLY the luminous '+' pill.
        //    Dragging upward from anywhere on the dock ALSO smoothly pulls up the sheet!
        SculptedBottomDock(
            onOpenTeacherSetup = onOpenTeacherSetup,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .draggable(
                    orientation = Orientation.Vertical,
                    state = draggableState,
                    onDragStopped = { velocity -> onDragStoppedAction(velocity) }
                )
        )
    }
}

private fun buildCompactNextBanner(uiState: TimetableUiState): String {
    uiState.currentClass?.let { live ->
        return "Live now: ${live.subjectCode} (${live.section}) · Swipe up"
    }
    val next = uiState.nextClass ?: return "Swipe up for next class"
    val timeText = DefaultTimetableSeed.formatCompactHour(next.startMinutes)
    val countdown = uiState.minutesUntilNext?.let { mins ->
        if (mins < 60) "in ${mins}m" else "in ${mins / 60}h ${mins % 60}m"
    } ?: DefaultTimetableSeed.dayShortName(uiState.nextClassDayOfWeek)
    return "Next: ${next.subjectCode} · $timeText ($countdown) · Swipe up"
}

@Composable
private fun SheetTabLabel(
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) TextPrimary else TextTertiary
        )
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 56.dp else 0.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(AccentLime)
        )
    }
}

@Composable
private fun NextClassSpotlightCard(
    uiState: TimetableUiState,
    enabled: Boolean,
    onJumpToNextDay: (Int) -> Unit,
    onEditSlot: (TimetableSlotEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val spotlight = uiState.nextClass ?: uiState.currentClass
    val isLiveOnly = uiState.nextClass == null && uiState.currentClass != null
    val spotlightBg = remember {
        Brush.linearGradient(
            colors = listOf(
                AuroraViolet.copy(alpha = 0.42f),
                CardSurfaceTop,
                AuroraPeach.copy(alpha = 0.24f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(spotlightBg)
            .border(1.dp, BorderGlassBright, RoundedCornerShape(22.dp))
            .clickable(enabled = enabled && spotlight != null) {
                spotlight?.let { onJumpToNextDay(it.dayOfWeek) }
            }
            .padding(16.dp)
            .testTag("next_class_spotlight")
    ) {
        if (spotlight == null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = AccentLime
                )
                Column {
                    Text(
                        text = stringResource(R.string.all_done_today),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap + below to choose your teachers & classes",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        } else {
            val badgeLabel = when {
                isLiveOnly -> stringResource(R.string.live_now_label)
                uiState.minutesUntilNext != null -> {
                    val m = uiState.minutesUntilNext
                    val eta = if (m < 60) "IN ${m} MIN" else "IN ${m / 60}H ${m % 60}M"
                    "UP NEXT · $eta"
                }
                else -> "NEXT · ${DefaultTimetableSeed.dayFullName(uiState.nextClassDayOfWeek).uppercase()}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentLime)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = OnAccentDark
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = spotlight.section,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = "${spotlight.subjectCode} · ${spotlight.subjectName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${DefaultTimetableSeed.formatTime12Hour(spotlight.startMinutes)} – ${
                            DefaultTimetableSeed.formatTime12Hour(spotlight.endMinutes)
                        }  ·  ${spotlight.teacherName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentEmerald,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (uiState.currentClass != null && uiState.nextClass != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Now in session: ${uiState.currentClass.subjectCode} (${uiState.currentClass.section}) until ${
                                DefaultTimetableSeed.formatTime12Hour(uiState.currentClass.endMinutes)
                            }",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { onEditSlot(spotlight) },
                    enabled = enabled,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, BorderGlassBright, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.sheet_edit_class_title),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassCapsulePill(
    slot: TimetableSlotEntity,
    isHighlighted: Boolean,
    isNow: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val pillShape = remember { RoundedCornerShape(32.dp) }
    val bgBrush = remember(isHighlighted) {
        if (isHighlighted) {
            Brush.verticalGradient(listOf(AccentLime, Color(0xFFD5ED58)))
        } else {
            Brush.verticalGradient(listOf(CardSurfaceTop, CardSurfaceBottom))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(66.dp)
            .height(132.dp)
            .clip(pillShape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (isHighlighted) Color.White.copy(alpha = 0.65f) else PillSurfaceBorder,
                shape = pillShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp)
            .testTag("capsule_slot_${slot.id}")
    ) {
        Text(
            text = if (isNow) "Now" else DefaultTimetableSeed.formatCompactHour(slot.startMinutes),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (isHighlighted) OnAccentDark else TextPrimary,
            maxLines = 1
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MiniSubjectEmblem(
                subjectCode = slot.subjectCode,
                isLab = slot.isLab,
                invertedOnBright = isHighlighted,
                size = 32.dp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = slot.section.substringBefore(" ·"),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isHighlighted) OnAccentDark.copy(alpha = 0.78f) else AccentEmerald,
                maxLines = 1
            )
        }

        Text(
            text = slot.subjectCode,
            style = MaterialTheme.typography.labelLarge,
            color = if (isHighlighted) OnAccentDark else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DayCapsulePill(
    summary: DayScheduleSummary,
    isSelected: Boolean,
    isToday: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val pillShape = remember { RoundedCornerShape(32.dp) }
    val bgBrush = remember(isSelected) {
        if (isSelected) {
            Brush.verticalGradient(listOf(AccentLime, Color(0xFFD5ED58)))
        } else {
            Brush.verticalGradient(listOf(CardSurfaceTop, CardSurfaceBottom))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .width(66.dp)
            .height(132.dp)
            .clip(pillShape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (isSelected) Color.White.copy(alpha = 0.65f) else PillSurfaceBorder,
                shape = pillShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp)
            .testTag("capsule_day_${summary.dayOfWeek}")
    ) {
        Text(
            text = if (isToday) "Today" else summary.shortName,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = if (isSelected) OnAccentDark else TextPrimary,
            maxLines = 1
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${summary.classCount}",
                style = MaterialTheme.typography.headlineSmall,
                color = if (isSelected) OnAccentDark else TextPrimary
            )
            Text(
                text = if (summary.classCount == 1) "class" else "classes",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isSelected) OnAccentDark.copy(alpha = 0.72f) else AccentPeach
            )
        }

        Text(
            text = summary.firstStartMinutes?.let {
                DefaultTimetableSeed.formatCompactHour(it)
            } ?: "Free",
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) OnAccentDark.copy(alpha = 0.85f) else TextSecondary,
            maxLines = 1
        )
    }
}

/**
 * Curved matte obsidian bottom dock with cached Canvas geometry and ONLY the centered '+' pill.
 */
@Composable
fun SculptedBottomDock(
    onOpenTeacherSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plusButtonBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFECEEF6))
        )
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val centerX = w / 2f

                        val wingPath = Path().apply {
                            moveTo(0f, h * 0.24f)
                            quadraticTo(w * 0.22f, h * 0.42f, centerX - 102f, h * 0.34f)
                            cubicTo(
                                centerX - 60f, h * 0.28f,
                                centerX - 46f, 0f,
                                centerX, 0f
                            )
                            cubicTo(
                                centerX + 46f, 0f,
                                centerX + 60f, h * 0.28f,
                                centerX + 102f, h * 0.34f
                            )
                            quadraticTo(w * 0.78f, h * 0.42f, w, h * 0.24f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        val rimPath = Path().apply {
                            moveTo(0f, h * 0.24f)
                            quadraticTo(w * 0.22f, h * 0.42f, centerX - 102f, h * 0.34f)
                            cubicTo(
                                centerX - 60f, h * 0.28f,
                                centerX - 46f, 0f,
                                centerX, 0f
                            )
                            cubicTo(
                                centerX + 46f, 0f,
                                centerX + 60f, h * 0.28f,
                                centerX + 102f, h * 0.34f
                            )
                            quadraticTo(w * 0.78f, h * 0.42f, w, h * 0.24f)
                        }
                        val fillBrush = Brush.verticalGradient(
                            colors = listOf(
                                DockSurfaceTop.copy(alpha = 0.98f),
                                DockSurfaceBottom
                            )
                        )
                        val haloCenter = Offset(centerX, h * 0.44f)
                        val haloBrush = Brush.radialGradient(
                            colors = listOf(DockArcGlow.copy(alpha = 0.34f), Color.Transparent),
                            center = haloCenter,
                            radius = 132f
                        )
                        val rimBrush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                        val rimStroke = Stroke(width = 1.1.dp.toPx())

                        onDrawBehind {
                            drawPath(path = wingPath, brush = fillBrush)
                            drawCircle(brush = haloBrush, radius = 132f, center = haloCenter)
                            drawPath(path = rimPath, brush = rimBrush, style = rimStroke)
                        }
                    }
            )

            // Centered Luminous Pure-White '+' Pill CTA (no left/right buttons)
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .width(76.dp)
                    .height(50.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = Color.White.copy(alpha = 0.35f),
                        spotColor = Color.White.copy(alpha = 0.45f)
                    )
                    .clip(CircleShape)
                    .background(plusButtonBrush)
                    .border(1.dp, Color.White, CircleShape)
                    .clickable(onClick = onOpenTeacherSetup)
                    .testTag("dock_plus_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_setup_teachers),
                    tint = OnAccentDark,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .background(DockSurfaceBottom)
                .navigationBarsPadding()
        )
    }
}
