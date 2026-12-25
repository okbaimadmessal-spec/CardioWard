package com.cardioward.local.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Science
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Brush
import com.cardioward.local.data.local.entity.LocalAttachment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.DrugClassCategory
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.HandoffTodoItem
import com.cardioward.local.data.local.entity.InpatientMedicationOrder
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PotassiumAlertState
import com.cardioward.local.domain.calculator.ClinicalCalculators
import com.cardioward.local.domain.calculator.EscCvRiskCategory
import com.cardioward.local.ui.theme.AcuityChip
import com.cardioward.local.ui.theme.CardioCard
import com.cardioward.local.ui.theme.CardioEmptyState
import com.cardioward.local.ui.theme.CardioStatusPill
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import com.cardioward.local.ui.theme.ConfirmDialog
import com.cardioward.local.ui.theme.EcgTraceCanvas
import com.cardioward.local.ui.theme.LabFlag
import com.cardioward.local.ui.theme.LabRow
import com.cardioward.local.ui.theme.MiniAnalyteChart
import com.cardioward.local.ui.theme.PrototypeHeaderBar
import com.cardioward.local.ui.theme.VitalRow
import com.cardioward.local.ui.theme.toStatusTone
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/** Every write action available on a patient chart (bound to the current patient by the caller). */
class PatientChartActions(
    val onBack: () -> Unit,
    val onSavePatient: (PatientEntity) -> Unit,
    val onDeletePatient: () -> Unit,
    val onSetDischarged: (Boolean) -> Unit,
    val onSaveLab: (LabResultEntity) -> Unit,
    val onDeleteLab: (String) -> Unit,
    val onSaveEcho: (EchoReportEntity) -> Unit,
    val onDeleteEcho: (String) -> Unit,
    val onAddNote: (author: String, s: String, o: String, a: String, p: String) -> Unit,
    val onUpdateNote: (ClinicalNoteEntity) -> Unit,
    val onDeleteNote: (ClinicalNoteEntity) -> Unit,
    val onUpsertMedication: (InpatientMedicationOrder) -> Unit,
    val onDeleteMedication: (String) -> Unit,
    val onAddTodo: (HandoffTodoItem) -> Unit,
    val onToggleTodo: (String) -> Unit,
    val onDeleteTodo: (String) -> Unit,
    val onExportPdf: () -> Unit,
    val onAddAttachment: (LocalAttachment) -> Unit = {},
    val onDeleteAttachment: (String) -> Unit = {},
    val onOpenGeminiExtractor: (java.io.File?) -> Unit = {}
)

enum class PatientDetailTab(val title: String) {
    OVERVIEW("Aperçu"),
    LABS("Examens"),
    ECHO("Écho-ECG"),
    MEDS_TASKS("Traitement"),
    NOTES("Notes")
}

private enum class PatientSecondaryOverlay {
    NONE,
    HISTORY,
    ECHO_CARDIOPATHY,
    CALCULATORS
}

private data class ConfirmRequest(
    val title: String,
    val message: String,
    val confirmLabel: String,
    val onConfirm: () -> Unit
)

