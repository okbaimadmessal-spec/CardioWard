package com.cardioward.local.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class BiologicalSex(val label: String) {
    MALE("Homme"),
    FEMALE("Femme")
}

@Serializable
enum class PatientWardStatus(val label: String, val isUrgent: Boolean) {
    CRITICAL("Critique / Urgent", true),
    STABLE("Stable", false),
    PLANNED_DISCHARGE("Sortie Prévue", false),
    PRE_CATH("Pré-Coro / KT", true),
    POST_INTERVENTION("Post-Intervention", false)
}

@Serializable
enum class PrimaryCardiologyDiagnosis(val displayName: String, val icdCode: String) {
    STEMI("SCA ST+ (STEMI)", "I21.3"),
    NSTEMI("SCA ST- (NSTEMI)", "I21.4"),
    UNSTABLE_ANGINA("Angor Instable", "I20.0"),
    ADHF("Insuffisance Cardiaque Aiguë (OAP / ICA)", "I50.9"),
    VALVULAR_DECOMPENSATED("Valvulopathie Décompensée", "I38"),
    AF_RVR("Fibrillation Atriale Rapide (FA)", "I48.91"),
    COMPLETE_HEART_BLOCK("BAV Complet (3e Degré)", "I44.2"),
    MYOCARDITIS("Myocardite Aiguë", "I40.9"),
    PERICARDITIS("Péricardite Aiguë", "I30.9"),
    INFECTIVE_ENDOCARDITIS("Endocardite Infectieuse", "I33.0"),
    PULMONARY_EMBOLISM("Embolie Pulmonaire Aiguë (EP)", "I26.99")
}

@Serializable
enum class Comorbidity(val label: String) {
    HYPERTENSION("Hypertension Artérielle (HTA)"),
    T2DM("Diabète de Type 2"),
    CKD_STAGE_3A("IRC Stade 3a"),
    CKD_STAGE_3B("IRC Stade 3b"),
    CKD_STAGE_4("IRC Stade 4"),
    CKD_STAGE_5("IRC Stade 5 / Dialyse"),
    DYSLIPIDEMIA("Dyslipidémie"),
    PRIOR_STROKE_TIA("ATCD AVC / AIT"),
    PAD("Artériopathie Oblitérante (AOMI)"),
    PRIOR_MI_PCI_CABG("ATCD IDM / ATL / PAC"),
    HEART_FAILURE("Insuffisance Cardiaque Chronique"),
    ACTIVE_SMOKER("Tabagisme Actif"),
    EX_SMOKER("Tabagisme Sevré"),
    LABILE_INR("INR Labile"),
    ELDERLY_FRAILTY("Fragilité Gériatrique"),
    BLEEDING_PREDISPOSITION("ATCD Saignement Majeur / Anémie")
}

@Serializable
enum class NyhaClass(val grade: Int, val description: String) {
    CLASS_I(1, "I - Aucune limitation de l'activité physique"),
    CLASS_II(2, "II - Limitation légère ; dyspnée aux efforts ordinaires"),
    CLASS_III(3, "III - Limitation marquée ; dyspnée aux efforts modestes"),
    CLASS_IV(4, "IV - Symptômes d'IC au repos ou au moindre effort")
}

@Serializable
enum class CcsAnginaGrade(val grade: Int, val description: String) {
    GRADE_0(0, "0 - Aucun angor"),
    GRADE_I(1, "I - Angor uniquement lors d'efforts intenses ou prolongés"),
    GRADE_II(2, "II - Limitation légère ; angor à la marche >200m ou >1 étage"),
    GRADE_III(3, "III - Limitation marquée ; angor à la marche 100-200m ou 1 étage"),
    GRADE_IV(4, "IV - Angor au moindre effort ou au repos")
}

@Serializable
enum class KillipClass(val grade: Int, val description: String) {
    CLASS_I(1, "I - Pas de signe clinique d'insuffisance cardiaque"),
    CLASS_II(2, "II - Crépitants des bases (<50%), galop B3, turgescence jugulaire"),
    CLASS_III(3, "III - Œdème Aigu du Poumon (OAP franc >50% des champs)"),
    CLASS_IV(4, "IV - Choc cardiogénique ou hypotension (PAS < 90 mmHg)")
}

