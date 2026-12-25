package com.cardioward.local.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ExamModality(val label: String) {
    TTE("Transthoracique (ETT)"),
    TEE("Transœsophagienne (ETO)")
}

@Serializable
enum class AcousticWindowQuality(val label: String) {
    GOOD("Bonne"),
    FAIR("Moyenne"),
    POOR("Médiocre / Difficile")
}

@Serializable
enum class LvefMethod(val label: String) {
    SIMPSONS_BIPLANE("Simpson Biplan"),
    TEICHHOLZ("Teichholz"),
    VISUAL_ESTIMATE("Estimation Visuelle")
}

@Serializable
enum class WallMotionScore(val score: Int, val label: String) {
    NORMOKINETIC(1, "Normokinétique"),
    HYPOKINETIC(2, "Hypokinétique"),
    AKINETIC(3, "Akinétique"),
    DYSKINETIC(4, "Dyskinétique"),
    ANEURYSMAL(5, "Anévrismal")
}

@Serializable
enum class MyocardialTerritory(val label: String) {
    ANTERIOR("Antérieur"),
    SEPTAL("Septal"),
    INFERIOR("Inférieur"),
    LATERAL("Latéral"),
    APICAL("Apical")
}

@Serializable
enum class ValvularSeverity(val grade: Int, val label: String) {
    NONE(0, "Aucune"),
    TRACE(1, "Minime / Trace"),
    MILD(2, "Légère (Grade I)"),
    MODERATE(3, "Modérée (Grade II-III)"),
    SEVERE(4, "Sévère (Grade IV)")
}

@Serializable
@Entity(
    tableName = "echo_reports",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["patientId", "examDateEpochMillis"])
    ]
)
data class EchoReportEntity(
    @PrimaryKey
    val echoId: String = UUID.randomUUID().toString(),
    val patientId: String,

    // Exam Details
    val examDateEpochMillis: Long,
    val modality: ExamModality = ExamModality.TTE,
    val operatorName: String,
    val acousticWindow: AcousticWindowQuality,

    // Left Ventricle Dimensions & Systolic Function
    val lveddMm: Float,                // 30 - 85 mm
    val lvesdMm: Float,                // 15 - 75 mm
    val ivsdMm: Float,                 // 5 - 30 mm
    val lvpwdMm: Float,                // 5 - 30 mm
    val lvefPercent: Float,            // 5 - 85 %
    val lvefMethod: LvefMethod,
    val regionalWallMotion: Map<MyocardialTerritory, WallMotionScore>,
    val segment17PolarScores: Map<Int, WallMotionScore> = emptyMap(), // Segments 1..17

    // Diastolic Function
    val eaRatio: Float?,
    val eePrimeSeptal: Float?,
    val eePrimeLateral: Float?,
    val eePrimeAverage: Float?,
    val laviMlM2: Float?,              // Left Atrial Volume Index (mL/m²)
    val decelerationTimeMs: Int?,

    // Right Ventricle & Hemodynamics
    val rvBasalDiameterMm: Float?,
    val tapseMm: Float?,
    val rvSPrimeCmS: Float?,
    val rvFacPercent: Float?,
    val trVmaxMs: Float?,              // TR Vmax (m/s)
    val ivcDiameterMm: Float?,         // IVC diameter (mm)
    val ivcCollapsibilityGreater50: Boolean = true,
    val estimatedRapMmHg: Int?,        // 3, 8, or 15 mmHg based on IVC
    val estimatedPaspMmHg: Float?,     // 4 * (TR Vmax)^2 + RAP

    // Valvular Pathology
    val aorticStenosis: ValvularSeverity = ValvularSeverity.NONE,
    val aorticRegurgitation: ValvularSeverity = ValvularSeverity.NONE,
    val meanAorticGradientMmHg: Float? = null,
    val aorticValveAreaCm2: Float? = null, // Vmax / Continuity equation

    val mitralStenosis: ValvularSeverity = ValvularSeverity.NONE,
    val mitralRegurgitation: ValvularSeverity = ValvularSeverity.NONE,
    val mitralEroaCm2: Float? = null,
    val mitralRegurgitantVolumeMl: Float? = null,

    val tricuspidRegurgitation: ValvularSeverity = ValvularSeverity.NONE,
    val pulmonaryRegurgitation: ValvularSeverity = ValvularSeverity.NONE,

    // Pericardium & Extras
    val pericardialEffusionSizeMm: Float = 0f,
    val tamponadePhysiologyPresent: Boolean = false,
    val intracardiacThrombusDetected: Boolean = false,
    val vegetationDetected: Boolean = false,
    val spontaneousEchoContrast: Boolean = false,
    val summaryConclusion: String = "",
    val customFindings: List<String> = emptyList()
)
