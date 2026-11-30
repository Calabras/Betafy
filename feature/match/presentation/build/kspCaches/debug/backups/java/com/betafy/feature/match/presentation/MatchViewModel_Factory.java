package com.betafy.feature.match.presentation;

import com.betafy.feature.match.domain.LoadIncomingInterestsUseCase;
import com.betafy.feature.match.domain.LoadMatchBoardUseCase;
import com.betafy.feature.match.domain.ProposeMatchUseCase;
import com.betafy.feature.match.domain.SwipeLog;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class MatchViewModel_Factory implements Factory<MatchViewModel> {
  private final Provider<LoadMatchBoardUseCase> loadBoardProvider;

  private final Provider<ProposeMatchUseCase> proposeProvider;

  private final Provider<LoadIncomingInterestsUseCase> incomingProvider;

  private final Provider<SwipeLog> swipesProvider;

  private MatchViewModel_Factory(Provider<LoadMatchBoardUseCase> loadBoardProvider,
      Provider<ProposeMatchUseCase> proposeProvider,
      Provider<LoadIncomingInterestsUseCase> incomingProvider, Provider<SwipeLog> swipesProvider) {
    this.loadBoardProvider = loadBoardProvider;
    this.proposeProvider = proposeProvider;
    this.incomingProvider = incomingProvider;
    this.swipesProvider = swipesProvider;
  }

  @Override
  public MatchViewModel get() {
    return newInstance(loadBoardProvider.get(), proposeProvider.get(), incomingProvider.get(), swipesProvider.get());
  }

  public static MatchViewModel_Factory create(Provider<LoadMatchBoardUseCase> loadBoardProvider,
      Provider<ProposeMatchUseCase> proposeProvider,
      Provider<LoadIncomingInterestsUseCase> incomingProvider, Provider<SwipeLog> swipesProvider) {
    return new MatchViewModel_Factory(loadBoardProvider, proposeProvider, incomingProvider, swipesProvider);
  }

  public static MatchViewModel newInstance(LoadMatchBoardUseCase loadBoard,
      ProposeMatchUseCase propose, LoadIncomingInterestsUseCase incoming, SwipeLog swipes) {
    return new MatchViewModel(loadBoard, propose, incoming, swipes);
  }
}
