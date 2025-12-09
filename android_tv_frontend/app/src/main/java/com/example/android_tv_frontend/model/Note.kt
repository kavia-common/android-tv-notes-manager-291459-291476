package com.example.android_tv_frontend.model

import java.util.UUID

/**
 * Data model representing a Note entity.
 */
data class Note(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var content: String,
    val createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)
