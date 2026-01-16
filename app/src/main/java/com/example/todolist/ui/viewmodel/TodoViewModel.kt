package com.example.todolist.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.model.TodoItem
import com.example.todolist.data.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TodoUiState(
    val isLoading: Boolean = false,
    val todos: List<TodoItem> = emptyList(),
    val errorMessage: String? = null
)

class TodoViewModel : ViewModel() {
    private val repository = TodoRepository()
    
    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState.asStateFlow()
    
    fun loadTodos(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getTodosByUser(userId).fold(
                onSuccess = { todos ->
                    _uiState.value = TodoUiState(
                        isLoading = false,
                        todos = todos,
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }
    
    fun createTodo(title: String, description: String?, userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.createTodo(title, description, userId).fold(
                onSuccess = {
                    loadTodos(userId)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }
    
    fun updateTodo(id: String, title: String?, description: String?, completed: Boolean?) {
        viewModelScope.launch {
            val currentTodos = _uiState.value.todos
            val todo = currentTodos.find { it.id == id }
            val userId = todo?.userId ?: return@launch
            
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.updateTodo(id, title, description, completed).fold(
                onSuccess = {
                    loadTodos(userId)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }
    
    fun deleteTodo(id: String) {
        viewModelScope.launch {
            val currentTodos = _uiState.value.todos
            val todo = currentTodos.find { it.id == id }
            val userId = todo?.userId ?: return@launch
            
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.deleteTodo(id).fold(
                onSuccess = {
                    loadTodos(userId)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }
            )
        }
    }
    
    fun toggleTodoComplete(todo: TodoItem) {
        updateTodo(todo.id, null, null, !todo.completed)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
