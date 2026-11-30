package com.betafy.feature.profile.presentation.addWork

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.feature.profile.domain.model.ProfileChoices
import com.betafy.feature.profile.domain.model.WorkChoices
import com.betafy.feature.profile.presentation.profileEdit.GenresCard

@Composable
fun AddWorkRoute(
    onBack: () -> Unit,
    onDone: () -> Unit,
    viewModel: AddWorkViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    AddWorkScreen(
        state = state,
        onBack = onBack,
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onWordCountChange = viewModel::onWordCountChange,
        onLanguageChange = viewModel::onLanguageChange,
        onStatusChange = viewModel::onStatusChange,
        onToggleGenre = viewModel::toggleGenre,
        onReloadGenres = viewModel::loadGenres,
        onSave = viewModel::save
    )
}

@Composable
fun AddWorkScreen(
    state: AddWorkUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onWordCountChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onToggleGenre: (String) -> Unit,
    onReloadGenres: () -> Unit,
    onSave: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(BetafySizes.minTouchTarget)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.onSurface
                )
            }
            Text(
                text = "Новая книга",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.md)
        ) {
            Text(
                text = "Сам текст загружать не нужно — только информация о произведении.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = { Text("Название") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                label = { Text("Аннотация") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.wordCount,
                onValueChange = onWordCountChange,
                label = { Text("Объём (слов)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            ChoiceField(
                label = "Язык текста",
                value = state.language,
                options = ProfileChoices.languages,
                onSelect = onLanguageChange
            )

            Text(
                text = "СТАДИЯ ГОТОВНОСТИ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
            ) {
                WorkChoices.statuses.forEach { option ->
                    FilterChip(
                        selected = state.status == option,
                        onClick = { onStatusChange(option) },
                        label = { Text(option) }
                    )
                }
            }

            if (state.isGenresLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            } else {
                GenresCard(
                    genres = state.genres,
                    selectedIds = state.selectedGenreIds,
                    onToggle = onToggleGenre,
                    subtitle = "Жанры вашего произведения"
                )
                if (state.genres.isEmpty()) {
                    Button(onClick = onReloadGenres, shape = CircleShape) { Text("Обновить жанры") }
                }
            }

            state.error?.let {
                Text(text = it, color = colors.error, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BetafySizes.buttonHeight)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Добавить книгу", style = MaterialTheme.typography.titleMedium)
                }
            }

            Spacer(Modifier.height(BetafySpacing.md))
        }
    }
}

@Composable
private fun ChoiceField(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
