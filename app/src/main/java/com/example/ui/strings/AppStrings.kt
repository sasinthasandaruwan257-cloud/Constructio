package com.example.ui.strings

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.ExpenseCategory
import com.example.data.MaterialUnit
import com.example.data.ProjectStatus
import com.example.data.WorkerRole

data class AppStrings(
    val language: AppLanguage,
    val appTitle: String,
    val appSubtitle: String,
    val navProjects: String,
    val navWorkers: String,
    val navMaterials: String,
    val navReports: String,
    val langToggleShort: String,
    // Hero & summary
    val totalBudget: String,
    val totalSpent: String,
    val remaining: String,
    val overBudget: String,
    val activeProjects: String,
    val allProjectsCount: String,
    val budgetUsed: String,
    val progressLabel: String,
    // Filters & actions
    val searchProjectsHint: String,
    val filterAll: String,
    val filterUnpaid: String,
    val filterLowStock: String,
    val addProject: String,
    val editProject: String,
    val deleteProject: String,
    val addExpense: String,
    val editExpense: String,
    val addWorker: String,
    val editWorker: String,
    val addMaterial: String,
    val editMaterial: String,
    val save: String,
    val cancel: String,
    val delete: String,
    val confirmDeleteTitle: String,
    val confirmDeleteMessage: String,
    val confirmClearTitle: String,
    val confirmClearMessage: String,
    val back: String,
    val edit: String,
    val more: String,
    val loadDemoData: String,
    val clearAllData: String,
    // Empty states
    val emptyProjectsTitle: String,
    val emptyProjectsSubtitle: String,
    val emptyExpensesTitle: String,
    val emptyExpensesSubtitle: String,
    val emptyWorkersTitle: String,
    val emptyWorkersSubtitle: String,
    val emptyMaterialsTitle: String,
    val emptyMaterialsSubtitle: String,
    // Form fields
    val fieldProjectName: String,
    val fieldClientName: String,
    val fieldLocation: String,
    val fieldBudget: String,
    val fieldInitialProgress: String,
    val fieldStatus: String,
    val fieldNotes: String,
    val fieldSelectProject: String,
    val fieldExpenseTitle: String,
    val fieldCategory: String,
    val fieldAmount: String,
    val fieldVendor: String,
    val fieldWorkerName: String,
    val fieldRole: String,
    val fieldPhone: String,
    val fieldDailyWage: String,
    val fieldDaysWorked: String,
    val fieldAmountPaid: String,
    val fieldMaterialName: String,
    val fieldUnit: String,
    val fieldQuantity: String,
    val fieldMinAlert: String,
    val fieldUnitCost: String,
    val fieldPaymentAmount: String,
    val validationRequired: String,
    val validationNumber: String,
    // Detail & cards
    val tabExpenses: String,
    val tabWorkers: String,
    val tabMaterials: String,
    val expensesTotal: String,
    val wagesPaid: String,
    val wagesDue: String,
    val wagesEarned: String,
    val dailyRateShort: String,
    val daysUnit: String,
    val addDayButton: String,
    val payButton: String,
    val recordPaymentTitle: String,
    val lowStockBadge: String,
    val inStockLabel: String,
    val alertBelowLabel: String,
    val inventoryValue: String,
    val noProjectWarning: String,
    val currencyPrefix: String,
    val clientLabel: String,
    val locationLabel: String,
    val updateProgressHint: String,
    val categoryBreakdown: String,
    // Reports & settings
    val reportSummaryTitle: String,
    val projectComparisonTitle: String,
    val shareReport: String,
    val exportCsv: String,
    val reportShareChooser: String,
    val settingsTitle: String,
    val languageLabel: String,
    val themeLabel: String,
    val storageStatusTitle: String,
    val storageStatusSubtitle: String,
    val dataToolsTitle: String,
    val sampleLoadedMsg: String,
    val dataClearedMsg: String,
    val recordsSummary: String,
    // Enums
    val statusName: (ProjectStatus) -> String,
    val categoryName: (ExpenseCategory) -> String,
    val roleName: (WorkerRole) -> String,
    val unitName: (MaterialUnit) -> String,
    val themeName: (AppThemeMode) -> String
)

