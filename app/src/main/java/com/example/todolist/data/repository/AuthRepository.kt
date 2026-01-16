package com.example.todolist.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.todolist.data.api.ErrorHandler
import com.example.todolist.data.api.RetrofitClient
import com.example.todolist.data.model.LoginRequest
import com.example.todolist.data.model.RegisterRequest
import com.example.todolist.data.model.UpdateUserRequest
import com.example.todolist.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class AuthRepository(private val context: Context) {
    private val apiService = RetrofitClient.apiService
    
    companion object {
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USERNAME_KEY = stringPreferencesKey("username")
    }
    
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                saveUser(user)
                Result.success(user)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun register(username: String, email: String, password: String): Result<User> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                saveUser(user)
                Result.success(user)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun getUserById(id: String): Result<User> {
        return try {
            val response = apiService.getUserById(id)
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                Result.success(user)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    suspend fun updateUser(id: String, username: String? = null, email: String? = null): Result<User> {
        return try {
            val response = apiService.updateUser(id, UpdateUserRequest(username, email))
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                saveUser(user)
                Result.success(user)
            } else {
                val errorMessage = ErrorHandler.getErrorMessage(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            val errorMessage = ErrorHandler.getErrorMessage(e)
            Result.failure(Exception(errorMessage))
        }
    }
    
    private suspend fun saveUser(user: User) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = user.id
            preferences[USER_EMAIL_KEY] = user.email
            preferences[USERNAME_KEY] = user.username
        }
    }
    
    fun getCurrentUserId(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[USER_ID_KEY]
        }
    }
    
    fun getCurrentUserEmail(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[USER_EMAIL_KEY]
        }
    }
    
    fun getCurrentUsername(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[USERNAME_KEY]
        }
    }
    
    suspend fun isLoggedIn(): Boolean {
        return try {
            val userId = context.dataStore.data.map { it[USER_ID_KEY] }.first()
            !userId.isNullOrEmpty()
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences.remove(USER_ID_KEY)
            preferences.remove(USER_EMAIL_KEY)
            preferences.remove(USERNAME_KEY)
        }
    }
}
