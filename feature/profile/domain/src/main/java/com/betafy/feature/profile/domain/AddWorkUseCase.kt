package com.betafy.feature.profile.domain

import com.betafy.feature.profile.domain.model.NewWork
import com.betafy.feature.profile.domain.repository.WorksRepository

class AddWorkUseCase(
    private val repository: WorksRepository
) {
    suspend operator fun invoke(work: NewWork): Result<String> {
        val problem = problem(work)
        if (problem != null) return Result.failure(IllegalArgumentException(problem))
        return repository.addWork(work.copy(title = work.title.trim(), description = work.description.trim()))
    }

    private fun problem(work: NewWork): String? {
        if (work.title.isBlank()) return "Введите название произведения"
        if (work.title.trim().length > MAX_TITLE) return "Название не длиннее $MAX_TITLE символов"
        if (work.description.isBlank()) return "Добавьте аннотацию"
        if (work.wordCount <= 0) return "Укажите объём в словах (больше нуля)"
        if (work.language.isBlank()) return "Выберите язык текста"
        if (work.status.isBlank()) return "Выберите стадию готовности"
        if (work.genreIds.isEmpty()) return "Выберите хотя бы один жанр"
        return null
    }

    private companion object {
        const val MAX_TITLE = 255
    }
}
