package com.betafy.feature.profile.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ProfileDeleteRepositoryImpl_Factory implements Factory<ProfileDeleteRepositoryImpl> {
  private final Provider<FirebaseAuth> authProvider;

  private final Provider<FirebaseDatabase> databaseProvider;

  private ProfileDeleteRepositoryImpl_Factory(Provider<FirebaseAuth> authProvider,
      Provider<FirebaseDatabase> databaseProvider) {
    this.authProvider = authProvider;
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ProfileDeleteRepositoryImpl get() {
    return newInstance(authProvider.get(), databaseProvider.get());
  }

  public static ProfileDeleteRepositoryImpl_Factory create(Provider<FirebaseAuth> authProvider,
      Provider<FirebaseDatabase> databaseProvider) {
    return new ProfileDeleteRepositoryImpl_Factory(authProvider, databaseProvider);
  }

  public static ProfileDeleteRepositoryImpl newInstance(FirebaseAuth auth,
      FirebaseDatabase database) {
    return new ProfileDeleteRepositoryImpl(auth, database);
  }
}
