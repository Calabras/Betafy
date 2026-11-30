package com.betafy.feature.profile.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.betafy.betafyapp.core.uikit.theme.BetafySizes
import com.betafy.betafyapp.core.uikit.theme.BetafySpacing
import com.betafy.betafyapp.core.uikit.theme.brandColors
import com.betafy.betafyapp.core.uikit.theme.extendedColors
import com.betafy.feature.profile.domain.model.ProfileChoices
import com.betafy.feature.profile.domain.model.ReaderProfileInfo
import com.betafy.feature.profile.domain.model.RequestInfo
import com.betafy.feature.profile.domain.model.ReviewInfo
import com.betafy.feature.profile.domain.model.UserInfo
import com.betafy.feature.profile.domain.model.WorkInfo
import com.betafy.feature.profile.domain.model.WriterProfileInfo
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyProfileRoute(
    onCreateReader: () -> Unit,
    onCreateWriter: () -> Unit,
    onLogout: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenReaderSettings: () -> Unit = {},
    onOpenWriterSettings: () -> Unit = {},
    onOpenFaq: () -> Unit = {},
    onAddWork: () -> Unit = {},
    viewModel: MyProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Перезагружаем профиль при каждом возвращении на экран (например, после редактирования)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    MyProfileScreen(
        state = state,
        onRetry = viewModel::refresh,
        onCreateReader = onCreateReader,
        onCreateWriter = onCreateWriter,
        onLogout = onLogout,
        onOpenSettings = onOpenSettings,
        onOpenReaderSettings = onOpenReaderSettings,
        onOpenWriterSettings = onOpenWriterSettings,
        onOpenFaq = onOpenFaq,
        onAddWork = onAddWork
    )
}

@Composable
fun MyProfileScreen(
    state: MyProfileUiState,
    onRetry: () -> Unit,
    onCreateReader: () -> Unit,
    onCreateWriter: () -> Unit,
    onLogout: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenReaderSettings: () -> Unit = {},
    onOpenWriterSettings: () -> Unit = {},
    onOpenFaq: () -> Unit = {},
    onAddWork: () -> Unit = {}
) {
    var drawerOpen by rememberSaveable { mutableStateOf(false) }
    var createExpanded by remember { mutableStateOf(false) }
    var preferred by rememberSaveable { mutableStateOf(ProfileKind.READER) }

    val profile = state.profile
    val reader = profile?.reader
    val writer = profile?.writer
    val hasReaderProfile = reader != null
    val hasWriterProfile = writer != null

    val activeKind: ProfileKind? = when {
        hasReaderProfile && hasWriterProfile -> preferred
        hasReaderProfile -> ProfileKind.READER
        hasWriterProfile -> ProfileKind.WRITER
        else -> null
    }

    BackHandler(enabled = drawerOpen || createExpanded) {
        drawerOpen = false
        createExpanded = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (profile == null) {
                MenuOnlyBar(onMenuClick = { drawerOpen = true })
                if (state.isLoading) {
                    LoadingBox(modifier = Modifier.weight(1f))
                } else {
                    ErrorBox(
                        message = state.error ?: "Не удалось загрузить профиль",
                        onRetry = onRetry,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                ProfileTopBar(kind = activeKind, onMenuClick = { drawerOpen = true })
                when {
                    activeKind == ProfileKind.READER && reader != null -> ReaderProfileContent(
                        user = profile.user,
                        reader = reader,
                        showAddWriter = !hasWriterProfile,
                        onCreateWriter = onCreateWriter,
                        modifier = Modifier.weight(1f)
                    )

                    activeKind == ProfileKind.WRITER && writer != null -> WriterProfileContent(
                        user = profile.user,
                        writer = writer,
                        showAddReader = !hasReaderProfile,
                        onCreateReader = onCreateReader,
                        onAddWork = onAddWork,
                        modifier = Modifier.weight(1f)
                    )

                    else -> EmptyProfile(
                        expanded = createExpanded,
                        onExpandedChange = { createExpanded = it },
                        onCreateReader = onCreateReader,
                        onCreateWriter = onCreateWriter,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AnimatedVisibility(visible = createExpanded, enter = fadeIn(), exit = fadeOut()) {
            Scrim(alpha = 0.6f, onClick = { createExpanded = false })
        }

        AnimatedVisibility(visible = drawerOpen, enter = fadeIn(), exit = fadeOut()) {
            Scrim(alpha = 0.5f, onClick = { drawerOpen = false })
        }

        AnimatedVisibility(
            visible = drawerOpen,
            modifier = Modifier.align(Alignment.CenterEnd),
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it }
        ) {
            ProfileDrawer(
                fullName = profile?.user?.fullName.orEmpty(),
                username = profile?.user?.username.orEmpty(),
                hasReader = hasReaderProfile,
                hasWriter = hasWriterProfile,
                activeKind = activeKind,
                onSelectKind = {
                    preferred = it
                    drawerOpen = false
                },
                onCreateReader = {
                    drawerOpen = false
                    onCreateReader()
                },
                onCreateWriter = {
                    drawerOpen = false
                    onCreateWriter()
                },
                // Закрываем панель перед переходом, чтобы при возврате она не осталась открытой
                onOpenSettings = {
                    drawerOpen = false
                    onOpenSettings()
                },
                onOpenReaderSettings = {
                    drawerOpen = false
                    onOpenReaderSettings()
                },
                onOpenWriterSettings = {
                    drawerOpen = false
                    onOpenWriterSettings()
                },
                onOpenFaq = {
                    drawerOpen = false
                    onOpenFaq()
                },
                onLogout = onLogout,
                onClose = { drawerOpen = false },
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.82f)
                    .widthIn(max = 340.dp)
            )
        }
    }
}

@Composable
private fun MenuOnlyBar(onMenuClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier
                .size(BetafySizes.minTouchTarget)
                .background(colors.surfaceContainer, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = "Меню",
                tint = colors.onSurface
            )
        }
    }
}

@Composable
private fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorBox(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BetafySpacing.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(BetafySpacing.md))
        Button(onClick = onRetry, shape = CircleShape) {
            Text("Повторить")
        }
    }
}