val SinhalaStrings = AppStrings(
    language = AppLanguage.SI,
    appTitle = "ඉදිකිරීම් කළමනාකරු",
    appSubtitle = "Offline Construction Manager",
    navProjects = "ව්‍යාපෘති",
    navWorkers = "සේවකයින්",
    navMaterials = "ද්‍රව්‍ය",
    navReports = "වාර්තා",
    langToggleShort = "EN",
    totalBudget = "මුළු අයවැය",
    totalSpent = "මුළු වියදම",
    remaining = "ඉතිරි මුදල",
    overBudget = "අයවැය ඉක්මවා ඇත",
    activeProjects = "ක්‍රියාත්මක",
    allProjectsCount = "මුළු ව්‍යාපෘති",
    budgetUsed = "වියදම් ප්‍රතිශතය",
    progressLabel = "ප්‍රගතිය",
    searchProjectsHint = "ව්‍යාපෘතිය හෝ ස්ථානය සොයන්න...",
    filterAll = "සියල්ල",
    filterUnpaid = "හිඟ වැටුප්",
    filterLowStock = "අඩු තොග",
    addProject = "නව ව්‍යාපෘතියක්",
    editProject = "ව්‍යාපෘතිය සංස්කරණය",
    deleteProject = "ව්‍යාපෘතිය මකන්න",
    addExpense = "වියදමක් එක් කරන්න",
    editExpense = "වියදම සංස්කරණය",
    addWorker = "සේවකයෙක් එක් කරන්න",
    editWorker = "සේවක තොරතුරු",
    addMaterial = "ද්‍රව්‍යයක් එක් කරන්න",
    editMaterial = "ද්‍රව්‍ය සංස්කරණය",
    save = "සුරකින්න",
    cancel = "අවලංගු කරන්න",
    delete = "මකන්න",
    confirmDeleteTitle = "මකා දැමීම තහවුරු කරන්න",
    confirmDeleteMessage = "මෙම තොරතුරු ස්ථිරවම මකා දැමීමට අවශ්‍යද?",
    confirmClearTitle = "සියලු දත්ත මකන්නද?",
    confirmClearMessage = "මෙම උපාංගයේ ඇති සියලුම ව්‍යාපෘති, වියදම්, සේවක හා ද්‍රව්‍ය දත්ත මැකී යනු ඇත.",
    back = "ආපසු",
    edit = "සංස්කරණය",
    more = "වෙනත්",
    loadDemoData = "ආදර්ශ ව්‍යාපෘති එක් කරන්න",
    clearAllData = "සියලු දත්ත හිස් කරන්න",
    emptyProjectsTitle = "තවමත් ව්‍යාපෘති නොමැත",
    emptyProjectsSubtitle = "අයවැය, වියදම් සහ 0–100% ප්‍රගතිය පාලනය කිරීමට ඔබේ පළමු ව්‍යාපෘතිය එක් කරන්න.",
    emptyExpensesTitle = "වියදම් වාර්තා නොමැත",
    emptyExpensesSubtitle = "ද්‍රව්‍ය, ප්‍රවාහන හෝ යන්ත්‍ර කුලී වියදම් මෙහි සටහන් කරන්න.",
    emptyWorkersTitle = "සේවකයින් නොමැත",
    emptyWorkersSubtitle = "සේවකයින්, දෛනික වැටුප් සහ පැමිණීම කළමනාකරණය කිරීමට එක් කරන්න.",
    emptyMaterialsTitle = "ද්‍රව්‍ය තොග නොමැත",
    emptyMaterialsSubtitle = "සිමෙන්ති, වැලි, යකඩ ආදී තොග සහ අඩු-තොග අනතුරු ඇඟවීම් සකසන්න.",
    fieldProjectName = "ව්‍යාපෘතියේ නම *",
    fieldClientName = "සේවාදායකයාගේ නම",
    fieldLocation = "ස්ථානය",
    fieldBudget = "අයවැය (රු.) *",
    fieldInitialProgress = "ප්‍රගතිය",
    fieldStatus = "තත්ත්වය",
    fieldNotes = "සටහන්",
    fieldSelectProject = "ව්‍යාපෘතිය තෝරන්න",
    fieldExpenseTitle = "වියදම් විස්තරය *",
    fieldCategory = "කාණ්ඩය",
    fieldAmount = "මුදල (රු.) *",
    fieldVendor = "සැපයුම්කරු / කඩය",
    fieldWorkerName = "සේවකයාගේ නම *",
    fieldRole = "තනතුර / කාර්යය",
    fieldPhone = "දුරකථන අංකය",
    fieldDailyWage = "දෛනික වැටුප (රු.) *",
    fieldDaysWorked = "වැඩ කළ දින",
    fieldAmountPaid = "ගෙවූ මුදල (රු.)",
    fieldMaterialName = "ද්‍රව්‍යයේ නම *",
    fieldUnit = "ඒකකය",
    fieldQuantity = "තොග ප්‍රමාණය *",
    fieldMinAlert = "අවම අනතුරු ඇඟවීමේ සීමාව",
    fieldUnitCost = "ඒකක මිල (රු.)",
    fieldPaymentAmount = "ගෙවන මුදල (රු.) *",
    validationRequired = "කරුණාකර මෙම කොටස පුරවන්න",
    validationNumber = "කරුණාකර නිවැරදි සංඛ්‍යාවක් ඇතුළත් කරන්න",
    tabExpenses = "වියදම්",
    tabWorkers = "සේවකයින්",
    tabMaterials = "ද්‍රව්‍ය තොග",
    expensesTotal = "වියදම් එකතුව",
    wagesPaid = "ගෙවූ වැටුප්",
    wagesDue = "ගෙවිය යුතු හිඟය",
    wagesEarned = "මුළු උපයාගත්",
    dailyRateShort = "දිනකට",
    daysUnit = "දින",
    addDayButton = "+1 දිනයක්",
    payButton = "ගෙවන්න",
    recordPaymentTitle = "වැටුප් ගෙවීම සටහන් කරන්න",
    lowStockBadge = "අඩු තොග",
    inStockLabel = "තොගයේ ඇත",
    alertBelowLabel = "අවම සීමාව",
    inventoryValue = "තොගයේ වටිනාකම",
    noProjectWarning = "කරුණාකර පළමුව ව්‍යාපෘතියක් සාදන්න.",
    currencyPrefix = "රු.",
    clientLabel = "සේවාදායකයා",
    locationLabel = "ස්ථානය",
    updateProgressHint = "ප්‍රගතිය යාවත්කාලීන කරන්න (0–100%)",
    categoryBreakdown = "කාණ්ඩ අනුව වියදම්",
    reportSummaryTitle = "මූල්‍ය සාරාංශ වාර්තාව",
    projectComparisonTitle = "ව්‍යාපෘති අයවැය සහ වියදම්",
    shareReport = "වාර්තාව බෙදාගන්න",
    exportCsv = "CSV (Excel) ගොනුව",
    reportShareChooser = "වාර්තාව බෙදාගන්න",
    settingsTitle = "සැකසුම්",
    languageLabel = "භාෂාව / Language",
    themeLabel = "තේමාව",
    storageStatusTitle = "Offline Room / SQLite ගබඩාව",
    storageStatusSubtitle = "සියලු දත්ත ඔබගේ දුරකථනයේ ආරක්ෂිතව සුරැකේ. අන්තර්ජාලය අවශ්‍ය නොවේ.",
    dataToolsTitle = "දත්ත කළමනාකරණය",
    sampleLoadedMsg = "ආදර්ශ ව්‍යාපෘති දත්ත සාර්ථකව එක් කරන ලදී",
    dataClearedMsg = "සියලු දත්ත මකා දමන ලදී",
    recordsSummary = "දත්ත සාරාංශය",
    statusName = { status ->
        when (status) {
            ProjectStatus.ACTIVE -> "ක්‍රියාත්මක"
            ProjectStatus.ON_HOLD -> "අත්හිටුවා"
            ProjectStatus.COMPLETED -> "සම්පූර්ණ"
        }
    },
    categoryName = { category ->
        when (category) {
            ExpenseCategory.MATERIALS -> "ද්‍රව්‍ය"
            ExpenseCategory.LABOR -> "ශ්‍රමය"
            ExpenseCategory.TRANSPORT -> "ප්‍රවාහන"
            ExpenseCategory.EQUIPMENT -> "යන්ත්‍ර/උපකරණ"
            ExpenseCategory.PERMITS -> "අනුමැති/බලපත්‍ර"
            ExpenseCategory.OTHER -> "වෙනත්"
        }
    },
    roleName = { role ->
        when (role) {
            WorkerRole.MASON -> "මේසන් බාස්"
            WorkerRole.CARPENTER -> "වඩු බාස්"
            WorkerRole.ELECTRICIAN -> "විදුලි කාර්මික"
            WorkerRole.PLUMBER -> "ජලනල කාර්මික"
            WorkerRole.PAINTER -> "පින්තාරු"
            WorkerRole.HELPER -> "අත්උදව්කරු"
            WorkerRole.SUPERVISOR -> "අධීක්ෂක"
        }
    },
    unitName = { unit ->
        when (unit) {
            MaterialUnit.BAGS -> "මිටි"
            MaterialUnit.CUBES -> "කියුබ්"
            MaterialUnit.TONS -> "ටොන්"
            MaterialUnit.PIECES -> "ගණන්/කෑලි"
            MaterialUnit.LITERS -> "ලීටර්"
            MaterialUnit.KG -> "කි.ග්‍රෑ."
            MaterialUnit.FEET -> "අඩි"
        }
    },
    themeName = { theme ->
        when (theme) {
            AppThemeMode.SYSTEM -> "පද්ධතිය"
            AppThemeMode.LIGHT -> "ආලෝක"
            AppThemeMode.DARK -> "අඳුරු"
        }
    }
)

