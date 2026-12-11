package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DefaultTimetableSeed
import com.example.data.TimetableSlotEntity
import com.example.ui.theme.AccentDanger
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

/**
 * Opened when the user LONG PRESSES any class card (or adds a custom class).
 * Dark Luxury glassmorphism + neumorphism + electric acid-lime controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditClassSheet(
    editingSlot: TimetableSlotEntity?,
    defaultDayOfWeek: Int,
    alternatives: List<TimetableSlotEntity>,
    onQuickSwap: (TimetableSlotEntity) -> Unit,
    onSave: (TimetableSlotEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isCreating = editingSlot == null

    var dayOfWeek by remember(editingSlot) {
        mutableIntStateOf(editingSlot?.dayOfWeek ?: defaultDayOfWeek)
    }
    var startMinutes by remember(editingSlot) {
        mutableIntStateOf(editingSlot?.startMinutes ?: 540)
    }
    var endMinutes by remember(editingSlot) {
        mutableIntStateOf(editingSlot?.endMinutes ?: 600)
    }
    var subjectCode by remember(editingSlot) {
        mutableStateOf(editingSlot?.subjectCode ?: "")
    }
    var subjectName by remember(editingSlot) {
        mutableStateOf(editingSlot?.subjectName ?: "")
    }
    var teacherCode by remember(editingSlot) {
        mutableStateOf(editingSlot?.teacherCode ?: "")
    }
    var teacherName by remember(editingSlot) {
        mutableStateOf(editingSlot?.teacherName ?: "")
    }
    var section by remember(editingSlot) {
        mutableStateOf(editingSlot?.section ?: "C1")
    }
    var isLab by remember(editingSlot) {
        mutableStateOf(editingSlot?.isLab ?: false)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentLime,
        unfocusedBorderColor = BorderHairline,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = AccentLime,
        unfocusedLabelColor = TextSecondary,
        cursorColor = AccentLime,
        focusedContainerColor = PillSurface,
        unfocusedContainerColor = PillSurface
    )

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        if (isCreating) R.string.sheet_add_class_title else R.string.sheet_edit_class_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextSecondary
                    )
                }
            }

            // 1-Tap Quick Swap to other section/teacher running in this exact slot
            if (alternatives.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(CardSurfaceTop, CardSurfaceBottom)
                            )
                        )
                        .border(1.dp, BorderGlassBright, RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = AccentLime,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "QUICK SWAP IN THIS SLOT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = AccentLime
                        )
                    }

                    alternatives.forEach { alt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianElevated)
                                .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
                                .clickable {
                                    onQuickSwap(alt)
                                    onDismiss()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("quick_swap_${alt.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${alt.subjectCode} · ${alt.section}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = alt.teacherName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AccentPeach
                                )
                            }
                            Text(
                                text = "Switch",
                                style = MaterialTheme.typography.labelLarge,
                                color = AccentEmerald
                            )
                        }
                    }
                }
            }

            // Day of week selector chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..5).forEach { day ->
                        val selected = day == dayOfWeek
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (selected) AccentLime else PillSurface
                                )
                                .border(
                                    1.dp,
                                    if (selected) AccentLime else BorderHairline,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable { dayOfWeek = day }
                                .testTag("edit_day_$day"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DefaultTimetableSeed.dayShortName(day),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) OnAccentDark else TextSecondary
                            )
                        }
                    }
                }
            }

            // Interactive Time Steppers (Start & End Time)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeStepperBox(
                    label = "START TIME",
                    minutes = startMinutes,
                    onDecrement = {
                        val updated = (startMinutes - 30).coerceAtLeast(420)
                        startMinutes = updated
                        if (endMinutes <= updated) endMinutes = updated + 60
                    },
                    onIncrement = {
                        val updated = (startMinutes + 30).coerceAtMost(1200)
                        startMinutes = updated
                        if (endMinutes <= updated) endMinutes = updated + 60
                    },
                    modifier = Modifier.weight(1f)
                )
                TimeStepperBox(
                    label = "END TIME",
                    minutes = endMinutes,
                    onDecrement = {
                        endMinutes = (endMinutes - 30).coerceAtLeast(startMinutes + 30)
                    },
                    onIncrement = {
                        endMinutes = (endMinutes + 30).coerceAtMost(1320)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Subject Code & Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = subjectCode,
                    onValueChange = { subjectCode = it.uppercase().take(12) },
                    label = { Text("Code (e.g. SM)") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_subject_code")
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it.take(16) },
                    label = { Text("Class / Room") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_section")
                )
            }

            OutlinedTextField(
                value = subjectName,
                onValueChange = { subjectName = it.take(48) },
                label = { Text("Subject Name") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_subject_name")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = teacherCode,
                    onValueChange = { teacherCode = it.uppercase().take(8) },
                    label = { Text("Initials") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(104.dp)
                        .testTag("edit_teacher_code")
                )
                OutlinedTextField(
                    value = teacherName,
                    onValueChange = { teacherName = it.take(48) },
                    label = { Text("Teacher Name") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_teacher_name")
                )
            }

            // Lab toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PillSurface)
                    .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Laboratory / Practical",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Uses lab card styling & group emblem",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = isLab,
                    onCheckedChange = { isLab = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnAccentDark,
                        checkedTrackColor = AccentLime
                    )
                )
            }

            // Action Buttons
            val canSave = subjectCode.isNotBlank() && endMinutes > startMinutes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isCreating) {
                    OutlinedButton(
                        onClick = {
                            onDelete(editingSlot.id)
                            onDismiss()
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("delete_class_button"),
                        shape = RoundedCornerShape(26.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            AccentDanger.copy(alpha = 0.65f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentDanger)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val cleanCode = subjectCode.trim()
                        val cleanName = subjectName.trim().ifBlank { cleanCode }
                        val cleanTCode = teacherCode.trim().ifBlank {
                            teacherName.trim().take(3).uppercase().ifBlank { "FAC" }
                        }
                        val cleanTName = teacherName.trim().ifBlank { cleanTCode }
                        val cleanSection = section.trim().ifBlank { "C1" }
                        val changedIdentity = editingSlot != null && (
                            cleanCode != editingSlot.subjectCode ||
                                cleanTCode != editingSlot.teacherCode ||
                                cleanSection != editingSlot.section
                            )
                        val computedKey = if (editingSlot == null || changedIdentity) {
                            "$cleanTCode|$cleanSection"
                        } else {
                            editingSlot.optionKey
                        }
                        val markCustom = editingSlot == null || editingSlot.isCustom || changedIdentity

                        onSave(
                            TimetableSlotEntity(
                                id = editingSlot?.id ?: 0L,
                                dayOfWeek = dayOfWeek,
                                startMinutes = startMinutes,
                                endMinutes = endMinutes.coerceAtLeast(startMinutes + 30),
                                subjectCode = cleanCode,
                                subjectName = cleanName,
                                teacherCode = cleanTCode,
                                teacherName = cleanTName,
                                section = cleanSection,
                                optionKey = computedKey,
                                isLab = isLab,
                                isCustom = markCustom
                            )
                        )
                        onDismiss()
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_class_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentLime,
                        contentColor = OnAccentDark
                    )
                ) {
                    Text(
                        text = stringResource(
                            if (isCreating) R.string.action_add_class else R.string.action_save
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeStepperBox(
    label: String,
    minutes: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(PillSurface)
            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Earlier 30 min",
                    tint = AccentPeach,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = DefaultTimetableSeed.formatTime12Hour(minutes),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Later 30 min",
                    tint = AccentLime,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
