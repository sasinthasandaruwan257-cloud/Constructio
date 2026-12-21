package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExpenseCategory
import com.example.data.ExpenseEntity
import com.example.data.MaterialEntity
import com.example.data.MaterialUnit
import com.example.data.ProjectEntity
import com.example.data.ProjectStatus
import com.example.data.WorkerEntity
import com.example.data.WorkerRole
import com.example.ui.strings.LocalStrings
import kotlin.math.roundToInt

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_dialog_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectFormDialog(
    existing: ProjectEntity? = null,
    onSave: (ProjectEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var client by remember { mutableStateOf(existing?.clientName.orEmpty()) }
    var location by remember { mutableStateOf(existing?.location.orEmpty()) }
    var budgetText by remember { mutableStateOf(existing?.budget?.let { formatQuantity(it) }.orEmpty()) }
    var progress by remember { mutableFloatStateOf((existing?.progress ?: 0).toFloat()) }
    var status by remember { mutableStateOf(existing?.parsedStatus() ?: ProjectStatus.ACTIVE) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var nameError by remember { mutableStateOf(false) }
    var budgetError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) s.addProject else s.editProject) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text(s.fieldProjectName) },
                    isError = nameError,
                    supportingText = if (nameError) ({ Text(s.validationRequired) }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("project_name_input")
                )
                OutlinedTextField(
                    value = client,
                    onValueChange = { client = it },
                    label = { Text(s.fieldClientName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text(s.fieldLocation) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it; budgetError = false },
                    label = { Text(s.fieldBudget) },
                    isError = budgetError,
                    supportingText = if (budgetError) ({ Text(s.validationNumber) }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("project_budget_input")
                )
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.fieldInitialProgress, style = MaterialTheme.typography.labelMedium)
                        Text("${progress.roundToInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = progress,
                        onValueChange = { progress = it },
                        valueRange = 0f..100f
                    )
                }
                Text(s.fieldStatus, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProjectStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(s.statusName(st)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.fieldNotes) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val budgetVal = budgetText.trim().replace(",", "").toDoubleOrNull()
                    nameError = name.isBlank()
                    budgetError = budgetVal == null || budgetVal < 0.0
                    if (!nameError && !budgetError && budgetVal != null) {
                        onSave(
                            ProjectEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                clientName = client.trim(),
                                location = location.trim(),
                                budget = budgetVal,
                                progress = progress.roundToInt(),
                                status = status.name,
                                startDate = existing?.startDate ?: System.currentTimeMillis(),
                                targetDate = existing?.targetDate ?: (System.currentTimeMillis() + 90L * 86_400_000L),
                                notes = notes.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_project_button")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProjectSelectorDropdown(
    projects: List<ProjectEntity>,
    selectedId: Long,
    onSelect: (Long) -> Unit
) {
    val s = LocalStrings.current
    var expanded by remember { mutableStateOf(false) }
    val selectedName = projects.find { it.id == selectedId }?.name.orEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(s.fieldSelectProject) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            projects.forEach { project ->
                DropdownMenuItem(
                    text = { Text(project.name) },
                    onClick = {
                        onSelect(project.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormDialog(
    projects: List<ProjectEntity>,
    defaultProjectId: Long,
    existing: ExpenseEntity? = null,
    onSave: (ExpenseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var projectId by remember { mutableStateOf(existing?.projectId ?: defaultProjectId) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var amountText by remember { mutableStateOf(existing?.amount?.let { formatQuantity(it) }.orEmpty()) }
    var category by remember { mutableStateOf(existing?.parsedCategory() ?: ExpenseCategory.MATERIALS) }
    var vendor by remember { mutableStateOf(existing?.vendor.orEmpty()) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) s.addExpense else s.editExpense) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (projects.size > 1 && existing == null) {
                    ProjectSelectorDropdown(projects, projectId) { projectId = it }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    label = { Text(s.fieldExpenseTitle) },
                    isError = titleError,
                    supportingText = if (titleError) ({ Text(s.validationRequired) }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; amountError = false },
                    label = { Text(s.fieldAmount) },
                    isError = amountError,
                    supportingText = if (amountError) ({ Text(s.validationNumber) }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                )
                Text(s.fieldCategory, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(s.categoryName(cat)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = vendor,
                    onValueChange = { vendor = it },
                    label = { Text(s.fieldVendor) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(s.fieldNotes) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amountVal = amountText.trim().replace(",", "").toDoubleOrNull()
                    titleError = title.isBlank()
                    amountError = amountVal == null || amountVal <= 0.0
                    if (!titleError && !amountError && amountVal != null) {
                        onSave(
                            ExpenseEntity(
                                id = existing?.id ?: 0L,
                                projectId = projectId,
                                title = title.trim(),
                                category = category.name,
                                amount = amountVal,
                                date = existing?.date ?: System.currentTimeMillis(),
                                vendor = vendor.trim(),
                                note = note.trim()
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_expense_button")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkerFormDialog(
    projects: List<ProjectEntity>,
    defaultProjectId: Long,
    existing: WorkerEntity? = null,
    onSave: (WorkerEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var projectId by remember { mutableStateOf(existing?.projectId ?: defaultProjectId) }
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var role by remember { mutableStateOf(existing?.parsedRole() ?: WorkerRole.MASON) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var wageText by remember { mutableStateOf(existing?.dailyWage?.let { formatQuantity(it) }.orEmpty()) }
    var daysText by remember { mutableStateOf(existing?.daysWorked?.let { formatQuantity(it) } ?: "0") }
    var paidText by remember { mutableStateOf(existing?.amountPaid?.let { formatQuantity(it) } ?: "0") }
    var nameError by remember { mutableStateOf(false) }
    var wageError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) s.addWorker else s.editWorker) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (projects.size > 1 && existing == null) {
                    ProjectSelectorDropdown(projects, projectId) { projectId = it }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text(s.fieldWorkerName) },
                    isError = nameError,
                    supportingText = if (nameError) ({ Text(s.validationRequired) }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("worker_name_input")
                )
                Text(s.fieldRole, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WorkerRole.entries.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(s.roleName(r)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.fieldPhone) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wageText,
                    onValueChange = { wageText = it; wageError = false },
                    label = { Text(s.fieldDailyWage) },
                    isError = wageError,
                    supportingText = if (wageError) ({ Text(s.validationNumber) }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("worker_wage_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it },
                        label = { Text(s.fieldDaysWorked) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text(s.fieldAmountPaid) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val wage = wageText.trim().replace(",", "").toDoubleOrNull()
                    val days = daysText.trim().toDoubleOrNull() ?: 0.0
                    val paid = paidText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
                    nameError = name.isBlank()
                    wageError = wage == null || wage <= 0.0
                    if (!nameError && !wageError && wage != null) {
                        onSave(
                            WorkerEntity(
                                id = existing?.id ?: 0L,
                                projectId = projectId,
                                name = name.trim(),
                                role = role.name,
                                phone = phone.trim(),
                                dailyWage = wage,
                                daysWorked = days.coerceAtLeast(0.0),
                                amountPaid = paid.coerceAtLeast(0.0)
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_worker_button")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
fun RecordPaymentDialog(
    worker: WorkerEntity,
    onPay: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var amountText by remember {
        mutableStateOf(
            if (worker.balanceDue > 0.0) formatQuantity(worker.balanceDue) else ""
        )
    }
    var hasError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.recordPaymentTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${worker.name} • ${s.roleName(worker.parsedRole())}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "${s.wagesDue}: ${formatCurrency(worker.balanceDue, s.currencyPrefix)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; hasError = false },
                    label = { Text(s.fieldPaymentAmount) },
                    isError = hasError,
                    supportingText = if (hasError) ({ Text(s.validationNumber) }) else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = amountText.trim().replace(",", "").toDoubleOrNull()
                    if (value == null || value <= 0.0) {
                        hasError = true
                    } else {
                        onPay(value)
                    }
                },
                modifier = Modifier.testTag("confirm_payment_button")
            ) {
                Text(s.payButton)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MaterialFormDialog(
    projects: List<ProjectEntity>,
    defaultProjectId: Long,
    existing: MaterialEntity? = null,
    onSave: (MaterialEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    var projectId by remember { mutableStateOf(existing?.projectId ?: defaultProjectId) }
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var unit by remember { mutableStateOf(existing?.parsedUnit() ?: MaterialUnit.BAGS) }
    var qtyText by remember { mutableStateOf(existing?.quantity?.let { formatQuantity(it) }.orEmpty()) }
    var minAlertText by remember { mutableStateOf(existing?.minAlertQuantity?.let { formatQuantity(it) } ?: "5") }
    var costText by remember { mutableStateOf(existing?.unitCost?.let { formatQuantity(it) } ?: "0") }
    var nameError by remember { mutableStateOf(false) }
    var qtyError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) s.addMaterial else s.editMaterial) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (projects.size > 1 && existing == null) {
                    ProjectSelectorDropdown(projects, projectId) { projectId = it }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text(s.fieldMaterialName) },
                    isError = nameError,
                    supportingText = if (nameError) ({ Text(s.validationRequired) }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("material_name_input")
                )
                Text(s.fieldUnit, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MaterialUnit.entries.forEach { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(s.unitName(u)) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it; qtyError = false },
                        label = { Text(s.fieldQuantity) },
                        isError = qtyError,
                        supportingText = if (qtyError) ({ Text(s.validationNumber) }) else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("material_qty_input")
                    )
                    OutlinedTextField(
                        value = minAlertText,
                        onValueChange = { minAlertText = it },
                        label = { Text(s.fieldMinAlert) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text(s.fieldUnitCost) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyText.trim().toDoubleOrNull()
                    val minAlert = minAlertText.trim().toDoubleOrNull() ?: 5.0
                    val cost = costText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
                    nameError = name.isBlank()
                    qtyError = qty == null || qty < 0.0
                    if (!nameError && !qtyError && qty != null) {
                        onSave(
                            MaterialEntity(
                                id = existing?.id ?: 0L,
                                projectId = projectId,
                                name = name.trim(),
                                unit = unit.name,
                                quantity = qty,
                                minAlertQuantity = minAlert.coerceAtLeast(0.0),
                                unitCost = cost.coerceAtLeast(0.0)
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_material_button")
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
