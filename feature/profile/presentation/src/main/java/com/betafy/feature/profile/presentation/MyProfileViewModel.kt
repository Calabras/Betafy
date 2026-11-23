package com.betafy.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.profile.domain.model.MyProfile
import com.betafy.feature.profile.domain.repository.MyProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyProfileUiState(
    val isLoading: Boolean = true,
    val profile: MyProfile? = null,
    val error: String? = null
)

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val repository: MyProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MyProfileUiState())
    val state: StateFlow<MyProfileUiState> = _state.asStateFlow()

    private var job: Job? = null

    fun refresh() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            _state.update { it.copy(isLoading = it.profile == null, error = null) }
            repository.loadMyProfile()
                .onSuccess { profile ->
                    _state.value = MyProfileUiState(isLoading = false, profile = profile)
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "Не удалось загрузить профиль")
                    }
                }
        }
    }
}