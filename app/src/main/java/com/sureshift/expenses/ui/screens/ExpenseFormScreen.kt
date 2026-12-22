package com.sureshift.expenses.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.Category
import com.sureshift.expenses.data.CostScope
import com.sureshift.expenses.data.Expense
import com.sureshift.expenses.data.PaidBy
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.AmountField
import com.sureshift.expenses.ui.components.DateField
import com.sureshift.expenses.ui.components.PickerField
import com.sureshift.expenses.ui.components.PlainTextField
import com.sureshift.expenses.ui.components.ReceiptThumb
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.util.formatDayShort
import com.sureshift.expenses.util.parseAmountToPaise
import com.sureshift.expenses.util.prettyGroup
import com.sureshift.expenses.util.prettyPaidBy
import com.sureshift.expenses.util.today
import com.sureshift.expenses.util.toAmountInput
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    expenseId: Long?,
    presetBookingId: Long?,
    onDone: () -> Unit,
) {
    val repo = rememberRepository()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val categories by remember { repo.masters.activeCategories() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val vehicles by remember { repo.masters.activeVehicles() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val staff by remember { repo.masters.activeStaff() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val recentJobs by remember { repo.bookings.recent(today().minusMonths(3).toEpochDay()) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var day by rememberSaveable { mutableStateOf(today().toEpochDay()) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var bookingId by rememberSaveable { mutableStateOf(presetBookingId) }
    var vehicleId by rememberSaveable { mutableStateOf<Long?>(null) }
    var staffId by rememberSaveable { mutableStateOf<Long?>(null) }
    var paidByName by rememberSaveable { mutableStateOf(PaidBy.CASH.name) }
    var vendor by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var receiptPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(expenseId) {
        if (loaded) return@LaunchedEffect
        if (expenseId != null && expenseId > 0) {
            repo.expenses.byId(expenseId)?.let { e ->
                day = e.dateEpochDay
                amountText = e.amountPaise.toAmountInput()
                categoryId = e.categoryId
                bookingId = e.bookingId
                vehicleId = e.vehicleId
                staffId = e.staffId
                paidByName = e.paidBy.name
                vendor = e.vendor
                notes = e.notes
                receiptPath = e.receiptPath
            }
        }
        loaded = true
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) {
            receiptPath = pendingPath
        } else {
            pendingPath?.let { File(it).delete() }
        }
        pendingPath = null
    }

    // Categories meant for a single job versus ones that sit on the month.
    val selectableCategories = categories.filter { category ->
        if (bookingId != null) category.scope != CostScope.STANDING else category.scope != CostScope.BOOKING
    }
    val selectedCategory: Category? = categories.firstOrNull { it.id == categoryId }

    fun save() {
        val amount = parseAmountToPaise(amountText)
        val category = categoryId
        when {
            category == null -> scope.launch { snackbar.showSnackbar("Pick a category") }
            amount == null || amount <= 0L -> scope.launch { snackbar.showSnackbar("Enter how much was spent") }
            else -> scope.launch {
                repo.expenses.save(
                    Expense(
                        id = expenseId?.takeIf { it > 0 } ?: 0L,
                        dateEpochDay = day,
                        amountPaise = amount,
                        categoryId = category,
                        bookingId = bookingId,
                        vehicleId = vehicleId,
                        staffId = staffId,
                        paidBy = PaidBy.valueOf(paidByName),
                        vendor = vendor.trim(),
                        notes = notes.trim(),
                        receiptPath = receiptPath,
                    )
                )
                onDone()
            }
        }
    }

    if (confirmDelete && expenseId != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this kharcha?") },
            text = { Text("It will be removed from the job and from the month's totals.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repo.expenses.byId(expenseId)?.let { existing ->
                            existing.receiptPath?.let { File(it).delete() }
                            repo.expenses.delete(existing)
                        }
                        confirmDelete = false
                        onDone()
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Keep") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (expenseId != null && expenseId > 0) "Edit kharcha" else "Add kharcha") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (expenseId != null && expenseId > 0) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(PaddingValues(16.dp)),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard(title = "What was spent") {
                AmountField("Amount", amountText, { amountText = it })
                Spacer(Modifier.height(10.dp))
                DateField("Date", day, { day = it })
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Category",
                    options = selectableCategories,
                    selected = selectedCategory,
                    labelOf = { "${it.name} · ${prettyGroup(it.costGroup)}" },
                    onSelect = { categoryId = it.id },
                    placeholder = "Labour, diesel, toll, cartons...",
                )
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Paid by",
                    options = PaidBy.entries.toList(),
                    selected = PaidBy.valueOf(paidByName),
                    labelOf = { prettyPaidBy(it) },
                    onSelect = { paidByName = it.name },
                )
            }

            SectionCard(title = "Attach to") {
                Text(
                    if (bookingId == null) {
                        "Not on any job, so this counts as a fixed cost for the month."
                    } else {
                        "Counted against this job's profit."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Job",
                    options = recentJobs,
                    selected = recentJobs.firstOrNull { it.id == bookingId },
                    labelOf = { "${it.bookingNo} · ${it.customerName} · ${formatDayShort(it.shiftDateEpochDay)}" },
                    onSelect = {
                        bookingId = it.id
                        categoryId = null
                    },
                    placeholder = "No job (fixed cost)",
                )
                if (bookingId != null) {
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = {
                        bookingId = null
                        categoryId = null
                    }) { Text("Remove job") }
                }
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Vehicle",
                    options = vehicles,
                    selected = vehicles.firstOrNull { it.id == vehicleId },
                    labelOf = { "${it.regNo} ${it.model}".trim() },
                    onSelect = { vehicleId = it.id },
                    placeholder = "Not set",
                )
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Staff",
                    options = staff,
                    selected = staff.firstOrNull { it.id == staffId },
                    labelOf = { it.name },
                    onSelect = { staffId = it.id },
                    placeholder = "Not set",
                )
            }

            SectionCard(title = "Bill") {
                val path = receiptPath
                if (path != null) {
                    ReceiptThumb(path)
                    Spacer(Modifier.height(8.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val file = repo.newReceiptFile()
                            pendingPath = file.absolutePath
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file,
                            )
                            takePicture.launch(uri)
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (path == null) "Photo" else "Retake")
                    }
                    if (path != null) {
                        OutlinedButton(
                            onClick = {
                                File(path).delete()
                                receiptPath = null
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("Remove") }
                    }
                }
            }

            SectionCard(title = "Extra") {
                PlainTextField("Shop / vendor", vendor, { vendor = it })
                Spacer(Modifier.height(10.dp))
                PlainTextField("Notes", notes, { notes = it }, singleLine = false)
            }

            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) {
                Text("Save kharcha")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
