package com.betafy.feature.profile.data

import com.betafy.feature.profile.domain.repository.ProfileEditRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileEditModule {

    @Binds
    abstract fun bindProfileEditRepository(impl: ProfileEditRepositoryImpl): ProfileEditRepository
}