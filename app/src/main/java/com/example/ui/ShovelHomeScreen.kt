package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DefaultTimetableSeed
import com.example.data.TimetableSlotEntity
import com.example.ui.components.BottomSwipeOverlay
import com.example.ui.components.EditClassSheet
import com.example.ui.components.SlopedClassCard
import com.example.ui.components.TeacherSetupSheet
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentPeach
import com.example.ui.theme.AuroraDeepIndigo
import com.example.ui.theme.AuroraMauve
import com.example.ui.theme.AuroraPeach
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.BorderGlassBright
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.GlassButtonBg
import com.example.ui.theme.GlassSheetTop
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.PillTrackBg
import com.example.ui.theme.SearchBarBg
import com.example.ui.theme.SearchBarBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.TimetableViewModel

@Composable
fun ShovelHomeScreen(
    viewModel: TimetableViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var isBottomSheetExpanded by rememberSaveable { mutableStateOf(false) }
    var showTeacherSetup by rememberSaveable { mutableStateOf(false) }
    var showAboutScreen by rememberSaveable { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimetableSlotEntity?>(null) }
    var showEditSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = !showAboutScreen && (isBottomSheetExpanded || uiState.searchQuery.isNotEmpty())) {
        when {
            isBottomSheetExpanded -> isBottomSheetExpanded = false
            uiState.searchQuery.isNotEmpty() -> {
                viewModel.updateSearchQuery("")
                focusManager.clearFocus()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBase)
    ) {
        // Cached Twilight Aurora Mesh Wash — allocated once per screen size, 0 per-frame GC
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val baseWash = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to AuroraDeepIndigo.copy(alpha = 0.86f),
                            0.28f to AuroraDeepIndigo.copy(alpha = 0.42f),
                            0.46f to ObsidianBase,
                            1.0f to ObsidianBase
                        )
                    )
                    val violetCenter = Offset(w * 0.16f, h * 0.08f)
                    val violetRadius = w * 0.85f
                    val violetGlow = Brush.radialGradient(
                        colors = listOf(
                            AuroraViolet.copy(alpha = 0.68f),
                            AuroraMauve.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = violetCenter,
                        radius = violetRadius
                    )
                    val peachCenter = Offset(w * 0.96f, h * 0.11f)
                    val peachRadius = w * 0.78f
                    val peachGlow = Brush.radialGradient(
                        colors = listOf(
                            AuroraPeach.copy(alpha = 0.74f),
                            AuroraMauve.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        center = peachCenter,
                        radius = peachRadius
                    )
                    val mauveCenter = Offset(w * 0.56f, h * 0.22f)
                    val mauveRadius = w * 0.65f
                    val mauveGlow = Brush.radialGradient(
                        colors = listOf(
                            AuroraMauve.copy(alpha = 0.32f),
                            Color.Transparent
                        ),
                        center = mauveCenter,
                        radius = mauveRadius
                    )

                    onDrawBehind {
                        drawRect(brush = baseWash)
                        drawCircle(brush = violetGlow, radius = violetRadius, center = violetCenter)
                        drawCircle(brush = peachGlow, radius = peachRadius, center = peachCenter)
                        drawCircle(brush = mauveGlow, radius = mauveRadius, center = mauveCenter)
                    }
                }
        )

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    TopHeaderBar(
                        selectedDay = uiState.selectedDay,
                        todayDayOfWeek = uiState.todayDayOfWeek,
                        isWeekend = uiState.isWeekend,
                        showAllSections = uiState.showAllSections,
                        classCount = uiState.dayClasses.size,
                        showOverflowMenu = showOverflowMenu,
                        onBackToday = {
                            focusManager.clearFocus()
                            viewModel.jumpToToday()
                        },
                        onToggleOverflow = {
                            focusManager.clearFocus()
                            showOverflowMenu = !showOverflowMenu
                        },
                        onDismissOverflow = { showOverflowMenu = false },
                        onToggleShowAllSections = {
                            showOverflowMenu = false
                            viewModel.toggleShowAllSections()
                        },
                        onAddCustomClass = {
                            showOverflowMenu = false
                            editingSlot = null
                            showEditSheet = true
                        },
                        onResetDefaults = {
                            showOverflowMenu = false
                            viewModel.resetToDefaults()
                        },
                        onOpenAbout = {
                            showOverflowMenu = false
                            isBottomSheetExpanded = false
                            showAboutScreen = true
                        }
                    )

                    ShovelSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = viewModel::updateSearchQuery,
                        onClear = {
                            viewModel.updateSearchQuery("")
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    )

                    AnimatedVisibility(
                        visible = uiState.searchQuery.isBlank(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        DaySelectorStrip(
                            selectedDay = uiState.selectedDay,
                            todayDayOfWeek = uiState.todayDayOfWeek,
                            isWeekend = uiState.isWeekend,
                            onSelectDay = { day ->
                                focusManager.clearFocus()
                                viewModel.selectDay(day)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }

                    val bottomListPadding = 148.dp

                    if (!uiState.isLoading && uiState.dayClasses.isEmpty()) {
                        EmptyDayState(
                            isSearching = uiState.searchQuery.isNotBlank(),
                            onOpenTeacherSetup = {
                                focusManager.clearFocus()
                                showTeacherSetup = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = bottomListPadding * 0.6f)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("class_cards_list"),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 2.dp,
                                bottom = bottomListPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.dayClasses,
                                key = { it.id },
                                contentType = { "class_card" }
                            ) { slot ->
                                val isLive = uiState.currentClass?.id == slot.id
                                val isNext = !isLive && uiState.nextClass?.id == slot.id
                                SlopedClassCard(
                                    slot = slot,
                                    isLive = isLive,
                                    isNext = isNext,
                                    showDayBadge = uiState.searchQuery.isNotBlank(),
                                    onClick = {
                                        focusManager.clearFocus()
                                        if (isBottomSheetExpanded) isBottomSheetExpanded = false
                                    },
                                    onLongPress = {
                                        focusManager.clearFocus()
                                        editingSlot = slot
                                        showEditSheet = true
                                    }
                                )
                            }

                            item(key = "hint_footer", contentType = "footer") {
                                Text(
                                    text = stringResource(R.string.long_press_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 8.dp)
                                )
                            }
                        }
                    }
                }

                // GPU-accelerated finger-tracking bottom swipe overlay + anchored '+' dock
                BottomSwipeOverlay(
                    uiState = uiState,
                    isExpanded = isBottomSheetExpanded,
                    onExpandedChange = { expanded ->
                        if (expanded) focusManager.clearFocus()
                        isBottomSheetExpanded = expanded
                    },
                    onSelectDay = viewModel::selectDay,
                    onOpenTeacherSetup = {
                        focusManager.clearFocus()
                        isBottomSheetExpanded = false
                        showTeacherSetup = true
                    },
                    onEditSlot = { slot ->
                        focusManager.clearFocus()
                        editingSlot = slot
                        showEditSheet = true
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Smooth animated About page overlay
        AnimatedVisibility(
            visible = showAboutScreen,
            enter = slideInHorizontally(
                initialOffsetX = { it / 5 },
                animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(),
            exit = slideOutHorizontally(
                targetOffsetX = { it / 5 },
                animationSpec = spring(dampingRatio = 0.95f, stiffness = Spring.StiffnessMedium)
            ) + fadeOut()
        ) {
            AboutScreen(
                onBack = { showAboutScreen = false }
            )
        }
    }

    if (showTeacherSetup) {
        TeacherSetupSheet(
            subjectConfigs = uiState.subjectConfigs,
            onSelectOption = viewModel::selectTeacherForSubject,
            onApplyTheoryPreset = viewModel::applyTheorySectionPreset,
            onApplyLabPreset = viewModel::applyLabGroupPreset,
            onAddCustomClass = {
                showTeacherSetup = false
                editingSlot = null
                showEditSheet = true
            },
            onDismiss = { showTeacherSetup = false }
        )
    }

    if (showEditSheet) {
        val currentTarget = editingSlot
        val alternatives = remember(currentTarget, uiState.allSlotsRaw) {
            if (currentTarget != null) viewModel.getAlternativeSlotsFor(currentTarget) else emptyList()
        }
        EditClassSheet(
            editingSlot = currentTarget,
            defaultDayOfWeek = uiState.selectedDay,
            alternatives = alternatives,
            onQuickSwap = { alt ->
                if (currentTarget != null) {
                    viewModel.swapToAlternativeSlot(currentTarget, alt)
                }
            },
            onSave = viewModel::saveSlot,
            onDelete = viewModel::deleteSlot,
            onDismiss = {
                showEditSheet = false
                editingSlot = null
            }
        )
    }
}

@Composable
private fun TopHeaderBar(
    selectedDay: Int,
    todayDayOfWeek: Int,
    isWeekend: Boolean,
    showAllSections: Boolean,
    classCount: Int,
    showOverflowMenu: Boolean,
    onBackToday: () -> Unit,
    onToggleOverflow: () -> Unit,
    onDismissOverflow: () -> Unit,
    onToggleShowAllSections: () -> Unit,
    onAddCustomClass: () -> Unit,
    onResetDefaults: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val isViewingToday = selectedDay == todayDayOfWeek && !isWeekend
    val daySubtitle = remember(selectedDay, isViewingToday, classCount, showAllSections) {
        buildString {
            if (isViewingToday) append("Today · ")
            append(DefaultTimetableSeed.dayFullName(selectedDay))
            append(" · ")
            append(if (classCount == 1) "1 class" else "$classCount classes")
            if (showAllSections) append(" · All")
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onBackToday)
                .padding(vertical = 4.dp)
                .testTag("header_title_button")
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = daySubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        Box {
            IconButton(
                onClick = onToggleOverflow,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("overflow_menu_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GlassButtonBg)
                        .border(1.dp, BorderGlassBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = stringResource(R.string.action_more_options),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = onDismissOverflow,
                offset = DpOffset(x = 0.dp, y = 8.dp),
                shape = RoundedCornerShape(22.dp),
                containerColor = GlassSheetTop.copy(alpha = 0.96f),
                tonalElevation = 0.dp,
                shadowElevation = 18.dp,
                border = BorderStroke(1.dp, BorderGlassBright)
            ) {
                StyledMenuItem(
                    label = stringResource(
                        if (showAllSections) R.string.menu_show_my_classes
                        else R.string.menu_show_all_sections
                    ),
                    icon = Icons.Rounded.FilterList,
                    iconTint = AccentLime,
                    onClick = onToggleShowAllSections,
                    testTag = "menu_toggle_sections"
                )
                StyledMenuItem(
                    label = stringResource(R.string.menu_add_custom_class),
                    icon = Icons.Rounded.Add,
                    iconTint = AccentEmerald,
                    onClick = onAddCustomClass,
                    testTag = "menu_add_class"
                )
                StyledMenuItem(
                    label = stringResource(R.string.menu_reset_defaults),
                    icon = Icons.Rounded.RestartAlt,
                    iconTint = AccentPeach,
                    onClick = onResetDefaults,
                    testTag = "menu_reset_defaults"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .height(1.dp)
                        .background(BorderHairline)
                )

                StyledMenuItem(
                    label = stringResource(R.string.menu_about),
                    icon = Icons.Rounded.Info,
                    iconTint = TextPrimary,
                    onClick = onOpenAbout,
                    testTag = "menu_about_button"
                )
            }
        }
    }
}

@Composable
private fun StyledMenuItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    DropdownMenuItem(
        text = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = TextPrimary
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f))
                    .border(0.8.dp, iconTint.copy(alpha = 0.28f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(17.dp)
                )
            }
        },
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = Modifier.testTag(testTag)
    )
}

