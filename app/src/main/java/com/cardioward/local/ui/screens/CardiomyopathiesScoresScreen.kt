package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.ui.theme.CardioTheme
import kotlin.math.exp
import kotlin.math.pow

/**
 * 8 Scores et Algorithmes Décisionnels de Cardiomyopathies & Mort Subite :
 * Score ESC HCM Risk-SCD (5 ans), Critères ACC/AHA 2020 DAI, Classification Mayo Amylose Cardiaque,
 * Score HFA-PEFF Étape 2, Score H2FPEF, Critères Révisés 2010 ARVC, Score InterTAK, Critères Lake Louise 2018.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CardiomyopathiesScoresView(chart: PatientCompleteChart? = null) {
    val cmpColors = CardioTheme.colors
    val CmpRose = MaterialTheme.colorScheme.primary
    val AlertCrimson = cmpColors.critical
    val EmeraldOk = cmpColors.stable
    val DeepNavy = MaterialTheme.colorScheme.onSurface
    val p = chart?.patient
    val lastEcho = chart?.echoReports?.maxByOrNull { it.examDateEpochMillis }
    val allCmpIds = listOf(
        "HCM_SCD", "AHA_HCM", "AMYLOID_MAYO", "HFA_PEFF",
        "H2FPEF", "ARVC_2010", "INTERTAK", "LAKE_LOUISE"
    )
    val expandedIds = remember { mutableStateListOf<String>() }
    fun isOpen(id: String) = id in expandedIds
    fun toggle(id: String) {
        if (id in expandedIds) {
            expandedIds.remove(id)
        } else {
            expandedIds.clear()
            expandedIds.add(id)
        }
    }

    ScoreListHeaderBar(
        title = "🫀 Cardiomyopathies & Mort Subite (8)",
        subtitle = "Stratification du risque rythmique, DAI en prévention primaire, amylose, HFpEF, ARVC & Takotsubo",
        allExpanded = expandedIds.size == allCmpIds.size,
        onToggleAll = {
            if (expandedIds.size == allCmpIds.size) expandedIds.clear()
            else { expandedIds.clear(); expandedIds.addAll(allCmpIds) }
        }
    )

    // =========================================================================================
    // 1. SCORE ESC HCM RISK-SCD (5 ANS)
    // =========================================================================================
    var hcmAgeText by remember { mutableStateOf("45") }
    var hcmMwtText by remember { mutableStateOf("22") }
    var hcmLadText by remember { mutableStateOf("44") }
    var hcmGradText by remember { mutableStateOf("25") }
    var hcmFam by remember { mutableStateOf(false) }
    var hcmNsvt by remember { mutableStateOf(false) }
    var hcmSyncope by remember { mutableStateOf(false) }

    val age = hcmAgeText.toDoubleOrNull() ?: 45.0
    val mwt = hcmMwtText.toDoubleOrNull() ?: 20.0
    val lad = hcmLadText.toDoubleOrNull() ?: 40.0
    val grad = hcmGradText.toDoubleOrNull() ?: 0.0

    val pi = 0.153 * mwt - 0.0059 * (mwt * mwt) + 0.044 * lad + 0.0038 * grad +
            (if (hcmFam) 0.697 else 0.0) + (if (hcmNsvt) 0.501 else 0.0) + (if (hcmSyncope) 0.158 else 0.0) -
            0.008 * age
    val risk5yr = (1.0 - 0.998.pow(exp(pi))) * 100.0
    val clampedRisk = risk5yr.coerceIn(0.1, 99.9)
    val isHcmHigh = clampedRisk >= 6.0

    ToggleableClinicalListCard(
        badge = "CMP #1 • CMH ESC",
        title = "Score ESC HCM Risk-SCD (Probabilité de Mort Subite à 5 Ans dans la CMH)",
        subtitle = "Modèle pronostique officiel de l'ESC pour l'indication d'un Défibrillateur Implantable (DAI)",
        liveMetricBadge = "${"%.1f".format(clampedRisk)}% à 5 ans (${if (isHcmHigh) "DAI Recommandé" else if (clampedRisk >= 4.0) "DAI à Discuter" else "Faible Risque"})",
        isMetricAlert = isHcmHigh,
        accentColor = if (isHcmHigh) AlertCrimson else CmpRose,
        expanded = isOpen("HCM_SCD"),
        onToggle = { toggle("HCM_SCD") }
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScoreNumericField("Âge lors de l'évaluation (ans)", hcmAgeText, { hcmAgeText = it }, Modifier.weight(1f))
            ScoreNumericField("Épaisseur max VG (mm)", hcmMwtText, { hcmMwtText = it }, Modifier.weight(1f))
            ScoreNumericField("Diamètre OG AP (mm)", hcmLadText, { hcmLadText = it }, Modifier.weight(1f))
            ScoreNumericField("Gradient max VG (mmHg)", hcmGradText, { hcmGradText = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        ScoreToggleRow("Antécédent familial de mort subite au 1er degré (< 40 ans ou CMH confirmée)", "FDR Majeur", hcmFam) { hcmFam = it }
        ScoreToggleRow("Salves de TV non soutenue (TVNS ≥ 3 battements ≥ 120 bpm au Holter)", "FDR Rythmique", hcmNsvt) { hcmNsvt = it }
        ScoreToggleRow("Épisodes de syncope inexpliquée récente (< 6 mois)", "FDR Clinique", hcmSyncope) { hcmSyncope = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict ESC HCM Risk-SCD :",
            primaryClassification = if (clampedRisk >= 6.0)
                "HAUT RISQUE DE MORT SUBITE À 5 ANS (${"%.1f".format(clampedRisk)}%) — DAI RECOMMANDÉ (Classe IIa ESC)"
            else if (clampedRisk >= 4.0)
                "Risque Intermédiaire (${"%.1f".format(clampedRisk)}%) — DAI à considérer selon facteurs individuels (Classe IIb ESC)"
            else "Faible Risque de Mort Subite (${"%.1f".format(clampedRisk)}%) — DAI généralement non indiqué (Classe III ESC)",
            clinicalGuidance = "Recommandations ESC 2023 sur les cardiomyopathies. Réévaluation annuelle ou à chaque modification clinique significative.",
            isHighRisk = isHcmHigh
        )
    }

    // =========================================================================================
    // 2. CRITÈRES ACC/AHA 2020 DE PRÉVENTION PRIMAIRE DAI DANS LA CMH
    // =========================================================================================
    var ahaScd by remember { mutableStateOf(false) }
    var ahaMwt30 by remember { mutableStateOf(false) }
    var ahaSyncope by remember { mutableStateOf(false) }
    var ahaAneurysm by remember { mutableStateOf(false) }
    var ahaLvef by remember { mutableStateOf(false) }
    var ahaLge by remember { mutableStateOf(false) }
    var ahaNsvt by remember { mutableStateOf(false) }

    val anyAhaMajor = ahaScd || ahaMwt30 || ahaSyncope || ahaAneurysm || ahaLvef || ahaLge || ahaNsvt

    ToggleableClinicalListCard(
        badge = "CMP #2 • CMH ACC/AHA",
        title = "Critères ACC/AHA 2020 de Prévention Primaire par DAI dans la CMH",
        subtitle = "Facteurs de risque majeurs justifiant l'implantation d'un DAI en prévention primaire",
        liveMetricBadge = if (anyAhaMajor) "DAI INDIQUÉ (AHA)" else "Pas d'indication majeure",
        isMetricAlert = anyAhaMajor,
        accentColor = if (anyAhaMajor) AlertCrimson else CmpRose,
        expanded = isOpen("AHA_HCM"),
        onToggle = { toggle("AHA_HCM") }
    ) {
        ScoreToggleRow("Mort subite chez ≥ 1 parent de premier degré ≤ 50 ans", "Majeur", ahaScd) { ahaScd = it }
        ScoreToggleRow("Hypertrophie myocardique massive (Épaisseur pariétale VG maximale ≥ 30 mm)", "Majeur", ahaMwt30) { ahaMwt30 = it }
        ScoreToggleRow("Syncope(s) inexpliquée(s) récente(s) (< 6 mois)", "Majeur", ahaSyncope) { ahaSyncope = it }
        ScoreToggleRow("Anévrisme apical du ventricule gauche", "Majeur", ahaAneurysm) { ahaAneurysm = it }
        ScoreToggleRow("FEVG en phase terminale / dysfonction systolique < 50%", "Majeur", ahaLvef) { ahaLvef = it }
        ScoreToggleRow("Rehaussement tardif extensif au Gadolinium à l'IRM cardiaque (LGE ≥ 15% de la masse VG)", "Majeur IRM", ahaLge) { ahaLge = it }
        ScoreToggleRow("TVNS répétées ou prolongées chez l'adulte jeune", "Majeur", ahaNsvt) { ahaNsvt = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Recommandations ACC/AHA 2020 :",
            primaryClassification = if (anyAhaMajor)
                "PRÉSENCE DE CRITÈRE(S) DE HAUT RISQUE — IMPLANTATION DE DAI RECOMMANDÉE (Classe IIa AHA)"
            else "Absence de marqueur majeur de risque ACC/AHA",
            clinicalGuidance = "Selon les recommandations ACC/AHA 2020, la présence d'un seul critère majeur avéré est suffisante pour poser l'indication d'un DAI en prévention primaire.",
            isHighRisk = anyAhaMajor
        )
    }

    // =========================================================================================
    // 3. CLASSIFICATION PRONOSTIQUE DE MAYO DE L'AMYLOSE CARDIAQUE
    // =========================================================================================
    var mayoTrop by remember { mutableStateOf(false) }
    var mayoBnp by remember { mutableStateOf(false) }
    var mayoFlc by remember { mutableStateOf(false) }

    val mayoPts = (if (mayoTrop) 1 else 0) + (if (mayoBnp) 1 else 0) + (if (mayoFlc) 1 else 0)
    val (mayoStage, mayoSurvival) = when (mayoPts) {
        3 -> "Stade IV (Mayo 2012)" to "5,8 mois"
        2 -> "Stade III" to "14 mois"
        1 -> "Stade II" to "40 mois"
        else -> "Stade I" to "> 94 mois"
    }
    val isMayoAlert = mayoPts >= 2

    ToggleableClinicalListCard(
        badge = "CMP #3 • AMYLOSE",
        title = "Classification Pronostique de Mayo de l'Amylose Cardiaque",
        subtitle = "Stadification AL (Mayo 2012) et ATTR basée sur Troponine, NT-proBNP et dFLC",
        liveMetricBadge = "$mayoStage ($mayoPts/3)",
        isMetricAlert = isMayoAlert,
        accentColor = if (isMayoAlert) AlertCrimson else CmpRose,
        expanded = isOpen("AMYLOID_MAYO"),
        onToggle = { toggle("AMYLOID_MAYO") }
    ) {
        ScoreToggleRow("Troponine hs-T > 0,025 µg/L (ou hs-TnI > 0,1 ng/mL)", "+1 pt", mayoTrop) { mayoTrop = it }
        ScoreToggleRow("NT-proBNP > 1 800 pg/mL (ou BNP > 400 pg/mL)", "+1 pt", mayoBnp) { mayoBnp = it }
        ScoreToggleRow("Différence des chaînes légères libres sériques |Kappa - Lambda| dFLC ≥ 180 mg/L (pour amylose AL)", "+1 pt", mayoFlc) { mayoFlc = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Stadification Mayo Amylose :",
            primaryClassification = "AMYLOSE CARDIAQUE — $mayoStage (Survie médiane estimée : $mayoSurvival)",
            clinicalGuidance = "Si amylose à Transthyrétine (ATTR) : Débuter le Tafamidis 61 mg/j (Classe I). Si amylose AL : Consultation hématologique urgente pour chimiothérapie (protocole Daratumumab-CyBorD).",
            isHighRisk = isMayoAlert
        )
    }

    // =========================================================================================
    // 4. SCORE HFA-PEFF ÉTAPE 2 (DIAGNOSTIC HFpEF)
    // =========================================================================================
    var peffF2 by remember { mutableIntStateOf(2) }
    var peffM2 by remember { mutableIntStateOf(2) }
    var peffB2 by remember { mutableIntStateOf(2) }
    val peffTotal = peffF2 + peffM2 + peffB2
    val isPeffHigh = peffTotal >= 5

    ToggleableClinicalListCard(
        badge = "CMP #4 • HFpEF (HFA/ESC)",
        title = "Score HFA-PEFF Étape 2 (Diagnostic de l'IC à FE Préservée)",
        subtitle = "Algorithme HFA / ESC : Domaines Fonctionnel, Morphologique et Biomarqueurs (0–6 pts)",
        liveMetricBadge = "$peffTotal / 6 pts (${if (isPeffHigh) "HFpEF Confirmée" else if (peffTotal >= 2) "Intermédiaire" else "Improbable"})",
        isMetricAlert = isPeffHigh,
        accentColor = if (isPeffHigh) AlertCrimson else CmpRose,
        expanded = isOpen("HFA_PEFF"),
        onToggle = { toggle("HFA_PEFF") }
    ) {
        MultiChoiceCriterionRow(
            label = "1. Domaine Fonctionnel Écho :",
            options = listOf("Normal (0 pt)", "Mineur : E/e' moyen 9–14 ou GLS VG < 16% (+1 pt)", "Majeur : e' septal <7 ou lat <10 cm/s, E/e' ≥15, Vmax IT >2,8 m/s (+2 pts)"),
            selectedIndex = peffF2,
            onSelect = { peffF2 = it }
        )
        Spacer(Modifier.height(6.dp))
        MultiChoiceCriterionRow(
            label = "2. Domaine Morphologique Écho :",
            options = listOf("Normal (0 pt)", "Mineur : LAVI 29–34 mL/m² ou Masse VG limite (+1 pt)", "Majeur : LAVI >34 mL/m² (sinus) ou >40 (FA), Masse VG ≥115(H)/≥95(F) g/m², RWT >0,42 (+2 pts)"),
            selectedIndex = peffM2,
            onSelect = { peffM2 = it }
        )
        Spacer(Modifier.height(6.dp))
        MultiChoiceCriterionRow(
            label = "3. Domaine Biomarqueurs (Peptides Natriurétiques) :",
            options = listOf("Normal (0 pt)", "Mineur : NT-proBNP 125–220 pg/mL (sinus) ou 365–660 (FA) (+1 pt)", "Majeur : NT-proBNP >220 pg/mL (sinus) ou >660 pg/mL (FA) (+2 pts)"),
            selectedIndex = peffB2,
            onSelect = { peffB2 = it }
        )

        ScoreSummaryBanner(
            scoreTitle = "Verdict Score HFA-PEFF Étape 2 :",
            primaryClassification = if (isPeffHigh) "HFpEF CONFIRMÉE (Score = $peffTotal / 6 pts ≥ 5)"
            else if (peffTotal >= 2) "Score Intermédiaire ($peffTotal / 6 pts) — Étape 3 : Échocardiographie d'effort ou cathétérisme requis"
            else "HFpEF Improbable ($peffTotal / 6 pts)",
            clinicalGuidance = if (isPeffHigh)
                "Recommandations ESC 2023 : Débuter un inhibiteur SGLT2 (Empagliflozine ou Dapagliflozine 10 mg 1×/j) pour réduire les hospitalisations et la mortalité cardiovasculaire."
            else "Poursuivre le bilan diagnostique différentiel (pneumologique, anémie, déconditionnement).",
            isHighRisk = isPeffHigh
        )
    }

    // =========================================================================================
    // 5. SCORE H2FPEF
    // =========================================================================================
    var h2Heavy by remember { mutableStateOf(false) }
    var h2Htn2 by remember { mutableStateOf(false) }
    var h2Af by remember { mutableStateOf(false) }
    var h2Pht by remember { mutableStateOf(false) }
    var h2Elder by remember { mutableStateOf(false) }
    var h2Filling by remember { mutableStateOf(false) }

    val h2Total = (if (h2Heavy) 2 else 0) + (if (h2Htn2) 1 else 0) + (if (h2Af) 3 else 0) +
            (if (h2Pht) 1 else 0) + (if (h2Elder) 1 else 0) + (if (h2Filling) 1 else 0)
    val isH2High = h2Total >= 6
    val h2Prob = if (h2Total >= 6) "> 90%" else if (h2Total >= 4) "70–80%" else if (h2Total >= 2) "40–60%" else "< 20%"

    ToggleableClinicalListCard(
        badge = "CMP #5 • HFpEF (H2FPEF)",
        title = "Score H2FPEF pour la Probabilité Clinique d'Insuffisance Cardiaque à FE Préservée",
        subtitle = "Poids/IMC >30, HTA ≥2 ttt, Fibrillation Atriale, PAPs >35, Âge >60 & E/e' >9 (0–9 pts)",
        liveMetricBadge = "$h2Total / 9 pts ($h2Prob)",
        isMetricAlert = isH2High,
        accentColor = if (isH2High) AlertCrimson else CmpRose,
        expanded = isOpen("H2FPEF"),
        onToggle = { toggle("H2FPEF") }
    ) {
        ScoreToggleRow("Heavy : IMC > 30 kg/m²", "+2 pts", h2Heavy) { h2Heavy = it }
        ScoreToggleRow("Hypertensive : Traité par ≥ 2 médicaments antihypertenseurs", "+1 pt", h2Htn2) { h2Htn2 = it }
        ScoreToggleRow("Atrial Fibrillation : Antécédent de FA paroxystique ou permanente", "+3 pts", h2Af) { h2Af = it }
        ScoreToggleRow("Pulmonary HTN : PAPs Doppler estimée > 35 mmHg", "+1 pt", h2Pht) { h2Pht = it }
        ScoreToggleRow("Elder : Âge > 60 ans", "+1 pt", h2Elder) { h2Elder = it }
        ScoreToggleRow("Filling Pressure : Rapport Doppler transmitral E/e' moyen > 9", "+1 pt", h2Filling) { h2Filling = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Score H2FPEF :",
            primaryClassification = if (isH2High) "HFpEF HAUTEMENT PROBABLE ($h2Total pts • Probabilité $h2Prob)"
            else if (h2Total >= 2) "Probabilité Intermédiaire ($h2Total pts • $h2Prob) — Bilan invasif ou écho d'effort"
            else "HFpEF Peu Probable ($h2Total pts • $h2Prob)",
            clinicalGuidance = "Très utile en consultation ambulatoire pour orienter l'essoufflement inexpliqué chez le patient hypertendu âgé.",
            isHighRisk = isH2High
        )
    }

    // =========================================================================================
    // 6. CRITÈRES TASK FORCE RÉVISÉS 2010 POUR LA DVDA / ARVC (6 CATÉGORIES DÉTAILLÉES)
    // =========================================================================================
    // Catégorie I : Structure & Fonction VD (Écho 2D / IRM / Angiographie)
    var arvcSexIdx by remember { mutableIntStateOf(if (p?.sex == BiologicalSex.FEMALE) 1 else 0) } // 0 = H, 1 = F
    var arvcBsaText by remember { mutableStateOf("1.85") }
    var arvcPlaxRvotText by remember { mutableStateOf("28") }
    var arvcPsaxRvotText by remember { mutableStateOf("30") }
    var arvcFacText by remember {
        mutableStateOf((lastEcho?.rvFacPercent?.toInt() ?: 44).toString())
    }
    var arvcMriRvedviText by remember { mutableStateOf("85") }
    var arvcMriRvefText by remember { mutableStateOf("48") }
    var arvcRvWallMotion by remember { mutableStateOf(false) } // Akinésie, dyskinésie ou anévrisme/dyssynchronie VD requis
    var arvcAngioMaj by remember { mutableStateOf(false) }

    val arvcBsa = (arvcBsaText.toFloatOrNull() ?: 1.85f).coerceIn(1.0f, 3.0f)
    val arvcPlax = arvcPlaxRvotText.toFloatOrNull() ?: 0f
    val arvcPsax = arvcPsaxRvotText.toFloatOrNull() ?: 0f
    val arvcPlaxIdx = arvcPlax / arvcBsa
    val arvcPsaxIdx = arvcPsax / arvcBsa
    val arvcFac = arvcFacText.toFloatOrNull() ?: 50f
    val arvcRvedvi = arvcMriRvedviText.toFloatOrNull() ?: 0f
    val arvcRvef = arvcMriRvefText.toFloatOrNull() ?: 55f
    val isMaleArvc = arvcSexIdx == 0

    val arvcCat1EchoMaj = arvcRvWallMotion && (
        arvcPlax >= 32f || arvcPlaxIdx >= 19f ||
            arvcPsax >= 36f || arvcPsaxIdx >= 21f ||
            arvcFac <= 33f
        )
    val arvcCat1EchoMin = arvcRvWallMotion && !arvcCat1EchoMaj && (
        arvcPlax >= 29f || arvcPlaxIdx >= 16f ||
            arvcPsax >= 32f || arvcPsaxIdx >= 18f ||
            arvcFac <= 40f
        )
    val arvcCat1MriMaj = arvcRvWallMotion && (
        arvcRvedvi >= (if (isMaleArvc) 110f else 100f) || arvcRvef <= 40f
        )
    val arvcCat1MriMin = arvcRvWallMotion && !arvcCat1MriMaj && (
        arvcRvedvi >= (if (isMaleArvc) 100f else 90f) || arvcRvef <= 45f
        )
    // Status: 2 = Majeur, 1 = Mineur, 0 = Absent (1 seul critère retenu par catégorie)
    val arvcCat1Status = when {
        arvcCat1EchoMaj || arvcCat1MriMaj || arvcAngioMaj -> 2
        arvcCat1EchoMin || arvcCat1MriMin -> 1
        else -> 0
    }

    // Catégorie II : Caractérisation Tissulaire (Biopsie Endomyocardique)
    var arvcTissueIdx by remember { mutableIntStateOf(0) } // 0 = Non/Absent, 1 = Mineur (60-75%), 2 = Majeur (<60%)
    val arvcCat2Status = arvcTissueIdx

    // Catégorie III : Anomalies de la Repolarisation (ECG)
    var arvcRepolMajV1V3 by remember { mutableStateOf(false) }
    var arvcRepolMinV1V2 by remember { mutableStateOf(false) }
    var arvcRepolMinV4V6 by remember { mutableStateOf(false) }
    var arvcRepolMinRbbb by remember { mutableStateOf(false) }
    val arvcCat3Status = when {
        arvcRepolMajV1V3 -> 2
        arvcRepolMinV1V2 || arvcRepolMinV4V6 || arvcRepolMinRbbb -> 1
        else -> 0
    }

    // Catégorie IV : Anomalies de Dépolarisation / Conduction (ECG & SAECG)
    var arvcDepolMajEpsilon by remember { mutableStateOf(false) }
    var arvcDepolMinSaecg by remember { mutableStateOf(false) }
    var arvcDepolMinTad by remember { mutableStateOf(false) }
    val arvcCat4Status = when {
        arvcDepolMajEpsilon -> 2
        arvcDepolMinSaecg || arvcDepolMinTad -> 1
        else -> 0
    }

    // Catégorie V : Arythmies Ventriculaires
    var arvcArrMajVtSup by remember { mutableStateOf(false) }
    var arvcArrMinVtInf by remember { mutableStateOf(false) }
    var arvcArrMinPvc500 by remember { mutableStateOf(false) }
    val arvcCat5Status = when {
        arvcArrMajVtSup -> 2
        arvcArrMinVtInf || arvcArrMinPvc500 -> 1
        else -> 0
    }

    // Catégorie VI : Antécédents Familiaux & Génétique
    var arvcFamMajConfirmed by remember { mutableStateOf(false) }
    var arvcFamMajGene by remember { mutableStateOf(false) }
    var arvcFamMinFirstDeg by remember { mutableStateOf(false) }
    var arvcFamMinScd35 by remember { mutableStateOf(false) }
    var arvcFamMinSecondDeg by remember { mutableStateOf(false) }
    val arvcCat6Status = when {
        arvcFamMajConfirmed || arvcFamMajGene -> 2
        arvcFamMinFirstDeg || arvcFamMinScd35 || arvcFamMinSecondDeg -> 1
        else -> 0
    }

    val arvcCatStatuses = listOf(
        arvcCat1Status, arvcCat2Status, arvcCat3Status,
        arvcCat4Status, arvcCat5Status, arvcCat6Status
    )
    val arvcMajCount = arvcCatStatuses.count { it == 2 }
    val arvcMinCount = arvcCatStatuses.count { it == 1 }
    val isArvcDefinite = arvcMajCount >= 2 || (arvcMajCount == 1 && arvcMinCount >= 2) || arvcMinCount >= 4
    val isArvcBorderline = !isArvcDefinite && ((arvcMajCount == 1 && arvcMinCount == 1) || arvcMinCount == 3)
    val isArvcPossible = !isArvcDefinite && !isArvcBorderline && (arvcMajCount == 1 || arvcMinCount == 2)

    ToggleableClinicalListCard(
        badge = "CMP #6 • DYSPLASIE VD (TASK FORCE)",
        title = "Critères Task Force Révisés 2010 pour la DVDA / ARVC (6 Catégories Complètes)",
        subtitle = "Calculateur quantitatif Écho/IRM indexé SC + Tissulaire + Repolarisation + Dépolarisation (Epsilon/TAD) + Arythmie + Génétique",
        liveMetricBadge = when {
            isArvcDefinite -> "ARVC CERTAINE ($arvcMajCount M / $arvcMinCount m)"
            isArvcBorderline -> "BORDERLINE ($arvcMajCount M / $arvcMinCount m)"
            isArvcPossible -> "POSSIBLE ($arvcMajCount M / $arvcMinCount m)"
            else -> "$arvcMajCount M / $arvcMinCount m"
        },
        isMetricAlert = isArvcDefinite || isArvcBorderline,
        accentColor = if (isArvcDefinite) AlertCrimson else if (isArvcBorderline) cmpColors.warning else CmpRose,
        expanded = isOpen("ARVC_2010"),
        onToggle = { toggle("ARVC_2010") }
    ) {
        // Rappel résumé des 6 catégories (1 critère max par catégorie : Majeur prime sur Mineur)
        FlowRow(
            maxItemsInEachRow = 6,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val catNames = listOf("I. Écho/IRM", "II. Biopsie", "III. Repol.", "IV. Dépol.", "V. Arythm.", "VI. Fam./Gène")
            arvcCatStatuses.forEachIndexed { idx, st ->
                val pillBg = when (st) {
                    2 -> cmpColors.criticalContainer
                    1 -> cmpColors.warningContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val pillFg = when (st) {
                    2 -> cmpColors.critical
                    1 -> cmpColors.warning
                    else -> cmpColors.subtleText
                }
                val tag = when (st) {
                    2 -> "MAJ"
                    1 -> "min"
                    else -> "—"
                }
                Surface(
                    color = pillBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, pillFg.copy(alpha = 0.4f))
                ) {
                    Text(
                        "${catNames[idx]}: $tag",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pillFg,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = cmpColors.cardBorder)

        // CATÉGORIE I : STRUCTURE & FONCTION VD
        Text("I. Dysfonction Globale/Régionale & Anomalies Structurelles (Écho 2D / IRM) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        MultiChoiceCriterionRow("Sexe (seuils VTDVD IRM)", listOf("Homme (IRM ≥110/100)", "Femme (IRM ≥100/90)"), arvcSexIdx) { arvcSexIdx = it }
        FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ScoreNumericField("Surface Corp. (m²)", arvcBsaText, { arvcBsaText = it }, Modifier.weight(1f))
            ScoreNumericField("CCVD PLAX (mm)", arvcPlaxRvotText, { arvcPlaxRvotText = it }, Modifier.weight(1f))
            ScoreNumericField("CCVD PSAX (mm)", arvcPsaxRvotText, { arvcPsaxRvotText = it }, Modifier.weight(1f))
            ScoreNumericField("FAC VD Écho (%)", arvcFacText, { arvcFacText = it }, Modifier.weight(1f))
            ScoreNumericField("IRM VTDVD (mL/m²)", arvcMriRvedviText, { arvcMriRvedviText = it }, Modifier.weight(1f))
            ScoreNumericField("IRM FEVD (%)", arvcMriRvefText, { arvcMriRvefText = it }, Modifier.weight(1f))
        }
        Text(
            "Indexés : PLAX/SC = ${"%.1f".format(arvcPlaxIdx)} mm/m² (Maj ≥19 / Min ≥16) • PSAX/SC = ${"%.1f".format(arvcPsaxIdx)} mm/m² (Maj ≥21 / Min ≥18) • Cat. I = ${if (arvcCat1Status == 2) "MAJEUR" else if (arvcCat1Status == 1) "MINEUR" else "Absent"}",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (arvcCat1Status == 2) AlertCrimson else DeepNavy
        )
        ScoreToggleRow("Akinésie, dyskinésie ou anévrisme / dyssynchronie régionale du VD (Écho 2D ou IRM — OBLIGATOIRE pour valider les seuils ci-dessus)", "Requis", arvcRvWallMotion) { arvcRvWallMotion = it }
        ScoreToggleRow("Angiographie VD : Akinésie/dyskinésie/anévrisme régional VD (critère majeur direct)", "Majeur", arvcAngioMaj) { arvcAngioMaj = it }

        HorizontalDivider(color = cmpColors.cardBorder)

        // CATÉGORIE II : CARACTÉRISATION TISSULAIRE
        Text("II. Caractérisation Tissulaire de la Paroi Libre VD (Biopsie Endomyocardique) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        MultiChoiceCriterionRow(
            "Histologie Biopsie VD",
            listOf("Non réalisée / Normale (0)", "Mineur : Myocytes résiduels 60–75% + fibrose", "Majeur : Myocytes résiduels < 60% + fibrose"),
            arvcTissueIdx
        ) { arvcTissueIdx = it }

        HorizontalDivider(color = cmpColors.cardBorder)

        // CATÉGORIE III : ANOMALIES DE REPOLARISATION ECG
        Text("III. Anomalies de la Repolarisation Ventriculaire (ECG 12D) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        ScoreToggleRow("Ondes T négatives en V1, V2 et V3 (ou au-delà) chez > 14 ans SANS BBD complet (QRS < 120 ms)", "Majeur", arvcRepolMajV1V3) { arvcRepolMajV1V3 = it }
        ScoreToggleRow("Ondes T négatives en V1–V2 seulement chez > 14 ans sans BBD complet", "Mineur", arvcRepolMinV1V2) { arvcRepolMinV1V2 = it }
        ScoreToggleRow("Ondes T négatives en V4, V5 ou V6", "Mineur", arvcRepolMinV4V6) { arvcRepolMinV4V6 = it }
        ScoreToggleRow("Ondes T négatives en V1–V4 chez > 14 ans EN PRÉSENCE d'un BBD complet", "Mineur", arvcRepolMinRbbb) { arvcRepolMinRbbb = it }

        HorizontalDivider(color = cmpColors.cardBorder)

        // CATÉGORIE IV : ANOMALIES DE DÉPOLARISATION / CONDUCTION
        Text("IV. Anomalies de la Dépolarisation / Conduction (ECG & Potentiels Tardifs) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        ScoreToggleRow("Ondes Epsilon (déflexions reproductibles fin de QRS → début T en V1–V3)", "Majeur", arvcDepolMajEpsilon) { arvcDepolMajEpsilon = it }
        ScoreToggleRow("Durée d'activation terminale (TAD) du QRS ≥ 55 ms du nadir de S à la fin du QRS en V1–V3 (sans BBD complet)", "Mineur", arvcDepolMinTad) { arvcDepolMinTad = it }
        ScoreToggleRow("Potentiels tardifs positifs au SAECG (≥ 1/3 : fQRS ≥ 114 ms, LAS40 ≥ 38 ms, RMS40 ≤ 20 µV si QRS < 110 ms)", "Mineur", arvcDepolMinSaecg) { arvcDepolMinSaecg = it }

        HorizontalDivider(color = cmpColors.cardBorder)

        // CATÉGORIE V : ARYTHMIES VENTRICULAIRES
        Text("V. Arythmies Ventriculaires (ECG / Holter / Effort) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        ScoreToggleRow("TV soutenue ou non soutenue à morphologie BBG avec axe SUPÉRIEUR (QRS négatif/indéterminé DII, DIII, aVF et + en aVL)", "Majeur", arvcArrMajVtSup) { arvcArrMajVtSup = it }
        ScoreToggleRow("TV (sout./NSVT) à morphologie BBG avec axe INFÉRIEUR (positif DII, DIII, aVF) ou inconnu", "Mineur", arvcArrMinVtInf) { arvcArrMinVtInf = it }
        ScoreToggleRow("> 500 Extrasystoles Ventriculaires (ESV) / 24 heures au Holter ECG", "Mineur", arvcArrMinPvc500) { arvcArrMinPvc500 = it }

        HorizontalDivider(color = cmpColors.cardBorder)

        // CATÉGORIE VI : ANTÉCÉDENTS FAMILIAUX & GÉNÉTIQUE
        Text("VI. Antécédents Familiaux & Génétique :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        ScoreToggleRow("ARVC confirmée (Task Force ou autopsie/chirurgie) chez un apparenté du 1er degré", "Majeur", arvcFamMajConfirmed) { arvcFamMajConfirmed = it }
        ScoreToggleRow("Mutation pathogène identifiée associée à l'ARVC (PKP2, DSP, DSG2, DSC2, JUP, TMEM43)", "Majeur", arvcFamMajGene) { arvcFamMajGene = it }
        ScoreToggleRow("Suspicion d'ARVC chez parent 1er degré (impossible de vérifier les critères Task Force)", "Mineur", arvcFamMinFirstDeg) { arvcFamMinFirstDeg = it }
        ScoreToggleRow("Mort subite prématurée (< 35 ans) attribuée à une ARVC suspectée chez un parent du 1er degré", "Mineur", arvcFamMinScd35) { arvcFamMinScd35 = it }
        ScoreToggleRow("ARVC confirmée chez un apparenté du 2e degré (critères ou autopsie)", "Mineur", arvcFamMinSecondDeg) { arvcFamMinSecondDeg = it }

        val verdictText = when {
            isArvcDefinite -> "DIAGNOSTIC CERTAIN (DEFINITE) D'ARVC — $arvcMajCount Majeur(s) + $arvcMinCount Mineur(s) (Seuil : ≥ 2 Majeurs OU 1 Majeur + ≥ 2 Mineurs OU ≥ 4 Mineurs de catégories distinctes)"
            isArvcBorderline -> "DIAGNOSTIC LIMITE (BORDERLINE) D'ARVC — $arvcMajCount Majeur(s) + $arvcMinCount Mineur(s) (1 Majeur + 1 Mineur OU 3 Mineurs)"
            isArvcPossible -> "DIAGNOSTIC POSSIBLE D'ARVC — $arvcMajCount Majeur(s) + $arvcMinCount Mineur(s) (1 Majeur OU 2 Mineurs)"
            else -> "Critères Task Force 2010 Non Remplis ($arvcMajCount Majeur, $arvcMinCount Mineur)"
        }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Revised 2010 ARVC Task Force (1 critère max / catégorie) :",
            primaryClassification = verdictText,
            clinicalGuidance = if (isArvcDefinite || isArvcBorderline)
                "PEC ESC 2022/2023 : (1) Éviction STRICTE des sports de compétition et d'endurance (accélèrent la fibrose fibro-adipeuse). (2) Bêta-bloquant (Nadolol / Bisoprolol / Sotalol) ; Flécaïnide + BB si ESV réfractaires. (3) Évaluer DAI selon ARVC Risk Score (syncope arythmique, TVNS, nb ESV/24h, étendue TWI, FEVD ≤ 40%, âge jeune). (4) Note Padua 2020 : vérifier atteinte VG associée (rehaussement tardif sous-épicardique/médio-myocardique en IRM sur DSP/FLNC) + dépistage génétique et familial en cascade."
            else "Poursuivre le bilan par IRM cardiaque avec séquences LGE, Holter ECG 24–48h et SAECG si suspicion clinique ou familiale (Critères de Padoue 2020 si forme biventriculaire ou dominante gauche).",
            isHighRisk = isArvcDefinite || isArvcBorderline
        )
    }

    // =========================================================================================
    // 7. SCORE INTERTAK POUR TAKOTSUBO
    // =========================================================================================
    var itkFem by remember { mutableStateOf(false) }
    var itkEmot by remember { mutableStateOf(false) }
    var itkPhys by remember { mutableStateOf(false) }
    var itkNoStd by remember { mutableStateOf(false) }
    var itkPsych by remember { mutableStateOf(false) }
    var itkNeuro by remember { mutableStateOf(false) }
    var itkQtc by remember { mutableStateOf(false) }

    val itkPoints = (if (itkFem) 25 else 0) + (if (itkEmot) 24 else 0) + (if (itkPhys) 13 else 0) +
            (if (itkNoStd) 12 else 0) + (if (itkPsych) 11 else 0) + (if (itkNeuro) 9 else 0) +
            (if (itkQtc) 6 else 0)
    val isItkHigh = itkPoints >= 70
    val itkProb = if (itkPoints >= 70) "~90% (Très Forte)" else if (itkPoints >= 50) "~50% (Intermédiaire)" else "< 20% (Faible — SCA plus probable)"

    ToggleableClinicalListCard(
        badge = "CMP #7 • TAKOTSUBO",
        title = "Score Diagnostique InterTAK pour le Syndrome de Takotsubo vs SCA (0–100 pts)",
        subtitle = "Distingue la cardiomyopathie de stress (Takotsubo) du syndrome coronarien aigu",
        liveMetricBadge = "$itkPoints / 100 pts ($itkProb)",
        isMetricAlert = isItkHigh,
        accentColor = if (isItkHigh) AlertCrimson else CmpRose,
        expanded = isOpen("INTERTAK"),
        onToggle = { toggle("INTERTAK") }
    ) {
        ScoreToggleRow("Sexe féminin", "+25 pts", itkFem) { itkFem = it }
        ScoreToggleRow("Facteur déclenchant de stress émotionnel aigu", "+24 pts", itkEmot) { itkEmot = it }
        ScoreToggleRow("Facteur déclenchant de stress physique (chirurgie, réanimation, AVC...)", "+13 pts", itkPhys) { itkPhys = it }
        ScoreToggleRow("Absence de sous-décalage de ST (sauf en aVR)", "+12 pts", itkNoStd) { itkNoStd = it }
        ScoreToggleRow("Antécédent de trouble psychiatrique (dépression, anxiété...)", "+11 pts", itkPsych) { itkPsych = it }
        ScoreToggleRow("Affection neurologique aiguë ou chronique", "+9 pts", itkNeuro) { itkNeuro = it }
        ScoreToggleRow("Allongement de l'intervalle QTc > 460 ms (F) ou > 450 ms (H)", "+6 pts", itkQtc) { itkQtc = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Score InterTAK :",
            primaryClassification = if (isItkHigh) "FORTE PROBABILITÉ DE TAKOTSUBO ($itkPoints pts • $itkProb)"
            else "Probabilité Modérée ou Faible ($itkPoints pts • $itkProb) — Traiter comme un SCA",
            clinicalGuidance = "Même avec un score élevé, la coronarographie urgente reste indispensable pour éliminer une thrombose coronaire aiguë obstructive.",
            isHighRisk = isItkHigh
        )
    }

    // =========================================================================================
    // 8. CRITÈRES DE LAKE LOUISE 2018 (MYOCARDITE IRM)
    // =========================================================================================
    var llT2 by remember { mutableStateOf(false) }
    var llT1 by remember { mutableStateOf(false) }
    var llPericard by remember { mutableStateOf(false) }

    val isLakeLouiseConfirmed = llT2 && llT1

    ToggleableClinicalListCard(
        badge = "CMP #8 • MYOCARDITE",
        title = "Critères Révisés 2018 de Lake Louise pour la Myocardite Aiguë en IRM",
        subtitle = "Diagnostic d'inflammation myocardique basé sur les séquences T2 et T1/LGE",
        liveMetricBadge = if (isLakeLouiseConfirmed) "MYOCARDITE IRM (+)" else "Non confirmé",
        isMetricAlert = isLakeLouiseConfirmed,
        accentColor = if (isLakeLouiseConfirmed) AlertCrimson else CmpRose,
        expanded = isOpen("LAKE_LOUISE"),
        onToggle = { toggle("LAKE_LOUISE") }
    ) {
        ScoreToggleRow("Au moins 1 critère T2 (Œdème myocardique régional ou global, cartographie T2 mapping élevée)", "T2 Requis", llT2) { llT2 = it }
        ScoreToggleRow("Au moins 1 critère T1 (Rehaussement tardif LGE non ischémique, T1 mapping élevé ou ECV augmenté)", "T1 Requis", llT1) { llT1 = it }
        ScoreToggleRow("Critère de soutien : Épanchement péricardique ou hypersignal T2 péricardique associé", "Soutien", llPericard) { llPericard = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Critères Lake Louise IRM :",
            primaryClassification = if (isLakeLouiseConfirmed) "MYOCARDITE AIGUË CONFIRMÉE EN IRM (Critères T1 + T2 positifs)"
            else "Critères incomplets (nécessite l'association d'au moins 1 critère T2 et 1 critère T1)",
            clinicalGuidance = "Recommandations ESC : Repos cardiovasculaire de 3 à 6 mois. Traitement conventionnel de l'insuffisance cardiaque si altération de la FEVG. Éviter les AINS en phase aiguë.",
            isHighRisk = isLakeLouiseConfirmed
        )
    }
}
