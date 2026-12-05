package com.yusifalakbarzade.studyplanner.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yusifalakbarzade.studyplanner.data.PlannerDatabase
import com.yusifalakbarzade.studyplanner.data.SettingsRepository
import com.yusifalakbarzade.studyplanner.model.CategoryFilter
import com.yusifalakbarzade.studyplanner.model.PlannerCategory
import com.yusifalakbarzade.studyplanner.model.PlannerItem
import com.yusifalakbarzade.studyplanner.model.samplePlannerItems
import com.yusifalakbarzade.studyplanner.receiver.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class PlannerUiState(
    val items: List<PlannerItem> = emptyList(),
    val selectedFilter: CategoryFilter = CategoryFilter.ALL,
    val isDarkMode: Boolean? = null,
    val isDynamicColor: Boolean = true,
    val isReminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val showAddDialog: Boolean = false,
    val editingItem: PlannerItem? = null,
    val showSettingsSheet: Boolean = false,
    val showClearCompletedDialog: Boolean = false,
)

private data class LocalUiState(
    val selectedFilter: CategoryFilter = CategoryFilter.ALL,
    val showAddDialog: Boolean = false,
    val editingItem: PlannerItem? = null,
    val showSettingsSheet: Boolean = false,
    val showClearCompletedDialog: Boolean = false,
)

class PlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val plannerDao = PlannerDatabase.getInstance(application).plannerDao()
    private val settingsRepository = SettingsRepository(application)
    private val localUiState = MutableStateFlow(LocalUiState())

    val uiState: StateFlow<PlannerUiState> = combine(
        plannerDao.getAllItems().flowOn(Dispatchers.IO),
        settingsRepository.settingsFlow,
        localUiState,
    ) { items, settings, local ->
        PlannerUiState(
            items = items,
            selectedFilter = local.selectedFilter,
            isDarkMode = settings.isDarkMode,
            isDynamicColor = settings.isDynamicColor,
            isReminderEnabled = settings.isReminderEnabled,
            reminderHour = settings.reminderHour,
            reminderMinute = settings.reminderMinute,
            showAddDialog = local.showAddDialog,
            editingItem = local.editingItem,
            showSettingsSheet = local.showSettingsSheet,
            showClearCompletedDialog = local.showClearCompletedDialog,
        )
    }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PlannerUiState(),
        )

    init {
        seedStarterItemsIfNeeded()
        syncReminderSchedule()
    }

    private fun seedStarterItemsIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!settingsRepository.hasSeededStarterItems()) {
                if (plannerDao.getItemCount() == 0) {
                    val starterItems = samplePlannerItems()
                        .reversed()
                        .map { it.copy(id = 0L) }
                    plannerDao.insertAll(starterItems)
                }
                settingsRepository.markStarterItemsSeeded()
            }
        }
    }

    private fun syncReminderSchedule() {
        viewModelScope.launch(Dispatchers.IO) {
            val (isEnabled, hour, minute) = settingsRepository.getReminderSettings()
            if (isEnabled) {
                ReminderScheduler.scheduleDailyReminder(getApplication(), hour, minute)
            }
        }
    }

    fun selectFilter(filter: CategoryFilter) {
        localUiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleItemComplete(itemId: Long) {
        val current = uiState.value.items.firstOrNull { it.id == itemId } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            plannerDao.update(current.copy(isCompleted = !current.isCompleted))
        }
    }

    fun addItem(title: String, note: String, category: PlannerCategory) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return

        localUiState.update { it.copy(showAddDialog = false) }
        viewModelScope.launch(Dispatchers.IO) {
            plannerDao.insert(
                PlannerItem(
                    title = trimmedTitle,
                    note = note.trim(),
                    category = category,
                )
            )
        }
    }

    fun updateItem(itemId: Long, title: String, note: String, category: PlannerCategory) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return

        val existing = uiState.value.items.firstOrNull { it.id == itemId }
            ?: localUiState.value.editingItem?.takeIf { it.id == itemId }
            ?: return

        localUiState.update { it.copy(editingItem = null) }
        viewModelScope.launch(Dispatchers.IO) {
            plannerDao.update(
                existing.copy(
                    title = trimmedTitle,
                    note = note.trim(),
                    category = category,
                )
            )
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            plannerDao.deleteById(itemId)
        }
    }

    fun clearCompletedItems() {
        localUiState.update {
            it.copy(
                showClearCompletedDialog = false,
                showSettingsSheet = false,
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            plannerDao.deleteCompleted()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.setDarkMode(enabled)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.setDynamicColor(enabled)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.setReminderEnabled(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                val (_, hour, minute) = settingsRepository.getReminderSettings()
                ReminderScheduler.scheduleDailyReminder(app, hour, minute)
            } else {
                ReminderScheduler.cancelReminder(app)
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepository.setReminderTime(hour, minute)
            val (isEnabled, _, _) = settingsRepository.getReminderSettings()
            if (isEnabled) {
                val app = getApplication<Application>()
                ReminderScheduler.scheduleDailyReminder(app, hour, minute)
            }
        }
    }

    fun openAddDialog() {
        localUiState.update { it.copy(showAddDialog = true) }
    }

    fun dismissAddDialog() {
        localUiState.update { it.copy(showAddDialog = false) }
    }

    fun startEditingItem(item: PlannerItem) {
        localUiState.update { it.copy(editingItem = item) }
    }

    fun dismissEditDialog() {
        localUiState.update { it.copy(editingItem = null) }
    }

    fun openSettingsSheet() {
        localUiState.update { it.copy(showSettingsSheet = true) }
    }

    fun dismissSettingsSheet() {
        localUiState.update { it.copy(showSettingsSheet = false) }
    }

    fun requestClearCompleted() {
        localUiState.update { it.copy(showClearCompletedDialog = true) }
    }

    fun dismissClearCompletedDialog() {
        localUiState.update { it.copy(showClearCompletedDialog = false) }
    }
}
