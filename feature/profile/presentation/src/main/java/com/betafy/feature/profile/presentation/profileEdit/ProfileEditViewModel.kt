package com.betafy.feature.profile.presentation.profileEdit

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.profile.domain.model.FeedbackType
import com.betafy.feature.profile.domain.model.Genre
import com.betafy.feature.profile.domain.repository.MyProfileRepository
import com.betafy.feature.profile.domain.repository.ProfileDeleteRepository
import com.betafy.feature.profile.domain.repository.ProfileRepository
import com.betafy.feature.profile.presentation.ProfileKind
import com.betafy.feature.profile.presentation.ProfileRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val myProfileRepository: MyProfileRepository,
    private val repository: ProfileRepository,
    private val deleteRepository: ProfileDeleteRepository
) : ViewModel() {

    private val kind: ProfileKind =
        ProfileKind.valueOf(savedStateHandle.get<String>(ProfileRoutes.ARG_KIND) ?: ProfileKind.READER.name)
    private val edit: Boolean = savedStateHandle.get<Boolean>(ProfileRoutes.ARG_EDIT) ?: false

    private val _state = MutableStateFlow(ProfileEditUiState(kind = kind, isEditing = edit))
    val state: StateFlow<ProfileEditUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val uid = myProfileRepository.currentUserId()
            if (uid.isNullOrBlank()) {
                _state.update { it.copy(isLoading = false, error = "Нужно войти в аккаунт") }
                return@launch
            }
            _state.update { it.copy(isLoading = true, userId = uid, error = null) }

            var genres = emptyList<Genre>()
            var types = emptyList<FeedbackType>()

            if (kind == ProfileKind.READER) {
                repository.getGenres()
                    .onSuccess {
                        genres = it
                        Log.d("GenresDebug", "loaded=${it.size}: ${it.joinToString { g -> "${g.id}=${g.name}" }}")
                    }
                    .onFailure { e ->
                        Log.e("GenresDebug", "getGenres failed", e)
                        _state.update { it.copy(error = e.message) }
                    }
                repository.getFeedbackTypes()
                    .onSuccess { types = it }
                    .onFailure { e -> _state.update { it.copy(error = e.message) } }
            }

            if (!edit) {
                _state.update {
                    it.copy(genres = genres, feedbackTypes = types, isLoading = false, loaded = true)
                }
                return@launch
            }

            myProfileRepository.loadMyProfile()
                .onSuccess { my ->
                    _state.update { s ->
                        val base = s.copy(
                            userId = my.user.uid,
                            genres = genres,
                            feedbackTypes = types,
                            isLoading = false,
                            loaded = true,
                            error = null
                        )
                        when (kind) {
                            ProfileKind.READER -> my.reader?.let { r ->
                                base.copy(
                                    bio = r.bio,
                                    experienceLevel = r.experienceLevel,
                                    preferredLanguage = r.preferredLanguage,
                                    maxWordCount = r.maxWordCount?.toString().orEmpty(),
                                    isAvailable = r.isAvailable,
                                    cooperationType = r.cooperationType,
                                    price = r.price?.let { p ->
                                        if (p % 1.0 == 0.0) p.toLong().toString() else p.toString()
                                    }.orEmpty(),
                                    selectedGenreIds = r.genreIds.toSet(),
                                    selectedFeedbackTypeIds = r.feedbackTypeIds.toSet()
                                )
                            } ?: base.copy(error = "Профиль ридера не найден")

                            ProfileKind.WRITER -> my.writer?.let { w ->
                                base.copy(
                                    bio = w.bio,
                                    experienceLevel = w.experienceLevel,
                                    preferredLanguage = w.preferredLanguage
                                )
                            } ?: base.copy(error = "Профиль писателя не найден")
                        }
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "Не удалось загрузить профиль")
                    }
                }
        }
    }

    fun onBioChange(v: String) = _state.update { it.copy(bio = v, error = null) }
    fun onExperienceChange(v: String) = _state.update { it.copy(experienceLevel = v, error = null) }
    fun onLanguageChange(v: String) = _state.update { it.copy(preferredLanguage = v, error = null) }
    fun onMaxWordCountChange(v: String) =
        _state.update { it.copy(maxWordCount = v.filter(Char::isDigit), error = null) }
    fun onAvailableChange(v: Boolean) = _state.update { it.copy(isAvailable = v) }
    fun onCooperationChange(v: String) = _state.update { it.copy(cooperationType = v, error = null) }
    fun onPriceChange(v: String) = _state.update { it.copy(price = v, error = null) }

    fun toggleGenre(id: String) = _state.update {
        val s = it.selectedGenreIds
        it.copy(selectedGenreIds = if (id in s) s - id else s + id, error = null)
    }

    fun toggleFeedbackType(id: String) = _state.update {
        val s = it.selectedFeedbackTypeIds
        it.copy(selectedFeedbackTypeIds = if (id in s) s - id else s + id, error = null)
    }

    fun save() {
        val s = _state.value
        if (s.isSaving || s.isDeleting) return
        s.inputProblem()?.let { problem ->
            _state.update { it.copy(error = problem) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            // При создании проверяем, что профиль ещё не существует
            if (!s.isEditing) {
                val exists = when (s.kind) {
                    ProfileKind.READER -> repository.getReaderProfile(s.userId).getOrNull() != null
                    ProfileKind.WRITER -> repository.getWriterProfile(s.userId).getOrNull() != null
                }
                if (exists) {
                    _state.update {
                        it.copy(isSaving = false, alreadyExists = true, error = "Такой профиль уже создан")
                    }
                    return@launch
                }
            }

            val result = when (s.kind) {
                ProfileKind.READER -> repository.saveReaderProfile(s.toReader())
                ProfileKind.WRITER -> repository.saveWriterProfile(s.toWriter())
            }
            result
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(isSaving = false, error = e.message ?: "Не удалось сохранить")
                    }
                }
        }
    }

    fun delete() {
        val s = _state.value
        if (!s.isEditing || s.isSaving || s.isDeleting) return

        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true, error = null) }

            val result = when (s.kind) {
                ProfileKind.READER -> deleteRepository.deleteReader()
                ProfileKind.WRITER -> deleteRepository.deleteWriter()
            }
            result
                .onSuccess { _state.update { it.copy(isDeleting = false, deleted = true) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(isDeleting = false, error = e.message ?: "Не удалось удалить профиль")
                    }
                }
        }
    }
}