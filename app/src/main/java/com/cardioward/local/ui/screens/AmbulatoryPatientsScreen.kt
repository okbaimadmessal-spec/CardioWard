package com.cardioward.local.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.CcsAnginaGrade
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.ForresterSubset
import com.cardioward.local.data.local.entity.KillipClass
import com.cardioward.local.data.local.entity.NyhaClass
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.ui.theme.CardioEmptyState
import com.cardioward.local.ui.theme.CardioStatusPill
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class AmbulatoryConsultationCategory(val code: String, val label: String, val badgeColor: Color) {
    ALL("ALL", "Tous les Suivis", Color(0xFF047857)),
    CONSULTATION_CARDIO("CONSULTATION_CARDIO", "Consultation Cardio", Color(0xFF0D9488)),
    SUIVI_IC("SUIVI_IC", "Suivi Insuffisance Cardiaque", Color(0xFF1D4ED8)),
    POST_SCA("POST_SCA", "Contrôle Post-SCA / Stent", Color(0xFFDC2626)),
    VALVULOPATHIE("VALVULOPATHIE", "Suivi Valvulopathie / Prothèse", Color(0xFF7C3AED)),
    RYTHMOLOGIE("RYTHMOLOGIE", "Rythmologie / FA / Stimulateur", Color(0xFFD97706)),
    AVIS_PREOP("AVIS_PREOP", "Avis Pré-Opératoire", Color(0xFF4338CA)),
    EXPLORATION("EXPLORATION", "Exploration (ETT / ETO / Holter)", Color(0xFF0369A1))
}

private val AmbDateFmt = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

