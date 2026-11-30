package com.betafy.feature.chats.di;

import com.betafy.feature.chats.data.ChatRemoteDataSource;
import com.betafy.feature.chats.domain.ChatRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ChatModule_ProvideChatRepositoryFactory implements Factory<ChatRepository> {
  private final Provider<ChatRemoteDataSource> dataSourceProvider;

  private ChatModule_ProvideChatRepositoryFactory(
      Provider<ChatRemoteDataSource> dataSourceProvider) {
    this.dataSourceProvider = dataSourceProvider;
  }

  @Override
  public ChatRepository get() {
    return provideChatRepository(dataSourceProvider.get());
  }

  public static ChatModule_ProvideChatRepositoryFactory create(
      Provider<ChatRemoteDataSource> dataSourceProvider) {
    return new ChatModule_ProvideChatRepositoryFactory(dataSourceProvider);
  }

  public static ChatRepository provideChatRepository(ChatRemoteDataSource dataSource) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideChatRepository(dataSource));
  }
}
