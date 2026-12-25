package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.ui.theme.CardioTheme
import com.cardioward.local.ui.theme.ConfirmDialog
import com.cardioward.local.ui.theme.EmptyState
import com.cardioward.local.ui.theme.PatientCard
import com.cardioward.local.ui.theme.PrototypeHeaderBar
import com.cardioward.local.ui.theme.SearchBar
import com.cardioward.local.ui.theme.SectionHeader
import com.cardioward.local.ui.theme.WardAcuity
import com.cardioward.local.ui.theme.derivePatientAcuity
import com.cardioward.local.ui.viewmodel.WardOverviewUiState

val DangerRed = Color(0xFFDC2626)

private enum class PatientsFilterMode(val label: String) {
    ALL("Tous"),
    INSTABLE("Instable"),
    A_SURVEILLER("À surveiller"),
    STABLE("Stable"),
    TODAY("À revoir aujourd'hui"),
    DISCHARGED("Sortis")
}

@Composable
fun WardOverviewScreen(
    uiState: WardOverviewUiState,
    onSearchQueryChanged: (String) -> Unit,
    onStatusFilterSelected: (PatientWardStatus?) -> Unit,
    onDiagnosisFilterSelected: (PrimaryCardiologyDiagnosis?) -> Unit,
    onPhysicianFilterSelected: (String?) -> Unit,
    onShowDischargedToggled: (Boolean) -> Unit,
    onSelectPatient: (String) -> Unit,
    onAddNewPatient: () -> Unit,
    onEditPatient: (PatientEntity) -> Unit,
    onDeletePatient: (PatientEntity) -> Unit,
    onSetDischarged: (PatientEntity, Boolean) -> Unit,
    onOpenProtocols: (ClinicalProtocolSection) -> Unit,
    onOpenGeminiExtractor: () -> Unit = {},
    onOpenGeneralRoundNotes: () -> Unit = {},
    onOpenAmbulatory: () -> Unit = {},
    onTransferToAmbulatory: (PatientEntity) -> Unit = {},
    onDismissExportBanner: () -> Unit,
    onSelectPatientTab: (String, Int) -> Unit = { id, _ -> onSelectPatient(id) },
    onExportPdf: (PatientCompleteChart) -> Unit = {}
) {
    // 0 = Service, 1 = Patients, 2 = Examens, 3 = Sorties
    var selectedBottomTab by rememberSaveable { mutableIntStateOf(0) }
    var patientPendingDelete by remember { mutableStateOf<PatientEntity?>(null) }
    var patientPendingDischarge by remember { mutableStateOf<PatientEntity?>(null) }
    var toolsMenuOpen by remember { mutableStateOf(false) }
    var patientsFilter by remember { mutableStateOf(PatientsFilterMode.ALL) }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors
    val isDark = CardioTheme.controller.isDarkTheme

    val allInpatients = remember(uiState.allInpatientCharts, uiState.filteredCharts) {
        if (uiState.allInpatientCharts.isNotEmpty()) uiState.allInpatientCharts else uiState.filteredCharts
    }
    val activeInpatients = remember(allInpatients) { allInpatients.filter { !it.patient.isDischarged } }

    val instableCount = remember(activeInpatients) {
        activeInpatients.count { derivePatientAcuity(it) == WardAcuity.INSTABLE }
    }
    val surveillerCount = remember(activeInpatients) {
        activeInpatients.count { derivePatientAcuity(it) == WardAcuity.A_SURVEILLER }
    }
    val sortiesCount = remember(activeInpatients) {
        activeInpatients.count { it.patient.status == PatientWardStatus.PLANNED_DISCHARGE }
    }
    val examensCount = remember(activeInpatients) {
        countPendingExamItems(activeInpatients)
    }

    // Confirmation dialogs (Annuler is default safe action)
    patientPendingDelete?.let { p ->
        ConfirmDialog(
            title = "Supprimer ${p.nameOrInitials} ?",
            message = "Le dossier de ${p.nameOrInitials} (${p.roomNumber} · ${p.bedNumber}) ainsi que tous ses bilans biologiques, échographies, observations et traitements seront définitivement supprimés.",
            confirmLabel = "Supprimer",
            onConfirm = {
                onDeletePatient(p)
                patientPendingDelete = null
            },
            onDismiss = { patientPendingDelete = null },
            isDestructive = true
        )
    }

    patientPendingDischarge?.let { p ->
        ConfirmDialog(
            title = if (p.isDischarged) "Réadmettre ${p.nameOrInitials} ?" else "Sortie de ${p.nameOrInitials} ?",
            message = if (p.isDischarged) {
                "Le dossier de ${p.nameOrInitials} sera replacé dans le service actif."
            } else {
                "Le dossier de ${p.nameOrInitials} sera archivé dans les sorties (restaurable à tout moment)."
            },
            confirmLabel = if (p.isDischarged) "Réadmettre" else "Confirmer la sortie",
            onConfirm = {
                onSetDischarged(p, !p.isDischarged)
                patientPendingDischarge = null
            },
            onDismiss = { patientPendingDischarge = null },
            isDestructive = false
        )
    }

    val headerTitle = when (selectedBottomTab) {
        0 -> "CardioWard"
        1 -> "Patients"
        2 -> "Examens"
        else -> "Sorties"
    }
    val headerSubtitle = when (selectedBottomTab) {
        0 -> if (isDark) "Service — mode nuit" else "Service — Hors ligne · données locales"
        1 -> "Recherche + filtres d'acuité"
        2 -> "Biologie & Écho-ECG à vérifier"
        else -> "Aperçu avant génération / impression"
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            PrototypeHeaderBar(
                title = headerTitle,
                subtitle = headerSubtitle,
                extraActions = {
                    Box {
                        IconButton(
                            onClick = { toolsMenuOpen = true },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Outils cliniques",
                                tint = Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = toolsMenuOpen,
                            onDismissRequest = { toolsMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Scanner / Extraire Document IA") },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = colorScheme.primary) },
                                onClick = { toolsMenuOpen = false; onOpenGeminiExtractor() }
                            )
                            DropdownMenuItem(
                                text = { Text("Suivi Ambulatoire (${uiState.ambulatoryCount})") },
                                leadingIcon = { Icon(Icons.Default.Favorite, null, tint = colorScheme.primary) },
                                onClick = { toolsMenuOpen = false; onOpenAmbulatory() }
                            )
                            DropdownMenuItem(
                                text = { Text("Visite Générale & Notes") },
                                leadingIcon = { Icon(Icons.Default.EventNote, null, tint = cardioColors.warning) },
                                onClick = { toolsMenuOpen = false; onOpenGeneralRoundNotes() }
                            )
                            DropdownMenuItem(
                                text = { Text("Scores & Guide Écho") },
                                leadingIcon = { Icon(Icons.Default.Calculate, null, tint = cardioColors.info) },
                                onClick = { toolsMenuOpen = false; onOpenProtocols(ClinicalProtocolSection.CARDIOLOGY_SCORES) }
                            )
                            DropdownMenuItem(
                                text = { Text("Urgence RCP") },
                                leadingIcon = { Icon(Icons.Default.Bolt, null, tint = cardioColors.critical) },
                                onClick = { toolsMenuOpen = false; onOpenProtocols(ClinicalProtocolSection.ADULT_CPR) }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = cardioColors.cardBorder)
                NavigationBar(
                    containerColor = colorScheme.surface,
                    contentColor = colorScheme.onSurface,
                    tonalElevation = 0.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        indicatorColor = colorScheme.primaryContainer,
                        unselectedIconColor = cardioColors.subtleText,
                        unselectedTextColor = cardioColors.subtleText
                    )
                    NavigationBarItem(
                        selected = selectedBottomTab == 0,
                        onClick = { selectedBottomTab = 0 },
                        icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Service", modifier = Modifier.size(22.dp)) },
                        label = { Text("Service", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                        alwaysShowLabel = true,
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedBottomTab == 1,
                        onClick = { selectedBottomTab = 1 },
                        icon = { Icon(Icons.Default.People, contentDescription = "Patients", modifier = Modifier.size(22.dp)) },
                        label = { Text("Patients", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                        alwaysShowLabel = true,
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedBottomTab == 2,
                        onClick = { selectedBottomTab = 2 },
                        icon = { Icon(Icons.Default.Science, contentDescription = "Examens", modifier = Modifier.size(22.dp)) },
                        label = { Text("Examens", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                        alwaysShowLabel = true,
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedBottomTab == 3,
                        onClick = { selectedBottomTab = 3 },
                        icon = { Icon(Icons.Default.Description, contentDescription = "Sorties", modifier = Modifier.size(22.dp)) },
                        label = { Text("Sorties", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) },
                        alwaysShowLabel = true,
                        colors = navColors
                    )
                }
            }
        },
        floatingActionButton = {
            when (selectedBottomTab) {
                1 -> {
                    ExtendedFloatingActionButton(
                        onClick = onAddNewPatient,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Patient", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp) },
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                        shape = RoundedCornerShape(28.dp)
                    )
                }
                2 -> {
                    ExtendedFloatingActionButton(
                        onClick = onOpenGeminiExtractor,
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        text = { Text("Scanner", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp) },
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                        shape = RoundedCornerShape(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
        ) {
            uiState.lastExportMessage?.let { msg ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    MessageBanner(message = msg, onDismiss = onDismissExportBanner)
                }
            }

            when (selectedBottomTab) {
                0 -> ServiceWardBoardTab(
                    activeCharts = activeInpatients,
                    searchQuery = uiState.filterState.searchQuery,
                    onSearchQueryChanged = onSearchQueryChanged,
                    instableCount = instableCount,
                    surveillerCount = surveillerCount,
                    sortiesCount = sortiesCount,
                    examensCount = examensCount,
                    onTapInstables = {
                        patientsFilter = PatientsFilterMode.INSTABLE
                        selectedBottomTab = 1
                    },
                    onTapSurveiller = {
                        patientsFilter = PatientsFilterMode.A_SURVEILLER
                        selectedBottomTab = 1
                    },
                    onTapSorties = { selectedBottomTab = 3 },
                    onTapExamens = { selectedBottomTab = 2 },
                    onSelectPatient = onSelectPatient,
                    onAddNewPatient = onAddNewPatient,
                    onEditPatient = onEditPatient,
                    onTransferToAmbulatory = onTransferToAmbulatory,
                    onRequestDischarge = { patientPendingDischarge = it },
                    onRequestDelete = { patientPendingDelete = it }
                )

                1 -> PatientsListTab(
                    allInpatients = allInpatients,
                    recentPatientIds = uiState.recentPatientIds,
                    searchQuery = uiState.filterState.searchQuery,
                    onSearchQueryChanged = onSearchQueryChanged,
                    selectedFilter = patientsFilter,
                    onFilterSelected = { mode ->
                        patientsFilter = mode
                        onShowDischargedToggled(mode == PatientsFilterMode.DISCHARGED)
                    },
                    onSelectPatient = onSelectPatient,
                    onAddNewPatient = onAddNewPatient,
                    onEditPatient = onEditPatient,
                    onTransferToAmbulatory = onTransferToAmbulatory,
                    onRequestDischarge = { patientPendingDischarge = it },
                    onRequestDelete = { patientPendingDelete = it }
                )

                2 -> WardExamensTabContent(
                    charts = allInpatients,
                    onOpenPatientExamens = { id -> onSelectPatientTab(id, 1) },
                    onOpenPatientEchoEcg = { id -> onSelectPatientTab(id, 2) },
                    onOpenScanner = onOpenGeminiExtractor
                )

                else -> WardSortiesTabContent(
                    allInpatientCharts = allInpatients,
                    onExportPdf = onExportPdf,
                    onOpenPatientDetail = onSelectPatient
                )
            }
        }
    }
}

@Composable
private fun ServiceWardBoardTab(
    activeCharts: List<PatientCompleteChart>,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    instableCount: Int,
    surveillerCount: Int,
    sortiesCount: Int,
    examensCount: Int,
    onTapInstables: () -> Unit,
    onTapSurveiller: () -> Unit,
    onTapSorties: () -> Unit,
    onTapExamens: () -> Unit,
    onSelectPatient: (String) -> Unit,
    onAddNewPatient: () -> Unit,
    onEditPatient: (PatientEntity) -> Unit,
    onTransferToAmbulatory: (PatientEntity) -> Unit,
    onRequestDischarge: (PatientEntity) -> Unit,
    onRequestDelete: (PatientEntity) -> Unit
) {
    val cardioColors = CardioTheme.colors
    val query = searchQuery.trim()
    val filtered = remember(activeCharts, query) {
        if (query.isBlank()) activeCharts
        else activeCharts.filter { c ->
            val p = c.patient
            p.nameOrInitials.contains(query, ignoreCase = true) ||
                p.bedNumber.contains(query, ignoreCase = true) ||
                p.roomNumber.contains(query, ignoreCase = true) ||
                p.allDiagnosisLabels.any { it.contains(query, ignoreCase = true) } ||
                p.attendingPhysician.contains(query, ignoreCase = true)
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { derivePatientAcuity(it) }
    }
    val instables = grouped[WardAcuity.INSTABLE].orEmpty()
    val aSurveiller = grouped[WardAcuity.A_SURVEILLER].orEmpty()
    val stables = grouped[WardAcuity.STABLE].orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 4 Summary Count Cards (matching Image 01)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCountCard(
                    count = instableCount,
                    label = "Instables",
                    accentColor = cardioColors.critical,
                    onClick = onTapInstables,
                    modifier = Modifier.weight(1f)
                )
                SummaryCountCard(
                    count = surveillerCount,
                    label = "Surveiller",
                    accentColor = cardioColors.warning,
                    onClick = onTapSurveiller,
                    modifier = Modifier.weight(1f)
                )
                SummaryCountCard(
                    count = sortiesCount,
                    label = "Sorties",
                    accentColor = cardioColors.stable,
                    onClick = onTapSorties,
                    modifier = Modifier.weight(1f)
                )
                SummaryCountCard(
                    count = examensCount,
                    label = "Examens",
                    accentColor = cardioColors.info,
                    onClick = onTapExamens,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Instant Offline SearchBar
        item {
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChanged,
                placeholder = "Rechercher nom, lit, diagnostic..."
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    title = if (activeCharts.isEmpty()) "Aucun patient dans le service" else "Aucun résultat",
                    description = if (activeCharts.isEmpty()) {
                        "Ajoutez un patient pour démarrer le tableau de bord du service."
                    } else {
                        "Aucun patient ne correspond à « $query »."
                    },
                    icon = Icons.Default.MonitorHeart,
                    actionLabel = if (activeCharts.isEmpty()) "+ Ajouter un patient" else null,
                    onAction = if (activeCharts.isEmpty()) onAddNewPatient else null
                )
            }
        } else {
            if (instables.isNotEmpty()) {
                item { SectionHeader(title = "INSTABLES", color = cardioColors.critical) }
                items(instables, key = { it.patient.patientId }) { chart ->
                    PatientCard(
                        chart = chart,
                        onClick = { onSelectPatient(chart.patient.patientId) },
                        onEdit = { onEditPatient(chart.patient) },
                        onTransferToAmbulatory = { onTransferToAmbulatory(chart.patient) },
                        onToggleDischarge = { onRequestDischarge(chart.patient) },
                        onDelete = { onRequestDelete(chart.patient) }
                    )
                }
            }

            if (aSurveiller.isNotEmpty()) {
                item { SectionHeader(title = "À SURVEILLER", color = cardioColors.warning) }
                items(aSurveiller, key = { it.patient.patientId }) { chart ->
                    PatientCard(
                        chart = chart,
                        onClick = { onSelectPatient(chart.patient.patientId) },
                        onEdit = { onEditPatient(chart.patient) },
                        onTransferToAmbulatory = { onTransferToAmbulatory(chart.patient) },
                        onToggleDischarge = { onRequestDischarge(chart.patient) },
                        onDelete = { onRequestDelete(chart.patient) }
                    )
                }
            }

            if (stables.isNotEmpty()) {
                item { SectionHeader(title = "STABLES", color = cardioColors.stable) }
                items(stables, key = { it.patient.patientId }) { chart ->
                    PatientCard(
                        chart = chart,
                        onClick = { onSelectPatient(chart.patient.patientId) },
                        onEdit = { onEditPatient(chart.patient) },
                        onTransferToAmbulatory = { onTransferToAmbulatory(chart.patient) },
                        onToggleDischarge = { onRequestDischarge(chart.patient) },
                        onDelete = { onRequestDelete(chart.patient) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PatientsListTab(
    allInpatients: List<PatientCompleteChart>,
    recentPatientIds: List<String>,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    selectedFilter: PatientsFilterMode,
    onFilterSelected: (PatientsFilterMode) -> Unit,
    onSelectPatient: (String) -> Unit,
    onAddNewPatient: () -> Unit,
    onEditPatient: (PatientEntity) -> Unit,
    onTransferToAmbulatory: (PatientEntity) -> Unit,
    onRequestDischarge: (PatientEntity) -> Unit,
    onRequestDelete: (PatientEntity) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val query = searchQuery.trim()

    val filtered = remember(allInpatients, query, selectedFilter) {
        allInpatients.filter { chart ->
            val p = chart.patient
            val matchesFilter = when (selectedFilter) {
                PatientsFilterMode.ALL -> !p.isDischarged
                PatientsFilterMode.INSTABLE -> !p.isDischarged && derivePatientAcuity(chart) == WardAcuity.INSTABLE
                PatientsFilterMode.A_SURVEILLER -> !p.isDischarged && derivePatientAcuity(chart) == WardAcuity.A_SURVEILLER
                PatientsFilterMode.STABLE -> !p.isDischarged && derivePatientAcuity(chart) == WardAcuity.STABLE
                PatientsFilterMode.TODAY -> !p.isDischarged && (
                    chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
                        ?.handoffTodos?.any { !it.isCompleted } == true ||
                        derivePatientAcuity(chart) == WardAcuity.INSTABLE
                    )
                PatientsFilterMode.DISCHARGED -> p.isDischarged
            }
            val matchesQuery = query.isBlank() ||
                p.nameOrInitials.contains(query, ignoreCase = true) ||
                p.bedNumber.contains(query, ignoreCase = true) ||
                p.roomNumber.contains(query, ignoreCase = true) ||
                p.allDiagnosisLabels.any { it.contains(query, ignoreCase = true) } ||
                p.attendingPhysician.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }.sortedBy { derivePatientAcuity(it).sortOrder }
    }

    val recents = remember(allInpatients, recentPatientIds) {
        val byId = allInpatients.associateBy { it.patient.patientId }
        val fromHistory = recentPatientIds.mapNotNull { byId[it] }
        if (fromHistory.isNotEmpty()) fromHistory.take(5)
        else allInpatients.filter { !it.patient.isDischarged }
            .sortedByDescending { it.patient.admissionEpochMillis }
            .take(5)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChanged,
                placeholder = "Rechercher nom, lit, diagnostic..."
            )
        }

        // Acuity filter chips (matching Image 02)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PatientsFilterMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedFilter == mode,
                        onClick = { onFilterSelected(mode) },
                        label = {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorScheme.primary,
                            selectedLabelColor = colorScheme.onPrimary,
                            containerColor = colorScheme.surface,
                            labelColor = colorScheme.onSurface
                        ),
                        modifier = Modifier.heightIn(min = 42.dp)
                    )
                }
            }
        }

        if (query.isBlank() && selectedFilter == PatientsFilterMode.ALL && recents.isNotEmpty()) {
            item {
                SectionHeader(title = "Récents", color = colorScheme.onSurface)
            }
            items(recents, key = { "recent_${it.patient.patientId}" }) { chart ->
                PatientCard(
                    chart = chart,
                    onClick = { onSelectPatient(chart.patient.patientId) },
                    onEdit = { onEditPatient(chart.patient) },
                    onTransferToAmbulatory = { onTransferToAmbulatory(chart.patient) },
                    onToggleDischarge = { onRequestDischarge(chart.patient) },
                    onDelete = { onRequestDelete(chart.patient) }
                )
            }
        }

        val remaining = if (query.isBlank() && selectedFilter == PatientsFilterMode.ALL) {
            val recentSet = recents.map { it.patient.patientId }.toSet()
            filtered.filterNot { it.patient.patientId in recentSet }
        } else {
            filtered
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    title = "Aucun patient trouvé",
                    description = "Ajoutez un patient ou modifiez vos critères de recherche.",
                    icon = Icons.Default.People,
                    actionLabel = "+ Ajouter",
                    onAction = onAddNewPatient
                )
            }
        } else if (remaining.isNotEmpty()) {
            if (query.isBlank() && selectedFilter == PatientsFilterMode.ALL) {
                item { SectionHeader(title = "Tous les patients", color = colorScheme.onSurface) }
            }
            items(remaining, key = { it.patient.patientId }) { chart ->
                PatientCard(
                    chart = chart,
                    onClick = { onSelectPatient(chart.patient.patientId) },
                    onEdit = { onEditPatient(chart.patient) },
                    onTransferToAmbulatory = { onTransferToAmbulatory(chart.patient) },
                    onToggleDischarge = { onRequestDischarge(chart.patient) },
                    onDelete = { onRequestDelete(chart.patient) }
                )
            }
        }
    }
}

@Composable
private fun SummaryCountCard(
    count: Int,
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors
    Surface(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, cardioColors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                ),
                color = accentColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = cardioColors.subtleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MessageBanner(message: String, onDismiss: () -> Unit) {
    val cardioColors = CardioTheme.colors
    Surface(
        color = cardioColors.stableContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, cardioColors.stable.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = cardioColors.stable)
            Spacer(Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = cardioColors.stable,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text("OK", fontWeight = FontWeight.Bold, color = cardioColors.stable)
            }
        }
    }
}

@Composable
fun ConfirmDangerDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ConfirmDialog(
        title = title,
        message = message,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isDestructive = true
    )
}
