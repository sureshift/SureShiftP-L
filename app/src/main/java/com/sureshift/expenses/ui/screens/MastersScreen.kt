package com.sureshift.expenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sureshift.expenses.data.Category
import com.sureshift.expenses.data.CommissionMode
import com.sureshift.expenses.data.CostGroup
import com.sureshift.expenses.data.CostScope
import com.sureshift.expenses.data.Ownership
import com.sureshift.expenses.data.Source
import com.sureshift.expenses.data.SourceKind
import com.sureshift.expenses.data.Staff
import com.sureshift.expenses.data.StaffRole
import com.sureshift.expenses.data.Vehicle
import com.sureshift.expenses.data.WageType
import com.sureshift.expenses.rememberRepository
import com.sureshift.expenses.ui.components.AmountField
import com.sureshift.expenses.ui.components.EmptyNote
import com.sureshift.expenses.ui.components.ListRow
import com.sureshift.expenses.ui.components.PickerField
import com.sureshift.expenses.ui.components.PlainTextField
import com.sureshift.expenses.ui.components.SectionCard
import com.sureshift.expenses.ui.theme.Pending
import com.sureshift.expenses.util.parseAmountToPaise
import com.sureshift.expenses.util.prettyCommissionMode
import com.sureshift.expenses.util.prettyGroup
import com.sureshift.expenses.util.prettyOwnership
import com.sureshift.expenses.util.prettyRole
import com.sureshift.expenses.util.prettyScope
import com.sureshift.expenses.util.prettySourceKind
import com.sureshift.expenses.util.prettyWageType
import com.sureshift.expenses.util.rupees
import com.sureshift.expenses.util.toAmountInput
import kotlinx.coroutines.launch

