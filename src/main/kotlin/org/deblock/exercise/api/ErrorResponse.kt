package org.deblock.exercise.api

data class ErrorResponse(
    val status: Int,
    val errorMessage: String,
)