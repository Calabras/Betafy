package com.betafy.feature.profile.presentation

object ProfileRoutes {
    const val ARG_KIND = "kind"
    const val ARG_EDIT = "edit"

    /** Шаблон маршрута для NavGraph: profile/READER?edit=true */
    const val PATTERN = "profile/{$ARG_KIND}?$ARG_EDIT={$ARG_EDIT}"

    /** Создание профиля */
    fun create(kind: ProfileKind): String = "profile/${kind.name}?$ARG_EDIT=false"

    /** Редактирование существующего профиля */
    fun edit(kind: ProfileKind): String = "profile/${kind.name}?$ARG_EDIT=true"
}

enum class ProfileKind {
    READER,
    WRITER
}