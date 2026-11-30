package com.betafy.feature.match.di;

import com.betafy.feature.match.domain.MatchRepository;
import com.betafy.feature.match.domain.ProposeMatchUseCase;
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
public final class MatchModule_ProvideProposeMatchUseCaseFactory implements Factory<ProposeMatchUseCase> {
  private final Provider<MatchRepository> repositoryProvider;

  private MatchModule_ProvideProposeMatchUseCaseFactory(
      Provider<MatchRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ProposeMatchUseCase get() {
    return provideProposeMatchUseCase(repositoryProvider.get());
  }

  public static MatchModule_ProvideProposeMatchUseCaseFactory create(
      Provider<MatchRepository> repositoryProvider) {
    return new MatchModule_ProvideProposeMatchUseCaseFactory(repositoryProvider);
  }

  public static ProposeMatchUseCase provideProposeMatchUseCase(MatchRepository repository) {
    return Preconditions.checkNotNullFromProvides(MatchModule.INSTANCE.provideProposeMatchUseCase(repository));
  }
}
