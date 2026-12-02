package com.betafy.feature.search.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betafy.feature.search.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SearchMode(val label: String) {
    ALL("Все"), PEOPLE("Люди"), READERS("Ридеры"), AUTHORS("Авторы"), BOOKS("Книги")
}

@HiltViewModel
class SearchViewModel @Inject constructor(private val repository: SearchRepository) : ViewModel() {
    var catalog by mutableStateOf<SearchCatalog?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var mode by mutableStateOf(SearchMode.ALL)
        private set
    var visibleBooks by mutableStateOf(20)
        private set
    var role by mutableStateOf(SearchRole.READER)
        private set
    var query by mutableStateOf("")
        private set
    var appliedQuery by mutableStateOf("")
        private set
    var readerSort by mutableStateOf(SearchSort.AVAILABLE_FIRST)
        private set
    var visibleCount by mutableStateOf(20)
        private set
    var bannerDismissed by mutableStateOf(false)
        private set
    private var filtersByRole by mutableStateOf(emptyMap<SearchRole, SearchFilters>())
    private var queryJob: Job? = null
    private var loadJob: Job? = null
    private var owner: String? = null

    val filters: SearchFilters get() = filtersByRole[role] ?: SearchFilters()
    val sort: SearchSort get() = if (role == SearchRole.READER) readerSort else SearchSort.NAME

    fun load(uid: String, refresh: Boolean = false) {
        if (owner == uid && (!refresh || loading)) return
        val initial = owner != uid || catalog == null
        owner = uid
        loadJob?.cancel()
        loading = true
        error = null
        loadJob = viewModelScope.launch {
            repository.loadCatalog().onSuccess { result ->
                catalog = result
                if (initial) {
                    val own = result.profiles.filter { it.uid == uid }
                    role = if (own.any { it.role == SearchRole.READER } &&
                        own.none { it.role == SearchRole.AUTHOR }) SearchRole.AUTHOR else SearchRole.READER
                }
                visibleCount = 20
            }.onFailure { error = it.message ?: "Не удалось загрузить данные" }
            loading = false
        }
    }

    fun changeMode(value: SearchMode) {
        mode = value
        if (value == SearchMode.READERS) role = SearchRole.READER
        if (value == SearchMode.AUTHORS) role = SearchRole.AUTHOR
        visibleCount = 20
        visibleBooks = 20
    }
    fun showMoreBooks() { visibleBooks += 20 }
    fun setFilters(value: SearchFilters) {
        filtersByRole = filtersByRole + (role to value)
        visibleCount = 20
    }
    fun setSort(value: SearchSort) { readerSort = value; visibleCount = 20 }
    fun dismissBanner() { bannerDismissed = true }
    fun showMore() { visibleCount += 20 }

    fun changeQuery(value: String) {
        query = value
        queryJob?.cancel()
        queryJob = viewModelScope.launch {
            delay(300)
            appliedQuery = value
            visibleCount = 20
            visibleBooks = 20
        }
    }

    suspend fun loadProfile(role: SearchRole, uid: String): Result<PublicProfile?> =
        repository.loadProfile(role, uid)
}
