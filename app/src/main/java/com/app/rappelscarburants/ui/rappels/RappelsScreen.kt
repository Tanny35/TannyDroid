package com.app.rappelscarburants.ui.rappels

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.rappelscarburants.domain.model.Task
import com.app.rappelscarburants.domain.model.TaskCategory
import com.app.rappelscarburants.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RappelsScreen(
    onNavigateToAddTask: () -> Unit,
    onNavigateToTask: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: RappelsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (uiState.showBadgeDialog) {
        BadgeUnlockedDialog(badges = uiState.newBadges, onDismiss = { viewModel.dismissBadgeDialog() })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(androidx.compose.ui.res.stringResource(com.app.rappelscarburants.R.string.module_rappels), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Retour") }
                },
                actions = {
                    IconButton(onClick = { /* TODO: navigate to badges */ }) {
                        Icon(Icons.Default.EmojiEvents, "Badges")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddTask,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, "Ajouter")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            // Category filter chips
            CategoryFilterRow(
                selected = uiState.filterCategory,
                onSelect = { viewModel.setFilter(it) }
            )

            val filtered = if (uiState.filterCategory != null)
                uiState.tasks.filter { it.category == uiState.filterCategory }
            else uiState.tasks

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filtered.isEmpty()) {
                EmptyTasksPlaceholder(onAdd = onNavigateToAddTask)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onComplete = { viewModel.completeTask(task.id) },
                            onFreeze = { viewModel.freezeStreak(task.id) },
                            onDelete = { viewModel.deleteTask(task.id) },
                            onEdit = { onNavigateToTask(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(selected: TaskCategory?, onSelect: (TaskCategory?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("Tout") })
        }
        items(TaskCategory.entries) { cat ->
            FilterChip(
                selected = selected == cat,
                onClick = { onSelect(if (selected == cat) null else cat) },
                label = { Text("${cat.emoji} ${cat.label}") }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskCard(
    task: Task,
    onComplete: () -> Unit,
    onFreeze: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (task.isCompletedToday) 0.97f else 1f, label = "card_scale")

    Card(
        modifier = Modifier.fillMaxWidth().scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompletedToday)
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = { expanded = !expanded }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Category color dot
                val catColor = when (task.category) {
                    TaskCategory.HEALTH -> CategoryHealth
                    TaskCategory.HOME -> CategoryHome
                    TaskCategory.CAR -> CategoryCar
                    TaskCategory.SPORT -> CategorySport
                    TaskCategory.OTHER -> CategoryOther
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = catColor.copy(alpha = 0.2f),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Text("${task.category.emoji} ${task.category.label}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = catColor)
                }
                Spacer(Modifier.weight(1f))
                // Streak badge
                if (task.streak > 0) {
                    Text("🔥 ${task.streak}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (task.isCompletedToday) {
                    Text("✅", fontSize = 24.sp)
                }
            }

            // Expanded actions
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!task.isCompletedToday) {
                            Button(
                                onClick = onComplete,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Check, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Fait !")
                            }
                        }
                        OutlinedButton(
                            onClick = onFreeze,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("❄️ Gel")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Edit, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Modifier")
                        }
                        TextButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Supprimer", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    // Badges row
                    if (task.badges.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            task.badges.take(5).forEach { badge ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(badge.emoji, modifier = Modifier.padding(6.dp), fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTasksPlaceholder(onAdd: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📋", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("Aucune tâche", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Créez votre première tâche et commencez à construire de bonnes habitudes !",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAdd, shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Créer une tâche")
        }
    }
}

@Composable
private fun BadgeUnlockedDialog(badges: List<com.app.rappelscarburants.domain.model.Badge>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(badges.firstOrNull()?.emoji ?: "🏅", fontSize = 48.sp) },
        title = { Text("Nouveau badge !", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.forEach { badge ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(badge.emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(badge.title, fontWeight = FontWeight.SemiBold)
                            Text(badge.description, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Super !") } }
    )
}
