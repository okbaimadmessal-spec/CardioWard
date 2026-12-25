package com.cardioward.local.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.ui.screens.AmbulatoryPatientsScreen
import com.cardioward.local.ui.screens.ClinicalProtocolSection
import com.cardioward.local.ui.screens.ClinicalProtocolsScreen
import com.cardioward.local.ui.screens.GeminiDocumentExtractorScreen
import com.cardioward.local.ui.screens.GeneralRoundNotesScreen
import com.cardioward.local.ui.screens.MedicalPhotoStorage
import com.cardioward.local.ui.screens.PatientChartActions
import com.cardioward.local.ui.screens.PatientDetailScaffold
import com.cardioward.local.ui.screens.PatientFormScreen
import com.cardioward.local.ui.screens.WardOverviewScreen
import com.cardioward.local.ui.theme.CardioWardTheme
import com.cardioward.local.ui.theme.ThemeMode
import com.cardioward.local.ui.viewmodel.CardioWardViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

private enum class RootDestination {
    AMBULATORY,
    GENERAL_ROUND_NOTES,
    GEMINI_EXTRACTOR,
    PROTOCOLS,
    ADMIT_PATIENT,
    EDIT_PATIENT,
    PATIENT_DETAIL,
    WARD_OVERVIEW
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: CardioWardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(ThemeMode.PREFS_NAME, Context.MODE_PRIVATE)
        val initialThemeMode = ThemeMode.fromPrefValue(
            prefs.getString(ThemeMode.KEY_THEME_MODE, ThemeMode.SYSTEM.prefValue)
        )

        enableEdgeToEdge()

        var sharedText: String? = null
        val sharedPhotoFiles = mutableListOf<File>()

        if (intent?.action == Intent.ACTION_SEND) {
            val mime = intent.type.orEmpty().lowercase()
            if (mime == "text/plain") {
                sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            } else if (mime.startsWith("image/")) {
                @Suppress("DEPRECATION")
                val imageUri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                if (imageUri != null) {
                    MedicalPhotoStorage.copyUriToInternalStorage(this, imageUri, "SHARED_DOC")
                        ?.let { sharedPhotoFiles.add(it) }
                }
            }
        } else if (intent?.action == Intent.ACTION_SEND_MULTIPLE && intent.type?.startsWith("image/") == true) {
            @Suppress("DEPRECATION")
            val uris = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
            uris.forEach { uri ->
                MedicalPhotoStorage.copyUriToInternalStorage(this, uri, "SHARED_DOC")
                    ?.let { sharedPhotoFiles.add(it) }
            }
        }

        setContent {
            var themeMode by remember { mutableStateOf(initialThemeMode) }
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            val toggleTheme: () -> Unit = {
                val nextMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                themeMode = nextMode
                prefs.edit().putString(ThemeMode.KEY_THEME_MODE, nextMode.prefValue).apply()
            }

            CardioWardTheme(
                darkTheme = isDarkTheme,
                onToggleTheme = toggleTheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CardioWardRootApp(
                        viewModel = viewModel,
                        initialSharedText = sharedText,
                        initialSharedPhotos = sharedPhotoFiles
                    )
                }
            }
        }
    }
}

