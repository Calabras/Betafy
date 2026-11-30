package com.betafy.feature.profile.domain.model

/** Варианты для полей книги. Язык берём из ProfileChoices.languages, чтобы значения совпадали с профилями. */
object WorkChoices {
    /** works.status — стадия готовности */
    val statuses = listOf(
        "Черновик",
        "Первая редакция",
        "Готово к бета-чтению",
        "Завершено"
    )
}
