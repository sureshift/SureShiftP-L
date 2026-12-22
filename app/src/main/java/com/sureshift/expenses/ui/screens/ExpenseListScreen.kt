package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.ExpenseRow
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.EmptyNote
import com.sureshift.expenses.ui.components.ListRow
import com.sureshift.expenses.ui.components.MoneyLine
import com.sureshift.expenses.ui.components.MonthSwitcher
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.ui.components.ThinDivider
import com.sureshift.expenses.util.MonthKey
import com.sureshift.expenses.util.formatDayShort
import com.sureshift.expenses.util.prettyGroup
import com.sureshift.expenses.util.rupees

private enum class CostFilter(val label: String) {
    ALL("All"),
    JOB("On a job"),
    FIXED("Fixed / monthly"),
}

private fun ExpenseRow.matches(filter: CostFilter): Boolean = when (filter) {
    CostFilter.ALL -> true
    CostFilter.JOB -> bookingId != null
    CostFilter.FIXED -> bookingId == null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListScreen(
    bottomBar: @Composable () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
) {
    val repo = rememberRepository()
    var month by remember { mutableStateOf(MonthKey.current()) }
    var filter by remember { mutableStateOf(CostFilter.ALL) }

    val rows by remember(month) { repo.expenses.rowsBetween(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val groups by remember(month) { repo.reports.byGroup(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val shown = rows.filter { it.matches(filter) }
    val total = shown.sumOf { it.amountPaise }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Kharcha") }) },
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Add expense")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { MonthSwitcher(month = month, onChange = { month = it }) }

            item {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CostFilter.entries.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text(option.label) },
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Spent in ${month.label}") {
                    if (groups.isEmpty()) {
                        Text(
                            "Nothing recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        groups.forEach { g ->
                            MoneyLine(prettyGroup(g.costGroup), g.totalPaise.rupees())
                        }
                        ThinDivider()
                        MoneyLine("Total", groups.sumOf { it.totalPaise }.rupees(), bold = true)
                    }
                }
            }

            if (filter != CostFilter.ALL) {
                item {
                    Text(
                        "${shown.size} entries · ${total.rupees()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (shown.isEmpty()) {
                item { EmptyNote("No kharcha here for ${month.label}.") }
            } else {
                items(shown, key = { it.id }) { row ->
                    SectionCard {
                        ListRow(
                            title = row.categoryName,
                            subtitle = buildString {
                                append(formatDayShort(row.dateEpochDay))
                                append(" · ")
                                append(row.bookingNo ?: "fixed cost")
                                if (row.vehicleRegNo != null) append(" · ${row.vehicleRegNo}")
                                if (row.staffName != null) append(" · ${row.staffName}")
                                if (row.vendor.isNotBlank()) append(" · ${row.vendor}")
                            },
                            trailing = row.amountPaise.rupees(),
                            trailingSub = if (row.receiptPath != null) "bill" else null,
                            onClick = { onOpen(row.id) },
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}
