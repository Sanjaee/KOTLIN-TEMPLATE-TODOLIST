package com.example.todolist.data.repository

import com.example.todolist.data.api.ErrorHandler
import com.example.todolist.data.api.RetrofitClient
import com.example.todolist.data.model.*

class TodoRepository {
    private val apiService = RetrofitClient.apiService
    
    suspend fun getTodosByUser(userId: String): Result<List<TodoItem>> {
        return try {
            val response = apiService.getTodosByUser(userId)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data ?: emptyList())
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun createTodo(title: String, description: String?, userId: String): Result<TodoItem> {
        return try {
            val response = apiService.createTodo(CreateTodoRequest(title, description, userId))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun updateTodo(id: String, title: String?, description: String?, completed: Boolean?): Result<TodoItem> {
        return try {
            val response = apiService.updateTodo(id, UpdateTodoRequest(title, description, completed))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.data!!)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun deleteTodo(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteTodo(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
}
