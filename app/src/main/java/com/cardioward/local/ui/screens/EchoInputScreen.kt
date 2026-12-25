package com.cardioward.local.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.entity.AcousticWindowQuality
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.ExamModality
import com.cardioward.local.data.local.entity.LocalAttachment
import com.cardioward.local.data.local.entity.LvefMethod
import com.cardioward.local.data.local.entity.MyocardialTerritory
import com.cardioward.local.data.local.entity.ValvularSeverity
import com.cardioward.local.data.local.entity.WallMotionScore
import com.cardioward.local.domain.calculator.ClinicalCalculators
import com.cardioward.local.ui.theme.CardioCard
import com.cardioward.local.ui.theme.CardioMetricBadge
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val echoDateInputFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

/**
 * Physiological clinical validation bounds to prevent bedside data-entry typos
 * (e.g., entering LVEF = 550% or LVEDD = 420 mm).
 */
private object EchoClinicalBounds {
    val LVEDD_MM = 25f..95f
    val LVESD_MM = 12f..85f
    val SEPTUM_WALL_MM = 4f..32f
    val LVEF_PERCENT = 5f..85f
    val E_E_PRIME = 2f..45f
    val LAVI_ML_M2 = 10f..120f
    val TAPSE_MM = 5f..40f
    val TR_VMAX_MS = 1.0f..6.0f
    val IVC_MM = 5f..40f
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EchoInputScreen(
    patientId: String,
    defaultOperator: String,
    onSaveReport: (EchoReportEntity) -> Unit,
    onCancel: () -> Unit,
    existingReport: EchoReportEntity? = null,
    attachments: List<LocalAttachment> = emptyList(),
    onAddPhotoAttachment: ((LocalAttachment) -> Unit)? = null,
    onDeletePhotoAttachment: ((String) -> Unit)? = null,
    onExtractFromPhotoWithGemini: ((java.io.File) -> Unit)? = null
) {
    val ex = existingReport
    fun Float?.txt(default: String) = this?.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() } ?: default

    var modality by remember { mutableStateOf(ex?.modality ?: ExamModality.TTE) }
    var acousticWindow by remember { mutableStateOf(ex?.acousticWindow ?: AcousticWindowQuality.GOOD) }
    var operatorName by remember { mutableStateOf(ex?.operatorName ?: defaultOperator) }
    var examDateText by remember {
        mutableStateOf(echoDateInputFmt.format(Date(ex?.examDateEpochMillis ?: System.currentTimeMillis())))
    }

    // Left Ventricle
    var lveddText by remember { mutableStateOf(ex?.lveddMm.txt("52")) }
    var lvesdText by remember { mutableStateOf(ex?.lvesdMm.txt("36")) }
    var ivsdText by remember { mutableStateOf(ex?.ivsdMm.txt("10")) }
    var lvpwdText by remember { mutableStateOf(ex?.lvpwdMm.txt("10")) }
    var lvefText by remember { mutableStateOf(ex?.lvefPercent.txt("50")) }
    var lvefMethod by remember { mutableStateOf(ex?.lvefMethod ?: LvefMethod.SIMPSONS_BIPLANE) }

    val territoryScores = remember {
        mutableStateMapOf(
            MyocardialTerritory.ANTERIOR to WallMotionScore.NORMOKINETIC,
            MyocardialTerritory.SEPTAL to WallMotionScore.NORMOKINETIC,
            MyocardialTerritory.APICAL to WallMotionScore.NORMOKINETIC,
            MyocardialTerritory.INFERIOR to WallMotionScore.NORMOKINETIC,
            MyocardialTerritory.LATERAL to WallMotionScore.NORMOKINETIC
        ).apply { ex?.regionalWallMotion?.let { putAll(it) } }
    }

    // Diastolic
    var eaRatioText by remember { mutableStateOf(ex?.let { it.eaRatio.txt("") } ?: "1.1") }
    var eePrimeAvgText by remember { mutableStateOf(ex?.let { it.eePrimeAverage.txt("") } ?: "11.5") }
    var laviText by remember { mutableStateOf(ex?.let { it.laviMlM2.txt("") } ?: "32") }

    // RV & Hemodynamics
    var tapseText by remember { mutableStateOf(ex?.let { it.tapseMm.txt("") } ?: "21") }
    var trVmaxText by remember { mutableStateOf(ex?.let { it.trVmaxMs.txt("") } ?: "2.6") }
    var ivcDiameterText by remember { mutableStateOf(ex?.let { it.ivcDiameterMm.txt("") } ?: "17") }
    var ivcCollapseGreater50 by remember { mutableStateOf(ex?.ivcCollapsibilityGreater50 ?: true) }

