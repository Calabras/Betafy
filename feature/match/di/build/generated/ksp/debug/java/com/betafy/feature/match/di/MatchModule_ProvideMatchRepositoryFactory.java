package com.betafy.feature.match.di;

import com.betafy.feature.match.data.MatchRemoteDataSource;
import com.betafy.feature.match.domain.MatchRepository;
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
public final class MatchModule_ProvideMatchRepositoryFactory implements Factory<MatchRepository> {
  private final Provider<MatchRemoteDataSource> dataSourceProvider;

  private MatchModule_ProvideMatchRepositoryFactory(
      Provider<MatchRemoteDataSource> dataSourceProvider) {
    this.dataSourceProvider = dataSourceProvider;
  }

  @Override
  public MatchRepository get() {
    return provideMatchRepository(dataSourceProvider.get());
  }

  public static MatchModule_ProvideMatchRepositoryFactory create(
      Provider<MatchRemoteDataSource> dataSourceProvider) {
    return new MatchModule_ProvideMatchRepositoryFactory(dataSourceProvider);
  }

  public static MatchRepository provideMatchRepository(MatchRemoteDataSource dataSource) {
    return Preconditions.checkNotNullFromProvides(MatchModule.INSTANCE.provideMatchRepository(dataSource));
  }
}
