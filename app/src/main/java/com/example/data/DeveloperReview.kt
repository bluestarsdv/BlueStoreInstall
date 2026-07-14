package com.example.data

data class DeveloperReview(
    val id: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val date: String,
    val developerReply: String? = null
)
