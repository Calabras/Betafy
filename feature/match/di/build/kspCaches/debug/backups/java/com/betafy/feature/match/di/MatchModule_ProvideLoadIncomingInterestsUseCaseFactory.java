package com.betafy.feature.match.di;

import com.betafy.feature.match.domain.LoadIncomingInterestsUseCase;
import com.betafy.feature.match.domain.MatchRepository;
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
public final class MatchModule_ProvideLoadIncomingInterestsUseCaseFactory implements Factory<LoadIncomingInterestsUseCase> {
  private final Provider<MatchRepository> repositoryProvider;

  private MatchModule_ProvideLoadIncomingInterestsUseCaseFactory(
      Provider<MatchRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public LoadIncomingInterestsUseCase get() {
    return provideLoadIncomingInterestsUseCase(repositoryProvider.get());
  }

  public static MatchModule_ProvideLoadIncomingInterestsUseCaseFactory create(
      Provider<MatchRepository> repositoryProvider) {
    return new MatchModule_ProvideLoadIncomingInterestsUseCaseFactory(repositoryProvider);
  }

  public static LoadIncomingInterestsUseCase provideLoadIncomingInterestsUseCase(
      MatchRepository repository) {
    return Preconditions.checkNotNullFromProvides(MatchModule.INSTANCE.provideLoadIncomingInterestsUseCase(repository));
  }
}
