package com.cardioward.local.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.AcousticWindowQuality
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.CcsAnginaGrade
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.Comorbidity
import com.cardioward.local.data.local.entity.DrugClassCategory
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.ExamModality
import com.cardioward.local.data.local.entity.ForresterSubset
import com.cardioward.local.data.local.entity.HandoffTodoItem
import com.cardioward.local.data.local.entity.InpatientMedicationOrder
import com.cardioward.local.data.local.entity.KillipClass
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.LocalAttachment
import com.cardioward.local.data.local.entity.LvefMethod
import com.cardioward.local.data.local.entity.MyocardialTerritory
import com.cardioward.local.data.local.entity.NyhaClass
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.data.local.entity.ValvularSeverity
import com.cardioward.local.data.local.entity.WallMotionScore
import com.cardioward.local.data.repository.CardioWardRepository
import com.cardioward.local.ui.screens.ExtractedClinicalBundle
import com.cardioward.local.ui.screens.GeminiPatientClinicalAssistant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WardFilterState(
    val searchQuery: String = "",
    val selectedStatus: PatientWardStatus? = null,
    val selectedDiagnosis: PrimaryCardiologyDiagnosis? = null,
    val selectedPhysician: String? = null,
    val showDischarged: Boolean = false
)

data class WardOverviewUiState(
    val filterState: WardFilterState = WardFilterState(),
    val filteredCharts: List<PatientCompleteChart> = emptyList(),
    val allInpatientCharts: List<PatientCompleteChart> = emptyList(),
    val ambulatoryCharts: List<PatientCompleteChart> = emptyList(),
    val recentPatientIds: List<String> = emptyList(),
    val availablePhysicians: List<String> = emptyList(),
    val activeCount: Int = 0,
    val dischargedCount: Int = 0,
    val ambulatoryCount: Int = 0,
    val lastExportMessage: String? = null
)

