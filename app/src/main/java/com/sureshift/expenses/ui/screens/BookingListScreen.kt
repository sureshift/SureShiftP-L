package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.BookingPnl
import com.sureshift.expenses.data.BookingStatus
import com.sureshift.expenses.data.SourceKind
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.EmptyNote
import com.sureshift.expenses.ui.components.ListRow
import com.sureshift.expenses.ui.components.MonthSwitcher
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.ui.theme.Pending
import com.sureshift.expenses.ui.theme.amountColor
import com.sureshift.expenses.util.MonthKey
import com.sureshift.expenses.util.formatDayShort
import com.sureshift.expenses.util.formatPercent
import com.sureshift.expenses.util.rupees

private enum class JobFilter(val label: String) {
    ALL("All"),
    DIRECT("Direct"),
    PLATFORM("Platform"),
    UNPAID("Money pending"),
    OPEN("Not completed"),
}

private fun BookingPnl.matches(filter: JobFilter): Boolean = when (filter) {
    JobFilter.ALL -> true
    JobFilter.DIRECT -> sourceKind == SourceKind.DIRECT
    JobFilter.PLATFORM -> sourceKind == SourceKind.PLATFORM
    JobFilter.UNPAID -> receivablePaise > 0 && status != BookingStatus.CANCELLED
    JobFilter.OPEN -> status == BookingStatus.ENQUIRY || status == BookingStatus.CONFIRMED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingListScreen(
    bottomBar: @Composable () -> Unit,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
) {
    val repo = rememberRepository()
    var month by remember { mutableStateOf(MonthKey.current()) }
    var filter by remember { mutableStateOf(JobFilter.ALL) }

    val jobs by remember(month) { repo.bookings.pnlBetween(month.firstDay, month.lastDay) }
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val shown = jobs.filter { it.matches(filter) }
    val totalValue = shown.sumOf { it.amountPaise }
    val totalMargin = shown.filter { it.status != BookingStatus.CANCELLED }.sumOf { it.marginPaise }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Jobs") }) },
        bottomBar = bottomBar,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "New job")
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
                    JobFilter.entries.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text(option.label) },
                        )
                    }
                }
            }

            item {
                SectionCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(
                                "${shown.size} jobs",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "Value ${totalValue.rupees()}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            Text(
                                "Margin",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                totalMargin.rupees(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = amountColor(totalMargin),
                            )
                        }
                    }
                }
            }

            if (shown.isEmpty()) {
                item { EmptyNote("Nothing here for ${month.label}.") }
            } else {
                items(shown, key = { it.bookingId }) { job ->
                    SectionCard {
                        ListRow(
                            title = "${job.customerName}  ·  ${job.sourceName}",
                            subtitle = buildString {
                                append(job.bookingNo)
                                append(" · ")
                                append(formatDayShort(job.shiftDateEpochDay))
                                append(" · ")
                                append(job.status.name.lowercase().replaceFirstChar { it.uppercase() })
                                if (job.receivablePaise > 0 && job.status != BookingStatus.CANCELLED) {
                                    append(" · ")
                                    append(job.receivablePaise.rupees())
                                    append(" pending")
                                }
                            },
                            trailing = job.marginPaise.rupees(),
                            trailingColor = if (job.status == BookingStatus.CANCELLED) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                amountColor(job.marginPaise)
                            },
                            trailingSub = formatPercent(job.marginPercent),
                            onClick = { onOpen(job.bookingId) },
                        )
                        if (job.receivablePaise > 0 && job.sourceKind == SourceKind.PLATFORM && !job.payoutReceived) {
                            Text(
                                "Platform payout not settled",
                                style = MaterialTheme.typography.labelSmall,
                                color = Pending,
                                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
