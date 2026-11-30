package com.betafy.feature.chats.di;

import com.betafy.feature.chats.domain.ChatRepository;
import com.betafy.feature.chats.domain.SendMessageUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class ChatModule_ProvideSendMessageUseCaseFactory implements Factory<SendMessageUseCase> {
  private final Provider<ChatRepository> repositoryProvider;

  private ChatModule_ProvideSendMessageUseCaseFactory(Provider<ChatRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public SendMessageUseCase get() {
    return provideSendMessageUseCase(repositoryProvider.get());
  }

  public static ChatModule_ProvideSendMessageUseCaseFactory create(
      Provider<ChatRepository> repositoryProvider) {
    return new ChatModule_ProvideSendMessageUseCaseFactory(repositoryProvider);
  }

  public static SendMessageUseCase provideSendMessageUseCase(ChatRepository repository) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideSendMessageUseCase(repository));
  }
}
