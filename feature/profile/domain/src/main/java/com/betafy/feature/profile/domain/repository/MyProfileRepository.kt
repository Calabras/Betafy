package com.betafy.feature.profile.domain.repository

import com.betafy.feature.profile.domain.model.MyProfile

interface MyProfileRepository {
    suspend fun loadMyProfile(): Result<MyProfile>
    fun currentUserId(): String?
}