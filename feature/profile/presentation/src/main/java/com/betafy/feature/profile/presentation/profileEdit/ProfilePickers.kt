package com.betafy.feature.profile.presentation.profileEdit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.betafyapp.core.uikit.theme.extendedColors
import com.betafy.feature.profile.domain.model.FeedbackType
import com.betafy.feature.profile.domain.model.Genre
import com.betafy.betafyapp.core.uikit.components.GenreOption
import com.betafy.betafyapp.core.uikit.components.GenrePickerSheet

@Composable
fun GenresCard(
    genres: List<Genre>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    subtitle: String = "Какие жанры вы читаете"
) {
    val blush = MaterialTheme.extendedColors.blush
    var sheetOpen by remember { mutableStateOf(false) }
    val selected = genres.filter { it.id in selectedIds }

    PickerCard(
        title = "Жанры",
        subtitle = subtitle,
        counter = selected.size
    ) {
        if (genres.isEmpty()) {
            HintText("Справочник жанров пока пуст")
        } else {
            if (selected.isEmpty()) {
                HintText("Пока ничего не выбрано")
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
                ) {
                    selected.forEach { genre ->
                        PickChip(
                            label = genre.name,
                            selected = true,
                            container = blush.colorContainer,
                            content = blush.onColorContainer,
                            removable = true,
                            onClick = { onToggle(genre.id) }
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = { sheetOpen = true },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BetafySizes.buttonHeightCompact + 8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (selected.isEmpty()) "Выбрать жанры" else "Изменить выбор")
            }
        }
    }

    if (sheetOpen) {
        GenrePickerSheet(
            genres = genres.map { GenreOption(it.id, it.name) },
            selectedIds = selectedIds,
            onToggle = onToggle,
            onDismiss = { sheetOpen = false }
        )
    }
}

@Composable
fun CompetenciesCard(
    types: List<FeedbackType>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    PickerCard(
        title = "Компетенции",
        subtitle = "Какую обратную связь вы готовы давать",
        counter = types.count { it.id in selectedIds }
    ) {
        if (types.isEmpty()) {
            HintText("Справочник видов обратной связи пока пуст")
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
            ) {
                types.forEach { type ->
                    PickChip(
                        label = type.name,
                        selected = type.id in selectedIds,
                        container = colors.secondaryContainer,
                        content = colors.onSecondaryContainer,
                        onClick = { onToggle(type.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PickerCard(
    title: String,
    subtitle: String,
    counter: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(BetafySpacing.md),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
                if (counter > 0) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer
                    ) {
                        Text(
                            text = "Выбрано: $counter",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun HintText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun PickChip(
    label: String,
    selected: Boolean,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    removable: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val leading: (@Composable () -> Unit)? = if (selected && !removable) {
        {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
        }
    } else {
        null
    }
    val trailing: (@Composable () -> Unit)? = if (removable) {
        {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Убрать",
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
        }
    } else {
        null
    }
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = leading,
        trailingIcon = trailing,
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.surfaceContainerLowest,
            labelColor = colors.onSurface,
            selectedContainerColor = container,
            selectedLabelColor = content,
            selectedLeadingIconColor = content,
            selectedTrailingIconColor = content
        )
    )
}
