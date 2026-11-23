package com.betafy.feature.profile.presentation.profileEdit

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.betafy.feature.profile.presentation.ProfileKind

@Composable
fun ProfileEditRoute(
    onBack: () -> Unit,
    onDone: (message: String) -> Unit,
    viewModel: ProfileEditViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) onDone(savedMessage(state))
    }
    LaunchedEffect(state.deleted) {
        if (state.deleted) onDone(deletedMessage(state))
    }

    ProfileEditScreen(
        state = state,
        onBack = onBack,
        onBioChange = viewModel::onBioChange,
        onExperienceChange = viewModel::onExperienceChange,
        onLanguageChange = viewModel::onLanguageChange,
        onMaxWordCountChange = viewModel::onMaxWordCountChange,
        onAvailableChange = viewModel::onAvailableChange,
        onCooperationChange = viewModel::onCooperationChange,
        onPriceChange = viewModel::onPriceChange,
        onToggleGenre = viewModel::toggleGenre,
        onToggleFeedbackType = viewModel::toggleFeedbackType,
        onRetry = viewModel::load,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    state: ProfileEditUiState,
    onBack: () -> Unit,
    onBioChange: (String) -> Unit,
    onExperienceChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onMaxWordCountChange: (String) -> Unit,
    onAvailableChange: (Boolean) -> Unit,
    onCooperationChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onToggleGenre: (String) -> Unit,
    onToggleFeedbackType: (String) -> Unit,
    onRetry: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val title = when {
        state.isEditing && state.kind == ProfileKind.READER ->
            "Редактирование профиля ридера"

        state.isEditing ->
            "Редактирование профиля писателя"

        state.kind == ProfileKind.READER ->
            "Создание профиля ридера"

        else ->
            "Создание профиля писателя"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = BetafySpacing.screenHorizontal,
                    vertical = BetafySpacing.xs
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(BetafySizes.minTouchTarget)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = colors.onSurface
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface
            )
        }

        when {
            state.isLoading && !state.loaded -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            !state.loaded -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = BetafySpacing.screenHorizontal),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.error ?: "Не удалось загрузить данные",
                    color = colors.error,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(Modifier.height(BetafySpacing.md))

                Button(
                    onClick = onRetry,
                    shape = CircleShape
                ) {
                    Text("Повторить")
                }
            }

            else -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = BetafySpacing.screenHorizontal,
                        vertical = BetafySpacing.xs
                    ),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.md)
            ) {
                OutlinedTextField(
                    value = state.bio,
                    onValueChange = onBioChange,
                    label = {
                        Text(
                            if (state.kind == ProfileKind.READER) {
                                "О себе"
                            } else {
                                "Об авторе"
                            }
                        )
                    },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                ChoiceField(
                    label = "Уровень опыта",
                    value = state.experienceLevel,
                    options = ProfileChoices.experienceLevels,
                    onSelect = onExperienceChange
                )

                ChoiceField(
                    label = "Язык",
                    value = state.preferredLanguage,
                    options = ProfileChoices.languages,
                    onSelect = onLanguageChange
                )

                if (state.kind == ProfileKind.READER) {
                    OutlinedTextField(
                        value = state.maxWordCount,
                        onValueChange = onMaxWordCountChange,
                        label = {
                            Text("Максимальный объём (слов)")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Принимаю работы",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface
                        )

                        Switch(
                            checked = state.isAvailable,
                            onCheckedChange = onAvailableChange
                        )
                    }

                    SectionLabel("Формат")

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                    ) {
                        ProfileChoices.cooperationTypes.forEach { option ->
                            FilterChip(
                                selected = state.cooperationType == option,
                                onClick = {
                                    onCooperationChange(option)
                                },
                                label = {
                                    Text(option.replaceFirstChar { it.uppercase() })
                                }
                            )
                        }
                    }

                    if (state.cooperationType == ProfileChoices.PAID) {
                        OutlinedTextField(
                            value = state.price,
                            onValueChange = onPriceChange,
                            label = {
                                Text("Цена, ₽")
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SectionLabel("Жанры")

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                    ) {
                        state.genres.forEach { genre ->
                            FilterChip(
                                selected = genre.id in state.selectedGenreIds,
                                onClick = {
                                    onToggleGenre(genre.id)
                                },
                                label = {
                                    Text(genre.name)
                                }
                            )
                        }
                    }

                    SectionLabel("Компетенции")

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                    ) {
                        state.feedbackTypes.forEach { type ->
                            FilterChip(
                                selected = type.id in state.selectedFeedbackTypeIds,
                                onClick = {
                                    onToggleFeedbackType(type.id)
                                },
                                label = {
                                    Text(type.name)
                                }
                            )
                        }
                    }
                }

                state.error?.let {
                    Text(
                        text = it,
                        color = colors.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = onSave,
                    enabled = !state.isSaving && !state.isDeleting,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BetafySizes.buttonHeight)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (state.isEditing) {
                                "Сохранить"
                            } else {
                                "Создать"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                if (state.isEditing) {
                    DeleteProfileSection(
                        kind = state.kind,
                        isDeleting = state.isDeleting,
                        enabled = !state.isSaving && !state.isDeleting,
                        onConfirm = onDelete
                    )
                }

                Spacer(Modifier.height(BetafySpacing.md))
            }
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
    var expanded by remember {
        mutableStateOf(false)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(label)
            },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable {
                    expanded = true
                }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun savedMessage(state: ProfileEditUiState): String {
    val who = if (state.kind == ProfileKind.READER) {
        "ридера"
    } else {
        "писателя"
    }

    val what = if (state.isEditing) {
        "обновлён"
    } else {
        "создан"
    }

    return "Профиль $who $what"
}

private fun deletedMessage(state: ProfileEditUiState): String {
    val who = if (state.kind == ProfileKind.READER) {
        "ридера"
    } else {
        "писателя"
    }

    return "Профиль $who удалён"
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}