private val tabTitles = listOf("Sources", "Vehicles", "Staff", "Categories")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MastersScreen(onBack: () -> Unit) {
    val repo = rememberRepository()
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }

    val sources by remember { repo.masters.sources() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val vehicles by remember { repo.masters.vehicles() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val staff by remember { repo.masters.staff() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val categories by remember { repo.masters.categories() }.collectAsStateWithLifecycle(initialValue = emptyList())

    var editSource by remember { mutableStateOf<Source?>(null) }
    var editVehicle by remember { mutableStateOf<Vehicle?>(null) }
    var editStaff by remember { mutableStateOf<Staff?>(null) }
    var editCategory by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Masters") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                when (tab) {
                    0 -> editSource = Source(name = "")
                    1 -> editVehicle = Vehicle(regNo = "")
                    2 -> editStaff = Staff(name = "")
                    else -> editCategory = Category(name = "")
                }
            }) { Icon(Icons.Filled.Add, contentDescription = "Add") }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (tab) {
                    0 -> {
                        item {
                            Text(
                                "NoBroker and Porter are set to \"App shows what I get\" - enter the figure from the partner app and nothing is taken out again. Switch a platform to \"Takes a percentage\" only if you bill the full job value yourself.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(sources, key = { it.id }) { s ->
                            SectionCard {
                                ListRow(
                                    title = s.name,
                                    subtitle = prettySourceKind(s.kind) + " · " + prettyCommissionMode(s.commissionMode) +
                                        (if (s.commissionMode == CommissionMode.PERCENT_OF_VALUE) " · ${s.commissionPercent}%" else "") +
                                        (if (!s.active) " · hidden" else ""),
                                    trailing = if (s.commissionMode == CommissionMode.PERCENT_OF_VALUE && s.commissionPercent == 0.0) "set %" else "",
                                    trailingColor = Pending,
                                    onClick = { editSource = s },
                                )
                            }
                        }
                    }

                    1 -> {
                        if (vehicles.isEmpty()) item { EmptyNote("Add your vehicles to track cost per vehicle.") }
                        items(vehicles, key = { it.id }) { v ->
                            SectionCard {
                                ListRow(
                                    title = v.regNo,
                                    subtitle = listOfNotNull(
                                        v.model.takeIf { it.isNotBlank() },
                                        prettyOwnership(v.ownership),
                                        if (!v.active) "hidden" else null,
                                    ).joinToString(" · "),
                                    trailing = "",
                                    onClick = { editVehicle = v },
                                )
                            }
                        }
                    }

                    2 -> {
                        if (staff.isEmpty()) item { EmptyNote("Add drivers, labour and packers to tag wages to a person.") }
                        items(staff, key = { it.id }) { p ->
                            SectionCard {
                                ListRow(
                                    title = p.name,
                                    subtitle = listOfNotNull(
                                        prettyRole(p.role),
                                        prettyWageType(p.wageType),
                                        p.phone.takeIf { it.isNotBlank() },
                                        if (!p.active) "hidden" else null,
                                    ).joinToString(" · "),
                                    trailing = if (p.wagePaise > 0) p.wagePaise.rupees() else "",
                                    onClick = { editStaff = p },
                                )
                            }
                        }
                    }

                    else -> {
                        items(categories, key = { it.id }) { c ->
                            SectionCard {
                                ListRow(
                                    title = c.name,
                                    subtitle = "${prettyGroup(c.costGroup)} · ${prettyScope(c.scope)}" +
                                        (if (!c.active) " · hidden" else ""),
                                    trailing = "",
                                    onClick = { editCategory = c },
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    editSource?.let { current ->
        SourceDialog(
            source = current,
            onDismiss = { editSource = null },
            onSave = { updated ->
                scope.launch { repo.masters.save(updated) }
                editSource = null
            },
        )
    }

    editVehicle?.let { current ->
        VehicleDialog(
            vehicle = current,
            onDismiss = { editVehicle = null },
            onSave = { updated ->
                scope.launch { repo.masters.save(updated) }
                editVehicle = null
            },
        )
    }

    editStaff?.let { current ->
        StaffDialog(
            staff = current,
            onDismiss = { editStaff = null },
            onSave = { updated ->
                scope.launch { repo.masters.save(updated) }
                editStaff = null
            },
        )
    }

    editCategory?.let { current ->
        CategoryDialog(
            category = current,
            onDismiss = { editCategory = null },
            onSave = { updated ->
                scope.launch { repo.masters.save(updated) }
                editCategory = null
            },
        )
    }
}

@Composable
private fun DialogShell(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { content() }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun ActiveToggle(active: Boolean, onChange: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("Show in lists", style = MaterialTheme.typography.bodyMedium)
        Switch(checked = active, onCheckedChange = onChange)
    }
}

@Composable
private fun SourceDialog(source: Source, onDismiss: () -> Unit, onSave: (Source) -> Unit) {
    var name by remember { mutableStateOf(source.name) }
    var kind by remember { mutableStateOf(source.kind) }
    var mode by remember { mutableStateOf(source.commissionMode) }
    var percent by remember { mutableStateOf(if (source.commissionPercent == 0.0) "" else source.commissionPercent.toString()) }
    var active by remember { mutableStateOf(source.active) }

    DialogShell(
        title = if (source.id == 0L) "New source" else "Edit source",
        onDismiss = onDismiss,
        onSave = {
            if (name.isNotBlank()) {
                onSave(
                    source.copy(
                        name = name.trim(),
                        kind = kind,
                        commissionMode = if (kind == SourceKind.DIRECT) CommissionMode.NONE else mode,
                        commissionPercent = percent.toDoubleOrNull() ?: 0.0,
                        active = active,
                    )
                )
            }
        },
    ) {
        PlainTextField("Name", name, { name = it })
        PickerField(
            label = "Type",
            options = SourceKind.entries.toList(),
            selected = kind,
            labelOf = { prettySourceKind(it) },
            onSelect = { kind = it },
        )
        if (kind == SourceKind.PLATFORM) {
            PickerField(
                label = "How their cut works",
                options = listOf(CommissionMode.ALREADY_DEDUCTED, CommissionMode.PERCENT_OF_VALUE),
                selected = mode,
                labelOf = { prettyCommissionMode(it) },
                onSelect = { mode = it },
            )
            if (mode == CommissionMode.PERCENT_OF_VALUE) {
                PlainTextField("Commission %", percent, { percent = it }, keyboardType = KeyboardType.Decimal)
            }
        }
        ActiveToggle(active) { active = it }
    }
}

@Composable
private fun VehicleDialog(vehicle: Vehicle, onDismiss: () -> Unit, onSave: (Vehicle) -> Unit) {
    var regNo by remember { mutableStateOf(vehicle.regNo) }
    var model by remember { mutableStateOf(vehicle.model) }
    var ownership by remember { mutableStateOf(vehicle.ownership) }
    var active by remember { mutableStateOf(vehicle.active) }

    DialogShell(
        title = if (vehicle.id == 0L) "New vehicle" else "Edit vehicle",
        onDismiss = onDismiss,
        onSave = {
            if (regNo.isNotBlank()) {
                onSave(vehicle.copy(regNo = regNo.trim().uppercase(), model = model.trim(), ownership = ownership, active = active))
            }
        },
    ) {
        PlainTextField("Number plate", regNo, { regNo = it })
        PlainTextField("Model", model, { model = it })
        PickerField(
            label = "Ownership",
            options = Ownership.entries.toList(),
            selected = ownership,
            labelOf = { prettyOwnership(it) },
            onSelect = { ownership = it },
        )
        ActiveToggle(active) { active = it }
    }
}

@Composable
private fun StaffDialog(staff: Staff, onDismiss: () -> Unit, onSave: (Staff) -> Unit) {
    var name by remember { mutableStateOf(staff.name) }
    var phone by remember { mutableStateOf(staff.phone) }
    var role by remember { mutableStateOf(staff.role) }
    var wageType by remember { mutableStateOf(staff.wageType) }
    var wageText by remember { mutableStateOf(staff.wagePaise.toAmountInput()) }
    var active by remember { mutableStateOf(staff.active) }

    DialogShell(
        title = if (staff.id == 0L) "New person" else "Edit person",
        onDismiss = onDismiss,
        onSave = {
            if (name.isNotBlank()) {
                onSave(
                    staff.copy(
                        name = name.trim(),
                        phone = phone.trim(),
                        role = role,
                        wageType = wageType,
                        wagePaise = parseAmountToPaise(wageText) ?: 0L,
                        active = active,
                    )
                )
            }
        },
    ) {
        PlainTextField("Name", name, { name = it })
        PlainTextField("Phone", phone, { phone = it }, keyboardType = KeyboardType.Phone)
        PickerField(
            label = "Role",
            options = StaffRole.entries.toList(),
            selected = role,
            labelOf = { prettyRole(it) },
            onSelect = { role = it },
        )
        PickerField(
            label = "Paid how",
            options = WageType.entries.toList(),
            selected = wageType,
            labelOf = { prettyWageType(it) },
            onSelect = { wageType = it },
        )
        AmountField("Rate", wageText, { wageText = it })
        ActiveToggle(active) { active = it }
    }
}

@Composable
private fun CategoryDialog(category: Category, onDismiss: () -> Unit, onSave: (Category) -> Unit) {
    var name by remember { mutableStateOf(category.name) }
    var group by remember { mutableStateOf(category.costGroup) }
    var scopeValue by remember { mutableStateOf(category.scope) }
    var active by remember { mutableStateOf(category.active) }

    DialogShell(
        title = if (category.id == 0L) "New category" else "Edit category",
        onDismiss = onDismiss,
        onSave = {
            if (name.isNotBlank()) {
                onSave(category.copy(name = name.trim(), costGroup = group, scope = scopeValue, active = active))
            }
        },
    ) {
        PlainTextField("Name", name, { name = it })
        PickerField(
            label = "Group",
            options = CostGroup.entries.toList(),
            selected = group,
            labelOf = { prettyGroup(it) },
            onSelect = { group = it },
        )
        PickerField(
            label = "Counts as",
            options = CostScope.entries.toList(),
            selected = scopeValue,
            labelOf = { prettyScope(it) },
            onSelect = { scopeValue = it },
        )
        ActiveToggle(active) { active = it }
    }
}
