package com.betafy.betafyapp.core.uikit.components

data class GenreOption(val id: String, val name: String)

internal data class GenreGroup(
    val title: String,
    val genres: List<GenreOption>
)

internal object GenreTaxonomy {

    const val OTHER = "Другое"

    val groups: List<Pair<String, List<String>>> = listOf(
        "Фэнтези" to listOf(
            "Фэнтези",
            "Эпическое фэнтези",
            "Героическое фэнтези",
            "Тёмное фэнтези",
            "Городское фэнтези",
            "Любовное фэнтези",
            "Боевое фэнтези",
            "Историческое фэнтези",
            "Сказочное фэнтези",
            "Славянское фэнтези",
            "Магическая академия",
            "ЛитРПГ",
            "Юмористическое фэнтези"
        ),
        "Фантастика" to listOf(
            "Фантастика",
            "Научная фантастика",
            "Космическая фантастика",
            "Боевая фантастика",
            "Киберпанк",
            "Постапокалипсис",
            "Антиутопия",
            "Альтернативная история",
            "Попаданцы",
            "Социальная фантастика",
            "Юмористическая фантастика"
        ),
        "Любовные романы" to listOf(
            "Романтика",
            "Современные любовные романы",
            "Исторические любовные романы",
            "Романтическая комедия",
            "Любовная фантастика",
            "Короткие любовные романы"
        ),
        "Детективы и триллеры" to listOf(
            "Детектив",
            "Триллер",
            "Классический детектив",
            "Полицейский детектив",
            "Криминал",
            "Шпионский детектив",
            "Психологический триллер",
            "Иронический детектив"
        ),
        "Мистика и ужасы" to listOf(
            "Мистика",
            "Ужасы",
            "Паранормальное",
            "Готика",
            "Городские легенды"
        ),
        "Проза" to listOf(
            "Драма",
            "Современная проза",
            "Классическая проза",
            "Психологическая проза",
            "Семейная сага",
            "Магический реализм"
        ),
        "История и приключения" to listOf(
            "Исторический роман",
            "Историческая проза",
            "Военная проза",
            "Приключения"
        ),
        "Young Adult" to listOf(
            "Young Adult",
            "Подростковая проза",
            "Школьные истории"
        ),
        "Юмор и сатира" to listOf(
            "Юмор",
            "Сатира"
        ),
        "Разное" to listOf(
            "Фанфикшн",
            "Поэзия",
            "Эссе",
            "Публицистика",
            "Биографии"
        )
    )

    private val aliases: Map<String, String> = mapOf(
        "sci-fi" to "Фантастика",
        "sci fi" to "Фантастика",
        "science fiction" to "Фантастика"
    )

    private val titleByName: Map<String, String> = buildMap {
        groups.forEach { (title, names) -> names.forEach { put(norm(it), title) } }
        aliases.forEach { (name, title) -> put(norm(name), title) }
    }

    private val orderByName: Map<String, Int> = groups
        .flatMap { it.second }
        .withIndex()
        .associate { norm(it.value) to it.index }

    fun group(genres: List<GenreOption>): List<GenreGroup> {
        val byTitle = genres.groupBy { titleByName[norm(it.name)] ?: OTHER }
        val titles = groups.map { it.first } + OTHER
        return titles.mapNotNull { title ->
            val list = byTitle[title] ?: return@mapNotNull null
            GenreGroup(
                title = title,
                genres = list.sortedWith(
                    compareBy({ orderByName[norm(it.name)] ?: Int.MAX_VALUE }, { it.name })
                )
            )
        }
    }

    private fun norm(value: String): String = value.trim().lowercase()
}
