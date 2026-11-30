package com.betafy.feature.chats.di;

import com.betafy.feature.chats.domain.ChatRepository;
import com.betafy.feature.chats.domain.MarkMessagesReadUseCase;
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
public final class ChatModule_ProvideMarkMessagesReadUseCaseFactory implements Factory<MarkMessagesReadUseCase> {
  private final Provider<ChatRepository> repositoryProvider;

  private ChatModule_ProvideMarkMessagesReadUseCaseFactory(
      Provider<ChatRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public MarkMessagesReadUseCase get() {
    return provideMarkMessagesReadUseCase(repositoryProvider.get());
  }

  public static ChatModule_ProvideMarkMessagesReadUseCaseFactory create(
      Provider<ChatRepository> repositoryProvider) {
    return new ChatModule_ProvideMarkMessagesReadUseCaseFactory(repositoryProvider);
  }

  public static MarkMessagesReadUseCase provideMarkMessagesReadUseCase(ChatRepository repository) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideMarkMessagesReadUseCase(repository));
  }
}
