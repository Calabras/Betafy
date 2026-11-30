package com.betafy.feature.profile.domain.model

/** Данные новой книги, которые писатель вводит на странице добавления (таблица works). */
data class NewWork(
    val title: String,
    val description: String,
    val wordCount: Int,
    val language: String,
    val status: String,
    val genreIds: List<String>
)
