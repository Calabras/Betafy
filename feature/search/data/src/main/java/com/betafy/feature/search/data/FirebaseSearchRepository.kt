package com.betafy.feature.search.data

import com.betafy.feature.search.domain.PublicProfile
import com.betafy.feature.search.domain.SearchBook
import com.betafy.feature.search.domain.SearchCatalog
import com.betafy.feature.search.domain.SearchRepository
import com.betafy.feature.search.domain.SearchRole
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class FirebaseSearchRepository(private val database: FirebaseDatabase) : SearchRepository {
    override suspend fun loadCatalog(): Result<SearchCatalog> = readResult {
        coroutineScope {
            val readers = async { read("ReaderProfiles") }
            val authors = async { read("WriterProfiles") }
            val works = async { read("works") }
            val workGenres = async { read("work_genres") }
            val genres = async { names(read("genres")) }
            val competencies = async { names(read("feedback_types")) }
            val users = async {
                read("Users").children.mapNotNull { row ->
                    row.key?.let { it to identity(row) }
                }.toMap()
            }
            val genreNames = genres.await()
            val competencyNames = competencies.await()
            val identities = users.await()
            val readerCards = readers.await().children.mapNotNull { row ->
                row.key?.let { uid ->
                    profile(uid, SearchRole.READER, row, identities[uid], genreNames, competencyNames)
                }
            }
            val authorCards = authors.await().children.mapNotNull { row ->
                row.key?.let { uid ->
                    profile(uid, SearchRole.AUTHOR, row, identities[uid], emptyMap(), emptyMap())
                }
            }
            val links = workGenres.await()
            val books = works.await().children.mapNotNull { row ->
                val id = row.key ?: return@mapNotNull null
                val title = row.text("title").ifBlank { return@mapNotNull null }
                val writerId = row.text("writer_id")
                val person = identities[writerId]
                val username = person?.second.orEmpty()
                SearchBook(
                    id = id,
                    writerId = writerId,
                    title = title,
                    description = row.text("description"),
                    author = person?.first.orEmpty().ifBlank { username }.ifBlank { "Без имени" },
                    username = username,
                    wordCount = row.text("word_count").toIntOrNull() ?: 0,
                    language = row.text("language"),
                    genres = links.child(id).children.mapNotNull { link ->
                        if (link.value == true) genreNames[link.key] else null
                    }
                )
            }
            SearchCatalog(readerCards + authorCards, genreNames, competencyNames, books)
        }
    }

    override suspend fun loadProfile(role: SearchRole, uid: String): Result<PublicProfile?> = readResult {
        coroutineScope {
            val node = if (role == SearchRole.READER) "ReaderProfiles" else "WriterProfiles"
            val row = read("$node/$uid")
            if (!row.exists()) return@coroutineScope null
            val person = async { identity(read("Users/$uid")) }
            val genres = async { if (role == SearchRole.READER) names(read("genres")) else emptyMap() }
            val competencies = async { if (role == SearchRole.READER) names(read("feedback_types")) else emptyMap() }
            profile(uid, role, row, person.await(), genres.await(), competencies.await())
        }
    }

    private suspend fun read(path: String): DataSnapshot =
        database.reference.child(path).get().await()

    private fun identity(row: DataSnapshot): Pair<String, String> =
        row.text("fullName") to row.text("username")

    private fun names(row: DataSnapshot): Map<String, String> =
        row.children.mapNotNull { child ->
            val id = child.key ?: return@mapNotNull null
            val name = child.text("name").ifBlank { (child.value as? String).orEmpty() }
            name.takeIf(String::isNotBlank)?.let { id to it }
        }.toMap()

    private fun profile(
        uid: String,
        role: SearchRole,
        row: DataSnapshot,
        person: Pair<String, String>?,
        genreNames: Map<String, String>,
        competencyNames: Map<String, String>
    ): PublicProfile {
        val username = person?.second.orEmpty()
        return PublicProfile(
            uid = uid,
            role = role,
            name = person?.first.orEmpty().ifBlank { username }.ifBlank { "Без имени" },
            username = username,
            bio = row.text("bio"),
            language = row.text("preferred_language"),
            experience = row.text("experience_level"),
            genres = tags(row.child("genre_ids"), genreNames),
            competencies = tags(row.child("feedback_type_ids"), competencyNames),
            maxWords = row.text("max_word_count").toIntOrNull() ?: 0,
            available = row.child("is_available").value == true,
            cooperation = row.text("cooperation_type"),
            price = row.text("price").toDoubleOrNull() ?: 0.0
        )
    }

    private fun tags(row: DataSnapshot, names: Map<String, String>): Map<String, String> =
        row.children.mapNotNull { child ->
            val id = child.value as? String ?: return@mapNotNull null
            names[id]?.let { id to it }
        }.toMap()

    private fun DataSnapshot.text(field: String): String =
        child(field).value?.toString()?.trim().orEmpty()

    private suspend fun <T> readResult(action: suspend () -> T): Result<T> = try {
        Result.success(withTimeout(15_000L) { action() })
    } catch (error: TimeoutCancellationException) {
        Result.failure(IllegalStateException("Нет связи с базой. Проверьте интернет", error))
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        val message = error.message.orEmpty().lowercase()
        val userMessage = when {
            "permission" in message -> "Нет доступа к данным"
            "network" in message || "offline" in message || "unavailable" in message ->
                "Нет связи с базой. Проверьте интернет"
            else -> "Не удалось загрузить данные"
        }
        Result.failure(IllegalStateException(userMessage, error))
    }
}
