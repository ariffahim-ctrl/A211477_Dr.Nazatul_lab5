package com.example.a211477_drnazatul_Project2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a211477_drnazatul_Project2.data.TodoEntity
import com.example.a211477_drnazatul_Project2.data.TodoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UpSkillViewModel2(private val repository: TodoRepository) : ViewModel() {

    val todoListState: StateFlow<List<TodoEntity>> = repository.allTodos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTodo(title: String) {
        viewModelScope.launch {
            repository.insert(TodoEntity(taskTitle = title))
        }
    }

    fun removeTodo(todo: TodoEntity) {
        viewModelScope.launch {
            repository.delete(todo)
        }
    }

    companion object {
        fun Factory(repository: TodoRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                UpSkillViewModel2(repository)
            }
        }
    }
}
