
package edu.yeditepe.acm431.taskmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.yeditepe.acm431.taskmanager.data.Task
import edu.yeditepe.acm431.taskmanager.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel() {

    private val repository = TaskRepository()

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
    }

    // Q4: Collect repository Flow
    private fun observeTasks() {
        viewModelScope.launch {
            repository.observeTasks().collect { tasks ->
                _uiState.update { current ->
                    current.copy(
                        tasks = tasks,
                        isLoading = false
                    )
                }
            }
        }
    }

    // Q3: Add task
    fun addTask(title: String) {
        viewModelScope.launch {
            val newTask = Task(
                id = (_uiState.value.tasks.maxOfOrNull { it.id } ?: 0) + 1,
                title = title,
                description = "Added from Task Manager."
            )

            repository.addTask(newTask)
        }
    }

    // Q3: Update completion
    fun updateTaskCompletion(taskId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTaskCompletion(taskId, isCompleted)
        }
    }
}