@Serializable
enum class ForresterSubset(val code: String, val profile: String) {
    SUBSET_I("I - Chaud & Sec", "Perfusion normale & pressions de remplissage normales"),
    SUBSET_II("II - Chaud & Humide", "Congestion pulmonaire sans hypoperfusion"),
    SUBSET_III("III - Froid & Sec", "Hypoperfusion sans congestion pulmonaire (hypovolémie / IDM VD)"),
    SUBSET_IV("IV - Froid & Humide", "Choc cardiogénique (hypoperfusion + congestion)")
}

@Serializable
data class LocalAttachment(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String, // e.g., "12-Lead ECG", "Echo Loop", "Cath Report PDF", "DOC_PHOTO", "LAB_PHOTO", "ECHO_PHOTO"
    val internalFilePath: String, // Relative path inside context.filesDir/attachments/
    val mimeType: String,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val dataUrl: String? = null // Optional base64 data URI for cross-platform Android <-> Windows sync
)

@Serializable
@Entity(
    tableName = "patients",
    indices = [
        Index(value = ["roomNumber", "bedNumber"]),
        Index(value = ["attendingPhysician"]),
        Index(value = ["status"]),
        Index(value = ["nameOrInitials"])
    ]
)
data class PatientEntity(
    @PrimaryKey
    val patientId: String = "CW-${UUID.randomUUID().toString().take(8).uppercase()}",
    val nameOrInitials: String,
    val age: Int,
    val sex: BiologicalSex,
    val weightKg: Float = 75f,
    val contactNextOfKin: String,

    // Hospital Logistics
    val roomNumber: String,
    val bedNumber: String,
    val admissionEpochMillis: Long,
    val expectedDischargeEpochMillis: Long?,
    val attendingPhysician: String,
    val status: PatientWardStatus,

    // Admission Diagnosis & Clinical Presentation
    val primaryDiagnoses: List<PrimaryCardiologyDiagnosis>,
    val comorbidities: List<Comorbidity>,
    val baselineCkdStage: Int = 1, // 1..5
    val symptomOnsetEpochMillis: Long?,
    val chestPainCharacteristics: String,
    val hpiNarrative: String,
    val nyhaClass: NyhaClass,
    val ccsGrade: CcsAnginaGrade,
    val killipClass: KillipClass,
    val forresterSubset: ForresterSubset,

    // Admission Vitals (used for GRACE 2.0 & CRUSADE risk engines)
    val admissionHeartRateBpm: Int = 78,
    val admissionSystolicBpMmHg: Int = 125,
    val admissionDiastolicBpMmHg: Int = 78,
    val cardiacArrestAtAdmission: Boolean = false,
    val stSegmentDeviationOnEcg: Boolean = false,

    // Local Internal Storage Media Attachments (ECG photos, Echo loops, PDFs)
    val attachments: List<LocalAttachment> = emptyList(),
    val isDischarged: Boolean = false,

    // Free-text custom choices (when user's option is not in the preset toggle lists)
    val customStatusLabel: String = "",
    val customDiagnoses: List<String> = emptyList(),
    val customComorbidities: List<String> = emptyList(),
    val customFunctionalNote: String = ""
) {
    val effectiveStatusLabel: String
        get() = customStatusLabel.ifBlank { status.label }

    val allDiagnosisLabels: List<String>
        get() = primaryDiagnoses.map { it.displayName } + customDiagnoses.filter { it.isNotBlank() }

    val allComorbidityLabels: List<String>
        get() = comorbidities.map { it.label } + customComorbidities.filter { it.isNotBlank() }

    val isAmbulatoryOutpatient: Boolean
        get() = roomNumber.equals("CONSULTATION", ignoreCase = true) ||
            roomNumber.equals("AMBULATOIRE", ignoreCase = true) ||
            roomNumber.startsWith("AMB", ignoreCase = true) ||
            bedNumber.equals("EXTERNE", ignoreCase = true) ||
            customStatusLabel.startsWith("AMB:", ignoreCase = true)

    val ambulatoryConsultationType: String
        get() = when {
            customStatusLabel.startsWith("AMB:", ignoreCase = true) ->
                customStatusLabel.removePrefix("AMB:").trim().ifBlank { "CONSULTATION_CARDIO" }
            bedNumber.isNotBlank() && !bedNumber.equals("EXTERNE", ignoreCase = true) -> bedNumber
            else -> "CONSULTATION_CARDIO"
        }
}