@HiltViewModel
class CardioWardViewModel @Inject constructor(
    private val repository: CardioWardRepository
) : ViewModel() {

    private val _filterState = MutableStateFlow(WardFilterState())
    private val _selectedPatientId = MutableStateFlow<String?>(null)
    private val _recentPatientIds = MutableStateFlow<List<String>>(emptyList())
    private val _exportBannerMessage = MutableStateFlow<String?>(null)

    val selectedPatientId: StateFlow<String?> = _selectedPatientId.asStateFlow()

    val wardOverviewState: StateFlow<WardOverviewUiState> = combine(
        repository.observeAllCharts(),
        _filterState,
        _exportBannerMessage,
        _recentPatientIds
    ) { allCharts, filter, exportMsg, recentIds ->
        val inpatients = allCharts.filterNot { it.patient.isAmbulatoryOutpatient }
        val ambulatories = allCharts.filter { it.patient.isAmbulatoryOutpatient }
        val physicians = allCharts.map { it.patient.attendingPhysician }.distinct().sorted()
        val filtered = inpatients.filter { chart ->
            val p = chart.patient
            val matchesDischarge = p.isDischarged == filter.showDischarged
            val matchesQuery = filter.searchQuery.isBlank() ||
                p.nameOrInitials.contains(filter.searchQuery, ignoreCase = true) ||
                p.patientId.contains(filter.searchQuery, ignoreCase = true) ||
                p.roomNumber.contains(filter.searchQuery, ignoreCase = true) ||
                p.bedNumber.contains(filter.searchQuery, ignoreCase = true) ||
                p.attendingPhysician.contains(filter.searchQuery, ignoreCase = true) ||
                p.customStatusLabel.contains(filter.searchQuery, ignoreCase = true) ||
                p.primaryDiagnoses.any { it.displayName.contains(filter.searchQuery, ignoreCase = true) } ||
                p.customDiagnoses.any { it.contains(filter.searchQuery, ignoreCase = true) } ||
                p.customComorbidities.any { it.contains(filter.searchQuery, ignoreCase = true) }

            val matchesStatus = filter.selectedStatus == null || p.status == filter.selectedStatus
            val matchesDiagnosis = filter.selectedDiagnosis == null ||
                filter.selectedDiagnosis in p.primaryDiagnoses
            val matchesDoctor = filter.selectedPhysician == null ||
                p.attendingPhysician == filter.selectedPhysician

            matchesDischarge && matchesQuery && matchesStatus && matchesDiagnosis && matchesDoctor
        }
        WardOverviewUiState(
            filterState = filter,
            filteredCharts = filtered,
            allInpatientCharts = inpatients,
            ambulatoryCharts = ambulatories,
            recentPatientIds = recentIds,
            availablePhysicians = physicians,
            activeCount = inpatients.count { !it.patient.isDischarged },
            dischargedCount = inpatients.count { it.patient.isDischarged },
            ambulatoryCount = ambulatories.size,
            lastExportMessage = exportMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WardOverviewUiState()
    )

    val selectedPatientChart: StateFlow<PatientCompleteChart?> = combine(
        repository.observeAllCharts(),
        _selectedPatientId
    ) { charts, id ->
        charts.find { it.patient.patientId == id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    init {
        seedSampleWardIfEmpty()
    }

    // --- Unidirectional MVI Intent Handlers ---

    fun onSearchQueryChanged(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun onStatusFilterSelected(status: PatientWardStatus?) {
        _filterState.update {
            it.copy(selectedStatus = if (it.selectedStatus == status) null else status)
        }
    }

    fun onDiagnosisFilterSelected(diagnosis: PrimaryCardiologyDiagnosis?) {
        _filterState.update {
            it.copy(selectedDiagnosis = if (it.selectedDiagnosis == diagnosis) null else diagnosis)
        }
    }

    fun onPhysicianFilterSelected(physician: String?) {
        _filterState.update {
            it.copy(selectedPhysician = if (it.selectedPhysician == physician) null else physician)
        }
    }

    fun selectPatient(patientId: String?) {
        _selectedPatientId.value = patientId
        if (patientId != null) {
            _recentPatientIds.update { current ->
                (listOf(patientId) + current.filterNot { it == patientId }).take(5)
            }
        }
    }

    fun savePatient(patient: PatientEntity) {
        viewModelScope.launch {
            repository.upsertPatient(patient)
            _exportBannerMessage.value = "Enregistré localement"
        }
    }

    fun saveEchoReport(echoReport: EchoReportEntity) {
        viewModelScope.launch {
            repository.recordEchoReport(echoReport)
            _exportBannerMessage.value = "Enregistré localement"
        }
    }

    fun saveLabResult(patient: PatientEntity, labResult: LabResultEntity) {
        viewModelScope.launch {
            repository.recordLabResult(patient, labResult)
            _exportBannerMessage.value = "Enregistré localement"
        }
    }

    fun saveClinicalNote(note: ClinicalNoteEntity) {
        viewModelScope.launch {
            repository.upsertClinicalNote(note)
            _exportBannerMessage.value = "Enregistré localement"
        }
    }

    fun onShowDischargedToggled(show: Boolean) {
        _filterState.update { it.copy(showDischarged = show) }
    }

    // --- Patient deletion & discharge ---

    fun deletePatient(patient: PatientEntity) {
        viewModelScope.launch {
            if (_selectedPatientId.value == patient.patientId) _selectedPatientId.value = null
            repository.deletePatient(patient.patientId)
            _exportBannerMessage.value = "Le dossier de ${patient.nameOrInitials} a été définitivement supprimé."
        }
    }

    fun setPatientDischarged(patient: PatientEntity, discharged: Boolean) {
        viewModelScope.launch {
            repository.setPatientDischarged(patient.patientId, discharged)
            _exportBannerMessage.value = if (discharged) {
                "${patient.nameOrInitials} est sorti(e) (voir l'onglet « SORTIS » pour restaurer)."
            } else {
                "${patient.nameOrInitials} a été réadmis(e) dans le service."
            }
        }
    }

    fun deleteLabResult(labId: String) {
        viewModelScope.launch { repository.deleteLabResult(labId) }
    }

    fun deleteEchoReport(echoId: String) {
        viewModelScope.launch { repository.deleteEchoReport(echoId) }
    }

    // --- Notes, medications & handoff tasks ---
    //
    // The most recent ClinicalNoteEntity acts as the patient's "current chart": it carries the
    // active medication list and the handoff to-do list. New progress notes inherit both lists.

    private fun currentChartNote(chart: PatientCompleteChart): ClinicalNoteEntity {
        val latest = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
        val allMeds = GeminiPatientClinicalAssistant.collectActiveMedications(chart)
        val allTodos = GeminiPatientClinicalAssistant.collectHandoffTodos(chart)
        return latest?.copy(
            activeMedications = if (latest.activeMedications.isNotEmpty()) latest.activeMedications else allMeds,
            handoffTodos = if (latest.handoffTodos.isNotEmpty()) latest.handoffTodos else allTodos
        ) ?: ClinicalNoteEntity(
            patientId = chart.patient.patientId,
            authorPhysician = chart.patient.attendingPhysician,
            subjective = "",
            objective = "",
            assessment = "",
            plan = "",
            activeMedications = allMeds,
            handoffTodos = allTodos
        )
    }

    private fun updateCurrentChartNote(
        chart: PatientCompleteChart,
        transform: (ClinicalNoteEntity) -> ClinicalNoteEntity
    ) {
        viewModelScope.launch {
            repository.upsertClinicalNote(transform(currentChartNote(chart)))
        }
    }

    /** Saves a brand-new SOAP progress note (keeps meds & to-dos from the current chart). */
    fun addProgressNote(
        chart: PatientCompleteChart,
        author: String,
        subjective: String,
        objective: String,
        assessment: String,
        plan: String
    ) {
        val current = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
        val isCurrentBlank = current != null && current.subjective.isBlank() &&
            current.objective.isBlank() && current.assessment.isBlank() && current.plan.isBlank()
        viewModelScope.launch {
            val carriedMeds = if (current != null && current.activeMedications.isNotEmpty()) current.activeMedications else GeminiPatientClinicalAssistant.collectActiveMedications(chart)
            val carriedTodos = if (current != null && current.handoffTodos.isNotEmpty()) current.handoffTodos else GeminiPatientClinicalAssistant.collectHandoffTodos(chart)
            val note = if (current != null && isCurrentBlank) {
                // Fill the placeholder note instead of leaving an empty entry in the history.
                current.copy(
                    timestampEpochMillis = System.currentTimeMillis(),
                    authorPhysician = author,
                    subjective = subjective, objective = objective,
                    assessment = assessment, plan = plan,
                    activeMedications = if (current.activeMedications.isNotEmpty()) current.activeMedications else carriedMeds,
                    handoffTodos = if (current.handoffTodos.isNotEmpty()) current.handoffTodos else carriedTodos
                )
            } else {
                ClinicalNoteEntity(
                    patientId = chart.patient.patientId,
                    timestampEpochMillis = System.currentTimeMillis(),
                    authorPhysician = author,
                    subjective = subjective, objective = objective,
                    assessment = assessment, plan = plan,
                    handoffTodos = carriedTodos,
                    activeMedications = carriedMeds
                )
            }
            repository.upsertClinicalNote(note)
        }
    }

    /** Edits the SOAP text of an existing note without touching meds / to-dos. */
    fun updateProgressNote(note: ClinicalNoteEntity) {
        viewModelScope.launch { repository.upsertClinicalNote(note) }
    }

    fun deleteProgressNote(chart: PatientCompleteChart, note: ClinicalNoteEntity) {
        viewModelScope.launch {
            val sorted = chart.clinicalNotes.sortedByDescending { it.timestampEpochMillis }
            val isCurrent = sorted.firstOrNull()?.noteId == note.noteId
            val carriesChart = note.activeMedications.isNotEmpty() || note.handoffTodos.isNotEmpty()
            when {
                !isCurrent || !carriesChart -> repository.deleteClinicalNote(note.noteId)
                sorted.size > 1 -> {
                    // Hand the medication & task lists over to the next most recent note.
                    val next = sorted[1]
                    repository.upsertClinicalNote(
                        next.copy(
                            activeMedications = note.activeMedications,
                            handoffTodos = note.handoffTodos
                        )
                    )
                    repository.deleteClinicalNote(note.noteId)
                }
                else -> repository.upsertClinicalNote(
                    // Only note left: clear its text but keep the medication & task lists.
                    note.copy(subjective = "", objective = "", assessment = "", plan = "")
                )
            }
        }
    }

    fun upsertMedication(chart: PatientCompleteChart, med: InpatientMedicationOrder) {
        updateCurrentChartNote(chart) { note ->
            val baseMeds = if (note.activeMedications.isNotEmpty()) note.activeMedications else GeminiPatientClinicalAssistant.collectActiveMedications(chart)
            val exists = baseMeds.any { it.orderId == med.orderId }
            note.copy(
                activeMedications = if (exists) {
                    baseMeds.map { if (it.orderId == med.orderId) med else it }
                } else {
                    baseMeds + med
                }
            )
        }
    }

    fun deleteMedication(chart: PatientCompleteChart, orderId: String) {
        viewModelScope.launch {
            chart.clinicalNotes.forEach { n ->
                if (n.activeMedications.any { it.orderId == orderId }) {
                    repository.upsertClinicalNote(n.copy(activeMedications = n.activeMedications.filterNot { it.orderId == orderId }))
                }
            }
            val curr = currentChartNote(chart)
            repository.upsertClinicalNote(curr.copy(activeMedications = curr.activeMedications.filterNot { it.orderId == orderId }))
        }
    }

    fun addHandoffTodo(chart: PatientCompleteChart, todo: HandoffTodoItem) {
        updateCurrentChartNote(chart) { note ->
            val baseTodos = if (note.handoffTodos.isNotEmpty()) note.handoffTodos else GeminiPatientClinicalAssistant.collectHandoffTodos(chart)
            note.copy(handoffTodos = baseTodos + todo)
        }
    }

    fun deleteHandoffTodo(chart: PatientCompleteChart, todoId: String) {
        viewModelScope.launch {
            chart.clinicalNotes.forEach { n ->
                if (n.handoffTodos.any { it.id == todoId }) {
                    repository.upsertClinicalNote(n.copy(handoffTodos = n.handoffTodos.filterNot { it.id == todoId }))
                }
            }
            val curr = currentChartNote(chart)
            repository.upsertClinicalNote(curr.copy(handoffTodos = curr.handoffTodos.filterNot { it.id == todoId }))
        }
    }

    fun toggleHandoffTodo(chart: PatientCompleteChart, todoId: String) {
        viewModelScope.launch {
            chart.clinicalNotes.forEach { n ->
                if (n.handoffTodos.any { it.id == todoId }) {
                    repository.upsertClinicalNote(
                        n.copy(
                            handoffTodos = n.handoffTodos.map { item ->
                                if (item.id == todoId) item.copy(isCompleted = !item.isCompleted) else item
                            }
                        )
                    )
                }
            }
            val curr = currentChartNote(chart)
            repository.upsertClinicalNote(
                curr.copy(
                    handoffTodos = curr.handoffTodos.map { item ->
                        if (item.id == todoId) item.copy(isCompleted = !item.isCompleted) else item
                    }
                )
            )
        }
    }

    fun exportPatientDischargePdf(chart: PatientCompleteChart) {
        viewModelScope.launch {
            val pdfFile = repository.generateOfflineDischargePdf(chart)
            _exportBannerMessage.value = "Compte-rendu PDF 1 page enregistré hors-ligne : ${pdfFile.absolutePath}"
        }
    }

    fun exportEncryptedBackup(passphrase: String) {
        viewModelScope.launch {
            val file = repository.exportEncryptedWardBackup(passphrase.toCharArray())
            _exportBannerMessage.value = "Sauvegarde chiffrée AES-256 enregistrée : ${file.name}"
        }
    }

    fun dismissExportMessage() {
        _exportBannerMessage.value = null
    }

    fun addPatientAttachment(patient: PatientEntity, attachment: LocalAttachment) {
        viewModelScope.launch {
            val existingFiltered = patient.attachments.filterNot { it.id == attachment.id }
            val updated = patient.copy(attachments = existingFiltered + attachment)
            repository.upsertPatient(updated)
            _exportBannerMessage.value = "Photo « ${attachment.title} » enregistrée dans le dossier de ${patient.nameOrInitials}."
        }
    }

    fun deletePatientAttachment(patient: PatientEntity, attachmentId: String) {
        viewModelScope.launch {
            val updated = patient.copy(attachments = patient.attachments.filterNot { it.id == attachmentId })
            repository.upsertPatient(updated)
            _exportBannerMessage.value = "Photo supprimée du dossier."
        }
    }

    fun saveAmbulatoryConsultation(
        patient: PatientEntity,
        ecgFindingText: String,
        medicationsRawText: String
    ) {
        viewModelScope.launch {
            repository.upsertPatient(patient)
            val medOrders = medicationsRawText.lines()
                .map { it.trim().removePrefix("-").removePrefix("•").trim() }
                .filter { it.isNotBlank() }
                .map { line ->
                    val parts = line.split(":", limit = 2)
                    val name = parts.first().trim()
                    val dose = parts.getOrNull(1)?.trim().orEmpty().ifBlank { "Selon prescription ambulatoire" }
                    InpatientMedicationOrder(
                        drugName = name,
                        doseAndRoute = dose,
                        category = DrugClassCategory.OTHER_CUSTOM,
                        notes = "Ordonnance ambulatoire"
                    )
                }
            if (ecgFindingText.isNotBlank() || medOrders.isNotEmpty() || patient.hpiNarrative.isNotBlank()) {
                val note = ClinicalNoteEntity(
                    patientId = patient.patientId,
                    timestampEpochMillis = System.currentTimeMillis(),
                    authorPhysician = patient.attendingPhysician,
                    subjective = patient.hpiNarrative.ifBlank { "Consultation externe de suivi cardiologique (${patient.ambulatoryConsultationType})." },
                    objective = buildString {
                        append("PA: ${patient.admissionSystolicBpMmHg}/${patient.admissionDiastolicBpMmHg} mmHg | FC: ${patient.admissionHeartRateBpm} bpm | NYHA ${patient.nyhaClass.grade}")
                        if (ecgFindingText.isNotBlank()) {
                            append("\n[ECG Admission] : $ecgFindingText")
                        }
                    },
                    assessment = patient.allDiagnosisLabels.joinToString(", ").ifBlank { "Suivi cardiologique ambulatoire" },
                    plan = "Poursuite du traitement ambulatoire et contrôle programmé.",
                    activeMedications = medOrders,
                    handoffTodos = emptyList()
                )
                repository.upsertClinicalNote(note)
            }
            _exportBannerMessage.value = "Consultation ambulatoire de ${patient.nameOrInitials} enregistrée."
        }
    }

    fun transferPatientToAmbulatory(patient: PatientEntity, consultationType: String = "SUIVI_POST_HOSP") {
        viewModelScope.launch {
            val updated = patient.copy(
                roomNumber = "CONSULTATION",
                bedNumber = consultationType,
                customStatusLabel = "AMB:$consultationType",
                isDischarged = false
            )
            repository.upsertPatient(updated)
            _exportBannerMessage.value = "${patient.nameOrInitials} transféré(e) en Suivi Ambulatoire."
        }
    }

    fun transferPatientToWard(patient: PatientEntity, roomNumber: String, bedNumber: String) {
        viewModelScope.launch {
            val isCriticalRoom = roomNumber.contains("Urg", ignoreCase = true) ||
                roomNumber.contains("Crit", ignoreCase = true)
            val updated = patient.copy(
                roomNumber = roomNumber.ifBlank { "Salle-01" },
                bedNumber = bedNumber.ifBlank { "Lit 1" },
                status = if (isCriticalRoom) PatientWardStatus.CRITICAL else PatientWardStatus.STABLE,
                customStatusLabel = "",
                admissionEpochMillis = System.currentTimeMillis(),
                isDischarged = false
            )
            repository.upsertPatient(updated)
            _exportBannerMessage.value = "${patient.nameOrInitials} hospitalisé(e) en Ch ${updated.roomNumber} - ${updated.bedNumber}."
        }
    }

    fun applyExtractedClinicalBundle(
        bundle: ExtractedClinicalBundle,
        isNewPatient: Boolean,
        attachedPhotos: List<java.io.File>,
        photoCategory: String
    ) {
        viewModelScope.launch {
            val newAttachments = attachedPhotos.mapIndexed { idx, file ->
                LocalAttachment(
                    title = "Document IA #${idx + 1} (${bundle.patient.nameOrInitials})",
                    category = photoCategory,
                    internalFilePath = "attachments/${file.name}",
                    mimeType = "image/jpeg"
                )
            }
            val finalPatient = bundle.patient.copy(
                attachments = (bundle.patient.attachments + newAttachments).distinctBy { it.internalFilePath }
            )
            repository.upsertPatient(finalPatient)

            bundle.labResult?.let { lab ->
                repository.recordLabResult(finalPatient, lab.copy(patientId = finalPatient.patientId))
            }

            bundle.echoReport?.let { echo ->
                repository.recordEchoReport(echo.copy(patientId = finalPatient.patientId))
            }

            if (bundle.medications.isNotEmpty() ||
                bundle.todos.isNotEmpty() ||
                bundle.soapSubjective.isNotBlank() ||
                bundle.soapObjective.isNotBlank() ||
                bundle.soapAssessment.isNotBlank() ||
                bundle.soapPlan.isNotBlank()
            ) {
                val existingChart = wardOverviewState.value.filteredCharts.find { it.patient.patientId == finalPatient.patientId }
                val prevMeds = existingChart?.clinicalNotes?.maxByOrNull { it.timestampEpochMillis }?.activeMedications.orEmpty()
                val prevTodos = existingChart?.clinicalNotes?.maxByOrNull { it.timestampEpochMillis }?.handoffTodos.orEmpty()
                val note = ClinicalNoteEntity(
                    patientId = finalPatient.patientId,
                    timestampEpochMillis = System.currentTimeMillis(),
                    authorPhysician = finalPatient.attendingPhysician,
                    subjective = bundle.soapSubjective,
                    objective = bundle.soapObjective,
                    assessment = bundle.soapAssessment,
                    plan = bundle.soapPlan,
                    activeMedications = (prevMeds + bundle.medications).distinctBy { it.drugName },
                    handoffTodos = prevTodos + bundle.todos
                )
                repository.upsertClinicalNote(note)
            }

            _selectedPatientId.value = finalPatient.patientId
            _exportBannerMessage.value = if (isNewPatient) {
                "Nouveau patient « ${finalPatient.nameOrInitials} » créé avec diagnostic, biologie, ETT et traitements !"
            } else {
                "Dossier de « ${finalPatient.nameOrInitials} » enrichi avec les données extraites !"
            }
        }
    }

    private fun seedSampleWardIfEmpty() {
        viewModelScope.launch {
            // Demo patients are created only once, on the very first launch with an empty
            // database. They can be edited or deleted freely and will never come back.
            if (!repository.shouldSeedDemoData()) return@launch

            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L

            val p1 = PatientEntity(
                patientId = "CW-CCU101",
                nameOrInitials = "M.L. (Marc Laurent)",
                age = 68,
                sex = BiologicalSex.MALE,
                weightKg = 84f,
                contactNextOfKin = "Anne Laurent (Épouse) • +33 6 55 42 01 92",
                roomNumber = "Salle-01",
                bedNumber = "Lit A",
                admissionEpochMillis = now - 3 * dayMs,
                expectedDischargeEpochMillis = now + 2 * dayMs,
                attendingPhysician = "Dr. Messal",
                status = PatientWardStatus.CRITICAL,
                primaryDiagnoses = listOf(
                    PrimaryCardiologyDiagnosis.STEMI,
                    PrimaryCardiologyDiagnosis.ADHF
                ),
                comorbidities = listOf(
                    Comorbidity.HYPERTENSION,
                    Comorbidity.T2DM,
                    Comorbidity.DYSLIPIDEMIA,
                    Comorbidity.HEART_FAILURE
                ),
                baselineCkdStage = 3,
                symptomOnsetEpochMillis = now - 3 * dayMs - 7_200_000L,
                chestPainCharacteristics = "Douleur thoracique rétrosternale constrictive irradiant à la mâchoire gauche, sueurs profuses, EVA 8/10.",
                hpiNarrative = "Homme de 68 ans admis pour SCA ST+ (STEMI) antérieur étendu. Angioplastie primaire de l'IVA proximale (1 stent actif DES). Évolution post-ATL marquée par une poussée sub-OAP Killip II et salves de TV non soutenues.",
                nyhaClass = NyhaClass.CLASS_III,
                ccsGrade = CcsAnginaGrade.GRADE_IV,
                killipClass = KillipClass.CLASS_II,
                forresterSubset = ForresterSubset.SUBSET_II,
                admissionHeartRateBpm = 104,
                admissionSystolicBpMmHg = 108,
                admissionDiastolicBpMmHg = 68,
                cardiacArrestAtAdmission = false,
                stSegmentDeviationOnEcg = true
            )

            val p2 = PatientEntity(
                patientId = "CW-WARD204",
                nameOrInitials = "S.R. (Sophie Moreau)",
                age = 79,
                sex = BiologicalSex.FEMALE,
                weightKg = 58f,
                contactNextOfKin = "Marc Moreau (Fils) • +33 6 14 55 01 48",
                roomNumber = "204",
                bedNumber = "Lit B",
                admissionEpochMillis = now - 2 * dayMs,
                expectedDischargeEpochMillis = now + 3 * dayMs,
                attendingPhysician = "Dr. Messal",
                status = PatientWardStatus.PRE_CATH,
                primaryDiagnoses = listOf(
                    PrimaryCardiologyDiagnosis.NSTEMI,
                    PrimaryCardiologyDiagnosis.AF_RVR
                ),
                comorbidities = listOf(
                    Comorbidity.HYPERTENSION,
                    Comorbidity.CKD_STAGE_3B,
                    Comorbidity.PRIOR_STROKE_TIA,
                    Comorbidity.PAD
                ),
                baselineCkdStage = 3,
                symptomOnsetEpochMillis = now - 2 * dayMs,
                chestPainCharacteristics = "Oppression thoracique d'effort puis de repos avec palpitations rapides et dyspnée.",
                hpiNarrative = "Patiente de 79 ans aux ATCD de FA paroxystique et IRC stade 3b admise pour SCA ST- (NSTEMI) et passage en FA rapide à 138 bpm. Programmée pour coronarographie par voie radiale droite à 16h00.",
                nyhaClass = NyhaClass.CLASS_II,
                ccsGrade = CcsAnginaGrade.GRADE_III,
                killipClass = KillipClass.CLASS_I,
                forresterSubset = ForresterSubset.SUBSET_I,
                admissionHeartRateBpm = 132,
                admissionSystolicBpMmHg = 146,
                admissionDiastolicBpMmHg = 84,
                cardiacArrestAtAdmission = false,
                stSegmentDeviationOnEcg = true
            )

            repository.upsertPatient(p1)
            repository.upsertPatient(p2)

            // Seed 3-day serial labs for Patient 1 to demonstrate kinetic trend chart
            repository.recordLabResult(
                p1,
                LabResultEntity(
                    labId = "LAB-P1-D1",
                    patientId = p1.patientId,
                    collectedAtEpochMillis = now - 3 * dayMs,
                    hsTroponinNgL = 1420f,
                    ntProBnpPgMl = 4850f,
                    bnpPgMl = null,
                    ckMbNgMl = 64f,
                    serumCreatinineMgDl = 1.25f,
                    calculatedEgfrMlMin = null,
                    bunMgDl = 28f,
                    potassiumMmolL = 3.3f,
                    sodiumMmolL = 136f,
                    magnesiumMgDl = 1.8f,
                    calciumMgDl = 8.9f,
                    inr = 1.1f,
                    ptSeconds = 12.4f,
                    apttSeconds = 68f,
                    plateletsKUl = 215f,
                    dDimerNgMl = 420f,
                    fastingGlucoseMgDl = 168f,
                    hba1cPercent = 7.6f,
                    ldlCholesterolMgDl = 138f,
                    hdlCholesterolMgDl = 36f,
                    triglyceridesMgDl = 190f,
                    astUL = 92f,
                    altUL = 48f,
                    totalBilirubinMgDl = 0.9f,
                    hemoglobinGDl = 13.4f,
                    hematocritPercent = 40.2f,
                    wbcKUl = 12.6f,
                    crpMgL = 24.5f,
                    esrMmHr = 28f
                )
            )
            repository.recordLabResult(
                p1,
                LabResultEntity(
                    labId = "LAB-P1-D2",
                    patientId = p1.patientId,
                    collectedAtEpochMillis = now - 2 * dayMs,
                    hsTroponinNgL = 3890f,
                    ntProBnpPgMl = 5620f,
                    bnpPgMl = null,
                    ckMbNgMl = 88f,
                    serumCreatinineMgDl = 1.58f,
                    calculatedEgfrMlMin = null,
                    bunMgDl = 36f,
                    potassiumMmolL = 4.1f,
                    sodiumMmolL = 135f,
                    magnesiumMgDl = 2.1f,
                    calciumMgDl = 9.0f,
                    inr = 1.1f,
                    ptSeconds = 12.6f,
                    apttSeconds = 42f,
                    plateletsKUl = 198f,
                    dDimerNgMl = 390f,
                    fastingGlucoseMgDl = 142f,
                    hba1cPercent = 7.6f,
                    ldlCholesterolMgDl = 134f,
                    hdlCholesterolMgDl = 36f,
                    triglyceridesMgDl = 180f,
                    astUL = 110f,
                    altUL = 54f,
                    totalBilirubinMgDl = 1.0f,
                    hemoglobinGDl = 12.9f,
                    hematocritPercent = 38.7f,
                    wbcKUl = 11.1f,
                    crpMgL = 38.0f,
                    esrMmHr = 32f
                )
            )
            repository.recordLabResult(
                p1,
                LabResultEntity(
                    labId = "LAB-P1-D3",
                    patientId = p1.patientId,
                    collectedAtEpochMillis = now - 6 * 3_600_000L,
                    hsTroponinNgL = 1650f,
                    ntProBnpPgMl = 3210f,
                    bnpPgMl = null,
                    ckMbNgMl = 29f,
                    serumCreatinineMgDl = 1.42f,
                    calculatedEgfrMlMin = null,
                    bunMgDl = 31f,
                    potassiumMmolL = 5.4f,
                    sodiumMmolL = 137f,
                    magnesiumMgDl = 2.2f,
                    calciumMgDl = 9.1f,
                    inr = 1.1f,
                    ptSeconds = 12.2f,
                    apttSeconds = 34f,
                    plateletsKUl = 204f,
                    dDimerNgMl = 310f,
                    fastingGlucoseMgDl = 118f,
                    hba1cPercent = 7.6f,
                    ldlCholesterolMgDl = 112f,
                    hdlCholesterolMgDl = 38f,
                    triglyceridesMgDl = 160f,
                    astUL = 64f,
                    altUL = 44f,
                    totalBilirubinMgDl = 0.8f,
                    hemoglobinGDl = 13.1f,
                    hematocritPercent = 39.3f,
                    wbcKUl = 8.9f,
                    crpMgL = 18.2f,
                    esrMmHr = 22f
                )
            )

            repository.recordLabResult(
                p2,
                LabResultEntity(
                    labId = "LAB-P2-D1",
                    patientId = p2.patientId,
                    collectedAtEpochMillis = now - 4 * 3_600_000L,
                    hsTroponinNgL = 245f,
                    ntProBnpPgMl = 2190f,
                    bnpPgMl = null,
                    ckMbNgMl = 14f,
                    serumCreatinineMgDl = 1.64f,
                    calculatedEgfrMlMin = null,
                    bunMgDl = 39f,
                    potassiumMmolL = 3.2f,
                    sodiumMmolL = 139f,
                    magnesiumMgDl = 1.7f,
                    calciumMgDl = 9.2f,
                    inr = 1.2f,
                    ptSeconds = 13.5f,
                    apttSeconds = 31f,
                    plateletsKUl = 230f,
                    dDimerNgMl = 540f,
                    fastingGlucoseMgDl = 104f,
                    hba1cPercent = 5.9f,
                    ldlCholesterolMgDl = 126f,
                    hdlCholesterolMgDl = 48f,
                    triglyceridesMgDl = 140f,
                    astUL = 28f,
                    altUL = 24f,
                    totalBilirubinMgDl = 0.7f,
                    hemoglobinGDl = 11.2f,
                    hematocritPercent = 33.6f,
                    wbcKUl = 7.4f,
                    crpMgL = 9.4f,
                    esrMmHr = 19f
                )
            )

            // Seed Echo Report for Patient 1
            repository.recordEchoReport(
                EchoReportEntity(
                    echoId = "ECHO-P1-01",
                    patientId = p1.patientId,
                    examDateEpochMillis = now - dayMs,
                    modality = ExamModality.TTE,
                    operatorName = "Dr. Messal",
                    acousticWindow = AcousticWindowQuality.GOOD,
                    lveddMm = 58f,
                    lvesdMm = 45f,
                    ivsdMm = 11f,
                    lvpwdMm = 11f,
                    lvefPercent = 36f,
                    lvefMethod = LvefMethod.SIMPSONS_BIPLANE,
                    regionalWallMotion = mapOf(
                        MyocardialTerritory.ANTERIOR to WallMotionScore.AKINETIC,
                        MyocardialTerritory.SEPTAL to WallMotionScore.HYPOKINETIC,
                        MyocardialTerritory.APICAL to WallMotionScore.AKINETIC,
                        MyocardialTerritory.LATERAL to WallMotionScore.NORMOKINETIC,
                        MyocardialTerritory.INFERIOR to WallMotionScore.NORMOKINETIC
                    ),
                    eaRatio = 1.4f,
                    eePrimeSeptal = 16.2f,
                    eePrimeLateral = 13.8f,
                    eePrimeAverage = 15.0f,
                    laviMlM2 = 42f,
                    decelerationTimeMs = 155,
                    rvBasalDiameterMm = 37f,
                    tapseMm = 19f,
                    rvSPrimeCmS = 11.5f,
                    rvFacPercent = 41f,
                    trVmaxMs = 3.1f,
                    ivcDiameterMm = 22f,
                    ivcCollapsibilityGreater50 = false,
                    estimatedRapMmHg = 15,
                    estimatedPaspMmHg = 53.4f,
                    aorticStenosis = ValvularSeverity.NONE,
                    mitralRegurgitation = ValvularSeverity.MODERATE,
                    mitralEroaCm2 = 0.24f,
                    mitralRegurgitantVolumeMl = 36f,
                    tricuspidRegurgitation = ValvularSeverity.MILD,
                    pericardialEffusionSizeMm = 4f,
                    tamponadePhysiologyPresent = false,
                    intracardiacThrombusDetected = false,
                    vegetationDetected = false,
                    spontaneousEchoContrast = false,
                    summaryConclusion = "Dysfonction systolique VG (FEVG 36% Simpson biplan) avec akinésie antéro-apicale post-STEMI IVA. Dysfonction diastolique Grade II, IM fonctionnelle modérée et HTAP modérée (PAPs ~53 mmHg)."
                )
            )

            // Seed Clinical SOAP Note, Shift Handoff To-Dos, and Inpatient Medication Ledger
            repository.upsertClinicalNote(
                ClinicalNoteEntity(
                    noteId = "NOTE-P1-01",
                    patientId = p1.patientId,
                    timestampEpochMillis = now - 3_600_000L,
                    authorPhysician = "Dr. Messal",
                    subjective = "Douleur thoracique amendée (0/10). Discrète orthopnée nocturne améliorée après bolus IV de Furosémide (Lasilix) 40 mg.",
                    objective = "PA 112/70 mmHg, FC 72 bpm en rythme sinusal. Régression des crépitants des bases. Diurèse 1 850 mL/24h (bilan hydrique négatif à -900 mL).",
                    assessment = "J3 post-ATL primaire de l'IVA proximale pour STEMI antérieur. Régression de la congestion pulmonaire Killip II ; hyperkaliémie modérée (K+ 5.4 mmol/L) sous ARM + IEC.",
                    plan = "1. Suspendre la Spironolactone aujourd'hui devant K+ à 5.4 mmol/L et recontrôler K+/Créat à 14h00.\n2. Poursuivre DAPT (Kardégic 75 mg + Brilique 90 mg ×2/j).\n3. Poursuivre Forxiga 10 mg ×1/j et Cardensiel 2.5 mg ×1/j.",
                    handoffTodos = listOf(
                        HandoffTodoItem(
                            id = "TODO-1",
                            taskDescription = "Recontrôler Ionogramme sanguin (K+ & Créatinine) à 14h00",
                            dueTimeFormatted = "14:00",
                            isCompleted = false,
                            isUrgent = true
                        ),
                        HandoffTodoItem(
                            id = "TODO-2",
                            taskDescription = "Vérifier bilan entrées/sorties négatif > -500 mL à la relève du soir",
                            dueTimeFormatted = "18:00",
                            isCompleted = false,
                            isUrgent = false
                        ),
                        HandoffTodoItem(
                            id = "TODO-3",
                            taskDescription = "Contrôle ETT à la recherche d'un thrombus apical VG avant sortie",
                            dueTimeFormatted = "Demain 09:00",
                            isCompleted = true,
                            isUrgent = false
                        )
                    ),
                    activeMedications = listOf(
                        InpatientMedicationOrder(
                            drugName = "Ticagrélor (Brilique) + Kardégic (DAPT)",
                            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
                            doseAndRoute = "90 mg PO ×2/j + 75 mg PO ×1/j",
                            lastDoseGivenEpochMillis = now - 4 * 3_600_000L
                        ),
                        InpatientMedicationOrder(
                            drugName = "Bisoprolol (Cardensiel)",
                            category = DrugClassCategory.BETA_BLOCKER,
                            doseAndRoute = "2.5 mg PO ×1/j"
                        ),
                        InpatientMedicationOrder(
                            drugName = "Ramipril (Triatec)",
                            category = DrugClassCategory.RAAS_INHIBITOR,
                            doseAndRoute = "2.5 mg PO ×1/j"
                        ),
                        InpatientMedicationOrder(
                            drugName = "Dapagliflozine (Forxiga)",
                            category = DrugClassCategory.SGLT2_INHIBITOR,
                            doseAndRoute = "10 mg PO ×1/j"
                        ),
                        InpatientMedicationOrder(
                            drugName = "Furosémide (Lasilix) IV",
                            category = DrugClassCategory.LOOP_DIURETIC,
                            doseAndRoute = "40 mg IVD ×2/j",
                            totalDailyIvLoopDoseMg = 80f
                        ),
                        InpatientMedicationOrder(
                            drugName = "Noradrénaline (Sevrée)",
                            category = DrugClassCategory.INOTROPE_VASOPRESSOR,
                            doseAndRoute = "0.02 µg/kg/min IVSE",
                            infusionRateMcgKgMin = 0.02f,
                            isActive = false
                        )
                    )
                )
            )

            repository.upsertClinicalNote(
                ClinicalNoteEntity(
                    noteId = "NOTE-P2-01",
                    patientId = p2.patientId,
                    timestampEpochMillis = now - 2 * 3_600_000L,
                    authorPhysician = "Dr. Messal",
                    subjective = "Aucune récidive angineuse au repos depuis le contrôle de la fréquence cardiaque. Légère asthénie.",
                    objective = "FA ralentie à 78 bpm, PA 134/76 mmHg. Pouls radial droit bien perçu (test de Barbeau type A).",
                    assessment = "Patiente de 79 ans présentant un NSTEMI, FA paroxystique (CHA2DS2-VASc = 7), et IRC Stade 3b (Créat 1.64 mg/dL, ClCr 28.5 mL/min). En attente de coronarographie.",
                    plan = "1. Suspendre Lovenox / Eliquis avant la coronarographie radiale de 16h00.\n2. Recharge potassique (K+ 3.2 mmol/L) par 3 g de KCl avant le KT.",
                    handoffTodos = listOf(
                        HandoffTodoItem(
                            id = "TODO-P2-1",
                            taskDescription = "Suspendre Lovenox avant coronarographie de 16h00",
                            dueTimeFormatted = "12:00",
                            isCompleted = false,
                            isUrgent = true
                        ),
                        HandoffTodoItem(
                            id = "TODO-P2-2",
                            taskDescription = "Administrer recharge KCl pour K+ à 3.2 mmol/L & recontrôler",
                            dueTimeFormatted = "14:30",
                            isCompleted = false,
                            isUrgent = true
                        )
                    ),
                    activeMedications = listOf(
                        InpatientMedicationOrder(
                            drugName = "Apixaban (Eliquis — Dose Rénale)",
                            category = DrugClassCategory.ANTICOAGULANT_ANTIPLATELET,
                            doseAndRoute = "2.5 mg PO ×2/j (Suspendu pré-coro)",
                            lastDoseGivenEpochMillis = now - 14 * 3_600_000L
                        ),
                        InpatientMedicationOrder(
                            drugName = "Métoprolol LP (Seloken)",
                            category = DrugClassCategory.BETA_BLOCKER,
                            doseAndRoute = "50 mg PO ×1/j"
                        )
                    )
                )
            )
        }
    }
}
