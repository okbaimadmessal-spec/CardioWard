package com.cardioward.local.domain.calculator

import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.Comorbidity
import com.cardioward.local.data.local.entity.KillipClass
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.PatientEntity
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

enum class EscCvRiskCategory(
    val label: String,
    val targetLdlMgDl: Float,
    val targetLdlMmolL: Float,
    val description: String
) {
    EXTREME(
        label = "Risque Extrême",
        targetLdlMgDl = 40f,
        targetLdlMmolL = 1.0f,
        description = "MCSA avec récidive d'événement vasculaire < 2 ans sous statine à dose maximale tolérée"
    ),
    VERY_HIGH(
        label = "Très Haut Risque",
        targetLdlMgDl = 55f,
        targetLdlMmolL = 1.4f,
        description = "SCA / MCSA documentée, Diabète avec atteinte d'organe cible, ou IRC sévère (DFGe < 30)"
    ),
    HIGH(
        label = "Haut Risque",
        targetLdlMgDl = 70f,
        targetLdlMmolL = 1.8f,
        description = "IRC modérée (DFGe 30-59), Diabète sans atteinte d'organe ≥10 ans, ou facteur de risque isolé très élevé"
    )
}

data class NoacDosingRecommendation(
    val crClMlMin: Float,
    val apixabanDose: String,
    val rivaroxabanDose: String,
    val edoxabanDose: String,
    val dabigatranDose: String
)

data class GraceRiskResult(
    val totalPoints: Int,
    val inHospitalMortalityRiskPercent: Float,
    val riskCategory: String
)

data class CrusadeBleedingResult(
    val score: Int,
    val majorBleedingRiskPercent: Float,
    val riskCategory: String
)

data class LdlTargetEvaluation(
    val category: EscCvRiskCategory,
    val currentLdlMgDl: Float,
    val targetLdlMgDl: Float,
    val requiredReductionPercent: Float,
    val clinicalRecommendation: String
)

object ClinicalCalculators {

    /**
     * 2021 CKD-EPI Creatinine Equation (race-free) for eGFR (mL/min/1.73m²).
     */
    fun calculateCkdEpiEgfr(
        serumCreatinineMgDl: Float,
        age: Int,
        sex: BiologicalSex
    ): Float {
        if (serumCreatinineMgDl <= 0f) return 0f
        val kappa = if (sex == BiologicalSex.FEMALE) 0.7f else 0.9f
        val alpha = if (sex == BiologicalSex.FEMALE) -0.241f else -0.302f
        val sexMultiplier = if (sex == BiologicalSex.FEMALE) 1.012f else 1.0f

        val scrOverKappa = serumCreatinineMgDl / kappa
        val minTerm = min(scrOverKappa, 1.0f).toDouble().pow(alpha.toDouble())
        val maxTerm = max(scrOverKappa, 1.0f).toDouble().pow(-1.200)
        val ageTerm = 0.9938.pow(age.toDouble())

        val egfr = 142.0 * minTerm * maxTerm * ageTerm * sexMultiplier
        return ((egfr * 10.0).roundToInt() / 10f)
    }

    /**
     * Cockcroft-Gault Creatinine Clearance (mL/min) + automatic NOAC renal dosing guidance.
     */
    fun calculateCockcroftGaultAndNoacDosing(
        age: Int,
        weightKg: Float,
        serumCreatinineMgDl: Float,
        sex: BiologicalSex
    ): NoacDosingRecommendation {
        if (serumCreatinineMgDl <= 0f || weightKg <= 0f) {
            return NoacDosingRecommendation(0f, "N/A", "N/A", "N/A", "N/A")
        }
        val baseCrCl = ((140 - age) * weightKg) / (72f * serumCreatinineMgDl)
        val crCl = ((if (sex == BiologicalSex.FEMALE) baseCrCl * 0.85f else baseCrCl) * 10).roundToInt() / 10f

        // Apixaban ABC criteria: Age >= 80, Body weight <= 60kg, Creatinine >= 1.5 mg/dL
        val abcCount = (if (age >= 80) 1 else 0) +
            (if (weightKg <= 60f) 1 else 0) +
            (if (serumCreatinineMgDl >= 1.5f) 1 else 0)

        val apixaban = when {
            crCl < 15f -> "Contre-indiqué si ClCr < 15 mL/min hors dialyse (ou 2.5 mg ×2/j avec prudence)"
            abcCount >= 2 || crCl in 15f..29.9f -> "2.5 mg PO ×2/j (Dose réduite : ≥2 critères ABC ou ClCr 15–29 mL/min)"
            else -> "5 mg PO ×2/j (Dose standard)"
        }

        val rivaroxaban = when {
            crCl < 15f -> "Contre-indiqué (ClCr < 15 mL/min)"
            crCl < 50f -> "15 mg PO ×1/j au repas (Adaptation rénale pour ClCr 15–49 mL/min)"
            else -> "20 mg PO ×1/j au repas (Dose standard)"
        }

        val edoxaban = when {
            crCl < 15f -> "Contre-indiqué (ClCr < 15 mL/min)"
            crCl > 95f -> "Prudence : Efficacité réduite si hyperfiltration (ClCr > 95 mL/min)"
            crCl <= 50f || weightKg <= 60f -> "30 mg PO ×1/j (Dose réduite pour ClCr 15–50 ou poids ≤60 kg)"
            else -> "60 mg PO ×1/j (Dose standard)"
        }

        val dabigatran = when {
            crCl < 30f -> "Contre-indiqué en Europe (ClCr < 30 mL/min)"
            crCl < 50f || age >= 80 -> "110 mg PO ×2/j (Dose réduite pour ClCr 30–49 ou Âge ≥80 ans)"
            else -> "150 mg PO ×2/j (Dose standard)"
        }

        return NoacDosingRecommendation(
            crClMlMin = crCl,
            apixabanDose = apixaban,
            rivaroxabanDose = rivaroxaban,
            edoxabanDose = edoxaban,
            dabigatranDose = dabigatran
        )
    }

