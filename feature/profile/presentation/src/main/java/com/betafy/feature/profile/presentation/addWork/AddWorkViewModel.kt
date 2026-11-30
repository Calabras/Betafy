package com.betafy.feature.profile.presentation.addWork

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.profile.domain.AddWorkUseCase
import com.betafy.feature.profile.domain.GetGenresUseCase
import com.betafy.feature.profile.domain.model.Genre
import com.betafy.feature.profile.domain.model.NewWork
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddWorkUiState(
    val title: String = "",
    val description: String = "",
    val wordCount: String = "",
    val language: String = "",
    val status: String = "",
    val genres: List<Genre> = emptyList(),
    val selectedGenreIds: Set<String> = emptySet(),
    val isGenresLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class AddWorkViewModel @Inject constructor(
    private val addWork: AddWorkUseCase,
    private val getGenres: GetGenresUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AddWorkUiState())
    val state: StateFlow<AddWorkUiState> = _state.asStateFlow()

    init {
        loadGenres()
    }

    fun loadGenres() {
        _state.update { it.copy(isGenresLoading = true) }
        viewModelScope.launch {
            getGenres()
                .onSuccess { list ->
                    _state.update { it.copy(genres = list, isGenresLoading = false) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isGenresLoading = false, error = e.message ?: "Не удалось загрузить жанры")
                    }
                }
        }
    }

    fun onTitleChange(v: String) = _state.update { it.copy(title = v.take(MAX_TITLE), error = null) }
    fun onDescriptionChange(v: String) = _state.update { it.copy(description = v, error = null) }
    fun onWordCountChange(v: String) =
        _state.update { it.copy(wordCount = v.filter(Char::isDigit).take(9), error = null) }
    fun onLanguageChange(v: String) = _state.update { it.copy(language = v, error = null) }
    fun onStatusChange(v: String) = _state.update { it.copy(status = v, error = null) }

    fun toggleGenre(id: String) = _state.update {
        val s = it.selectedGenreIds
        it.copy(selectedGenreIds = if (id in s) s - id else s + id, error = null)
    }

    fun save() {
        val s = _state.value
        if (s.isSaving) return
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            addWork(
                NewWork(
                    title = s.title,
                    description = s.description,
                    wordCount = s.wordCount.toIntOrNull() ?: 0,
                    language = s.language,
                    status = s.status,
                    genreIds = s.selectedGenreIds.toList()
                )
            )
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(isSaving = false, error = e.message ?: "Не удалось сохранить книгу")
                    }
                }
        }
    }

    private companion object {
        const val MAX_TITLE = 255
    }
}
