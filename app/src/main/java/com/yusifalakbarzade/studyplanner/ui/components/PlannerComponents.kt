package com.yusifalakbarzade.studyplanner.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yusifalakbarzade.studyplanner.R
import com.yusifalakbarzade.studyplanner.model.CategoryFilter
import com.yusifalakbarzade.studyplanner.model.PlannerCategory
import com.yusifalakbarzade.studyplanner.model.PlannerItem
import com.yusifalakbarzade.studyplanner.model.PlannerProgressStats
import com.yusifalakbarzade.studyplanner.model.computeProgressStats
import com.yusifalakbarzade.studyplanner.model.samplePlannerItems
import com.yusifalakbarzade.studyplanner.ui.theme.StudyPlannerTheme
import com.yusifalakbarzade.studyplanner.viewmodel.PlannerUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun getGreetingForCurrentTime(): String =
    when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }

private fun getFormattedTodayDate(): String =
    SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())

@Composable
fun StudyPlannerScreen(
    uiState: PlannerUiState,
    isDarkMode: Boolean,
    onSelectFilter: (CategoryFilter) -> Unit,
    onToggleComplete: (Long) -> Unit,
    onEditItem: (PlannerItem) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onOpenAddDialog: () -> Unit,
    onDismissAddDialog: () -> Unit,
    onAddItem: (title: String, note: String, category: PlannerCategory) -> Unit,
    onDismissEditDialog: () -> Unit,
    onUpdateItem: (itemId: Long, title: String, note: String, category: PlannerCategory) -> Unit,
    onOpenSettings: () -> Unit,
    onDismissSettings: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onRequestClearCompleted: () -> Unit,
    onDismissClearCompleted: () -> Unit,
    onConfirmClearCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember { getGreetingForCurrentTime() }
    val todayDate = remember { getFormattedTodayDate() }
    val haptics = LocalHapticFeedback.current

    val progressStats = remember(uiState.items) {
        computeProgressStats(uiState.items)
    }

    val filteredItems = remember(uiState.items, uiState.selectedFilter) {
        when (uiState.selectedFilter) {
            CategoryFilter.ALL -> uiState.items
            CategoryFilter.STUDY -> uiState.items.filter { it.category == PlannerCategory.STUDY }
            CategoryFilter.HABIT -> uiState.items.filter { it.category == PlannerCategory.HABIT }
            CategoryFilter.MISSION -> uiState.items.filter { it.category == PlannerCategory.MISSION }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddDialog,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = "Add new item"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header", contentType = "header") {
                PlannerHeader(
                    greeting = greeting,
                    formattedDate = todayDate,
                    onOpenSettings = onOpenSettings
                )
            }

            item(key = "progress_card", contentType = "progress_card") {
                DailyProgressCard(stats = progressStats)
            }

            item(key = "filter_chips", contentType = "filter_chips") {
                CategoryFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    stats = progressStats,
                    onFilterSelected = onSelectFilter
                )
            }

            if (filteredItems.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    EmptyPlannerState(selectedFilter = uiState.selectedFilter)
                }
            } else {
                items(
                    items = filteredItems,
                    key = { it.id },
                    contentType = { "planner_item" }
                ) { item ->
                    PlannerItemCard(
                        item = item,
                        onToggleComplete = { onToggleComplete(item.id) },
                        onEdit = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEditItem(item)
                        },
                        onDelete = { onDeleteItem(item.id) }
                    )
                }
            }
        }
    }

    if (uiState.showAddDialog) {
        PlannerItemDialog(
            initialCategory = when (uiState.selectedFilter) {
                CategoryFilter.HABIT -> PlannerCategory.HABIT
                CategoryFilter.MISSION -> PlannerCategory.MISSION
                else -> PlannerCategory.STUDY
            },
            onDismiss = onDismissAddDialog,
            onSave = onAddItem
        )
    }

    uiState.editingItem?.let { target ->
        PlannerItemDialog(
            existingItem = target,
            onDismiss = onDismissEditDialog,
            onSave = { title, note, category ->
                onUpdateItem(target.id, title, note, category)
            }
        )
    }

    if (uiState.showSettingsSheet) {
        SettingsBottomSheet(
            isDarkMode = isDarkMode,
            isDynamicColor = uiState.isDynamicColor,
            isReminderEnabled = uiState.isReminderEnabled,
            reminderHour = uiState.reminderHour,
            reminderMinute = uiState.reminderMinute,
            completedCount = progressStats.completedCount,
            onDarkModeChange = onDarkModeChange,
            onDynamicColorChange = onDynamicColorChange,
            onReminderEnabledChange = onReminderEnabledChange,
            onReminderTimeChange = onReminderTimeChange,
            onClearCompletedClick = onRequestClearCompleted,
            onDismiss = onDismissSettings
        )
    }

    if (uiState.showClearCompletedDialog) {
        ClearCompletedConfirmDialog(
            completedCount = progressStats.completedCount,
            onDismiss = onDismissClearCompleted,
            onConfirm = onConfirmClearCompleted
        )
    }
}