    /**
     * CHA2DS2-VASc Score automatically derived from PatientEntity demographics & comorbidities.
     */
    fun calculateCha2ds2Vasc(patient: PatientEntity, latestLvef: Float? = null): Pair<Int, String> {
        var score = 0
        val c = patient.comorbidities

        // C: Congestive Heart Failure or LVEF <= 40%
        if (Comorbidity.HEART_FAILURE in c || (latestLvef != null && latestLvef <= 40f)) score += 1
        // H: Hypertension
        if (Comorbidity.HYPERTENSION in c) score += 1
        // A2: Age >= 75 (+2) or Age 65-74 (+1)
        if (patient.age >= 75) score += 2 else if (patient.age in 65..74) score += 1
        // D: Diabetes Mellitus
        if (Comorbidity.T2DM in c) score += 1
        // S2: Prior Stroke / TIA / Thromboembolism (+2)
        if (Comorbidity.PRIOR_STROKE_TIA in c) score += 2
        // V: Vascular disease (Prior MI, PAD, or aortic plaque)
        if (Comorbidity.PAD in c || Comorbidity.PRIOR_MI_PCI_CABG in c) score += 1
        // Sc: Sex category (Female +1)
        if (patient.sex == BiologicalSex.FEMALE) score += 1

        val recommendation = when {
            patient.sex == BiologicalSex.FEMALE && score == 1 -> "Risque faible (0 pt hors sexe) : Aucune anticoagulation requise"
            score == 0 -> "Risque faible : Aucune anticoagulation requise"
            (patient.sex == BiologicalSex.MALE && score == 1) ||
                (patient.sex == BiologicalSex.FEMALE && score == 2) -> "Risque intermédiaire : Envisager anticoagulation orale (Classe IIa)"
            else -> "Haut risque thromboembolique : Anticoagulation orale (AOD privilégié) Classe I indiquée"
        }
        return score to recommendation
    }

    /**
     * HAS-BLED Score automatically checked against patient comorbidities & labs.
     */
    fun calculateHasBled(
        patient: PatientEntity,
        latestLab: LabResultEntity?,
        onAntiplateletOrNsaid: Boolean = false
    ): Pair<Int, String> {
        var score = 0
        val c = patient.comorbidities

        // H: Uncontrolled Hypertension (SBP > 160 mmHg)
        if (patient.admissionSystolicBpMmHg > 160) score += 1
        // A: Abnormal renal (Cr >= 2.26 mg/dL or Stage 4/5 CKD) or liver function (AST/ALT > 3x, Bilirubin > 2x)
        if ((latestLab?.serumCreatinineMgDl ?: 0f) >= 2.26f ||
            Comorbidity.CKD_STAGE_4 in c || Comorbidity.CKD_STAGE_5 in c
        ) score += 1
        if ((latestLab?.totalBilirubinMgDl ?: 0f) > 2.4f || (latestLab?.astUL ?: 0f) > 120f) score += 1
        // S: Stroke history
        if (Comorbidity.PRIOR_STROKE_TIA in c) score += 1
        // B: Bleeding history or predisposition / anemia
        if (Comorbidity.BLEEDING_PREDISPOSITION in c || (latestLab?.hemoglobinGDl ?: 14f) < 11f) score += 1
        // L: Labile INR
        if (Comorbidity.LABILE_INR in c) score += 1
        // E: Elderly (Age > 65)
        if (patient.age > 65) score += 1
        // D: Drugs (concomitant antiplatelets/NSAIDs)
        if (onAntiplateletOrNsaid) score += 1

        val interpretation = if (score >= 3) {
            "Haut Risque Hémorragique (HAS-BLED ≥ 3) : Corriger les facteurs modifiables, IPP systématique, suivi rapproché"
        } else {
            "Risque Hémorragique Faible à Modéré (HAS-BLED < 3)"
        }
        return score to interpretation
    }

