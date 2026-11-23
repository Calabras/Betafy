package com.betafy.feature.profile.data

import com.betafy.feature.profile.domain.model.FeedbackType
import com.betafy.feature.profile.domain.model.Genre
import com.betafy.feature.profile.domain.model.ReaderProfile
import com.betafy.feature.profile.domain.model.WriterProfile
import com.betafy.feature.profile.domain.repository.ProfileEditRepository
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await


private const val DB_URL = "https://betafy-48c29-default-rtdb.europe-west1.firebasedatabase.app"
private const val READERS = "beta_reader_profiles"
private const val WRITERS = "writer_profiles"
private const val GENRES = "genres"
private const val FEEDBACK_TYPES = "feedback_types"
private const val READER_GENRES = "reader_genres"
private const val READER_FEEDBACK_TYPES = "reader_feedback_types"

@Singleton
class ProfileEditRepositoryImpl @Inject constructor() : ProfileEditRepository {

    private val root: DatabaseReference by lazy {
        FirebaseDatabase.getInstance(DB_URL).reference
    }

    override suspend fun genres(): Result<List<Genre>> = runCatching {
        root.child(GENRES).get().await().children
            .map { it.toNamed { id, name -> Genre(id = id, name = name) } }
    }

    override suspend fun feedbackTypes(): Result<List<FeedbackType>> = runCatching {
        root.child(FEEDBACK_TYPES).get().await().children
            .map { it.toNamed { id, name -> FeedbackType(id = id, name = name) } }
    }

    override suspend fun createReader(profile: ReaderProfile): Result<Unit> = runCatching {
        if (root.child(READERS).child(profile.userId).get().await().exists()) {
            error("Профиль ридера уже существует")
        }
        writeReader(profile)
    }

    override suspend fun updateReader(profile: ReaderProfile): Result<Unit> = runCatching {
        writeReader(profile)
    }

    override suspend fun createWriter(profile: WriterProfile): Result<Unit> = runCatching {
        if (root.child(WRITERS).child(profile.userId).get().await().exists()) {
            error("Профиль писателя уже существует")
        }
        writeWriter(profile)
    }

    override suspend fun updateWriter(profile: WriterProfile): Result<Unit> = runCatching {
        writeWriter(profile)
    }

    /**
     * Одна атомарная запись по нескольким путям. Поля профиля пишутся по одному,
     * поэтому рейтинг, отзывы и мэтчи не затираются. Связующие узлы заменяются целиком.
     */
    private suspend fun writeReader(p: ReaderProfile) {
        val base = "$READERS/${p.userId}"
        val updates = mapOf<String, Any?>(
            "$base/user_id" to p.userId,
            "$base/bio" to p.bio,
            "$base/experience_level" to p.experienceLevel,
            "$base/preferred_language" to p.preferredLanguage,
            "$base/max_word_count" to p.maxWordCount,
            "$base/is_available" to p.isAvailable,
            "$base/cooperation_type" to p.cooperationType,
            "$base/price" to p.price,
            "$READER_GENRES/${p.userId}" to p.genreIds.associateWith { true }.ifEmpty { null },
            "$READER_FEEDBACK_TYPES/${p.userId}" to p.feedbackTypeIds.associateWith { true }.ifEmpty { null }
        )
        root.updateChildren(updates).await()
    }

    private suspend fun writeWriter(p: WriterProfile) {
        val base = "$WRITERS/${p.userId}"
        val updates = mapOf<String, Any?>(
            "$base/user_id" to p.userId,
            "$base/bio" to p.bio,
            "$base/experience_level" to p.experienceLevel,
            "$base/preferred_language" to p.preferredLanguage
        )
        root.updateChildren(updates).await()
    }

    /** Узел может быть либо строкой-названием, либо объектом с полем name. */
    private fun <T> DataSnapshot.toNamed(build: (id: String, name: String) -> T): T {
        val id = key.orEmpty()
        val name = (value as? String) ?: child("name").getValue(String::class.java) ?: id
        return build(id, name)
    }
}