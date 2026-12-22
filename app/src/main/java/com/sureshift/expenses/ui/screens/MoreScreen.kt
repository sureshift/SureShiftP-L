package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sureshift.expenses.ui.components.ListRow
import com.sureshift.expenses.ui.components.SectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    bottomBar: @Composable () -> Unit,
    onMasters: () -> Unit,
    onBackup: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("More") }) },
        bottomBar = bottomBar,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(PaddingValues(16.dp)),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard {
                ListRow(
                    title = "Masters",
                    subtitle = "Sources and their commission, vehicles, staff, expense categories",
                    trailing = "",
                    onClick = onMasters,
                )
            }
            SectionCard {
                ListRow(
                    title = "Backup & export",
                    subtitle = "CSV of jobs and kharcha, and a copy of the whole database",
                    trailing = "",
                    onClick = onBackup,
                )
            }
            SectionCard(title = "About") {
                Text(
                    "Everything lives on this phone only. Nothing is uploaded anywhere, and the app has no internet permission at all. " +
                        "That also means a lost phone means lost data, so take a backup every month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
