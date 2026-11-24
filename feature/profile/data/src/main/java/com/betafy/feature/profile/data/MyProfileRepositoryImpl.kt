package com.betafy.feature.profile.data

import com.betafy.feature.profile.data.ProfileNodes as N
import com.betafy.feature.profile.domain.model.MyProfile
import com.betafy.feature.profile.domain.model.ReaderProfileInfo
import com.betafy.feature.profile.domain.model.RequestInfo
import com.betafy.feature.profile.domain.model.ReviewInfo
import com.betafy.feature.profile.domain.model.UserInfo
import com.betafy.feature.profile.domain.model.WorkInfo
import com.betafy.feature.profile.domain.model.WriterProfileInfo
import com.betafy.feature.profile.domain.repository.MyProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine

@Singleton
class MyProfileRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : MyProfileRepository {

    override suspend fun loadMyProfile(): Result<MyProfile> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Нужно войти в аккаунт"))
        return try {
            Result.success(load(uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun currentUserId(): String? = auth.currentUser?.uid

    private fun node(name: String): DatabaseReference = database.getReference(name)

    private suspend fun load(uid: String): MyProfile = coroutineScope {
        val userJob = async { node(N.USERS).child(uid).snapshot() }
        val readerJob = async { node(N.READER_PROFILES).child(uid).snapshot() }
        val writerJob = async { node(N.WRITER_PROFILES).child(uid).snapshot() }
        val readerAltJob = async { orNull { node(N.READER_PROFILES_ALT).child(uid).snapshot() } }
        val writerAltJob = async { orNull { node(N.WRITER_PROFILES_ALT).child(uid).snapshot() } }
        val genresJob = async { node(N.GENRES).snapshot() }
        val feedbackJob = async { node(N.FEEDBACK_TYPES).snapshot() }
        val matchesJob = async { node(N.MATCHES).orderByChild(N.READER_ID).equalTo(uid).snapshot() }
        val reviewsJob = async { node(N.REVIEWS).orderByChild(N.RECIPIENT_ID).equalTo(uid).snapshot() }
        val worksJob = async { node(N.WORKS).orderByChild(N.WRITER_ID).equalTo(uid).snapshot() }

        val userSnap = userJob.await()
        val readerMain = readerJob.await()
        val readerSnap = if (readerMain.exists()) readerMain else (readerAltJob.await() ?: readerMain)
        val writerMain = writerJob.await()
        val writerSnap = if (writerMain.exists()) writerMain else (writerAltJob.await() ?: writerMain)
        val genreNames = genresJob.await().labels()
        val feedbackNames = feedbackJob.await().labels()
        val readerMatchIds = matchesJob.await().children.mapNotNull { it.key }.toSet()
        val workSnaps = worksJob.await().children.toList()

        val rawReviews = reviewsJob.await().children.map {
            RawReview(
                matchId = it.text(N.MATCH_ID),
                authorId = it.text(N.AUTHOR_ID),
                rating = it.number(N.RATING)?.toInt() ?: 0,
                comment = it.text(N.COMMENT)
            )
        }.reversed()

        val authorNames: Map<String, String> = rawReviews
            .map { it.authorId }
            .filter { it.isNotBlank() }
            .distinct()
            .map { id ->
                async { id to (orNull { node(N.USERS).child(id).snapshot().shownName() } ?: "") }
            }
            .awaitAll()
            .toMap()

        val readerReviews = rawReviews.filter { it.matchId in readerMatchIds }
        val writerReviews = rawReviews.filter { it.matchId !in readerMatchIds }

        val reader = if (readerSnap.exists()) {
            ReaderProfileInfo(
                bio = readerSnap.text(N.BIO),
                experienceLevel = readerSnap.text(N.EXPERIENCE_LEVEL),
                preferredLanguage = readerSnap.text(N.PREFERRED_LANGUAGE),
                maxWordCount = readerSnap.number(N.MAX_WORD_COUNT)?.toInt(),
                isAvailable = readerSnap.flag(N.IS_AVAILABLE),
                cooperationType = readerSnap.text(N.COOPERATION_TYPE),
                price = readerSnap.number(N.PRICE)?.toDouble(),
                genres = readerSnap.idList(N.GENRE_IDS).map { genreNames[it] ?: it },
                feedbackTypes = readerSnap.idList(N.FEEDBACK_TYPE_IDS).map { feedbackNames[it] ?: it },
                matchesCount = readerMatchIds.size,
                reviews = readerReviews.map { it.toInfo(authorNames) },
                genreIds = readerSnap.idList(N.GENRE_IDS),
                feedbackTypeIds = readerSnap.idList(N.FEEDBACK_TYPE_IDS)
            )
        } else {
            null
        }

        val writer = if (writerSnap.exists()) {
            val details = workSnaps.map { work ->
                async {
                    val id = work.key.orEmpty()
                    val genresDeferred = async { node(N.WORK_GENRES).child(id).snapshot() }
                    val requestsDeferred = async {
                        node(N.BETA_REQUESTS).orderByChild(N.WORK_ID).equalTo(id).snapshot()
                    }
                    val title = work.text(N.TITLE)
                    val info = WorkInfo(
                        id = id,
                        title = title,
                        wordCount = work.number(N.WORD_COUNT)?.toInt(),
                        language = work.text(N.LANGUAGE),
                        status = work.text(N.STATUS),
                        genres = genresDeferred.await().children.mapNotNull { genreNames[it.key] }
                    )
                    val requests = requestsDeferred.await().children.map {
                        RequestInfo(
                            id = it.key.orEmpty(),
                            workTitle = title,
                            description = it.text(N.DESCRIPTION),
                            deadline = it.text(N.DEADLINE),
                            cooperationType = it.text(N.COOPERATION_TYPE),
                            status = it.text(N.STATUS)
                        )
                    }
                    info to requests
                }
            }.awaitAll()

            WriterProfileInfo(
                bio = writerSnap.text(N.BIO),
                experienceLevel = writerSnap.text(N.EXPERIENCE_LEVEL),
                preferredLanguage = writerSnap.text(N.PREFERRED_LANGUAGE),
                works = details.map { it.first },
                requests = details.flatMap { it.second },
                reviews = writerReviews.map { it.toInfo(authorNames) }
            )
        } else {
            null
        }

        MyProfile(
            user = UserInfo(
                uid = uid,
                fullName = userSnap.text(N.FULL_NAME),
                username = userSnap.text(N.USERNAME),
                avatarUrl = userSnap.text(N.AVATAR_URL)
            ),
            reader = reader,
            writer = writer
        )
    }
}

private data class RawReview(
    val matchId: String,
    val authorId: String,
    val rating: Int,
    val comment: String
) {
    fun toInfo(names: Map<String, String>) = ReviewInfo(
        authorName = names[authorId].orEmpty().ifBlank { "Пользователь" },
        rating = rating,
        comment = comment
    )
}

private suspend fun Query.snapshot(): DataSnapshot = suspendCancellableCoroutine { continuation ->
    get()
        .addOnSuccessListener { continuation.resume(it) }
        .addOnFailureListener { continuation.resumeWithException(it) }
}

private suspend fun <T> orNull(block: suspend () -> T): T? = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    null
}

private fun DataSnapshot.text(key: String): String = child(key).value?.toString().orEmpty()

private fun DataSnapshot.number(key: String): Number? = when (val raw = child(key).value) {
    is Number -> raw
    is String -> raw.toDoubleOrNull()
    else -> null
}

private fun DataSnapshot.idList(key: String): List<String> =
    child(key).children.mapNotNull { it.value?.toString() }.filter { it.isNotBlank() }

private fun DataSnapshot.flag(key: String): Boolean = child(key).value as? Boolean ?: false

private fun DataSnapshot.shownName(): String =
    text(N.FULL_NAME).ifBlank { text(N.USERNAME) }

private fun DataSnapshot.labels(): Map<String, String> = children.mapNotNull { item ->
    val key = item.key ?: return@mapNotNull null
    val name = item.text(N.NAME).ifBlank { item.value as? String ?: "" }
    if (name.isBlank()) null else key to name
}.toMap()