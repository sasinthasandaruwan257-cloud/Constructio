package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.AppThemeMode
import com.example.data.ConstructionRepository
import com.example.data.ExpenseCategory
import com.example.data.ExpenseEntity
import com.example.data.MaterialEntity
import com.example.data.ProjectEntity
import com.example.data.ProjectStatus
import com.example.data.WorkerEntity
import com.example.ui.strings.stringsFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ProjectSummary(
    val project: ProjectEntity,
    val expensesTotal: Double,
    val wagesPaid: Double,
    val wagesDue: Double,
    val workerCount: Int,
    val materialCount: Int,
    val lowStockCount: Int
) {
    val totalSpent: Double get() = expensesTotal + wagesPaid
    val remaining: Double get() = project.budget - totalSpent
    val utilizationRatio: Float
        get() = if (project.budget <= 0.0) 0f else (totalSpent / project.budget).toFloat().coerceAtLeast(0f)
    val isOverBudget: Boolean get() = totalSpent > project.budget && project.budget > 0.0
}

data class MainUiState(
    val language: AppLanguage = AppLanguage.SI,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val projects: List<ProjectEntity> = emptyList(),
    val projectSummaries: List<ProjectSummary> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val workers: List<WorkerEntity> = emptyList(),
    val materials: List<MaterialEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: ProjectStatus? = null,
    val selectedProjectId: Long? = null,
    val showOnlyUnpaidWorkers: Boolean = false,
    val showOnlyLowStock: Boolean = false,
    val selectedWorkerProjectFilter: Long? = null,
    val selectedMaterialProjectFilter: Long? = null
) {
    val totalBudget: Double get() = projects.sumOf { it.budget }
    val totalExpenses: Double get() = expenses.sumOf { it.amount }
    val totalWagesPaid: Double get() = workers.sumOf { it.amountPaid }
    val totalWagesDue: Double get() = workers.sumOf { it.balanceDue }
    val totalSpent: Double get() = totalExpenses + totalWagesPaid
    val totalRemaining: Double get() = totalBudget - totalSpent
    val activeProjectCount: Int get() = projects.count { it.parsedStatus() == ProjectStatus.ACTIVE }
    val lowStockMaterialsCount: Int get() = materials.count { it.isLowStock }
    val totalInventoryValue: Double get() = materials.sumOf { it.totalValue }
    val filteredProjectSummaries: List<ProjectSummary>
        get() = projectSummaries.filter { summary ->
            val matchesStatus = selectedStatusFilter == null || summary.project.parsedStatus() == selectedStatusFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                summary.project.name.lowercase().contains(q) ||
                summary.project.location.lowercase().contains(q) ||
                summary.project.clientName.lowercase().contains(q)
            matchesStatus && matchesQuery
        }

    val selectedSummary: ProjectSummary?
        get() = selectedProjectId?.let { id -> projectSummaries.find { it.project.id == id } }

    val expensesByCategory: Map<ExpenseCategory, Double>
        get() = expenses.groupBy { it.parsedCategory() }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .filterValues { it > 0.0 }
}

