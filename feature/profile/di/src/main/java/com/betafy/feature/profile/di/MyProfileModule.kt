package com.betafy.feature.profile.di

import com.betafy.feature.profile.data.MyProfileRepositoryImpl
import com.betafy.feature.profile.domain.repository.MyProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class MyProfileModule {

    @Binds
    abstract fun bindMyProfileRepository(impl: MyProfileRepositoryImpl): MyProfileRepository
}