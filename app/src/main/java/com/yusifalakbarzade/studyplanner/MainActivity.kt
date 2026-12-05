package com.yusifalakbarzade.studyplanner

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelProvider
import com.yusifalakbarzade.studyplanner.ui.components.StudyPlannerScreen
import com.yusifalakbarzade.studyplanner.ui.theme.StudyPlannerTheme
import com.yusifalakbarzade.studyplanner.viewmodel.PlannerViewModel

class MainActivity : ComponentActivity() {

    private val plannerViewModel: PlannerViewModel by lazy {
        ViewModelProvider(this)[PlannerViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by plannerViewModel.uiState.collectAsState()
            val systemDarkTheme = isSystemInDarkTheme()
            val isDarkMode = uiState.isDarkMode ?: systemDarkTheme
            val appliedDarkMode = remember { arrayOf<Boolean?>(null) }

            SideEffect {
                if (appliedDarkMode[0] != isDarkMode) {
                    appliedDarkMode[0] = isDarkMode
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(
                            AndroidColor.TRANSPARENT,
                            AndroidColor.TRANSPARENT
                        ) { isDarkMode },
                        navigationBarStyle = SystemBarStyle.auto(
                            lightScrim = AndroidColor.argb(0xe6, 0xFF, 0xFF, 0xFF),
                            darkScrim = AndroidColor.argb(0x80, 0x1b, 0x1b, 0x1b)
                        ) { isDarkMode }
                    )
                }
            }

            StudyPlannerTheme(
                darkTheme = isDarkMode,
                dynamicColor = uiState.isDynamicColor
            ) {
                StudyPlannerScreen(
                    uiState = uiState,
                    isDarkMode = isDarkMode,
                    onSelectFilter = plannerViewModel::selectFilter,
                    onToggleComplete = plannerViewModel::toggleItemComplete,
                    onEditItem = plannerViewModel::startEditingItem,
                    onDeleteItem = plannerViewModel::deleteItem,
                    onOpenAddDialog = plannerViewModel::openAddDialog,
                    onDismissAddDialog = plannerViewModel::dismissAddDialog,
                    onAddItem = plannerViewModel::addItem,
                    onDismissEditDialog = plannerViewModel::dismissEditDialog,
                    onUpdateItem = plannerViewModel::updateItem,
                    onOpenSettings = plannerViewModel::openSettingsSheet,
                    onDismissSettings = plannerViewModel::dismissSettingsSheet,
                    onDarkModeChange = plannerViewModel::setDarkMode,
                    onDynamicColorChange = plannerViewModel::setDynamicColor,
                    onReminderEnabledChange = plannerViewModel::setReminderEnabled,
                    onReminderTimeChange = plannerViewModel::setReminderTime,
                    onRequestClearCompleted = plannerViewModel::requestClearCompleted,
                    onDismissClearCompleted = plannerViewModel::dismissClearCompletedDialog,
                    onConfirmClearCompleted = plannerViewModel::clearCompletedItems
                )
            }
        }
    }
}
