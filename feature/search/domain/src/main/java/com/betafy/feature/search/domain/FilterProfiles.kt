package com.betafy.feature.search.domain

data class SearchFilters(
    val genres: Set<String> = emptySet(),
    val competencies: Set<String> = emptySet(),
    val cooperation: Set<String> = emptySet(),
    val minWords: Int = 0,
    val availableOnly: Boolean = false,
    val language: String? = null,
    val experience: Set<String> = emptySet()
)

fun filterProfiles(
    profiles: List<PublicProfile>,
    role: SearchRole,
    query: String,
    filters: SearchFilters,
    sort: SearchSort
): List<PublicProfile> {
    val words = query.searchWords()
    val byName = compareBy<PublicProfile> { it.name.normalized() }.thenBy { it.uid }
    val order = when {
        role == SearchRole.AUTHOR || sort == SearchSort.NAME -> byName
        sort == SearchSort.AVAILABLE_FIRST -> compareByDescending(PublicProfile::available).then(byName)
        else -> compareByDescending(PublicProfile::maxWords).then(byName)
    }
    return profiles.filter { profile ->
        profile.role == role &&
            (filters.language == null || profile.language == filters.language) &&
            (filters.experience.isEmpty() || profile.experience in filters.experience) &&
            (role == SearchRole.AUTHOR || profile.matchesReaderFilters(filters)) &&
            profile.matchesWords(words)
    }.sortedWith(order)
}

private fun PublicProfile.matchesReaderFilters(filters: SearchFilters): Boolean =
    (!filters.availableOnly || available) &&
        maxWords >= filters.minWords &&
        (filters.genres.isEmpty() || genres.keys.any { it in filters.genres }) &&
        (filters.competencies.isEmpty() || competencies.keys.any { it in filters.competencies }) &&
        (filters.cooperation.isEmpty() || cooperation.normalized() in filters.cooperation)

private fun PublicProfile.matchesWords(words: List<String>): Boolean {
    if (words.isEmpty()) return true
    val fields = (listOf(name, username, bio) + genres.values + competencies.values).map(String::normalized)
    return words.all { word -> matchesWord(word, username, fields) }
}

fun filterBooks(books: List<SearchBook>, query: String): List<SearchBook> {
    val words = query.searchWords()
    return books.filter { book ->
        val fields = (listOf(book.title, book.description, book.author, book.username) + book.genres)
            .map(String::normalized)
        words.all { word -> matchesWord(word, book.username, fields) }
    }.sortedBy { it.title.normalized() }
}

private fun String.searchWords(): List<String> =
    trim().normalized().split(Regex("\\s+")).filter { it.isNotEmpty() && it != "@" }

private fun matchesWord(word: String, username: String, fields: List<String>): Boolean =
    if (word.startsWith('@')) word.drop(1) in username.normalized() else fields.any { word in it }

private fun String.normalized(): String = lowercase().replace('ё', 'е')