val EnglishStrings = AppStrings(
    language = AppLanguage.EN,
    appTitle = "ConstructionManager",
    appSubtitle = "Offline Site & Budget Control",
    navProjects = "Projects",
    navWorkers = "Workers",
    navMaterials = "Materials",
    navReports = "Reports",
    langToggleShort = "සිං",
    totalBudget = "Total Budget",
    totalSpent = "Total Spent",
    remaining = "Remaining",
    overBudget = "Over Budget",
    activeProjects = "Active",
    allProjectsCount = "All Projects",
    budgetUsed = "Budget Used",
    progressLabel = "Progress",
    searchProjectsHint = "Search project or location...",
    filterAll = "All",
    filterUnpaid = "Due Wages",
    filterLowStock = "Low Stock",
    addProject = "New Project",
    editProject = "Edit Project",
    deleteProject = "Delete Project",
    addExpense = "Add Expense",
    editExpense = "Edit Expense",
    addWorker = "Add Worker",
    editWorker = "Edit Worker",
    addMaterial = "Add Material",
    editMaterial = "Edit Material",
    save = "Save",
    cancel = "Cancel",
    delete = "Delete",
    confirmDeleteTitle = "Confirm Delete",
    confirmDeleteMessage = "Are you sure you want to permanently remove this record?",
    confirmClearTitle = "Clear All Data?",
    confirmClearMessage = "This will permanently delete all projects, expenses, workers, and materials on this device.",
    back = "Back",
    edit = "Edit",
    more = "More",
    loadDemoData = "Load Sample Projects",
    clearAllData = "Clear All Data",
    emptyProjectsTitle = "No Projects Yet",
    emptyProjectsSubtitle = "Add your first construction site to track budget, expenses, workers, and 0–100% progress offline.",
    emptyExpensesTitle = "No Expenses Logged",
    emptyExpensesSubtitle = "Record materials, transport, equipment rentals, or permits here.",
    emptyWorkersTitle = "No Workers Added",
    emptyWorkersSubtitle = "Track daily wage rates, attendance days, and wage balances due.",
    emptyMaterialsTitle = "No Materials Tracked",
    emptyMaterialsSubtitle = "Track cement, sand, steel bars, and automatic low-stock alerts.",
    fieldProjectName = "Project Name *",
    fieldClientName = "Client Name",
    fieldLocation = "Site Location",
    fieldBudget = "Budget (Rs.) *",
    fieldInitialProgress = "Progress",
    fieldStatus = "Status",
    fieldNotes = "Notes",
    fieldSelectProject = "Select Project",
    fieldExpenseTitle = "Expense Description *",
    fieldCategory = "Category",
    fieldAmount = "Amount (Rs.) *",
    fieldVendor = "Vendor / Supplier",
    fieldWorkerName = "Worker Name *",
    fieldRole = "Trade / Role",
    fieldPhone = "Phone Number",
    fieldDailyWage = "Daily Wage (Rs.) *",
    fieldDaysWorked = "Days Worked",
    fieldAmountPaid = "Amount Paid (Rs.)",
    fieldMaterialName = "Material Name *",
    fieldUnit = "Unit",
    fieldQuantity = "Quantity in Stock *",
    fieldMinAlert = "Low Stock Alert Below",
    fieldUnitCost = "Unit Cost (Rs.)",
    fieldPaymentAmount = "Payment Amount (Rs.) *",
    validationRequired = "This field is required",
    validationNumber = "Enter a valid number",
    tabExpenses = "Expenses",
    tabWorkers = "Workers",
    tabMaterials = "Materials",
    expensesTotal = "Total Expenses",
    wagesPaid = "Wages Paid",
    wagesDue = "Balance Due",
    wagesEarned = "Total Earned",
    dailyRateShort = "/day",
    daysUnit = "days",
    addDayButton = "+1 Day",
    payButton = "Pay",
    recordPaymentTitle = "Record Wage Payment",
    lowStockBadge = "Low Stock",
    inStockLabel = "In Stock",
    alertBelowLabel = "Min Alert",
    inventoryValue = "Inventory Value",
    noProjectWarning = "Please create a project first.",
    currencyPrefix = "Rs.",
    clientLabel = "Client",
    locationLabel = "Location",
    updateProgressHint = "Update site progress (0–100%)",
    categoryBreakdown = "Expenses by Category",
    reportSummaryTitle = "Financial Summary",
    projectComparisonTitle = "Budget vs Spent by Project",
    shareReport = "Share Summary",
    exportCsv = "Export CSV (Excel)",
    reportShareChooser = "Share Report",
    settingsTitle = "Settings",
    languageLabel = "Language / භාෂාව",
    themeLabel = "Appearance",
    storageStatusTitle = "Offline Room / SQLite Storage",
    storageStatusSubtitle = "All data is safely stored on this device. No internet connection required.",
    dataToolsTitle = "Data Management",
    sampleLoadedMsg = "Sample projects loaded successfully",
    dataClearedMsg = "All local data cleared",
    recordsSummary = "Local Database Records",
    statusName = { status ->
        when (status) {
            ProjectStatus.ACTIVE -> "Active"
            ProjectStatus.ON_HOLD -> "On Hold"
            ProjectStatus.COMPLETED -> "Completed"
        }
    },
    categoryName = { category ->
        when (category) {
            ExpenseCategory.MATERIALS -> "Materials"
            ExpenseCategory.LABOR -> "Labor"
            ExpenseCategory.TRANSPORT -> "Transport"
            ExpenseCategory.EQUIPMENT -> "Equipment"
            ExpenseCategory.PERMITS -> "Permits"
            ExpenseCategory.OTHER -> "Other"
        }
    },
    roleName = { role ->
        when (role) {
            WorkerRole.MASON -> "Mason"
            WorkerRole.CARPENTER -> "Carpenter"
            WorkerRole.ELECTRICIAN -> "Electrician"
            WorkerRole.PLUMBER -> "Plumber"
            WorkerRole.PAINTER -> "Painter"
            WorkerRole.HELPER -> "Helper"
            WorkerRole.SUPERVISOR -> "Supervisor"
        }
    },
    unitName = { unit ->
        when (unit) {
            MaterialUnit.BAGS -> "Bags"
            MaterialUnit.CUBES -> "Cubes"
            MaterialUnit.TONS -> "Tons"
            MaterialUnit.PIECES -> "Pcs"
            MaterialUnit.LITERS -> "Liters"
            MaterialUnit.KG -> "kg"
            MaterialUnit.FEET -> "ft"
        }
    },
    themeName = { theme ->
        when (theme) {
            AppThemeMode.SYSTEM -> "System"
            AppThemeMode.LIGHT -> "Light"
            AppThemeMode.DARK -> "Dark"
        }
    }
)

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.SI) SinhalaStrings else EnglishStrings

val LocalStrings = staticCompositionLocalOf<AppStrings> { SinhalaStrings }
