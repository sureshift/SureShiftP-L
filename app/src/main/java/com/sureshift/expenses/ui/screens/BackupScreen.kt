package com.sureshift.expenses.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.MonthSwitcher
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.util.MonthKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(onBack: () -> Unit) {
    val repo = rememberRepository()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var month by remember { mutableStateOf(MonthKey.current()) }
    var pendingFile by remember { mutableStateOf<File?>(null) }

    val saveToPhone = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val source = pendingFile
        pendingFile = null
        if (uri != null && source != null) {
            scope.launch {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        source.inputStream().use { input -> input.copyTo(out) }
                    }
                }
                snackbar.showSnackbar("Saved to your phone")
            }
        }
    }

    fun share(files: List<File>, mime: String) {
        val uris = ArrayList(
            files.map { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it) }
        )
        val intent = Intent(if (uris.size > 1) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND).apply {
            type = mime
            if (uris.size > 1) {
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            } else {
                putExtra(Intent.EXTRA_STREAM, uris.first())
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Send backup"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Backup & export") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
            SectionCard(title = "Month to export") {
                MonthSwitcher(month = month, onChange = { month = it })
                Spacer(Modifier.height(12.dp))
                Text(
                    "Two CSV files: one for jobs with their margin worked out, one for every kharcha entry. Opens in Excel or Google Sheets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val files = withContext(Dispatchers.IO) {
                                listOf(repo.exportBookingsCsv(month), repo.exportExpensesCsv(month))
                            }
                            share(files, "text/csv")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Export ${month.label} as CSV") }
            }

            SectionCard(title = "Full backup") {
                Text(
                    "A copy of the whole database, every month and every bill reference included. Keep it on Drive or your laptop. " +
                        "To restore later, put this file back with the same app version.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            val file = withContext(Dispatchers.IO) { repo.exportDatabaseCopy() }
                            pendingFile = file
                            saveToPhone.launch(file.name)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Save backup to phone") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val file = withContext(Dispatchers.IO) { repo.exportDatabaseCopy() }
                            share(listOf(file), "application/octet-stream")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Send backup somewhere") }
            }

            SectionCard(title = "Keep in mind") {
                Text(
                    "The data sits in this app's private storage. Uninstalling the app deletes it. Take a backup before changing phones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
