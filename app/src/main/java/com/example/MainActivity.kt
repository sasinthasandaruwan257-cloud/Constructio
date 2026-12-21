package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.HomeWork
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ExpenseEntity
import com.example.data.MaterialEntity
import com.example.data.ProjectEntity
import com.example.data.WorkerEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ExpenseFormDialog
import com.example.ui.components.MaterialFormDialog
import com.example.ui.components.ProjectFormDialog
import com.example.ui.components.RecordPaymentDialog
import com.example.ui.components.WorkerFormDialog
import com.example.ui.screens.MaterialsScreen
import com.example.ui.screens.ProjectDetailScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.WorkersScreen
import com.example.ui.state.MainViewModel
import com.example.ui.strings.LocalStrings
import com.example.ui.strings.stringsFor
import com.example.ui.theme.ConstructionManagerTheme

private enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    PROJECTS(Icons.Filled.HomeWork, Icons.Outlined.HomeWork, "nav_projects"),
    WORKERS(Icons.Filled.Engineering, Icons.Outlined.Engineering, "nav_workers"),
    MATERIALS(Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_materials"),
    REPORTS(Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_reports")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConstructionManagerApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConstructionManagerApp(vm: MainViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.language) { stringsFor(uiState.language) }
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(AppTab.PROJECTS) }

    // Modal Dialog states
    var showProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }

    var showExpenseDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    var showWorkerDialog by remember { mutableStateOf(false) }
    var editingWorker by remember { mutableStateOf<WorkerEntity?>(null) }
    var payingWorker by remember { mutableStateOf<WorkerEntity?>(null) }

    var showMaterialDialog by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<MaterialEntity?>(null) }

    var confirmAction by remember { mutableStateOf<Triple<String, String, () -> Unit>?>(null) }

    val selectedSummary = uiState.selectedSummary

    fun shareText(content: String, mimeType: String, subject: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, strings.reportShareChooser))
    }

    ConstructionManagerTheme(
        themeMode = uiState.themeMode,
        language = uiState.language
    ) {
        CompositionLocalProvider(LocalStrings provides strings) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxSize()
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp
                    val isWideDetailSplit = maxWidth >= 840.dp

                    val navLabels = mapOf(
                        AppTab.PROJECTS to strings.navProjects,
                        AppTab.WORKERS to strings.navWorkers,
                        AppTab.MATERIALS to strings.navMaterials,
                        AppTab.REPORTS to strings.navReports
                    )

                    val showDetailFullScreen = selectedSummary != null && !isWideDetailSplit && currentTab == AppTab.PROJECTS

                    if (showDetailFullScreen && selectedSummary != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            ProjectDetailScreen(
                                summary = selectedSummary,
                                expenses = uiState.expenses.filter { it.projectId == selectedSummary.project.id },
                                workers = uiState.workers.filter { it.projectId == selectedSummary.project.id },
                                materials = uiState.materials.filter { it.projectId == selectedSummary.project.id },
                                onBack = { vm.selectProject(null) },
                                onEditProject = {
                                    editingProject = it
                                    showProjectDialog = true
                                },
                                onDeleteProject = { proj ->
                                    confirmAction = Triple(
                                        strings.confirmDeleteTitle,
                                        "${strings.confirmDeleteMessage}\n\"${proj.name}\""
                                    ) {
                                        vm.deleteProject(proj.id)
                                    }
                                },
                                onProgressChange = { vm.updateProjectProgress(selectedSummary.project.id, it) },
                                onStatusChange = { vm.updateProjectStatus(selectedSummary.project.id, it) },
                                onAddExpense = {
                                    editingExpense = null
                                    showExpenseDialog = true
                                },
                                onEditExpense = {
                                    editingExpense = it
                                    showExpenseDialog = true
                                },
                                onDeleteExpense = { exp ->
                                    confirmAction = Triple(
                                        strings.confirmDeleteTitle,
                                        strings.confirmDeleteMessage
                                    ) {
                                        vm.deleteExpense(exp.id)
                                    }
                                },
                                onAddWorker = {
                                    editingWorker = null
                                    showWorkerDialog = true
                                },
                                onEditWorker = {
                                    editingWorker = it
                                    showWorkerDialog = true
                                },
                                onDeleteWorker = { wrk ->
                                    confirmAction = Triple(
                                        strings.confirmDeleteTitle,
                                        strings.confirmDeleteMessage
                                    ) {
                                        vm.deleteWorker(wrk.id)
                                    }
                                },
                                onAddWorkerDay = { vm.addWorkerDay(it.id) },
                                onPayWorker = { payingWorker = it },
                                onAddMaterial = {
                                    editingMaterial = null
                                    showMaterialDialog = true
                                },
                                onEditMaterial = {
                                    editingMaterial = it
                                    showMaterialDialog = true
                                },
                                onDeleteMaterial = { mat ->
                                    confirmAction = Triple(
                                        strings.confirmDeleteTitle,
                                        strings.confirmDeleteMessage
                                    ) {
                                        vm.deleteMaterial(mat.id)
                                    }
                                },
                                onAdjustMaterial = { mat, delta ->
                                    vm.adjustMaterialQuantity(mat.id, delta)
                                }
                            )
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .windowInsetsPadding(WindowInsets.safeDrawing)
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = {
                                                currentTab = tab
                                                if (tab != AppTab.PROJECTS) vm.selectProject(null)
                                            },
                                            icon = {
                                                Icon(
                                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = navLabels[tab]
                                                )
                                            },
                                            label = {
                                                Text(
                                                    navLabels[tab].orEmpty(),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }

                            Scaffold(
                                modifier = Modifier.weight(1f),
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                topBar = {
                                    TopAppBar(
                                        title = {
                                            Column {
                                                Text(
                                                    text = when (currentTab) {
                                                        AppTab.PROJECTS -> strings.appTitle
                                                        AppTab.WORKERS -> strings.navWorkers
                                                        AppTab.MATERIALS -> strings.navMaterials
                                                        AppTab.REPORTS -> strings.navReports
                                                    },
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (currentTab == AppTab.PROJECTS) {
                                                    Text(
                                                        text = strings.appSubtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        },
                                        actions = {
                                            TextButton(
                                                onClick = { vm.toggleLanguage() },
                                                modifier = Modifier.testTag("language_toggle_button")
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Translate,
                                                    contentDescription = strings.languageLabel,
                                                    modifier = Modifier.padding(end = 4.dp)
                                                )
                                                Text(
                                                    text = strings.langToggleShort,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background
                                        )
                                    )
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ) {
                                            AppTab.entries.forEach { tab ->
                                                val selected = currentTab == tab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = {
                                                        currentTab = tab
                                                        if (tab != AppTab.PROJECTS) vm.selectProject(null)
                                                    },
                                                    icon = {
                                                        Icon(
                                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = navLabels[tab]
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            navLabels[tab].orEmpty(),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    modifier = Modifier.testTag(tab.tag)
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    if (isWideDetailSplit && currentTab == AppTab.PROJECTS) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            Box(modifier = Modifier.weight(0.46f)) {
                                                ProjectsScreen(
                                                    uiState = uiState,
                                                    onSelectProject = { vm.selectProject(it) },
                                                    onAddProjectClick = {
                                                        editingProject = null
                                                        showProjectDialog = true
                                                    },
                                                    onSearchChange = vm::setSearchQuery,
                                                    onStatusFilterChange = vm::setStatusFilter,
                                                    onLoadSampleData = {
                                                        vm.loadSampleData()
                                                        Toast.makeText(context, strings.sampleLoadedMsg, Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                            Box(modifier = Modifier.weight(0.54f)) {
                                                val detail = selectedSummary ?: uiState.projectSummaries.firstOrNull()
                                                if (detail != null) {
                                                    ProjectDetailScreen(
                                                        summary = detail,
                                                        expenses = uiState.expenses.filter { it.projectId == detail.project.id },
                                                        workers = uiState.workers.filter { it.projectId == detail.project.id },
                                                        materials = uiState.materials.filter { it.projectId == detail.project.id },
                                                        onBack = { vm.selectProject(null) },
                                                        onEditProject = {
                                                            editingProject = it
                                                            showProjectDialog = true
                                                        },
                                                        onDeleteProject = { proj ->
                                                            confirmAction = Triple(
                                                                strings.confirmDeleteTitle,
                                                                "${strings.confirmDeleteMessage}\n\"${proj.name}\""
                                                            ) { vm.deleteProject(proj.id) }
                                                        },
                                                        onProgressChange = { vm.updateProjectProgress(detail.project.id, it) },
                                                        onStatusChange = { vm.updateProjectStatus(detail.project.id, it) },
                                                        onAddExpense = { editingExpense = null; showExpenseDialog = true },
                                                        onEditExpense = { editingExpense = it; showExpenseDialog = true },
                                                        onDeleteExpense = { exp ->
                                                            confirmAction = Triple(strings.confirmDeleteTitle, strings.confirmDeleteMessage) {
                                                                vm.deleteExpense(exp.id)
                                                            }
                                                        },
                                                        onAddWorker = { editingWorker = null; showWorkerDialog = true },
                                                        onEditWorker = { editingWorker = it; showWorkerDialog = true },
                                                        onDeleteWorker = { wrk ->
                                                            confirmAction = Triple(strings.confirmDeleteTitle, strings.confirmDeleteMessage) {
                                                                vm.deleteWorker(wrk.id)
                                                            }
                                                        },
                                                        onAddWorkerDay = { vm.addWorkerDay(it.id) },
                                                        onPayWorker = { payingWorker = it },
                                                        onAddMaterial = { editingMaterial = null; showMaterialDialog = true },
                                                        onEditMaterial = { editingMaterial = it; showMaterialDialog = true },
                                                        onDeleteMaterial = { mat ->
                                                            confirmAction = Triple(strings.confirmDeleteTitle, strings.confirmDeleteMessage) {
                                                                vm.deleteMaterial(mat.id)
                                                            }
                                                        },
                                                        onAdjustMaterial = { mat, delta -> vm.adjustMaterialQuantity(mat.id, delta) }
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        AnimatedContent(
                                            targetState = currentTab,
                                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                                            label = "main_tabs",
                                            modifier = Modifier.widthIn(max = 760.dp)
                                        ) { tab ->
                                            when (tab) {
                                                AppTab.PROJECTS -> ProjectsScreen(
                                                    uiState = uiState,
                                                    onSelectProject = { vm.selectProject(it) },
                                                    onAddProjectClick = {
                                                        editingProject = null
                                                        showProjectDialog = true
                                                    },
                                                    onSearchChange = vm::setSearchQuery,
                                                    onStatusFilterChange = vm::setStatusFilter,
                                                    onLoadSampleData = {
                                                        vm.loadSampleData()
                                                        Toast.makeText(context, strings.sampleLoadedMsg, Toast.LENGTH_SHORT).show()
                                                    }
                                                )

                                                AppTab.WORKERS -> WorkersScreen(
                                                    uiState = uiState,
                                                    onAddWorker = {
                                                        editingWorker = null
                                                        showWorkerDialog = true
                                                    },
                                                    onEditWorker = {
                                                        editingWorker = it
                                                        showWorkerDialog = true
                                                    },
                                                    onDeleteWorker = { wrk ->
                                                        confirmAction = Triple(strings.confirmDeleteTitle, strings.confirmDeleteMessage) {
                                                            vm.deleteWorker(wrk.id)
                                                        }
                                                    },
                                                    onAddWorkerDay = { vm.addWorkerDay(it.id) },
                                                    onPayWorker = { payingWorker = it },
                                                    onToggleOnlyUnpaid = vm::setOnlyUnpaidWorkers,
                                                    onProjectFilterChange = vm::setWorkerProjectFilter,
                                                    onGoToProjects = { currentTab = AppTab.PROJECTS }
                                                )

                                                AppTab.MATERIALS -> MaterialsScreen(
                                                    uiState = uiState,
                                                    onAddMaterial = {
                                                        editingMaterial = null
                                                        showMaterialDialog = true
                                                    },
                                                    onEditMaterial = {
                                                        editingMaterial = it
                                                        showMaterialDialog = true
                                                    },
                                                    onDeleteMaterial = { mat ->
                                                        confirmAction = Triple(strings.confirmDeleteTitle, strings.confirmDeleteMessage) {
                                                            vm.deleteMaterial(mat.id)
                                                        }
                                                    },
                                                    onAdjustMaterial = { mat, delta -> vm.adjustMaterialQuantity(mat.id, delta) },
                                                    onToggleOnlyLowStock = vm::setOnlyLowStock,
                                                    onProjectFilterChange = vm::setMaterialProjectFilter,
                                                    onGoToProjects = { currentTab = AppTab.PROJECTS }
                                                )

                                                AppTab.REPORTS -> ReportsScreen(
                                                    uiState = uiState,
                                                    onShareTextReport = {
                                                        shareText(
                                                            content = vm.buildTextReport(),
                                                            mimeType = "text/plain",
                                                            subject = strings.reportSummaryTitle
                                                        )
                                                    },
                                                    onExportCsv = {
                                                        shareText(
                                                            content = vm.buildCsvReport(),
                                                            mimeType = "text/csv",
                                                            subject = "ConstructionManager.csv"
                                                        )
                                                    },
                                                    onSelectLanguage = vm::setLanguage,
                                                    onSelectTheme = vm::setThemeMode,
                                                    onLoadSampleData = {
                                                        vm.loadSampleData()
                                                        Toast.makeText(context, strings.sampleLoadedMsg, Toast.LENGTH_SHORT).show()
                                                    },
                                                    onRequestClearAll = {
                                                        confirmAction = Triple(
                                                            strings.confirmClearTitle,
                                                            strings.confirmClearMessage
                                                        ) {
                                                            vm.clearAllData()
                                                            Toast.makeText(context, strings.dataClearedMsg, Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dialogs
                if (showProjectDialog) {
                    ProjectFormDialog(
                        existing = editingProject,
                        onSave = { project ->
                            vm.saveProject(project)
                            showProjectDialog = false
                            editingProject = null
                        },
                        onDismiss = {
                            showProjectDialog = false
                            editingProject = null
                        }
                    )
                }

                if (showExpenseDialog && uiState.projects.isNotEmpty()) {
                    ExpenseFormDialog(
                        projects = uiState.projects,
                        defaultProjectId = selectedSummary?.project?.id ?: uiState.projects.first().id,
                        existing = editingExpense,
                        onSave = { expense ->
                            vm.saveExpense(expense)
                            showExpenseDialog = false
                            editingExpense = null
                        },
                        onDismiss = {
                            showExpenseDialog = false
                            editingExpense = null
                        }
                    )
                }

                if (showWorkerDialog && uiState.projects.isNotEmpty()) {
                    WorkerFormDialog(
                        projects = uiState.projects,
                        defaultProjectId = selectedSummary?.project?.id
                            ?: uiState.selectedWorkerProjectFilter
                            ?: uiState.projects.first().id,
                        existing = editingWorker,
                        onSave = { worker ->
                            vm.saveWorker(worker)
                            showWorkerDialog = false
                            editingWorker = null
                        },
                        onDismiss = {
                            showWorkerDialog = false
                            editingWorker = null
                        }
                    )
                }

                payingWorker?.let { worker ->
                    RecordPaymentDialog(
                        worker = worker,
                        onPay = { amount ->
                            vm.recordWorkerPayment(worker.id, amount)
                            payingWorker = null
                        },
                        onDismiss = { payingWorker = null }
                    )
                }

                if (showMaterialDialog && uiState.projects.isNotEmpty()) {
                    MaterialFormDialog(
                        projects = uiState.projects,
                        defaultProjectId = selectedSummary?.project?.id
                            ?: uiState.selectedMaterialProjectFilter
                            ?: uiState.projects.first().id,
                        existing = editingMaterial,
                        onSave = { mat ->
                            vm.saveMaterial(mat)
                            showMaterialDialog = false
                            editingMaterial = null
                        },
                        onDismiss = {
                            showMaterialDialog = false
                            editingMaterial = null
                        }
                    )
                }

                confirmAction?.let { (title, message, action) ->
                    ConfirmActionDialog(
                        title = title,
                        message = message,
                        confirmLabel = strings.delete,
                        onConfirm = {
                            action()
                            confirmAction = null
                        },
                        onDismiss = { confirmAction = null }
                    )
                }
            }
        }
    }
}
