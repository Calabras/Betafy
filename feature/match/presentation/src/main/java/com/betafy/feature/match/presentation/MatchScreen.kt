package com.betafy.feature.match.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.betafy.feature.match.domain.model.MatchLine
import com.betafy.feature.match.domain.model.MatchTrait
import kotlin.math.roundToInt

private val SharedGreen = Color(0xFF336A28)

@Composable
fun MatchScreen(
    userId: String,
    onOpenProfile: () -> Unit = {},
    viewModel: MatchViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var lookingForReader by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(userId) {
        viewModel.open(userId)
        onPauseOrDispose {}
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp)
    ) {
        SeekSwitch(
            selected = lookingForReader,
            onSelect = { lookingForReader = it }
        )
        Spacer(Modifier.height(12.dp))
        MatchSeek(
            state = state,
            writerSide = lookingForReader == 0,
            onApprove = viewModel::propose,
            onReject = viewModel::skip,
            onReload = viewModel::reload,
            onOpenProfile = onOpenProfile
        )
    }
}

@Composable
private fun MatchSeek(
    state: MatchUiState,
    writerSide: Boolean,
    onApprove: (MatchLine) -> Unit,
    onReject: (MatchLine) -> Unit,
    onReload: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val lines = if (writerSide) state.writerLines else state.readerLines
    when {
        state.loading && lines.isEmpty() -> Placeholder(loading = true)
        state.error != null && lines.isEmpty() -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onReload) { Text("Повторить") }
            }
        }
        writerSide && lines.isEmpty() && !state.hasOpenRequests -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Чтобы найти ридера, откройте бета-чтение у одной из своих книг.")
                TextButton(onClick = onOpenProfile) { Text("Перейти к книгам в профиле") }
            }
        }
        lines.isEmpty() -> {
            Placeholder(
                text = when {
                    !writerSide && !state.hasReaderProfile -> "Сначала создайте профиль ридера"
                    !writerSide -> "Подходящих заявок писателей пока нет"
                    state.hasOpenRequests -> "Подходящих ридеров пока нет"
                    else -> "Сначала откройте запрос на бета-чтение"
                }
            )
        }
        else -> {
            val line = lines.first()
            Column(modifier = Modifier.fillMaxSize()) {
                state.notice?.let { notice ->
                    Text(
                        text = notice,
                        color = SharedGreen,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                state.error?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
                Text(
                    text = if (writerSide) "Вправо пригласить, влево пропустить" else "Вправо откликнуться, влево пропустить",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                SwipeCard(
                    line = line,
                    enabled = state.pendingKey == null,
                    onApprove = { onApprove(line) },
                    onReject = { onReject(line) },
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { onReject(line) }, enabled = state.pendingKey == null) {
                        Text("Пропустить")
                    }
                    Button(onClick = { onApprove(line) }, enabled = state.pendingKey == null) {
                        Text(if (writerSide) "Отправить приглашение" else "Откликнуться")
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeCard(
    line: MatchLine,
    enabled: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val threshold = with(density) { 96.dp.toPx() }
    var drag by remember(line.key) { mutableFloatStateOf(0f) }
    val tint = when {
        drag > 24f -> SharedGreen.copy(alpha = 0.16f)
        drag < -24f -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
        else -> Color.Transparent
    }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(drag.roundToInt(), 0) }
                .graphicsLayer { rotationZ = (drag / 40f).coerceIn(-12f, 12f) }
                .pointerInput(line.key, enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            when {
                                drag > threshold -> onApprove()
                                drag < -threshold -> onReject()
                                else -> drag = 0f
                            }
                        },
                        onDragCancel = { drag = 0f },
                        onHorizontalDrag = { _, amount -> drag += amount }
                    )
                },
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 2.dp
        ) {
            Box(Modifier.background(tint)) {
                ReaderCardBody(line)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReaderCardBody(line: MatchLine) {
    val name = line.counterpart.ifBlank { "Пользователь" }
    var detailsExpanded by remember(line.key) { mutableStateOf(false) }
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFE9DDFB)).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.width(168.dp).height(80.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.align(Alignment.CenterStart)) {
                    MatchAvatar(name, Color(0xFF00543A))
                }
                Box(Modifier.align(Alignment.CenterEnd)) {
                    MatchAvatar(line.selfName, Color(0xFFB79AE8))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Color(0xFFE9DDFB))
                ) {
                    CircularProgressIndicator(
                        progress = { line.score.coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xFF00543A),
                        strokeWidth = 5.dp,
                        trackColor = Color.White
                    )
                    Text("${line.score}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
            Text("$name и ${line.selfName}", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                if (line.writerSide) "Подойдёт для вашей книги «${line.title}»" else line.bookSummary,
                style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center
            )
        }
        line.factors.forEach { factor ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(factor.label, style = MaterialTheme.typography.labelLarge)
                    Text(factor.percent?.let { "$it%" } ?: "Нет данных", style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(
                    progress = { (factor.percent ?: 0) / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = when (factor.label) {
                        "Жанры" -> Color(0xFF336A28)
                        "Объём" -> Color(0xFF7753A6)
                        "Обратная связь" -> Color(0xFFB05B1D)
                        "Условия" -> Color(0xFF167D8B)
                        else -> SharedGreen
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
        val hasDescription = !line.writerSide && line.requestDescription.isNotBlank()
        val sharedTraits = line.traits.filter { it.shared }
        if (hasDescription || sharedTraits.isNotEmpty()) {
            TextButton(onClick = { detailsExpanded = !detailsExpanded }) {
                Text(if (detailsExpanded) "Скрыть подробности ▲" else "Показать подробности ▼")
            }
            if (detailsExpanded) {
                if (hasDescription) {
                    Text("Что нужно проверить", style = MaterialTheme.typography.titleSmall)
                    Text(line.requestDescription, style = MaterialTheme.typography.bodyMedium)
                }
                if (sharedTraits.isNotEmpty()) {
                    Text("Общие черты", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sharedTraits.forEach { TraitChip(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchAvatar(name: String, color: Color) {
    Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(name.trim().firstOrNull()?.uppercase() ?: "?", color = Color.White,
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TraitChip(trait: MatchTrait) {
    val border = if (trait.shared) SharedGreen else MaterialTheme.colorScheme.outlineVariant
    val fill = if (trait.shared) SharedGreen.copy(alpha = 0.12f) else Color.Transparent
    Surface(
        shape = RoundedCornerShape(50),
        color = fill,
        border = BorderStroke(if (trait.shared) 1.5.dp else 1.dp, border)
    ) {
        Text(
            text = trait.label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (trait.shared) SharedGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SeekSwitch(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val labels = listOf("Я ищу ридера", "Я ищу писателя")
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceContainer, MaterialTheme.shapes.medium)
            .padding(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (active) colors.primary else Color.Transparent)
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        onClick = { onSelect(index) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (active) colors.onPrimary else colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun Placeholder(
    text: String = "",
    loading: Boolean = false
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (loading) {
            CircularProgressIndicator()
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
