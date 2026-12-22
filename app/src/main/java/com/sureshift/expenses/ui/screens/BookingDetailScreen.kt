package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.SourceKind
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.EmptyNote
import com.sureshift.expenses.ui.components.ListRow
import com.sureshift.expenses.ui.components.MoneyLine
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.ui.components.ThinDivider
import com.sureshift.expenses.ui.theme.Pending
import com.sureshift.expenses.ui.theme.amountColor
import com.sureshift.expenses.util.formatDay
import com.sureshift.expenses.util.formatDayShort
import com.sureshift.expenses.util.formatPercent
import com.sureshift.expenses.util.rupees

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenExpense: (Long) -> Unit,
) {
    val repo = rememberRepository()

    val pnl by remember(bookingId) { repo.bookings.pnlFor(bookingId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val booking by remember(bookingId) { repo.bookings.byIdFlow(bookingId) }
        .collectAsStateWithLifecycle(initialValue = null)
    val expenses by remember(bookingId) { repo.expenses.rowsForBooking(bookingId) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pnl?.bookingNo ?: "Job") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit job")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add kharcha") },
            )
        },
    ) { padding ->
        val job = pnl
        if (job == null) {
            EmptyNote("Loading job...", Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionCard(title = "Profit on this job") {
                    MoneyLine(
                        if (job.commissionPaise == 0L && job.sourceKind == SourceKind.PLATFORM) {
                            "Amount from ${job.sourceName}"
                        } else {
                            "Job value"
                        },
                        job.amountPaise.rupees(),
                    )
                    if (job.commissionPaise > 0L) {
                        MoneyLine("${job.sourceName} commission", "- " + job.commissionPaise.rupees())
                    }
                    MoneyLine("Costs on this job", "- " + job.directCostPaise.rupees())
                    ThinDivider()
                    MoneyLine(
                        "Margin",
                        job.marginPaise.rupees(),
                        bold = true,
                        valueColor = amountColor(job.marginPaise),
                    )
                    Text(
                        formatPercent(job.marginPercent) + " of job value",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionCard(title = "Payment") {
                    MoneyLine("Received", job.receivedPaise.rupees())
                    MoneyLine(
                        "Still to come",
                        job.receivablePaise.rupees(),
                        valueColor = if (job.receivablePaise > 0) Pending else MaterialTheme.colorScheme.onSurface,
                    )
                    if (job.sourceKind == SourceKind.PLATFORM) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (job.payoutReceived) "Platform payout settled" else "Platform payout not settled yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (job.payoutReceived) MaterialTheme.colorScheme.onSurfaceVariant else Pending,
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Details") {
                    val b = booking
                    MoneyLine("Customer", job.customerName)
                    MoneyLine("Shifting date", formatDay(job.shiftDateEpochDay))
                    MoneyLine("Came from", job.sourceName)
                    MoneyLine("Status", job.status.name.lowercase().replaceFirstChar { it.uppercase() })
                    if (b != null) {
                        if (b.customerPhone.isNotBlank()) MoneyLine("Phone", b.customerPhone)
                        if (b.fromAddress.isNotBlank()) MoneyLine("From", b.fromAddress)
                        if (b.toAddress.isNotBlank()) MoneyLine("To", b.toAddress)
                        if (b.notes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                b.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Kharcha on this job (${expenses.size})",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (expenses.isEmpty()) {
                item { EmptyNote("No costs added yet. Tap Add kharcha for labour, fuel, toll or packing material.") }
            } else {
                items(expenses, key = { it.id }) { row ->
                    SectionCard {
                        ListRow(
                            title = row.categoryName,
                            subtitle = buildString {
                                append(formatDayShort(row.dateEpochDay))
                                append(" · ")
                                append(row.paidBy.name.lowercase())
                                if (row.vendor.isNotBlank()) append(" · ${row.vendor}")
                                if (row.staffName != null) append(" · ${row.staffName}")
                            },
                            trailing = row.amountPaise.rupees(),
                            onClick = { onOpenExpense(row.id) },
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}
