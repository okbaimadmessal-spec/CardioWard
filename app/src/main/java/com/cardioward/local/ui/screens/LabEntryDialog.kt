package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.LocalAttachment
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PotassiumAlertState
import com.cardioward.local.domain.calculator.ClinicalCalculators
import com.cardioward.local.ui.theme.CardioCard
import com.cardioward.local.ui.theme.CardioStatusPill
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private val labDateInputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val labTimeInputFmt = SimpleDateFormat("HH:mm", Locale.US)
private val labDateTimeParseFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabEntryDialog(
    patient: PatientEntity,
    existingLab: LabResultEntity? = null,
    onSaveLab: (LabResultEntity) -> Unit,
    onDismiss: () -> Unit,
    onAddPhotoAttachment: ((LocalAttachment) -> Unit)? = null,
    onDeletePhotoAttachment: ((String) -> Unit)? = null,
    onExtractFromPhotoWithGemini: ((java.io.File) -> Unit)? = null
) {
    fun Float?.s(): String = this?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: ""

    val initialEpoch = existingLab?.collectedAtEpochMillis ?: System.currentTimeMillis()
    var dateText by remember { mutableStateOf(labDateInputFmt.format(Date(initialEpoch))) }
    var timeText by remember { mutableStateOf(labTimeInputFmt.format(Date(initialEpoch))) }

    fun applyEpochOffset(offsetMillis: Long) {
        val target = System.currentTimeMillis() + offsetMillis
        dateText = labDateInputFmt.format(Date(target))
        timeText = labTimeInputFmt.format(Date(target))
    }

    // 1. Cardiac Biomarkers & Remodeling
    var troponinText by remember { mutableStateOf(existingLab?.hsTroponinNgL.s()) }
    var troponinH3Text by remember { mutableStateOf(existingLab?.troponinH3NgL.s()) }
    var ntProBnpText by remember { mutableStateOf(existingLab?.ntProBnpPgMl.s()) }
    var bnpText by remember { mutableStateOf(existingLab?.bnpPgMl.s()) }
    var ckMbText by remember { mutableStateOf(existingLab?.ckMbNgMl.s()) }
    var cpkTotalText by remember { mutableStateOf(existingLab?.cpkTotalUL.s()) }
    var myoglobinText by remember { mutableStateOf(existingLab?.myoglobinNgMl.s()) }
    var copeptinText by remember { mutableStateOf(existingLab?.copeptinPmolL.s()) }
    var sst2Text by remember { mutableStateOf(existingLab?.sst2NgMl.s()) }
    var galectin3Text by remember { mutableStateOf(existingLab?.galectin3NgMl.s()) }
    var homocysteineText by remember { mutableStateOf(existingLab?.homocysteineUmolL.s()) }
    var ldhText by remember { mutableStateOf(existingLab?.ldhUL.s()) }

    // 2. Renal, Extended Electrolytes & Urinary
    var creatinineText by remember { mutableStateOf(existingLab?.serumCreatinineMgDl.s()) }
    var cystatinCText by remember { mutableStateOf(existingLab?.cystatinCMgL.s()) }
    var bunText by remember { mutableStateOf(existingLab?.bunMgDl.s()) }
    var potassiumText by remember { mutableStateOf(existingLab?.potassiumMmolL.s()) }
    var sodiumText by remember { mutableStateOf(existingLab?.sodiumMmolL.s()) }
    var chlorideText by remember { mutableStateOf(existingLab?.chlorideMmolL.s()) }
    var bicarbVenousText by remember { mutableStateOf(existingLab?.bicarbonateVenousMmolL.s()) }
    var anionGapText by remember { mutableStateOf(existingLab?.anionGapMmolL.s()) }
    var osmolalityText by remember { mutableStateOf(existingLab?.plasmaOsmolalityMosmKg.s()) }
    var magnesiumText by remember { mutableStateOf(existingLab?.magnesiumMgDl.s()) }
    var calciumText by remember { mutableStateOf(existingLab?.calciumMgDl.s()) }
    var phosphorusText by remember { mutableStateOf(existingLab?.phosphorusMgDl.s()) }
    var uricAcidText by remember { mutableStateOf(existingLab?.uricAcidMgDl.s()) }
    var urineAcrText by remember { mutableStateOf(existingLab?.urineAcrMgG.s()) }
    var urineNaText by remember { mutableStateOf(existingLab?.urineSodiumMmolL.s()) }
    var urineKText by remember { mutableStateOf(existingLab?.urinePotassiumMmolL.s()) }
    var fenaText by remember { mutableStateOf(existingLab?.fractionalExcretionNaPercent.s()) }
    var proteinuria24hText by remember { mutableStateOf(existingLab?.proteinuria24hG.s()) }

    // 3. Coagulation, Thrombophilia & CBC
    var hemoglobinText by remember { mutableStateOf(existingLab?.hemoglobinGDl.s()) }
    var hematocritText by remember { mutableStateOf(existingLab?.hematocritPercent.s()) }
    var wbcText by remember { mutableStateOf(existingLab?.wbcKUl.s()) }
    var plateletsText by remember { mutableStateOf(existingLab?.plateletsKUl.s()) }
    var inrText by remember { mutableStateOf(existingLab?.inr.s()) }
    var ptText by remember { mutableStateOf(existingLab?.ptSeconds.s()) }
    var apttText by remember { mutableStateOf(existingLab?.apttSeconds.s()) }
    var antiXaText by remember { mutableStateOf(existingLab?.antiXaUiMl.s()) }
    var dDimerText by remember { mutableStateOf(existingLab?.dDimerNgMl.s()) }
    var fibrinogenText by remember { mutableStateOf(existingLab?.fibrinogenGL.s()) }
    var fibrinMonomersText by remember { mutableStateOf(existingLab?.fibrinMonomersMgL.s()) }
    var antithrombinText by remember { mutableStateOf(existingLab?.antithrombinPercent.s()) }
    var factorVText by remember { mutableStateOf(existingLab?.factorVPercent.s()) }

    // 4. Inflammation, Iron & Endocrine
    var crpText by remember { mutableStateOf(existingLab?.crpMgL.s()) }
    var esrText by remember { mutableStateOf(existingLab?.esrMmHr.s()) }
    var procalcitoninText by remember { mutableStateOf(existingLab?.procalcitoninNgMl.s()) }
    var ferritinText by remember { mutableStateOf(existingLab?.ferritinNgMl.s()) }
    var tsatText by remember { mutableStateOf(existingLab?.transferrinSatPercent.s()) }
    var serumIronText by remember { mutableStateOf(existingLab?.serumIronMcgDl.s()) }
    var tshText by remember { mutableStateOf(existingLab?.tshMiuL.s()) }
    var freeT4Text by remember { mutableStateOf(existingLab?.freeT4NgDl.s()) }
    var cortisolText by remember { mutableStateOf(existingLab?.cortisolUgDl.s()) }

    // 5. Metabolic, Extended Lipids, Hepatic & Nutrition
    var glucoseText by remember { mutableStateOf(existingLab?.fastingGlucoseMgDl.s()) }
    var hba1cText by remember { mutableStateOf(existingLab?.hba1cPercent.s()) }
    var totalCholText by remember { mutableStateOf(existingLab?.totalCholesterolMgDl.s()) }
    var ldlText by remember { mutableStateOf(existingLab?.ldlCholesterolMgDl.s()) }
    var hdlText by remember { mutableStateOf(existingLab?.hdlCholesterolMgDl.s()) }
    var nonHdlText by remember { mutableStateOf(existingLab?.nonHdlCholesterolMgDl.s()) }
    var trigText by remember { mutableStateOf(existingLab?.triglyceridesMgDl.s()) }
    var apoBText by remember { mutableStateOf(existingLab?.apoBGdL.s()) }
    var lpaText by remember { mutableStateOf(existingLab?.lpaMgDl.s()) }
    var astText by remember { mutableStateOf(existingLab?.astUL.s()) }
    var altText by remember { mutableStateOf(existingLab?.altUL.s()) }
    var ggtText by remember { mutableStateOf(existingLab?.ggtUL.s()) }
    var palText by remember { mutableStateOf(existingLab?.alkalinePhosphataseUL.s()) }
    var bilirubinText by remember { mutableStateOf(existingLab?.totalBilirubinMgDl.s()) }
    var directBilirubinText by remember { mutableStateOf(existingLab?.directBilirubinMgDl.s()) }
    var albuminText by remember { mutableStateOf(existingLab?.albuminGDl.s()) }
    var prealbuminText by remember { mutableStateOf(existingLab?.prealbuminGDl.s()) }

    // 6. Arterial / Venous Blood Gas (ABG/VBG) & Tissue Perfusion
    var lactateText by remember { mutableStateOf(existingLab?.lactateMmolL.s()) }
    var phText by remember { mutableStateOf(existingLab?.arterialPh.s()) }
    var pao2Text by remember { mutableStateOf(existingLab?.pao2MmHg.s()) }
    var paco2Text by remember { mutableStateOf(existingLab?.paco2MmHg.s()) }
    var hco3Text by remember { mutableStateOf(existingLab?.hco3MmolL.s()) }
    var baseExcessText by remember { mutableStateOf(existingLab?.baseExcessMmolL.s()) }
    var sao2Text by remember { mutableStateOf(existingLab?.sao2Percent.s()) }
    var svo2Text by remember { mutableStateOf(existingLab?.svo2Percent.s()) }
    var hbcoText by remember { mutableStateOf(existingLab?.carboxyhemoglobinPercent.s()) }
    var methbText by remember { mutableStateOf(existingLab?.methemoglobinPercent.s()) }

    // 7. Custom Free-Input Labs
    val customLabs = remember {
        mutableStateListOf<String>().apply { existingLab?.customLabs?.let { addAll(it) } }
    }
    var newCustomLabText by remember { mutableStateOf("") }

    // Live calculations
    val crVal = creatinineText.toFloatOrNull()
    val kVal = potassiumText.toFloatOrNull()
    val naVal = sodiumText.toFloatOrNull()
    val clVal = chlorideText.toFloatOrNull()
    val hco3Val = bicarbVenousText.toFloatOrNull() ?: hco3Text.toFloatOrNull()

    val liveEgfr = remember(crVal, patient) {
        crVal?.let { ClinicalCalculators.calculateCkdEpiEgfr(it, patient.age, patient.sex) }
    }

    val liveCockcroft = remember(crVal, patient) {
        crVal?.takeIf { it > 0.1f }?.let { cr ->
            val raw = ((140f - patient.age) * patient.weightKg) / (72f * cr)
            val adj = if (patient.sex == BiologicalSex.FEMALE) raw * 0.85f else raw
            (adj * 10f).roundToInt() / 10f
        }
    }

    val liveAnionGap = remember(naVal, clVal, hco3Val, anionGapText) {
        anionGapText.toFloatOrNull() ?: if (naVal != null && clVal != null && hco3Val != null) {
            ((naVal - (clVal + hco3Val)) * 10f).roundToInt() / 10f
        } else null
    }

    val liveKAlert = remember(kVal) {
        kVal?.let { k ->
            when {
                k < 3.0f -> PotassiumAlertState.SEVERE_HYPOKALEMIA
                k < 3.5f -> PotassiumAlertState.MILD_HYPOKALEMIA
                k <= 5.0f -> PotassiumAlertState.NORMOKALEMIA
                k < 6.0f -> PotassiumAlertState.MILD_HYPERKALEMIA
                else -> PotassiumAlertState.SEVERE_HYPERKALEMIA
            }
        }
    }

    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .padding(vertical = 16.dp),
            shape = MaterialTheme.shapes.large,
            color = colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (existingLab != null) "Modifier le Bilan Biologique Complet" else "Saisir un Bilan Biologique Complet (70+ Paramètres)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = "Patient : ${patient.nameOrInitials} (${patient.age} ans, ${patient.sex.label.first()}) • Lit : ${patient.bedNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.subtleText
                )

                if (onAddPhotoAttachment != null && onDeletePhotoAttachment != null) {
                    MedicalPhotoSectionCard(
                        title = "📸 Photo directe du Bilan / Gaz du Sang",
                        subtitle = "Photographiez la feuille de bilan ou utilisez Gemini pour extraire les valeurs",
                        categoryPrefix = MedicalPhotoStorage.CATEGORY_LAB_PHOTO,
                        defaultLabelPrefix = "Photo Bilan Bio",
                        attachments = patient.attachments,
                        accentColor = colorScheme.secondary,
                        onAddAttachment = onAddPhotoAttachment,
                        onDeleteAttachment = onDeletePhotoAttachment,
                        onAnalyzePhotoWithGemini = onExtractFromPhotoWithGemini
                    )
                }

                // Date & Time Selection Card
                CardioCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    borderColor = extendedColors.cardBorder,
                    shape = MaterialTheme.shapes.medium,
                    shadowElevation = 0.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Date & Heure du Prélèvement",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dateText,
                                onValueChange = { dateText = it },
                                label = { Text("Date (AAAA-MM-JJ)") },
                                placeholder = { Text("2026-10-30") },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = timeText,
                                onValueChange = { timeText = it },
                                label = { Text("Heure (HH:mm)") },
                                placeholder = { Text("14:30") },
                                shape = MaterialTheme.shapes.small,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                "Maintenant" to 0L,
                                "-3h (Cinétique)" to -3 * 3_600_000L,
                                "-6h" to -6 * 3_600_000L,
                                "-12h" to -12 * 3_600_000L,
                                "Hier (-1j)" to -86_400_000L,
                                "-2 Jours" to -2 * 86_400_000L
                            ).forEach { (label, offset) ->
                                FilterChip(
                                    selected = false,
                                    onClick = { applyEpochOffset(offset) },
                                    label = { Text(label, fontSize = 12.sp) }
                                )
                            }
                        }
                    }
                }

                // Live dynamic feedback banner
                CardioCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = extendedColors.infoContainer,
                    borderColor = extendedColors.info.copy(alpha = 0.28f),
                    shape = MaterialTheme.shapes.small,
                    shadowElevation = 0.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "DFGe CKD-EPI / Cockcroft :",
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.info.copy(alpha = 0.85f)
                            )
                            Text(
                                text = if (liveEgfr != null) "${liveEgfr} mL/min • CG ${liveCockcroft ?: "—"} mL/min" else "Saisir Créat",
                                fontWeight = FontWeight.ExtraBold,
                                color = extendedColors.info,
                                fontSize = 13.sp
                            )
                        }
                        liveKAlert?.let { alert ->
                            val kTone = when (alert) {
                                PotassiumAlertState.NORMOKALEMIA -> CardioStatusTone.STABLE
                                PotassiumAlertState.MILD_HYPOKALEMIA,
                                PotassiumAlertState.MILD_HYPERKALEMIA -> CardioStatusTone.WARNING
                                else -> CardioStatusTone.CRITICAL
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    "Statut Kaliémie (K+) :",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.info.copy(alpha = 0.85f)
                                )
                                CardioStatusPill(
                                    text = alert.label,
                                    tone = kTone,
                                    leadingDot = true
                                )
                            }
                        }
                    }
                }

                // 1. Cardiac Biomarkers
                LabSectionTitle("1. Biomarqueurs Cardiaques, Ischémie & Remodelage IC (12)")
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Troponine H0 (ng/L)", troponinText, { troponinText = it }, Modifier.weight(1f))
                    NumField("Troponine H+3 (ng/L)", troponinH3Text, { troponinH3Text = it }, Modifier.weight(1f))
                    NumField("NT-proBNP (pg/mL)", ntProBnpText, { ntProBnpText = it }, Modifier.weight(1f))
                    NumField("BNP (pg/mL)", bnpText, { bnpText = it }, Modifier.weight(1f))
                    NumField("CK-MB (ng/mL)", ckMbText, { ckMbText = it }, Modifier.weight(1f))
                    NumField("CPK Totale (U/L)", cpkTotalText, { cpkTotalText = it }, Modifier.weight(1f))
                    NumField("Myoglobine (ng/mL)", myoglobinText, { myoglobinText = it }, Modifier.weight(1f))
                    NumField("Copeptine (pmol/L)", copeptinText, { copeptinText = it }, Modifier.weight(1f))
                    NumField("sST2 (ng/mL)", sst2Text, { sst2Text = it }, Modifier.weight(1f))
                    NumField("Galectine-3 (ng/mL)", galectin3Text, { galectin3Text = it }, Modifier.weight(1f))
                    NumField("Homocystéine (µmol/L)", homocysteineText, { homocysteineText = it }, Modifier.weight(1f))
                    NumField("LDH (U/L)", ldhText, { ldhText = it }, Modifier.weight(1f))
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // 2. Renal, Electrolytes & Mineral
                LabSectionTitle("2. Fonction Rénale, Ionogramme Étendu & Ionogramme Urinaire (16)")
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Créatinine (mg/dL) *", creatinineText, { creatinineText = it }, Modifier.weight(1f))
                    NumField("Cystatine C (mg/L)", cystatinCText, { cystatinCText = it }, Modifier.weight(1f))
                    NumField("Urée / BUN (mg/dL)", bunText, { bunText = it }, Modifier.weight(1f))
                    NumField("K+ (mmol/L) *", potassiumText, { potassiumText = it }, Modifier.weight(1f))
                    NumField("Na+ (mmol/L)", sodiumText, { sodiumText = it }, Modifier.weight(1f))
                    NumField("Chlore Cl- (mmol/L)", chlorideText, { chlorideText = it }, Modifier.weight(1f))
                    NumField("Réserve Alcaline CO₂", bicarbVenousText, { bicarbVenousText = it }, Modifier.weight(1f))
                    NumField("Trou Anionique", anionGapText, { anionGapText = it }, Modifier.weight(1f))
                    NumField("Osmolalité (mOsm/kg)", osmolalityText, { osmolalityText = it }, Modifier.weight(1f))
                    NumField("Mg2+ (mg/dL)", magnesiumText, { magnesiumText = it }, Modifier.weight(1f))
                    NumField("Ca2+ (mg/dL)", calciumText, { calciumText = it }, Modifier.weight(1f))
                    NumField("Phosphore (mg/dL)", phosphorusText, { phosphorusText = it }, Modifier.weight(1f))
                    NumField("Acide Urique (mg/dL)", uricAcidText, { uricAcidText = it }, Modifier.weight(1f))
                    NumField("RAC Urinaire (mg/g)", urineAcrText, { urineAcrText = it }, Modifier.weight(1f))
                    NumField("Natriurèse (mmol/L)", urineNaText, { urineNaText = it }, Modifier.weight(1f))
                    NumField("Kaliurèse (mmol/L)", urineKText, { urineKText = it }, Modifier.weight(1f))
                    NumField("FENa (%)", fenaText, { fenaText = it }, Modifier.weight(1f))
                    NumField("Protéinurie 24h (g)", proteinuria24hText, { proteinuria24hText = it }, Modifier.weight(1f))
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // 3. Coagulation & Hematology
                LabSectionTitle("3. Hémostase, Thrombose, Anti-Xa & NFS (13)")
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Hémoglobine (g/dL)", hemoglobinText, { hemoglobinText = it }, Modifier.weight(1f))
                    NumField("Hématocrite (%)", hematocritText, { hematocritText = it }, Modifier.weight(1f))
                    NumField("Leucocytes (G/L)", wbcText, { wbcText = it }, Modifier.weight(1f))
                    NumField("Plaquettes (G/L)", plateletsText, { plateletsText = it }, Modifier.weight(1f))
                    NumField("INR", inrText, { inrText = it }, Modifier.weight(1f))
                    NumField("TP (sec)", ptText, { ptText = it }, Modifier.weight(1f))
                    NumField("TCA (sec)", apttText, { apttText = it }, Modifier.weight(1f))
                    NumField("Anti-Xa (UI/mL)", antiXaText, { antiXaText = it }, Modifier.weight(1f))
                    NumField("D-Dimères (ng/mL)", dDimerText, { dDimerText = it }, Modifier.weight(1f))
                    NumField("Fibrinogène (g/L)", fibrinogenText, { fibrinogenText = it }, Modifier.weight(1f))
                    NumField("Monomères Fibrine", fibrinMonomersText, { fibrinMonomersText = it }, Modifier.weight(1f))
                    NumField("Antithrombine (%)", antithrombinText, { antithrombinText = it }, Modifier.weight(1f))
                    NumField("Facteur V (%)", factorVText, { factorVText = it }, Modifier.weight(1f))
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // 4. Inflammation, Iron & Thyroid
                LabSectionTitle("4. Inflammation, Bilan Martial (IC), Thyroïde (FA) & Surrénale (9)")
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("CRP (mg/L)", crpText, { crpText = it }, Modifier.weight(1f))
                    NumField("VS (mm/h)", esrText, { esrText = it }, Modifier.weight(1f))
                    NumField("Procalcitonine (ng/mL)", procalcitoninText, { procalcitoninText = it }, Modifier.weight(1f))
                    NumField("Ferritine (ng/mL)", ferritinText, { ferritinText = it }, Modifier.weight(1f))
                    NumField("CST (%)", tsatText, { tsatText = it }, Modifier.weight(1f))
                    NumField("Fer Sérique (µg/dL)", serumIronText, { serumIronText = it }, Modifier.weight(1f))
                    NumField("TSH (mUI/L)", tshText, { tshText = it }, Modifier.weight(1f))
                    NumField("T4 Libre (ng/dL)", freeT4Text, { freeT4Text = it }, Modifier.weight(1f))
                    NumField("Cortisol (µg/dL)", cortisolText, { cortisolText = it }, Modifier.weight(1f))
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // 5. Metabolic, Lipids & Hepatic
                LabSectionTitle("5. Métabolique, Bilan Lipidique Avancé (Lp(a)/ApoB), Foie & Nutrition (16)")
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Glycémie (mg/dL)", glucoseText, { glucoseText = it }, Modifier.weight(1f))
                    NumField("HbA1c (%)", hba1cText, { hba1cText = it }, Modifier.weight(1f))
                    NumField("Chol. Total (mg/dL)", totalCholText, { totalCholText = it }, Modifier.weight(1f))
                    NumField("LDL-C (mg/dL)", ldlText, { ldlText = it }, Modifier.weight(1f))
                    NumField("HDL-C (mg/dL)", hdlText, { hdlText = it }, Modifier.weight(1f))
                    NumField("Non-HDL-C (mg/dL)", nonHdlText, { nonHdlText = it }, Modifier.weight(1f))
                    NumField("Triglycérides (mg/dL)", trigText, { trigText = it }, Modifier.weight(1f))
                    NumField("ApoB (g/L)", apoBText, { apoBText = it }, Modifier.weight(1f))
                    NumField("Lp(a) (mg/dL)", lpaText, { lpaText = it }, Modifier.weight(1f))
                    NumField("ASAT (U/L)", astText, { astText = it }, Modifier.weight(1f))
                    NumField("ALAT (U/L)", altText, { altText = it }, Modifier.weight(1f))
                    NumField("GGT (U/L)", ggtText, { ggtText = it }, Modifier.weight(1f))
                    NumField("PAL (U/L)", palText, { palText = it }, Modifier.weight(1f))
                    NumField("Bili. Totale (mg/dL)", bilirubinText, { bilirubinText = it }, Modifier.weight(1f))
                    NumField("Bili. Directe (mg/dL)", directBilirubinText, { directBilirubinText = it }, Modifier.weight(1f))
                    NumField("Albumine (g/dL)", albuminText, { albuminText = it }, Modifier.weight(1f))
                    NumField("Préalbumine (g/L)", prealbuminText, { prealbuminText = it }, Modifier.weight(1f))
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // 6. Arterial Blood Gas (ABG) & Lactate
                LabSectionTitle("6. Gaz du Sang (GDS), SvO₂ & Perfusion Tissulaire (10)")
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Lactates (mmol/L)", lactateText, { lactateText = it }, Modifier.weight(1f))
                    NumField("pH (Artériel)", phText, { phText = it }, Modifier.weight(1f))
                    NumField("PaO₂ (mmHg)", pao2Text, { pao2Text = it }, Modifier.weight(1f))
                    NumField("PaCO₂ (mmHg)", paco2Text, { paco2Text = it }, Modifier.weight(1f))
                    NumField("HCO₃⁻ (mmol/L)", hco3Text, { hco3Text = it }, Modifier.weight(1f))
                    NumField("Excès Base BE", baseExcessText, { baseExcessText = it }, Modifier.weight(1f))
                    NumField("SaO₂ (%)", sao2Text, { sao2Text = it }, Modifier.weight(1f))
                    NumField("SvO₂ / ScvO₂ (%)", svo2Text, { svo2Text = it }, Modifier.weight(1f))
                    NumField("HbCO (%)", hbcoText, { hbcoText = it }, Modifier.weight(1f))
                    NumField("MetHb (%)", methbText, { methbText = it }, Modifier.weight(1f))
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // 7. Custom Free-Input Lab Parameters
                LabSectionTitle("7. Autres Analyses / Dosages Personnalisés (Saisie Libre)")
                if (customLabs.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        customLabs.forEach { entry ->
                            FilterChip(
                                selected = true,
                                onClick = { customLabs.remove(entry) },
                                label = { Text(entry, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Retirer", modifier = Modifier.size(14.dp)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorScheme.secondaryContainer,
                                    selectedLabelColor = colorScheme.onSecondaryContainer,
                                    selectedTrailingIconColor = colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
                FreeInputAdderRow(
                    value = newCustomLabText,
                    onValueChange = { newCustomLabText = it },
                    label = "Ajouter une analyse personnalisée & résultat",
                    placeholder = "ex. Digoxinémie : 0.8 ng/mL, Aldostérone : 190 pg/mL, Rénine : 42 mUI/L",
                    onAdd = {
                        val trimmed = newCustomLabText.trim()
                        if (trimmed.isNotEmpty() && trimmed !in customLabs) {
                            customLabs.add(trimmed)
                            newCustomLabText = ""
                        }
                    }
                )

                Spacer(Modifier.height(6.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Annuler", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            if (newCustomLabText.isNotBlank() && newCustomLabText.trim() !in customLabs) {
                                customLabs.add(newCustomLabText.trim())
                            }
                            val parsedEpoch = runCatching {
                                labDateTimeParseFmt.parse("${dateText.trim()} ${timeText.trim()}")?.time
                            }.getOrNull() ?: initialEpoch

                            val hb = hemoglobinText.toFloatOrNull()
                            val hct = hematocritText.toFloatOrNull() ?: hb?.let { it * 3f }
                            val tc = totalCholText.toFloatOrNull()
                            val hdl = hdlText.toFloatOrNull()
                            val autoNonHdl = nonHdlText.toFloatOrNull() ?: if (tc != null && hdl != null) tc - hdl else null

                            val newLab = LabResultEntity(
                                labId = existingLab?.labId ?: UUID.randomUUID().toString(),
                                patientId = patient.patientId,
                                collectedAtEpochMillis = parsedEpoch,
                                hsTroponinNgL = troponinText.toFloatOrNull(),
                                troponinH3NgL = troponinH3Text.toFloatOrNull(),
                                ntProBnpPgMl = ntProBnpText.toFloatOrNull(),
                                bnpPgMl = bnpText.toFloatOrNull(),
                                ckMbNgMl = ckMbText.toFloatOrNull(),
                                cpkTotalUL = cpkTotalText.toFloatOrNull(),
                                myoglobinNgMl = myoglobinText.toFloatOrNull(),
                                copeptinPmolL = copeptinText.toFloatOrNull(),
                                sst2NgMl = sst2Text.toFloatOrNull(),
                                galectin3NgMl = galectin3Text.toFloatOrNull(),
                                homocysteineUmolL = homocysteineText.toFloatOrNull(),
                                ldhUL = ldhText.toFloatOrNull(),
                                serumCreatinineMgDl = crVal,
                                calculatedEgfrMlMin = liveEgfr,
                                cockcroftClearanceMlMin = liveCockcroft,
                                cystatinCMgL = cystatinCText.toFloatOrNull(),
                                bunMgDl = bunText.toFloatOrNull(),
                                potassiumMmolL = kVal,
                                sodiumMmolL = naVal,
                                chlorideMmolL = clVal,
                                bicarbonateVenousMmolL = bicarbVenousText.toFloatOrNull(),
                                anionGapMmolL = liveAnionGap,
                                plasmaOsmolalityMosmKg = osmolalityText.toFloatOrNull(),
                                magnesiumMgDl = magnesiumText.toFloatOrNull(),
                                calciumMgDl = calciumText.toFloatOrNull(),
                                phosphorusMgDl = phosphorusText.toFloatOrNull(),
                                uricAcidMgDl = uricAcidText.toFloatOrNull(),
                                urineAcrMgG = urineAcrText.toFloatOrNull(),
                                urineSodiumMmolL = urineNaText.toFloatOrNull(),
                                urinePotassiumMmolL = urineKText.toFloatOrNull(),
                                fractionalExcretionNaPercent = fenaText.toFloatOrNull(),
                                proteinuria24hG = proteinuria24hText.toFloatOrNull(),
                                inr = inrText.toFloatOrNull(),
                                ptSeconds = ptText.toFloatOrNull(),
                                apttSeconds = apttText.toFloatOrNull(),
                                antiXaUiMl = antiXaText.toFloatOrNull(),
                                plateletsKUl = plateletsText.toFloatOrNull(),
                                dDimerNgMl = dDimerText.toFloatOrNull(),
                                fibrinogenGL = fibrinogenText.toFloatOrNull(),
                                fibrinMonomersMgL = fibrinMonomersText.toFloatOrNull(),
                                antithrombinPercent = antithrombinText.toFloatOrNull(),
                                factorVPercent = factorVText.toFloatOrNull(),
                                fastingGlucoseMgDl = glucoseText.toFloatOrNull(),
                                hba1cPercent = hba1cText.toFloatOrNull(),
                                totalCholesterolMgDl = tc,
                                ldlCholesterolMgDl = ldlText.toFloatOrNull(),
                                hdlCholesterolMgDl = hdl,
                                nonHdlCholesterolMgDl = autoNonHdl,
                                triglyceridesMgDl = trigText.toFloatOrNull(),
                                apoBGdL = apoBText.toFloatOrNull(),
                                lpaMgDl = lpaText.toFloatOrNull(),
                                astUL = astText.toFloatOrNull(),
                                altUL = altText.toFloatOrNull(),
                                ggtUL = ggtText.toFloatOrNull(),
                                alkalinePhosphataseUL = palText.toFloatOrNull(),
                                totalBilirubinMgDl = bilirubinText.toFloatOrNull(),
                                directBilirubinMgDl = directBilirubinText.toFloatOrNull(),
                                albuminGDl = albuminText.toFloatOrNull(),
                                prealbuminGDl = prealbuminText.toFloatOrNull(),
                                hemoglobinGDl = hb,
                                hematocritPercent = hct,
                                wbcKUl = wbcText.toFloatOrNull(),
                                crpMgL = crpText.toFloatOrNull(),
                                esrMmHr = esrText.toFloatOrNull(),
                                procalcitoninNgMl = procalcitoninText.toFloatOrNull(),
                                ferritinNgMl = ferritinText.toFloatOrNull(),
                                transferrinSatPercent = tsatText.toFloatOrNull(),
                                serumIronMcgDl = serumIronText.toFloatOrNull(),
                                tshMiuL = tshText.toFloatOrNull(),
                                freeT4NgDl = freeT4Text.toFloatOrNull(),
                                cortisolUgDl = cortisolText.toFloatOrNull(),
                                arterialPh = phText.toFloatOrNull(),
                                pao2MmHg = pao2Text.toFloatOrNull(),
                                paco2MmHg = paco2Text.toFloatOrNull(),
                                hco3MmolL = hco3Text.toFloatOrNull(),
                                baseExcessMmolL = baseExcessText.toFloatOrNull(),
                                lactateMmolL = lactateText.toFloatOrNull(),
                                sao2Percent = sao2Text.toFloatOrNull(),
                                svo2Percent = svo2Text.toFloatOrNull(),
                                carboxyhemoglobinPercent = hbcoText.toFloatOrNull(),
                                methemoglobinPercent = methbText.toFloatOrNull(),
                                customLabs = customLabs.toList()
                            )
                            onSaveLab(newLab)
                            onDismiss()
                        },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Text("Enregistrer le Bilan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LabSectionTitle(title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 16.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun NumField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
        singleLine = true
    )
}
