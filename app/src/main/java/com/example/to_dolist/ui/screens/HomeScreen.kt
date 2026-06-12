package com.example.to_dolist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_dolist.ui.components.TodoItemRow
import com.example.to_dolist.ui.theme.*
import com.example.to_dolist.viewmodel.FilterType
import com.example.to_dolist.viewmodel.TodoViewModel
import com.example.to_dolist.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TodoViewModel,
    onNavigateToAddTask: () -> Unit
) {
    val uiState       by viewModel.uiState.collectAsState()
    val todos         by viewModel.todos.collectAsState()
    val filteredTodos by viewModel.filteredTodos.collectAsState()
    val searchQuery   by viewModel.searchQuery.collectAsState()
    val activeFilter  by viewModel.activeFilter.collectAsState()

    val completedCount = todos.count { it.isCompleted }
    val totalCount     = todos.size

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "My To-Do List",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        if (totalCount > 0) {
                            Text(
                                text = "$completedCount dari $totalCount tugas selesai",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddTask,
                containerColor = PrimaryBlue,
                contentColor = SurfaceWhite,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 12.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah tugas baru",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Cari tugas...", color = TextDisabled) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Hapus pencarian", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = PrimaryBlue,
                    unfocusedBorderColor    = OutlineLight,
                    focusedContainerColor   = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedTextColor        = TextPrimary,
                    unfocusedTextColor      = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(FilterType.entries) { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick  = { viewModel.setFilter(filter) },
                        label    = { Text(filter.label) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor     = SurfaceWhite,
                            containerColor         = SurfaceWhite,
                            labelColor             = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled             = true,
                            selected            = activeFilter == filter,
                            borderColor         = OutlineLight,
                            selectedBorderColor = PrimaryBlue
                        )
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState) {
                    is UiState.Loading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = PrimaryBlue,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Memuat tugas...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    is UiState.Error -> {
                        val message = (uiState as UiState.Error).message
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = "⚠️", fontSize = 48.sp)
                            Text(
                                text = "Gagal Memuat Data",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    is UiState.Success -> {
                        if (filteredTodos.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (searchQuery.isNotEmpty() || activeFilter != FilterType.ALL) "🔍" else "📋",
                                    fontSize = 64.sp
                                )
                                Text(
                                    text = when {
                                        searchQuery.isNotEmpty() -> "Tidak ada hasil untuk\n\"$searchQuery\""
                                        activeFilter != FilterType.ALL -> "Tidak ada tugas \"${activeFilter.label}\""
                                        else -> "Belum Ada Tugas"
                                    },
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                if (searchQuery.isEmpty() && activeFilter == FilterType.ALL) {
                                    Text(
                                        text = "Tekan tombol + untuk menambahkan tugas pertama Anda",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp, end = 16.dp,
                                    top = 8.dp, bottom = 96.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (searchQuery.isNotEmpty() || activeFilter != FilterType.ALL) {
                                    item {
                                        Text(
                                            text = "${filteredTodos.size} tugas ditemukan",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = TextSecondary,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }

                                items(items = filteredTodos, key = { it.id }) { todo ->
                                    TodoItemRow(
                                        todo             = todo,
                                        onToggleComplete = { viewModel.toggleComplete(it) },
                                        onTogglePriority = { viewModel.togglePriority(it) },
                                        onDelete         = { viewModel.deleteTodo(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