    // Valvular
    var aorticStenosis by remember { mutableStateOf(ex?.aorticStenosis ?: ValvularSeverity.NONE) }
    var mitralRegurgitation by remember { mutableStateOf(ex?.mitralRegurgitation ?: ValvularSeverity.NONE) }
    var tricuspidRegurgitation by remember { mutableStateOf(ex?.tricuspidRegurgitation ?: ValvularSeverity.NONE) }
    var meanAoGradText by remember { mutableStateOf(ex?.meanAorticGradientMmHg.txt("")) }
    var avaCm2Text by remember { mutableStateOf(ex?.aorticValveAreaCm2.txt("")) }

    // Pericardium, Extras & Custom Free-Input Findings
    var effusionMmText by remember { mutableStateOf(ex?.pericardialEffusionSizeMm.txt("0")) }
    var tamponadeSigns by remember { mutableStateOf(ex?.tamponadePhysiologyPresent ?: false) }
    var thrombusDetected by remember { mutableStateOf(ex?.intracardiacThrombusDetected ?: false) }
    var vegetationDetected by remember { mutableStateOf(ex?.vegetationDetected ?: false) }
    val customFindings = remember {
        mutableStateListOf<String>().apply { ex?.customFindings?.let { addAll(it) } }
    }
    var newCustomFindingText by remember { mutableStateOf("") }
    var conclusionText by remember { mutableStateOf(ex?.summaryConclusion ?: "") }

    // Real-time physiological range validation
    val lveddVal = lveddText.toFloatOrNull()
    val lvesdVal = lvesdText.toFloatOrNull()
    val ivsdVal = ivsdText.toFloatOrNull()
    val lvpwdVal = lvpwdText.toFloatOrNull()
    val lvefVal = lvefText.toFloatOrNull()
    val eePrimeVal = eePrimeAvgText.toFloatOrNull()
    val laviVal = laviText.toFloatOrNull()
    val tapseVal = tapseText.toFloatOrNull()
    val trVmaxVal = trVmaxText.toFloatOrNull()
    val ivcVal = ivcDiameterText.toFloatOrNull()

    val isLveddValid = lveddVal != null && lveddVal in EchoClinicalBounds.LVEDD_MM
    val isLvesdValid = lvesdVal != null && lvesdVal in EchoClinicalBounds.LVESD_MM &&
        (lveddVal == null || lvesdVal < lveddVal)
    val isIvsdValid = ivsdVal != null && ivsdVal in EchoClinicalBounds.SEPTUM_WALL_MM
    val isLvpwdValid = lvpwdVal != null && lvpwdVal in EchoClinicalBounds.SEPTUM_WALL_MM
    val isLvefValid = lvefVal != null && lvefVal in EchoClinicalBounds.LVEF_PERCENT
    val isTrVmaxValid = trVmaxVal == null || trVmaxVal in EchoClinicalBounds.TR_VMAX_MS

    val (autoRap, autoPasp) = ClinicalCalculators.calculateEchoPasp(
        trVmaxMs = trVmaxVal,
        ivcDiameterMm = ivcVal,
        ivcCollapsibilityGreater50 = ivcCollapseGreater50
    )

