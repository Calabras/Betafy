package com.betafy.feature.search.di

import com.betafy.feature.search.data.FirebaseSearchRepository
import com.betafy.feature.search.domain.SearchRepository
import com.google.firebase.database.FirebaseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object SearchModule {
    @Provides
    fun provideSearchRepository(database: FirebaseDatabase): SearchRepository =
        FirebaseSearchRepository(database)
}