@Composable
fun PlannerHeader(
    greeting: String,
    formattedDate: String,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "HUME · ${formattedDate.uppercase(Locale.getDefault())}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$greeting!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Stay focused on your study goals and daily habits.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        FilledTonalIconButton(onClick = onOpenSettings) {
            Icon(
                painter = painterResource(R.drawable.ic_settings),
                contentDescription = "Open settings"
            )
        }
    }
}

@Composable
fun DailyProgressCard(
    stats: PlannerProgressStats,
    modifier: Modifier = Modifier
) {
    val animatedProgressState = animateFloatAsState(
        targetValue = stats.progress,
        label = "daily_progress"
    )
    val percentage = (stats.progress * 100).toInt()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Daily Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = when {
                            stats.totalCount == 0 -> "No tasks scheduled yet"
                            stats.completedCount == stats.totalCount -> "All ${stats.totalCount} tasks completed!"
                            else -> "${stats.completedCount} of ${stats.totalCount} tasks completed"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }

                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgressState.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round,
                drawStopIndicator = {}
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProgressMiniStat(
                    iconRes = R.drawable.ic_book,
                    label = "Study",
                    value = "${stats.studyCompleted}/${stats.studyTotal}",
                    modifier = Modifier.weight(1f)
                )
                ProgressMiniStat(
                    iconRes = R.drawable.ic_habit,
                    label = "Habit",
                    value = "${stats.habitCompleted}/${stats.habitTotal}",
                    modifier = Modifier.weight(1f)
                )
                ProgressMiniStat(
                    iconRes = R.drawable.ic_mission,
                    label = "Mission",
                    value = "${stats.missionCompleted}/${stats.missionTotal}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProgressMiniStat(
    @DrawableRes iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CategoryFilterRow(
    selectedFilter: CategoryFilter,
    stats: PlannerProgressStats,
    onFilterSelected: (CategoryFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryFilter.entries.forEach { filter ->
            val selected = filter == selectedFilter
            FilterChip(
                selected = selected,
                onClick = { onFilterSelected(filter) },
                label = { Text("${filter.label} (${stats.countFor(filter)})") },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                }
            )
        }
    }
}

@Composable
fun PlannerItemCard(
    item: PlannerItem,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (item.isCompleted) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = if (item.isCompleted) 0.82f else 1f
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onToggleComplete,
                    onLongClick = onEdit,
                    onLongClickLabel = "Edit ${item.title}"
                )
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (item.isCompleted) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                CategoryBadge(category = item.category)
            }

            IconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = "Delete ${item.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@DrawableRes
