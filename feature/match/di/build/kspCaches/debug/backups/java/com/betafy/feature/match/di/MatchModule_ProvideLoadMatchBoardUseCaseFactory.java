package com.betafy.feature.match.di;

import com.betafy.feature.match.domain.LoadMatchBoardUseCase;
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
public final class MatchModule_ProvideLoadMatchBoardUseCaseFactory implements Factory<LoadMatchBoardUseCase> {
  private final Provider<MatchRepository> repositoryProvider;

  private MatchModule_ProvideLoadMatchBoardUseCaseFactory(
      Provider<MatchRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public LoadMatchBoardUseCase get() {
    return provideLoadMatchBoardUseCase(repositoryProvider.get());
  }

  public static MatchModule_ProvideLoadMatchBoardUseCaseFactory create(
      Provider<MatchRepository> repositoryProvider) {
    return new MatchModule_ProvideLoadMatchBoardUseCaseFactory(repositoryProvider);
  }

  public static LoadMatchBoardUseCase provideLoadMatchBoardUseCase(MatchRepository repository) {
    return Preconditions.checkNotNullFromProvides(MatchModule.INSTANCE.provideLoadMatchBoardUseCase(repository));
  }
}
