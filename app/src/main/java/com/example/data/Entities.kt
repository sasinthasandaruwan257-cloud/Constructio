package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ProjectStatus {
    ACTIVE,
    ON_HOLD,
    COMPLETED
}

enum class ExpenseCategory {
    MATERIALS,
    LABOR,
    TRANSPORT,
    EQUIPMENT,
    PERMITS,
    OTHER
}

enum class WorkerRole {
    MASON,
    CARPENTER,
    ELECTRICIAN,
    PLUMBER,
    PAINTER,
    HELPER,
    SUPERVISOR
}

enum class MaterialUnit {
    BAGS,
    CUBES,
    TONS,
    PIECES,
    LITERS,
    KG,
    FEET
}

enum class AppLanguage {
    SI,
    EN
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val clientName: String,
    val location: String,
    val budget: Double,
    val progress: Int = 0,
    val status: String = ProjectStatus.ACTIVE.name,
    val startDate: Long = System.currentTimeMillis(),
    val targetDate: Long = System.currentTimeMillis() + 90L * 24L * 60L * 60L * 1000L,
    val notes: String = ""
) {
    fun parsedStatus(): ProjectStatus =
        runCatching { ProjectStatus.valueOf(status) }.getOrDefault(ProjectStatus.ACTIVE)
}

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val category: String = ExpenseCategory.MATERIALS.name,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val vendor: String = "",
    val note: String = ""
) {
    fun parsedCategory(): ExpenseCategory =
        runCatching { ExpenseCategory.valueOf(category) }.getOrDefault(ExpenseCategory.OTHER)
}

@Entity(
    tableName = "workers",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class WorkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val role: String = WorkerRole.MASON.name,
    val phone: String = "",
    val dailyWage: Double,
    val daysWorked: Double = 0.0,
    val amountPaid: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun parsedRole(): WorkerRole =
        runCatching { WorkerRole.valueOf(role) }.getOrDefault(WorkerRole.HELPER)

    val totalEarned: Double get() = dailyWage * daysWorked
    val balanceDue: Double get() = (totalEarned - amountPaid).coerceAtLeast(0.0)
}

@Entity(
    tableName = "materials",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val unit: String = MaterialUnit.BAGS.name,
    val quantity: Double,
    val minAlertQuantity: Double = 5.0,
    val unitCost: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun parsedUnit(): MaterialUnit =
        runCatching { MaterialUnit.valueOf(unit) }.getOrDefault(MaterialUnit.PIECES)

    val isLowStock: Boolean get() = quantity <= minAlertQuantity
    val totalValue: Double get() = quantity * unitCost
}