    /**
     * GRACE 2.0 ACS In-Hospital Mortality Risk Score.
     */
    fun calculateGraceScore(
        patient: PatientEntity,
        latestLab: LabResultEntity?
    ): GraceRiskResult {
        val agePts = when {
            patient.age < 30 -> 0
            patient.age in 30..39 -> 8
            patient.age in 40..49 -> 25
            patient.age in 50..59 -> 41
            patient.age in 60..69 -> 58
            patient.age in 70..79 -> 75
            patient.age in 80..89 -> 91
            else -> 100
        }

        val hr = patient.admissionHeartRateBpm
        val hrPts = when {
            hr < 50 -> 0
            hr in 50..69 -> 3
            hr in 70..89 -> 9
            hr in 90..109 -> 15
            hr in 110..149 -> 24
            hr in 150..199 -> 38
            else -> 46
        }

        val sbp = patient.admissionSystolicBpMmHg
        val sbpPts = when {
            sbp < 80 -> 58
            sbp in 80..99 -> 53
            sbp in 100..119 -> 43
            sbp in 120..139 -> 34
            sbp in 140..159 -> 24
            sbp in 160..199 -> 10
            else -> 0
        }

        val cr = latestLab?.serumCreatinineMgDl ?: 1.0f
        val crPts = when {
            cr < 0.4f -> 1
            cr < 0.8f -> 4
            cr < 1.2f -> 7
            cr < 1.6f -> 10
            cr < 2.0f -> 13
            cr < 4.0f -> 21
            else -> 28
        }

        val killipPts = when (patient.killipClass) {
            KillipClass.CLASS_I -> 0
            KillipClass.CLASS_II -> 20
            KillipClass.CLASS_III -> 39
            KillipClass.CLASS_IV -> 59
        }

        val arrestPts = if (patient.cardiacArrestAtAdmission) 39 else 0
        val stDevPts = if (patient.stSegmentDeviationOnEcg) 28 else 0
        val troponinElevatedPts = if ((latestLab?.hsTroponinNgL ?: 0f) > 14f) 14 else 0

        val total = agePts + hrPts + sbpPts + crPts + killipPts + arrestPts + stDevPts + troponinElevatedPts
        val mortalityPct = when {
            total <= 88 -> 0.8f
            total <= 108 -> 1.6f
            total <= 125 -> 2.9f
            total <= 140 -> 5.0f
            total <= 165 -> 9.5f
            else -> 18.0f
        }
        val category = when {
            total <= 108 -> "Risque Faible (≤108 pts)"
            total <= 140 -> "Risque Intermédiaire (109–140 pts)"
            else -> "Haut Risque (>140 pts — Stratégie Invasive Précoce <24h indiquée)"
        }
        return GraceRiskResult(total, mortalityPct, category)
    }

