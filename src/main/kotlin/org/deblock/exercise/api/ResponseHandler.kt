package org.deblock.exercise.api

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component

@Component
class ResponseHandler {
    fun <T> handleResponse(data: T?): ResponseEntity<ApiResponse<T>> {
        return if (data == null || (data is Collection<*> && data.isEmpty())) {
            ResponseEntity.notFound().build()
        } else {
            ResponseEntity.ok(ApiResponse(data))
        }
    }
}