package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WorkerEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.formatCurrency
import com.example.ui.state.MainUiState
import com.example.ui.strings.LocalStrings

@Composable
fun WorkersScreen(
    uiState: MainUiState,
    onAddWorker: () -> Unit,
    onEditWorker: (WorkerEntity) -> Unit,
    onDeleteWorker: (WorkerEntity) -> Unit,
    onAddWorkerDay: (WorkerEntity) -> Unit,
    onPayWorker: (WorkerEntity) -> Unit,
    onToggleOnlyUnpaid: (Boolean) -> Unit,
    onProjectFilterChange: (Long?) -> Unit,
    onGoToProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val projectNames = uiState.projects.associate { it.id to it.name }
    val filteredWorkers = uiState.workers.filter { w ->
        val matchesProject = uiState.selectedWorkerProjectFilter == null || w.projectId == uiState.selectedWorkerProjectFilter
        val matchesDue = !uiState.showOnlyUnpaidWorkers || w.balanceDue > 0.0
        matchesProject && matchesDue
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (uiState.projects.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onAddWorker,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("add_worker_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = s.addWorker)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "wages_summary") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.wagesDue,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatCurrency(uiState.totalWagesDue, s.currencyPrefix),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.totalWagesDue > 0.0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.wagesPaid,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatCurrency(uiState.totalWagesPaid, s.currencyPrefix),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (uiState.workers.isNotEmpty()) {
                item(key = "worker_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !uiState.showOnlyUnpaidWorkers && uiState.selectedWorkerProjectFilter == null,
                            onClick = {
                                onToggleOnlyUnpaid(false)
                                onProjectFilterChange(null)
                            },
                            label = { Text("${s.filterAll} (${uiState.workers.size})") }
                        )
                        val unpaidCount = uiState.workers.count { it.balanceDue > 0.0 }
                        FilterChip(
                            selected = uiState.showOnlyUnpaidWorkers,
                            onClick = { onToggleOnlyUnpaid(!uiState.showOnlyUnpaidWorkers) },
                            label = { Text("${s.filterUnpaid} ($unpaidCount)") }
                        )
                        uiState.projects.forEach { project ->
                            FilterChip(
                                selected = uiState.selectedWorkerProjectFilter == project.id,
                                onClick = {
                                    onProjectFilterChange(
                                        if (uiState.selectedWorkerProjectFilter == project.id) null else project.id
                                    )
                                },
                                label = { Text(project.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
            }

            if (uiState.projects.isEmpty()) {
                item(key = "no_project") {
                    EmptyStatePanel(
                        title = s.noProjectWarning,
                        subtitle = s.emptyWorkersSubtitle,
                        primaryButtonLabel = s.navProjects,
                        onPrimaryClick = onGoToProjects,
                        icon = Icons.Outlined.Engineering
                    )
                }
            } else if (filteredWorkers.isEmpty()) {
                item(key = "empty_workers") {
                    EmptyStatePanel(
                        title = s.emptyWorkersTitle,
                        subtitle = s.emptyWorkersSubtitle,
                        primaryButtonLabel = s.addWorker,
                        onPrimaryClick = onAddWorker,
                        icon = Icons.Outlined.Engineering
                    )
                }
            } else {
                items(filteredWorkers, key = { it.id }) { worker ->
                    WorkerItemCard(
                        worker = worker,
                        projectName = projectNames[worker.projectId],
                        onAddDay = { onAddWorkerDay(worker) },
                        onPay = { onPayWorker(worker) },
                        onEdit = { onEditWorker(worker) },
                        onDelete = { onDeleteWorker(worker) }
                    )
                }
            }
        }
    }
}
