package com.betafy.feature.chats.data

import android.content.Context
import com.betafy.feature.chats.domain.ChatPreferences
import com.betafy.feature.chats.domain.ChatPreferencesStore

class LocalChatPreferencesStore(context: Context) : ChatPreferencesStore {
    private val storage = context.getSharedPreferences("betafy_chat_preferences", Context.MODE_PRIVATE)

    override fun load(userId: String): ChatPreferences = ChatPreferences(
        pinned = storage.getStringSet("$userId:pinned", null).orEmpty().toSet(),
        markedUnread = storage.getStringSet("$userId:unread", null).orEmpty().toSet()
    )

    override fun save(userId: String, preferences: ChatPreferences) {
        storage.edit()
            .putStringSet("$userId:pinned", preferences.pinned)
            .putStringSet("$userId:unread", preferences.markedUnread)
            .apply()
    }
}
