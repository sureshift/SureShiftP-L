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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.MonthSummary
import com.sureshift.expenses.data.SourceKind
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.MoneyLine
import com.sureshift.expenses.ui.components.MonthSwitcher
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.ui.components.ThinDivider
import com.sureshift.expenses.ui.theme.amountColor
import com.sureshift.expenses.util.MonthKey
import com.sureshift.expenses.util.formatPercent
import com.sureshift.expenses.util.prettyGroup
import com.sureshift.expenses.util.prettyRole
import com.sureshift.expenses.util.rupees

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(bottomBar: @Composable () -> Unit) {
    val repo = rememberRepository()
    var month by remember { mutableStateOf(MonthKey.current()) }

    val summary by remember(month) { repo.reports.monthSummary(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = MonthSummary(0, 0, 0, 0, 0))
    val bySource by remember(month) { repo.reports.bySource(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val byVehicle by remember(month) { repo.reports.byVehicle(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val byGroup by remember(month) { repo.reports.byGroup(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val wages by remember(month) { repo.reports.wagesByStaff(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Reports") }) },
        bottomBar = bottomBar,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(month = month, onChange = { month = it }) }

            item {
                SectionCard(title = "Profit & loss · ${month.label}") {
                    MoneyLine("Job value received", summary.revenuePaise.rupees())
                    if (summary.commissionPaise > 0L) {
                        MoneyLine("Platform commission", "- " + summary.commissionPaise.rupees())
                    }
                    MoneyLine("Costs on jobs", "- " + summary.jobCostPaise.rupees())
                    ThinDivider()
                    MoneyLine(
                        "Gross margin",
                        summary.grossMarginPaise.rupees(),
                        bold = true,
                        valueColor = amountColor(summary.grossMarginPaise),
                    )
                    Text(
                        formatPercent(summary.grossMarginPercent) + " of what came in",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    MoneyLine("Fixed costs (salary, EMI, permit, rent)", "- " + summary.standingCostPaise.rupees())
                    ThinDivider()
                    MoneyLine(
                        "Net profit",
                        summary.netProfitPaise.rupees(),
                        bold = true,
                        valueColor = amountColor(summary.netProfitPaise),
                    )
                    Text(
                        "${summary.jobs} jobs completed · " + formatPercent(summary.netProfitPercent) + " net margin",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionCard(title = "Direct vs platform") {
                    if (bySource.isEmpty()) {
                        Text(
                            "No completed jobs this month.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        bySource.forEach { s ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        s.sourceName + if (s.sourceKind == SourceKind.PLATFORM) "  (platform)" else "",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        buildString {
                                            append("${s.jobs} jobs · avg ${s.avgJobValuePaise.rupees()}")
                                            if (s.commissionPaise > 0L) append(" · commission ${s.commissionPaise.rupees()}")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        s.marginPaise.rupees(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = amountColor(s.marginPaise),
                                    )
                                    Text(
                                        formatPercent(s.marginPercent),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            ThinDivider()
                        }
                        Text(
                            "Margin is what came in, less any commission still to be deducted, less the costs booked on those jobs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Where the money went") {
                    if (byGroup.isEmpty()) {
                        Text(
                            "No kharcha recorded this month.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        byGroup.forEach { g -> MoneyLine(prettyGroup(g.costGroup), g.totalPaise.rupees()) }
                        ThinDivider()
                        MoneyLine("Total", byGroup.sumOf { it.totalPaise }.rupees(), bold = true)
                    }
                }
            }

            item {
                SectionCard(title = "Per vehicle") {
                    val active = byVehicle.filter { it.revenuePaise > 0 || it.totalCostPaise > 0 }
                    if (active.isEmpty()) {
                        Text(
                            "Nothing booked against a vehicle this month.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        active.forEach { v ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(v.regNo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${v.jobs} jobs · earned ${v.revenuePaise.rupees()} · cost ${v.totalCostPaise.rupees()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    v.contributionPaise.rupees(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = amountColor(v.contributionPaise),
                                )
                            }
                            ThinDivider()
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Paid to staff") {
                    if (wages.isEmpty()) {
                        Text(
                            "No wages tagged to a person this month.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        wages.forEach { w ->
                            MoneyLine("${w.staffName} · ${prettyRole(w.role)}", w.totalPaise.rupees())
                        }
                        ThinDivider()
                        MoneyLine("Total", wages.sumOf { it.totalPaise }.rupees(), bold = true)
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
