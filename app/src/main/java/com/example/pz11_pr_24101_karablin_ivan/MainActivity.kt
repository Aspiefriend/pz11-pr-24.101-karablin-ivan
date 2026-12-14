package com.example.pz11_pr_24101_karablin_ivan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.pz11_pr_24101_karablin_ivan.ui.theme.Pz11pr24101karablinivanTheme
 import android.content.Intent
import android.content.res.Configuration
import android.provider.CalendarContract
 import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp


const val MAX_TASK_LENGTH = 100
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pz11pr24101karablinivanTheme {
                TaskScreen()

            }
        }
    }
}
@Composable
fun TaskScreen() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var taskName by remember { mutableStateOf("") }
    val tasks = remember { mutableStateListOf<Task>() }
    var nextId by remember { mutableIntStateOf(1) }
    val completedCount = tasks.count { it.completed }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Мои задачи", style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = taskName,
                onValueChange = { if (it.length <= MAX_TASK_LENGTH) taskName = it },
                label = { Text("Введите задачу") },
                supportingText = { Text("${taskName.length}/$MAX_TASK_LENGTH") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (taskName.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Нельзя добавить пустую задачу")
                        }
                    } else {
                        tasks.add(Task(id = nextId, title = taskName.trim()))
                        nextId++
                        taskName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Добавить задачу")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Выполнено: $completedCount из ${tasks.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onCheckedChange = { checked ->
                            val index = tasks.indexOfFirst { it.id == task.id }
                            if (index != -1) tasks[index] = task.copy(completed = checked)
                        },
                        onDelete = { tasks.removeAll { it.id == task.id } },
                        onAddToCalendar = {
                            val intent = Intent(Intent.ACTION_INSERT)
                                .setData(CalendarContract.Events.CONTENT_URI)
                                .putExtra(CalendarContract.Events.TITLE, task.title)
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onAddToCalendar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.completed, onCheckedChange = onCheckedChange)
            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                textDecoration = if (task.completed) TextDecoration.LineThrough
                else TextDecoration.None
            )
            IconButton(onClick = onAddToCalendar) {
                Icon(Icons.Filled.Event, contentDescription = "В календарь")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить")
            }
        }
    }
}

@Preview(name = "Светлая тема")
@Preview(name = "Тёмная тема", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewTaskScreen(){
    Pz11pr24101karablinivanTheme {TaskScreen() }
}