private data class FilterState(
    val language: AppLanguage,
    val themeMode: AppThemeMode,
    val searchQuery: String,
    val statusFilter: ProjectStatus?,
    val selectedProjectId: Long?,
    val onlyUnpaid: Boolean,
    val onlyLowStock: Boolean,
    val workerProjectFilter: Long?,
    val materialProjectFilter: Long?
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)
    private val db = AppDatabase.getInstance(application)
    private val repo = ConstructionRepository(
        projectDao = db.projectDao(),
        expenseDao = db.expenseDao(),
        workerDao = db.workerDao(),
        materialDao = db.materialDao()
    )

    private val languageFlow = MutableStateFlow(prefs.getLanguage())
    private val themeModeFlow = MutableStateFlow(prefs.getThemeMode())
    private val searchQueryFlow = MutableStateFlow("")
    private val statusFilterFlow = MutableStateFlow<ProjectStatus?>(null)
    private val selectedProjectIdFlow = MutableStateFlow<Long?>(null)
    private val onlyUnpaidFlow = MutableStateFlow(false)
    private val onlyLowStockFlow = MutableStateFlow(false)
    private val workerProjectFilterFlow = MutableStateFlow<Long?>(null)
    private val materialProjectFilterFlow = MutableStateFlow<Long?>(null)

    private val filterFlow = combine(
        combine(languageFlow, themeModeFlow, searchQueryFlow, statusFilterFlow, selectedProjectIdFlow) { lang, theme, q, status, pid ->
            FilterState(lang, theme, q, status, pid, false, false, null, null)
        },
        combine(onlyUnpaidFlow, onlyLowStockFlow, workerProjectFilterFlow, materialProjectFilterFlow) { unpaid, low, wPid, mPid ->
            listOf(unpaid, low, wPid, mPid)
        }
    ) { base, extra ->
        base.copy(
            onlyUnpaid = extra[0] as Boolean,
            onlyLowStock = extra[1] as Boolean,
            workerProjectFilter = extra[2] as Long?,
            materialProjectFilter = extra[3] as Long?
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        repo.allProjects,
        repo.allExpenses,
        repo.allWorkers,
        repo.allMaterials,
        filterFlow
    ) { projects, expenses, workers, materials, filter ->
        val expensesByProject = expenses.groupBy { it.projectId }
        val workersByProject = workers.groupBy { it.projectId }
        val materialsByProject = materials.groupBy { it.projectId }

        val summaries = projects.map { project ->
            val pExpenses = expensesByProject[project.id].orEmpty()
            val pWorkers = workersByProject[project.id].orEmpty()
            val pMaterials = materialsByProject[project.id].orEmpty()
            ProjectSummary(
                project = project,
                expensesTotal = pExpenses.sumOf { it.amount },
                wagesPaid = pWorkers.sumOf { it.amountPaid },
                wagesDue = pWorkers.sumOf { it.balanceDue },
                workerCount = pWorkers.size,
                materialCount = pMaterials.size,
                lowStockCount = pMaterials.count { it.isLowStock }
            )
        }

        val validSelectedId = filter.selectedProjectId?.takeIf { id -> projects.any { it.id == id } }

        MainUiState(
            language = filter.language,
            themeMode = filter.themeMode,
            projects = projects,
            projectSummaries = summaries,
            expenses = expenses,
            workers = workers,
            materials = materials,
            searchQuery = filter.searchQuery,
            selectedStatusFilter = filter.statusFilter,
            selectedProjectId = validSelectedId,
            showOnlyUnpaidWorkers = filter.onlyUnpaid,
            showOnlyLowStock = filter.onlyLowStock,
            selectedWorkerProjectFilter = filter.workerProjectFilter,
            selectedMaterialProjectFilter = filter.materialProjectFilter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(
            language = prefs.getLanguage(),
            themeMode = prefs.getThemeMode()
        )
    )

    fun toggleLanguage() {
        val next = if (languageFlow.value == AppLanguage.SI) AppLanguage.EN else AppLanguage.SI
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.setLanguage(language)
        languageFlow.value = language
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.setThemeMode(mode)
        themeModeFlow.value = mode
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setStatusFilter(status: ProjectStatus?) {
        statusFilterFlow.value = status
    }

    fun selectProject(projectId: Long?) {
        selectedProjectIdFlow.value = projectId
    }

    fun setOnlyUnpaidWorkers(onlyUnpaid: Boolean) {
        onlyUnpaidFlow.value = onlyUnpaid
    }

    fun setOnlyLowStock(onlyLowStock: Boolean) {
        onlyLowStockFlow.value = onlyLowStock
    }

    fun setWorkerProjectFilter(projectId: Long?) {
        workerProjectFilterFlow.value = projectId
    }

    fun setMaterialProjectFilter(projectId: Long?) {
        materialProjectFilterFlow.value = projectId
    }

    fun saveProject(project: ProjectEntity, onSaved: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val id = repo.saveProject(project)
            onSaved?.invoke(id)
        }
    }

    fun deleteProject(projectId: Long) {
        viewModelScope.launch {
            if (selectedProjectIdFlow.value == projectId) selectedProjectIdFlow.value = null
            repo.deleteProjectById(projectId)
        }
    }

    fun updateProjectProgress(projectId: Long, progress: Int) {
        viewModelScope.launch {
            repo.updateProjectProgress(projectId, progress)
            if (progress == 100) {
                repo.updateProjectStatus(projectId, ProjectStatus.COMPLETED)
            }
        }
    }

    fun updateProjectStatus(projectId: Long, status: ProjectStatus) {
        viewModelScope.launch {
            repo.updateProjectStatus(projectId, status)
        }
    }

    fun saveExpense(expense: ExpenseEntity) {
        viewModelScope.launch { repo.saveExpense(expense) }
    }

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch { repo.deleteExpenseById(expenseId) }
    }

    fun saveWorker(worker: WorkerEntity) {
        viewModelScope.launch { repo.saveWorker(worker) }
    }

    fun deleteWorker(workerId: Long) {
        viewModelScope.launch { repo.deleteWorkerById(workerId) }
    }

    fun addWorkerDay(workerId: Long, delta: Double = 1.0) {
        viewModelScope.launch { repo.addWorkerDays(workerId, delta) }
    }

    fun recordWorkerPayment(workerId: Long, amount: Double) {
        viewModelScope.launch { repo.recordWorkerPayment(workerId, amount) }
    }

    fun saveMaterial(material: MaterialEntity) {
        viewModelScope.launch { repo.saveMaterial(material) }
    }

    fun deleteMaterial(materialId: Long) {
        viewModelScope.launch { repo.deleteMaterialById(materialId) }
    }

    fun adjustMaterialQuantity(materialId: Long, delta: Double) {
        viewModelScope.launch { repo.adjustMaterialQuantity(materialId, delta) }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            repo.loadSampleData(languageFlow.value)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            selectedProjectIdFlow.value = null
            repo.clearAllData()
        }
    }

    fun buildTextReport(): String {
        val state = uiState.value
        val s = stringsFor(state.language)
        val nf = NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 0 }
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        fun rs(v: Double) = "${s.currencyPrefix} ${nf.format(v)}"

        return buildString {
            appendLine("=== ${s.appTitle} ===")
            appendLine(dateStr)
            appendLine()
            appendLine("[${s.reportSummaryTitle}]")
            appendLine("${s.allProjectsCount}: ${state.projects.size} (${s.activeProjects}: ${state.activeProjectCount})")
            appendLine("${s.totalBudget}: ${rs(state.totalBudget)}")
            appendLine("${s.totalSpent}: ${rs(state.totalSpent)}")
            appendLine("  • ${s.expensesTotal}: ${rs(state.totalExpenses)}")
            appendLine("  • ${s.wagesPaid}: ${rs(state.totalWagesPaid)}")
            appendLine("${s.remaining}: ${rs(state.totalRemaining)}")
            appendLine("${s.wagesDue}: ${rs(state.totalWagesDue)}")
            appendLine("${s.inventoryValue}: ${rs(state.totalInventoryValue)}")
            if (state.projectSummaries.isNotEmpty()) {
                appendLine()
                appendLine("[${s.navProjects}]")
                state.projectSummaries.forEach { summary ->
                    val p = summary.project
                    appendLine("• ${p.name} (${s.statusName(p.parsedStatus())}) — ${p.progress}%")
                    appendLine("  ${s.totalBudget}: ${rs(p.budget)} | ${s.totalSpent}: ${rs(summary.totalSpent)} | ${s.remaining}: ${rs(summary.remaining)}")
                    if (summary.lowStockCount > 0) {
                        appendLine("  ⚠ ${s.lowStockBadge}: ${summary.lowStockCount}")
                    }
                }
            }
            val lowMaterials = state.materials.filter { it.isLowStock }
            if (lowMaterials.isNotEmpty()) {
                appendLine()
                appendLine("[${s.filterLowStock}]")
                lowMaterials.forEach { m ->
                    appendLine("• ${m.name}: ${m.quantity} ${s.unitName(m.parsedUnit())} (${s.alertBelowLabel}: ${m.minAlertQuantity})")
                }
            }
        }
    }

    fun buildCsvReport(): String {
        val state = uiState.value
        val projectNames = state.projects.associate { it.id to it.name }
        fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
        return buildString {
            appendLine("Type,Project,Name,Category/Role/Unit,Status/Qty,Amount/Rate,Paid/Alert,Balance/Location")
            state.projects.forEach { p ->
                appendLine(
                    listOf("Project", esc(p.name), esc(p.clientName), p.status, "${p.progress}%", p.budget.toString(), "", esc(p.location))
                        .joinToString(",")
                )
            }
            state.expenses.forEach { e ->
                appendLine(
                    listOf("Expense", esc(projectNames[e.projectId].orEmpty()), esc(e.title), e.category, "", e.amount.toString(), "", esc(e.vendor))
                        .joinToString(",")
                )
            }
            state.workers.forEach { w ->
                appendLine(
                    listOf("Worker", esc(projectNames[w.projectId].orEmpty()), esc(w.name), w.role, w.daysWorked.toString(), w.dailyWage.toString(), w.amountPaid.toString(), w.balanceDue.toString())
                        .joinToString(",")
                )
            }
            state.materials.forEach { m ->
                appendLine(
                    listOf("Material", esc(projectNames[m.projectId].orEmpty()), esc(m.name), m.unit, m.quantity.toString(), m.unitCost.toString(), m.minAlertQuantity.toString(), if (m.isLowStock) "LOW" else "OK")
                        .joinToString(",")
                )
            }
        }
    }
}
