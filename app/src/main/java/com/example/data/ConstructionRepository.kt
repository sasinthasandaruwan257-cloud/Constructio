package com.example.data

import kotlinx.coroutines.flow.Flow

class ConstructionRepository(
    private val projectDao: ProjectDao,
    private val expenseDao: ExpenseDao,
    private val workerDao: WorkerDao,
    private val materialDao: MaterialDao
) {
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    val allWorkers: Flow<List<WorkerEntity>> = workerDao.getAllWorkers()
    val allMaterials: Flow<List<MaterialEntity>> = materialDao.getAllMaterials()

    suspend fun saveProject(project: ProjectEntity): Long =
        if (project.id == 0L) projectDao.insertProject(project)
        else {
            projectDao.updateProject(project)
            project.id
        }

    suspend fun deleteProjectById(id: Long) = projectDao.deleteProjectById(id)

    suspend fun updateProjectProgress(id: Long, progress: Int) =
        projectDao.updateProgress(id, progress.coerceIn(0, 100))

    suspend fun updateProjectStatus(id: Long, status: ProjectStatus) =
        projectDao.updateStatus(id, status.name)

    suspend fun saveExpense(expense: ExpenseEntity) {
        if (expense.id == 0L) expenseDao.insertExpense(expense)
        else expenseDao.updateExpense(expense)
    }

    suspend fun deleteExpenseById(id: Long) = expenseDao.deleteExpenseById(id)

    suspend fun saveWorker(worker: WorkerEntity) {
        if (worker.id == 0L) workerDao.insertWorker(worker)
        else workerDao.updateWorker(worker.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteWorkerById(id: Long) = workerDao.deleteWorkerById(id)

    suspend fun addWorkerDays(id: Long, delta: Double) = workerDao.addDaysWorked(id, delta)

    suspend fun recordWorkerPayment(id: Long, amount: Double) {
        if (amount > 0.0) workerDao.recordPayment(id, amount)
    }

    suspend fun saveMaterial(material: MaterialEntity) {
        if (material.id == 0L) materialDao.insertMaterial(material)
        else materialDao.updateMaterial(material.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteMaterialById(id: Long) = materialDao.deleteMaterialById(id)

    suspend fun adjustMaterialQuantity(id: Long, delta: Double) =
        materialDao.adjustQuantity(id, delta)

    suspend fun clearAllData() = projectDao.deleteAll()

    suspend fun loadSampleData(language: AppLanguage) {
        val now = System.currentTimeMillis()
        val day = 24L * 60L * 60L * 1000L
        val isSi = language == AppLanguage.SI

        val houseId = projectDao.insertProject(
            ProjectEntity(
                name = if (isSi) "කඩවත දෙමහල් නිවස" else "Kadawatha Two-Story House",
                clientName = if (isSi) "රුවන් පෙරේරා" else "Ruwan Perera",
                location = if (isSi) "කඩවත, ගම්පහ" else "Kadawatha, Gampaha",
                budget = 8_500_000.0,
                progress = 62,
                status = ProjectStatus.ACTIVE.name,
                startDate = now - 75L * day,
                targetDate = now + 90L * day,
                notes = if (isSi) "බිම් මහල සහ පළමු මහල කොන්ක්‍රීට් අවසන්" else "Ground & first floor slab completed"
            )
        )

        val shopId = projectDao.insertProject(
            ProjectEntity(
                name = if (isSi) "කුරුණෑගල වෙළඳ සංකීර්ණය" else "Kurunegala Retail Complex",
                clientName = if (isSi) "සිල්වා සමාගම" else "Silva Holdings",
                location = if (isSi) "කුරුණෑගල නගරය" else "Kurunegala Town",
                budget = 14_200_000.0,
                progress = 34,
                status = ProjectStatus.ACTIVE.name,
                startDate = now - 40L * day,
                targetDate = now + 180L * day,
                notes = if (isSi) "අත්තිවාරම් සහ කණු වැඩ ක්‍රියාත්මකයි" else "Foundation & column work in progress"
            )
        )

        val wallId = projectDao.insertProject(
            ProjectEntity(
                name = if (isSi) "මායිම් තාප්පය හා ගේට්ටුව" else "Boundary Wall & Gate",
                clientName = if (isSi) "නිමල් ජයසිංහ" else "Nimal Jayasinghe",
                location = if (isSi) "මහරගම" else "Maharagama",
                budget = 1_650_000.0,
                progress = 100,
                status = ProjectStatus.COMPLETED.name,
                startDate = now - 60L * day,
                targetDate = now - 10L * day,
                notes = if (isSi) "පින්තාරු වැඩ සමග සම්පූර්ණ කරන ලදී" else "Completed with final painting"
            )
        )

        // Expenses
        listOf(
            ExpenseEntity(projectId = houseId, title = if (isSi) "සිමෙන්ති මිටි 120" else "Cement 120 Bags", category = ExpenseCategory.MATERIALS.name, amount = 264_000.0, date = now - 14L * day, vendor = "Lanka Hardware"),
            ExpenseEntity(projectId = houseId, title = if (isSi) "යකඩ කම්බි සහ බයින්ඩින්" else "Reinforcement Steel Bars", category = ExpenseCategory.MATERIALS.name, amount = 785_000.0, date = now - 10L * day, vendor = "Metro Steel"),
            ExpenseEntity(projectId = houseId, title = if (isSi) "වැලි සහ මෙටල් ප්‍රවාහනය" else "Sand & Metal Transport", category = ExpenseCategory.TRANSPORT.name, amount = 148_000.0, date = now - 7L * day, vendor = "Raja Transport"),
            ExpenseEntity(projectId = houseId, title = if (isSi) "කොන්ක්‍රීට් මිශ්‍රණ යන්ත්‍ර කුලිය" else "Concrete Mixer Rental", category = ExpenseCategory.EQUIPMENT.name, amount = 65_000.0, date = now - 4L * day, vendor = "City Rentals"),
            ExpenseEntity(projectId = houseId, title = if (isSi) "පළාත් සභා අනුමැති ගාස්තු" else "Council Approval Fees", category = ExpenseCategory.PERMITS.name, amount = 42_000.0, date = now - 45L * day),
            ExpenseEntity(projectId = shopId, title = if (isSi) "බැකෝ යන්ත්‍ර හෑරීම් වැඩ" else "Excavation & Earthwork", category = ExpenseCategory.EQUIPMENT.name, amount = 420_000.0, date = now - 25L * day, vendor = "Wayamba Machinery"),
            ExpenseEntity(projectId = shopId, title = if (isSi) "ගඩොල් සහ සිමෙන්ති බ්ලොක්" else "Cement Blocks & Bricks", category = ExpenseCategory.MATERIALS.name, amount = 610_000.0, date = now - 12L * day, vendor = "Ruhunu Bricks"),
            ExpenseEntity(projectId = shopId, title = if (isSi) "මුල් විදුලි සහ ජල රැහැන්" else "Initial Plumbing & Wiring", category = ExpenseCategory.LABOR.name, amount = 285_000.0, date = now - 5L * day),
            ExpenseEntity(projectId = wallId, title = if (isSi) "තාප්ප ගඩොල් හා පින්තාරු" else "Wall Blocks & Paint", category = ExpenseCategory.MATERIALS.name, amount = 890_000.0, date = now - 30L * day),
            ExpenseEntity(projectId = wallId, title = if (isSi) "යකඩ ගේට්ටු සවිකිරීම" else "Steel Gate Fabrication", category = ExpenseCategory.OTHER.name, amount = 340_000.0, date = now - 18L * day)
        ).forEach { expenseDao.insertExpense(it) }

        // Workers
        listOf(
            WorkerEntity(projectId = houseId, name = if (isSi) "සුනිල් බණ්ඩාර" else "Sunil Bandara", role = WorkerRole.MASON.name, phone = "077 412 8890", dailyWage = 4_500.0, daysWorked = 24.0, amountPaid = 90_000.0),
            WorkerEntity(projectId = houseId, name = if (isSi) "කමල් රත්නායක" else "Kamal Rathnayake", role = WorkerRole.CARPENTER.name, phone = "071 356 2214", dailyWage = 4_800.0, daysWorked = 18.0, amountPaid = 70_000.0),
            WorkerEntity(projectId = houseId, name = if (isSi) "අජිත් කුමාර" else "Ajith Kumara", role = WorkerRole.HELPER.name, phone = "076 908 1122", dailyWage = 2_800.0, daysWorked = 26.0, amountPaid = 65_000.0),
            WorkerEntity(projectId = shopId, name = if (isSi) "මහේෂ් ප්‍රනාන්දු" else "Mahesh Fernando", role = WorkerRole.SUPERVISOR.name, phone = "077 801 5543", dailyWage = 6_000.0, daysWorked = 22.0, amountPaid = 120_000.0),
            WorkerEntity(projectId = shopId, name = if (isSi) "චමින්ද සිල්වා" else "Chaminda Silva", role = WorkerRole.ELECTRICIAN.name, phone = "075 634 9901", dailyWage = 5_000.0, daysWorked = 10.0, amountPaid = 35_000.0),
            WorkerEntity(projectId = wallId, name = if (isSi) "ප්‍රසන්න ගුණවර්ධන" else "Prasanna Gunawardena", role = WorkerRole.PAINTER.name, phone = "070 441 7782", dailyWage = 4_200.0, daysWorked = 12.0, amountPaid = 50_400.0)
        ).forEach { workerDao.insertWorker(it) }

        // Materials
        listOf(
            MaterialEntity(projectId = houseId, name = if (isSi) "සිමෙන්ති (50kg)" else "Cement (50kg)", unit = MaterialUnit.BAGS.name, quantity = 14.0, minAlertQuantity = 20.0, unitCost = 2_200.0),
            MaterialEntity(projectId = houseId, name = if (isSi) "ගංගා වැලි" else "River Sand", unit = MaterialUnit.CUBES.name, quantity = 6.5, minAlertQuantity = 3.0, unitCost = 24_000.0),
            MaterialEntity(projectId = houseId, name = if (isSi) "12mm යකඩ කම්බි" else "12mm Steel Bars", unit = MaterialUnit.PIECES.name, quantity = 8.0, minAlertQuantity = 15.0, unitCost = 2_650.0),
            MaterialEntity(projectId = houseId, name = if (isSi) "බිත්ති තීන්ත (වැසි ආරක්ෂිත)" else "Exterior Weather Paint", unit = MaterialUnit.LITERS.name, quantity = 36.0, minAlertQuantity = 10.0, unitCost = 2_100.0),
            MaterialEntity(projectId = shopId, name = if (isSi) "සිමෙන්ති බ්ලොක් ගල්" else "Cement Blocks (6\")", unit = MaterialUnit.PIECES.name, quantity = 850.0, minAlertQuantity = 300.0, unitCost = 115.0),
            MaterialEntity(projectId = shopId, name = if (isSi) "3/4 මෙටල් ගල්" else "3/4 Metal Aggregate", unit = MaterialUnit.CUBES.name, quantity = 2.0, minAlertQuantity = 4.0, unitCost = 18_500.0),
            MaterialEntity(projectId = wallId, name = if (isSi) "PVC ජල නල" else "PVC Conduits", unit = MaterialUnit.FEET.name, quantity = 120.0, minAlertQuantity = 30.0, unitCost = 180.0)
        ).forEach { materialDao.insertMaterial(it) }
    }
}
