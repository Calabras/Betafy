package com.betafy.feature.profile.data

import com.betafy.feature.profile.data.ProfileNodes as N
import com.betafy.feature.profile.domain.repository.ProfileDeleteRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

@Singleton
class ProfileDeleteRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : ProfileDeleteRepository {

    override suspend fun deleteReader(): Result<Unit> = delete(
        listOf(
            ReaderProfileMapper.NODE,
            N.READER_PROFILES,
            N.READER_PROFILES_ALT,
            N.READER_GENRES,
            N.READER_FEEDBACK_TYPES
        )
    )

    override suspend fun deleteWriter(): Result<Unit> = delete(
        listOf(
            WriterProfileMapper.NODE,
            N.WRITER_PROFILES,
            N.WRITER_PROFILES_ALT
        )
    )

    private suspend fun delete(nodes: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Нужно войти в аккаунт"))
        return try {
            val updates: Map<String, Any?> = nodes.distinct().associate { "$it/$uid" to null }
            database.reference.updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Не удалось удалить профиль: ${e.message.orEmpty()}"))
        }
    }
}