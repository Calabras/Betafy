package com.betafy.feature.profile.presentation;

import com.betafy.feature.profile.domain.repository.MyProfileRepository;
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
public final class MyProfileViewModel_Factory implements Factory<MyProfileViewModel> {
  private final Provider<MyProfileRepository> repositoryProvider;

  private MyProfileViewModel_Factory(Provider<MyProfileRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public MyProfileViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static MyProfileViewModel_Factory create(
      Provider<MyProfileRepository> repositoryProvider) {
    return new MyProfileViewModel_Factory(repositoryProvider);
  }

  public static MyProfileViewModel newInstance(MyProfileRepository repository) {
    return new MyProfileViewModel(repository);
  }
}