private fun categoryIconRes(category: PlannerCategory): Int = when (category) {
    PlannerCategory.STUDY -> R.drawable.ic_book
    PlannerCategory.HABIT -> R.drawable.ic_habit
    PlannerCategory.MISSION -> R.drawable.ic_mission
}

@Composable
fun CategoryBadge(
    category: PlannerCategory,
    modifier: Modifier = Modifier
) {
    val containerColor = when (category) {
        PlannerCategory.STUDY -> MaterialTheme.colorScheme.secondaryContainer
        PlannerCategory.HABIT -> MaterialTheme.colorScheme.tertiaryContainer
        PlannerCategory.MISSION -> MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = when (category) {
        PlannerCategory.STUDY -> MaterialTheme.colorScheme.onSecondaryContainer
        PlannerCategory.HABIT -> MaterialTheme.colorScheme.onTertiaryContainer
        PlannerCategory.MISSION -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                painter = painterResource(categoryIconRes(category)),
                contentDescription = null,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyPlannerState(
    selectedFilter: CategoryFilter,
    modifier: Modifier = Modifier
) {
    val message = when (selectedFilter) {
        CategoryFilter.ALL -> "No tasks, habits, or missions yet."
        CategoryFilter.STUDY -> "No study tasks right now."
        CategoryFilter.HABIT -> "No daily habits right now."
        CategoryFilter.MISSION -> "No missions right now."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Tap the + button below to add one.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun PlannerItemDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, note: String, category: PlannerCategory) -> Unit,
    existingItem: PlannerItem? = null,
    initialCategory: PlannerCategory = PlannerCategory.STUDY
) {
    val isEditMode = existingItem != null
    var title by remember(existingItem) { mutableStateOf(existingItem?.title.orEmpty()) }
    var note by remember(existingItem) { mutableStateOf(existingItem?.note.orEmpty()) }
    var category by remember(existingItem) {
        mutableStateOf(existingItem?.category ?: initialCategory)
    }

    val canSubmit = title.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditMode) "Edit Planner Item" else "New Planner Item",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g., Practice calculus problems") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("Add details or a reminder...") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PlannerCategory.entries.forEach { option ->
                        FilterChip(
                            selected = option == category,
                            onClick = { category = option },
                            label = { Text(option.label) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(categoryIconRes(option)),
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (canSubmit) onSave(title.trim(), note.trim(), category) },
                enabled = canSubmit
            ) {
                Text(if (isEditMode) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun formatReminderTime(hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(calendar.time)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(timePickerState.hour, timePickerState.minute)
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TimePicker(state = timePickerState)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    isDarkMode: Boolean,
    isDynamicColor: Boolean,
    isReminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    completedCount: Int,
    onDarkModeChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onClearCompletedClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onReminderEnabledChange(true)
        } else {
            Toast.makeText(
                context,
                "Notification permission is required to enable daily reminders",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            SettingsToggleRow(
                iconRes = R.drawable.ic_dark_mode,
                title = "Dark Mode",
                subtitle = if (isDarkMode) "Dark theme is active" else "Light theme is active",
                checked = isDarkMode,
                onCheckedChange = onDarkModeChange
            )

            SettingsToggleRow(
                iconRes = R.drawable.ic_palette,
                title = "Dynamic Color (Wallpaper Theme)",
                subtitle = when {
                    !supportsDynamicColor -> "Requires Android 12 or higher"
                    isDynamicColor -> "Adapts to your device wallpaper"
                    else -> "Using Hume static theme"
                },
                checked = isDynamicColor && supportsDynamicColor,
                enabled = supportsDynamicColor,
                onCheckedChange = onDynamicColorChange
            )

            HorizontalDivider()

            Text(
                text = "Daily Reminder",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column {
                    SettingsToggleRow(
                        iconRes = R.drawable.ic_notification,
                        title = "Enable Daily Reminder",
                        subtitle = if (isReminderEnabled) "Daily check-in active" else "Notifications disabled",
                        checked = isReminderEnabled,
                        onCheckedChange = { newChecked ->
                            if (newChecked) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onReminderEnabledChange(true)
                                }
                            } else {
                                onReminderEnabledChange(false)
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showTimePicker = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_time),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reminder Time",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatReminderTime(reminderHour, reminderMinute),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (showTimePicker) {
                ReminderTimePickerDialog(
                    initialHour = reminderHour,
                    initialMinute = reminderMinute,
                    onDismiss = { showTimePicker = false },
                    onConfirm = { hour, minute ->
                        showTimePicker = false
                        onReminderTimeChange(hour, minute)
                    }
                )
            }

            HorizontalDivider()

            Text(
                text = "Task Maintenance",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = onClearCompletedClick,
                enabled = completedCount > 0,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (completedCount > 0) {
                        "Clear Completed Tasks ($completedCount)"
                    } else {
                        "Clear Completed Tasks"
                    }
                )
            }

            HorizontalDivider()

            Text(
                text = "Contact & Feedback",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column {
                    ContactItemRow(
                        iconRes = R.drawable.ic_github,
                        title = "Send Feedback",
                        subtitle = "Report bugs or suggest features on GitHub",
                        onClick = {
                            try {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/nixr0m/Hume-Android/issues")
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    ContactItemRow(
                        iconRes = R.drawable.ic_email,
                        title = "Email Developer",
                        subtitle = "yusifelekberzade09@gmail.com",
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:yusifelekberzade09@gmail.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "Hume App — Feedback")
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open email client", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    ContactItemRow(
                        iconRes = R.drawable.ic_instagram,
                        title = "Instagram",
                        subtitle = "@yusf.docx",
                        onClick = {
                            try {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.instagram.com/yusf.docx/")
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Hume v1.1.0 by Yusif Alakbarzade",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun ContactItemRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .alpha(if (enabled) 1f else 0.5f)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
fun ClearCompletedConfirmDialog(
    completedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val itemWord = if (completedCount == 1) "item" else "items"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Clear Completed Tasks?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = "This will permanently remove $completedCount completed $itemWord from your list.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Clear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun StudyPlannerScreenPreview() {
    StudyPlannerTheme(darkTheme = false, dynamicColor = false) {
        StudyPlannerScreen(
            uiState = PlannerUiState(items = samplePlannerItems()),
            isDarkMode = false,
            onSelectFilter = {},
            onToggleComplete = {},
            onEditItem = {},
            onDeleteItem = {},
            onOpenAddDialog = {},
            onDismissAddDialog = {},
            onAddItem = { _, _, _ -> },
            onDismissEditDialog = {},
            onUpdateItem = { _, _, _, _ -> },
            onOpenSettings = {},
            onDismissSettings = {},
            onDarkModeChange = {},
            onDynamicColorChange = {},
            onReminderEnabledChange = {},
            onReminderTimeChange = { _, _ -> },
            onRequestClearCompleted = {},
            onDismissClearCompleted = {},
            onConfirmClearCompleted = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun StudyPlannerScreenDarkPreview() {
    StudyPlannerTheme(darkTheme = true, dynamicColor = false) {
        StudyPlannerScreen(
            uiState = PlannerUiState(items = samplePlannerItems()),
            isDarkMode = true,
            onSelectFilter = {},
            onToggleComplete = {},
            onEditItem = {},
            onDeleteItem = {},
            onOpenAddDialog = {},
            onDismissAddDialog = {},
            onAddItem = { _, _, _ -> },
            onDismissEditDialog = {},
            onUpdateItem = { _, _, _, _ -> },
            onOpenSettings = {},
            onDismissSettings = {},
            onDarkModeChange = {},
            onDynamicColorChange = {},
            onReminderEnabledChange = {},
            onReminderTimeChange = { _, _ -> },
            onRequestClearCompleted = {},
            onDismissClearCompleted = {},
            onConfirmClearCompleted = {}
        )
    }
}
