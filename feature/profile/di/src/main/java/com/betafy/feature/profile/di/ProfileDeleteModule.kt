package com.betafy.feature.profile.di

import com.betafy.feature.profile.data.ProfileDeleteRepositoryImpl
import com.betafy.feature.profile.domain.repository.ProfileDeleteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileDeleteModule {

    @Binds
    abstract fun bindProfileDeleteRepository(impl: ProfileDeleteRepositoryImpl): ProfileDeleteRepository
}