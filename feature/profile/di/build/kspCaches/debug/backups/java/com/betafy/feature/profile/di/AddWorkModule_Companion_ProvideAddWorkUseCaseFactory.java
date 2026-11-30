package com.betafy.feature.profile.di;

import com.betafy.feature.profile.domain.AddWorkUseCase;
import com.betafy.feature.profile.domain.repository.WorksRepository;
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
public final class AddWorkModule_Companion_ProvideAddWorkUseCaseFactory implements Factory<AddWorkUseCase> {
  private final Provider<WorksRepository> repositoryProvider;

  private AddWorkModule_Companion_ProvideAddWorkUseCaseFactory(
      Provider<WorksRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AddWorkUseCase get() {
    return provideAddWorkUseCase(repositoryProvider.get());
  }

  public static AddWorkModule_Companion_ProvideAddWorkUseCaseFactory create(
      Provider<WorksRepository> repositoryProvider) {
    return new AddWorkModule_Companion_ProvideAddWorkUseCaseFactory(repositoryProvider);
  }

  public static AddWorkUseCase provideAddWorkUseCase(WorksRepository repository) {
    return Preconditions.checkNotNullFromProvides(AddWorkModule.Companion.provideAddWorkUseCase(repository));
  }
}