@Composable
private fun ShovelSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(22.dp) }
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(SearchBarBg)
            .border(1.dp, SearchBarBorder, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary.copy(alpha = 0.72f)
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                cursorBrush = SolidColor(AccentLime),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_clear_search),
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DaySelectorStrip(
    selectedDay: Int,
    todayDayOfWeek: Int,
    isWeekend: Boolean,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackShape = remember { RoundedCornerShape(28.dp) }
    val chipShape = remember { RoundedCornerShape(24.dp) }
    Row(
        modifier = modifier
            .clip(trackShape)
            .background(PillTrackBg)
            .border(1.dp, BorderHairline, trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        (1..5).forEach { day ->
            val selected = day == selectedDay
            val isToday = day == todayDayOfWeek && !isWeekend

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(chipShape)
                    .background(if (selected) AccentLime else Color.Transparent)
                    .clickable { onSelectDay(day) }
                    .testTag("day_chip_$day")
            ) {
                Text(
                    text = DefaultTimetableSeed.dayShortName(day),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) OnAccentDark else TextSecondary
                )
                if (isToday) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (selected) OnAccentDark else AccentEmerald)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyDayState(
    isSearching: Boolean,
    onOpenTeacherSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(GlassSheetTop.copy(alpha = 0.85f))
                .border(1.dp, BorderGlassBright, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = AccentLime,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isSearching) "No matching classes" else stringResource(R.string.no_classes_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isSearching) {
                "Try searching another subject code, teacher, or room."
            } else {
                stringResource(R.string.no_classes_subtitle)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (!isSearching) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(AccentLime)
                    .clickable(onClick = onOpenTeacherSetup)
                    .padding(horizontal = 20.dp, vertical = 11.dp)
                    .testTag("empty_setup_teachers_button")
            ) {
                Text(
                    text = "Set My Teachers",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = OnAccentDark
                )
            }
        }
    }
}
