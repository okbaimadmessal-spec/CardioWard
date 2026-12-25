package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PotassiumAlertState
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.domain.calculator.ClinicalCalculators
import com.cardioward.local.ui.theme.CardioCard
import com.cardioward.local.ui.theme.CardioEmptyState
import com.cardioward.local.ui.theme.CardioMetricBadge
import com.cardioward.local.ui.theme.CardioStatusPill
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import com.cardioward.local.ui.theme.CardioThemeToggleButton
import com.cardioward.local.ui.theme.CardioWardLogo
import com.cardioward.local.ui.viewmodel.WardOverviewUiState

val DangerRed = Color(0xFFC62828)

@OptIn(ExperimentalMaterial3Api::class)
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
    onDismissExportBanner: () -> Unit
) {
    var patientPendingDelete by remember { mutableStateOf<PatientEntity?>(null) }
    var showFilterDrawer by remember { mutableStateOf(false) }
    val showingDischarged = uiState.filterState.showDischarged
    val activeFilterCount = listOfNotNull(
        uiState.filterState.selectedStatus,
        uiState.filterState.selectedDiagnosis,
        uiState.filterState.selectedPhysician
    ).size

    val criticalCount = uiState.filteredCharts.count { !it.patient.isDischarged && it.patient.status == PatientWardStatus.CRITICAL }
    val cathCount = uiState.filteredCharts.count {
        !it.patient.isDischarged && (it.patient.status == PatientWardStatus.PRE_CATH || it.patient.status == PatientWardStatus.POST_INTERVENTION)
    }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors
    val themeController = CardioTheme.controller

    patientPendingDelete?.let { p ->
        ConfirmDangerDialog(
            title = "Supprimer le patient ?",
            message = "${p.nameOrInitials} (${p.roomNumber} • ${p.bedNumber}) ainsi que TOUS ses bilans biologiques, comptes-rendus d'ETT, observations et prescriptions seront définitivement supprimés.\n\nAstuce : utilisez « Sortie » pour archiver le dossier.",
            confirmLabel = "Supprimer définitivement",
            onConfirm = {
                onDeletePatient(p)
                patientPendingDelete = null
            },
            onDismiss = { patientPendingDelete = null }
        )
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CardioWardLogo(size = 36.dp)
                            Column {
                                Text(
                                    text = "CARDIOWARD",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Service de Cardiologie",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cardioColors.subtleText,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        CardioThemeToggleButton(
                            isDarkTheme = themeController.isDarkTheme,
                            onToggle = themeController.onToggleTheme,
                            tint = colorScheme.onSurfaceVariant
                        )
                        IconButton(onClick = onOpenGeneralRoundNotes) {
                            Icon(
                                imageVector = Icons.Default.EventNote,
                                contentDescription = "Visite Générale & Notes",
                                tint = cardioColors.warning
                            )
                        }
                        Button(
                            onClick = onOpenGeminiExtractor,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .height(34.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Doc IA",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.surface,
                        titleContentColor = colorScheme.onSurface
                    )
                )
                HorizontalDivider(color = cardioColors.cardBorder)
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = cardioColors.cardBorder)
                NavigationBar(
                    containerColor = colorScheme.surface,
                    contentColor = colorScheme.onSurface,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = !showingDischarged,
                        onClick = { onShowDischargedToggled(false) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(22.dp)) },
                        label = {
                            Text(
                                text = "Salle",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colorScheme.primary,
                            selectedTextColor = colorScheme.primary,
                            indicatorColor = colorScheme.primaryContainer,
                            unselectedIconColor = colorScheme.onSurfaceVariant,
                            unselectedTextColor = colorScheme.onSurfaceVariant
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onOpenAmbulatory,
                        icon = { Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(22.dp)) },
                        label = {
                            Text(
                                text = "Ambulatoire",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = colorScheme.secondary,
                            unselectedTextColor = colorScheme.secondary
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { onOpenProtocols(ClinicalProtocolSection.CARDIOLOGY_SCORES) },
                        icon = { Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(22.dp)) },
                        label = {
                            Text(
                                text = "Scores & Écho",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = cardioColors.info,
                            unselectedTextColor = cardioColors.info
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { onOpenProtocols(ClinicalProtocolSection.ADULT_CPR) },
                        icon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(22.dp)) },
                        label = {
                            Text(
                                text = "Urgence RCP",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            unselectedIconColor = cardioColors.critical,
                            unselectedTextColor = cardioColors.critical
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (!showingDischarged) {
                ExtendedFloatingActionButton(
                    onClick = onAddNewPatient,
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                    text = { Text("Admettre", fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp) },
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.medium
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
        ) {
            // Compact Sleek Cockpit KPI Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(cardioColors.headerGradientStart, cardioColors.headerGradientEnd)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WardKpiTile(
                        label = "SALLE",
                        value = uiState.activeCount.toString(),
                        accent = Color(0xFF38BDF8),
                        selected = !showingDischarged && uiState.filterState.selectedStatus == null,
                        onClick = {
                            onShowDischargedToggled(false)
                            if (uiState.filterState.selectedStatus != null) {
                                onStatusFilterSelected(uiState.filterState.selectedStatus)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    WardKpiTile(
                        label = "CRITIQUE",
                        value = criticalCount.toString(),
                        accent = Color(0xFFFB7185),
                        selected = uiState.filterState.selectedStatus == PatientWardStatus.CRITICAL,
                        onClick = { onStatusFilterSelected(PatientWardStatus.CRITICAL) },
                        modifier = Modifier.weight(1f)
                    )
                    WardKpiTile(
                        label = "CORO / KT",
                        value = cathCount.toString(),
                        accent = Color(0xFFFBBF24),
                        selected = uiState.filterState.selectedStatus == PatientWardStatus.PRE_CATH,
                        onClick = { onStatusFilterSelected(PatientWardStatus.PRE_CATH) },
                        modifier = Modifier.weight(1f)
                    )
                    WardKpiTile(
                        label = "SORTIS",
                        value = uiState.dischargedCount.toString(),
                        accent = Color(0xFF94A3B8),
                        selected = showingDischarged,
                        onClick = { onShowDischargedToggled(true) },
                        modifier = Modifier.weight(1f)
                    )
                    WardKpiTile(
                        label = "CONSULT.",
                        value = uiState.ambulatoryCount.toString(),
                        accent = Color(0xFF2DD4BF),
                        selected = false,
                        onClick = onOpenAmbulatory,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
            ) {
                uiState.lastExportMessage?.let { msg ->
                    MessageBanner(message = msg, onDismiss = onDismissExportBanner)
                }

                // Unified Search + Filter Toggle Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.filterState.searchQuery,
                        onValueChange = onSearchQueryChanged,
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                "Rechercher patient, lit…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cardioColors.subtleText,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colorScheme.surface,
                            unfocusedContainerColor = colorScheme.surface,
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = cardioColors.cardBorder,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface
                        )
                    )
                    Button(
                        onClick = { showFilterDrawer = !showFilterDrawer },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                showFilterDrawer -> colorScheme.primary
                                activeFilterCount > 0 -> colorScheme.secondary
                                else -> colorScheme.surface
                            },
                            contentColor = when {
                                showFilterDrawer -> colorScheme.onPrimary
                                activeFilterCount > 0 -> colorScheme.onSecondary
                                else -> colorScheme.onSurface
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (showFilterDrawer || activeFilterCount > 0) Color.Transparent else cardioColors.cardBorder
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filtres", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (activeFilterCount > 0) "Filtres ($activeFilterCount)" else "Filtres",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    if (activeFilterCount > 0 && !showFilterDrawer) {
                        OutlinedButton(
                            onClick = {
                                uiState.filterState.selectedStatus?.let { onStatusFilterSelected(it) }
                                uiState.filterState.selectedDiagnosis?.let { onDiagnosisFilterSelected(it) }
                                uiState.filterState.selectedPhysician?.let { onPhysicianFilterSelected(it) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(50.dp),
                            border = BorderStroke(1.dp, cardioColors.critical.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = cardioColors.criticalContainer,
                                contentColor = cardioColors.critical
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) {
                            Text("✕", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                // Organized Collapsible Filter Panel
                if (showFilterDrawer) {
                    CardioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Filtrer par Statut :",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = cardioColors.subtleText
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (activeFilterCount > 0) {
                                        TextButton(
                                            onClick = {
                                                uiState.filterState.selectedStatus?.let { onStatusFilterSelected(it) }
                                                uiState.filterState.selectedDiagnosis?.let { onDiagnosisFilterSelected(it) }
                                                uiState.filterState.selectedPhysician?.let { onPhysicianFilterSelected(it) }
                                            },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Text(
                                                "Réinitialiser",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = cardioColors.critical
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = { showFilterDrawer = false },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Text(
                                            "Fermer ▲",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.primary
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PatientWardStatus.entries.forEach { status ->
                                    FilterChip(
                                        selected = uiState.filterState.selectedStatus == status,
                                        onClick = { onStatusFilterSelected(status) },
                                        label = {
                                            Text(
                                                status.label,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colorScheme.primaryContainer,
                                            selectedLabelColor = colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                            Text(
                                "Filtrer par Diagnostic :",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = cardioColors.subtleText
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrimaryCardiologyDiagnosis.entries.forEach { dx ->
                                    FilterChip(
                                        selected = uiState.filterState.selectedDiagnosis == dx,
                                        onClick = { onDiagnosisFilterSelected(dx) },
                                        label = { Text(dx.displayName, fontSize = 11.5.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colorScheme.secondaryContainer,
                                            selectedLabelColor = colorScheme.onSecondaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.filteredCharts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CardioEmptyState(
                            title = when {
                                showingDischarged -> "Aucun patient sorti archivé."
                                uiState.activeCount == 0 -> "Le service est actuellement vide."
                                else -> "Aucun patient ne correspond aux filtres actifs."
                            },
                            description = when {
                                showingDischarged -> "Les dossiers archivés après sortie apparaîtront ici."
                                uiState.activeCount == 0 -> "Admettez un patient pour démarrer le suivi clinique de la salle."
                                else -> "Essayez de modifier la recherche ou de réinitialiser les filtres."
                            },
                            icon = Icons.Default.MonitorHeart,
                            actionLabel = if (!showingDischarged) "Admettre un Premier Patient" else null,
                            onAction = if (!showingDischarged) onAddNewPatient else null
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 330.dp),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 96.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items = uiState.filteredCharts, key = { it.patient.patientId }) { chart ->
                            WardBedPatientCard(
                                chart = chart,
                                onOpen = { onSelectPatient(chart.patient.patientId) },
                                onEdit = { onEditPatient(chart.patient) },
                                onToggleDischarge = { onSetDischarged(chart.patient, !chart.patient.isDischarged) },
                                onTransferToAmbulatory = { onTransferToAmbulatory(chart.patient) },
                                onDelete = { patientPendingDelete = chart.patient }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WardKpiTile(
    label: String,
    value: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, if (selected) accent else Color.White.copy(alpha = 0.14f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = label,
                fontSize = 9.2.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                softWrap = false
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
            .padding(vertical = 6.dp)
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
    val cardioColors = CardioTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = cardioColors.critical) },
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = RoundedCornerShape(10.dp)
            ) { Text(confirmLabel, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WardBedPatientCard(
    chart: PatientCompleteChart,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onToggleDischarge: () -> Unit,
    onTransferToAmbulatory: () -> Unit = {},
    onDelete: () -> Unit
) {
    val patient = chart.patient
    val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
    val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
    val latestNote = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
    val urgentTodoCount = latestNote?.handoffTodos?.count { !it.isCompleted && it.isUrgent } ?: 0
    val graceResult = ClinicalCalculators.calculateGraceScore(patient, latestLab)
    val isKAlert = latestLab?.potassiumAlertState != null &&
        latestLab.potassiumAlertState != PotassiumAlertState.NORMOKALEMIA

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    val statusTone = when {
        patient.isDischarged -> CardioStatusTone.NEUTRAL
        patient.status == PatientWardStatus.CRITICAL -> CardioStatusTone.CRITICAL
        patient.status == PatientWardStatus.PRE_CATH -> CardioStatusTone.WARNING
        patient.status == PatientWardStatus.POST_INTERVENTION -> CardioStatusTone.INFO
        patient.status == PatientWardStatus.STABLE -> CardioStatusTone.STABLE
        patient.status == PatientWardStatus.PLANNED_DISCHARGE -> CardioStatusTone.SECONDARY
        else -> CardioStatusTone.NEUTRAL
    }

    val acuityStripeColor = when {
        patient.isDischarged -> colorScheme.outline
        patient.status == PatientWardStatus.CRITICAL -> cardioColors.critical
        patient.status == PatientWardStatus.PRE_CATH -> cardioColors.warning
        patient.status == PatientWardStatus.POST_INTERVENTION -> cardioColors.info
        patient.status == PatientWardStatus.STABLE -> cardioColors.stable
        patient.status == PatientWardStatus.PLANNED_DISCHARGE -> colorScheme.secondary
        else -> colorScheme.outline
    }

    val monogram = patient.nameOrInitials
        .trim()
        .take(2)
        .uppercase()
        .ifBlank { "PT" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (patient.status.isUrgent && !patient.isDischarged) 1.5.dp else 1.dp,
            color = if (patient.status.isUrgent && !patient.isDischarged) acuityStripeColor.copy(alpha = 0.55f) else cardioColors.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Acuity-colored left accent stripe
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(acuityStripeColor)
            )

            Column(modifier = Modifier.weight(1f)) {
                // Tappable body opens the full chart
                Column(
                    modifier = Modifier
                        .clickable(onClick = onOpen)
                        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = colorScheme.tertiary,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${patient.roomNumber} • ${patient.bedNumber}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (patient.attachments.isNotEmpty()) {
                                CardioStatusPill(
                                    text = "📷 ${patient.attachments.size}",
                                    tone = CardioStatusTone.PRIMARY,
                                    leadingDot = false
                                )
                            }
                            CardioStatusPill(
                                text = if (patient.isDischarged) "SORTI" else patient.effectiveStatusLabel.uppercase(),
                                tone = statusTone,
                                leadingDot = !patient.isDischarged
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(colorScheme.primary, colorScheme.secondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = monogram,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = patient.nameOrInitials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${patient.age} ans (${patient.sex.label}) • ${patient.weightKg.toInt()} kg • ${patient.attendingPhysician}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID: ${patient.patientId} • PA ${patient.admissionSystolicBpMmHg}/${patient.admissionDiastolicBpMmHg} • FC ${patient.admissionHeartRateBpm}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = cardioColors.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (patient.primaryDiagnoses.isNotEmpty() || patient.customDiagnoses.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            patient.primaryDiagnoses.forEach { dx ->
                                CardioStatusPill(
                                    text = dx.displayName,
                                    tone = CardioStatusTone.INFO,
                                    leadingDot = false
                                )
                            }
                            val visibleCustomDx = patient.customDiagnoses.take(3)
                            visibleCustomDx.forEach { customDx ->
                                CardioStatusPill(
                                    text = customDx,
                                    tone = CardioStatusTone.PRIMARY,
                                    leadingDot = false
                                )
                            }
                            if (patient.customDiagnoses.size > 3) {
                                CardioStatusPill(
                                    text = "+${patient.customDiagnoses.size - 3}",
                                    tone = CardioStatusTone.NEUTRAL,
                                    leadingDot = false
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    val lvefAlert = latestEcho?.lvefPercent?.let { it < 40f } ?: false
                    val tropoAlert = latestLab?.hsTroponinNgL?.let { it > 14f } ?: false
                    val egfrAlert = latestLab?.calculatedEgfrMlMin?.let { it < 60f } ?: false

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CardioMetricBadge(
                            modifier = Modifier.weight(1f),
                            label = "FEVG",
                            value = latestEcho?.let { "${it.lvefPercent.toInt()}%" } ?: "—",
                            tone = if (lvefAlert) CardioStatusTone.CRITICAL else CardioStatusTone.NEUTRAL
                        )
                        CardioMetricBadge(
                            modifier = Modifier.weight(1f),
                            label = "Tropo",
                            value = latestLab?.hsTroponinNgL?.let { "${it.toInt()}" } ?: "—",
                            tone = if (tropoAlert) CardioStatusTone.CRITICAL else CardioStatusTone.NEUTRAL
                        )
                        CardioMetricBadge(
                            modifier = Modifier.weight(1f),
                            label = "K+",
                            value = latestLab?.potassiumMmolL?.toString() ?: "—",
                            tone = if (isKAlert) CardioStatusTone.WARNING else CardioStatusTone.NEUTRAL
                        )
                        CardioMetricBadge(
                            modifier = Modifier.weight(1f),
                            label = "DFGe",
                            value = latestLab?.calculatedEgfrMlMin?.let { "${it.toInt()}" } ?: "—",
                            tone = if (egfrAlert) CardioStatusTone.WARNING else CardioStatusTone.NEUTRAL
                        )
                    }

                    if (!patient.isDischarged && (urgentTodoCount > 0 || graceResult.totalPoints > 140 || isKAlert)) {
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (urgentTodoCount > 0) {
                                CardioStatusPill(
                                    text = "⚠ $urgentTodoCount consigne(s) urgente(s)",
                                    tone = CardioStatusTone.CRITICAL,
                                    leadingDot = false
                                )
                            }
                            if (isKAlert) {
                                CardioStatusPill(
                                    text = latestLab?.potassiumAlertState?.label ?: "Alerte K+",
                                    tone = CardioStatusTone.WARNING,
                                    leadingDot = false
                                )
                            }
                            if (graceResult.totalPoints > 140) {
                                CardioStatusPill(
                                    text = "GRACE haut risque (${graceResult.totalPoints})",
                                    tone = CardioStatusTone.CRITICAL,
                                    leadingDot = false
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = cardioColors.cardBorder)

                // Always-visible action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text("Modifier", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = onTransferToAmbulatory, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text("Ambulatoire", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorScheme.secondary)
                    }
                    TextButton(onClick = onToggleDischarge, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
                        Icon(
                            if (patient.isDischarged) Icons.Default.Replay else Icons.Default.ExitToApp,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            if (patient.isDischarged) "Réadmettre" else "Sortie",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                    TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = cardioColors.critical,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text("Supprimer", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cardioColors.critical)
                    }
                }
            }
        }
    }
}
