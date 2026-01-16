package com.example.todolist.data.api

import com.example.todolist.data.model.CreateTodoRequest
import com.example.todolist.data.model.LoginRequest
import com.example.todolist.data.model.RegisterRequest
import com.example.todolist.data.model.TodoResponse
import com.example.todolist.data.model.TodosResponse
import com.example.todolist.data.model.UpdateTodoRequest
import com.example.todolist.data.model.UpdateUserRequest
import com.example.todolist.data.model.UserResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("api/users/login")
    suspend fun login(@Body request: LoginRequest): Response<UserResponse>
    
    @POST("api/users/register")
    suspend fun register(@Body request: RegisterRequest): Response<UserResponse>
    
    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: String): Response<UserResponse>
    
    @PUT("api/users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body request: UpdateUserRequest): Response<UserResponse>
    
    // Todos
    @GET("api/todos/user/{userId}")
    suspend fun getTodosByUser(@Path("userId") userId: String): Response<TodosResponse>
    
    @GET("api/todos/{id}")
    suspend fun getTodoById(@Path("id") id: String): Response<TodoResponse>
    
    @POST("api/todos")
    suspend fun createTodo(@Body request: CreateTodoRequest): Response<TodoResponse>
    
    @PUT("api/todos/{id}")
    suspend fun updateTodo(@Path("id") id: String, @Body request: UpdateTodoRequest): Response<TodoResponse>
    
    @DELETE("api/todos/{id}")
    suspend fun deleteTodo(@Path("id") id: String): Response<TodosResponse>
}
