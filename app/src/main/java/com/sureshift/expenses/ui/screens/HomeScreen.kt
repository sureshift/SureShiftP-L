package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.MonthSummary
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.EmptyNote
import com.sureshift.expenses.ui.components.ListRow
import com.sureshift.expenses.ui.components.MoneyLine
import com.sureshift.expenses.ui.components.MonthSwitcher
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.ui.components.StatTile
import com.sureshift.expenses.ui.components.ThinDivider
import com.sureshift.expenses.ui.theme.Pending
import com.sureshift.expenses.ui.theme.amountColor
import com.sureshift.expenses.util.MonthKey
import com.sureshift.expenses.util.formatDayShort
import com.sureshift.expenses.util.formatPercent
import com.sureshift.expenses.util.rupees
import com.sureshift.expenses.util.rupeesShort

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    bottomBar: @Composable () -> Unit,
    onAddBooking: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenBooking: (Long) -> Unit,
    onSeeJobs: () -> Unit,
    onSeeReports: () -> Unit,
) {
    val repo = rememberRepository()
    var month by remember { mutableStateOf(MonthKey.current()) }

    val summary by remember(month) { repo.reports.monthSummary(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = MonthSummary(0, 0, 0, 0, 0))

    val recent by remember(month) { repo.bookings.pnlBetween(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val outstanding by remember { repo.bookings.outstanding() }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val pendingTotal = outstanding.sumOf { it.receivablePaise }
    val totalSpend = summary.jobCostPaise + summary.standingCostPaise

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sure Shift Kharcha") }) },
        bottomBar = bottomBar,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(month = month, onChange = { month = it }) }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(
                        label = "Revenue",
                        value = summary.revenuePaise.rupeesShort(),
                        hint = "${summary.jobs} jobs done",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        label = "Net profit",
                        value = summary.netProfitPaise.rupeesShort(),
                        hint = formatPercent(summary.netProfitPercent) + " of revenue",
                        valueColor = amountColor(summary.netProfitPaise),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(
                        label = "Spent",
                        value = totalSpend.rupeesShort(),
                        hint = "jobs + fixed",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        label = "Still to come",
                        value = pendingTotal.rupeesShort(),
                        hint = "${outstanding.size} jobs unpaid",
                        valueColor = if (pendingTotal > 0) Pending else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onAddExpense, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Kharcha")
                    }
                    OutlinedButton(onClick = onAddBooking, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PostAdd, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("New job")
                    }
                }
            }

            item {
                SectionCard(title = "This month at a glance") {
                    MoneyLine("Job value received", summary.revenuePaise.rupees())
                    if (summary.commissionPaise > 0L) {
                        MoneyLine("Less platform commission", "- " + summary.commissionPaise.rupees())
                    }
                    MoneyLine("Less job costs", "- " + summary.jobCostPaise.rupees())
                    ThinDivider()
                    MoneyLine(
                        "Gross margin",
                        summary.grossMarginPaise.rupees(),
                        bold = true,
                        valueColor = amountColor(summary.grossMarginPaise),
                    )
                    MoneyLine("Less fixed costs", "- " + summary.standingCostPaise.rupees())
                    ThinDivider()
                    MoneyLine(
                        "Net profit",
                        summary.netProfitPaise.rupees(),
                        bold = true,
                        valueColor = amountColor(summary.netProfitPaise),
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onSeeReports) { Text("Open full reports") }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Recent jobs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = onSeeJobs) { Text("See all") }
                }
            }

            if (recent.isEmpty()) {
                item { EmptyNote("No jobs in ${month.label} yet. Add one to start tracking profit per booking.") }
            } else {
                items(recent.take(6), key = { it.bookingId }) { job ->
                    SectionCard {
                        ListRow(
                            title = "${job.customerName}  ·  ${job.sourceName}",
                            subtitle = "${job.bookingNo} · ${formatDayShort(job.shiftDateEpochDay)} · value ${job.amountPaise.rupees()}",
                            trailing = job.marginPaise.rupees(),
                            trailingColor = amountColor(job.marginPaise),
                            trailingSub = formatPercent(job.marginPercent),
                            onClick = { onOpenBooking(job.bookingId) },
                        )
                    }
                }
            }
        }
    }
}
