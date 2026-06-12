package com.example.to_dolist.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.to_dolist.data.model.TodoItem
import com.example.to_dolist.ui.theme.*
import com.example.to_dolist.viewmodel.TodoViewModel

@Composable
fun TodoItemRow(
    todo: TodoItem,
    onToggleComplete: (TodoItem) -> Unit,
    onTogglePriority: (TodoItem) -> Unit,
    onDelete: (TodoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isOverdue = TodoViewModel.isOverdue(todo.dueDate) && !todo.isCompleted
    val displayDate = TodoViewModel.formatDisplayDate(todo.dueDate)

    val cardBackground by animateColorAsState(
        targetValue = when {
            isOverdue        -> Color(0xFFFFF1F1)
            todo.isPriority  -> AccentAmberLight
            todo.isCompleted -> SuccessGreenLight
            else             -> SurfaceWhite
        },
        animationSpec = tween(durationMillis = 300),
        label = "cardBackground"
    )

    val textColor = if (todo.isCompleted) TextDisabled else TextPrimary
    val textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (todo.isPriority) 6.dp else 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = when {
                    isOverdue       -> DangerRed.copy(alpha = 0.15f)
                    todo.isPriority -> AccentAmber.copy(alpha = 0.2f)
                    else            -> Color.Black.copy(alpha = 0.05f)
                }
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            if (todo.isPriority || displayDate != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    if (todo.isPriority) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AccentAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "PRIORITAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = AccentAmber
                            )
                        }
                    }

                    if (displayDate != null) {
                        val dateColor = when {
                            isOverdue                 -> DangerRed
                            displayDate == "Hari ini" -> AccentAmber
                            else                      -> TextSecondary
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.DateRange,
                                contentDescription = null,
                                tint = dateColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isOverdue) "Terlambat · $displayDate" else displayDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = dateColor
                            )
                        }
                    }
                }
            }

            if (!todo.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = todo.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceVariant)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = todo.isCompleted,
                    onCheckedChange = { onToggleComplete(todo) },
                    colors = CheckboxDefaults.colors(
                        checkedColor   = SuccessGreen,
                        uncheckedColor = if (isOverdue) DangerRed else TextSecondary
                    )
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color          = textColor,
                        textDecoration = textDecoration
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(onClick = { onTogglePriority(todo) }) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = if (todo.isPriority) "Hapus prioritas" else "Tandai prioritas",
                        tint = if (todo.isPriority) AccentAmber else TextDisabled,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(onClick = { onDelete(todo) }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Hapus tugas",
                        tint = DangerRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
