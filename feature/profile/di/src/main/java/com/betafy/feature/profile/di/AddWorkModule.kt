package com.betafy.feature.profile.di

import com.betafy.feature.profile.data.WorksRepositoryImpl
import com.betafy.feature.profile.domain.AddWorkUseCase
import com.betafy.feature.profile.domain.repository.WorksRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AddWorkModule {

    @Binds
    abstract fun bindWorksRepository(impl: WorksRepositoryImpl): WorksRepository

    companion object {
        @Provides
        fun provideAddWorkUseCase(repository: WorksRepository): AddWorkUseCase =
            AddWorkUseCase(repository)
    }
}
