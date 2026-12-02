package com.betafy.feature.search.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.betafy.betafyapp.core.uikit.components.GenreOption
import com.betafy.betafyapp.core.uikit.components.GenrePickerSheet
import com.betafy.betafyapp.core.uikit.components.InfoRow
import com.betafy.betafyapp.core.uikit.components.LetterAvatar
import com.betafy.betafyapp.core.uikit.components.ProfileHero
import com.betafy.betafyapp.core.uikit.components.ProfileSection
import com.betafy.betafyapp.core.uikit.components.TagRow
import com.betafy.betafyapp.core.uikit.theme.brandColors
import com.betafy.betafyapp.core.uikit.theme.extendedColors
import com.betafy.feature.search.domain.*
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

internal val cooperationLabels = listOf("бартер", "бесплатно", "платно")
internal fun Set<String>.toggle(value: String): Set<String> = if (value in this) this - value else this + value

internal fun filterLabels(filters: SearchFilters, catalog: SearchCatalog?): List<Pair<String, SearchFilters>> = buildList {
    filters.genres.forEach { add((catalog?.genres?.get(it) ?: it) to filters.copy(genres = filters.genres - it)) }
    filters.competencies.forEach {
        add((catalog?.competencies?.get(it) ?: it) to filters.copy(competencies = filters.competencies - it))
    }
    filters.cooperation.forEach { add(it to filters.copy(cooperation = filters.cooperation - it)) }
    filters.experience.forEach { add(it to filters.copy(experience = filters.experience - it)) }
    filters.language?.let { add(it to filters.copy(language = null)) }
    if (filters.availableOnly) add("Свободны" to filters.copy(availableOnly = false))
    if (filters.minWords > 0) add("От ${number(filters.minWords)} слов" to filters.copy(minWords = 0))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun SearchFiltersSheet(model: SearchViewModel, catalog: SearchCatalog?, onClose: () -> Unit) {
    var draft by remember { mutableStateOf(model.filters) }
    var chooseGenres by remember { mutableStateOf(false) }
    val count = filterProfiles(catalog?.profiles.orEmpty(), model.role, model.query, draft, model.sort).size
    val languages = listOf("Русский", "English") + catalog?.profiles.orEmpty().map { it.language }
    val experience = listOf("Нет опыта", "До 1 года", "1–3 года", "Больше 3 лет") +
        catalog?.profiles.orEmpty().map { it.experience }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.9f).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Фильтры", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { draft = SearchFilters() }) { Text("Сбросить") }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (model.role == SearchRole.READER) {
                    OutlinedButton(onClick = { chooseGenres = true }) {
                        Text(if (draft.genres.isEmpty()) "Выбрать жанры" else "Жанры · ${draft.genres.size}")
                    }
                    FilterGroup("Формат", cooperationLabels.associateWith { it }, draft.cooperation) {
                        draft = draft.copy(cooperation = draft.cooperation.toggle(it))
                    }
                    Text(if (draft.minWords == 0) "Объём не ограничен" else "Читает от ${number(draft.minWords)} слов")
                    Slider(draft.minWords.toFloat(), { draft = draft.copy(minWords = it.toInt()) },
                        valueRange = 0f..300000f, steps = 29)
                    FilterGroup("Компетенции", catalog?.competencies.orEmpty(), draft.competencies) {
                        draft = draft.copy(competencies = draft.competencies.toggle(it))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Только принимают работы", Modifier.weight(1f))
                        Switch(draft.availableOnly, { draft = draft.copy(availableOnly = it) })
                    }
                }
                FilterGroup("Язык", (listOf("Любой") + languages).filter(String::isNotBlank).associateWith { it },
                    setOf(draft.language ?: "Любой")) {
                    draft = draft.copy(language = it.takeUnless { value -> value == "Любой" })
                }
                FilterGroup("Опыт", experience.filter(String::isNotBlank).associateWith { it }, draft.experience) {
                    draft = draft.copy(experience = draft.experience.toggle(it))
                }
            }
            Button(onClick = { model.setFilters(draft); onClose() }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text("Показать $count")
            }
        }
    }
    if (chooseGenres) {
        GenrePickerSheet(
            genres = catalog?.genres.orEmpty().map { GenreOption(it.key, it.value) },
            selectedIds = draft.genres,
            onToggle = { draft = draft.copy(genres = draft.genres.toggle(it)) },
            onDismiss = { chooseGenres = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroup(title: String, options: Map<String, String>, selected: Set<String>, toggle: (String) -> Unit) {
    if (options.isEmpty()) return
    Text(title, style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (id, label) ->
            FilterChip(selected = id in selected, onClick = { toggle(id) }, label = { Text(label) })
        }
    }
}

@Composable
internal fun SearchAvatar(card: PublicProfile, size: Int) {
    val brand = MaterialTheme.brandColors
    val colors = listOf(brand.lavender, brand.mint, brand.blush, brand.butter)
    LetterAvatar(
        letter = card.name.firstOrNull()?.uppercase() ?: "?",
        color = colors[card.uid.sumOf { it.code } % colors.size],
        size = size.dp,
        style = MaterialTheme.typography.titleLarge
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchCard(card: PublicProfile, own: Boolean, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                SearchAvatar(card, 44)
                Column(Modifier.weight(1f)) {
                    Text(card.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (card.username.isNotBlank()) Text("@${card.username}", style = MaterialTheme.typography.bodySmall)
                }
                if (own) Text("Это вы", style = MaterialTheme.typography.labelMedium)
                else if (card.available) Text("Принимает работы", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
            val metadata = listOf(card.experience, card.language).filter(String::isNotBlank).joinToString(" · ")
            if (metadata.isNotBlank()) Text(metadata, style = MaterialTheme.typography.bodySmall)
            if (card.role == SearchRole.READER) {
                val genres = card.genres.values.take(3) + listOfNotNull((card.genres.size - 3).takeIf { it > 0 }?.let { "+$it" })
                GenreTags(genres)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(when {
                        card.maxWords == 0 -> "Объём не указан"
                        card.maxWords < 1000 -> "до ${card.maxWords} слов"
                        else -> "до ${card.maxWords / 1000} тыс. слов"
                    })
                    Text(cooperation(card))
                }
            } else if (card.bio.isNotBlank()) {
                Text(card.bio, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun GenreTags(tags: Collection<String>) {
    if (tags.isEmpty()) return
    val blush = MaterialTheme.extendedColors.blush
    TagRow(tags.toList(), blush.colorContainer, blush.onColorContainer)
}

@Composable
fun PublicProfileScreen(model: SearchViewModel, role: SearchRole, uid: String, ownUid: String,
    back: () -> Unit, openProfileTab: () -> Unit) {
    var result by remember(role, uid) { mutableStateOf<Result<PublicProfile?>?>(null) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(role, uid, attempt) { result = model.loadProfile(role, uid) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val card = result?.getOrNull()
    val unavailable = "Эта функция появится в следующей версии"
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (card != null) Surface {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (uid == ownUid) {
                        Button(onClick = openProfileTab, modifier = Modifier.weight(1f)) { Text("Редактировать") }
                    } else {
                        Button(onClick = { scope.launch { snackbar.showSnackbar(unavailable) } },
                            modifier = Modifier.weight(1f)) { Text("Пригласить") }
                        OutlinedButton(onClick = { scope.launch { snackbar.showSnackbar(unavailable) } },
                            modifier = Modifier.weight(1f)) { Text("Написать") }
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = back, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Text(if (role == SearchRole.READER) "Профиль ридера" else "Профиль автора",
                    style = MaterialTheme.typography.titleLarge)
            }
            when {
                result == null -> CircularProgressIndicator()
                card != null -> Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val isReader = role == SearchRole.READER
                    val colors = MaterialTheme.colorScheme
                    val brand = MaterialTheme.brandColors
                    ProfileHero(
                        initial = card.name.firstOrNull()?.uppercase() ?: "?",
                        name = card.name,
                        subtitle = listOf(if (isReader) "Бета-ридер" else "Писатель", card.experience, card.language)
                            .filter(String::isNotBlank).joinToString(" · "),
                        container = if (isReader) colors.secondaryContainer else colors.tertiaryContainer,
                        onContainer = if (isReader) colors.onSecondaryContainer else colors.onTertiaryContainer,
                        avatar = if (isReader) brand.lavender else brand.butter,
                        badge = "Принимает работы".takeIf { card.available }
                    )
                    ProfileSection(if (role == SearchRole.READER) "О себе" else "Об авторе") {
                        Text(card.bio.ifBlank { "Пока ничего не рассказали" })
                    }
                    if (role == SearchRole.READER) {
                        ProfileSection("Условия") {
                            Text("Максимальный объём · ${if (card.maxWords > 0) "до ${number(card.maxWords)} слов" else "не указан"}")
                            InfoRow("Формат", card.cooperation.ifBlank { "не указан" })
                            if (card.cooperation.equals("платно", true) && card.price > 0) Text("Цена · ${number(card.price)} ₽")
                        }
                        ProfileSection("Жанры") {
                            if (card.genres.isEmpty()) Text("Жанры не выбраны") else GenreTags(card.genres.values)
                        }
                        ProfileSection("Компетенции") {
                            if (card.competencies.isEmpty()) Text("Компетенции не выбраны") else TagRow(
                                card.competencies.values.toList(),
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
                else -> {
                    Text(result?.exceptionOrNull()?.message ?: "Профиль не найден")
                    if (result?.isFailure == true) Button(onClick = { attempt++; result = null }) { Text("Повторить") }
                    else TextButton(onClick = back) { Text("Назад") }
                }
            }
        }
    }
}

private fun number(value: Number): String = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU")).format(value)
private fun cooperation(card: PublicProfile): String =
    if (card.cooperation.equals("платно", true) && card.price > 0) "${card.cooperation} · ${number(card.price)} ₽"
    else card.cooperation
