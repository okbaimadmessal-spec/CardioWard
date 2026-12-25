package com.cardioward.local.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class HandoffTodoItem(
    val id: String = UUID.randomUUID().toString(),
    val taskDescription: String, // e.g., "Check K+ at 14:00", "Hold Enoxaparin before cath at 16:00"
    val dueTimeFormatted: String,
    val isCompleted: Boolean = false,
    val isUrgent: Boolean = false
)

@Serializable
enum class DrugClassCategory(val label: String) {
    ANTICOAGULANT_ANTIPLATELET("Anticoagulants & Antiagrégants"),
    BETA_BLOCKER("Bêta-Bloquants & Ivabradine"),
    RAAS_INHIBITOR("IEC / ARA2 / ARNI (Entresto)"),
    SGLT2_INHIBITOR("Inhibiteurs SGLT2 (Gliflozines)"),
    MRA("Antialdostérones (ARM)"),
    LOOP_DIURETIC("Diurétiques de l'Anse (IV / PO)"),
    THIAZIDE_DIURETIC("Diurétiques Thiazidiques & Séquentiels"),
    INOTROPE_VASOPRESSOR("Inotropes & Vasopresseurs (PSE IV)"),
    VASODILATOR_NITRATE("Vasodilatateurs, Dérivés Nitrés, I. Calciques & Anti-Angineux"),
    ANTIARRHYTHMIC("Antiarythmiques & Bradycardisants (IV / PO)"),
    STATIN_LIPID("Statines & Hypolipémiants"),
    PERICARDITIS_ANTI_INFLAMMATORY("Colchicine, Anti-Inflammatoires & IPP"),
    OTHER_CUSTOM("Autre / Classe Personnalisée"),
    THROMBOLYTIC_FIBRINOLYTIC("Fibrinolytiques & Thrombolytiques (IV)"),
    ANTIDOTE_REVERSAL("Antidotes & Réversion d'Urgence"),
    CARDIOMYOPATHY_SPECIFIC("Cardiomyopathies Spécifiques (CMH / Amylose)"),
    PULMONARY_HYPERTENSION("Traitements Spécifiques HTAP"),
    ELECTROLYTE_METABOLIC_IRON("Électrolytes, Hyperkaliémie & Fer IV"),
    ENDOCARDITIS_ANTIBIOTIC_SEDATION("Antibiotiques Endocardite & Sédation IV")
}

@Serializable
data class InpatientMedicationOrder(
    val orderId: String = UUID.randomUUID().toString(),
    val drugName: String,
    val category: DrugClassCategory,
    val doseAndRoute: String,                     // e.g., "Apixaban 5mg PO BID", "Furosemide 40mg IV"
    val lastDoseGivenEpochMillis: Long? = null,   // Essential for anticoagulants pre-cath
    val totalDailyIvLoopDoseMg: Float? = null,    // Tracked for Loop Diuretics
    val infusionRateMcgKgMin: Float? = null,      // Tracked for Inotropes/Vasopressors (Norepi/Dobutamine)
    val isActive: Boolean = true,
    val customCategoryLabel: String = "",
    val notes: String = ""                        // Free space for dilution, titration target, or hold rules
) {
    val effectiveCategoryLabel: String
        get() = customCategoryLabel.ifBlank { category.label }
}

@Serializable
@Entity(
    tableName = "clinical_notes",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["patientId", "timestampEpochMillis"])
    ]
)
data class ClinicalNoteEntity(
    @PrimaryKey
    val noteId: String = UUID.randomUUID().toString(),
    val patientId: String,
    val timestampEpochMillis: Long = System.currentTimeMillis(),
    val authorPhysician: String,

    // SOAP Structured Tabs
    val subjective: String,
    val objective: String,
    val assessment: String,
    val plan: String,

    // Daily Ward Round Handoff To-Do Checklist
    val handoffTodos: List<HandoffTodoItem> = emptyList(),

    // Active Inpatient Medication & Prescription Ledger snapshot
    val activeMedications: List<InpatientMedicationOrder> = emptyList()
)
