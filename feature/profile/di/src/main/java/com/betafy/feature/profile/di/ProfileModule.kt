package com.betafy.feature.profile.di

import android.content.Context
import com.betafy.feature.profile.data.FileProfileTrace
import com.betafy.feature.profile.data.ProfileRemoteDataSource
import com.betafy.feature.profile.data.ProfileRepositoryImpl
import com.betafy.feature.profile.domain.GetFeedbackTypesUseCase
import com.betafy.feature.profile.domain.GetGenresUseCase
import com.betafy.feature.profile.domain.GetReaderProfileUseCase
import com.betafy.feature.profile.domain.GetWriterProfileUseCase
import com.betafy.feature.profile.domain.repository.ProfileRepository
import com.betafy.feature.profile.domain.ProfileTrace
import com.betafy.feature.profile.domain.SaveReaderProfileUseCase
import com.betafy.feature.profile.domain.SaveWriterProfileUseCase
import com.google.firebase.database.FirebaseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {

    @Provides
    @Singleton
    fun provideProfileTrace(
        @ApplicationContext context: Context
    ): ProfileTrace = FileProfileTrace(context)

    @Provides
    @Singleton
    fun provideProfileRemoteDataSource(
        database: FirebaseDatabase,
        trace: ProfileTrace
    ): ProfileRemoteDataSource = ProfileRemoteDataSource(database, trace)

    @Provides
    @Singleton
    fun provideProfileRepository(
        dataSource: ProfileRemoteDataSource
    ): ProfileRepository = ProfileRepositoryImpl(dataSource)

    @Provides
    fun provideGetReaderProfileUseCase(
        repository: ProfileRepository
    ): GetReaderProfileUseCase = GetReaderProfileUseCase(repository)

    @Provides
    fun provideSaveReaderProfileUseCase(
        repository: ProfileRepository
    ): SaveReaderProfileUseCase = SaveReaderProfileUseCase(repository)

    @Provides
    fun provideGetWriterProfileUseCase(
        repository: ProfileRepository
    ): GetWriterProfileUseCase = GetWriterProfileUseCase(repository)

    @Provides
    fun provideSaveWriterProfileUseCase(
        repository: ProfileRepository
    ): SaveWriterProfileUseCase = SaveWriterProfileUseCase(repository)

    @Provides
    fun provideGetGenresUseCase(
        repository: ProfileRepository
    ): GetGenresUseCase = GetGenresUseCase(repository)

    @Provides
    fun provideGetFeedbackTypesUseCase(
        repository: ProfileRepository
    ): GetFeedbackTypesUseCase = GetFeedbackTypesUseCase(repository)
}
