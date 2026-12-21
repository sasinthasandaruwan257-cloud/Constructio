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
import androidx.compose.material.icons.outlined.Inventory2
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
import com.example.data.MaterialEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.formatCurrency
import com.example.ui.state.MainUiState
import com.example.ui.strings.LocalStrings

@Composable
fun MaterialsScreen(
    uiState: MainUiState,
    onAddMaterial: () -> Unit,
    onEditMaterial: (MaterialEntity) -> Unit,
    onDeleteMaterial: (MaterialEntity) -> Unit,
    onAdjustMaterial: (MaterialEntity, Double) -> Unit,
    onToggleOnlyLowStock: (Boolean) -> Unit,
    onProjectFilterChange: (Long?) -> Unit,
    onGoToProjects: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val projectNames = uiState.projects.associate { it.id to it.name }
    val filteredMaterials = uiState.materials.filter { mat ->
        val matchesProject = uiState.selectedMaterialProjectFilter == null || mat.projectId == uiState.selectedMaterialProjectFilter
        val matchesLow = !uiState.showOnlyLowStock || mat.isLowStock
        matchesProject && matchesLow
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (uiState.projects.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onAddMaterial,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("add_material_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = s.addMaterial)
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
            item(key = "inventory_summary") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.lowStockMaterialsCount > 0)
                            MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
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
                                text = s.inventoryValue,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.lowStockMaterialsCount > 0)
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatCurrency(uiState.totalInventoryValue, s.currencyPrefix),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.lowStockMaterialsCount > 0)
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(modifier = Modifier.weight(0.7f)) {
                            Text(
                                text = s.lowStockBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.lowStockMaterialsCount > 0)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${uiState.lowStockMaterialsCount}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.lowStockMaterialsCount > 0)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            if (uiState.materials.isNotEmpty()) {
                item(key = "material_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !uiState.showOnlyLowStock && uiState.selectedMaterialProjectFilter == null,
                            onClick = {
                                onToggleOnlyLowStock(false)
                                onProjectFilterChange(null)
                            },
                            label = { Text("${s.filterAll} (${uiState.materials.size})") }
                        )
                        FilterChip(
                            selected = uiState.showOnlyLowStock,
                            onClick = { onToggleOnlyLowStock(!uiState.showOnlyLowStock) },
                            label = { Text("${s.filterLowStock} (${uiState.lowStockMaterialsCount})") }
                        )
                        uiState.projects.forEach { project ->
                            FilterChip(
                                selected = uiState.selectedMaterialProjectFilter == project.id,
                                onClick = {
                                    onProjectFilterChange(
                                        if (uiState.selectedMaterialProjectFilter == project.id) null else project.id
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
                        subtitle = s.emptyMaterialsSubtitle,
                        primaryButtonLabel = s.navProjects,
                        onPrimaryClick = onGoToProjects,
                        icon = Icons.Outlined.Inventory2
                    )
                }
            } else if (filteredMaterials.isEmpty()) {
                item(key = "empty_materials") {
                    EmptyStatePanel(
                        title = s.emptyMaterialsTitle,
                        subtitle = s.emptyMaterialsSubtitle,
                        primaryButtonLabel = s.addMaterial,
                        onPrimaryClick = onAddMaterial,
                        icon = Icons.Outlined.Inventory2
                    )
                }
            } else {
                items(filteredMaterials, key = { it.id }) { mat ->
                    MaterialItemCard(
                        material = mat,
                        projectName = projectNames[mat.projectId],
                        onAdjust = { delta -> onAdjustMaterial(mat, delta) },
                        onEdit = { onEditMaterial(mat) },
                        onDelete = { onDeleteMaterial(mat) }
                    )
                }
            }
        }
    }
}
