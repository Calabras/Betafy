package com.betafy.feature.chats.di;

import com.betafy.feature.chats.domain.ChatRepository;
import com.betafy.feature.chats.domain.OpenChatUseCase;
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
public final class ChatModule_ProvideOpenChatUseCaseFactory implements Factory<OpenChatUseCase> {
  private final Provider<ChatRepository> repositoryProvider;

  private ChatModule_ProvideOpenChatUseCaseFactory(Provider<ChatRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public OpenChatUseCase get() {
    return provideOpenChatUseCase(repositoryProvider.get());
  }

  public static ChatModule_ProvideOpenChatUseCaseFactory create(
      Provider<ChatRepository> repositoryProvider) {
    return new ChatModule_ProvideOpenChatUseCaseFactory(repositoryProvider);
  }

  public static OpenChatUseCase provideOpenChatUseCase(ChatRepository repository) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideOpenChatUseCase(repository));
  }
}
