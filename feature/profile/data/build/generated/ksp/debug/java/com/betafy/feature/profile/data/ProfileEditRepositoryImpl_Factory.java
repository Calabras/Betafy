package com.betafy.feature.profile.data;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ProfileEditRepositoryImpl_Factory implements Factory<ProfileEditRepositoryImpl> {
  @Override
  public ProfileEditRepositoryImpl get() {
    return newInstance();
  }

  public static ProfileEditRepositoryImpl_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ProfileEditRepositoryImpl newInstance() {
    return new ProfileEditRepositoryImpl();
  }

  private static final class InstanceHolder {
    static final ProfileEditRepositoryImpl_Factory INSTANCE = new ProfileEditRepositoryImpl_Factory();
  }
}