private fun AmbulatoryConsultationCategory.toStatusTone(): CardioStatusTone = when (this) {
    AmbulatoryConsultationCategory.ALL -> CardioStatusTone.STABLE
    AmbulatoryConsultationCategory.CONSULTATION_CARDIO -> CardioStatusTone.SECONDARY
    AmbulatoryConsultationCategory.SUIVI_IC -> CardioStatusTone.INFO
    AmbulatoryConsultationCategory.POST_SCA -> CardioStatusTone.CRITICAL
    AmbulatoryConsultationCategory.VALVULOPATHIE -> CardioStatusTone.PRIMARY
    AmbulatoryConsultationCategory.RYTHMOLOGIE -> CardioStatusTone.WARNING
    AmbulatoryConsultationCategory.AVIS_PREOP -> CardioStatusTone.INFO
    AmbulatoryConsultationCategory.EXPLORATION -> CardioStatusTone.SECONDARY
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AmbulatoryPatientsScreen(
    ambulatoryCharts: List<PatientCompleteChart>,
    onBack: () -> Unit,
    onOpenPatientChart: (String) -> Unit,
    onSaveAmbulatoryConsultation: (PatientEntity, String, String) -> Unit,
    onTransferToWard: (PatientEntity, String, String) -> Unit,
    onDeletePatient: (PatientEntity) -> Unit,
    onAddClinicalNote: (ClinicalNoteEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AmbulatoryConsultationCategory.ALL) }
    var isEditingConsultation by remember { mutableStateOf(false) }
    var patientBeingEdited by remember { mutableStateOf<PatientCompleteChart?>(null) }
    var patientForReport by remember { mutableStateOf<PatientCompleteChart?>(null) }
    var patientForGemini by remember { mutableStateOf<PatientCompleteChart?>(null) }
    var patientToHospitalize by remember { mutableStateOf<PatientEntity?>(null) }
    var patientPendingDelete by remember { mutableStateOf<PatientEntity?>(null) }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    val hfCount = ambulatoryCharts.count {
        it.patient.ambulatoryConsultationType == "SUIVI_IC" ||
            it.patient.allDiagnosisLabels.any { d -> d.contains("Insuffisance Cardiaque", true) || d.contains("IC", true) }
    }
    val coroCount = ambulatoryCharts.count {
        it.patient.ambulatoryConsultationType == "POST_SCA" ||
            it.patient.allDiagnosisLabels.any { d -> d.contains("SCA", true) || d.contains("STEMI", true) || d.contains("Stent", true) }
    }
    val valveRhythmCount = ambulatoryCharts.count {
        it.patient.ambulatoryConsultationType in listOf("VALVULOPATHIE", "RYTHMOLOGIE")
    }
    val exploPreopCount = ambulatoryCharts.count {
        it.patient.ambulatoryConsultationType in listOf("AVIS_PREOP", "EXPLORATION")
    }

    val filteredCharts = remember(ambulatoryCharts, searchQuery, selectedCategory) {
        ambulatoryCharts.filter { chart ->
            val p = chart.patient
            val catOk = when (selectedCategory) {
                AmbulatoryConsultationCategory.ALL -> true
                else -> p.ambulatoryConsultationType.equals(selectedCategory.code, ignoreCase = true)
            }
            val queryOk = searchQuery.isBlank() ||
                p.nameOrInitials.contains(searchQuery, ignoreCase = true) ||
                p.patientId.contains(searchQuery, ignoreCase = true) ||
                p.attendingPhysician.contains(searchQuery, ignoreCase = true) ||
                p.hpiNarrative.contains(searchQuery, ignoreCase = true) ||
                p.allDiagnosisLabels.any { it.contains(searchQuery, ignoreCase = true) }
            catOk && queryOk
        }
    }

    // Dialogs
    if (isEditingConsultation) {
        AmbulatoryConsultationFormDialog(
            existingChart = patientBeingEdited,
            onDismiss = {
                isEditingConsultation = false
                patientBeingEdited = null
            },
            onSave = { patient, ecgText, medsText ->
                onSaveAmbulatoryConsultation(patient, ecgText, medsText)
                isEditingConsultation = false
                patientBeingEdited = null
            }
        )
    }

    patientForReport?.let { chart ->
        ChuSbaReportGeneratorDialog(
            chart = chart,
            initialTemplate = ChuReportTemplateType.CONSULTATION,
            onDismiss = { patientForReport = null }
        )
    }

    patientForGemini?.let { chart ->
        GeminiPatientAssistantDialog(
            chart = chart,
            initialMode = "MANAGEMENT",
            onDismiss = { patientForGemini = null },
            onSaveNoteToChart = { note -> onAddClinicalNote(note) }
        )
    }

    patientToHospitalize?.let { target ->
        var roomInput by remember { mutableStateOf("Salle-01") }
        var bedInput by remember { mutableStateOf("Lit 1") }
        AlertDialog(
            onDismissRequest = { patientToHospitalize = null },
            title = {
                Text(
                    "🏥 Hospitaliser ${target.nameOrInitials} en Salle de Cardiologie",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Transférer ce patient de la consultation externe vers un lit d'hospitalisation :",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = roomInput,
                        onValueChange = { roomInput = it },
                        label = { Text("Unité / Chambre (ex: Salle-01, Salle H1, Salle F2)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bedInput,
                        onValueChange = { bedInput = it },
                        label = { Text("Numéro de Lit (ex: Lit 1, Lit 2)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTransferToWard(target, roomInput.trim(), bedInput.trim())
                        patientToHospitalize = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Confirmer l'Hospitalisation", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { patientToHospitalize = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    patientPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { patientPendingDelete = null },
            title = {
                Text(
                    "Supprimer le dossier ambulatoire ?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
            },
            text = {
                Text(
                    "Voulez-vous supprimer définitivement la fiche de consultation de ${target.nameOrInitials} ?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePatient(target)
                        patientPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error,
                        contentColor = colorScheme.onError
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Supprimer", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { patientPendingDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retour",
                                tint = colorScheme.onSurface
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "🚶 Consultation Externe & Patients Ambulatoires",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Suivi IC • Post-SCA • Valvulopathies • Explorations • Ordonnances & Rapports CHU",
                                style = MaterialTheme.typography.labelSmall,
                                color = cardioColors.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        Button(
                            onClick = {
                                patientBeingEdited = null
                                isEditingConsultation = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.secondary,
                                contentColor = colorScheme.onSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nouveau Patient", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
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
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    patientBeingEdited = null
                    isEditingConsultation = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nouvelle Consultation", fontWeight = FontWeight.ExtraBold) },
                containerColor = colorScheme.secondary,
                contentColor = colorScheme.onSecondary,
                shape = MaterialTheme.shapes.medium
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
        ) {
            // KPI Strip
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AmbKpiTile(
                        label = "TOTAL SUIVIS",
                        value = ambulatoryCharts.size.toString(),
                        accent = Color(0xFF2DD4BF),
                        selected = selectedCategory == AmbulatoryConsultationCategory.ALL,
                        onClick = { selectedCategory = AmbulatoryConsultationCategory.ALL },
                        modifier = Modifier.weight(1f)
                    )
                    AmbKpiTile(
                        label = "SUIVI IC",
                        value = hfCount.toString(),
                        accent = Color(0xFF38BDF8),
                        selected = selectedCategory == AmbulatoryConsultationCategory.SUIVI_IC,
                        onClick = { selectedCategory = AmbulatoryConsultationCategory.SUIVI_IC },
                        modifier = Modifier.weight(1f)
                    )
                    AmbKpiTile(
                        label = "POST-SCA",
                        value = coroCount.toString(),
                        accent = Color(0xFFFB7185),
                        selected = selectedCategory == AmbulatoryConsultationCategory.POST_SCA,
                        onClick = { selectedCategory = AmbulatoryConsultationCategory.POST_SCA },
                        modifier = Modifier.weight(1f)
                    )
                    AmbKpiTile(
                        label = "VALVES/RYTHM",
                        value = valveRhythmCount.toString(),
                        accent = Color(0xFFC4B5FD),
                        selected = selectedCategory == AmbulatoryConsultationCategory.VALVULOPATHIE,
                        onClick = { selectedCategory = AmbulatoryConsultationCategory.VALVULOPATHIE },
                        modifier = Modifier.weight(1f)
                    )
                    AmbKpiTile(
                        label = "EXPLO/PRÉOP",
                        value = exploPreopCount.toString(),
                        accent = Color(0xFFFBBF24),
                        selected = selectedCategory == AmbulatoryConsultationCategory.EXPLORATION,
                        onClick = { selectedCategory = AmbulatoryConsultationCategory.EXPLORATION },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 6.dp),
                    placeholder = {
                        Text(
                            "Rechercher un patient ambulatoire (nom, motif, diagnostic, médecin)…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cardioColors.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = colorScheme.secondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colorScheme.surface,
                        unfocusedContainerColor = colorScheme.surface,
                        focusedBorderColor = colorScheme.secondary,
                        unfocusedBorderColor = cardioColors.cardBorder,
                        focusedTextColor = colorScheme.onSurface,
                        unfocusedTextColor = colorScheme.onSurface
                    )
                )

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AmbulatoryConsultationCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    cat.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.badgeColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (filteredCharts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CardioEmptyState(
                            title = "🚶 Aucun patient en suivi ambulatoire dans cette vue",
                            description = "Ajoutez une nouvelle consultation externe (suivi d'insuffisance cardiaque, contrôle post-stent, avis pré-opératoire, exploration ETT/Holter) ou transférez un patient sortant depuis la salle.",
                            icon = Icons.Default.PersonAdd,
                            actionLabel = "Enregistrer un Patient Ambulatoire",
                            onAction = {
                                patientBeingEdited = null
                                isEditingConsultation = true
                            }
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
                        items(items = filteredCharts, key = { it.patient.patientId }) { chart ->
                            AmbulatoryPatientCard(
                                chart = chart,
                                onOpenDossier = { onOpenPatientChart(chart.patient.patientId) },
                                onOpenReport = { patientForReport = chart },
                                onOpenGemini = { patientForGemini = chart },
                                onEdit = {
                                    patientBeingEdited = chart
                                    isEditingConsultation = true
                                },
                                onHospitalize = { patientToHospitalize = chart.patient },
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
private fun AmbKpiTile(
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
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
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
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AmbulatoryPatientCard(
    chart: PatientCompleteChart,
    onOpenDossier: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenGemini: () -> Unit,
    onEdit: () -> Unit,
    onHospitalize: () -> Unit,
    onDelete: () -> Unit
) {
    val p = chart.patient
    val catEnum = AmbulatoryConsultationCategory.entries.find {
        it.code.equals(p.ambulatoryConsultationType, ignoreCase = true)
    } ?: AmbulatoryConsultationCategory.CONSULTATION_CARDIO

    val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
    val activeMeds = remember(chart.clinicalNotes) {
        GeminiPatientClinicalAssistant.collectActiveMedications(chart)
    }
    val smartEcg = remember(chart) {
        GeminiPatientClinicalAssistant.extractSmartEcgFromChart(chart).first
    }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDossier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, cardioColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(catEnum.badgeColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Row: Badge + Consultation Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CardioStatusPill(
                        text = "🚶 ${catEnum.label}",
                        tone = catEnum.toStatusTone(),
                        leadingDot = false
                    )

                    Text(
                        text = "Vu le ${AmbDateFmt.format(Date(p.admissionEpochMillis))}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = cardioColors.subtleText
                    )
                }

                // Patient Identity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = p.nameOrInitials,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${p.age} ans • ${p.sex.label} • ${p.weightKg.toInt()} kg • ${p.attendingPhysician}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    p.expectedDischargeEpochMillis?.let { nextRdv ->
                        Spacer(Modifier.width(6.dp))
                        CardioStatusPill(
                            text = "📅 RDV: ${AmbDateFmt.format(Date(nextRdv))}",
                            tone = CardioStatusTone.WARNING,
                            leadingDot = false
                        )
                    }
                }

                // Vitals & Echo LVEF strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, cardioColors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TA: ${p.admissionSystolicBpMmHg}/${p.admissionDiastolicBpMmHg} mmHg",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (p.admissionSystolicBpMmHg >= 140) cardioColors.critical else colorScheme.onSurface
                        )
                        Text(
                            text = "FC: ${p.admissionHeartRateBpm} bpm",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "NYHA ${p.nyhaClass.grade}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = cardioColors.stable
                        )
                        latestEcho?.let { echo ->
                            Text(
                                text = "FEVG ${echo.lvefPercent.toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (echo.lvefPercent < 40f) cardioColors.critical else cardioColors.info
                            )
                        }
                    }
                }

                // Diagnoses
                if (p.allDiagnosisLabels.isNotEmpty()) {
                    Text(
                        text = "🩺 ${p.allDiagnosisLabels.joinToString(" • ")}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (p.hpiNarrative.isNotBlank()) {
                    Text(
                        text = p.hpiNarrative,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Smart ECG line
                Text(
                    text = "⚡ ECG : $smartEcg",
                    fontSize = 11.5.sp,
                    color = cardioColors.warning,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (activeMeds.isNotEmpty()) {
                    Text(
                        text = "💊 Ordonnance (${activeMeds.size}) : ${activeMeds.joinToString(", ") { it.drugName }}",
                        fontSize = 11.5.sp,
                        color = cardioColors.stable,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(color = cardioColors.cardBorder)

                // Quick Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onOpenDossier,
                        modifier = Modifier.weight(1.1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.secondary,
                            contentColor = colorScheme.onSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Dossier", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }

                    Button(
                        onClick = onOpenReport,
                        modifier = Modifier.weight(1.1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.tertiary,
                            contentColor = colorScheme.onTertiary
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rapport CHU", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }

                    Button(
                        onClick = onOpenGemini,
                        modifier = Modifier.weight(0.9f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("IA", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onHospitalize,
                        modifier = Modifier.weight(1.4f),
                        border = BorderStroke(1.dp, cardioColors.critical.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = cardioColors.critical,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Hospitaliser en Salle",
                            color = cardioColors.critical,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onEdit,
                        border = BorderStroke(1.dp, cardioColors.cardBorder),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Modifier",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        border = BorderStroke(1.dp, cardioColors.critical.copy(alpha = 0.65f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = cardioColors.critical,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmbulatoryConsultationFormDialog(
    existingChart: PatientCompleteChart?,
    onDismiss: () -> Unit,
    onSave: (PatientEntity, String, String) -> Unit
) {
    val existing = existingChart?.patient
    var name by remember { mutableStateOf(existing?.nameOrInitials ?: "") }
    var ageText by remember { mutableStateOf(existing?.age?.toString() ?: "62") }
    var sex by remember { mutableStateOf(existing?.sex ?: BiologicalSex.MALE) }
    var weightText by remember { mutableStateOf(existing?.weightKg?.toInt()?.toString() ?: "75") }
    var physician by remember { mutableStateOf(existing?.attendingPhysician ?: "Dr. Messal") }
    var consultType by remember {
        mutableStateOf(
            AmbulatoryConsultationCategory.entries.find {
                it.code.equals(existing?.ambulatoryConsultationType, ignoreCase = true)
            } ?: AmbulatoryConsultationCategory.CONSULTATION_CARDIO
        )
    }
    var sbpText by remember { mutableStateOf(existing?.admissionSystolicBpMmHg?.toString() ?: "125") }
    var dbpText by remember { mutableStateOf(existing?.admissionDiastolicBpMmHg?.toString() ?: "75") }
    var hrText by remember { mutableStateOf(existing?.admissionHeartRateBpm?.toString() ?: "72") }
    var nyha by remember { mutableStateOf(existing?.nyhaClass ?: NyhaClass.CLASS_II) }
    var nextRdvDays by remember { mutableStateOf("30") }

    var motifHpi by remember { mutableStateOf(existing?.hpiNarrative ?: "") }
    var diagnosesText by remember {
        mutableStateOf(existing?.allDiagnosisLabels?.joinToString(", ") ?: "")
    }
    var comorbiditiesText by remember {
        mutableStateOf(existing?.allComorbidityLabels?.joinToString(", ") ?: "")
    }
    var ecgText by remember {
        mutableStateOf(
            existingChart?.let { GeminiPatientClinicalAssistant.extractSmartEcgFromChart(it).first }
                ?: "Rythme régulier sinusal, axe normal, PR constant, QRS fins, sans trouble de la repolarisation."
        )
    }
    var medsText by remember {
        mutableStateOf(
            existingChart?.let { chart ->
                GeminiPatientClinicalAssistant.collectActiveMedications(chart)
                    .joinToString("\n") { "${it.drugName} : ${it.doseAndRoute}" }
            } ?: ""
        )
    }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.93f),
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.background,
            border = BorderStroke(1.dp, cardioColors.cardBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(cardioColors.headerGradientStart, cardioColors.headerGradientEnd)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (existing == null) "🚶 Nouvelle Consultation Ambulatoire" else "✏️ Modifier Consultation Ambulatoire",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Consultation Externe • CHU Hassani Abdelkader Sidi Bel-Abbès",
                                color = Color(0xFF2DD4BF),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "1. Type de Consultation Externe :",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colorScheme.secondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AmbulatoryConsultationCategory.entries.filter { it != AmbulatoryConsultationCategory.ALL }.forEach { cat ->
                            FilterChip(
                                selected = consultType == cat,
                                onClick = { consultType = cat },
                                label = { Text(cat.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cat.badgeColor,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Text(
                        "2. Identité & Constantes du Jour :",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colorScheme.secondary
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nom & Prénom du Patient *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it },
                            label = { Text("Âge (ans)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Poids (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = sex == BiologicalSex.MALE,
                            onClick = { sex = BiologicalSex.MALE },
                            label = { Text("Homme") },
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        FilterChip(
                            selected = sex == BiologicalSex.FEMALE,
                            onClick = { sex = BiologicalSex.FEMALE },
                            label = { Text("Femme") },
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sbpText,
                            onValueChange = { sbpText = it },
                            label = { Text("PAS (mmHg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dbpText,
                            onValueChange = { dbpText = it },
                            label = { Text("PAD (mmHg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hrText,
                            onValueChange = { hrText = it },
                            label = { Text("FC (bpm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nextRdvDays,
                            onValueChange = { nextRdvDays = it },
                            label = { Text("RDV (jours)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Stade NYHA :",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                        NyhaClass.entries.forEach { n ->
                            FilterChip(
                                selected = nyha == n,
                                onClick = { nyha = n },
                                label = { Text("NYHA ${n.grade}", fontSize = 11.5.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = physician,
                        onValueChange = { physician = it },
                        label = { Text("Médecin Consultant") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = diagnosesText,
                        onValueChange = { diagnosesText = it },
                        label = { Text("Diagnostics Retenus (séparés par virgule, ex: IC à FEVG réduite, HTA, Stent IVA)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = comorbiditiesText,
                        onValueChange = { comorbiditiesText = it },
                        label = { Text("Antécédents & Facteurs de Risque (ex: HTA, Diabète Type 2, Tabac sevré)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = motifHpi,
                        onValueChange = { motifHpi = it },
                        label = { Text("Motif de Consultation, Tolérance Fonctionnelle & Examen Clinique") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Intelligent ECG Quick Composer
                    Text(
                        "3. Électrocardiogramme (ECG) de Consultation :",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = cardioColors.warning
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "Rythme régulier sinusal, PR constant, QRS fins",
                            "Fibrillation atriale permanente bien ralentie",
                            "BBG complet à QRS larges",
                            "BBD complet",
                            "HVG électrique (Sokolow > 35 mm)",
                            "Ondes Q de nécrose séquellaires",
                            "Ondes T négatives ischémiques",
                            "Rythme électro-entraîné sous stimulateur cardiaque"
                        ).forEach { preset ->
                            Surface(
                                modifier = Modifier.clickable { ecgText = preset },
                                color = cardioColors.warningContainer,
                                border = BorderStroke(1.dp, cardioColors.warning.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "+ $preset",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cardioColors.warning,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = ecgText,
                        onValueChange = { ecgText = it },
                        label = { Text("Interprétation ECG du jour") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Outpatient Prescription Quick Composer
                    Text(
                        "4. Ordonnance Ambulatoire / Traitement en Cours :",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = cardioColors.stable
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "Entresto 49/51 mg : 1 cp x 2/j",
                            "Forxiga (Dapagliflozine) 10 mg : 1 cp/j",
                            "Jardiance (Empagliflozine) 10 mg : 1 cp/j",
                            "Bisoprolol 5 mg : 1 cp le matin",
                            "Lasilix (Furosémide) 40 mg : 1 cp le matin",
                            "Aldactone (Spironolactone) 25 mg : 1 cp à midi",
                            "Kardégic 75 mg : 1 sachet à midi",
                            "Brilique 90 mg : 1 cp x 2/j",
                            "Plavix 75 mg : 1 cp/j",
                            "Tahor (Atorvastatine) 80 mg : 1 cp le soir",
                            "Eliquis 5 mg : 1 cp x 2/j",
                            "Sintrom 4 mg : selon INR"
                        ).forEach { medPreset ->
                            Surface(
                                modifier = Modifier.clickable {
                                    medsText = if (medsText.isBlank()) medPreset else "$medsText\n$medPreset"
                                },
                                color = cardioColors.stableContainer,
                                border = BorderStroke(1.dp, cardioColors.stable.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "+ ${medPreset.substringBefore(" :")}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cardioColors.stable,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = medsText,
                        onValueChange = { medsText = it },
                        label = { Text("Médicaments & Posologies (1 par ligne)") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(color = cardioColors.cardBorder)

                // Bottom Save Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colorScheme.surface)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, cardioColors.cardBorder),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Annuler")
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) return@Button
                            val rdvDaysInt = nextRdvDays.toIntOrNull() ?: 30
                            val nextRdvMillis = System.currentTimeMillis() + (rdvDaysInt * 86_400_000L)
                            val customDxList = diagnosesText.split(",", ";", "\n").map { it.trim() }.filter { it.isNotBlank() }
                            val customComorbList = comorbiditiesText.split(",", ";", "\n").map { it.trim() }.filter { it.isNotBlank() }

                            val savedPatient = (existing ?: PatientEntity(
                                patientId = "AMB-${UUID.randomUUID().toString().take(6).uppercase()}",
                                nameOrInitials = name.trim(),
                                age = ageText.toIntOrNull() ?: 60,
                                sex = sex,
                                weightKg = weightText.toFloatOrNull() ?: 75f,
                                contactNextOfKin = "",
                                roomNumber = "CONSULTATION",
                                bedNumber = consultType.code,
                                admissionEpochMillis = System.currentTimeMillis(),
                                expectedDischargeEpochMillis = nextRdvMillis,
                                attendingPhysician = physician.trim().ifBlank { "Dr. Messal" },
                                status = PatientWardStatus.STABLE,
                                primaryDiagnoses = emptyList(),
                                comorbidities = emptyList(),
                                symptomOnsetEpochMillis = null,
                                chestPainCharacteristics = "",
                                hpiNarrative = motifHpi.trim(),
                                nyhaClass = nyha,
                                ccsGrade = CcsAnginaGrade.GRADE_0,
                                killipClass = KillipClass.CLASS_I,
                                forresterSubset = ForresterSubset.SUBSET_I
                            )).copy(
                                nameOrInitials = name.trim(),
                                age = ageText.toIntOrNull() ?: 60,
                                sex = sex,
                                weightKg = weightText.toFloatOrNull() ?: 75f,
                                roomNumber = "CONSULTATION",
                                bedNumber = consultType.code,
                                customStatusLabel = "AMB:${consultType.code}",
                                expectedDischargeEpochMillis = nextRdvMillis,
                                attendingPhysician = physician.trim().ifBlank { "Dr. Messal" },
                                admissionSystolicBpMmHg = sbpText.toIntOrNull() ?: 125,
                                admissionDiastolicBpMmHg = dbpText.toIntOrNull() ?: 75,
                                admissionHeartRateBpm = hrText.toIntOrNull() ?: 72,
                                nyhaClass = nyha,
                                hpiNarrative = motifHpi.trim(),
                                customDiagnoses = customDxList,
                                customComorbidities = customComorbList,
                                customFunctionalNote = "[ECG Admission] : ${ecgText.trim()}"
                            )
                            onSave(savedPatient, ecgText.trim(), medsText.trim())
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.secondary,
                            contentColor = colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("💾 Enregistrer la Consultation", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
