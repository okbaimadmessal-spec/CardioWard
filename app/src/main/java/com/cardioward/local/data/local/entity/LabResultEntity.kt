package com.cardioward.local.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class PotassiumAlertState(val label: String) {
    SEVERE_HYPOKALEMIA("Hypokaliémie Sévère (< 3.0 mmol/L)"),
    MILD_HYPOKALEMIA("Hypokaliémie Modérée (3.0 - 3.4 mmol/L)"),
    NORMOKALEMIA("Kaliémie Cible Cardio (3.5 - 5.0 mmol/L)"),
    MILD_HYPERKALEMIA("Hyperkaliémie Modérée (5.1 - 5.9 mmol/L)"),
    SEVERE_HYPERKALEMIA("Hyperkaliémie Critique (>= 6.0 mmol/L)")
}

@Serializable
@Entity(
    tableName = "lab_results",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["patientId"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["patientId", "collectedAtEpochMillis"])
    ]
)
data class LabResultEntity(
    @PrimaryKey
    val labId: String = UUID.randomUUID().toString(),
    val patientId: String,
    val collectedAtEpochMillis: Long,

    // 1. Cardiac Biomarkers & Remodeling
    val hsTroponinNgL: Float? = null,        // High-sensitivity Troponin H0 (ng/L)
    val troponinH3NgL: Float? = null,        // High-sensitivity Troponin H+3 (ng/L) for delta kinetic
    val ntProBnpPgMl: Float? = null,         // NT-proBNP (pg/mL)
    val bnpPgMl: Float? = null,              // BNP (pg/mL)
    val ckMbNgMl: Float? = null,             // CK-MB (ng/mL)
    val cpkTotalUL: Float? = null,           // Total CPK / CK (U/L)
    val myoglobinNgMl: Float? = null,        // Myoglobin (ng/mL)
    val copeptinPmolL: Float? = null,        // Copeptin (pmol/L) — ultra-early rule-out SCA
    val sst2NgMl: Float? = null,             // Soluble ST2 (ng/mL) — HF remodeling & fibrosis
    val galectin3NgMl: Float? = null,        // Galectin-3 (ng/mL)
    val homocysteineUmolL: Float? = null,    // Homocysteine (µmol/L)
    val ldhUL: Float? = null,                // LDH (U/L)

    // 2. Renal, Extended Electrolytes, Acid-Base & Urinary Panel
    val serumCreatinineMgDl: Float? = null,  // Serum Creatinine (mg/dL)
    val calculatedEgfrMlMin: Float? = null,  // Auto-calculated via 2021 CKD-EPI formula (mL/min/1.73m²)
    val cockcroftClearanceMlMin: Float? = null, // Cockcroft-Gault Creatinine Clearance (mL/min) for DOAC dosing
    val cystatinCMgL: Float? = null,         // Cystatin C (mg/L)
    val bunMgDl: Float? = null,              // Blood Urea Nitrogen / Urée (mg/dL)
    val potassiumMmolL: Float? = null,       // K+ (mmol/L)
    val sodiumMmolL: Float? = null,          // Na+ (mmol/L)
    val chlorideMmolL: Float? = null,        // Cl- (mmol/L) — hypochloremia in diuretic resistance
    val bicarbonateVenousMmolL: Float? = null, // Venous Bicarbonate / Réserve Alcaline (mmol/L)
    val anionGapMmolL: Float? = null,        // Anion Gap / Trou Anionique (mmol/L)
    val plasmaOsmolalityMosmKg: Float? = null, // Plasma Osmolality (mOsm/kg)
    val magnesiumMgDl: Float? = null,        // Mg2+ (mg/dL)
    val calciumMgDl: Float? = null,          // Ca2+ (mg/dL)
    val phosphorusMgDl: Float? = null,       // Phosphorus (mg/dL)
    val uricAcidMgDl: Float? = null,         // Uric Acid (mg/dL)
    val urineAcrMgG: Float? = null,          // Urine Albumin-to-Creatinine Ratio (mg/g)
    val urineSodiumMmolL: Float? = null,     // Spot Urine Sodium / Natriurèse (mmol/L)
    val urinePotassiumMmolL: Float? = null,  // Spot Urine Potassium / Kaliurèse (mmol/L)
    val fractionalExcretionNaPercent: Float? = null, // FENa (%)
    val proteinuria24hG: Float? = null,      // 24h Proteinuria (g/24h)

    // 3. Hemostasis, Coagulation & Thrombosis
    val inr: Float? = null,
    val ptSeconds: Float? = null,
    val apttSeconds: Float? = null,
    val antiXaUiMl: Float? = null,           // Anti-Xa activity (IU/mL) for LMWH / UFH
    val plateletsKUl: Float? = null,         // 10^3 / uL (G/L)
    val dDimerNgMl: Float? = null,
    val fibrinogenGL: Float? = null,         // Fibrinogen (g/L)
    val fibrinMonomersMgL: Float? = null,    // Fibrin Monomers (mg/L)
    val antithrombinPercent: Float? = null,  // Antithrombin III (%)
    val factorVPercent: Float? = null,       // Factor V (%) — acute cardiogenic shock liver

    // 4. Metabolic, Extended Lipids, Liver & Nutrition
    val fastingGlucoseMgDl: Float? = null,
    val hba1cPercent: Float? = null,
    val totalCholesterolMgDl: Float? = null, // Total Cholesterol (mg/dL)
    val ldlCholesterolMgDl: Float? = null,
    val hdlCholesterolMgDl: Float? = null,
    val nonHdlCholesterolMgDl: Float? = null,// Non-HDL Cholesterol (mg/dL)
    val triglyceridesMgDl: Float? = null,
    val apoBGdL: Float? = null,              // Apolipoprotein B (g/L)
    val lpaMgDl: Float? = null,              // Lipoprotein(a) Lp(a) (mg/dL)
    val astUL: Float? = null,
    val altUL: Float? = null,
    val ggtUL: Float? = null,                // Gamma-GT (U/L)
    val alkalinePhosphataseUL: Float? = null,// Alkaline Phosphatase / PAL (U/L)
    val totalBilirubinMgDl: Float? = null,
    val directBilirubinMgDl: Float? = null,  // Direct / Conjugated Bilirubin (mg/dL)
    val albuminGDl: Float? = null,           // Serum Albumin (g/dL)
    val prealbuminGDl: Float? = null,        // Prealbumin / Transthyretin (g/L)

    // 5. CBC, Inflammatory, Iron & Endocrine
    val hemoglobinGDl: Float? = null,
    val hematocritPercent: Float? = null,    // Used in CRUSADE bleeding score
    val wbcKUl: Float? = null,
    val crpMgL: Float? = null,
    val esrMmHr: Float? = null,
    val procalcitoninNgMl: Float? = null,    // Procalcitonin (ng/mL)
    val ferritinNgMl: Float? = null,         // Ferritin (ng/mL) — HF iron deficiency workup
    val transferrinSatPercent: Float? = null,// TSAT (%) — < 20% indicates iron deficiency in HF
    val serumIronMcgDl: Float? = null,       // Serum Iron (µg/dL)
    val tshMiuL: Float? = null,              // TSH (mIU/L) — AF & Amiodarone workup
    val freeT4NgDl: Float? = null,           // Free T4 (ng/dL)
    val cortisolUgDl: Float? = null,         // Serum Cortisol (µg/dL)

    // 6. Arterial / Venous Blood Gas (ABG/VBG) & Tissue Perfusion
    val arterialPh: Float? = null,
    val pao2MmHg: Float? = null,
    val paco2MmHg: Float? = null,
    val hco3MmolL: Float? = null,
    val baseExcessMmolL: Float? = null,      // Base Excess BE (mmol/L)
    val lactateMmolL: Float? = null,         // Arterial/Venous Lactate (mmol/L)
    val sao2Percent: Float? = null,
    val svo2Percent: Float? = null,          // Mixed/Central Venous O2 Saturation SvO2/ScvO2 (%)
    val carboxyhemoglobinPercent: Float? = null, // HbCO (%)
    val methemoglobinPercent: Float? = null, // MetHb (%)

    // 7. Free-Input Custom Lab Tests (e.g. "Digoxin: 1.1 ng/mL", "Aldostérone: 180 pg/mL")
    val customLabs: List<String> = emptyList()
) {
    val potassiumAlertState: PotassiumAlertState?
        get() = potassiumMmolL?.let { k ->
            when {
                k < 3.0f -> PotassiumAlertState.SEVERE_HYPOKALEMIA
                k < 3.5f -> PotassiumAlertState.MILD_HYPOKALEMIA
                k <= 5.0f -> PotassiumAlertState.NORMOKALEMIA
                k < 6.0f -> PotassiumAlertState.MILD_HYPERKALEMIA
                else -> PotassiumAlertState.SEVERE_HYPERKALEMIA
            }
        }

    /** Relative delta % between H0 and H+3 troponin when both are present. */
    val troponinDeltaPercent: Float?
        get() {
            val h0 = hsTroponinNgL ?: return null
            val h3 = troponinH3NgL ?: return null
            if (h0 <= 0f) return null
            return ((h3 - h0) / h0) * 100f
        }
}
