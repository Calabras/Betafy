package com.betafy.feature.profile.domain.model

data class UserInfo(
    val uid: String,
    val fullName: String,
    val username: String,
    val avatarUrl: String
)

data class ReviewInfo(
    val authorName: String,
    val rating: Int,
    val comment: String
)

data class ReaderProfileInfo(
    val bio: String,
    val experienceLevel: String,
    val preferredLanguage: String,
    val maxWordCount: Int?,
    val isAvailable: Boolean,
    val cooperationType: String,
    val price: Double?,
    val genres: List<String>,
    val feedbackTypes: List<String>,
    val matchesCount: Int,
    val reviews: List<ReviewInfo>,
    val genreIds: List<String> = emptyList(),
    val feedbackTypeIds: List<String> = emptyList()
) {
    val rating: Double?
        get() = reviews.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
}

data class WorkInfo(
    val id: String,
    val title: String,
    val wordCount: Int?,
    val language: String,
    val status: String,
    val genres: List<String>
)

data class RequestInfo(
    val id: String,
    val workTitle: String,
    val description: String,
    val deadline: String,
    val cooperationType: String,
    val status: String
)

data class WriterProfileInfo(
    val bio: String,
    val experienceLevel: String,
    val preferredLanguage: String,
    val works: List<WorkInfo>,
    val requests: List<RequestInfo>,
    val reviews: List<ReviewInfo>
) {
    val rating: Double?
        get() = reviews.takeIf { it.isNotEmpty() }?.map { it.rating }?.average()
}

data class MyProfile(
    val user: UserInfo,
    val reader: ReaderProfileInfo?,
    val writer: WriterProfileInfo?
)