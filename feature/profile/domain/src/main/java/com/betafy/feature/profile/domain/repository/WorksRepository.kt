package com.betafy.feature.profile.domain.repository

import com.betafy.feature.profile.domain.model.NewWork

interface WorksRepository {
    /** Создаёт книгу текущего писателя: запись в works и связи в work_genres. Возвращает id книги. */
    suspend fun addWork(work: NewWork): Result<String>
}
