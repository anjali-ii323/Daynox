package com.example.daywell.ui.screens.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.daywell.data.repository.ActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddActivityUiState(
    val name: String = "",
    val description: String = "",
    val category: String = "Personal Growth",
    val iconName: String = "routine",
    val isCustomIconManuallySet: Boolean = false,
    val targetDaysPerWeek: Int = 7,
    val scheduledDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AddActivityViewModel @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddActivityUiState())
    val uiState = _uiState.asStateFlow()

    private val _onSuccess = MutableSharedFlow<Long>()
    val onSuccess = _onSuccess.asSharedFlow()

    fun onNameChange(name: String) {
        _uiState.update { state ->
            val updatedIcon = if (!state.isCustomIconManuallySet) {
                com.example.daywell.util.ActivityIcons.resolveHabitIcon(name)
            } else {
                state.iconName
            }
            state.copy(name = name, iconName = updatedIcon, errorMessage = null)
        }
    }

    fun onDescriptionChange(desc: String) {
        _uiState.update { it.copy(description = desc) }
    }

    fun onCategoryChange(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun onIconChange(iconName: String, isManual: Boolean = true) {
        _uiState.update { it.copy(iconName = iconName, isCustomIconManuallySet = isManual) }
    }

    fun onTargetDaysChange(target: Int) {
        _uiState.update { it.copy(targetDaysPerWeek = target.coerceIn(1, 7)) }
    }

    fun toggleDay(day: Int) {
        _uiState.update { state ->
            val updated = if (state.scheduledDays.contains(day)) {
                if (state.scheduledDays.size > 1) state.scheduledDays - day else state.scheduledDays
            } else {
                state.scheduledDays + day
            }
            state.copy(scheduledDays = updated, targetDaysPerWeek = updated.size)
        }
    }

    fun saveActivity() {
        val name = _uiState.value.name.trim()
        if (name.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter an activity name.") }
            return
        }

        val formattedName = com.example.daywell.util.HabitTitleFormatter.formatTitle(name)

        viewModelScope.launch {
            if (activityRepository.doesActivityExist(formattedName)) {
                _uiState.update { it.copy(errorMessage = "This practice already exists.") }
                return@launch
            }
            _uiState.update { it.copy(isSaving = true) }
            try {
                val newId = activityRepository.createActivity(
                    name = formattedName,
                    description = _uiState.value.description,
                    targetDaysPerWeek = _uiState.value.targetDaysPerWeek,
                    scheduledDays = _uiState.value.scheduledDays,
                    category = _uiState.value.category,
                    iconName = _uiState.value.iconName
                )
                _onSuccess.emit(newId)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = "Failed to create activity.") }
            }
        }
    }
}