@Composable
fun CardioWardRootApp(
    viewModel: CardioWardViewModel,
    initialSharedText: String? = null,
    initialSharedPhotos: List<File> = emptyList()
) {
    val wardState by viewModel.wardOverviewState.collectAsState()
    val selectedChart by viewModel.selectedPatientChart.collectAsState()
    var isAdmittingPatient by remember { mutableStateOf(false) }
    var patientBeingEditedFromWard by remember { mutableStateOf<PatientEntity?>(null) }
    var activeProtocolSection by remember { mutableStateOf<ClinicalProtocolSection?>(null) }
    var isGeneralRoundNotesOpen by remember { mutableStateOf(false) }
    var isAmbulatoryScreenOpen by remember { mutableStateOf(false) }
    var patientDetailInitialTab by remember { mutableStateOf(0) }

    var isGeminiExtractorOpen by remember {
        mutableStateOf(!initialSharedText.isNullOrBlank() || initialSharedPhotos.isNotEmpty())
    }
    var geminiTargetPatient by remember { mutableStateOf<PatientEntity?>(null) }
    var geminiInitialPhotos by remember { mutableStateOf(initialSharedPhotos) }
    var geminiInitialText by remember { mutableStateOf(initialSharedText) }

    // Retain last non-null references briefly so exit animations stay populated and null-safe
    var lastProtocolSection by remember { mutableStateOf<ClinicalProtocolSection?>(null) }
    if (activeProtocolSection != null) lastProtocolSection = activeProtocolSection

    var lastEditedPatient by remember { mutableStateOf<PatientEntity?>(null) }
    if (patientBeingEditedFromWard != null) lastEditedPatient = patientBeingEditedFromWard

    var lastSelectedChart by remember { mutableStateOf<PatientCompleteChart?>(null) }
    if (selectedChart != null) lastSelectedChart = selectedChart

    val destination = when {
        isAmbulatoryScreenOpen -> RootDestination.AMBULATORY
        isGeneralRoundNotesOpen -> RootDestination.GENERAL_ROUND_NOTES
        isGeminiExtractorOpen -> RootDestination.GEMINI_EXTRACTOR
        activeProtocolSection != null -> RootDestination.PROTOCOLS
        isAdmittingPatient -> RootDestination.ADMIT_PATIENT
        patientBeingEditedFromWard != null -> RootDestination.EDIT_PATIENT
        selectedChart != null -> RootDestination.PATIENT_DETAIL
        else -> RootDestination.WARD_OVERVIEW
    }

    if (destination == RootDestination.AMBULATORY) {
        BackHandler { isAmbulatoryScreenOpen = false }
    } else if (destination == RootDestination.GEMINI_EXTRACTOR) {
        BackHandler {
            isGeminiExtractorOpen = false
            geminiInitialPhotos = emptyList()
            geminiInitialText = null
        }
    }

    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220)))
                .togetherWith(fadeOut(animationSpec = tween(160)))
        },
        label = "CardioWardRootNavigation"
    ) { targetDestination ->
        when (targetDestination) {
            RootDestination.AMBULATORY -> {
                AmbulatoryPatientsScreen(
                    ambulatoryCharts = wardState.ambulatoryCharts,
                    onBack = { isAmbulatoryScreenOpen = false },
                    onOpenPatientChart = { patientId ->
                        isAmbulatoryScreenOpen = false
                        viewModel.selectPatient(patientId)
                    },
                    onSaveAmbulatoryConsultation = { patient, ecgFindingText, medicationsRawText ->
                        viewModel.saveAmbulatoryConsultation(
                            patient = patient,
                            ecgFindingText = ecgFindingText,
                            medicationsRawText = medicationsRawText
                        )
                    },
                    onTransferToWard = { patient, roomNumber, bedNumber ->
                        viewModel.transferPatientToWard(patient, roomNumber, bedNumber)
                    },
                    onDeletePatient = { patient -> viewModel.deletePatient(patient) },
                    onAddClinicalNote = { note ->
                        viewModel.saveClinicalNote(note)
                    }
                )
            }
            RootDestination.GENERAL_ROUND_NOTES -> {
                GeneralRoundNotesScreen(
                    charts = wardState.filteredCharts,
                    onBack = { isGeneralRoundNotesOpen = false }
                )
            }
            RootDestination.GEMINI_EXTRACTOR -> {
                GeminiDocumentExtractorScreen(
                    existingPatients = (wardState.filteredCharts + wardState.ambulatoryCharts).map { it.patient }.distinctBy { it.patientId },
                    preselectedPatient = geminiTargetPatient ?: selectedChart?.patient,
                    initialPhotoFiles = geminiInitialPhotos,
                    initialSharedText = geminiInitialText,
                    onBack = {
                        isGeminiExtractorOpen = false
                        geminiInitialPhotos = emptyList()
                        geminiInitialText = null
                    },
                    onApplyExtractedBundle = { bundle, isNewPatient, attachedPhotos, photoCategory ->
                        viewModel.applyExtractedClinicalBundle(
                            bundle = bundle,
                            isNewPatient = isNewPatient,
                            attachedPhotos = attachedPhotos,
                            photoCategory = photoCategory
                        )
                        isGeminiExtractorOpen = false
                        geminiInitialPhotos = emptyList()
                        geminiInitialText = null
                    }
                )
            }
            RootDestination.PROTOCOLS -> {
                val section = activeProtocolSection ?: lastProtocolSection
                if (section != null) {
                    ClinicalProtocolsScreen(
                        initialSection = section,
                        chart = selectedChart,
                        onBack = { activeProtocolSection = null }
                    )
                }
            }
            RootDestination.ADMIT_PATIENT -> {
                PatientFormScreen(
                    existingPatient = null,
                    onSavePatient = { newPatient ->
                        viewModel.savePatient(newPatient)
                        viewModel.selectPatient(newPatient.patientId)
                        isAdmittingPatient = false
                    },
                    onCancel = { isAdmittingPatient = false }
                )
            }
            RootDestination.EDIT_PATIENT -> {
                val editingPatient = patientBeingEditedFromWard ?: lastEditedPatient
                if (editingPatient != null) {
                    PatientFormScreen(
                        existingPatient = editingPatient,
                        onSavePatient = { updated ->
                            viewModel.savePatient(updated)
                            patientBeingEditedFromWard = null
                        },
                        onCancel = { patientBeingEditedFromWard = null }
                    )
                }
            }
            RootDestination.PATIENT_DETAIL -> {
                val currentChart = selectedChart ?: lastSelectedChart
                if (currentChart != null) {
                    val actions = PatientChartActions(
                        onBack = { viewModel.selectPatient(null) },
                        onSavePatient = { viewModel.savePatient(it) },
                        onDeletePatient = { viewModel.deletePatient(currentChart.patient) },
                        onSetDischarged = { discharged ->
                            viewModel.setPatientDischarged(currentChart.patient, discharged)
                        },
                        onSaveLab = { lab -> viewModel.saveLabResult(currentChart.patient, lab) },
                        onDeleteLab = { labId -> viewModel.deleteLabResult(labId) },
                        onSaveEcho = { echo -> viewModel.saveEchoReport(echo) },
                        onDeleteEcho = { echoId -> viewModel.deleteEchoReport(echoId) },
                        onAddNote = { author, s, o, a, p ->
                            viewModel.addProgressNote(currentChart, author, s, o, a, p)
                        },
                        onUpdateNote = { note -> viewModel.updateProgressNote(note) },
                        onDeleteNote = { note -> viewModel.deleteProgressNote(currentChart, note) },
                        onUpsertMedication = { med -> viewModel.upsertMedication(currentChart, med) },
                        onDeleteMedication = { orderId -> viewModel.deleteMedication(currentChart, orderId) },
                        onAddTodo = { todo -> viewModel.addHandoffTodo(currentChart, todo) },
                        onToggleTodo = { todoId -> viewModel.toggleHandoffTodo(currentChart, todoId) },
                        onDeleteTodo = { todoId -> viewModel.deleteHandoffTodo(currentChart, todoId) },
                        onExportPdf = { viewModel.exportPatientDischargePdf(currentChart) },
                        onAddAttachment = { att -> viewModel.addPatientAttachment(currentChart.patient, att) },
                        onDeleteAttachment = { attId -> viewModel.deletePatientAttachment(currentChart.patient, attId) },
                        onOpenGeminiExtractor = { photoFile ->
                            geminiTargetPatient = currentChart.patient
                            geminiInitialPhotos = if (photoFile != null) listOf(photoFile) else emptyList()
                            isGeminiExtractorOpen = true
                        }
                    )
                    PatientDetailScaffold(
                        chart = currentChart,
                        actions = actions,
                        message = wardState.lastExportMessage,
                        onDismissMessage = viewModel::dismissExportMessage,
                        initialTab = patientDetailInitialTab
                    )
                }
            }
            RootDestination.WARD_OVERVIEW -> {
                WardOverviewScreen(
                    uiState = wardState,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    onStatusFilterSelected = viewModel::onStatusFilterSelected,
                    onDiagnosisFilterSelected = viewModel::onDiagnosisFilterSelected,
                    onPhysicianFilterSelected = viewModel::onPhysicianFilterSelected,
                    onShowDischargedToggled = viewModel::onShowDischargedToggled,
                    onSelectPatient = {
                        patientDetailInitialTab = 0
                        viewModel.selectPatient(it)
                    },
                    onSelectPatientTab = { patientId, tabIndex ->
                        patientDetailInitialTab = tabIndex
                        viewModel.selectPatient(patientId)
                    },
                    onExportPdf = { chart ->
                        viewModel.exportPatientDischargePdf(chart)
                    },
                    onAddNewPatient = { isAdmittingPatient = true },
                    onEditPatient = { patientBeingEditedFromWard = it },
                    onDeletePatient = { viewModel.deletePatient(it) },
                    onSetDischarged = { patient, discharged ->
                        viewModel.setPatientDischarged(patient, discharged)
                    },
                    onOpenProtocols = { section -> activeProtocolSection = section },
                    onOpenGeminiExtractor = {
                        geminiTargetPatient = null
                        geminiInitialPhotos = emptyList()
                        isGeminiExtractorOpen = true
                    },
                    onOpenGeneralRoundNotes = {
                        isGeneralRoundNotesOpen = true
                    },
                    onOpenAmbulatory = {
                        isAmbulatoryScreenOpen = true
                    },
                    onTransferToAmbulatory = { patient ->
                        viewModel.transferPatientToAmbulatory(patient)
                    },
                    onDismissExportBanner = viewModel::dismissExportMessage
                )
            }
        }
    }
}
