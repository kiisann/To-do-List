package com.example.to_dolist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.to_dolist.data.local.TodoDatabase
import com.example.to_dolist.data.model.TodoItem
import com.example.to_dolist.data.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed class UiState {
    object Loading : UiState()
    object Success : UiState()
    data class Error(val message: String) : UiState()
}

enum class FilterType(val label: String) {
    ALL("Semua"),
    ACTIVE("Aktif"),
    COMPLETED("Selesai"),
    PRIORITY("Prioritas"),
    OVERDUE("Terlambat")
}

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TodoRepository

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeFilter = MutableStateFlow(FilterType.ALL)
    val activeFilter: StateFlow<FilterType> = _activeFilter.asStateFlow()

    val todos: StateFlow<List<TodoItem>>
    val filteredTodos: StateFlow<List<TodoItem>>

    init {
        val db = TodoDatabase.getDatabase(application)
        repository = TodoRepository(db.todoDao())

        todos = repository.todos
            .map { list ->
                list.sortedWith(
                    compareByDescending<TodoItem> { it.isPriority }
                        .thenBy { it.id }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

        filteredTodos = combine(todos, _searchQuery, _activeFilter) { list, query, filter ->
            list
                .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
                .filter {
                    when (filter) {
                        FilterType.ALL       -> true
                        FilterType.ACTIVE    -> !it.isCompleted
                        FilterType.COMPLETED -> it.isCompleted
                        FilterType.PRIORITY  -> it.isPriority
                        FilterType.OVERDUE   -> isOverdue(it.dueDate) && !it.isCompleted
                    }
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = UiState.Loading
            try {
                repository.initializeData()
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    e.message ?: "Gagal memuat data. Periksa koneksi internet Anda."
                )
            }
        }
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun setFilter(filter: FilterType) { _activeFilter.value = filter }

    fun addTodo(title: String, isPriority: Boolean, dueDate: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addTodo(title.trim(), isPriority, dueDate)
        }
    }

    fun toggleComplete(todo: TodoItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTodo(todo.copy(isCompleted = !todo.isCompleted))
        }
    }

    fun togglePriority(todo: TodoItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTodo(todo.copy(isPriority = !todo.isPriority))
        }
    }

    fun deleteTodo(todo: TodoItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTodo(todo)
        }
    }

    companion object {
        private val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        fun isOverdue(dueDate: String?): Boolean {
            if (dueDate.isNullOrBlank()) return false
            return try {
                storageFormat.isLenient = false
                val due = storageFormat.parse(dueDate) ?: return false
                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                due.before(today)
            } catch (e: Exception) { false }
        }

        fun formatDisplayDate(dueDate: String?): String? {
            if (dueDate.isNullOrBlank()) return null
            return try {
                val date = storageFormat.parse(dueDate) ?: return null
                val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))

                val todayCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0);      set(Calendar.MILLISECOND, 0)
                }
                val tomorrowCal = (todayCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                val dateCal = Calendar.getInstance().apply { time = date }

                val sameDay = { a: Calendar, b: Calendar ->
                    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                    a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
                }

                when {
                    sameDay(dateCal, todayCal)    -> "Hari ini"
                    sameDay(dateCal, tomorrowCal) -> "Besok"
                    else -> displayFormat.format(date)
                }
            } catch (e: Exception) { dueDate }
        }
    }
}
