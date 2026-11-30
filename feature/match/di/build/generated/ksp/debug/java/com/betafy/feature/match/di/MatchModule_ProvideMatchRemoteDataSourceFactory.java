package com.betafy.feature.match.di;

import com.betafy.feature.match.data.MatchRemoteDataSource;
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
public final class MatchModule_ProvideMatchRemoteDataSourceFactory implements Factory<MatchRemoteDataSource> {
  private final Provider<FirebaseDatabase> databaseProvider;

  private MatchModule_ProvideMatchRemoteDataSourceFactory(
      Provider<FirebaseDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public MatchRemoteDataSource get() {
    return provideMatchRemoteDataSource(databaseProvider.get());
  }

  public static MatchModule_ProvideMatchRemoteDataSourceFactory create(
      Provider<FirebaseDatabase> databaseProvider) {
    return new MatchModule_ProvideMatchRemoteDataSourceFactory(databaseProvider);
  }

  public static MatchRemoteDataSource provideMatchRemoteDataSource(FirebaseDatabase database) {
    return Preconditions.checkNotNullFromProvides(MatchModule.INSTANCE.provideMatchRemoteDataSource(database));
  }
}
