package com.betafy.feature.search.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.betafy.feature.search.domain.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    model: SearchViewModel,
    uid: String,
    open: (PublicProfile) -> Unit,
    openProfileTab: () -> Unit
) {
    LaunchedEffect(uid) { model.load(uid) }
    val catalog = model.catalog
    val mode = model.mode
    val isReader = mode == SearchMode.READERS
    val showPeople = mode != SearchMode.BOOKS
    val bothRoles = mode == SearchMode.ALL || mode == SearchMode.PEOPLE
    val showBooks = mode == SearchMode.ALL || mode == SearchMode.BOOKS
    val filters = model.filters
    val active = if (mode == SearchMode.READERS || mode == SearchMode.AUTHORS) filterLabels(filters, catalog) else emptyList()
    val cards = remember(catalog, mode, model.role, model.appliedQuery, filters, model.sort) {
        val people = catalog?.profiles.orEmpty()
        if (bothRoles) {
            SearchRole.entries.flatMap { role ->
                filterProfiles(people, role, model.appliedQuery, SearchFilters(), SearchSort.NAME)
            }.distinctBy { it.uid }.sortedBy { it.name.lowercase() }
        } else {
            filterProfiles(people, model.role, model.appliedQuery, filters, model.sort)
        }
    }
    val books = remember(catalog, model.appliedQuery) {
        filterBooks(catalog?.books.orEmpty(), model.appliedQuery)
    }
    val list = rememberLazyListState()
    LaunchedEffect(mode, model.role, model.appliedQuery, filters, model.sort) { list.scrollToItem(0) }
    var showFilters by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    val openCard: (PublicProfile) -> Unit = { if (it.uid == uid) openProfileTab() else open(it) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (catalog != null && !model.bannerDismissed && catalog.profiles.none { it.uid == uid }) {
            Card {
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Создайте профиль, чтобы вас могли найти")
                        TextButton(onClick = openProfileTab) { Text("Создать профиль") }
                    }
                    TextButton(onClick = model::dismissBanner) { Text("Закрыть") }
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(SearchMode.entries) { option ->
                FilterChip(
                    selected = mode == option,
                    onClick = { model.changeMode(option) },
                    label = { Text(option.label, maxLines = 1) }
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = model.query, onValueChange = model::changeQuery,
                label = { Text("@username или название книги") }, singleLine = true,
                trailingIcon = if (model.query.isNotEmpty()) {
                    { TextButton(onClick = { model.changeQuery("") }) { Text("×") } }
                } else null,
                modifier = Modifier.weight(1f)
            )
            if (mode == SearchMode.READERS || mode == SearchMode.AUTHORS) FilledTonalButton(onClick = { showFilters = true }) {
                Text(if (active.isEmpty()) "Фильтры" else "Фильтры · ${active.size}")
            }
        }
        if (isReader) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(filters.availableOnly, { model.setFilters(filters.copy(availableOnly = !filters.availableOnly)) },
                        { Text("Свободны") })
                }
                items(cooperationLabels) { label ->
                    FilterChip(label in filters.cooperation,
                        { model.setFilters(filters.copy(cooperation = filters.cooperation.toggle(label))) },
                        { Text(label.replaceFirstChar(Char::uppercaseChar)) })
                }
            }
        }
        if (active.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(active) { (label, updated) ->
                    AssistChip(onClick = { model.setFilters(updated) }, label = { Text("$label ×") })
                }
                item { TextButton(onClick = { model.setFilters(SearchFilters()) }) { Text("Сбросить всё") } }
            }
        }
        PullToRefreshBox(
            isRefreshing = catalog != null && model.loading,
            onRefresh = { model.load(uid, refresh = true) },
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(state = list, modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (catalog == null && model.loading) {
                    items(4) { Surface(Modifier.fillMaxWidth().height(140.dp), MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer) {} }
                } else if (model.error != null) {
                    item {
                        Text(model.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                        Button(onClick = { model.load(uid, refresh = true) }) { Text("Повторить") }
                    }
                } else if (catalog != null) {
                    if (isReader && model.query.isBlank() && active.isEmpty()) {
                        val available = cards.filter { it.available }.take(10)
                        if (available.isNotEmpty()) item {
                            Text("Свободны сейчас", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(available, key = { it.uid }) { card ->
                                    OutlinedCard(onClick = { openCard(card) }, modifier = Modifier.size(140.dp, 120.dp)) {
                                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            SearchAvatar(card, 32)
                                            Text(card.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(card.genres.values.firstOrNull().orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                        val popular = cards.flatMap { it.genres.keys }.groupingBy { it }.eachCount()
                            .entries.sortedByDescending { it.value }.take(8)
                        if (popular.isNotEmpty()) item {
                            Text("Популярные жанры", style = MaterialTheme.typography.titleMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(popular) { entry ->
                                    AssistChip(onClick = { model.setFilters(filters.copy(genres = setOf(entry.key))) },
                                        label = { Text("${catalog.genres[entry.key] ?: entry.key} · ${entry.value}") })
                                }
                            }
                        }
                    }
                    if (showPeople) item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${when (mode) { SearchMode.ALL, SearchMode.PEOPLE -> "Люди"; SearchMode.READERS -> "Все ридеры"; else -> "Все авторы" }} · ${cards.size}",
                                modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            if (!bothRoles) Box {
                                TextButton(onClick = { showSort = true }) { Text(sortLabel(model.sort)) }
                                DropdownMenu(expanded = showSort, onDismissRequest = { showSort = false }) {
                                    (if (isReader) SearchSort.entries else listOf(SearchSort.NAME)).forEach { sort ->
                                        DropdownMenuItem(text = { Text(sortLabel(sort)) }, onClick = {
                                            model.setSort(sort); showSort = false
                                        })
                                    }
                                }
                            }
                        }
                    }
                    if (showPeople && cards.isEmpty()) item {
                        if (!bothRoles && catalog.profiles.none { it.role == model.role }) {
                            Text(if (isReader) "Пока нет ридеров" else "Пока нет авторов")
                        } else {
                            Text("Никого не нашли", style = MaterialTheme.typography.titleMedium)
                            Text("Ослабьте фильтры или измените запрос")
                            TextButton(onClick = {
                                if (bothRoles) model.changeQuery("") else model.setFilters(SearchFilters())
                            }) { Text(if (bothRoles) "Очистить поиск" else "Сбросить фильтры") }
                        }
                    }
                    if (showPeople) items(cards.take(model.visibleCount), key = { "${it.role}:${it.uid}" }) { card ->
                        if (bothRoles) {
                            OutlinedCard(onClick = { openCard(card) }, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SearchAvatar(card, 44)
                                    Column(Modifier.weight(1f)) {
                                        Text(card.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (card.username.isNotBlank()) {
                                            Text("@${card.username}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    if (card.uid == uid) Text("Это вы", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        } else {
                            SearchCard(card, card.uid == uid) { openCard(card) }
                        }
                    }
                    if (showPeople && cards.size > model.visibleCount) item {
                        OutlinedButton(onClick = model::showMore, modifier = Modifier.fillMaxWidth()) { Text("Показать ещё") }
                    }
                    if (showBooks) {
                        item { Text("Книги · ${books.size}", style = MaterialTheme.typography.titleMedium) }
                        if (books.isEmpty()) item { Text("Книги не найдены") }
                        items(books.take(model.visibleBooks), key = { "book:${it.id}" }) { book ->
                            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(book.title, style = MaterialTheme.typography.titleMedium)
                                    Text(listOf(book.author, book.language, "${book.wordCount} слов")
                                        .filter(String::isNotBlank).joinToString(" · "))
                                    if (book.genres.isNotEmpty()) Text(book.genres.joinToString(", "))
                                    if (book.description.isNotBlank()) Text(book.description, maxLines = 2,
                                        overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        if (books.size > model.visibleBooks) item {
                            OutlinedButton(onClick = model::showMoreBooks, modifier = Modifier.fillMaxWidth()) {
                                Text("Показать ещё книги")
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
    if (showFilters) SearchFiltersSheet(model, catalog, onClose = { showFilters = false })
}

private fun sortLabel(sort: SearchSort): String = when (sort) {
    SearchSort.AVAILABLE_FIRST -> "Сначала свободные"
    SearchSort.NAME -> "По имени А–Я"
    SearchSort.WORDS_DESC -> "По объёму: больше"
}
