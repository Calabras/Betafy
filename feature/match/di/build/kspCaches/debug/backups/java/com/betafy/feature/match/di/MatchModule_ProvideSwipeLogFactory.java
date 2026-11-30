package com.betafy.feature.match.di;

import android.content.Context;
import com.betafy.feature.match.domain.SwipeLog;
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
public final class MatchModule_ProvideSwipeLogFactory implements Factory<SwipeLog> {
  private final Provider<Context> contextProvider;

  private MatchModule_ProvideSwipeLogFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public SwipeLog get() {
    return provideSwipeLog(contextProvider.get());
  }

  public static MatchModule_ProvideSwipeLogFactory create(Provider<Context> contextProvider) {
    return new MatchModule_ProvideSwipeLogFactory(contextProvider);
  }

  public static SwipeLog provideSwipeLog(Context context) {
    return Preconditions.checkNotNullFromProvides(MatchModule.INSTANCE.provideSwipeLog(context));
  }
}
