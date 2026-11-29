package com.betafy.feature.chats.domain

data class ChatPreferences(
    val pinned: Set<String> = emptySet(),
    val markedUnread: Set<String> = emptySet()
)

interface ChatPreferencesStore {
    fun load(userId: String): ChatPreferences
    fun save(userId: String, preferences: ChatPreferences)
}