    /**
     * CRUSADE In-Hospital Major Bleeding Score.
     */
    fun calculateCrusadeScore(
        patient: PatientEntity,
        latestLab: LabResultEntity?
    ): CrusadeBleedingResult {
        val hct = latestLab?.hematocritPercent ?: ((latestLab?.hemoglobinGDl ?: 13.5f) * 3f)
        val hctPts = when {
            hct < 31f -> 9
            hct < 34f -> 7
            hct < 37f -> 3
            hct < 40f -> 2
            else -> 0
        }

        val crCl = calculateCockcroftGaultAndNoacDosing(
            patient.age,
            patient.weightKg,
            latestLab?.serumCreatinineMgDl ?: 1.0f,
            patient.sex
        ).crClMlMin
        val crClPts = when {
            crCl <= 15f -> 39
            crCl <= 30f -> 35
            crCl <= 60f -> 28
            crCl <= 90f -> 17
            crCl <= 120f -> 7
            else -> 0
        }

        val hrPts = when {
            patient.admissionHeartRateBpm <= 70 -> 0
            patient.admissionHeartRateBpm <= 80 -> 1
            patient.admissionHeartRateBpm <= 90 -> 3
            patient.admissionHeartRateBpm <= 100 -> 6
            patient.admissionHeartRateBpm <= 110 -> 8
            patient.admissionHeartRateBpm <= 120 -> 10
            else -> 11
        }

        val sexPts = if (patient.sex == BiologicalSex.FEMALE) 8 else 0
        val hfPts = if (patient.killipClass != KillipClass.CLASS_I) 7 else 0
        val vascularPts = if (
            Comorbidity.PAD in patient.comorbidities ||
            Comorbidity.PRIOR_STROKE_TIA in patient.comorbidities
        ) 6 else 0
        val dmPts = if (Comorbidity.T2DM in patient.comorbidities) 6 else 0
        val sbpPts = when {
            patient.admissionSystolicBpMmHg <= 90 -> 10
            patient.admissionSystolicBpMmHg <= 100 -> 8
            patient.admissionSystolicBpMmHg <= 120 -> 5
            patient.admissionSystolicBpMmHg <= 180 -> 1
            patient.admissionSystolicBpMmHg <= 200 -> 3
            else -> 5
        }

        val score = hctPts + crClPts + hrPts + sexPts + hfPts + vascularPts + dmPts + sbpPts
        val (riskPct, category) = when {
            score <= 20 -> 3.1f to "Risque Hémorragique Très Faible (≤20)"
            score <= 30 -> 5.5f to "Risque Hémorragique Faible (21–30)"
            score <= 40 -> 8.6f to "Risque Hémorragique Modéré (31–40)"
            score <= 50 -> 11.9f to "Haut Risque Hémorragique (41–50)"
            else -> 19.5f to "Très Haut Risque Hémorragique (>50 — Abord radial & IPP obligatoires)"
        }
        return CrusadeBleedingResult(score, riskPct, category)
    }

    /**
     * ESC LDL-C Target Calculator with therapy escalation recommendation.
     */
    fun evaluateEscLdlTarget(
        riskCategory: EscCvRiskCategory,
        currentLdlMgDl: Float
    ): LdlTargetEvaluation {
        val target = riskCategory.targetLdlMgDl
        val reductionNeeded = if (currentLdlMgDl > target && currentLdlMgDl > 0f) {
            (((currentLdlMgDl - target) / currentLdlMgDl) * 100f * 10).roundToInt() / 10f
        } else {
            0f
        }

        // ESC guidelines require BOTH <target AND >=50% reduction from baseline for High/Very High risk
        val rec = when {
            currentLdlMgDl <= target -> "Objectif ESC atteint (< ${target.toInt()} mg/dL). Maintenir le traitement hypolipémiant de haute intensité."
            reductionNeeded > 50f -> "Réduction >50% requise : Statine haute intensité (Atorvastatine 80mg ou Rosuvastatine 40mg) + Ézétimibe 10mg d'emblée ; ajouter anti-PCSK9 / Inclisiran si non-atteinte."
            reductionNeeded > 25f -> "Initier/majorer Statine Haute Intensité + Ézétimibe 10mg en bithérapie."
            else -> "Majorer Statine ou associer Ézétimibe 10mg pour atteindre < ${target.toInt()} mg/dL (< ${riskCategory.targetLdlMmolL} mmol/L)."
        }

        return LdlTargetEvaluation(
            category = riskCategory,
            currentLdlMgDl = currentLdlMgDl,
            targetLdlMgDl = target,
            requiredReductionPercent = reductionNeeded,
            clinicalRecommendation = rec
        )
    }

    /**
     * Echocardiographic Pulmonary Artery Systolic Pressure (PASP = 4 * TR_Vmax^2 + RAP).
     * RAP is estimated from IVC diameter (<=21 mm vs >21 mm) and inspiratory collapse (>50% vs <50%).
     */
    fun calculateEchoPasp(
        trVmaxMs: Float?,
        ivcDiameterMm: Float?,
        ivcCollapsibilityGreater50: Boolean
    ): Pair<Int?, Float?> {
        val rap = ivcDiameterMm?.let { ivc ->
            when {
                ivc <= 21f && ivcCollapsibilityGreater50 -> 3
                ivc > 21f && !ivcCollapsibilityGreater50 -> 15
                else -> 8
            }
        }
        val pasp = if (trVmaxMs != null && trVmaxMs > 0f && rap != null) {
            val raw = 4f * trVmaxMs * trVmaxMs + rap
            (raw * 10).roundToInt() / 10f
        } else {
            null
        }
        return rap to pasp
    }
}
