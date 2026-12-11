package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentPeach
import com.example.ui.theme.BorderGlassBright
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CardSurfaceBottom
import com.example.ui.theme.CardSurfaceTop
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianMid
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.PillSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.SubjectTeacherConfig
import com.example.viewmodel.TeacherOption

/**
 * Opened from the center '+' button in the bottom dock.
 * Dark Luxury glassmorphism styling for picking teachers & classes per subject.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TeacherSetupSheet(
    subjectConfigs: List<SubjectTeacherConfig>,
    onSelectOption: (subjectCode: String, optionKey: String) -> Unit,
    onApplyTheoryPreset: (section: String) -> Unit,
    onApplyLabPreset: (group: String) -> Unit,
    onAddCustomClass: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val theorySubjects = subjectConfigs.filter { !it.isLab }
    val labSubjects = subjectConfigs.filter { it.isLab }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianMid,
        contentColor = TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sheet_teachers_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.sheet_teachers_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, BorderGlassBright, RoundedCornerShape(16.dp))
                            .clickable(onClick = onAddCustomClass)
                            .padding(horizontal = 11.dp, vertical = 8.dp)
                            .testTag("add_custom_class_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = AccentLime,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Custom",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_teacher_sheet")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = TextSecondary
                        )
                    }
                }
            }

            // Quick batch presets
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChip(
                    label = "All C1",
                    onClick = { onApplyTheoryPreset("C1") },
                    testTag = "preset_c1"
                )
                PresetChip(
                    label = "All C2",
                    onClick = { onApplyTheoryPreset("C2") },
                    testTag = "preset_c2"
                )
                PresetChip(
                    label = "Lab GR-1",
                    onClick = { onApplyLabPreset("GR-1") },
                    testTag = "preset_gr1"
                )
                PresetChip(
                    label = "Lab GR-2",
                    onClick = { onApplyLabPreset("GR-2") },
                    testTag = "preset_gr2"
                )
                PresetChip(
                    label = "Lab GR-3",
                    onClick = { onApplyLabPreset("GR-3") },
                    testTag = "preset_gr3"
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderHairline)
            )

            // Scrollable list of subjects & teachers
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (theorySubjects.isNotEmpty()) {
                    item(key = "header_theory") {
                        Text(
                            text = "THEORY SUBJECTS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = AccentLime,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }
                    items(theorySubjects, key = { it.subjectCode }) { config ->
                        SubjectTeacherConfigCard(
                            config = config,
                            onSelectOption = { optKey ->
                                onSelectOption(config.subjectCode, optKey)
                            }
                        )
                    }
                }

                if (labSubjects.isNotEmpty()) {
                    item(key = "header_labs") {
                        Text(
                            text = "LABS & FIELD WORK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = AccentPeach,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(labSubjects, key = { it.subjectCode }) { config ->
                        SubjectTeacherConfigCard(
                            config = config,
                            onSelectOption = { optKey ->
                                onSelectOption(config.subjectCode, optKey)
                            }
                        )
                    }
                }
            }

            // Signature Electric Acid-Lime Apply CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("done_teacher_setup_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentLime,
                        contentColor = OnAccentDark
                    )
                ) {
                    Text(
                        text = "Apply to My Schedule",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianElevated)
            .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary
        )
    }
}

@Composable
private fun SubjectTeacherConfigCard(
    config: SubjectTeacherConfig,
    onSelectOption: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(CardSurfaceTop, CardSurfaceBottom)
                )
            )
            .border(1.dp, BorderHairline, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                MiniSubjectEmblem(
                    subjectCode = config.subjectCode,
                    isLab = config.isLab,
                    size = 34.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = config.subjectCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = config.subjectName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val isHidden = config.selectedOptionKey.isEmpty()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isHidden) Color.White.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable {
                        if (isHidden) {
                            config.options.firstOrNull()?.let { onSelectOption(it.optionKey) }
                        } else {
                            onSelectOption("")
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = "Hide subject",
                    tint = if (isHidden) AccentPeach else TextTertiary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isHidden) "Hidden" else "Off",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHidden) AccentPeach else TextTertiary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            config.options.forEach { option ->
                TeacherOptionRow(
                    option = option,
                    selected = config.selectedOptionKey == option.optionKey,
                    onClick = { onSelectOption(option.optionKey) },
                    testTag = "teacher_opt_${config.subjectCode}_${option.optionKey}"
                )
            }
        }
    }
}

@Composable
private fun TeacherOptionRow(
    option: TeacherOption,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(16.dp)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(
                ObsidianElevated,
                Color(0xFF232534)
            )
        )
    } else {
        Brush.horizontalGradient(listOf(PillSurface, PillSurface))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(
                width = if (selected) 1.3.dp else 1.dp,
                color = if (selected) AccentLime.copy(alpha = 0.78f) else BorderHairline,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) AccentLime
                        else Color.White.copy(alpha = 0.06f)
                    )
                    .then(
                        if (!selected) {
                            Modifier.border(0.8.dp, BorderHairline, RoundedCornerShape(10.dp))
                        } else Modifier
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = option.section,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) OnAccentDark else TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "${option.teacherCode} · ${option.teacherName}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = option.scheduleHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) AccentEmerald else TextTertiary
                )
            }
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected",
                tint = AccentLime,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
