package com.betafy.feature.chats.di;

import com.betafy.feature.chats.data.ChatRemoteDataSource;
import com.google.firebase.database.FirebaseDatabase;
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
public final class ChatModule_ProvideChatRemoteDataSourceFactory implements Factory<ChatRemoteDataSource> {
  private final Provider<FirebaseDatabase> databaseProvider;

  private ChatModule_ProvideChatRemoteDataSourceFactory(
      Provider<FirebaseDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ChatRemoteDataSource get() {
    return provideChatRemoteDataSource(databaseProvider.get());
  }

  public static ChatModule_ProvideChatRemoteDataSourceFactory create(
      Provider<FirebaseDatabase> databaseProvider) {
    return new ChatModule_ProvideChatRemoteDataSourceFactory(databaseProvider);
  }

  public static ChatRemoteDataSource provideChatRemoteDataSource(FirebaseDatabase database) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideChatRemoteDataSource(database));
  }
}
