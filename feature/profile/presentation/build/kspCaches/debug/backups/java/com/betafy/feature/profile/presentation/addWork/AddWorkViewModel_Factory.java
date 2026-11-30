package com.betafy.feature.profile.presentation.addWork;

import com.betafy.feature.profile.domain.AddWorkUseCase;
import com.betafy.feature.profile.domain.GetGenresUseCase;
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
public final class AddWorkViewModel_Factory implements Factory<AddWorkViewModel> {
  private final Provider<AddWorkUseCase> addWorkProvider;

  private final Provider<GetGenresUseCase> getGenresProvider;

  private AddWorkViewModel_Factory(Provider<AddWorkUseCase> addWorkProvider,
      Provider<GetGenresUseCase> getGenresProvider) {
    this.addWorkProvider = addWorkProvider;
    this.getGenresProvider = getGenresProvider;
  }

  @Override
  public AddWorkViewModel get() {
    return newInstance(addWorkProvider.get(), getGenresProvider.get());
  }

  public static AddWorkViewModel_Factory create(Provider<AddWorkUseCase> addWorkProvider,
      Provider<GetGenresUseCase> getGenresProvider) {
    return new AddWorkViewModel_Factory(addWorkProvider, getGenresProvider);
  }

  public static AddWorkViewModel newInstance(AddWorkUseCase addWork, GetGenresUseCase getGenres) {
    return new AddWorkViewModel(addWork, getGenres);
  }
}
