package com.betafy.feature.chats.di;

import com.betafy.feature.chats.domain.ChatRepository;
import com.betafy.feature.chats.domain.ObserveMessagesUseCase;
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
public final class ChatModule_ProvideObserveMessagesUseCaseFactory implements Factory<ObserveMessagesUseCase> {
  private final Provider<ChatRepository> repositoryProvider;

  private ChatModule_ProvideObserveMessagesUseCaseFactory(
      Provider<ChatRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ObserveMessagesUseCase get() {
    return provideObserveMessagesUseCase(repositoryProvider.get());
  }

  public static ChatModule_ProvideObserveMessagesUseCaseFactory create(
      Provider<ChatRepository> repositoryProvider) {
    return new ChatModule_ProvideObserveMessagesUseCaseFactory(repositoryProvider);
  }

  public static ObserveMessagesUseCase provideObserveMessagesUseCase(ChatRepository repository) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideObserveMessagesUseCase(repository));
  }
}
