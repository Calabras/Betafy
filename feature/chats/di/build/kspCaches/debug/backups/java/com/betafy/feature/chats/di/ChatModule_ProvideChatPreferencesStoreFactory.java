package com.betafy.feature.chats.di;

import android.content.Context;
import com.betafy.feature.chats.domain.ChatPreferencesStore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class ChatModule_ProvideChatPreferencesStoreFactory implements Factory<ChatPreferencesStore> {
  private final Provider<Context> contextProvider;

  private ChatModule_ProvideChatPreferencesStoreFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ChatPreferencesStore get() {
    return provideChatPreferencesStore(contextProvider.get());
  }

  public static ChatModule_ProvideChatPreferencesStoreFactory create(
      Provider<Context> contextProvider) {
    return new ChatModule_ProvideChatPreferencesStoreFactory(contextProvider);
  }

  public static ChatPreferencesStore provideChatPreferencesStore(Context context) {
    return Preconditions.checkNotNullFromProvides(ChatModule.INSTANCE.provideChatPreferencesStore(context));
  }
}
