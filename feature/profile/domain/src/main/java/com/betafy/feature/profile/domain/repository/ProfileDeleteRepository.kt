package com.betafy.feature.profile.domain.repository

interface ProfileDeleteRepository {
    suspend fun deleteReader(): Result<Unit>
    suspend fun deleteWriter(): Result<Unit>
}