@Composable
private fun Scrim(alpha: Float, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = alpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    )
}

@Composable
private fun ProfileTopBar(kind: ProfileKind?, onMenuClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container: Color
    val content: Color
    val label: String
    when (kind) {
        null -> {
            container = colors.surfaceContainer
            content = colors.onSurfaceVariant
            label = "Профиль не создан"
        }

        ProfileKind.READER -> {
            container = colors.secondaryContainer
            content = colors.onSecondaryContainer
            label = "Профиль ридера"
        }

        else -> {
            container = colors.tertiaryContainer
            content = colors.onTertiaryContainer
            label = "Профиль писателя"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(shape = CircleShape, color = container, contentColor = content) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(Modifier.size(8.dp).background(content, CircleShape))
                Text(text = label, style = MaterialTheme.typography.labelLarge)
            }
        }
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier
                .size(BetafySizes.minTouchTarget)
                .background(colors.surfaceContainer, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Filled.Menu,
                contentDescription = "Меню",
                tint = colors.onSurface
            )
        }
    }
}

@Composable
private fun EmptyProfile(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onCreateReader: () -> Unit,
    onCreateWriter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val gapPx = with(LocalDensity.current) { 12.dp.roundToPx() }
    val positionProvider = remember(gapPx) { AboveAnchorPositionProvider(gapPx) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BetafySpacing.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StoryHero()
        Spacer(Modifier.height(BetafySpacing.lg))
        Text(
            text = "Пока здесь пусто",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(BetafySpacing.xs))
        Text(
            text = "Создайте профиль писателя или бета-ридера — и мы подберём пару для вашей истории.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(BetafySpacing.lg))

        Box {
            Button(
                onClick = { onExpandedChange(true) },
                shape = CircleShape,
                modifier = Modifier.height(BetafySizes.buttonHeight)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Создать профиль", style = MaterialTheme.typography.titleMedium)
            }

            if (expanded) {
                Popup(
                    popupPositionProvider = positionProvider,
                    onDismissRequest = { onExpandedChange(false) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
                    ) {
                        CreateOption(
                            title = "Профиль писателя",
                            subtitle = "Публикуйте работы и ищите читателей",
                            container = colors.tertiaryContainer,
                            content = colors.onTertiaryContainer,
                            onClick = {
                                onExpandedChange(false)
                                onCreateWriter()
                            }
                        )
                        CreateOption(
                            title = "Профиль ридера",
                            subtitle = "Читайте рукописи и давайте обратную связь",
                            container = colors.secondaryContainer,
                            content = colors.onSecondaryContainer,
                            onClick = {
                                onExpandedChange(false)
                                onCreateReader()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateOption(
    title: String,
    subtitle: String,
    container: Color,
    content: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content,
        shadowElevation = 8.dp,
        modifier = Modifier.widthIn(min = 290.dp, max = 340.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(horizontal = BetafySpacing.md, vertical = BetafySpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(content.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = content)
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun StoryHero() {
    val brand = MaterialTheme.brandColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(brand.forest)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 28.dp, top = 28.dp)
                .size(26.dp)
                .background(brand.butter, CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-16).dp, y = 44.dp)
                .size(160.dp)
                .background(brand.lavender, CircleShape)
        ) {
            Eyes(Modifier.align(Alignment.TopCenter).padding(top = 38.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-44).dp, y = 22.dp)
                .width(66.dp)
                .height(150.dp)
                .background(brand.tangerine, RoundedCornerShape(33.dp))
        ) {
            Eyes(Modifier.align(Alignment.TopCenter).padding(top = 30.dp))
        }
        StickerTag(
            text = "сюжет",
            container = brand.butter,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 26.dp, end = 70.dp)
                .rotate(-8f)
        )
        StickerTag(
            text = "герой",
            container = brand.mint,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 70.dp, end = 20.dp)
                .rotate(7f)
        )
    }
}

@Composable
private fun Eyes(modifier: Modifier = Modifier) {
    val night = MaterialTheme.brandColors.night
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(2) {
            Box(
                modifier = Modifier.size(18.dp).background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(8.dp).background(night, CircleShape))
            }
        }
    }
}

@Composable
private fun StickerTag(text: String, container: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = container,
        contentColor = MaterialTheme.brandColors.night
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ReaderProfileContent(
    user: UserInfo,
    reader: ReaderProfileInfo,
    showAddWriter: Boolean,
    onCreateWriter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    val brand = MaterialTheme.brandColors

    ProfileScroll(modifier) {
        ProfileHero(
            initial = user.initial(),
            name = user.title(),
            subtitle = joinNonBlank("Бета-ридер", reader.experienceLevel, reader.preferredLanguage),
            container = colors.secondaryContainer,
            onContainer = colors.onSecondaryContainer,
            avatar = brand.lavender,
            badge = if (reader.isAvailable) "Принимает работы" else null
        )
        StatRow(
            listOf(
                formatRating(reader.rating) to "рейтинг",
                reader.reviews.size.toString() to "отзывов",
                reader.matchesCount.toString() to "мэтчей"
            )
        )

        ProfileSection("О себе") {
            BioText(reader.bio)
        }
        ProfileSection("Условия") {
            InfoRow(
                "Максимальный объём",
                reader.maxWordCount?.let { "до ${formatNumber(it.toLong())} слов" } ?: "Не указан"
            )
            InfoRow("Формат", reader.cooperationType.ifBlank { "Не указан" })
            if (reader.cooperationType == ProfileChoices.PAID) {
                reader.price?.let { InfoRow("Цена", formatPrice(it)) }
            }
        }
        ProfileSection("Жанры") {
            if (reader.genres.isEmpty()) {
                EmptyHint("Жанры не выбраны")
            } else {
                TagRow(
                    items = reader.genres,
                    container = extended.blush.colorContainer,
                    content = extended.blush.onColorContainer
                )
            }
        }
        ProfileSection("Компетенции") {
            if (reader.feedbackTypes.isEmpty()) {
                EmptyHint("Компетенции не выбраны")
            } else {
                TagRow(
                    items = reader.feedbackTypes,
                    container = colors.secondaryContainer,
                    content = colors.onSecondaryContainer
                )
            }
        }
        ProfileSection("Отзывы") {
            if (reader.reviews.isEmpty()) {
                EmptyHint("Пока нет отзывов")
            } else {
                reader.reviews.forEach { ReviewCard(it) }
            }
        }
        if (showAddWriter) {
            AddProfileCard(
                title = "Добавить профиль писателя",
                subtitle = "Публикуйте свои работы и ищите читателей",
                onClick = onCreateWriter
            )
        }
        Spacer(Modifier.height(BetafySpacing.md))
    }
}

@Composable
private fun WriterProfileContent(
    user: UserInfo,
    writer: WriterProfileInfo,
    showAddReader: Boolean,
    onCreateReader: () -> Unit,
    onAddWork: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors

    ProfileScroll(modifier) {
        ProfileHero(
            initial = user.initial(),
            name = user.title(),
            subtitle = joinNonBlank("Писатель", writer.experienceLevel, writer.preferredLanguage),
            container = colors.tertiaryContainer,
            onContainer = colors.onTertiaryContainer,
            avatar = brand.butter,
            badge = null
        )
        StatRow(
            listOf(
                writer.works.size.toString() to "работ",
                writer.requests.size.toString() to "запросов",
                formatRating(writer.rating) to "рейтинг"
            )
        )

        ProfileSection("Об авторе") {
            BioText(writer.bio)
        }
        ProfileSection("Произведения") {
            if (writer.works.isEmpty()) {
                EmptyHint("Пока нет произведений")
            } else {
                writer.works.forEach { WorkCard(it) }
            }
            Button(
                onClick = onAddWork,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BetafySizes.buttonHeightCompact + 8.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Добавить книгу")
            }
        }
        ProfileSection("Запросы на бета-чтение") {
            if (writer.requests.isEmpty()) {
                EmptyHint("Пока нет запросов")
            } else {
                writer.requests.forEach { RequestCard(it) }
            }
        }
        ProfileSection("Отзывы") {
            if (writer.reviews.isEmpty()) {
                EmptyHint("Пока нет отзывов")
            } else {
                writer.reviews.forEach { ReviewCard(it) }
            }
        }
        if (showAddReader) {
            AddProfileCard(
                title = "Добавить профиль ридера",
                subtitle = "Читайте рукописи и давайте обратную связь",
                onClick = onCreateReader
            )
        }
        Spacer(Modifier.height(BetafySpacing.md))
    }
}

@Composable
private fun BioText(bio: String) {
    if (bio.isBlank()) {
        EmptyHint("Пока ничего не рассказали")
    } else {
        Text(
            text = bio,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private val ruLocale: Locale = Locale.forLanguageTag("ru")

private fun UserInfo.title(): String = fullName.ifBlank { username }.ifBlank { "Без имени" }

private fun UserInfo.initial(): String = title().take(1).uppercase()

private fun joinNonBlank(vararg parts: String): String =
    parts.filter { it.isNotBlank() }.joinToString(" · ")

private fun formatNumber(value: Long): String =
    NumberFormat.getIntegerInstance(ruLocale).format(value)

private fun formatPrice(value: Double): String =
    NumberFormat.getInstance(ruLocale).apply { maximumFractionDigits = 2 }.format(value) + " ₽"

private fun formatRating(value: Double?): String =
    value?.let { String.format(ruLocale, "%.1f", it) } ?: "—"

private fun formatDeadline(raw: String): String? {
    if (raw.isBlank()) return null
    return try {
        val millis = raw.toLongOrNull()
        val date: Date? = if (millis != null && raw.length > 8) {
            Date(millis)
        } else {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(raw.take(10))
        }
        if (date == null) "до $raw" else "до " + SimpleDateFormat("d MMMM", ruLocale).format(date)
    } catch (e: Exception) {
        "до $raw"
    }
}

@Composable
private fun ProfileScroll(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BetafySpacing.screenHorizontal, vertical = BetafySpacing.xs),
        verticalArrangement = Arrangement.spacedBy(BetafySpacing.md),
        content = content
    )
}

@Composable
private fun ProfileHero(
    initial: String,
    name: String,
    subtitle: String,
    container: Color,
    onContainer: Color,
    avatar: Color,
    badge: String?
) {
    val success = MaterialTheme.extendedColors.success
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = onContainer
    ) {
        Box {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 40.dp, y = (-40).dp)
                    .size(150.dp)
                    .background(onContainer.copy(alpha = 0.08f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-30).dp, y = 30.dp)
                    .size(96.dp)
                    .background(onContainer.copy(alpha = 0.06f), CircleShape)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BetafySpacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
            ) {
                LetterAvatar(
                    letter = initial,
                    color = avatar,
                    size = 96.dp,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onContainer.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                if (badge != null) {
                    TagChip(badge, success.colorContainer, success.onColorContainer)
                }
            }
        }
    }
}

@Composable
private fun LetterAvatar(letter: String, color: Color, size: Dp, style: TextStyle) {
    Box(
        modifier = Modifier
            .size(size)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = letter, style = style, color = MaterialTheme.brandColors.night)
    }
}

@Composable
private fun StatRow(stats: List<Pair<String, String>>) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
    ) {
        stats.forEach { (value, label) ->
            Surface(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large,
                color = colors.surfaceContainerLow,
                border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = BetafySpacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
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
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TagChip(text: String, container: Color, content: Color) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TagRow(items: List<String>, container: Color, content: Color) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs),
        verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
    ) {
        items.forEach { TagChip(it, container, content) }
    }
}

@Composable
private fun ReviewCard(review: ReviewInfo) {
    val colors = MaterialTheme.colorScheme
    val warning = MaterialTheme.extendedColors.warning.color
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(BetafySpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            LetterAvatar(
                letter = review.authorName.take(1).uppercase(),
                color = MaterialTheme.brandColors.mint,
                size = 40.dp,
                style = MaterialTheme.typography.titleMedium
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = review.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface
                )
                Row {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (index < review.rating) warning else colors.outlineVariant
                        )
                    }
                }
                if (review.comment.isNotBlank()) {
                    Text(
                        text = review.comment,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkCard(work: WorkInfo) {
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(BetafySpacing.md),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = work.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (work.status.isNotBlank()) {
                    TagChip(work.status, extended.warning.colorContainer, extended.warning.onColorContainer)
                }
            }
            val meta = joinNonBlank(
                work.wordCount?.let { "${formatNumber(it.toLong())} слов" }.orEmpty(),
                work.language
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            if (work.genres.isNotEmpty()) {
                TagRow(work.genres, extended.blush.colorContainer, extended.blush.onColorContainer)
            }
        }
    }
}

@Composable
private fun RequestCard(request: RequestInfo) {
    val colors = MaterialTheme.colorScheme
    val extended = MaterialTheme.extendedColors
    val isOpen = request.status.equals("Открыт", ignoreCase = true)
    val statusContainer = if (isOpen) extended.success.colorContainer else colors.surfaceContainerHighest
    val statusContent = if (isOpen) extended.success.onColorContainer else colors.onSurfaceVariant
    val deadline = formatDeadline(request.deadline)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.surfaceContainerLowest,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(BetafySpacing.md),
            verticalArrangement = Arrangement.spacedBy(BetafySpacing.xs)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "«${request.workTitle}»",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (request.status.isNotBlank()) {
                    TagChip(request.status, statusContainer, statusContent)
                }
            }
            if (request.description.isNotBlank()) {
                Text(
                    text = request.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(BetafySpacing.xs)) {
                if (deadline != null) {
                    TagChip(deadline, extended.info.colorContainer, extended.info.onColorContainer)
                }
                if (request.cooperationType.isNotBlank()) {
                    TagChip(request.cooperationType, colors.primaryContainer, colors.onPrimaryContainer)
                }
            }
        }
    }
}

