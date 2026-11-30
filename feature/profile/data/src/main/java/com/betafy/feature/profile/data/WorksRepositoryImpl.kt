package com.betafy.feature.profile.data

import com.betafy.feature.profile.data.ProfileNodes as N
import com.betafy.feature.profile.domain.model.NewWork
import com.betafy.feature.profile.domain.repository.WorksRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/**
 * Пишет в те же узлы и поля, которые читает MyProfileRepositoryImpl:
 *   works/{workId}               — writer_id, title, description, word_count, language, status, created_at
 *   work_genres/{workId}/{genreId} = true
 * Поэтому добавленная книга сразу появляется в профиле писателя.
 */
@Singleton
class WorksRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : WorksRepository {

    override suspend fun addWork(work: NewWork): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Нужно войти в аккаунт"))
        return try {
            val root = database.reference
            val workId = root.child(N.WORKS).push().key
                ?: return Result.failure(IllegalStateException("Не удалось создать книгу"))

            val updates = HashMap<String, Any?>()
            updates["${N.WORKS}/$workId"] = mapOf(
                N.WRITER_ID to uid,
                N.TITLE to work.title,
                N.DESCRIPTION to work.description,
                N.WORD_COUNT to work.wordCount,
                N.LANGUAGE to work.language,
                N.STATUS to work.status,
                CREATED_AT to ServerValue.TIMESTAMP
            )
            work.genreIds.forEach { genreId ->
                updates["${N.WORK_GENRES}/$workId/$genreId"] = true
            }

            // Одна атомарная запись: книга и её жанры сохраняются вместе
            withTimeout(TIMEOUT_MS) { root.updateChildren(updates).await() }
            Result.success(workId)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Нет связи с базой. Проверьте интернет"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val text = e.message.orEmpty()
            val message = if (text.contains("permission", ignoreCase = true)) {
                "Нет доступа к сохранению книг, правила базы для works ещё не открыты"
            } else {
                "Не удалось сохранить книгу"
            }
            Result.failure(IllegalStateException(message))
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000L
        const val CREATED_AT = "created_at"
    }
}
