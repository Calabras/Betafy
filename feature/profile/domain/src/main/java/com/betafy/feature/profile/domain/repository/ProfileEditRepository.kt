package com.betafy.feature.profile.domain.repository

import com.betafy.feature.profile.domain.model.FeedbackType
import com.betafy.feature.profile.domain.model.Genre
import com.betafy.feature.profile.domain.model.ReaderProfile
import com.betafy.feature.profile.domain.model.WriterProfile

/**
 * Если у вас уже есть подобный репозиторий (например ProfileRepository) —
 * просто добавьте в него методы updateReader / updateWriter.
 * Реализация должна ходить в ваш бэкенд методом PUT/PATCH.
 */
interface ProfileEditRepository {
    suspend fun genres(): Result<List<Genre>>
    suspend fun feedbackTypes(): Result<List<FeedbackType>>

    suspend fun createReader(profile: ReaderProfile): Result<Unit>
    suspend fun updateReader(profile: ReaderProfile): Result<Unit>

    suspend fun createWriter(profile: WriterProfile): Result<Unit>
    suspend fun updateWriter(profile: WriterProfile): Result<Unit>
}