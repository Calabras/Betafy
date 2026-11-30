package com.betafy.feature.profile.presentation.profileEdit;

import androidx.lifecycle.SavedStateHandle;
import com.betafy.feature.profile.domain.repository.MyProfileRepository;
import com.betafy.feature.profile.domain.repository.ProfileDeleteRepository;
import com.betafy.feature.profile.domain.repository.ProfileRepository;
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
public final class ProfileEditViewModel_Factory implements Factory<ProfileEditViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<MyProfileRepository> myProfileRepositoryProvider;

  private final Provider<ProfileRepository> repositoryProvider;

  private final Provider<ProfileDeleteRepository> deleteRepositoryProvider;

  private ProfileEditViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MyProfileRepository> myProfileRepositoryProvider,
      Provider<ProfileRepository> repositoryProvider,
      Provider<ProfileDeleteRepository> deleteRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.myProfileRepositoryProvider = myProfileRepositoryProvider;
    this.repositoryProvider = repositoryProvider;
    this.deleteRepositoryProvider = deleteRepositoryProvider;
  }

  @Override
  public ProfileEditViewModel get() {
    return newInstance(savedStateHandleProvider.get(), myProfileRepositoryProvider.get(), repositoryProvider.get(), deleteRepositoryProvider.get());
  }

  public static ProfileEditViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MyProfileRepository> myProfileRepositoryProvider,
      Provider<ProfileRepository> repositoryProvider,
      Provider<ProfileDeleteRepository> deleteRepositoryProvider) {
    return new ProfileEditViewModel_Factory(savedStateHandleProvider, myProfileRepositoryProvider, repositoryProvider, deleteRepositoryProvider);
  }

  public static ProfileEditViewModel newInstance(SavedStateHandle savedStateHandle,
      MyProfileRepository myProfileRepository, ProfileRepository repository,
      ProfileDeleteRepository deleteRepository) {
    return new ProfileEditViewModel(savedStateHandle, myProfileRepository, repository, deleteRepository);
  }
}