    val canSubmit = isLveddValid && isLvesdValid && isIvsdValid &&
        isLvpwdValid && isLvefValid && isTrVmaxValid && operatorName.isNotBlank()

    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Compte-Rendu d'Échocardiographie Structuré (ETT / ETO)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colorScheme.onBackground
        )
        Text(
            text = "Bornes physiologiques actives pour prévenir les erreurs de saisie au lit du malade.",
            style = MaterialTheme.typography.bodySmall,
            color = extendedColors.subtleText
        )

        if (onAddPhotoAttachment != null && onDeletePhotoAttachment != null) {
            MedicalPhotoSectionCard(
                title = "📸 Photos Directes — Échocardiographie (ETT / ETO)",
                subtitle = "Photographiez l'écran de l'échographe ou le compte-rendu papier",
                categoryPrefix = MedicalPhotoStorage.CATEGORY_ECHO_PHOTO,
                defaultLabelPrefix = "Photo Écho (ETT)",
                attachments = attachments,
                accentColor = colorScheme.secondary,
                onAddAttachment = onAddPhotoAttachment,
                onDeleteAttachment = onDeletePhotoAttachment,
                onAnalyzePhotoWithGemini = onExtractFromPhotoWithGemini
            )
        }

        // Section 1: Exam Metadata
        EchoSectionCard(title = "1. Modalité d'Examen & Fenêtre Acoustique") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamModality.entries.forEach { m ->
                        FilterChip(
                            selected = modality == m,
                            onClick = { modality = m },
                            label = { Text(m.label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AcousticWindowQuality.entries.forEach { w ->
                        FilterChip(
                            selected = acousticWindow == w,
                            onClick = { acousticWindow = w },
                            label = { Text("Échogénicité : ${w.label}") }
                        )
                    }
                }
                OutlinedTextField(
                    value = operatorName,
                    onValueChange = { operatorName = it },
                    label = { Text("Opérateur / Cardiologue Échographiste") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = examDateText,
                    onValueChange = { examDateText = it },
                    label = { Text("Date & Heure de l'Examen (AAAA-MM-JJ HH:mm)") },
                    placeholder = { Text("2026-10-21 14:30") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
        }

        // Section 2: Left Ventricle Dimensions & Validated LVEF
        EchoSectionCard(title = "2. Ventricule Gauche & Cinétique Segmentaire") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedNumericField(
                        value = lveddText,
                        onValueChange = { lveddText = it },
                        label = "DTDVG (25-95 mm)",
                        isError = !isLveddValid,
                        errorMessage = "Plage : 25–95 mm",
                        modifier = Modifier.weight(1f)
                    )
                    ValidatedNumericField(
                        value = lvesdText,
                        onValueChange = { lvesdText = it },
                        label = "DTSVG (< DTDVG mm)",
                        isError = !isLvesdValid,
                        errorMessage = "12–85 & < DTDVG",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedNumericField(
                        value = ivsdText,
                        onValueChange = { ivsdText = it },
                        label = "SIVd (4-32 mm)",
                        isError = !isIvsdValid,
                        errorMessage = "Plage : 4–32 mm",
                        modifier = Modifier.weight(1f)
                    )
                    ValidatedNumericField(
                        value = lvpwdText,
                        onValueChange = { lvpwdText = it },
                        label = "PPd (4-32 mm)",
                        isError = !isLvpwdValid,
                        errorMessage = "Plage : 4–32 mm",
                        modifier = Modifier.weight(1f)
                    )
                }
                ValidatedNumericField(
                    value = lvefText,
                    onValueChange = { lvefText = it },
                    label = "FEVG % (5-85%)",
                    isError = !isLvefValid,
                    errorMessage = "Hors limites physiologiques (5–85%)",
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LvefMethod.entries.forEach { method ->
                        FilterChip(
                            selected = lvefMethod == method,
                            onClick = { lvefMethod = method },
                            label = { Text(method.label) }
                        )
                    }
                }

                HorizontalDivider(color = extendedColors.cardBorder)
                Text(
                    "Cinétique Segmentaire par Territoire (17 Segments) :",
                    style = MaterialTheme.typography.labelLarge
                )
                MyocardialTerritory.entries.forEach { territory ->
                    Column {
                        Text(territory.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                WallMotionScore.NORMOKINETIC,
                                WallMotionScore.HYPOKINETIC,
                                WallMotionScore.AKINETIC,
                                WallMotionScore.DYSKINETIC,
                                WallMotionScore.ANEURYSMAL
                            ).forEach { score ->
                                FilterChip(
                                    selected = territoryScores[territory] == score,
                                    onClick = { territoryScores[territory] = score },
                                    label = { Text(score.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
        }

        // Section 3: Diastolic Function & RV Hemodynamics
        EchoSectionCard(title = "3. Fonction Diastolique, VD & PAPs Calculée") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedNumericField(
                        value = eaRatioText,
                        onValueChange = { eaRatioText = it },
                        label = "Rapport E/A",
                        isError = false,
                        errorMessage = "",
                        modifier = Modifier.weight(1f)
                    )
                    ValidatedNumericField(
                        value = eePrimeAvgText,
                        onValueChange = { eePrimeAvgText = it },
                        label = "E/e' moyen (2-45)",
                        isError = eePrimeVal != null && eePrimeVal !in EchoClinicalBounds.E_E_PRIME,
                        errorMessage = "2–45",
                        modifier = Modifier.weight(1f)
                    )
                    ValidatedNumericField(
                        value = laviText,
                        onValueChange = { laviText = it },
                        label = "VOGi (mL/m²)",
                        isError = laviVal != null && laviVal !in EchoClinicalBounds.LAVI_ML_M2,
                        errorMessage = "10–120",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ValidatedNumericField(
                        value = tapseText,
                        onValueChange = { tapseText = it },
                        label = "TAPSE (5-40 mm)",
                        isError = tapseVal != null && tapseVal !in EchoClinicalBounds.TAPSE_MM,
                        errorMessage = "5–40 mm",
                        modifier = Modifier.weight(1f)
                    )
                    ValidatedNumericField(
                        value = trVmaxText,
                        onValueChange = { trVmaxText = it },
                        label = "Vmax IT (1.0-6.0 m/s)",
                        isError = !isTrVmaxValid,
                        errorMessage = "1.0–6.0 m/s",
                        modifier = Modifier.weight(1f)
                    )
                    ValidatedNumericField(
                        value = ivcDiameterText,
                        onValueChange = { ivcDiameterText = it },
                        label = "VCI (mm)",
                        isError = ivcVal != null && ivcVal !in EchoClinicalBounds.IVC_MM,
                        errorMessage = "5–40 mm",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Collapsus Inspiratoire de la VCI > 50% :")
                    Switch(
                        checked = ivcCollapseGreater50,
                        onCheckedChange = { ivcCollapseGreater50 = it }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CardioMetricBadge(
                        label = "POD Estimée",
                        value = "${autoRap ?: "—"}",
                        unit = "mmHg",
                        tone = CardioStatusTone.INFO,
                        modifier = Modifier.weight(1f)
                    )
                    CardioMetricBadge(
                        label = "PAPs Estimée",
                        value = "${autoPasp ?: "—"}",
                        unit = "mmHg",
                        tone = when {
                            autoPasp == null -> CardioStatusTone.NEUTRAL
                            autoPasp >= 40f -> CardioStatusTone.CRITICAL
                            autoPasp >= 35f -> CardioStatusTone.WARNING
                            else -> CardioStatusTone.STABLE
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
        }

        // Section 4: Valvular Pathology, Pericardium & Custom Findings
        EchoSectionCard(title = "4. Valvulopathies, Péricarde & Constatations Libres") {

                Text("Sévérité du Rétrécissement Aortique (RAo) :", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ValvularSeverity.entries.forEach { sev ->
                        FilterChip(
                            selected = aorticStenosis == sev,
                            onClick = { aorticStenosis = sev },
                            label = { Text(sev.label) }
                        )
                    }
                }
                if (aorticStenosis != ValvularSeverity.NONE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = meanAoGradText,
                            onValueChange = { meanAoGradText = it },
                            label = { Text("Gradient Ao Moyen (mmHg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = avaCm2Text,
                            onValueChange = { avaCm2Text = it },
                            label = { Text("Surface Ao (SVAo cm²)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                Text("Sévérité de l'Insuffisance Mitrale (IM) :", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ValvularSeverity.entries.forEach { sev ->
                        FilterChip(
                            selected = mitralRegurgitation == sev,
                            onClick = { mitralRegurgitation = sev },
                            label = { Text(sev.label) }
                        )
                    }
                }

                Text("Sévérité de l'Insuffisance Tricuspide (IT) :", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ValvularSeverity.entries.forEach { sev ->
                        FilterChip(
                            selected = tricuspidRegurgitation == sev,
                            onClick = { tricuspidRegurgitation = sev },
                            label = { Text(sev.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = effusionMmText,
                    onValueChange = { effusionMmText = it },
                    label = { Text("Épanchement Péricardique (mm, 0 si absent)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = tamponadeSigns, onCheckedChange = { tamponadeSigns = it })
                    Text("Signes de Tamponnade")
                    Spacer(Modifier.weight(1f))
                    Checkbox(checked = thrombusDetected, onCheckedChange = { thrombusDetected = it })
                    Text("Thrombus VG/OG")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = vegetationDetected, onCheckedChange = { vegetationDetected = it })
                    Text("Végétation Endocarditique Détectée")
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                Text("Constatations Échographiques Additionnelles (Saisie Libre) :", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (customFindings.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        customFindings.forEach { finding ->
                            FilterChip(
                                selected = true,
                                onClick = { customFindings.remove(finding) },
                                label = { Text(finding, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Retirer", modifier = Modifier.size(14.dp)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorScheme.primaryContainer,
                                    selectedLabelColor = colorScheme.onPrimaryContainer,
                                    selectedTrailingIconColor = colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
                FreeInputAdderRow(
                    value = newCustomFindingText,
                    onValueChange = { newCustomFindingText = it },
                    label = "Ajouter une constatation écho personnalisée",
                    placeholder = "ex. Bicuspidie Ao, FOP avec shunt, Signe de McConnell, Prothèse Ao normale",
                    onAdd = {
                        val trimmed = newCustomFindingText.trim()
                        if (trimmed.isNotEmpty() && trimmed !in customFindings) {
                            customFindings.add(trimmed)
                            newCustomFindingText = ""
                        }
                    }
                )

                OutlinedTextField(
                    value = conclusionText,
                    onValueChange = { conclusionText = it },
                    label = { Text("Conclusion / Synthèse Échocardiographique") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
        }

        // Submit / Cancel Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Text("Annuler", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    if (newCustomFindingText.isNotBlank() && newCustomFindingText.trim() !in customFindings) {
                        customFindings.add(newCustomFindingText.trim())
                    }
                    val base = existingReport ?: EchoReportEntity(
                        patientId = patientId,
                        examDateEpochMillis = System.currentTimeMillis(),
                        operatorName = operatorName,
                        acousticWindow = acousticWindow,
                        lveddMm = 0f, lvesdMm = 0f, ivsdMm = 0f, lvpwdMm = 0f,
                        lvefPercent = 0f, lvefMethod = lvefMethod,
                        regionalWallMotion = emptyMap(),
                        eaRatio = null, eePrimeSeptal = null, eePrimeLateral = null,
                        eePrimeAverage = null, laviMlM2 = null, decelerationTimeMs = null,
                        rvBasalDiameterMm = null, tapseMm = null, rvSPrimeCmS = null,
                        rvFacPercent = null, trVmaxMs = null, ivcDiameterMm = null,
                        estimatedRapMmHg = null, estimatedPaspMmHg = null
                    )
                    val parsedExamEpoch = runCatching {
                        echoDateInputFmt.parse(examDateText.trim())?.time
                    }.getOrNull() ?: ex?.examDateEpochMillis ?: System.currentTimeMillis()
                    onSaveReport(
                        base.copy(
                            patientId = patientId,
                            examDateEpochMillis = parsedExamEpoch,
                            modality = modality,
                            operatorName = operatorName,
                            acousticWindow = acousticWindow,
                            lveddMm = lveddVal ?: 50f,
                            lvesdMm = lvesdVal ?: 35f,
                            ivsdMm = ivsdVal ?: 10f,
                            lvpwdMm = lvpwdVal ?: 10f,
                            lvefPercent = lvefVal ?: 55f,
                            lvefMethod = lvefMethod,
                            regionalWallMotion = territoryScores.toMap(),
                            eaRatio = eaRatioText.toFloatOrNull(),
                            eePrimeSeptal = base.eePrimeSeptal,
                            eePrimeLateral = base.eePrimeLateral,
                            eePrimeAverage = eePrimeVal,
                            laviMlM2 = laviVal,
                            decelerationTimeMs = base.decelerationTimeMs,
                            rvBasalDiameterMm = base.rvBasalDiameterMm,
                            tapseMm = tapseVal,
                            rvSPrimeCmS = base.rvSPrimeCmS,
                            rvFacPercent = base.rvFacPercent,
                            trVmaxMs = trVmaxVal,
                            ivcDiameterMm = ivcVal,
                            ivcCollapsibilityGreater50 = ivcCollapseGreater50,
                            estimatedRapMmHg = autoRap,
                            estimatedPaspMmHg = autoPasp,
                            aorticStenosis = aorticStenosis,
                            mitralRegurgitation = mitralRegurgitation,
                            tricuspidRegurgitation = tricuspidRegurgitation,
                            meanAorticGradientMmHg = meanAoGradText.toFloatOrNull(),
                            aorticValveAreaCm2 = avaCm2Text.toFloatOrNull(),
                            pericardialEffusionSizeMm = effusionMmText.toFloatOrNull() ?: 0f,
                            tamponadePhysiologyPresent = tamponadeSigns,
                            intracardiacThrombusDetected = thrombusDetected,
                            vegetationDetected = vegetationDetected,
                            customFindings = customFindings.toList(),
                            summaryConclusion = conclusionText
                        )
                    )
                },
                enabled = canSubmit,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Enregistrer l'ETT/ETO Validée", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun EchoSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val extendedColors = CardioTheme.colors
    CardioCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = extendedColors.cardBorder,
        shadowElevation = 1.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 18.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(color = extendedColors.cardBorder)
            content()
        }
    }
}

@Composable
private fun ValidatedNumericField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    errorMessage: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            isError = isError,
            shape = MaterialTheme.shapes.small,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        if (isError) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
