package com.betafy.feature.chats.di;

import com.betafy.feature.chats.domain.ChatRepository;
import com.betafy.feature.chats.domain.ObserveChatsUseCase;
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
public final class ChatModule_ProvideObserveChatsUseCaseFactory implements Factory<ObserveChatsUseCase> {
  private final Provider<ChatRepository> repositoryProvider;

  private ChatModule_ProvideObserveChatsUseCaseFactory(
      Provider<ChatRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ObserveChatsUseCase get() {
    return provideObserveChatsUseCase(repositoryProvider.get());
  }

  public static ChatModule_ProvideObserveChatsUseCaseFactory create(
      Provider<ChatRepository> repositoryProvider) {
    return new ChatModule_ProvideObserveChatsUseCaseFactory(repositoryProvider);
  }

  public static ObserveChatsUseCase provideObserveChatsUseCase(ChatRepository repository) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideObserveChatsUseCase(repository));
  }
}
