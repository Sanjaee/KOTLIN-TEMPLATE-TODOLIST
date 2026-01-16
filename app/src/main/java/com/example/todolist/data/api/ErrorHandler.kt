package com.example.todolist.data.api

import com.example.todolist.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response

object ErrorHandler {
    fun getErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                val gson = Gson()
                val errorResponse = gson.fromJson(errorBody, ErrorResponse::class.java)
                errorResponse.message ?: errorResponse.error ?: "An error occurred"
            } else {
                "An error occurred"
            }
        } catch (e: Exception) {
            "An error occurred"
        }
    }
    
    fun getErrorMessage(exception: Throwable): String {
        return exception.message ?: "Network error occurred"
    }
}