@Composable
private fun AddProfileCard(title: String, subtitle: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surface,
        border = BorderStroke(BetafySizes.borderStrong, colors.primary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(BetafySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = colors.onPrimaryContainer)
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProfileDrawer(
    fullName: String,
    username: String,
    hasReader: Boolean,
    hasWriter: Boolean,
    activeKind: ProfileKind?,
    onSelectKind: (ProfileKind) -> Unit,
    onCreateReader: () -> Unit,
    onCreateWriter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenReaderSettings: () -> Unit,
    onOpenWriterSettings: () -> Unit,
    onOpenFaq: () -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val brand = MaterialTheme.brandColors
    val drawerName = fullName.ifBlank { username }.ifBlank { "Профиль" }
    var settingsExpanded by remember { mutableStateOf(true) }
    val arrowRotation by animateFloatAsState(if (settingsExpanded) 90f else 0f, label = "settingsArrow")

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 32.dp, bottomStart = 32.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(BetafySizes.borderThin, colors.outlineVariant),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(BetafySpacing.md),
                verticalArrangement = Arrangement.spacedBy(BetafySpacing.xxs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
                ) {
                    LetterAvatar(
                        letter = drawerName.take(1).uppercase(),
                        color = brand.lavender,
                        size = 52.dp,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = drawerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Text(
                            text = if (username.isBlank()) "" else "@$username",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.background(colors.surfaceContainerHighest, CircleShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = colors.onSurface)
                    }
                }

                if (hasReader || hasWriter) {
                    DrawerLabel("Профили")
                    if (hasReader) {
                        ProfileSwitchRow(
                            title = "Профиль ридера",
                            subtitle = "Читаю и даю обратную связь",
                            dot = colors.secondary,
                            selected = activeKind == ProfileKind.READER,
                            onClick = { onSelectKind(ProfileKind.READER) }
                        )
                    }
                    if (hasWriter) {
                        ProfileSwitchRow(
                            title = "Профиль писателя",
                            subtitle = "Публикую работы",
                            dot = colors.tertiary,
                            selected = activeKind == ProfileKind.WRITER,
                            onClick = { onSelectKind(ProfileKind.WRITER) }
                        )
                    }
                    if (!hasReader) {
                        DrawerItem("Создать профиль ридера", Icons.Filled.Add, onCreateReader)
                    }
                    if (!hasWriter) {
                        DrawerItem("Создать профиль писателя", Icons.Filled.Add, onCreateWriter)
                    }
                }

                DrawerLabel("Ещё")
                DrawerItem(
                    title = "Настройки",
                    icon = Icons.Filled.Settings,
                    onClick = { settingsExpanded = !settingsExpanded },
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.rotate(arrowRotation),
                            tint = colors.onSurfaceVariant
                        )
                    }
                )
                AnimatedVisibility(
                    visible = settingsExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(BetafySpacing.xxs)) {
                        DrawerSubItem("Аккаунт", colors.primary, onOpenSettings)
                        if (hasReader) {
                            DrawerSubItem("Профиль ридера", colors.secondary, onOpenReaderSettings)
                        }
                        if (hasWriter) {
                            DrawerSubItem("Профиль писателя", colors.tertiary, onOpenWriterSettings)
                        }
                    }
                }
                DrawerItem("FAQ", Icons.Filled.Info, onOpenFaq)
            }

            Column(modifier = Modifier.padding(BetafySpacing.md)) {
                DrawerItem(
                    title = "Выйти из аккаунта",
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    onClick = onLogout,
                    tint = colors.error,
                    iconContainer = colors.errorContainer
                )
            }
        }
    }
}

@Composable
private fun DrawerLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = BetafySpacing.md, bottom = BetafySpacing.xxs)
    )
}

@Composable
private fun DrawerItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    iconContainer: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = BetafySpacing.xs, vertical = BetafySpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = tint,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) trailing()
    }
}

@Composable
private fun DrawerSubItem(title: String, dot: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 28.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = BetafySpacing.sm, vertical = BetafySpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
    ) {
        Box(Modifier.size(10.dp).background(dot, CircleShape))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ProfileSwitchRow(
    title: String,
    subtitle: String,
    dot: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLowest,
        border = BorderStroke(
            if (selected) BetafySizes.borderStrong else BetafySizes.borderThin,
            if (selected) colors.primary else colors.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(BetafySpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BetafySpacing.sm)
        ) {
            Box(Modifier.size(14.dp).background(dot, CircleShape))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = colors.onPrimaryContainer)
            }
        }
    }
}

private class AboveAnchorPositionProvider(
    private val gapPx: Int
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val x = (anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2)
            .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val y = (anchorBounds.top - popupContentSize.height - gapPx).coerceAtLeast(0)
        return IntOffset(x, y)
    }
}