package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.Booking
import com.sureshift.expenses.data.BookingStatus
import com.sureshift.expenses.data.CommissionMode
import com.sureshift.expenses.data.Source
import com.sureshift.expenses.data.SourceKind
import com.sureshift.expenses.data.StaffRole
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.AmountField
import com.sureshift.expenses.ui.components.DateField
import com.sureshift.expenses.ui.components.FieldLabel
import com.sureshift.expenses.ui.components.PickerField
import com.sureshift.expenses.ui.components.PlainTextField
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.util.parseAmountToPaise
import com.sureshift.expenses.util.rupees
import com.sureshift.expenses.util.toAmountInput
import com.sureshift.expenses.util.today
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFormScreen(
    bookingId: Long?,
    onDone: () -> Unit,
) {
    val repo = rememberRepository()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val sources by remember { repo.masters.activeSources() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val vehicles by remember { repo.masters.activeVehicles() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val staff by remember { repo.masters.activeStaff() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val drivers = staff.filter { it.role == StaffRole.DRIVER }

    var bookingNo by rememberSaveable { mutableStateOf("") }
    var customerName by rememberSaveable { mutableStateOf("") }
    var customerPhone by rememberSaveable { mutableStateOf("") }
    var fromAddress by rememberSaveable { mutableStateOf("") }
    var toAddress by rememberSaveable { mutableStateOf("") }
    var shiftDay by rememberSaveable { mutableStateOf(today().toEpochDay()) }
    var sourceId by rememberSaveable { mutableStateOf<Long?>(null) }
    var vehicleId by rememberSaveable { mutableStateOf<Long?>(null) }
    var driverId by rememberSaveable { mutableStateOf<Long?>(null) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var commissionText by rememberSaveable { mutableStateOf("") }
    var receivedText by rememberSaveable { mutableStateOf("") }
    var payoutReceived by rememberSaveable { mutableStateOf(false) }
    var statusName by rememberSaveable { mutableStateOf(BookingStatus.CONFIRMED.name) }
    var notes by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(false) }

    // Pull in the saved job, or mint a booking number for a new one.
    LaunchedEffect(bookingId) {
        if (loaded) return@LaunchedEffect
        if (bookingId != null && bookingId > 0) {
            repo.bookings.byId(bookingId)?.let { b ->
                bookingNo = b.bookingNo
                customerName = b.customerName
                customerPhone = b.customerPhone
                fromAddress = b.fromAddress
                toAddress = b.toAddress
                shiftDay = b.shiftDateEpochDay
                sourceId = b.sourceId
                vehicleId = b.vehicleId
                driverId = b.driverId
                amountText = b.amountPaise.toAmountInput()
                commissionText = b.commissionOverridePaise?.toAmountInput().orEmpty()
                receivedText = b.receivedPaise.toAmountInput()
                payoutReceived = b.payoutReceived
                statusName = b.status.name
                notes = b.notes
            }
        } else {
            bookingNo = repo.nextBookingNo(today())
        }
        loaded = true
    }

    val selectedSource: Source? = sources.firstOrNull { it.id == sourceId }
    val amountPaise = parseAmountToPaise(amountText) ?: 0L
    val mode = selectedSource?.commissionMode ?: CommissionMode.NONE
    val autoCommission = if (mode == CommissionMode.PERCENT_OF_VALUE) {
        (amountPaise * (selectedSource?.commissionPercent ?: 0.0) / 100.0).roundToLong()
    } else {
        0L
    }
    val overrideCommission = commissionText.takeIf { it.isNotBlank() }?.let { parseAmountToPaise(it) }
    val commissionPaise = when (mode) {
        CommissionMode.ALREADY_DEDUCTED -> 0L
        else -> overrideCommission ?: autoCommission
    }
    val takesPercentage = mode == CommissionMode.PERCENT_OF_VALUE
    val isPlatform = selectedSource?.kind == SourceKind.PLATFORM

    fun save() {
        val amount = parseAmountToPaise(amountText)
        val received = parseAmountToPaise(receivedText)
        val source = sourceId
        when {
            customerName.isBlank() -> scope.launch { snackbar.showSnackbar("Customer name is needed") }
            source == null -> scope.launch { snackbar.showSnackbar("Pick where this job came from") }
            amount == null -> scope.launch { snackbar.showSnackbar("Job value is not a valid amount") }
            received == null -> scope.launch { snackbar.showSnackbar("Received amount is not valid") }
            else -> scope.launch {
                repo.bookings.save(
                    Booking(
                        id = bookingId?.takeIf { it > 0 } ?: 0L,
                        bookingNo = bookingNo.ifBlank { repo.nextBookingNo(today()) },
                        customerName = customerName.trim(),
                        customerPhone = customerPhone.trim(),
                        fromAddress = fromAddress.trim(),
                        toAddress = toAddress.trim(),
                        shiftDateEpochDay = shiftDay,
                        sourceId = source,
                        vehicleId = vehicleId,
                        driverId = driverId,
                        amountPaise = amount,
                        commissionOverridePaise = if (takesPercentage) overrideCommission else null,
                        receivedPaise = received,
                        payoutReceived = payoutReceived,
                        status = BookingStatus.valueOf(statusName),
                        notes = notes.trim(),
                    )
                )
                onDone()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (bookingId != null && bookingId > 0) "Edit job" else "New job") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            SectionCard(title = "Customer") {
                PlainTextField("Customer name", customerName, { customerName = it })
                Spacer(Modifier.height(10.dp))
                PlainTextField("Phone", customerPhone, { customerPhone = it }, keyboardType = KeyboardType.Phone)
                Spacer(Modifier.height(10.dp))
                PlainTextField("Shifting from", fromAddress, { fromAddress = it })
                Spacer(Modifier.height(10.dp))
                PlainTextField("Shifting to", toAddress, { toAddress = it })
            }

            SectionCard(title = "Job") {
                Text(
                    "Booking no. $bookingNo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                DateField("Shifting date", shiftDay, { shiftDay = it })
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Came from",
                    options = sources,
                    selected = selectedSource,
                    labelOf = { s ->
                        if (s.commissionMode == CommissionMode.PERCENT_OF_VALUE) {
                            "${s.name} (${s.commissionPercent}% commission)"
                        } else {
                            s.name
                        }
                    },
                    onSelect = { sourceId = it.id },
                    placeholder = "Direct, NoBroker, Porter...",
                )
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
                    label = "Driver",
                    options = drivers,
                    selected = drivers.firstOrNull { it.id == driverId },
                    labelOf = { it.name },
                    onSelect = { driverId = it.id },
                    placeholder = "Not set",
                )
                Spacer(Modifier.height(10.dp))
                PickerField(
                    label = "Status",
                    options = BookingStatus.entries.toList(),
                    selected = BookingStatus.valueOf(statusName),
                    labelOf = { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } },
                    onSelect = { statusName = it.name },
                )
            }

            SectionCard(title = "Money") {
                AmountField(
                    label = if (mode == CommissionMode.ALREADY_DEDUCTED) "Amount the partner app shows" else "Job value",
                    value = amountText,
                    onValueChange = { amountText = it },
                )
                if (mode == CommissionMode.ALREADY_DEDUCTED) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Their cut is already out of this, so nothing more is deducted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (takesPercentage) {
                    AmountField(
                        label = "Commission (leave blank for ${autoCommission.rupees()})",
                        value = commissionText,
                        onValueChange = { commissionText = it },
                    )
                    Spacer(Modifier.height(10.dp))
                }
                AmountField("Received so far", receivedText, { receivedText = it })
                if (isPlatform) {
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            FieldLabel("Platform payout settled")
                        }
                        Switch(checked = payoutReceived, onCheckedChange = { payoutReceived = it })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Before costs, this job brings you ${(amountPaise - commissionPaise).rupees()}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard(title = "Notes") {
                PlainTextField("Anything to remember", notes, { notes = it }, singleLine = false)
            }

            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth()) {
                Text("Save job")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
