package com.betafy.feature.chats.presentation;

import com.betafy.feature.chats.domain.ChatPreferencesStore;
import com.betafy.feature.chats.domain.MarkMessagesReadUseCase;
import com.betafy.feature.chats.domain.ObserveChatsUseCase;
import com.betafy.feature.chats.domain.ObserveMessagesUseCase;
import com.betafy.feature.chats.domain.OpenChatUseCase;
import com.betafy.feature.chats.domain.SendMessageUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class ChatsViewModel_Factory implements Factory<ChatsViewModel> {
  private final Provider<ObserveChatsUseCase> observeChatsProvider;

  private final Provider<ObserveMessagesUseCase> observeMessagesProvider;

  private final Provider<OpenChatUseCase> openChatProvider;

  private final Provider<SendMessageUseCase> sendMessageProvider;

  private final Provider<MarkMessagesReadUseCase> markReadProvider;

  private final Provider<ChatPreferencesStore> preferencesStoreProvider;

  private ChatsViewModel_Factory(Provider<ObserveChatsUseCase> observeChatsProvider,
      Provider<ObserveMessagesUseCase> observeMessagesProvider,
      Provider<OpenChatUseCase> openChatProvider, Provider<SendMessageUseCase> sendMessageProvider,
      Provider<MarkMessagesReadUseCase> markReadProvider,
      Provider<ChatPreferencesStore> preferencesStoreProvider) {
    this.observeChatsProvider = observeChatsProvider;
    this.observeMessagesProvider = observeMessagesProvider;
    this.openChatProvider = openChatProvider;
    this.sendMessageProvider = sendMessageProvider;
    this.markReadProvider = markReadProvider;
    this.preferencesStoreProvider = preferencesStoreProvider;
  }

  @Override
  public ChatsViewModel get() {
    return newInstance(observeChatsProvider.get(), observeMessagesProvider.get(), openChatProvider.get(), sendMessageProvider.get(), markReadProvider.get(), preferencesStoreProvider.get());
  }

  public static ChatsViewModel_Factory create(Provider<ObserveChatsUseCase> observeChatsProvider,
      Provider<ObserveMessagesUseCase> observeMessagesProvider,
      Provider<OpenChatUseCase> openChatProvider, Provider<SendMessageUseCase> sendMessageProvider,
      Provider<MarkMessagesReadUseCase> markReadProvider,
      Provider<ChatPreferencesStore> preferencesStoreProvider) {
    return new ChatsViewModel_Factory(observeChatsProvider, observeMessagesProvider, openChatProvider, sendMessageProvider, markReadProvider, preferencesStoreProvider);
  }

  public static ChatsViewModel newInstance(ObserveChatsUseCase observeChats,
      ObserveMessagesUseCase observeMessages, OpenChatUseCase openChat,
      SendMessageUseCase sendMessage, MarkMessagesReadUseCase markRead,
      ChatPreferencesStore preferencesStore) {
    return new ChatsViewModel(observeChats, observeMessages, openChat, sendMessage, markRead, preferencesStore);
  }
}