private val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.FRANCE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailScaffold(
    chart: PatientCompleteChart,
    actions: PatientChartActions,
    message: String?,
    onDismissMessage: () -> Unit,
    initialTab: Int = 0
) {
    val patient = chart.patient
    val tabs = PatientDetailTab.entries
    var selectedTab by remember(patient.patientId, initialTab) {
        mutableIntStateOf(initialTab.coerceIn(0, tabs.lastIndex))
    }
    var secondaryOverlay by remember { mutableStateOf(PatientSecondaryOverlay.NONE) }

    var editingPatient by remember { mutableStateOf(false) }
    var labDialogOpen by remember { mutableStateOf(false) }
    var labBeingEdited by remember { mutableStateOf<LabResultEntity?>(null) }
    var echoEditorOpen by remember { mutableStateOf(false) }
    var echoBeingEdited by remember { mutableStateOf<EchoReportEntity?>(null) }
    var medDialogOpen by remember { mutableStateOf(false) }
    var medBeingEdited by remember { mutableStateOf<InpatientMedicationOrder?>(null) }
    var taskDialogOpen by remember { mutableStateOf(false) }
    var noteBeingEdited by remember { mutableStateOf<ClinicalNoteEntity?>(null) }
    var confirm by remember { mutableStateOf<ConfirmRequest?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var geminiAssistantDialogMode by remember { mutableStateOf<String?>(null) }
    var chuReportDialogOpen by remember { mutableStateOf(false) }

    val openNewLab = { labBeingEdited = null; labDialogOpen = true }
    val openNewEcho = {
        echoBeingEdited = null
        echoEditorOpen = true
        selectedTab = PatientDetailTab.ECHO.ordinal
    }
    val openNewMed = { medBeingEdited = null; medDialogOpen = true }
    val askDeletePatient = {
        confirm = ConfirmRequest(
            title = "Supprimer le patient ?",
            message = "${patient.nameOrInitials} ainsi que TOUS ses bilans biologiques, comptes-rendus d'échographie, observations et traitements seront définitivement supprimés.",
            confirmLabel = "Supprimer définitivement",
            onConfirm = actions.onDeletePatient
        )
    }

    if (editingPatient) {
        PatientFormScreen(
            existingPatient = patient,
            onSavePatient = { updated ->
                actions.onSavePatient(updated)
                editingPatient = false
            },
            onCancel = { editingPatient = false }
        )
        return
    }

    // System back button: close secondary overlay or echo editor first, otherwise return to ward board.
    BackHandler(enabled = secondaryOverlay != PatientSecondaryOverlay.NONE) {
        secondaryOverlay = PatientSecondaryOverlay.NONE
    }
    BackHandler(enabled = secondaryOverlay == PatientSecondaryOverlay.NONE && echoEditorOpen) {
        echoEditorOpen = false; echoBeingEdited = null
    }
    BackHandler(enabled = secondaryOverlay == PatientSecondaryOverlay.NONE && !echoEditorOpen) {
        actions.onBack()
    }

    // ---- Dialogs ----
    confirm?.let { req ->
        ConfirmDangerDialog(
            title = req.title,
            message = req.message,
            confirmLabel = req.confirmLabel,
            onConfirm = { req.onConfirm(); confirm = null },
            onDismiss = { confirm = null }
        )
    }
    if (labDialogOpen) {
        LabEntryDialog(
            patient = patient,
            existingLab = labBeingEdited,
            onSaveLab = { actions.onSaveLab(it) },
            onDismiss = { labDialogOpen = false; labBeingEdited = null },
            onAddPhotoAttachment = actions.onAddAttachment,
            onDeletePhotoAttachment = actions.onDeleteAttachment,
            onExtractFromPhotoWithGemini = { file ->
                labDialogOpen = false
                actions.onOpenGeminiExtractor(file)
            }
        )
    }
    if (medDialogOpen) {
        MedicationDialog(
            existing = medBeingEdited,
            onSave = { actions.onUpsertMedication(it); medDialogOpen = false; medBeingEdited = null },
            onDismiss = { medDialogOpen = false; medBeingEdited = null }
        )
    }
    if (taskDialogOpen) {
        AddHandoffTaskDialog(
            onAddTask = { actions.onAddTodo(it); taskDialogOpen = false },
            onDismiss = { taskDialogOpen = false }
        )
    }
    noteBeingEdited?.let { note ->
        EditNoteDialog(
            note = note,
            onSave = { actions.onUpdateNote(it); noteBeingEdited = null },
            onDismiss = { noteBeingEdited = null }
        )
    }
    geminiAssistantDialogMode?.let { mode ->
        GeminiPatientAssistantDialog(
            chart = chart,
            initialMode = mode,
            onDismiss = { geminiAssistantDialogMode = null },
            onSaveNoteToChart = { savedNote ->
                actions.onAddNote(
                    savedNote.authorPhysician,
                    savedNote.subjective,
                    savedNote.objective,
                    savedNote.assessment,
                    savedNote.plan
                )
            }
        )
    }
    if (chuReportDialogOpen) {
        ChuSbaReportGeneratorDialog(
            chart = chart,
            onSaveNoteToChart = { savedNote ->
                actions.onAddNote(
                    savedNote.authorPhysician,
                    savedNote.subjective,
                    savedNote.objective,
                    savedNote.assessment,
                    savedNote.plan
                )
            },
            onDismiss = { chuReportDialogOpen = false }
        )
    }

    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val statusTone = when {
        patient.isDischarged -> CardioStatusTone.NEUTRAL
        patient.status == PatientWardStatus.CRITICAL -> CardioStatusTone.CRITICAL
        patient.status == PatientWardStatus.PRE_CATH -> CardioStatusTone.WARNING
        patient.status == PatientWardStatus.POST_INTERVENTION -> CardioStatusTone.INFO
        patient.status == PatientWardStatus.PLANNED_DISCHARGE -> CardioStatusTone.SECONDARY
        else -> CardioStatusTone.STABLE
    }

    val bedLabel = patient.bedNumber.trim().ifBlank { patient.roomNumber.trim() }.ifBlank { "Lit —" }
    val headerTitle = "$bedLabel · ${patient.nameOrInitials}"
    val headerSubtitle = "${patient.age} ans — ${patient.allDiagnosisLabels.firstOrNull() ?: patient.effectiveStatusLabel}"

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            PrototypeHeaderBar(
                title = if (secondaryOverlay == PatientSecondaryOverlay.NONE) headerTitle else when (secondaryOverlay) {
                    PatientSecondaryOverlay.HISTORY -> "Diagnostics & HDM"
                    PatientSecondaryOverlay.ECHO_CARDIOPATHY -> "Guides & Scores Écho"
                    PatientSecondaryOverlay.CALCULATORS -> "Scores & Calculateurs"
                    PatientSecondaryOverlay.NONE -> headerTitle
                },
                subtitle = headerSubtitle,
                onBack = {
                    when {
                        secondaryOverlay != PatientSecondaryOverlay.NONE -> secondaryOverlay = PatientSecondaryOverlay.NONE
                        echoEditorOpen -> { echoEditorOpen = false; echoBeingEdited = null }
                        else -> actions.onBack()
                    }
                },
                extraActions = {
                    Box {
                        IconButton(
                            onClick = { menuOpen = true },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Plus d'actions", tint = Color.White)
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Conduite à Tenir / Avis IA (Gemini)") },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = colorScheme.primary) },
                                onClick = { menuOpen = false; geminiAssistantDialogMode = "MANAGEMENT" }
                            )
                            DropdownMenuItem(
                                text = { Text("Analyse Bio / Écho / ECG (Gemini)") },
                                leadingIcon = { Icon(Icons.Default.Science, null, tint = extendedColors.info) },
                                onClick = { menuOpen = false; geminiAssistantDialogMode = "ANALYSIS" }
                            )
                            DropdownMenuItem(
                                text = { Text("Rapport CHU SBA (Word / PDF)") },
                                leadingIcon = { Icon(Icons.Default.Description, null, tint = colorScheme.primary) },
                                onClick = { menuOpen = false; chuReportDialogOpen = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Scanner / Extraire Document IA") },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, null, tint = colorScheme.primary) },
                                onClick = { menuOpen = false; actions.onOpenGeminiExtractor(null) }
                            )
                            HorizontalDivider(color = extendedColors.cardBorder)
                            DropdownMenuItem(
                                text = { Text("Diagnostics & HDM complets") },
                                leadingIcon = { Icon(Icons.Default.Description, null) },
                                onClick = { menuOpen = false; secondaryOverlay = PatientSecondaryOverlay.HISTORY }
                            )
                            DropdownMenuItem(
                                text = { Text("Guides & Scores Écho") },
                                leadingIcon = { Icon(Icons.Default.MonitorHeart, null) },
                                onClick = { menuOpen = false; secondaryOverlay = PatientSecondaryOverlay.ECHO_CARDIOPATHY }
                            )
                            DropdownMenuItem(
                                text = { Text("Scores (GRACE, CHA₂DS₂, RCP)") },
                                leadingIcon = { Icon(Icons.Default.CheckCircle, null) },
                                onClick = { menuOpen = false; secondaryOverlay = PatientSecondaryOverlay.CALCULATORS }
                            )
                            HorizontalDivider(color = extendedColors.cardBorder)
                            DropdownMenuItem(
                                text = { Text("Modifier le patient") },
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                onClick = { menuOpen = false; editingPatient = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Exporter compte-rendu PDF") },
                                leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                                onClick = { menuOpen = false; actions.onExportPdf() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (patient.isDischarged) "Réadmettre dans le service" else "Sortie du patient") },
                                leadingIcon = { Icon(if (patient.isDischarged) Icons.Default.Replay else Icons.Default.ExitToApp, null) },
                                onClick = { menuOpen = false; actions.onSetDischarged(!patient.isDischarged) }
                            )
                            HorizontalDivider(color = extendedColors.cardBorder)
                            DropdownMenuItem(
                                text = { Text("Supprimer le patient", color = extendedColors.critical, fontWeight = FontWeight.Bold) },
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = extendedColors.critical) },
                                onClick = { menuOpen = false; askDeletePatient() }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
        ) {
            if (secondaryOverlay == PatientSecondaryOverlay.NONE) {
                // 5 Pill Tabs matching Image 03: Aperçu / Examens / Écho-ECG / Traitement / Notes
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedTab == index
                        Surface(
                            onClick = {
                                echoEditorOpen = false
                                selectedTab = index
                            },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) colorScheme.primary else colorScheme.surface,
                            border = if (isSelected) null else BorderStroke(1.dp, extendedColors.cardBorder),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ),
                                    color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            message?.let {
                Box(Modifier.padding(horizontal = 16.dp)) { MessageBanner(message = it, onDismiss = onDismissMessage) }
            }

            when (secondaryOverlay) {
                PatientSecondaryOverlay.HISTORY -> {
                    HistoryTab(chart = chart, onEdit = { editingPatient = true })
                }
                PatientSecondaryOverlay.ECHO_CARDIOPATHY -> {
                    TabColumn { EchoCardiopathyGuideContent() }
                }
                PatientSecondaryOverlay.CALCULATORS -> {
                    CalculatorsTab(
                        chart = chart,
                        onSaveToChart = { updatedPatient, updatedLab ->
                            actions.onSavePatient(updatedPatient)
                            actions.onSaveLab(updatedLab)
                        }
                    )
                }
                PatientSecondaryOverlay.NONE -> when (tabs[selectedTab]) {
                    PatientDetailTab.OVERVIEW -> OverviewTab(
                        chart = chart,
                        onEditPatient = { editingPatient = true },
                        onAddLab = openNewLab,
                        onAddEcho = openNewEcho,
                        onAddNote = { selectedTab = PatientDetailTab.NOTES.ordinal },
                        onAddMedication = openNewMed,
                        onAddTask = { taskDialogOpen = true },
                        onToggleTask = actions.onToggleTodo,
                        onOpenEchoTab = { selectedTab = PatientDetailTab.ECHO.ordinal },
                        onOpenHistory = { secondaryOverlay = PatientSecondaryOverlay.HISTORY },
                        onOpenCalculators = { secondaryOverlay = PatientSecondaryOverlay.CALCULATORS },
                        onOpenGeminiExtractor = { actions.onOpenGeminiExtractor(it) },
                        onAskGeminiManagement = { geminiAssistantDialogMode = "MANAGEMENT" },
                        onAskGeminiAnalysis = { geminiAssistantDialogMode = "ANALYSIS" },
                        onOpenChuReportGenerator = { chuReportDialogOpen = true },
                        onAddAttachment = actions.onAddAttachment,
                        onDeleteAttachment = actions.onDeleteAttachment,
                        onToggleDischarge = { actions.onSetDischarged(!patient.isDischarged) },
                        onDeletePatient = askDeletePatient
                    )

                    PatientDetailTab.LABS -> LabsTab(
                        patient = patient,
                        labResults = chart.labResults,
                        onAddLab = openNewLab,
                        onEditLab = { labBeingEdited = it; labDialogOpen = true },
                        onDeleteLab = { lab ->
                            confirm = ConfirmRequest(
                                title = "Supprimer ce bilan ?",
                                message = "Supprimer le bilan biologique prélevé le ${dateFmt.format(Date(lab.collectedAtEpochMillis))} ?",
                                confirmLabel = "Supprimer",
                                onConfirm = { actions.onDeleteLab(lab.labId) }
                            )
                        },
                        onAddAttachment = actions.onAddAttachment,
                        onDeleteAttachment = actions.onDeleteAttachment,
                        onOpenGeminiExtractor = actions.onOpenGeminiExtractor,
                        onAskGeminiAnalysis = { geminiAssistantDialogMode = "ANALYSIS" }
                    )

                    PatientDetailTab.ECHO -> {
                        if (echoEditorOpen) {
                            EchoInputScreen(
                                patientId = patient.patientId,
                                defaultOperator = patient.attendingPhysician,
                                existingReport = echoBeingEdited,
                                attachments = patient.attachments,
                                onAddPhotoAttachment = actions.onAddAttachment,
                                onDeletePhotoAttachment = actions.onDeleteAttachment,
                                onExtractFromPhotoWithGemini = { file ->
                                    echoEditorOpen = false
                                    actions.onOpenGeminiExtractor(file)
                                },
                                onSaveReport = {
                                    actions.onSaveEcho(it)
                                    echoEditorOpen = false
                                    echoBeingEdited = null
                                },
                                onCancel = { echoEditorOpen = false; echoBeingEdited = null }
                            )
                        } else {
                            EchoTab(
                                patient = patient,
                                echoReports = chart.echoReports,
                                clinicalNotes = chart.clinicalNotes,
                                onAddEcho = openNewEcho,
                                onOpenCardiopathyGuide = { secondaryOverlay = PatientSecondaryOverlay.ECHO_CARDIOPATHY },
                                onEditEcho = { echoBeingEdited = it; echoEditorOpen = true },
                                onDeleteEcho = { echo ->
                                    confirm = ConfirmRequest(
                                        title = "Supprimer ce compte-rendu d'échographie ?",
                                        message = "Supprimer l'examen (${echo.modality.label}) du ${dateFmt.format(Date(echo.examDateEpochMillis))} ?",
                                        confirmLabel = "Supprimer",
                                        onConfirm = { actions.onDeleteEcho(echo.echoId) }
                                    )
                                },
                                onAddAttachment = actions.onAddAttachment,
                                onDeleteAttachment = actions.onDeleteAttachment,
                                onOpenGeminiExtractor = actions.onOpenGeminiExtractor
                            )
                        }
                    }

                    PatientDetailTab.MEDS_TASKS -> MedsAndTasksTab(
                        chart = chart,
                        onAddTask = { taskDialogOpen = true },
                        onToggleTask = actions.onToggleTodo,
                        onDeleteTask = actions.onDeleteTodo,
                        onAddMedication = openNewMed,
                        onEditMedication = { medBeingEdited = it; medDialogOpen = true },
                        onToggleMedicationActive = { actions.onUpsertMedication(it.copy(isActive = !it.isActive)) },
                        onDeleteMedication = { med ->
                            confirm = ConfirmRequest(
                                title = "Retirer ce médicament ?",
                                message = "Retirer ${med.drugName} (${med.doseAndRoute}) de la liste des prescriptions ?",
                                confirmLabel = "Retirer",
                                onConfirm = { actions.onDeleteMedication(med.orderId) }
                            )
                        }
                    )

                    PatientDetailTab.NOTES -> NotesTab(
                        chart = chart,
                        onAddNote = actions.onAddNote,
                        onEditNote = { noteBeingEdited = it },
                        onDeleteNote = { note ->
                            confirm = ConfirmRequest(
                                title = "Supprimer l'observation ?",
                                message = "Supprimer l'observation rédigée le ${dateFmt.format(Date(note.timestampEpochMillis))} par ${note.authorPhysician} ?",
                                confirmLabel = "Supprimer",
                                onConfirm = { actions.onDeleteNote(note) }
                            )
                        }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Shared building blocks
// ---------------------------------------------------------------------------------------------

@Composable
private fun TabColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = {
            content()
            Spacer(Modifier.height(40.dp))
        }
    )
}

@Composable
private fun SectionCard(
    title: String,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val extendedColors = CardioTheme.colors
    CardioCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = extendedColors.cardBorder,
        shadowElevation = 1.dp,
        contentPadding = PaddingValues(15.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 18.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                headerAction?.invoke()
            }
            HorizontalDivider(color = extendedColors.cardBorder)
            content()
        }
    }
}

@Composable
private fun InfoLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.5.sp,
            color = CardioTheme.colors.subtleText,
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value,
            fontSize = 14.5.sp,
            color = valueColor,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BigAddButton(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EditDeleteRow(onEdit: () -> Unit, onDelete: () -> Unit) {
    val criticalColor = CardioTheme.colors.critical
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Modifier", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = criticalColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Supprimer", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = criticalColor)
        }
    }
}

private fun Float?.fmt(): String = when {
    this == null -> "—"
    this % 1f == 0f -> this.toInt().toString()
    else -> this.toString()
}

@Composable
private fun PatientHeaderVitalPill(label: String, value: String, accent: Color) {
    Surface(
        color = Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = value,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Overview
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OverviewTab(
    chart: PatientCompleteChart,
    onEditPatient: () -> Unit,
    onAddLab: () -> Unit,
    onAddEcho: () -> Unit,
    onAddNote: () -> Unit,
    onAddMedication: () -> Unit,
    onAddTask: () -> Unit,
    onToggleTask: (String) -> Unit,
    onOpenEchoTab: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCalculators: () -> Unit,
    onOpenGeminiExtractor: (java.io.File?) -> Unit,
    onAskGeminiManagement: () -> Unit,
    onAskGeminiAnalysis: () -> Unit,
    onOpenChuReportGenerator: () -> Unit,
    onAddAttachment: (LocalAttachment) -> Unit,
    onDeleteAttachment: (String) -> Unit,
    onToggleDischarge: () -> Unit,
    onDeletePatient: () -> Unit
) {
    val p = chart.patient
    val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
    val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
    val latestNote = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
    val todos = remember(chart) {
        val curr = latestNote?.handoffTodos.orEmpty()
        if (curr.isNotEmpty()) curr else GeminiPatientClinicalAssistant.collectHandoffTodos(chart)
    }
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    // Extract any allergy mentions from real patient data (comorbidities or notes) without fabricating data
    val allergyText = remember(p, chart.clinicalNotes) {
        val candidates = (p.customComorbidities + p.customFunctionalNote +
            chart.clinicalNotes.flatMap { listOf(it.subjective, it.objective, it.assessment) })
            .filter { it.contains("allerg", ignoreCase = true) }
        candidates.firstOrNull()?.trim()
    }

    val lastEcgSummary = remember(p, chart.clinicalNotes) {
        val ecgLine = chart.clinicalNotes
            .sortedByDescending { it.timestampEpochMillis }
            .flatMap { it.objective.lines() }
            .firstOrNull { it.contains("ECG", ignoreCase = true) }
            ?.removePrefix("[ECG Admission] :")
            ?.trim()
        when {
            !ecgLine.isNullOrBlank() -> ecgLine
            p.stSegmentDeviationOnEcg -> "Déviation du segment ST à l'admission (FC ${p.admissionHeartRateBpm} /min)"
            else -> "FC ${p.admissionHeartRateBpm} /min à l'admission"
        }
    }

    TabColumn {
        // 1. Red Allergies Banner (shown when allergy is recorded in real data, matching Image 03)
        if (!allergyText.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = extendedColors.criticalContainer,
                border = BorderStroke(1.5.dp, extendedColors.critical)
            ) {
                Text(
                    text = "ALLERGIES : $allergyText",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extendedColors.critical,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        // 2. Constantes 2x2 Grid Card (matching Image 03)
        CardioCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = "Constantes",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VitalRow(
                    label = "FC",
                    value = "${p.admissionHeartRateBpm} /min",
                    modifier = Modifier.weight(1f)
                )
                VitalRow(
                    label = "TA",
                    value = "${p.admissionSystolicBpMmHg}/${p.admissionDiastolicBpMmHg} mmHg",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VitalRow(
                    label = "Killip",
                    value = "Stade ${p.killipClass.grade}",
                    modifier = Modifier.weight(1f)
                )
                VitalRow(
                    label = "Poids",
                    value = "${p.weightKg.toInt()} kg",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Tâches du jour Checklist Card (matching Image 03)
        CardioCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tâches du jour",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colorScheme.onSurface
                )
                TextButton(
                    onClick = onAddTask,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ajouter", fontWeight = FontWeight.Bold)
                }
            }
            if (todos.isEmpty()) {
                Text(
                    text = "Aucune tâche planifiée pour aujourd'hui.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.subtleText
                )
            } else {
                todos.forEach { todo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = todo.isCompleted,
                            onCheckedChange = { onToggleTask(todo.id) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = todo.taskDescription,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (todo.isUrgent && !todo.isCompleted) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = when {
                                    todo.isCompleted -> extendedColors.subtleText
                                    todo.isUrgent -> extendedColors.critical
                                    else -> colorScheme.onSurface
                                },
                                textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                            )
                            if (todo.dueTimeFormatted.isNotBlank()) {
                                Text(
                                    text = todo.dueTimeFormatted,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.subtleText
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Dernière FEVG & Dernier ECG Summary Card (matching Image 03)
        CardioCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenEchoTab,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = latestEcho?.let { "Dernière FEVG : ${it.lvefPercent.toInt()} %" } ?: "Dernière FEVG : Non renseignée",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if ((latestEcho?.lvefPercent ?: 55f) < 40f) extendedColors.critical else colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Dernier ECG : $lastEcgSummary",
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.subtleText
            )
        }

        // 5. Clinical Actions & AI Tools (preserves 100% of existing quick actions, AI & CHU reports)
        SectionCard(title = "Actions cliniques & Outils IA") {
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAction("Bilan Bio", Icons.Default.Science, onAddLab, Modifier.weight(1f))
                QuickAction("Écho ETT/ETO", Icons.Default.MonitorHeart, onAddEcho, Modifier.weight(1f))
                QuickAction("Traitement", Icons.Default.Medication, onAddMedication, Modifier.weight(1f))
                QuickAction("Observation", Icons.Default.Description, onAddNote, Modifier.weight(1f))
                QuickAction("Diagnostics & HDM", Icons.Default.Description, onOpenHistory, Modifier.weight(1f))
                QuickAction("Scores & RCP", Icons.Default.CheckCircle, onOpenCalculators, Modifier.weight(1f))
                QuickAction("Conduite à Tenir IA", Icons.Default.AutoAwesome, onAskGeminiManagement, Modifier.weight(1f))
                QuickAction("Analyse Bio/Écho IA", Icons.Default.Science, onAskGeminiAnalysis, Modifier.weight(1f))
                QuickAction("Rapport CHU SBA", Icons.Default.Description, onOpenChuReportGenerator, Modifier.weight(1f))
                QuickAction("Scanner Doc IA", Icons.Default.AutoAwesome, { onOpenGeminiExtractor(null) }, Modifier.weight(1f))
            }
        }

        // 6. Identity & Clinical Summary
        SectionCard(
            title = "Identité & Localisation",
            headerAction = { TextButton(onClick = onEditPatient) { Text("Modifier", fontWeight = FontWeight.Bold) } }
        ) {
            InfoLine("Nom", p.nameOrInitials, bold = true)
            InfoLine("Âge / Sexe", "${p.age} ans, ${p.sex.label}")
            InfoLine("Chambre / Lit", "${p.roomNumber} · ${p.bedNumber}", bold = true)
            InfoLine("Cardiologue", p.attendingPhysician)
            InfoLine("Diagnostics", p.allDiagnosisLabels.joinToString(), valueColor = colorScheme.primary, bold = true)
            InfoLine("Admis le", dateFmt.format(Date(p.admissionEpochMillis)))
            InfoLine("Personne conf.", p.contactNextOfKin.ifBlank { "—" })
            InfoLine("ID Patient", p.patientId)
        }

        // 7. Documents & Ordonnances Photos
        MedicalPhotoSectionCard(
            title = "Documents & Ordonnances",
            subtitle = "",
            categoryPrefix = MedicalPhotoStorage.CATEGORY_DOC_PHOTO,
            defaultLabelPrefix = "Document Médical",
            attachments = p.attachments,
            accentColor = colorScheme.primary,
            onAddAttachment = onAddAttachment,
            onDeleteAttachment = onDeleteAttachment,
            onAnalyzePhotoWithGemini = onOpenGeminiExtractor
        )

        // 8. Discharge / Delete Actions
        SectionCard(title = "Sortie / Suppression du dossier") {
            OutlinedButton(
                onClick = onToggleDischarge,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(if (p.isDischarged) Icons.Default.Replay else Icons.Default.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (p.isDischarged) "Réadmettre dans le service" else "Sortie du patient (archive le dossier)", fontSize = 15.sp)
            }
            OutlinedButton(
                onClick = onDeletePatient,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                border = BorderStroke(1.dp, extendedColors.critical)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = extendedColors.critical)
                Spacer(Modifier.width(8.dp))
                Text("Supprimer définitivement le patient", color = extendedColors.critical, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 50.dp),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, CardioTheme.colors.cardBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------------------------------------------------------------------------------------------
// Diagnosis & history
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryTab(chart: PatientCompleteChart, onEdit: () -> Unit) {
    val p = chart.patient
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    TabColumn {
        BigAddButton("Modifier les diagnostics & l'anamnèse", Icons.Default.Edit, onEdit)

        SectionCard(title = "Diagnostics Principaux & Personnalisés") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                p.primaryDiagnoses.forEach { dx ->
                    Surface(
                        color = colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Text(
                            "${dx.displayName} (${dx.icdCode})",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                p.customDiagnoses.forEach { customDx ->
                    Surface(
                        color = colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, colorScheme.secondary.copy(alpha = 0.25f))
                    ) {
                        Text(
                            "$customDx (Perso)",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        SectionCard(title = "Comorbidités & Facteurs de Risque (IRC Stade ${p.baselineCkdStage})") {
            if (p.allComorbidityLabels.isEmpty()) {
                Text("Aucune enregistrée", fontSize = 15.sp, color = extendedColors.subtleText)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    p.allComorbidityLabels.forEach { label ->
                        Surface(
                            color = colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, extendedColors.cardBorder)
                        ) {
                            Text(
                                label,
                                fontSize = 14.5.sp,
                                color = colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        SectionCard(title = "Présentation Clinique & Histoire de la Maladie (HDM)") {
            Text("Douleur thoracique / Symptômes", fontSize = 13.sp, color = extendedColors.subtleText)
            Text(p.chestPainCharacteristics.ifBlank { "—" }, fontSize = 15.sp, color = colorScheme.onSurface)
            Text("Histoire de la maladie", fontSize = 13.sp, color = extendedColors.subtleText)
            Text(p.hpiNarrative.ifBlank { "—" }, fontSize = 15.sp, color = colorScheme.onSurface)
        }

        SectionCard(title = "Classification Fonctionnelle & Hémodynamique à l'Admission") {
            Text(p.nyhaClass.let { "NYHA ${it.description}" }, fontSize = 15.sp, color = colorScheme.onSurface)
            Text(p.ccsGrade.let { "CCS ${it.description}" }, fontSize = 15.sp, color = colorScheme.onSurface)
            Text(p.killipClass.let { "Killip ${it.description}" }, fontSize = 15.sp, color = colorScheme.onSurface)
            Text("Forrester ${p.forresterSubset.code} — ${p.forresterSubset.profile}", fontSize = 15.sp, color = colorScheme.onSurface)
            if (p.customFunctionalNote.isNotBlank()) {
                Text("Note : ${p.customFunctionalNote}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colorScheme.primary)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Labs (with Direct Photo Capture + Smart Non-Empty Biomarker Display)
// ---------------------------------------------------------------------------------------------

@Composable
private fun LabsTab(
    patient: PatientEntity,
    labResults: List<LabResultEntity>,
    onAddLab: () -> Unit,
    onEditLab: (LabResultEntity) -> Unit,
    onDeleteLab: (LabResultEntity) -> Unit,
    onAddAttachment: (LocalAttachment) -> Unit,
    onDeleteAttachment: (String) -> Unit,
    onOpenGeminiExtractor: (java.io.File?) -> Unit,
    onAskGeminiAnalysis: () -> Unit = {}
) {
    val chronological = remember(labResults) { labResults.sortedBy { it.collectedAtEpochMillis } }
    var showEmptyLabFields by remember { mutableStateOf(false) }
    var selectedAnalyteIdx by remember { mutableIntStateOf(0) }
    val analyteLabels = listOf("K+", "Créatinine", "Troponine", "NT-proBNP", "Hb")
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val latest = chronological.lastOrNull()
    val previous = chronological.dropLast(1).lastOrNull()

    fun trendArrow(cur: Float?, prev: Float?): String {
        if (cur == null || prev == null) return ""
        val d = cur - prev
        return when {
            d > 0.05f -> "↑"
            d < -0.05f -> "↓"
            else -> "→"
        }
    }

    TabColumn {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onAddLab,
                modifier = Modifier
                    .weight(1.2f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("+ Analyse", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onOpenGeminiExtractor(null) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, colorScheme.primary)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Scanner IA", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Featured Analyte Curve Card (matching Image 04)
        if (latest != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                analyteLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedAnalyteIdx == idx,
                        onClick = { selectedAnalyteIdx = idx },
                        label = { Text(label, fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(50)
                    )
                }
            }

            val series: List<Float> = when (selectedAnalyteIdx) {
                0 -> chronological.mapNotNull { it.potassiumMmolL }
                1 -> chronological.mapNotNull { it.serumCreatinineMgDl }
                2 -> chronological.mapNotNull { it.hsTroponinNgL }
                3 -> chronological.mapNotNull { it.ntProBnpPgMl }
                else -> chronological.mapNotNull { it.hemoglobinGDl }
            }
            val latestVal = series.lastOrNull()
            val prevVal = series.dropLast(1).lastOrNull()
            val (unit, refText, flag) = when (selectedAnalyteIdx) {
                0 -> Triple(
                    "mmol/L",
                    "3,5–5,0",
                    when {
                        latestVal == null -> LabFlag.NORMAL
                        latestVal >= 6.0f || latestVal < 3.0f -> LabFlag.CRITIQUE
                        latestVal > 5.0f -> LabFlag.HAUT
                        latestVal < 3.5f -> LabFlag.BAS
                        else -> LabFlag.NORMAL
                    }
                )
                1 -> Triple(
                    "mg/dL",
                    "0,6–1,2",
                    when {
                        latestVal == null -> LabFlag.NORMAL
                        latestVal >= 3.0f -> LabFlag.CRITIQUE
                        latestVal > 1.2f -> LabFlag.HAUT
                        else -> LabFlag.NORMAL
                    }
                )
                2 -> Triple(
                    "ng/L",
                    "< 14",
                    when {
                        latestVal == null -> LabFlag.NORMAL
                        latestVal >= 1000f -> LabFlag.CRITIQUE
                        latestVal > 14f -> LabFlag.HAUT
                        else -> LabFlag.NORMAL
                    }
                )
                3 -> Triple(
                    "pg/mL",
                    "< 300",
                    when {
                        latestVal == null -> LabFlag.NORMAL
                        latestVal >= 5000f -> LabFlag.CRITIQUE
                        latestVal > 300f -> LabFlag.HAUT
                        else -> LabFlag.NORMAL
                    }
                )
                else -> Triple(
                    "g/dL",
                    "12,0–16,5",
                    when {
                        latestVal == null -> LabFlag.NORMAL
                        latestVal < 8.0f -> LabFlag.CRITIQUE
                        latestVal < 12.0f -> LabFlag.BAS
                        else -> LabFlag.NORMAL
                    }
                )
            }
            val chartColor = when (flag) {
                LabFlag.CRITIQUE -> extendedColors.critical
                LabFlag.HAUT, LabFlag.BAS -> extendedColors.warning
                LabFlag.NORMAL -> colorScheme.primary
            }

            CardioCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${analyteLabels[selectedAnalyteIdx]} — ${latestVal?.fmt() ?: "—"} $unit",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = chartColor
                    )
                    AcuityChip(label = flag.label, tone = flag.toStatusTone())
                }
                val trendText = if (latestVal != null && prevVal != null) {
                    val dir = when {
                        latestVal > prevVal -> "en hausse"
                        latestVal < prevVal -> "en baisse"
                        else -> "stable"
                    }
                    " · $dir vs ${prevVal.fmt()}"
                } else ""
                Text(
                    text = "Réf. $refText · ${dateFmt.format(Date(latest.collectedAtEpochMillis))}$trendText",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.subtleText
                )
                Spacer(Modifier.height(10.dp))
                if (series.size >= 2) {
                    MiniAnalyteChart(
                        values = series,
                        lineColor = chartColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                } else {
                    Text(
                        text = "Ajoutez au moins 2 prélèvements pour afficher la courbe d'évolution.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.subtleText
                    )
                }
            }

            // Key LabRow summary cards matching Image 04
            val latestDate = dateFmt.format(Date(latest.collectedAtEpochMillis))
            latest.serumCreatinineMgDl?.let { v ->
                val f = when { v >= 3.0f -> LabFlag.CRITIQUE; v > 1.2f -> LabFlag.HAUT; else -> LabFlag.NORMAL }
                LabRow("Créatinine", "${v.fmt()} mg/dL", latestDate, "0,6–1,2", f, trendArrow(v, previous?.serumCreatinineMgDl))
            }
            latest.hsTroponinNgL?.let { v ->
                val f = when { v >= 1000f -> LabFlag.CRITIQUE; v > 14f -> LabFlag.HAUT; else -> LabFlag.NORMAL }
                LabRow("Troponine hs", "${v.toInt()} ng/L", latestDate, "< 14", f, trendArrow(v, previous?.hsTroponinNgL))
            }
            latest.ntProBnpPgMl?.let { v ->
                val f = when { v >= 5000f -> LabFlag.CRITIQUE; v > 300f -> LabFlag.HAUT; else -> LabFlag.NORMAL }
                LabRow("NT-proBNP", "${v.toInt()} pg/mL", latestDate, "< 300", f, trendArrow(v, previous?.ntProBnpPgMl))
            }
            latest.hemoglobinGDl?.let { v ->
                val f = when { v < 8.0f -> LabFlag.CRITIQUE; v < 12.0f -> LabFlag.BAS; else -> LabFlag.NORMAL }
                LabRow("Hémoglobine", "${v.fmt()} g/dL", latestDate, "12,0–16,5", f, trendArrow(v, previous?.hemoglobinGDl))
            }
            latest.sodiumMmolL?.let { v ->
                val f = when { v < 125f || v > 155f -> LabFlag.CRITIQUE; v < 135f -> LabFlag.BAS; v > 145f -> LabFlag.HAUT; else -> LabFlag.NORMAL }
                LabRow("Na+", "${v.toInt()} mmol/L", latestDate, "135–145", f, trendArrow(v, previous?.sodiumMmolL))
            }
        }

        Button(
            onClick = onAskGeminiAnalysis,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = extendedColors.infoContainer,
                contentColor = extendedColors.info
            )
        ) {
            Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Analyse & Cinétique Biologique IA", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        MedicalPhotoSectionCard(
            title = "Bilans Bio & Gaz du Sang (Photos)",
            subtitle = "",
            categoryPrefix = MedicalPhotoStorage.CATEGORY_LAB_PHOTO,
            defaultLabelPrefix = "Photo Bilan Bio",
            attachments = patient.attachments,
            accentColor = extendedColors.info,
            onAddAttachment = onAddAttachment,
            onDeleteAttachment = onDeleteAttachment,
            onAnalyzePhotoWithGemini = onOpenGeminiExtractor
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historique complet des prélèvements",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colorScheme.onSurface
            )
            FilterChip(
                selected = showEmptyLabFields,
                onClick = { showEmptyLabFields = !showEmptyLabFields },
                label = { Text(if (showEmptyLabFields) "Masquer vides" else "Voir tous (75)", fontSize = 12.sp) }
            )
        }

        if (chronological.isEmpty()) {
            CardioEmptyState(
                title = "Aucun bilan biologique",
                description = "Aucun bilan biologique chiffré enregistré.",
                icon = Icons.Default.Science,
                actionLabel = "Saisir Bilan Bio",
                onAction = onAddLab
            )
        }

        chronological.reversed().forEach { lab ->
            val kAlert = lab.potassiumAlertState
            val kTone = when (kAlert) {
                PotassiumAlertState.SEVERE_HYPOKALEMIA, PotassiumAlertState.SEVERE_HYPERKALEMIA -> CardioStatusTone.CRITICAL
                PotassiumAlertState.MILD_HYPOKALEMIA, PotassiumAlertState.MILD_HYPERKALEMIA -> CardioStatusTone.WARNING
                else -> CardioStatusTone.STABLE
            }
            SectionCard(title = "🧪 Prélèvement : ${dateFmt.format(Date(lab.collectedAtEpochMillis))}") {
                if (lab.potassiumMmolL != null || showEmptyLabFields) {
                    CardioStatusPill(
                        text = "K+ ${lab.potassiumMmolL.fmt()} mmol/L" + (kAlert?.let { "  •  ${it.label}" } ?: ""),
                        tone = kTone,
                        leadingDot = true
                    )
                }
                LabGroup(
                    "Biomarqueurs Cardiaques & Remodelage",
                    listOf(
                        "Troponine H0" to "${lab.hsTroponinNgL.fmt()} ng/L",
                        "Troponine H+3" to "${lab.troponinH3NgL.fmt()} ng/L",
                        "Delta Tropo" to (lab.troponinDeltaPercent?.let { "${"%+.0f".format(it)} %" } ?: "—"),
                        "NT-proBNP" to "${lab.ntProBnpPgMl.fmt()} pg/mL",
                        "BNP" to "${lab.bnpPgMl.fmt()} pg/mL",
                        "CK-MB" to "${lab.ckMbNgMl.fmt()} ng/mL",
                        "CPK Totale" to "${lab.cpkTotalUL.fmt()} U/L",
                        "Myoglobine" to "${lab.myoglobinNgMl.fmt()} ng/mL",
                        "Copeptine" to "${lab.copeptinPmolL.fmt()} pmol/L",
                        "sST2" to "${lab.sst2NgMl.fmt()} ng/mL",
                        "Galectine-3" to "${lab.galectin3NgMl.fmt()} ng/mL",
                        "Homocystéine" to "${lab.homocysteineUmolL.fmt()} µmol/L",
                        "LDH" to "${lab.ldhUL.fmt()} U/L"
                    ),
                    showEmpty = showEmptyLabFields
                )
                LabGroup(
                    "Fonction Rénale, Ionogramme Étendu & Urinaire",
                    listOf(
                        "Créatinine" to "${lab.serumCreatinineMgDl.fmt()} mg/dL",
                        "DFGe CKD-EPI" to "${lab.calculatedEgfrMlMin.fmt()} mL/min",
                        "Cockcroft" to "${lab.cockcroftClearanceMlMin.fmt()} mL/min",
                        "Cystatine C" to "${lab.cystatinCMgL.fmt()} mg/L",
                        "Urée/BUN" to "${lab.bunMgDl.fmt()} mg/dL",
                        "Na+" to "${lab.sodiumMmolL.fmt()} mmol/L",
                        "Cl-" to "${lab.chlorideMmolL.fmt()} mmol/L",
                        "Réserve Alc." to "${lab.bicarbonateVenousMmolL.fmt()} mmol/L",
                        "Trou Anion." to "${lab.anionGapMmolL.fmt()} mmol/L",
                        "Osmolalité" to "${lab.plasmaOsmolalityMosmKg.fmt()} mOsm/kg",
                        "Mg2+" to "${lab.magnesiumMgDl.fmt()} mg/dL",
                        "Ca2+" to "${lab.calciumMgDl.fmt()} mg/dL",
                        "Phos" to "${lab.phosphorusMgDl.fmt()} mg/dL",
                        "Ac. Urique" to "${lab.uricAcidMgDl.fmt()} mg/dL",
                        "RAC Urin." to "${lab.urineAcrMgG.fmt()} mg/g",
                        "Natriurèse" to "${lab.urineSodiumMmolL.fmt()} mmol/L",
                        "Kaliurèse" to "${lab.urinePotassiumMmolL.fmt()} mmol/L",
                        "FENa" to "${lab.fractionalExcretionNaPercent.fmt()} %",
                        "Protéinurie 24h" to "${lab.proteinuria24hG.fmt()} g"
                    ),
                    showEmpty = showEmptyLabFields
                )
                LabGroup(
                    "NFS, Hémostase & Thrombose",
                    listOf(
                        "Hb" to "${lab.hemoglobinGDl.fmt()} g/dL",
                        "Hte" to "${lab.hematocritPercent.fmt()} %",
                        "GB" to "${lab.wbcKUl.fmt()} G/L",
                        "Plaq" to "${lab.plateletsKUl.fmt()} G/L",
                        "INR" to lab.inr.fmt(),
                        "TP" to "${lab.ptSeconds.fmt()} s",
                        "TCA" to "${lab.apttSeconds.fmt()} s",
                        "Anti-Xa" to "${lab.antiXaUiMl.fmt()} UI/mL",
                        "D-Dimères" to "${lab.dDimerNgMl.fmt()} ng/mL",
                        "Fibrinogène" to "${lab.fibrinogenGL.fmt()} g/L",
                        "Monomères Fib." to "${lab.fibrinMonomersMgL.fmt()} mg/L",
                        "Antithrombine" to "${lab.antithrombinPercent.fmt()} %",
                        "Facteur V" to "${lab.factorVPercent.fmt()} %"
                    ),
                    showEmpty = showEmptyLabFields
                )
                LabGroup(
                    "Inflammation, Bilan Martial, Thyroïde & Surrénale",
                    listOf(
                        "CRP" to "${lab.crpMgL.fmt()} mg/L",
                        "VS" to "${lab.esrMmHr.fmt()} mm/h",
                        "PCT" to "${lab.procalcitoninNgMl.fmt()} ng/mL",
                        "Ferritine" to "${lab.ferritinNgMl.fmt()} ng/mL",
                        "CST" to "${lab.transferrinSatPercent.fmt()} %",
                        "Fer Sérique" to "${lab.serumIronMcgDl.fmt()} µg/dL",
                        "TSH" to "${lab.tshMiuL.fmt()} mUI/L",
                        "T4L" to "${lab.freeT4NgDl.fmt()} ng/dL",
                        "Cortisol" to "${lab.cortisolUgDl.fmt()} µg/dL"
                    ),
                    showEmpty = showEmptyLabFields
                )
                LabGroup(
                    "Métabolisme, Lipides Avancés, Foie & Nutrition",
                    listOf(
                        "Glycémie" to "${lab.fastingGlucoseMgDl.fmt()} mg/dL",
                        "HbA1c" to "${lab.hba1cPercent.fmt()} %",
                        "Chol. Total" to "${lab.totalCholesterolMgDl.fmt()} mg/dL",
                        "LDL-C" to "${lab.ldlCholesterolMgDl.fmt()} mg/dL",
                        "HDL-C" to "${lab.hdlCholesterolMgDl.fmt()} mg/dL",
                        "Non-HDL-C" to "${lab.nonHdlCholesterolMgDl.fmt()} mg/dL",
                        "TG" to "${lab.triglyceridesMgDl.fmt()} mg/dL",
                        "ApoB" to "${lab.apoBGdL.fmt()} g/L",
                        "Lp(a)" to "${lab.lpaMgDl.fmt()} mg/dL",
                        "ASAT" to "${lab.astUL.fmt()} U/L",
                        "ALAT" to "${lab.altUL.fmt()} U/L",
                        "GGT" to "${lab.ggtUL.fmt()} U/L",
                        "PAL" to "${lab.alkalinePhosphataseUL.fmt()} U/L",
                        "Bili. Totale" to "${lab.totalBilirubinMgDl.fmt()} mg/dL",
                        "Bili. Directe" to "${lab.directBilirubinMgDl.fmt()} mg/dL",
                        "Albumine" to "${lab.albuminGDl.fmt()} g/dL",
                        "Préalbumine" to "${lab.prealbuminGDl.fmt()} g/L"
                    ),
                    showEmpty = showEmptyLabFields
                )
                LabGroup(
                    "Gaz du Sang (GDS), SvO₂ & Oxygénation Tissulaire",
                    listOf(
                        "Lactates" to "${lab.lactateMmolL.fmt()} mmol/L",
                        "pH" to lab.arterialPh.fmt(),
                        "PaO₂" to "${lab.pao2MmHg.fmt()} mmHg",
                        "PaCO₂" to "${lab.paco2MmHg.fmt()} mmHg",
                        "HCO₃⁻" to "${lab.hco3MmolL.fmt()} mmol/L",
                        "Excès Base BE" to "${lab.baseExcessMmolL.fmt()} mmol/L",
                        "SaO₂" to "${lab.sao2Percent.fmt()} %",
                        "SvO₂/ScvO₂" to "${lab.svo2Percent.fmt()} %",
                        "HbCO" to "${lab.carboxyhemoglobinPercent.fmt()} %",
                        "MetHb" to "${lab.methemoglobinPercent.fmt()} %"
                    ),
                    showEmpty = showEmptyLabFields
                )
                if (lab.customLabs.isNotEmpty()) {
                    InfoLine("Autres Analyses", lab.customLabs.joinToString(" • "), valueColor = colorScheme.primary, bold = true)
                }
                EditDeleteRow(onEdit = { onEditLab(lab) }, onDelete = { onDeleteLab(lab) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabGroup(title: String, values: List<Pair<String, String>>, showEmpty: Boolean = false) {
    val visibleValues = if (showEmpty) values else values.filterNot { it.second.startsWith("—") }
    if (visibleValues.isEmpty()) return
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontSize = 12.sp, color = extendedColors.subtleText, fontWeight = FontWeight.ExtraBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            visibleValues.forEach { (k, v) ->
                val isEmpty = v.startsWith("—")
                Surface(
                    color = if (isEmpty) colorScheme.surfaceVariant.copy(alpha = 0.45f) else colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, extendedColors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "$k : ",
                            fontSize = 12.5.sp,
                            color = extendedColors.subtleText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            v,
                            fontSize = 13.sp,
                            color = if (isEmpty) extendedColors.subtleText else colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiBiomarkerTrendCanvas(
    labs: List<LabResultEntity>,
    troponinColor: Color,
    creatinineColor: Color,
    potassiumColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (labs.size < 2) return@Canvas

        fun drawNormalizedSeries(values: List<Float?>, strokeColor: Color) {
            val nonNull = values.filterNotNull()
            if (nonNull.size < 2) return
            val minV = (nonNull.minOrNull() ?: 0f) * 0.9f
            val maxV = (nonNull.maxOrNull() ?: 1f) * 1.1f
            val span = (maxV - minV).coerceAtLeast(0.01f)
            val path = Path()
            var started = false
            values.forEachIndexed { index, v ->
                if (v != null) {
                    val x = (index.toFloat() / (labs.size - 1).coerceAtLeast(1)) * w
                    val y = h - ((v - minV) / span) * h
                    if (!started) {
                        path.moveTo(x, y); started = true
                    } else {
                        path.lineTo(x, y)
                    }
                    drawCircle(color = strokeColor, radius = 5.dp.toPx(), center = Offset(x, y))
                }
            }
            drawPath(path = path, color = strokeColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }

        drawNormalizedSeries(labs.map { it.hsTroponinNgL }, troponinColor)
        drawNormalizedSeries(labs.map { it.serumCreatinineMgDl }, creatinineColor)
        drawNormalizedSeries(labs.map { it.potassiumMmolL }, potassiumColor)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(color, RoundedCornerShape(6.dp)))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ---------------------------------------------------------------------------------------------
// Echo (with Direct Photo Capture + Hemodynamic Cards)
// ---------------------------------------------------------------------------------------------

@Composable
private fun EchoTab(
    patient: PatientEntity,
    echoReports: List<EchoReportEntity>,
    clinicalNotes: List<ClinicalNoteEntity> = emptyList(),
    onAddEcho: () -> Unit,
    onOpenCardiopathyGuide: () -> Unit,
    onEditEcho: (EchoReportEntity) -> Unit,
    onDeleteEcho: (EchoReportEntity) -> Unit,
    onAddAttachment: (LocalAttachment) -> Unit,
    onDeleteAttachment: (String) -> Unit,
    onOpenGeminiExtractor: (java.io.File?) -> Unit
) {
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val latestEcho = echoReports.maxByOrNull { it.examDateEpochMillis }
    val ecgConclusion = remember(patient, clinicalNotes) {
        clinicalNotes
            .sortedByDescending { it.timestampEpochMillis }
            .flatMap { it.objective.lines() }
            .firstOrNull { it.contains("ECG", ignoreCase = true) }
            ?.removePrefix("[ECG Admission] :")
            ?.trim()
            ?.ifBlank { null }
            ?: if (patient.stSegmentDeviationOnEcg) "Déviation du segment ST signalée à l'admission" else "Aucune anomalie ST majeure enregistrée"
    }

    TabColumn {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onAddEcho,
                modifier = Modifier
                    .weight(1.2f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Saisir ETT / ETO", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { onOpenGeminiExtractor(null) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, colorScheme.primary)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Extraire IA", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Structured Échocardiographie Card (matching Image 05)
        if (latestEcho != null) {
            val valvulo = buildList {
                if (latestEcho.aorticStenosis.grade > 0) add("RAo ${latestEcho.aorticStenosis.label}")
                if (latestEcho.mitralRegurgitation.grade > 0) add("IM ${latestEcho.mitralRegurgitation.label}")
                if (latestEcho.tricuspidRegurgitation.grade > 0) add("IT ${latestEcho.tricuspidRegurgitation.label}")
                if (latestEcho.aorticRegurgitation.grade > 0) add("IAo ${latestEcho.aorticRegurgitation.label}")
            }.joinToString(" · ").ifBlank { "Aucune significative" }

            CardioCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "Échocardiographie",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = extendedColors.info
                )
                Spacer(Modifier.height(10.dp))
                InfoLine("FEVG", "${latestEcho.lvefPercent.toInt()} %", bold = true)
                HorizontalDivider(color = extendedColors.cardBorder)
                InfoLine("DTDVG", "${latestEcho.lveddMm.toInt()} mm", bold = true)
                HorizontalDivider(color = extendedColors.cardBorder)
                InfoLine("PAPS", latestEcho.estimatedPaspMmHg?.let { "${it.toInt()} mmHg" } ?: "—", bold = true)
                HorizontalDivider(color = extendedColors.cardBorder)
                InfoLine("Valvulopathie", valvulo, bold = true)
            }
        }

        // Structured ECG 12 dérivations Card with trace canvas (matching Image 05)
        CardioCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = "ECG 12 dérivations",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = extendedColors.info
            )
            Spacer(Modifier.height(8.dp))
            EcgTraceCanvas(
                lineColor = colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(vertical = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
            InfoLine("FC", "${patient.admissionHeartRateBpm} /min", bold = true)
            InfoLine("Segment ST", if (patient.stSegmentDeviationOnEcg) "Déviation ST présente" else "Isoélectrique / non signalé", bold = true)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Conclusion : $ecgConclusion",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurface
            )
        }

        // Original Documents & Photos below (Echo + ECG)
        MedicalPhotoSectionCard(
            title = "Tracés ECG 12 Dérivations (Photos)",
            subtitle = "",
            categoryPrefix = MedicalPhotoStorage.CATEGORY_ECG_PHOTO,
            defaultLabelPrefix = "ECG 12 Dérivations",
            attachments = patient.attachments,
            accentColor = extendedColors.warning,
            onAddAttachment = onAddAttachment,
            onDeleteAttachment = onDeleteAttachment,
            onAnalyzePhotoWithGemini = onOpenGeminiExtractor
        )

        MedicalPhotoSectionCard(
            title = "Échocardiographie ETT / ETO (Photos)",
            subtitle = "",
            categoryPrefix = MedicalPhotoStorage.CATEGORY_ECHO_PHOTO,
            defaultLabelPrefix = "Photo Échographie",
            attachments = patient.attachments,
            accentColor = colorScheme.primary,
            onAddAttachment = onAddAttachment,
            onDeleteAttachment = onDeleteAttachment,
            onAnalyzePhotoWithGemini = onOpenGeminiExtractor
        )

        OutlinedButton(
            onClick = onOpenCardiopathyGuide,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colorScheme.primary)
        ) {
            Icon(Icons.Default.MonitorHeart, contentDescription = null, tint = colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                "Guide Écho Cardiopathies (16 Algorithmes)",
                color = colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        if (echoReports.isEmpty()) {
            CardioEmptyState(
                title = "Aucune échocardiographie",
                description = "Aucun compte-rendu d'échocardiographie chiffré enregistré.",
                icon = Icons.Default.MonitorHeart,
                actionLabel = "Saisir ETT / ETO",
                onAction = onAddEcho
            )
        }

        echoReports.forEach { echo ->
            val lvefTone = when {
                echo.lvefPercent < 40f -> CardioStatusTone.CRITICAL
                echo.lvefPercent < 50f -> CardioStatusTone.WARNING
                else -> CardioStatusTone.STABLE
            }
            SectionCard(title = "🫀 ${echo.modality.label} • ${dateFmt.format(Date(echo.examDateEpochMillis))}") {
                CardioStatusPill(
                    text = "FEVG ${echo.lvefPercent.fmt()} %  (${echo.lvefMethod.label})",
                    tone = lvefTone,
                    leadingDot = true
                )
                InfoLine("Opérateur", "${echo.operatorName} • fenêtre ${echo.acousticWindow.label}")
                InfoLine("VG (mm)", "DTDVG ${echo.lveddMm.fmt()} • DTSVG ${echo.lvesdMm.fmt()} • SIVd ${echo.ivsdMm.fmt()} • PPd ${echo.lvpwdMm.fmt()}")
                InfoLine("Cinétique", echo.regionalWallMotion.entries.joinToString { "${it.key.label}: ${it.value.label}" })
                InfoLine("Diastole", "E/A ${echo.eaRatio.fmt()} • E/e' ${echo.eePrimeAverage.fmt()} • VOGi ${echo.laviMlM2.fmt()}")
                InfoLine("VD / PAPs", "TAPSE ${echo.tapseMm.fmt()} mm • PAPs ${echo.estimatedPaspMmHg.fmt()} mmHg")
                InfoLine("Valves", "RAo ${echo.aorticStenosis.label} • IM ${echo.mitralRegurgitation.label} • IT ${echo.tricuspidRegurgitation.label}")
                InfoLine(
                    "Péricarde",
                    "Épanchement ${echo.pericardialEffusionSizeMm.fmt()} mm" +
                        (if (echo.tamponadePhysiologyPresent) " • TAMPONNADE" else "") +
                        (if (echo.intracardiacThrombusDetected) " • THROMBUS" else "") +
                        (if (echo.vegetationDetected) " • VÉGÉTATION" else "")
                )
                if (echo.customFindings.isNotEmpty()) {
                    InfoLine("Autres constat.", echo.customFindings.joinToString(" • "), valueColor = colorScheme.primary, bold = true)
                }
                if (echo.summaryConclusion.isNotBlank()) {
                    Surface(
                        color = colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            echo.summaryConclusion,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                EditDeleteRow(onEdit = { onEditEcho(echo) }, onDelete = { onDeleteEcho(echo) })
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Notes
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotesTab(
    chart: PatientCompleteChart,
    onAddNote: (String, String, String, String, String) -> Unit,
    onEditNote: (ClinicalNoteEntity) -> Unit,
    onDeleteNote: (ClinicalNoteEntity) -> Unit
) {
    val soapTitles = listOf("Subjectif (S)", "Objectif (O)", "Synthèse (A)", "Plan (P)")
    var activeSoap by remember { mutableIntStateOf(0) }
    var author by remember(chart.patient.patientId) { mutableStateOf(chart.patient.attendingPhysician) }
    var s by remember { mutableStateOf("") }
    var o by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    var pl by remember { mutableStateOf("") }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                fun add(t: String) = if (t.isBlank()) spoken else "$t $spoken"
                when (activeSoap) {
                    0 -> s = add(s)
                    1 -> o = add(o)
                    2 -> a = add(a)
                    else -> pl = add(pl)
                }
            }
        }
    }

    val history = chart.clinicalNotes
        .filter { it.subjective.isNotBlank() || it.objective.isNotBlank() || it.assessment.isNotBlank() || it.plan.isNotBlank() }
        .sortedByDescending { it.timestampEpochMillis }

    TabColumn {
        SectionCard(title = "Rédiger une nouvelle observation médicale (SOAP)") {
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Médecin Rédacteur") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                soapTitles.forEachIndexed { idx, title ->
                    val hasText = when (idx) { 0 -> s; 1 -> o; 2 -> a; else -> pl }.isNotBlank()
                    FilterChip(
                        selected = activeSoap == idx,
                        onClick = { activeSoap = idx },
                        label = { Text(if (hasText) "$title ✓" else title, fontSize = 14.sp) }
                    )
                }
            }
            val current = when (activeSoap) { 0 -> s; 1 -> o; 2 -> a; else -> pl }
            OutlinedTextField(
                value = current,
                onValueChange = { v ->
                    when (activeSoap) { 0 -> s = v; 1 -> o = v; 2 -> a = v; else -> pl = v }
                },
                label = { Text(soapTitles[activeSoap]) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                textStyle = MaterialTheme.typography.bodyLarge
            )
            OutlinedButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Dicter ${soapTitles[activeSoap]}")
                    }
                    runCatching { speechLauncher.launch(intent) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Mic, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Dicter (reconnaissance vocale hors-ligne)")
            }
            val filled = listOf(s, o, a, pl).count { it.isNotBlank() }
            Text("$filled sur 4 rubriques renseignées", fontSize = 13.sp, color = CardioTheme.colors.subtleText)
            Button(
                onClick = {
                    onAddNote(author.ifBlank { chart.patient.attendingPhysician }, s.trim(), o.trim(), a.trim(), pl.trim())
                    s = ""; o = ""; a = ""; pl = ""; activeSoap = 0
                },
                enabled = filled > 0,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Enregistrer l'observation", fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text(
            "Historique des observations (${history.size})",
            fontSize = 16.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )
        if (history.isEmpty()) {
            CardioEmptyState(
                title = "Aucune observation",
                description = "Aucune observation enregistrée.",
                icon = Icons.Default.Description
            )
        }
        history.forEach { note ->
            SectionCard(title = "${dateFmt.format(Date(note.timestampEpochMillis))} • ${note.authorPhysician}") {
                SoapLine("S", note.subjective)
                SoapLine("O", note.objective)
                SoapLine("A", note.assessment)
                SoapLine("P", note.plan)
                EditDeleteRow(onEdit = { onEditNote(note) }, onDelete = { onDeleteNote(note) })
            }
        }
    }
}

@Composable
private fun SoapLine(letter: String, text: String) {
    if (text.isBlank()) return
    Row {
        Text("$letter:", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(26.dp))
        Text(text, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun EditNoteDialog(
    note: ClinicalNoteEntity,
    onSave: (ClinicalNoteEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var author by remember { mutableStateOf(note.authorPhysician) }
    var s by remember { mutableStateOf(note.subjective) }
    var o by remember { mutableStateOf(note.objective) }
    var a by remember { mutableStateOf(note.assessment) }
    var p by remember { mutableStateOf(note.plan) }
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Modifier l'observation médicale", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = colorScheme.onSurface)
                OutlinedTextField(author, { author = it }, label = { Text("Médecin Rédacteur") }, shape = MaterialTheme.shapes.small, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s, { s = it }, label = { Text("Subjectif (S)") }, shape = MaterialTheme.shapes.small, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(o, { o = it }, label = { Text("Objectif (O)") }, shape = MaterialTheme.shapes.small, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(a, { a = it }, label = { Text("Synthèse (A)") }, shape = MaterialTheme.shapes.small, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(p, { p = it }, label = { Text("Plan (P)") }, shape = MaterialTheme.shapes.small, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("Annuler") }
                    Button(
                        onClick = { onSave(note.copy(authorPhysician = author, subjective = s, objective = o, assessment = a, plan = p)) },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("Enregistrer", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Medications & handoff tasks
// ---------------------------------------------------------------------------------------------

@Composable
private fun MedsAndTasksTab(
    chart: PatientCompleteChart,
    onAddTask: () -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddMedication: () -> Unit,
    onEditMedication: (InpatientMedicationOrder) -> Unit,
    onToggleMedicationActive: (InpatientMedicationOrder) -> Unit,
    onDeleteMedication: (InpatientMedicationOrder) -> Unit
) {
    val current = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
    val todos = remember(chart) {
        val currTodos = current?.handoffTodos.orEmpty()
        if (currTodos.isNotEmpty()) currTodos else GeminiPatientClinicalAssistant.collectHandoffTodos(chart)
    }
    val meds = remember(chart) {
        val currMeds = current?.activeMedications.orEmpty()
        if (currMeds.isNotEmpty()) currMeds else GeminiPatientClinicalAssistant.collectActiveMedications(chart)
    }

    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    TabColumn {
        SectionCard(
            title = "Consignes de Garde & Relève",
            headerAction = {
                Button(
                    onClick = onAddTask,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ajouter", fontWeight = FontWeight.Bold)
                }
            }
        ) {
            if (todos.isEmpty()) Text("Aucune consigne. Appuyez sur « Ajouter » pour en créer une.", fontSize = 14.5.sp, color = extendedColors.subtleText)
            todos.forEach { todo ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = todo.isCompleted, onCheckedChange = { onToggleTask(todo.id) })
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = todo.taskDescription,
                            fontSize = 15.5.sp,
                            fontWeight = if (todo.isUrgent && !todo.isCompleted) FontWeight.ExtraBold else FontWeight.Medium,
                            color = when {
                                todo.isCompleted -> extendedColors.subtleText
                                todo.isUrgent -> extendedColors.critical
                                else -> colorScheme.onSurface
                            },
                            textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Échéance : ${todo.dueTimeFormatted}",
                                fontSize = 12.5.sp,
                                color = extendedColors.subtleText
                            )
                            if (todo.isUrgent && !todo.isCompleted) {
                                CardioStatusPill(text = "URGENT", tone = CardioStatusTone.CRITICAL, leadingDot = true)
                            }
                        }
                    }
                    IconButton(onClick = { onDeleteTask(todo.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Supprimer consigne", tint = extendedColors.critical)
                    }
                }
            }
        }

        SectionCard(
            title = "Prescriptions & Traitements (PSE IV / Per Os)",
            headerAction = {
                Button(
                    onClick = onAddMedication,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Prescrire / Perso", fontWeight = FontWeight.Bold)
                }
            }
        ) {
            if (meds.isEmpty()) Text("Aucun médicament prescrit. Appuyez sur « Prescrire / Perso » pour choisir parmi les 95+ médicaments IV/PO du livret cardiologique ou saisir un médicament libre.", fontSize = 14.5.sp, color = extendedColors.subtleText)
            meds.sortedBy { it.category.ordinal }.forEach { med ->
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            med.drugName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (med.isActive) colorScheme.onSurface else extendedColors.subtleText,
                            textDecoration = if (med.isActive) null else TextDecoration.LineThrough,
                            modifier = Modifier.weight(1f)
                        )
                        CardioStatusPill(
                            text = if (med.isActive) "ACTIF" else "ARRÊTÉ",
                            tone = if (med.isActive) CardioStatusTone.STABLE else CardioStatusTone.NEUTRAL,
                            leadingDot = med.isActive
                        )
                    }
                    Text(med.doseAndRoute, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = colorScheme.secondary)
                    Text(
                        buildString {
                            append(med.effectiveCategoryLabel)
                            med.lastDoseGivenEpochMillis?.let { append(" • dernière prise ${dateFmt.format(Date(it))}") }
                            med.totalDailyIvLoopDoseMg?.let { append(" • dose IV/24h ${it.fmt()} mg") }
                            med.infusionRateMcgKgMin?.let { append(" • ${it.fmt()} µg/kg/min") }
                            if (!med.isActive) append(" • ARRÊTÉ")
                        },
                        fontSize = 13.sp,
                        color = extendedColors.subtleText
                    )
                    if (med.notes.isNotBlank()) {
                        Text(
                            text = "Note : ${med.notes}",
                            fontSize = 13.sp,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { onToggleMedicationActive(med) }) {
                            Text(if (med.isActive) "Arrêter" else "Reprendre", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { onEditMedication(med) }) {
                            Text("Modifier", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { onDeleteMedication(med) }) {
                            Text("Supprimer", fontWeight = FontWeight.Bold, color = extendedColors.critical)
                        }
                    }
                    HorizontalDivider(color = extendedColors.cardBorder)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicationDialog(
    existing: InpatientMedicationOrder?,
    onSave: (InpatientMedicationOrder) -> Unit,
    onDismiss: () -> Unit
) {
    var drugName by remember { mutableStateOf(existing?.drugName ?: "") }
    var dose by remember { mutableStateOf(existing?.doseAndRoute ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: DrugClassCategory.ANTICOAGULANT_ANTIPLATELET) }
    var customCategoryLabel by remember { mutableStateOf(existing?.customCategoryLabel ?: "") }
    var loopDose by remember { mutableStateOf(existing?.totalDailyIvLoopDoseMg?.fmt()?.takeIf { it != "—" } ?: "") }
    var infusion by remember { mutableStateOf(existing?.infusionRateMcgKgMin?.fmt()?.takeIf { it != "—" } ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var doseGivenNow by remember { mutableStateOf(false) }

    var formularyRouteFilter by remember { mutableStateOf("Tous") }
    var formularyCategoryFilter by remember { mutableStateOf<DrugClassCategory?>(null) }
    var formularySearch by remember { mutableStateOf("") }
    var showFormularyBrowser by remember { mutableStateOf(existing == null) }

    val matchingPresets = remember(formularyRouteFilter, formularyCategoryFilter, formularySearch) {
        CardiologyFormulary.presets.filter { preset ->
            val matchesRoute = formularyRouteFilter == "Tous" || preset.routeType == formularyRouteFilter
            val matchesCategory = formularyCategoryFilter == null || preset.category == formularyCategoryFilter
            val matchesSearch = formularySearch.isBlank() ||
                preset.drugName.contains(formularySearch, ignoreCase = true) ||
                preset.doseAndRoute.contains(formularySearch, ignoreCase = true) ||
                preset.clinicalNote.contains(formularySearch, ignoreCase = true) ||
                preset.category.label.contains(formularySearch, ignoreCase = true)
            matchesRoute && matchesCategory && matchesSearch
        }
    }
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existing == null) "Prescrire un Médicament (Livret Cardiologie ou Saisie Libre)" else "Modifier la Prescription",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showFormularyBrowser = !showFormularyBrowser }) {
                        Text(
                            if (showFormularyBrowser) "Masquer Livret" else "Ouvrir Livret (${CardiologyFormulary.presets.size})",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // 1. Expandable IV & Oral Cardiology Dosage Library
                if (showFormularyBrowser) {
                    CardioCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        borderColor = extendedColors.cardBorder,
                        shape = MaterialTheme.shapes.medium,
                        shadowElevation = 0.dp,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "1. Livret Thérapeutique de Cardiologie (${matchingPresets.size} / ${CardiologyFormulary.presets.size} médicaments)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Tous", CardiologyFormulary.ROUTE_IV_SC, CardiologyFormulary.ROUTE_PO).forEach { route ->
                                    FilterChip(
                                        selected = formularyRouteFilter == route,
                                        onClick = { formularyRouteFilter = route },
                                        label = { Text(route, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = formularyCategoryFilter == null,
                                    onClick = { formularyCategoryFilter = null },
                                    label = { Text("Toutes les classes", fontSize = 11.sp) }
                                )
                                DrugClassCategory.entries.filter { it != DrugClassCategory.OTHER_CUSTOM }.forEach { cat ->
                                    FilterChip(
                                        selected = formularyCategoryFilter == cat,
                                        onClick = { formularyCategoryFilter = if (formularyCategoryFilter == cat) null else cat },
                                        label = { Text(cat.label, fontSize = 11.sp) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = formularySearch,
                                onValueChange = { formularySearch = it },
                                label = { Text("Rechercher (ex. Noradrénaline, Lasilix, Cordarone, Entresto, Brilique, Lovenox, Camzyos…)", fontSize = 12.sp) },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                matchingPresets.take(30).forEach { preset ->
                                    Surface(
                                        color = colorScheme.surface,
                                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 1.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = preset.drugName,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = colorScheme.onSurface
                                                )
                                                Text(
                                                    text = preset.doseAndRoute,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colorScheme.secondary
                                                )
                                                Text(
                                                    text = preset.clinicalNote,
                                                    fontSize = 11.sp,
                                                    color = extendedColors.subtleText
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Button(
                                                onClick = {
                                                    drugName = preset.drugName
                                                    dose = preset.doseAndRoute
                                                    category = preset.category
                                                    preset.defaultIvLoopMg?.let { loopDose = it.fmt() }
                                                    preset.defaultInfusionMcgKgMin?.let { infusion = it.fmt() }
                                                    notes = preset.clinicalNote
                                                },
                                                shape = MaterialTheme.shapes.small,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colorScheme.secondary,
                                                    contentColor = colorScheme.onSecondary
                                                )
                                            ) {
                                                Text("Choisir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Free-Space Medication Input / Customization
                Text(
                    text = "2. Saisie Libre du Médicament & Personnalisation de la Posologie",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface
                )
                OutlinedTextField(
                    value = drugName,
                    onValueChange = { drugName = it },
                    label = { Text("Nom du Médicament (DCI / Nom commercial ou saisie libre) *") },
                    placeholder = { Text("ex. Noradrénaline IVSE, Apixaban (Eliquis), ou tout autre médicament") },
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dose,
                    onValueChange = { dose = it },
                    label = { Text("Posologie, Dilution PSE & Voie d'administration (Saisie libre)") },
                    placeholder = { Text("ex. 0.1 µg/kg/min IVSE, 40 mg IVD ×2/j, ou 5 mg PO ×2/j") },
                    shape = MaterialTheme.shapes.small,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Classe Thérapeutique (Choisir ou « Autre / Classe Personnalisée »)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = extendedColors.subtleText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DrugClassCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, fontSize = 12.sp) }
                        )
                    }
                }
                if (category == DrugClassCategory.OTHER_CUSTOM || customCategoryLabel.isNotBlank()) {
                    OutlinedTextField(
                        value = customCategoryLabel,
                        onValueChange = { customCategoryLabel = it },
                        label = { Text("Classe Thérapeutique Personnalisée (saisie libre)") },
                        placeholder = { Text("ex. Antibiotique, IPP, Chélateur du K+, Anti-ischémique") },
                        shape = MaterialTheme.shapes.small,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (category == DrugClassCategory.LOOP_DIURETIC) {
                    OutlinedTextField(
                        value = loopDose,
                        onValueChange = { loopDose = it },
                        label = { Text("Dose totale IV par 24h (mg)") },
                        shape = MaterialTheme.shapes.small,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (category == DrugClassCategory.INOTROPE_VASOPRESSOR) {
                    OutlinedTextField(
                        value = infusion,
                        onValueChange = { infusion = it },
                        label = { Text("Débit de perfusion PSE (µg/kg/min)") },
                        shape = MaterialTheme.shapes.small,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Instructions Cliniques / Dilution PSE / Règles d'Arrêt (Saisie libre)") },
                    placeholder = { Text("ex. Suspendre si PAS < 90 ou K+ > 5.5 ; diluer dans 50 mL G5%") },
                    shape = MaterialTheme.shapes.small,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Enregistrer une prise administrée maintenant", fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Switch(checked = doseGivenNow, onCheckedChange = { doseGivenNow = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("Annuler") }
                    Button(
                        onClick = {
                            val base = existing ?: InpatientMedicationOrder(
                                orderId = UUID.randomUUID().toString(),
                                drugName = "",
                                category = category,
                                doseAndRoute = ""
                            )
                            onSave(
                                base.copy(
                                    drugName = drugName.trim(),
                                    doseAndRoute = dose.trim(),
                                    category = category,
                                    customCategoryLabel = customCategoryLabel.trim(),
                                    notes = notes.trim(),
                                    totalDailyIvLoopDoseMg = if (category == DrugClassCategory.LOOP_DIURETIC) loopDose.toFloatOrNull() else null,
                                    infusionRateMcgKgMin = if (category == DrugClassCategory.INOTROPE_VASOPRESSOR) infusion.toFloatOrNull() else null,
                                    lastDoseGivenEpochMillis = if (doseGivenNow) System.currentTimeMillis() else base.lastDoseGivenEpochMillis
                                )
                            )
                        },
                        enabled = drugName.isNotBlank(),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1.4f)
                    ) { Text("Enregistrer la Prescription", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun AddHandoffTaskDialog(onAddTask: (HandoffTodoItem) -> Unit, onDismiss: () -> Unit) {
    var description by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }
    var urgent by remember { mutableStateOf(false) }
    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ajouter une consigne de garde", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = colorScheme.onSurface)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Consigne / Tâche *") },
                    placeholder = { Text("ex. Contrôler K+ et Créatinine à 14h00") },
                    shape = MaterialTheme.shapes.small,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = due,
                    onValueChange = { due = it },
                    label = { Text("Heure / Échéance") },
                    placeholder = { Text("ex. 14:00") },
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Urgent", fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Switch(checked = urgent, onCheckedChange = { urgent = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) { Text("Annuler") }
                    Button(
                        onClick = {
                            onAddTask(
                                HandoffTodoItem(
                                    taskDescription = description.trim(),
                                    dueTimeFormatted = due.trim().ifBlank { "—" },
                                    isUrgent = urgent
                                )
                            )
                        },
                        enabled = description.isNotBlank(),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("Ajouter", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Calculators (interactive sandbox)
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalculatorsTab(
    chart: PatientCompleteChart,
    onSaveToChart: (PatientEntity, LabResultEntity) -> Unit
) {
    val patient = chart.patient
    val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
    val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }

    var scrText by remember(latestLab) { mutableStateOf(latestLab?.serumCreatinineMgDl?.fmt()?.takeIf { it != "—" } ?: "1.0") }
    var weightText by remember(patient) { mutableStateOf(patient.weightKg.fmt()) }
    var ageText by remember(patient) { mutableStateOf(patient.age.toString()) }
    var sbpText by remember(patient) { mutableStateOf(patient.admissionSystolicBpMmHg.toString()) }
    var hrText by remember(patient) { mutableStateOf(patient.admissionHeartRateBpm.toString()) }
    var lvefText by remember(latestEcho) { mutableStateOf(latestEcho?.lvefPercent?.fmt() ?: "55") }
    var ldlText by remember(latestLab) { mutableStateOf(latestLab?.ldlCholesterolMgDl?.fmt()?.takeIf { it != "—" } ?: "130") }
    var selectedEscRisk by remember { mutableStateOf(EscCvRiskCategory.VERY_HIGH) }

    val scr = scrText.toFloatOrNull() ?: 1.0f
    val weight = weightText.toFloatOrNull() ?: patient.weightKg
    val age = ageText.toIntOrNull() ?: patient.age
    val sbp = sbpText.toIntOrNull() ?: patient.admissionSystolicBpMmHg
    val hr = hrText.toIntOrNull() ?: patient.admissionHeartRateBpm
    val lvef = lvefText.toFloatOrNull() ?: 55f
    val ldl = ldlText.toFloatOrNull() ?: 130f

    val tunedPatient = patient.copy(age = age, weightKg = weight, admissionSystolicBpMmHg = sbp, admissionHeartRateBpm = hr)
    val tunedLab = (latestLab ?: LabResultEntity(
        patientId = patient.patientId,
        collectedAtEpochMillis = System.currentTimeMillis(),
        hsTroponinNgL = null, ntProBnpPgMl = null, bnpPgMl = null, ckMbNgMl = null,
        serumCreatinineMgDl = scr, calculatedEgfrMlMin = null, bunMgDl = null,
        potassiumMmolL = null, sodiumMmolL = null, magnesiumMgDl = null, calciumMgDl = null,
        inr = null, ptSeconds = null, apttSeconds = null, plateletsKUl = null, dDimerNgMl = null,
        fastingGlucoseMgDl = null, hba1cPercent = null, ldlCholesterolMgDl = ldl,
        hdlCholesterolMgDl = null, triglyceridesMgDl = null, astUL = null, altUL = null,
        totalBilirubinMgDl = null, hemoglobinGDl = null, hematocritPercent = null,
        wbcKUl = null, crpMgL = null, esrMmHr = null
    )).copy(serumCreatinineMgDl = scr, ldlCholesterolMgDl = ldl)

    val (chaScore, chaText) = ClinicalCalculators.calculateCha2ds2Vasc(tunedPatient, lvef)
    val (hasBledScore, hasBledText) = ClinicalCalculators.calculateHasBled(tunedPatient, tunedLab, onAntiplateletOrNsaid = true)
    val noac = ClinicalCalculators.calculateCockcroftGaultAndNoacDosing(age, weight, scr, patient.sex)
    val grace = ClinicalCalculators.calculateGraceScore(tunedPatient, tunedLab)
    val crusade = ClinicalCalculators.calculateCrusadeScore(tunedPatient, tunedLab)
    val ldlEval = ClinicalCalculators.evaluateEscLdlTarget(selectedEscRisk, ldl)

    val expandedPatientScores = remember { mutableStateListOf<String>() }
    fun isScoreOpen(id: String) = id in expandedPatientScores
    fun toggleScore(id: String) {
        if (id in expandedPatientScores) {
            expandedPatientScores.remove(id)
        } else {
            expandedPatientScores.clear()
            expandedPatientScores.add(id)
        }
    }

    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    TabColumn {
        ToggleableClinicalListCard(
            badge = "PARAMÈTRES",
            title = "Paramètres Cliniques du Patient (Créat, Poids, Âge, PAS, FC, FEVG, LDL-C)",
            subtitle = "Appuyer pour simuler ou enregistrer dans le dossier",
            liveMetricBadge = "${age}a • ${weight.fmt()}kg • Créat $scrText",
            isMetricAlert = false,
            accentColor = colorScheme.primary,
            expanded = isScoreOpen("INPUTS"),
            onToggle = { toggleScore("INPUTS") }
        ) {
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalcField("Créatinine (mg/dL)", scrText, { scrText = it }, Modifier.weight(1f))
                CalcField("Poids (kg)", weightText, { weightText = it }, Modifier.weight(1f))
                CalcField("Âge (ans)", ageText, { ageText = it }, Modifier.weight(1f))
                CalcField("PAS (mmHg)", sbpText, { sbpText = it }, Modifier.weight(1f))
                CalcField("Fréquence Card.", hrText, { hrText = it }, Modifier.weight(1f))
                CalcField("FEVG (%)", lvefText, { lvefText = it }, Modifier.weight(1f))
                CalcField("LDL-C (mg/dL)", ldlText, { ldlText = it }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        scrText = latestLab?.serumCreatinineMgDl?.fmt()?.takeIf { it != "—" } ?: "1.0"
                        weightText = patient.weightKg.fmt()
                        ageText = patient.age.toString()
                        sbpText = patient.admissionSystolicBpMmHg.toString()
                        hrText = patient.admissionHeartRateBpm.toString()
                        lvefText = latestEcho?.lvefPercent?.fmt() ?: "55"
                        ldlText = latestLab?.ldlCholesterolMgDl?.fmt()?.takeIf { it != "—" } ?: "130"
                    },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Réinitialiser")
                }
                Button(
                    onClick = { onSaveToChart(tunedPatient, tunedLab) },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Enregistrer au dossier", fontWeight = FontWeight.Bold)
                }
            }
        }

        ToggleableClinicalListCard(
            badge = "RÉNAL / AOD",
            title = "Clairance de Cockcroft-Gault (ClCr) & Adaptation des AOD",
            subtitle = "Adaptation rénale : Apixaban (Eliquis), Rivaroxaban (Xarelto), Édoxaban & Dabigatran",
            liveMetricBadge = "ClCr ${noac.crClMlMin.fmt()} mL/min",
            isMetricAlert = noac.crClMlMin < 50f,
            accentColor = colorScheme.secondary,
            expanded = isScoreOpen("CRCL"),
            onToggle = { toggleScore("CRCL") }
        ) {
            InfoLine("Apixaban", noac.apixabanDose, bold = true)
            InfoLine("Rivaroxaban", noac.rivaroxabanDose)
            InfoLine("Édoxaban", noac.edoxabanDose)
            InfoLine("Dabigatran", noac.dabigatranDose)
        }

        ToggleableClinicalListCard(
            badge = "RISQUE FA",
            title = "CHA₂DS₂-VASc & HAS-BLED (Risque Thromboembolique & Hémorragique)",
            subtitle = "Stratification automatique dans la Fibrillation Atriale",
            liveMetricBadge = "CHA₂DS₂-VASc $chaScore • HAS-BLED $hasBledScore",
            isMetricAlert = chaScore >= 2 || hasBledScore >= 3,
            accentColor = extendedColors.info,
            expanded = isScoreOpen("AF_RISK"),
            onToggle = { toggleScore("AF_RISK") }
        ) {
            Text("CHA₂DS₂-VASc : $chaScore", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = if (chaScore >= 2) extendedColors.critical else extendedColors.stable)
            Text(chaText, fontSize = 15.sp, color = colorScheme.onSurface)
            Text("HAS-BLED : $hasBledScore", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = if (hasBledScore >= 3) extendedColors.critical else colorScheme.onSurface)
            Text(hasBledText, fontSize = 15.sp, color = colorScheme.onSurface)
        }

        ToggleableClinicalListCard(
            badge = "RISQUE SCA",
            title = "GRACE 2.0 & CRUSADE (Mortalité & Saignement Majeur Intra-Hospitalier)",
            subtitle = "Balance ischémique vs hémorragique dans le Syndrome Coronarien Aigu",
            liveMetricBadge = "GRACE ${grace.totalPoints} • CRUSADE ${crusade.score}",
            isMetricAlert = grace.totalPoints > 140,
            accentColor = extendedColors.critical,
            expanded = isScoreOpen("ACS_RISK"),
            onToggle = { toggleScore("ACS_RISK") }
        ) {
            Text("GRACE : ${grace.totalPoints} pts • mortalité ~${grace.inHospitalMortalityRiskPercent}%", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = if (grace.totalPoints > 140) extendedColors.critical else colorScheme.onSurface)
            Text(grace.riskCategory, fontSize = 15.sp, color = colorScheme.onSurface)
            Text("CRUSADE : ${crusade.score} pts • saignement majeur ~${crusade.majorBleedingRiskPercent}%", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = colorScheme.onSurface)
            Text(crusade.riskCategory, fontSize = 15.sp, color = colorScheme.onSurface)
        }

        ToggleableClinicalListCard(
            badge = "LIPIDES",
            title = "Cible LDL-C ESC & Escalade Hypolipémiante",
            subtitle = "Cible LDL-C & % de baisse requis selon la catégorie de risque cardiovasculaire ESC",
            liveMetricBadge = "Cible < ${ldlEval.targetLdlMgDl.toInt()} mg/dL",
            isMetricAlert = ldlEval.requiredReductionPercent > 0f,
            accentColor = extendedColors.warning,
            expanded = isScoreOpen("LDL"),
            onToggle = { toggleScore("LDL") }
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EscCvRiskCategory.entries.forEach { cat ->
                    FilterChip(selected = selectedEscRisk == cat, onClick = { selectedEscRisk = cat }, label = { Text(cat.label) })
                }
            }
            InfoLine("LDL-C Actuel", "${ldl.fmt()} mg/dL")
            InfoLine("Cible ESC", "< ${ldlEval.targetLdlMgDl.toInt()} mg/dL (< ${selectedEscRisk.targetLdlMmolL} mmol/L)", bold = true)
            InfoLine("Réduction", "${ldlEval.requiredReductionPercent.fmt()} % requis", valueColor = if (ldlEval.requiredReductionPercent > 50f) extendedColors.critical else colorScheme.onSurface, bold = true)
            Text(ldlEval.clinicalRecommendation, fontSize = 15.sp, color = colorScheme.onSurface)
        }

        HorizontalDivider(color = extendedColors.cardBorder)

        Text(
            text = "Scores de Spécialité (⚡ ECG • 🫀 Cardiomyopathies • 🩺 Cardio • 💧 Néphro • 🫁 Pneumo) & RCP Adulte",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        ClinicalProtocolsContent(
            initialSection = ClinicalProtocolSection.CARDIOLOGY_SCORES,
            chart = chart
        )
    }
}

@Composable
private fun CalcField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        shape = MaterialTheme.shapes.small,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}
