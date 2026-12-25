package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.cardioward.local.ui.theme.CardioTheme
import kotlin.math.cbrt
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * 19 Scores, Algorithmes & Guides ECG / Rythmologie de référence :
 * Sgarbossa/Smith, Barcelone, Brugada VT, Vereckei aVR, Wellens, de Winter, HVG, Tisdale QTc,
 * Daniel EP, Smith 3 Variables, Artère Coupable, BAV, Canalopathies, Dyskaliémies,
 * LQTS Types & Score de Schwartz, HVD/RVH, TSV (RP/PR) & Flutter, Péricardite vs Repol Précoce, Pacemaker.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EcgScoresView(chart: PatientCompleteChart? = null) {
    val ecgColors = CardioTheme.colors
    val EcgGold = ecgColors.warning
    val DeepNavy = MaterialTheme.colorScheme.onSurface
    val DeepAccent = MaterialTheme.colorScheme.secondary
    val AlertCrimson = ecgColors.critical
    val EmeraldOk = ecgColors.stable
    val AccentBlue = ecgColors.info
    val allEcgIds = listOf(
        "SGARBOSSA", "BARCELONA", "BRUGADA_VT", "VERECKEI", "WELLENS",
        "DE_WINTER", "LVH", "TISDALE", "DANIEL_PE", "SMITH_REPOL",
        "CULPRIT_STEMI", "AV_BLOCKS", "BRUGADA_CHANNEL", "ELECTROLYTES_OSBORN",
        "LQTS_SCHWARTZ", "RVH_HVD", "SVT_FLUTTER", "PERICARDITIS_ER", "PM_MALFUNCTION"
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
        title = "⚡ Scores, Algorithmes & Guides ECG (19)",
        subtitle = "Ischémie, équivalents STEMI, artère coupable, conduction, LQTS/canalopathies, HVD, TSV, péricardite & pacemaker",
        allExpanded = expandedIds.size == allEcgIds.size,
        onToggleAll = {
            if (expandedIds.size == allEcgIds.size) expandedIds.clear()
            else { expandedIds.clear(); expandedIds.addAll(allEcgIds) }
        }
    )

    // =========================================================================================
    // 1. SGARBOSSA & SMITH MODIFIÉ
    // =========================================================================================
    var sgSteConc by remember { mutableStateOf(false) }
    var sgStdConc by remember { mutableStateOf(false) }
    var sgSteDiscOrig by remember { mutableStateOf(false) }
    var sgSmithRatio by remember { mutableStateOf(false) }

    val sgarbossaPts = (if (sgSteConc) 5 else 0) + (if (sgStdConc) 3 else 0) + (if (sgSteDiscOrig) 2 else 0)
    val isSmithPositive = sgSteConc || sgStdConc || sgSmithRatio
    val isSgarbossaPositive = sgarbossaPts >= 3
    val isSgarbossaAlert = isSmithPositive || isSgarbossaPositive

    ToggleableClinicalListCard(
        badge = "ECG #1 • BBG / PACEMAKER",
        title = "Critères de Sgarbossa & Smith Modifiés pour STEMI sur BBG ou Stimulateur",
        subtitle = "Détection de l'occlusion coronaire aiguë chez le patient avec BBG ou rythme électro-entraîné",
        liveMetricBadge = if (isSgarbossaAlert) "ALERTE STEMI (Coro H24)" else "$sgarbossaPts pts (Négatif)",
        isMetricAlert = isSgarbossaAlert,
        accentColor = if (isSgarbossaAlert) AlertCrimson else EcgGold,
        expanded = isOpen("SGARBOSSA"),
        onToggle = { toggle("SGARBOSSA") }
    ) {
        ScoreToggleRow("Sus-décalage ST concordant ≥ 1 mm avec un QRS positif (toute dérivation)", "+5 pts", sgSteConc) { sgSteConc = it }
        ScoreToggleRow("Sous-décalage ST concordant ≥ 1 mm en V1, V2 ou V3", "+3 pts", sgStdConc) { sgStdConc = it }
        ScoreToggleRow("Sus-décalage ST discordant excessif ≥ 5 mm (Critère original de Sgarbossa)", "+2 pts", sgSteDiscOrig) { sgSteDiscOrig = it }
        ScoreToggleRow("Règle de Smith Modifiée : Ratio ST / S discordant excessivement disproportionné (|ST / S| ≥ 0,25 ou ST/S ≤ -0,25)", "Smith (+)", sgSmithRatio) { sgSmithRatio = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Sgarbossa & Smith :",
            primaryClassification = if (isSmithPositive) "OCCLUSION CORONAIRE AIGUË SUSPECTÉE (STEMI ÉQUIVALENT) — Smith (+)"
            else if (isSgarbossaPositive) "STEMI TRÈS PROBABLE (Score Sgarbossa = $sgarbossaPts pts ≥ 3)"
            else "Critères négatifs (Score Sgarbossa = $sgarbossaPts pts)",
            clinicalGuidance = if (isSgarbossaAlert)
                "Recommandations ESC 2023 : Coronarographie et angioplastie immédiate H24 d'urgence. Sensibilité 91%, Spécificité 90% pour l'occlusion coronaire aiguë avec la règle de Smith (ratio ST/S ≤ -0,25)."
            else "Si suspicion clinique forte d'infarctus ou instabilité hémodynamique, la coronarographie urgente reste indiquée même si les critères sont négatifs.",
            isHighRisk = isSgarbossaAlert
        )
    }

    // =========================================================================================
    // 2. ALGORITHME DE BARCELONE
    // =========================================================================================
    var barcConc by remember { mutableStateOf(false) }
    var barcDisc by remember { mutableStateOf(false) }
    val isBarcelonaAlert = barcConc || barcDisc

    ToggleableClinicalListCard(
        badge = "ECG #2 • BBG / PACEMAKER",
        title = "Algorithme de Barcelone pour STEMI sur BBG ou Rythme Stimulé",
        subtitle = "Déviation de ST concordante ou discordante dans les dérivations à bas voltage QRS",
        liveMetricBadge = if (isBarcelonaAlert) "BARCELONE (+)" else "BARCELONE (-)",
        isMetricAlert = isBarcelonaAlert,
        accentColor = if (isBarcelonaAlert) AlertCrimson else EcgGold,
        expanded = isOpen("BARCELONA"),
        onToggle = { toggle("BARCELONA") }
    ) {
        ScoreToggleRow("Déviation ST concordante ≥ 1 mm dans toute dérivation avec complexe QRS positif ou négatif", "Majeur", barcConc) { barcConc = it }
        ScoreToggleRow("Déviation ST discordante ≥ 1,5 mm dans toute dérivation avec amplitude max de QRS (R ou S) < 10 mm", "Bas Voltage", barcDisc) { barcDisc = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Algorithme de Barcelone :",
            primaryClassification = if (isBarcelonaAlert) "CRITÈRE DE BARCELONE POSITIF — SUSPICION MAJEURE DE STEMI" else "Critères de Barcelone négatifs",
            clinicalGuidance = "L'algorithme de Barcelone offre une sensibilité de 93–95% et une spécificité de 89–94%, surmontant le piège du bas voltage QRS où Sgarbossa est faussement négatif. Indication d'activation de la salle de cathétérisme H24.",
            isHighRisk = isBarcelonaAlert
        )
    }

    // =========================================================================================
    // 3. BRUGADA 4 ÉTAPES (TV vs TSV)
    // =========================================================================================
    var brStep1 by remember { mutableStateOf(false) }
    var brStep2 by remember { mutableStateOf(false) }
    var brStep3 by remember { mutableStateOf(false) }
    var brStep4 by remember { mutableStateOf(false) }
    val isVtBrugada = brStep1 || brStep2 || brStep3 || brStep4

    ToggleableClinicalListCard(
        badge = "ECG #3 • TACHYCARDIE QRS LARGE",
        title = "Algorithme de Brugada en 4 Étapes pour TV vs TSV avec Aberrance",
        subtitle = "Démarche séquentielle pour identifier une Tachycardie Ventriculaire (TV)",
        liveMetricBadge = if (isVtBrugada) "TV CONFIRMÉE (98,7%)" else "TSV AVEC ABERRANCE",
        isMetricAlert = isVtBrugada,
        accentColor = if (isVtBrugada) AlertCrimson else EcgGold,
        expanded = isOpen("BRUGADA_VT"),
        onToggle = { toggle("BRUGADA_VT") }
    ) {
        ScoreToggleRow("Étape 1 : Absence totale de complexe RS en V1 à V6 (Concordance précordiale pure)", "→ TV", brStep1) { brStep1 = it }
        ScoreToggleRow("Étape 2 : Intervalle du début de l'onde R au nadir de l'onde S > 100 ms dans une précordiale", "→ TV", brStep2) { brStep2 = it }
        ScoreToggleRow("Étape 3 : Dissociation AV présente (ondes P indépendantes, captures, fusions)", "→ TV", brStep3) { brStep3 = it }
        ScoreToggleRow("Étape 4 : Critères morphologiques de TV remplis en V1-V2 et V6", "→ TV", brStep4) { brStep4 = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Algorithme de Brugada :",
            primaryClassification = if (isVtBrugada) "TACHYCARDIE VENTRICULAIRE (TV)" else "TSV avec aberration de conduction (toutes étapes négatives)",
            clinicalGuidance = if (isVtBrugada)
                "Urgence vitale : Amiodarone IV 300 mg en perfusion sur 20-60 min ou Cardioversion électrique synchronisée si mauvaise tolérance hémodynamique. NE JAMAIS administrer d'inhibiteurs calciques (Verapamil/Diltiazem : risque de collapsus et FV)."
            else "Manœuvres vagales ou Adénosine IV flash (6 mg puis 12 mg si besoin).",
            isHighRisk = isVtBrugada
        )
    }

    // =========================================================================================
    // 4. VERECKEI EN aVR
    // =========================================================================================
    var ver1 by remember { mutableStateOf(false) }
    var ver2 by remember { mutableStateOf(false) }
    var ver3 by remember { mutableStateOf(false) }
    var ver4 by remember { mutableStateOf(false) }
    val isVtVereckei = ver1 || ver2 || ver3 || ver4

    ToggleableClinicalListCard(
        badge = "ECG #4 • TACHYCARDIE QRS LARGE",
        title = "Algorithme de Vereckei en aVR pour Tachycardie à QRS Large",
        subtitle = "Algorithme unitaire rapide basé exclusivement sur la dérivation aVR",
        liveMetricBadge = if (isVtVereckei) "TV (aVR+)" else "TSV / Doute",
        isMetricAlert = isVtVereckei,
        accentColor = if (isVtVereckei) AlertCrimson else EcgGold,
        expanded = isOpen("VERECKEI"),
        onToggle = { toggle("VERECKEI") }
    ) {
        ScoreToggleRow("1. Présence d'une onde R initiale en aVR", "aVR R+", ver1) { ver1 = it }
        ScoreToggleRow("2. Largeur de l'onde r ou q initiale > 40 ms en aVR", "r/q > 40ms", ver2) { ver2 = it }
        ScoreToggleRow("3. Crochetage sur la branche descendante d'un complexe QRS à prédominance négative", "Crochetage", ver3) { ver3 = it }
        ScoreToggleRow("4. Rapport de vitesse d'activation Vi / Vt ≤ 1 (dépolarisation initiale plus lente que terminale)", "Vi/Vt ≤ 1", ver4) { ver4 = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Vereckei aVR :",
            primaryClassification = if (isVtVereckei) "DIAGNOSTIC DE TACHYCARDIE VENTRICULAIRE (TV) SELON VERECKEI" else "Critères aVR négatifs — Poursuivre l'analyse ou Brugada",
            clinicalGuidance = "Sensibilité globale 91,5% et spécificité 73,6%. Permet une décision rapide au lit du malade en salle de déchocage pour guider l'antiarythmique ou le choc électrique.",
            isHighRisk = isVtVereckei
        )
    }

    // =========================================================================================
    // 5. SYNDROME DE WELLENS
    // =========================================================================================
    var welTypeIndex by remember { mutableIntStateOf(0) }
    var welPainFree by remember { mutableStateOf(true) }
    val isWellens = welTypeIndex > 0 && welPainFree

    ToggleableClinicalListCard(
        badge = "ECG #5 • ISCHÉMIE CRITIQUE IVA",
        title = "Syndrome de Wellens (Alerte Sténose Critique de l'IVA Proximale)",
        subtitle = "Signe pré-infarctus d'occlusion imminente de l'interventriculaire antérieure",
        liveMetricBadge = if (isWellens) "WELLENS POSITIF ⚠️" else "Non Wellens",
        isMetricAlert = isWellens,
        accentColor = if (isWellens) AlertCrimson else EcgGold,
        expanded = isOpen("WELLENS"),
        onToggle = { toggle("WELLENS") }
    ) {
        MultiChoiceCriterionRow(
            label = "Morphologie des ondes T en V2–V3 (en phase indolore) :",
            options = listOf("Normale / Non évocatrice", "Type A : Biphasiques (+/-) (25%)", "Type B : Négatives profondes et symétriques (75%)"),
            selectedIndex = welTypeIndex,
            onSelect = { welTypeIndex = it }
        )
        Spacer(Modifier.height(8.dp))
        ScoreToggleRow(
            criterion = "Patient actuellement indolore (phase post-ischémique critique avec reperfusion transitoire)",
            pointsLabel = if (welPainFree) "Indolore" else "En crise",
            checked = welPainFree
        ) { welPainFree = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Syndrome de Wellens :",
            primaryClassification = if (isWellens)
                "SYNDROME DE WELLENS CONFIRMÉ (${if (welTypeIndex == 1) "Type A Biphasique 25%" else "Type B Négative Profonde 75%"})"
            else "Critères de Wellens non réunis",
            clinicalGuidance = if (isWellens)
                "URGENCE CARDIOVASCULAIRE MAJEURE : Indication formelle à une coronarographie urgente (sténose critique de l'IVA proximale > 90%). L'ÉPREUVE D'EFFORT EST STRICTEMENT CONTRE-INDIQUÉE (risque d'arrêt cardiaque / IDM antérieur étendu massif)."
            else "Vérifier la troponine us sériée et surveiller le tracé ECG à la reprise douloureuse.",
            isHighRisk = isWellens
        )
    }

    // =========================================================================================
    // 6. PATTERN DE DE WINTER
    // =========================================================================================
    var dewStd by remember { mutableStateOf(false) }
    var dewT by remember { mutableStateOf(false) }
    var dewAvr by remember { mutableStateOf(false) }
    var dewNoSte by remember { mutableStateOf(false) }
    val isDeWinter = dewStd && dewT

    ToggleableClinicalListCard(
        badge = "ECG #6 • ÉQUIVALENT STEMI",
        title = "Pattern de de Winter (Équivalent STEMI d'Occlusion Aiguë de l'IVA)",
        subtitle = "Occlusion aiguë de l'IVA sans sus-décalage de ST classique (2% des cas)",
        liveMetricBadge = if (isDeWinter) "DE WINTER (STEMI ÉQ.)" else "Négatif",
        isMetricAlert = isDeWinter,
        accentColor = if (isDeWinter) AlertCrimson else EcgGold,
        expanded = isOpen("DE_WINTER"),
        onToggle = { toggle("DE_WINTER") }
    ) {
        ScoreToggleRow("Sous-décalage du point J de 1 à 3 mm ascendant dans les dérivations précordiales V1 à V6", "Requis", dewStd) { dewStd = it }
        ScoreToggleRow("Ondes T amples, pointues, symétriques et positives débutant immédiatement après le sous-décalage", "Requis", dewT) { dewT = it }
        ScoreToggleRow("Sus-décalage de ST de 0,5 à 1 mm en dérivation aVR", "Soutien", dewAvr) { dewAvr = it }
        ScoreToggleRow("Absence de sus-décalage de ST antérieur classique et durée de QRS conservée", "Critère", dewNoSte) { dewNoSte = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Pattern de de Winter :",
            primaryClassification = if (isDeWinter) "PATTERN DE DE WINTER AVÉRÉ — OCCLUSION AIGUË DE L'IVA PROXIMALE" else "Critères de Winter non réunis",
            clinicalGuidance = if (isDeWinter)
                "Prise en charge identique à un STEMI aigu : Coronarographie et angioplastie immédiate H24 d'urgence sans attendre le résultat de la troponine (Classe I ESC 2023)."
            else "Surveillance ECG et troponine us sériée 0h/1h.",
            isHighRisk = isDeWinter
        )
    }

    // =========================================================================================
    // 7. HVG MULTI-CRITÈRES (Sokolow, Cornell, Romhilt)
    // =========================================================================================
    var lvhSv1Text by remember { mutableStateOf("18") }
    var lvhRv5Text by remember { mutableStateOf("22") }
    var lvhRavlText by remember { mutableStateOf("14") }
    var lvhSv3Text by remember { mutableStateOf("16") }
    var lvhQrsText by remember { mutableStateOf("100") }
    var isMaleLvh by remember { mutableStateOf(true) }
    var lvhStrain by remember { mutableStateOf(false) }

    val sv1 = lvhSv1Text.toFloatOrNull() ?: 0f
    val rv5 = lvhRv5Text.toFloatOrNull() ?: 0f
    val ravl = lvhRavlText.toFloatOrNull() ?: 0f
    val sv3 = lvhSv3Text.toFloatOrNull() ?: 0f
    val qrsMs = lvhQrsText.toFloatOrNull() ?: 90f

    val sokolow = sv1 + rv5
    val cornellVolt = ravl + sv3
    val cornellProd = cornellVolt * qrsMs
    val cornellThresh = if (isMaleLvh) 28f else 20f

    val isSokolowPos = sokolow >= 35f
    val isCornellVoltPos = cornellVolt > cornellThresh
    val isCornellProdPos = cornellProd > 2440f
    val isLvhPositive = isSokolowPos || isCornellVoltPos || isCornellProdPos

    ToggleableClinicalListCard(
        badge = "ECG #7 • HYPERTROPHIE VG",
        title = "Calculateur Multi-Critères d'Hypertrophie Ventriculaire Gauche (HVG)",
        subtitle = "Sokolow-Lyon, Voltage & Produit de Cornell, Surcharge VG (Strain Pattern)",
        liveMetricBadge = if (isLvhPositive) "HVG POSITIVE (${sokolow.toInt()} mm)" else "ECG Normal (${sokolow.toInt()} mm)",
        isMetricAlert = isLvhPositive,
        accentColor = if (isLvhPositive) AlertCrimson else EcgGold,
        expanded = isOpen("LVH"),
        onToggle = { toggle("LVH") }
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScoreNumericField("Onde S en V1 (mm)", lvhSv1Text, { lvhSv1Text = it }, Modifier.weight(1f))
            ScoreNumericField("Onde R en V5/V6 (mm)", lvhRv5Text, { lvhRv5Text = it }, Modifier.weight(1f))
            ScoreNumericField("Onde R en aVL (mm)", lvhRavlText, { lvhRavlText = it }, Modifier.weight(1f))
            ScoreNumericField("Onde S en V3 (mm)", lvhSv3Text, { lvhSv3Text = it }, Modifier.weight(1f))
            ScoreNumericField("Durée QRS (ms)", lvhQrsText, { lvhQrsText = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FilterChip(
                selected = isMaleLvh,
                onClick = { isMaleLvh = true },
                label = { Text("Homme (Cornell > 28 mm)", fontSize = 12.sp) }
            )
            FilterChip(
                selected = !isMaleLvh,
                onClick = { isMaleLvh = false },
                label = { Text("Femme (Cornell > 20 mm)", fontSize = 12.sp) }
            )
        }
        ScoreToggleRow("Surcharge ventriculaire gauche (Strain pattern : ST descendant + T négative asymétrique)", "Strain", lvhStrain) { lvhStrain = it }

        ScoreSummaryBanner(
            scoreTitle = "Indices d'HVG Électrique :",
            primaryClassification = if (isLvhPositive)
                "HVG ÉLECTRIQUE CONFIRMÉE : Sokolow-Lyon = ${sokolow.toInt()} mm (${if (isSokolowPos) "≥35 mm POSITIF" else "<35"}), Cornell = ${"%.1f".format(cornellVolt)} mm (${if (isCornellVoltPos) "POSITIF" else "Négatif"}), Produit Cornell = ${cornellProd.toInt()} mm·ms"
            else "Pas d'HVG électrique significative (Sokolow = ${sokolow.toInt()} mm, Cornell = ${"%.1f".format(cornellVolt)} mm)",
            clinicalGuidance = "Confirmer par Échocardiographie transthoracique (mesure de la masse VG indexée g/m² et de l'épaisseur relative de paroi RWT pour typer l'hypertrophie concentrique ou excentrique).",
            isHighRisk = isLvhPositive
        )
    }

    // =========================================================================================
    // 8. SCORE DE TISDALE POUR QTC
    // =========================================================================================
    var tisAge by remember { mutableStateOf(false) }
    var tisFem by remember { mutableStateOf(false) }
    var tisDiur by remember { mutableStateOf(false) }
    var tisK by remember { mutableStateOf(false) }
    var tisBaseQtc by remember { mutableStateOf(false) }
    var tisAmi by remember { mutableStateOf(false) }
    var tisDrugs by remember { mutableStateOf(false) }
    var tisSepsis by remember { mutableStateOf(false) }
    var tisHf by remember { mutableStateOf(false) }

    val tisdalePts = (if (tisAge) 1 else 0) + (if (tisFem) 1 else 0) + (if (tisDiur) 1 else 0) +
            (if (tisK) 2 else 0) + (if (tisBaseQtc) 2 else 0) + (if (tisAmi) 2 else 0) +
            (if (tisDrugs) 3 else 0) + (if (tisSepsis) 3 else 0) + (if (tisHf) 3 else 0)
    val isTisdaleHigh = tisdalePts >= 11

    ToggleableClinicalListCard(
        badge = "ECG #8 • RISQUE QTC",
        title = "Score de Tisdale — Risque d'Allongement du QTc et Torsades de Pointes",
        subtitle = "Stratification du risque chez le patient hospitalisé sous médicaments torsadogènes",
        liveMetricBadge = "$tisdalePts / 21 pts (${if (isTisdaleHigh) "Haut Risque" else if (tisdalePts >= 7) "Modéré" else "Faible"})",
        isMetricAlert = isTisdaleHigh,
        accentColor = if (isTisdaleHigh) AlertCrimson else EcgGold,
        expanded = isOpen("TISDALE"),
        onToggle = { toggle("TISDALE") }
    ) {
        ScoreToggleRow("Âge ≥ 68 ans", "+1 pt", tisAge) { tisAge = it }
        ScoreToggleRow("Sexe féminin", "+1 pt", tisFem) { tisFem = it }
        ScoreToggleRow("Prise de diurétique de l'anse (Furosémide)", "+1 pt", tisDiur) { tisDiur = it }
        ScoreToggleRow("Kaliémie K+ sérique ≤ 3,5 mmol/L", "+2 pts", tisK) { tisK = it }
        ScoreToggleRow("QTc initial calculé ≥ 450 ms", "+2 pts", tisBaseQtc) { tisBaseQtc = it }
        ScoreToggleRow("Infarctus aigu du myocarde récent", "+2 pts", tisAmi) { tisAmi = it }
        ScoreToggleRow("Prescription de ≥ 2 médicaments allongeant le QTc", "+3 pts", tisDrugs) { tisDrugs = it }
        ScoreToggleRow("Sepsis sévère / état de choc", "+3 pts", tisSepsis) { tisSepsis = it }
        ScoreToggleRow("Insuffisance cardiaque décompensée", "+3 pts", tisHf) { tisHf = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Risque Tisdale QTc :",
            primaryClassification = if (isTisdaleHigh) "HAUT RISQUE DE PROLONGATION DU QTC ET TORSADES DE POINTES ($tisdalePts/21 pts)"
            else if (tisdalePts >= 7) "Risque Modéré d'allongement du QTc ($tisdalePts/21 pts)"
            else "Faible Risque d'allongement du QTc ($tisdalePts/21 pts)",
            clinicalGuidance = if (isTisdaleHigh)
                "Précautions impératives : Surveillance scopée continue du QTc, correction de l'hypokaliémie (K+ cible > 4,0 mmol/L) et de l'hypomagnésémie (Mg cible > 2,0 mg/dL), réévaluation ou arrêt des molécules torsadogènes."
            else "Surveillance ECG standard au lit.",
            isHighRisk = isTisdaleHigh
        )
    }

    // =========================================================================================
    // 9. SCORE ECG DE DANIEL POUR EP
    // =========================================================================================
    var danTachy by remember { mutableStateOf(false) }
    var danBbrC by remember { mutableStateOf(false) }
    var danBbrInc by remember { mutableStateOf(false) }
    var danTv1v4 by remember { mutableStateOf(false) }
    var danTv1v3 by remember { mutableStateOf(false) }
    var danTv1v2 by remember { mutableStateOf(false) }
    var danS1q3t3 by remember { mutableStateOf(false) }
    var danS1 by remember { mutableStateOf(false) }
    var danQrV1 by remember { mutableStateOf(false) }

    val danielPts = (if (danTachy) 2 else 0) + (if (danBbrC) 2 else 0) + (if (danBbrInc) 1 else 0) +
            (if (danTv1v4) 4 else if (danTv1v3) 3 else if (danTv1v2) 2 else 0) +
            (if (danS1q3t3) 2 else 0) + (if (danS1) 1 else 0) + (if (danQrV1) 2 else 0)
    val isDanielHigh = danielPts >= 6

    ToggleableClinicalListCard(
        badge = "ECG #9 • EMBOLIE PULMONAIRE",
        title = "Score ECG de Daniel pour Embolie Pulmonaire Aiguë (0–21 pts)",
        subtitle = "Signes de surcharge ventriculaire droite et risque de cœur pulmonaire aigu",
        liveMetricBadge = "Daniel $danielPts pts (${if (isDanielHigh) "Dysfonction VD" else "Normal/Discret"})",
        isMetricAlert = isDanielHigh,
        accentColor = if (isDanielHigh) AlertCrimson else EcgGold,
        expanded = isOpen("DANIEL_PE"),
        onToggle = { toggle("DANIEL_PE") }
    ) {
        ScoreToggleRow("Tachycardie sinusale > 100 bpm", "+2 pts", danTachy) { danTachy = it }
        ScoreToggleRow("Bloc de branche droit complet (BBDC)", "+2 pts", danBbrC) { danBbrC = it; if (it) danBbrInc = false }
        ScoreToggleRow("Bloc de branche droit incomplet (BBDIC)", "+1 pt", danBbrInc) { danBbrInc = it; if (it) danBbrC = false }
        ScoreToggleRow("Ondes T négatives de V1 à V4", "+4 pts", danTv1v4) { danTv1v4 = it; if (it) { danTv1v3 = false; danTv1v2 = false } }
        ScoreToggleRow("Ondes T négatives de V1 à V3", "+3 pts", danTv1v3) { danTv1v3 = it; if (it) { danTv1v4 = false; danTv1v2 = false } }
        ScoreToggleRow("Ondes T négatives en V1 et V2", "+2 pts", danTv1v2) { danTv1v2 = it; if (it) { danTv1v4 = false; danTv1v3 = false } }
        ScoreToggleRow("Aspect classique S1Q3T3 (Onde S en DI, Onde Q et onde T négative en DIII)", "+2 pts", danS1q3t3) { danS1q3t3 = it }
        ScoreToggleRow("Onde S persistante en DI (profondeur > 1,5 mm)", "+1 pt", danS1) { danS1 = it }
        ScoreToggleRow("Onde qR en dérivation V1", "+2 pts", danQrV1) { danQrV1 = it }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Score de Daniel :",
            primaryClassification = if (isDanielHigh) "HAUTE SUSPICION D'HYPERTENSION PULMONAIRE AIGUË ET DYSFONCTION VD ($danielPts pts ≥ 6)"
            else "Signes ECG discrets de surcharge droite ($danielPts pts)",
            clinicalGuidance = if (isDanielHigh)
                "Forte corrélation avec une PAPs > 50 mmHg et dysfonction VD à l'ETT. Réaliser sans délai un angioscanner thoracique ou une ETT au lit pour évaluer le cœur droit."
            else "Interpréter en association avec le score de Wells/Genève et les D-Dimères.",
            isHighRisk = isDanielHigh
        )
    }

    // =========================================================================================
    // 10. FORMULE DE SMITH À 3 VARIABLES (STEMI vs REPOL)
    // =========================================================================================
    var smQtcText by remember { mutableStateOf("410") }
    var smRv4Text by remember { mutableStateOf("16") }
    var smSteText by remember { mutableStateOf("2.0") }

    val smQtc = smQtcText.toFloatOrNull() ?: 400f
    val smRv4 = smRv4Text.toFloatOrNull() ?: 10f
    val smSte = smSteText.toFloatOrNull() ?: 1.0f

    val smithScore = (1.196f * smSte) + (0.059f * smQtc) - (0.326f * smRv4)
    val isSmithOcclusion = smithScore >= 23.4f

    ToggleableClinicalListCard(
        badge = "ECG #10 • STEMI vs REPOL",
        title = "Formule de Smith à 3 Variables (STEMI Antérieur Subtil vs Repolarisation Précoce)",
        subtitle = "Distingue l'occlusion subtile de l'IVA d'une repolarisation précoce bénigne avec sus-décalage en V1–V4",
        liveMetricBadge = "Smith ${"%.1f".format(smithScore)} (${if (isSmithOcclusion) "Occlusion IVA" else "Repol bénigne"})",
        isMetricAlert = isSmithOcclusion,
        accentColor = if (isSmithOcclusion) AlertCrimson else EcgGold,
        expanded = isOpen("SMITH_REPOL"),
        onToggle = { toggle("SMITH_REPOL") }
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScoreNumericField("QTc calculé (ms)", smQtcText, { smQtcText = it }, Modifier.weight(1f))
            ScoreNumericField("Amplitude onde R en V4 (mm)", smRv4Text, { smRv4Text = it }, Modifier.weight(1f))
            ScoreNumericField("Sus-décalage ST à 60ms du point J en V3 (mm)", smSteText, { smSteText = it }, Modifier.weight(1f))
        }

        ScoreSummaryBanner(
            scoreTitle = "Verdict Formule de Smith :",
            primaryClassification = if (isSmithOcclusion)
                "OCCLUSION DE L'IVA TRÈS PROBABLE (Score = ${"%.1f".format(smithScore)} ≥ 23,4)"
            else "Repolarisation Précoce Bénigne Probable (Score = ${"%.1f".format(smithScore)} < 23,4)",
            clinicalGuidance = if (isSmithOcclusion)
                "Valeur seuil ≥ 23,4 : Sensibilité 86%, Spécificité 91% pour l'occlusion aiguë de l'IVA proximale. Coronarographie immédiate recommandée sans retard."
            else "Faible probabilité d'occlusion aiguë, mais à confronter aux cinétiques sériées de troponine et au contexte clinique.",
            isHighRisk = isSmithOcclusion
        )
    }

    // =========================================================================================
    // 11. LOCALISATION DE L'ARTÈRE COUPABLE DANS LE STEMI & EXTENSION VD / POSTÉRIEURE
    // =========================================================================================
    var culpritMode by remember { mutableIntStateOf(0) }
    var infSte3Gt2 by remember { mutableStateOf(true) }
    var infStd1Avl by remember { mutableStateOf(true) }
    var infV4rSte by remember { mutableStateOf(false) }
    var antSteAvrV1 by remember { mutableStateOf(false) }

    val culpritVerdict = when (culpritMode) {
        0 -> if (infSte3Gt2 && infStd1Avl) {
            "Occlusion de la CORONAIRE DROITE (CD) probable (Spécificité > 92%)" +
                if (infV4rSte) " • CD PROXIMALE avec INFARCTUS DU VENTRICULE DROIT (Sus-ST V3R/V4R ≥ 1 mm) → CONTRE-INDICATION ABSOLUE AUX DÉRIVÉS NITRÉS !" else ""
        } else {
            "Occlusion de l'ARTÈRE CIRCONFLEXE (Cx) probable (Sus-ST DII ≥ DIII, Sus-ST DI/aVL/V5-V6)"
        }
        1 -> if (antSteAvrV1) {
            "Occlusion de l'IVA PROXIMALE (avant la 1re Septale S1) ou du TRONC COMMUN GAUCHE (Sus-ST en aVR/V1 + miroirs inférieurs DII-DIII-aVF)"
        } else {
            "Occlusion de l'IVA MOYENNE / DISTALE (après S1/D1 : Sus-ST V2–V6 sans sus-ST en V1/aVR)"
        }
        else -> "STEMI POSTÉRIEUR / BASAL ISOLÉ (Miroir en V1–V3 : R/S > 1 en V1-V2, Sous-ST horizontal ≥ 0,5 mm V1–V3, Sus-ST V7–V9 ≥ 0,5 mm)"
    }

    ToggleableClinicalListCard(
        badge = "ECG #11 • ARTÈRE COUPABLE STEMI",
        title = "Algorithme de Localisation de l'Artère Coupable (CD vs Cx, IVA Proximale, VD V4R, V7–V9)",
        subtitle = "Prédit l'artère coronaire occluse et dépiste l'extension au Ventricule Droit (V3R–V4R) ou Postérieure (V7–V9)",
        liveMetricBadge = if (culpritMode == 0 && infV4rSte) "EXTENSION VD (V4R+)" else "Localisation ECG",
        isMetricAlert = true,
        accentColor = AlertCrimson,
        expanded = isOpen("CULPRIT_STEMI"),
        onToggle = { toggle("CULPRIT_STEMI") }
    ) {
        MultiChoiceCriterionRow(
            "Territoire Sus-Décalé Principal",
            listOf("STEMI Inférieur (DII, DIII, aVF)", "STEMI Antérieur (V1–V6, DI, aVL)", "Miroir Antérieur V1–V3 (Postérieur V7–V9)"),
            culpritMode
        ) { culpritMode = it }

        if (culpritMode == 0) {
            ScoreToggleRow("Sus-décalage ST en DIII > Sus-décalage ST en DII (vecteur ST orienté à droite > +90°)", "CD", infSte3Gt2) { infSte3Gt2 = it }
            ScoreToggleRow("Sous-décalage ST en miroir en DI et aVL (> 1 mm)", "CD", infStd1Avl) { infStd1Avl = it }
            ScoreToggleRow("Sus-décalage ST ≥ 1 mm en V4R (et V3R) sur les dérivations droites", "CD Proximale + Infarctus VD", infV4rSte) { infV4rSte = it }
        } else if (culpritMode == 1) {
            ScoreToggleRow("Sus-décalage ST en V1 (> 2 mm) et/ou en aVR avec sous-décalage inférieur en miroir", "IVA Proximale / TCG", antSteAvrV1) { antSteAvrV1 = it }
        }

        ScoreSummaryBanner(
            scoreTitle = "Artère Coupable & Territoire :",
            primaryClassification = culpritVerdict,
            clinicalGuidance = "Toujours enregistrer un ECG 18 dérivations (V3R, V4R, V7, V8, V9) devant tout syndrome coronarien aigu inférieur ou tout sous-décalage de V1 à V3. Si V4R+ : remplissage prudent et proscrire formellement les dérivés nitrés.",
            isHighRisk = true
        )
    }

    // =========================================================================================
    // 12. BLOCS AURICULO-VENTRICULAIRES, BLOCS BIFASCICULAIRES & ALTERNANCE DE BRANCHE
    // =========================================================================================
    var blockType by remember { mutableIntStateOf(3) }
    val blockHighRisk = blockType >= 2

    ToggleableClinicalListCard(
        badge = "ECG #12 • CONDUCTION & STIMULATION",
        title = "Guide ECG des Blocs Auriculo-Ventriculaires (BAV), Blocs Bifasciculaires & Indications PM",
        subtitle = "Différencie Mobitz I (nodal) vs Mobitz II / BAV 2:1 / BAV 3 (infra-hisien) et bloc alternant (ESC 2021)",
        liveMetricBadge = if (blockHighRisk) "Indication PM Classe I" else "Surveillance",
        isMetricAlert = blockHighRisk,
        accentColor = if (blockHighRisk) AlertCrimson else AccentBlue,
        expanded = isOpen("AV_BLOCKS"),
        onToggle = { toggle("AV_BLOCKS") }
    ) {
        MultiChoiceCriterionRow(
            "Type de Trouble Conductif sur l'ECG 12D",
            listOf(
                "BAV 1er degré (PR > 200 ms)",
                "BAV II Mobitz I (Wenckebach)",
                "BAV II Mobitz II ou BAV 2:1 à QRS large",
                "BAV 3e degré (Complet) ou Bloc Alternant"
            ),
            blockType
        ) { blockType = it }

        ScoreSummaryBanner(
            scoreTitle = "Classification Conductive & Indication ESC 2021 :",
            primaryClassification = when (blockType) {
                0 -> "BAV 1er Degré (PR > 200 ms, chaque onde P est conduite) — Bénin sauf si PR > 300 ms (pseudo-pacemaker syndrome)"
                1 -> "BAV 2e Degré Mobitz I (Allongement progressif du PR avant l'onde P bloquée) — Siège nodal habituel, bon pronostic"
                2 -> "BAV 2e Degré Mobitz II (Onde P bloquée inopinée à PR constant) — Siège INFRA-HISIEN à haut risque d'asystolie"
                else -> "BAV Complet (Dissociation AV complète P > QRS) ou Bloc de Branche Alternant — URGENCE RYTHMOLOGIQUE"
            },
            clinicalGuidance = if (blockHighRisk)
                "Indication formelle d'implantation de stimulateur cardiaque définitif (ESC 2021 Classe I) après élimination d'une cause réversible (hyperkaliémie, intoxication bêta-bloquant/digoxine/inhibiteur calcique, IDM inférieur aigu). En urgence : Isoprénaline IVSE ou sonde d'entraînement électrosystolique (SEES)."
            else "Arrêter les traitements bradycardisants non indispensables et surveiller l'évolution du PR.",
            isHighRisk = blockHighRisk
        )
    }

    // =========================================================================================
    // 13. CANALOPATHIES : SYNDROME DE BRUGADA (TYPE 1 COVED), QT COURT & DAVD (ONDE EPSILON)
    // =========================================================================================
    var channelType by remember { mutableIntStateOf(0) }

    ToggleableClinicalListCard(
        badge = "ECG #13 • CANALOPATHIES & MORT SUBITE",
        title = "Guide ECG des Canalopathies : Brugada Type 1 (Coved), Onde Epsilon (DAVD) & QT Court",
        subtitle = "Critères ECG diagnostiques en V1–V2 (2e/3e EIC), manœuvres de sensibilisation et contre-indications médicamenteuses",
        liveMetricBadge = if (channelType == 0) "Brugada Type 1" else "Canalopathie",
        isMetricAlert = true,
        accentColor = DeepAccent,
        expanded = isOpen("BRUGADA_CHANNEL"),
        onToggle = { toggle("BRUGADA_CHANNEL") }
    ) {
        MultiChoiceCriterionRow(
            "Pattern ECG Observé",
            listOf(
                "Brugada Type 1 ('Coved' ≥ 2 mm en V1–V2)",
                "Brugada Type 2 ('Saddle-back' en selle)",
                "DAVD (Onde Epsilon en V1–V3 + Ondes T- V1–V3)",
                "Syndrome du QT Court (QTc ≤ 340 ms)"
            ),
            channelType
        ) { channelType = it }

        ScoreSummaryBanner(
            scoreTitle = "Interprétation Rythmologique (ESC 2022) :",
            primaryClassification = when (channelType) {
                0 -> "PATTERN DE BRUGADA TYPE 1 DIAGNOSTIQUE : Sus-décalage du point J ≥ 2 mm en dôme ('coved-type') descendant avec onde T négative en V1 et/ou V2 (4e, 3e ou 2e EIC)."
                1 -> "Pattern de Brugada Type 2 ('Saddle-back') : Non diagnostique isolément — nécessite un placement haut des électrodes V1–V2 (2e/3e EIC) ou test pharmacologique (Ajmaline/Flécaïnide)."
                2 -> "Dysplasie Arythmogène du VD (DAVD / ARVC) : Onde Epsilon (potentiel tardif fin de QRS en V1–V3) + Inversion des ondes T de V1 à V3 après 14 ans + TV à retard gauche."
                else -> "Syndrome du QT Court Congénital (QTc ≤ 340 ms ou ≤ 360 ms avec histoire familiale/syncope) : Ondes T hautes, pointues et symétriques sans segment ST."
            },
            clinicalGuidance = "Dans le syndrome de Brugada : traiter agressivement toute FIÈVRE par Paracétamol (la fièvre démasque le Type 1 et déclenche la FV), proscrire les antiarythmiques de Classe IC (Flécaïnide, Propafénone) et consulter Brugadadrugs.org. Orage rythmique de Brugada : Isoprénaline IVSE + Quinidine.",
            isHighRisk = true
        )
    }

    // =========================================================================================
    // 14. TROUBLES MÉTABOLIQUES, DYSKALIÉMIES, DYSCALCÉMIES & ONDE J D'OSBORN
    // =========================================================================================
    var metabType by remember { mutableIntStateOf(0) }

    ToggleableClinicalListCard(
        badge = "ECG #14 • DYSKALIÉMIES & MÉTABOLIQUE",
        title = "Guide ECG des Urgences Métaboliques : Hyper/Hypokaliémie, Dyscalcémies & Onde J d'Osborn",
        subtitle = "Corrélation entre anomalies ECG (ondes T pointues, onde U, élargissement QRS, onde sinusoïdale) et traitement d'urgence",
        liveMetricBadge = if (metabType <= 1) "URGENCE VITALE" else "Métabolique",
        isMetricAlert = metabType <= 1,
        accentColor = if (metabType <= 1) AlertCrimson else EcgGold,
        expanded = isOpen("ELECTROLYTES_OSBORN"),
        onToggle = { toggle("ELECTROLYTES_OSBORN") }
    ) {
        MultiChoiceCriterionRow(
            "Anomalie Métabolique / Ionique sur l'ECG",
            listOf(
                "Hyperkaliémie Sévère (Ondes T en tente / QRS large)",
                "Hypokaliémie (Onde U prominente / Sous-ST / QTU long)",
                "Hypo / Hypercalcémie (Segment ST / QT)",
                "Hypothermie (Onde J d'Osborn)"
            ),
            metabType
        ) { metabType = it }

        ScoreSummaryBanner(
            scoreTitle = "Sémiologie ECG & Conduite à Tenir Immédiate :",
            primaryClassification = when (metabType) {
                0 -> "HYPERKALIÉMIE : (1) Ondes T amples, pointues, étroites 'en tente' → (2) Aplatissement onde P, allongement PR → (3) Élargissement diffus du QRS (> 120 ms) → (4) Aspect sinusoïdal pré-fibrillatoire."
                1 -> "HYPOKALIÉMIE : Sous-décalage ST, aplatissement/inversion de l'onde T et apparition d'une onde U ample (> 1 mm en V2–V3) fusionnant avec T (allongement du QU → risque majeur de Torsades de Pointes)."
                2 -> "DYSCALCÉMIE : Hypocalcémie = allongement isolé du segment ST isoélectrique (QTc long) ; Hypercalcémie = raccourcissement du segment ST (QTc court < 360 ms)."
                else -> "HYPOTHERMIE (< 32 °C) : Bradycardie sinusale/FA lente + Onde J d'Osborn (déflexion positive en dôme à la jonction QRS-ST, maximale en V3–V6)."
            },
            clinicalGuidance = when (metabType) {
                0 -> "SI QRS ÉLARGI OU TROUBLE CONDUCTIF : Injecter IMMÉDIATEMENT Gluconate ou Chlorure de Calcium 10% (10 mL IVL sur 2–3 min) pour protéger la membrane myocardique, puis Insuline 10 UI + 500 mL G10% IV + Aérosol Salbutamol + Kayexalate/Lokelma ou Hémodialyse."
                1 -> "Recharge potassique prudente (KCl IVSE sur voie centrale ou diluée, max 10–20 mmol/h sous scope) + Sulfate de Magnésium 2 g IV systématique (impossible de corriger l'hypokaliémie en cas d'hypomagnésémie associée)."
                else -> "Corriger le trouble ionique ou réchauffer progressivement le patient sous monitorage ECG continu."
            },
            isHighRisk = metabType <= 1
        )
    }

    // =========================================================================================
    // 15. SYNDROME DU QT LONG (LQTS) — SCORE DIAGNOSTIQUE DE SCHWARTZ & TYPES LQT1 / LQT2 / LQT3
    // =========================================================================================
    var lqtsQtMsText by remember { mutableStateOf("460") }
    var lqtsHrBpmText by remember { mutableStateOf("65") }
    val lqtsQtMs = lqtsQtMsText.toFloatOrNull() ?: 460f
    val lqtsHrBpm = (lqtsHrBpmText.toFloatOrNull() ?: 65f).coerceIn(25f, 220f)
    val rrSec = 60f / lqtsHrBpm
    val qtcBazett = (lqtsQtMs / sqrt(rrSec.toDouble())).roundToInt()
    val qtcFridericia = (lqtsQtMs / cbrt(rrSec.toDouble())).roundToInt()

    var schwQtcCat by remember { mutableIntStateOf(2) } // 0:<450, 1:450-459♂(+1), 2:460-479(+2), 3:≥480(+3)
    var schwRecovery4Min by remember { mutableStateOf(false) } // QTc 4 min recovery >= 480 ms (+1)
    var schwClinEventIdx by remember { mutableIntStateOf(0) } // 0:Aucun(0), 1:Syncope sans stress(+1), 2:Syncope avec stress(+2), 3:Torsades(+2)
    var schwTwa by remember { mutableStateOf(false) } // T-wave alternans (+1)
    var schwNotchedT by remember { mutableStateOf(false) } // Notched T in >=3 leads (+1)
    var schwLowHr by remember { mutableStateOf(false) } // Low HR for age (+0.5)
    var schwDeafness by remember { mutableStateOf(false) } // Jervell & Lange-Nielsen (+0.5)
    var schwFamIdx by remember { mutableIntStateOf(0) } // 0:Aucun(0), 1:SCD <30y 1er deg(+0.5), 2:LQTS confirmé famille(+1)
    var lqtsGenotypeTab by remember { mutableIntStateOf(0) } // 0:LQT1, 1:LQT2, 2:LQT3, 3:Autres/Acquis

    val schwScore = when (schwQtcCat) { 1 -> 1.0f; 2 -> 2.0f; 3 -> 3.0f; else -> 0f } +
        (if (schwRecovery4Min) 1.0f else 0f) +
        when (schwClinEventIdx) { 1 -> 1.0f; 2, 3 -> 2.0f; else -> 0f } +
        (if (schwTwa) 1.0f else 0f) +
        (if (schwNotchedT) 1.0f else 0f) +
        (if (schwLowHr) 0.5f else 0f) +
        (if (schwDeafness) 0.5f else 0f) +
        when (schwFamIdx) { 1 -> 0.5f; 2 -> 1.0f; else -> 0f }
    val isSchwHigh = schwScore >= 3.5f

    ToggleableClinicalListCard(
        badge = "ECG #15 • SYNDROME DU QT LONG",
        title = "Syndrome du QT Long (LQTS) — Score de Schwartz & Types LQT1 / LQT2 / LQT3",
        subtitle = "Calculateur QTc (Bazett / Fridericia), Score Diagnostique de Schwartz (1993/2011) & Différenciation Génotypique",
        liveMetricBadge = "Schwartz ${"%.1f".format(schwScore)} pts • QTc ${qtcBazett}ms",
        isMetricAlert = isSchwHigh || qtcBazett >= 480,
        accentColor = if (isSchwHigh) AlertCrimson else EcgGold,
        expanded = isOpen("LQTS_SCHWARTZ"),
        onToggle = { toggle("LQTS_SCHWARTZ") }
    ) {
        Text("Calculateur Rapide QTc (Hors BBG / Médicament allongeant QT) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScoreNumericField("QT mesuré (ms)", lqtsQtMsText, { lqtsQtMsText = it }, Modifier.weight(1f))
            ScoreNumericField("FC (bpm)", lqtsHrBpmText, { lqtsHrBpmText = it }, Modifier.weight(1f))
        }
        Text(
            "QTc Bazett = $qtcBazett ms  |  QTc Fridericia = $qtcFridericia ms (Recommandé si FC < 60 ou > 100 bpm)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (qtcBazett >= 480) AlertCrimson else AccentBlue
        )
        HorizontalDivider(color = ecgColors.cardBorder)

        Text("Score Diagnostique de Schwartz (en l'absence de cause secondaire) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        MultiChoiceCriterionRow(
            "Catégorie QTc Bazett",
            listOf("< 450 ms (0)", "450–459 ms ♂ (+1)", "460–479 ms (+2)", "≥ 480 ms (+3)"),
            schwQtcCat
        ) { schwQtcCat = it }
        ScoreToggleRow("QTc ≥ 480 ms à la 4e minute de récupération après test d'effort (Schwartz 2011)", "+1 pt", schwRecovery4Min) { schwRecovery4Min = it }
        MultiChoiceCriterionRow(
            "Torsades de Pointes ou Syncope (mutuellement exclusifs pour TdP)",
            listOf("Aucun (0)", "Syncope sans stress (+1)", "Syncope à l'effort/émotion (+2)", "Torsades de Pointes (+2)"),
            schwClinEventIdx
        ) { schwClinEventIdx = it }
        ScoreToggleRow("Alternance des ondes T (T-wave alternans)", "+1 pt", schwTwa) { schwTwa = it }
        ScoreToggleRow("Ondes T bifides / crochetées ('Notched T') dans ≥ 3 dérivations", "+1 pt", schwNotchedT) { schwNotchedT = it }
        ScoreToggleRow("Bradycardie sinusale pour l'âge (< 2e percentile)", "+0,5 pt", schwLowHr) { schwLowHr = it }
        ScoreToggleRow("Surdité congénitale neurosensorielle (Syndrome de Jervell et Lange-Nielsen)", "+0,5 pt", schwDeafness) { schwDeafness = it }
        MultiChoiceCriterionRow(
            "Histoire Familiale (un seul critère retenu)",
            listOf("Aucune (0)", "Mort subite inexpliquée < 30 ans (1er degré) (+0,5)", "Membre famille avec LQTS confirmé (+1)"),
            schwFamIdx
        ) { schwFamIdx = it }

        ScoreSummaryBanner(
            scoreTitle = "Score de Schwartz : ${"%.1f".format(schwScore)} / 9 pts",
            primaryClassification = when {
                schwScore >= 3.5f -> "HAUTE PROBABILITÉ / DIAGNOSTIC DE LQTS CONFIRMÉ (≥ 3,5 pts)"
                schwScore >= 1.5f -> "PROBABILITÉ INTERMÉDIAIRE DE LQTS (1,5–3,0 pts) — Holter, Test d'Effort (4e min récup.) & Génétique"
                else -> "Faible Probabilité de LQTS Congénital (≤ 1,0 pt)"
            },
            clinicalGuidance = "Bilan ESC 2022 : Éliminer toute cause acquise (K+, Mg2+, Ca2+, médicaments sur CredibleMeds.org). Traitement fondamental par Bêta-bloquant non sélectif (Nadolol 1re ligne) + éviction strictes sports compétitifs si non contrôlé / nage non surveillée (LQT1).",
            isHighRisk = isSchwHigh
        )

        HorizontalDivider(color = ecgColors.cardBorder)
        Text("Morphologie ECG, Génétique & Prise en Charge par Type de LQTS :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        MultiChoiceCriterionRow(
            "Sous-Type LQTS",
            listOf("LQT1 (KCNQ1)", "LQT2 (KCNH2)", "LQT3 (SCN5A)", "LQT7/8 & Acquis"),
            lqtsGenotypeTab
        ) { lqtsGenotypeTab = it }

        ScoreSummaryBanner(
            scoreTitle = when (lqtsGenotypeTab) {
                0 -> "LQT1 — Mutation KCNQ1 (Canal Potassique IKs • 40–45%)"
                1 -> "LQT2 — Mutation KCNH2 / hERG (Canal Potassique IKr • 35–40%)"
                2 -> "LQT3 — Mutation SCN5A (Gain fonction Canal Sodique INa tardif • 5–10%)"
                else -> "Formes Rares (LQT7 Andersen-Tawil / LQT8 Timothy) & QT Long Acquis"
            },
            primaryClassification = when (lqtsGenotypeTab) {
                0 -> "ECG : Onde T à BASE LARGE débutant tôt après le QRS, durée QT allongée avec T ample/symétrique."
                1 -> "ECG : Onde T PLATE, peu ample, BIFIDE ou CROCHETÉE ('Notched') en précordiales."
                2 -> "ECG : LONG SEGMENT ST ISOÉLECTRIQUE plat suivi d'une onde T TARDIVE, étroite et pointue."
                else -> "LQT7 (KCNJ2) : Onde U géante + paralysie périodique hypokaliémique | LQT8 (CACNA1C) : QTc > 550 ms + syndactylie + BAV 2:1."
            },
            clinicalGuidance = when (lqtsGenotypeTab) {
                0 -> "• GÂCHETTE : Effort physique intense et surtout NAGE / immersion en eau froide.\n• TRAITEMENT : Très haute sensibilité au NADOLOL / Propranolol (éviter Métoprolol). Contre-indication nage seule."
                1 -> "• GÂCHETTE : Bruits soudains (réveil matin, téléphone), stress émotionnel aigu et PÉRIODE POST-PARTUM (femmes ++).\n• TRAITEMENT : Nadolol + Supplémentation K+ stricte (cible ≥ 4.0–4.5 mmol/L). Retirer alarmes sonores brutales."
                2 -> "• GÂCHETTE : SOMMEIL, repos et bradycardie nocturne (le QTc se raccourcit paradoxalement à l'effort !).\n• TRAITEMENT : MÉXILÉTINE (raccourcit QTc via blocage INa tardif, ESC Classe I) ± Nadolol/Propranolol si toléré. DAI si syncope / QTc > 500 ms."
                else -> "QT LONG ACQUIS (médicamenteux) : Tous les bloqueurs hERG/IKr (Amiodarone, Sotalol, Halopéridol, Érythromycine, Ciprofloxacine, Ondansétron, Méthadone) + hypokaliémie/hypomagnésémie/bradycardie → Arrêt immédiat + MgSO4 2g IV + K+ 4.5–5.0."
            },
            isHighRisk = true
        )
    }

    // =========================================================================================
    // 16. HYPERTROPHIE VENTRICULAIRE DROITE (HVD / RVH) & DIAGNOSTICS DIFFÉRENTIELS R EN V1
    // =========================================================================================
    var rvhRv1Text by remember { mutableStateOf("8.0") }
    var rvhSv56Text by remember { mutableStateOf("5.0") }
    val rvhSokolow = (rvhRv1Text.toFloatOrNull() ?: 0f) + (rvhSv56Text.toFloatOrNull() ?: 0f)
    var rvhRsGt1 by remember { mutableStateOf(true) }
    var rvhRv1Ge7 by remember { mutableStateOf(true) }
    var rvhRad110 by remember { mutableStateOf(false) }
    var rvhRsLatLt1 by remember { mutableStateOf(false) }
    var rvhStrain by remember { mutableStateOf(false) }
    var rvhPpulm by remember { mutableStateOf(false) }

    val rvhCount = (if (rvhSokolow >= 10.5f) 1 else 0) +
        listOf(rvhRsGt1, rvhRv1Ge7, rvhRad110, rvhRsLatLt1, rvhStrain, rvhPpulm).count { it }
    val isRvhHigh = rvhCount >= 2 || (rvhSokolow >= 10.5f && (rvhRad110 || rvhStrain))

    ToggleableClinicalListCard(
        badge = "ECG #16 • HVD / RVH & CŒUR DROIT",
        title = "Hypertrophie Ventriculaire Droite (HVD / RVH) & Diagnostic Différentiel Grande Onde R en V1",
        subtitle = "Indice de Sokolow-Lyon Droit (RV1 + SV5/V6 ≥ 10,5 mm), critères AHA/HRS & pièges (Post-IDM, WPW Type A, BRD)",
        liveMetricBadge = "Sokolow VD ${"%.1f".format(rvhSokolow)} mm ($rvhCount crit.)",
        isMetricAlert = isRvhHigh,
        accentColor = if (isRvhHigh) AlertCrimson else AccentBlue,
        expanded = isOpen("RVH_HVD"),
        onToggle = { toggle("RVH_HVD") }
    ) {
        Text("Mesures en V1 et Précordiales Gauches (10 mm = 1 mV) :", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = DeepNavy)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScoreNumericField("Onde R en V1 (mm)", rvhRv1Text, { rvhRv1Text = it }, Modifier.weight(1f))
            ScoreNumericField("Onde S en V5/V6 (mm)", rvhSv56Text, { rvhSv56Text = it }, Modifier.weight(1f))
        }
        Text(
            "Indice de Sokolow-Lyon HVD (RV1 + SV5/V6) = ${"%.1f".format(rvhSokolow)} mm (Seuil ≥ 10,5 mm)",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (rvhSokolow >= 10.5f) AlertCrimson else EmeraldOk
        )
        ScoreToggleRow("Ratio R/S en V1 > 1,0 (Onde R prédominante sur l'onde S en V1 sans BRD)", "Spé ~95%", rvhRsGt1) { rvhRsGt1 = it }
        ScoreToggleRow("Onde R en V1 ≥ 7 mm (ou S V1 < 2 mm, ou aspect qR en V1)", "Majeur", rvhRv1Ge7) { rvhRv1Ge7 = it }
        ScoreToggleRow("Déviation Axiale Droite (QRS ≥ +110° : négatif en DI, positif en aVF/DIII)", "+Axe Droit", rvhRad110) { rvhRad110 = it }
        ScoreToggleRow("Ratio R/S < 1,0 en V5 ou V6 (onde S profonde > R en latéral gauche)", "Rot. Hor.", rvhRsLatLt1) { rvhRsLatLt1 = it }
        ScoreToggleRow("Surcharge Systolique VD ('RV Strain' : sous-décalage ST + T négatives V1–V3)", "Sévérité", rvhStrain) { rvhStrain = it }
        ScoreToggleRow("Hypertrophie Auriculaire Droite associée (Onde P 'pulmonaire' ≥ 2,5 mm en DII)", "HAD", rvhPpulm) { rvhPpulm = it }

        ScoreSummaryBanner(
            scoreTitle = "Synthèse HVD ($rvhCount critère(s) positif(s)) :",
            primaryClassification = if (isRvhHigh) "HVD ÉLECTRIQUE TRÈS PROBABLE / SÉVÈRE (Rechercher HTAP, Cœur Pulmonaire Chronique, Sténose Pulmonaire, Tétralogie de Fallot, CIA)"
            else if (rvhCount == 1) "Critère HVD Isolé — À corréler à l'ETT (paroi libre VD > 5 mm, PAPs, TAPSE)"
            else "Pas de critère électrique franc d'HVD",
            clinicalGuidance = "⚠️ TOUJOURS ÉCARTER LES 6 DIAGNOSTICS DIFFÉRENTIELS D'UNE GRANDE ONDE R EN V1 :\n1) Infarctus Postéro-Basal / Latéral (miroir d'une onde Q postérieure → faire V7–V9) ;\n2) Bloc de Branche Droit complet/incomplet (rsR' avec QRS élargi) ;\n3) Pré-excitation WPW Type A (voie accessoire gauche : PR court + onde delta positive en V1) ;\n4) CMH Septale / Rotation Antihoraire ;\n5) Dextrocardie ou inversion d'électrodes V1–V2 ;\n6) Sujet jeune / Enfant normal.",
            isHighRisk = isRvhHigh
        )
    }

    // =========================================================================================
    // 17. TACHYCARDIES À QRS FINS (TRIN / TRVA / TA), FLUTTER ATRIAL & PHÉNOMÈNE D'ASHMAN
    // =========================================================================================
    var svtRpMode by remember { mutableIntStateOf(0) } // 0:RP<70ms, 1:70<=RP<PR, 2:RP>PR, 3:Flutter, 4:Irregulière

    ToggleableClinicalListCard(
        badge = "ECG #17 • TSV & FLUTTER ATRIAL",
        title = "Tachycardies à QRS Fins (TRIN, TRVA, TA), Flutter Atrial & Phénomène d'Ashman",
        subtitle = "Algorithme selon l'intervalle RP vs PR, identification des ondes F en dents de scie & aberration d'Ashman",
        liveMetricBadge = when (svtRpMode) { 0 -> "TRIN Typique"; 1 -> "TRVA / WPW"; 2 -> "TA / PJRT"; 3 -> "Flutter 2:1"; else -> "FA / Ashman" },
        isMetricAlert = svtRpMode == 3,
        accentColor = AccentBlue,
        expanded = isOpen("SVT_FLUTTER"),
        onToggle = { toggle("SVT_FLUTTER") }
    ) {
        MultiChoiceCriterionRow(
            "Aspect des Ondes P/F & Intervalle RP sur l'ECG",
            listOf(
                "Régulière : RP < 70 ms (P cachée / pseudo-r' V1)",
                "Régulière : 70 ms ≤ RP < PR (P rétrograde visible)",
                "Régulière : RP > PR (P précède le QRS)",
                "Ondes F en dents de scie (~300/min) sans ligne isoélectrique",
                "Irrégulièrement irrégulière + QRS large isolé tardif-précoce"
            ),
            svtRpMode
        ) { svtRpMode = it }

        ScoreSummaryBanner(
            scoreTitle = "Diagnostic Rythmologique & Conduite ESC 2019 (SVT) :",
            primaryClassification = when (svtRpMode) {
                0 -> "TACHYCARDIE PAR RÉENTRÉE INTRANODALE TYPIQUE (TRIN Slow-Fast / Bouveret) : Pseudo-r' en V1, pseudo-S en DII-DIII-aVF (absentes en rythme sinusal)."
                1 -> "TACHYCARDIE RÉCIPROQUE ORTHODROMIQUE SUR VOIE ACCESSOIRE (TRVA / WPW) ou TRIN atypique : Onde P' négative juste après QRS (RP ≥ 70–90 ms)."
                2 -> "TACHYCARDIE ATRIALE FOCALE (TA), PJRT (Coumel, voie accessoire lente décrémentielle) ou TRIN Fast-Slow (P' négative en DII-DIII-aVF loin après QRS)."
                3 -> "FLUTTER ATRIAL TYPIQUE (ANTI-HORAIRE) : Ondes F négatives 'en toit d'usine' en DII-DIII-aVF et positives en V1 à ~300/min → Conduction 2:1 fréquente à FC ~150 bpm !"
                else -> "FIBRILLATION ATRIALE + PHÉNOMÈNE D'ASHMAN : Cycle long suivi d'un cycle court entraînant un QRS aberrant (souvent morphologie BBD) sans pause compensatrice."
            },
            clinicalGuidance = when (svtRpMode) {
                0, 1 -> "1) Manœuvre de Valsalva Modifiée (REVERT : souffler 15 s puis jambes levées à 45°). 2) Adénosine / Striadyne (6 mg puis 12 mg IVD flash + rinçage NaCl) sous scope (CI : asthme sévère, BAV haut degré) ou Vérapamil/Diltiazem IV (JAMAIS si antécédent de FA pré-excitée !)."
                2 -> "L'Adénosine peut démasquer une activité atriale rapide sans stopper la TA ; contrôle de fréquence par Bêta-bloquant / Amiodarone et discuter ablation."
                3 -> "⚠️ PIÈGE CLASSIQUE : Une FC régulière à 150 bpm DOIT toujours faire chercher un Flutter 2:1 (onde F masquée dans T ou QRS). Ne JAMAIS donner Flécaïnide/Ic seul dans un flutter sans freinateur nodal (risque de Flutter 1:1 à 300/min avec collapsus !)."
                else -> "Phénomène d'Ashman = aberration fonctionnelle bénigne (période réfractaire du faisceau droit allongée après un RR long) : NE PAS traiter par antiarythmique comme des ESV !"
            },
            isHighRisk = svtRpMode == 3
        )
    }

    // =========================================================================================
    // 18. PÉRICARDITE AIGUË VS REPOLARISATION PRÉCOCE VS STEMI
    // =========================================================================================
    var perConcDiff by remember { mutableStateOf(true) }
    var perPrDepAvr by remember { mutableStateOf(true) }
    var perSpodick by remember { mutableStateOf(false) }
    var perRatioStT by remember { mutableStateOf(false) }
    var erFishHook by remember { mutableStateOf(false) }
    var stemiRecip by remember { mutableStateOf(false) }

    val periScore = listOf(perConcDiff, perPrDepAvr, perSpodick, perRatioStT).count { it }
    val pericVerdict = when {
        stemiRecip -> "ALERTE STEMI / OCA PROBABLE (Présence d'un sous-décalage ST en miroir ou ST convexe → CORONAROGRAPHIE !)"
        periScore >= 2 -> "PÉRICARDITE AIGUË TRÈS PROBABLE ($periScore signes évocateurs : PR↓, Spodick, ST/T V6 ≥ 0,25)"
        erFishHook && !perRatioStT -> "REPOLARISATION PRÉCOCE BÉNIGNE PROBABLE (Encoche en hameçon J en V4 + Ratio ST/T V6 < 0,25)"
        else -> "Tracé Intermédiaire — Comparer à un ECG antérieur, doser Troponine hs & réaliser ETT"
    }

    ToggleableClinicalListCard(
        badge = "ECG #18 • PÉRICARDITE VS REPOL. PRÉCOCE",
        title = "Différenciation ECG : Péricardite Aiguë vs Repolarisation Précoce vs STEMI",
        subtitle = "Sous-décalage PQ + aVR, Signe de Spodick, Ratio ST/T en V6 (≥ 0,25), Fish-Hook V4 et recherche stricte de miroir",
        liveMetricBadge = if (stemiRecip) "ALERTE MIROIR/STEMI" else if (periScore >= 2) "Péricardite ($periScore/4)" else if (erFishHook) "Repol. Précoce" else "À comparer",
        isMetricAlert = stemiRecip || periScore >= 2,
        accentColor = if (stemiRecip) AlertCrimson else AccentBlue,
        expanded = isOpen("PERICARDITIS_ER"),
        onToggle = { toggle("PERICARDITIS_ER") }
    ) {
        ScoreToggleRow("Sus-décalage ST CONCAVE diffus (V2–V6, DI, DII, aVF) ne respectant pas un territoire coronaire unique", "Péric./RP", perConcDiff) { perConcDiff = it }
        ScoreToggleRow("Sous-décalage du segment PQ (PR) diffus + Sus-décalage PR + Sous-décalage ST en aVR (signe le plus spécifique)", "Péricardite", perPrDepAvr) { perPrDepAvr = it }
        ScoreToggleRow("Signe de Spodick : Segment TP descendant obliquement entre la fin de T et l'onde P (meilleur en DII/V2–V6)", "Péricardite", perSpodick) { perSpodick = it }
        ScoreToggleRow("Ratio Amplitude ST / Amplitude Onde T en V6 ≥ 0,25 (ou V4/V5)", "Péric. ≥0,25 / RP <0,25", perRatioStT) { perRatioStT = it }
        ScoreToggleRow("Encoche ('Fish-hook' / slur) au point J en V4 avec ondes T amples asymétriques, sans PR↓", "Repol. Précoce", erFishHook) { erFishHook = it }
        ScoreToggleRow("⚠️ Sous-décalage ST EN MIROIR (hors aVR/V1), ST convexe vers le haut ou apparition d'ondes Q", "STEMI !", stemiRecip) { stemiRecip = it }

        ScoreSummaryBanner(
            scoreTitle = "Orientation Électrocardiographique :",
            primaryClassification = pericVerdict,
            clinicalGuidance = if (stemiRecip)
                "Un sous-décalage ST en miroir (ex: en DIII/aVF ou aVL) ÉLIMINE une péricardite et impose une stratégie STEMI immédiate !"
            else "Péricardite aiguë : vérifier absence de myocardite (Troponine hs normale ?) → AINS (Ibuprofène 600 mg ×3/j ou Aspirine 1g ×3/j) + Colchicine 0,5 mg (×1 à ×2/j selon poids ≥70 kg) pendant 3 mois + IPP.",
            isHighRisk = stemiRecip || periScore >= 2
        )
    }

    // =========================================================================================
    // 19. DYSFONCTIONNEMENTS DE PACEMAKER (CAPTURE, ÉCOUTE, SUR-ÉCOUTE & TRP)
    // =========================================================================================
    var pmMode by remember { mutableIntStateOf(0) }

    ToggleableClinicalListCard(
        badge = "ECG #19 • PACEMAKER & STIMULATION",
        title = "Dysfonctionnements de Pacemaker : Défaut de Capture, Sous/Sur-Écoute, TRP & Règle de l'Aimant",
        subtitle = "Reconnaissance ECG des anomalies de stimulation cardiaque et causes métaboliques / mécaniques d'urgence",
        liveMetricBadge = when (pmMode) { 0 -> "Défaut Capture"; 1 -> "Sous-Écoute"; 2 -> "Sur-Écoute"; 3 -> "TRP / PMT"; else -> "Fusion / Normal" },
        isMetricAlert = pmMode <= 3,
        accentColor = if (pmMode <= 2) AlertCrimson else DeepAccent,
        expanded = isOpen("PM_MALFUNCTION"),
        onToggle = { toggle("PM_MALFUNCTION") }
    ) {
        MultiChoiceCriterionRow(
            "Anomalie Observée autour des Spikes de Stimulation",
            listOf(
                "Spike SANS QRS qui suit (Défaut de Capture)",
                "Spike tombant trop tôt SUR QRS/T spontané (Sous-écoute)",
                "Pause longue sans spike malgré FC < seuil (Sur-écoute)",
                "Tachycardie régulière électro-entraînée à FC max (TRP)",
                "QRS hybride (Fusion / Pseudo-fusion)"
            ),
            pmMode
        ) { pmMode = it }

        ScoreSummaryBanner(
            scoreTitle = "Analyse Électrique & Prise en Charge Urgente :",
            primaryClassification = when (pmMode) {
                0 -> "DÉFAUT DE CAPTURE (Loss of Capture) : Le spike est délivré au bon moment mais n'entraîne pas de dépolarisation myocardique (aucun QRS après le spike)."
                1 -> "DÉFAUT D'ÉCOUTE / SOUS-DÉTECTION (Undersensing) : Le boîtier ne perçoit pas l'activité spontanée et stimule de façon asynchrone — RISQUE DE TV/FV SI SPIKE SUR L'ONDE T (phénomène R sur T)."
                2 -> "SUR-ÉCOUTE (Oversensing) : Le PM détecte à tort des myopotentiels, interférences électromagnétiques ou grandes ondes T (T-wave oversensing) ou une rupture d'isolant → Inhibition inappropriée avec PAUSES / ASYSTOLIE."
                3 -> "TACHYCARDIE PAR RÉENTRÉE ÉLECTRONIQUE (TRP / PMT) : Boucle entre une conduction rétrograde V→A (P rétrograde après ESV) détectée par la sonde atriale qui déclenche une stimulation ventriculaire à la fréquence maximale."
                else -> "FUSION / PSEUDO-FUSION : Activation simultanée du ventricule par le nœud sinusal et par le spike (morphologie QRS intermédiaire). Phénomène NORMAL en VVI/DDD ne signant PAS un dysfonctionnement."
            },
            clinicalGuidance = when (pmMode) {
                0 -> "CAUSES À ÉLIMINER EN URGENCE : (1) HYPERKALIÉMIE SÉVÈRE (augmente le seuil de stimulation → Gluconate de Ca + Insuline/G10%), (2) Ischémie/IDM à l'apex VD, (3) Flécaïnide/Acide valproïque, (4) Déplacement ou fracture de sonde (Rx Thorax), (5) Épuisement pile (ERI/EOL). Poser aimant vérifie le mode asynchrone, puis programmer sortie (V) maximale ou SEES."
                1 -> "Causes : déplacement de sonde, amplitude endocavitaire faible (IDM, hyperkaliémie, antiarythmiques), seuil de sensibilité trop élevé (chiffre mV trop grand). Nécessite reprogrammation (augmenter la sensibilité = baisser les mV) ; en urgence chez un patient instable : Isoprénaline / correction K+."
                2 -> "TEST DIAGNOSTIC & THÉRAPEUTIQUE IMMÉDIAT : L'application d'un AIMANT sur le boîtier passe le PM en mode ASYNCHRONE (VOO / DOO), supprime la sur-écoute et rétablit la stimulation si le patient est PM-dépendant !"
                3 -> "RÔLE DE L'AIMANT : L'application d'un aimant interrompt IMMÉDIATEMENT une TRP (passage temporaire en DOO sans écoute atriale) !"
                else -> "Aucune intervention urgente si capture normale ; rappeler que les critères de SGARBOSSA modifiés (Smith) s'appliquent également aux QRS électro-entraînés (BBG-like)."
            },
            isHighRisk = pmMode <= 3
        )
    }
}
