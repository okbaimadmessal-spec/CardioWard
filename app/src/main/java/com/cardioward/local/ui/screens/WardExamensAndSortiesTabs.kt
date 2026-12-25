package com.cardioward.local.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.ui.theme.AcuityChip
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import com.cardioward.local.ui.theme.EmptyState
import com.cardioward.local.ui.theme.LabFlag
import com.cardioward.local.ui.theme.LabRow
import com.cardioward.local.ui.theme.SectionHeader
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val shortDateFmt = SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE)
private val dayOnlyFmt = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

data class CrossPatientLabAlert(
    val patientId: String,
    val patientLabel: String,
    val analyteName: String,
    val valueWithUnit: String,
    val dateText: String,
    val referenceRange: String,
    val flag: LabFlag,
    val trendArrow: String
)

fun computeCrossPatientLabAlerts(charts: List<PatientCompleteChart>): List<CrossPatientLabAlert> {
    val alerts = mutableListOf<CrossPatientLabAlert>()
    charts.filter { !it.patient.isDischarged }.forEach { chart ->
        val sortedLabs = chart.labResults.sortedBy { it.collectedAtEpochMillis }
        val latest = sortedLabs.lastOrNull() ?: return@forEach
        val prev = sortedLabs.dropLast(1).lastOrNull()
        val p = chart.patient
        val bed = p.bedNumber.ifBlank { p.roomNumber }
        val pLabel = "$bed · ${p.nameOrInitials}"
        val dateStr = shortDateFmt.format(Date(latest.collectedAtEpochMillis))

        fun trend(cur: Float?, old: Float?): String {
            if (cur == null || old == null) return ""
            val diff = cur - old
            return when {
                diff > 0.05f -> "↑"
                diff < -0.05f -> "↓"
                else -> "→"
            }
        }

        latest.potassiumMmolL?.let { k ->
            val flag = when {
                k >= 6.0f || k < 3.0f -> LabFlag.CRITIQUE
                k > 5.0f -> LabFlag.HAUT
                k < 3.5f -> LabFlag.BAS
                else -> LabFlag.NORMAL
            }
            if (flag != LabFlag.NORMAL) {
                alerts.add(
                    CrossPatientLabAlert(
                        patientId = p.patientId,
                        patientLabel = pLabel,
                        analyteName = "K+ — $pLabel",
                        valueWithUnit = String.format(Locale.FRANCE, "%.1f mmol/L", k),
                        dateText = dateStr,
                        referenceRange = "3,5–5,0",
                        flag = flag,
                        trendArrow = trend(k, prev?.potassiumMmolL)
                    )
                )
            }
        }
        latest.hsTroponinNgL?.let { t ->
            val flag = when {
                t >= 1000f -> LabFlag.CRITIQUE
                t > 14f -> LabFlag.HAUT
                else -> LabFlag.NORMAL
            }
            if (flag != LabFlag.NORMAL) {
                alerts.add(
                    CrossPatientLabAlert(
                        patientId = p.patientId,
                        patientLabel = pLabel,
                        analyteName = "Troponine hs — $pLabel",
                        valueWithUnit = "${t.toInt()} ng/L",
                        dateText = dateStr,
                        referenceRange = "< 14",
                        flag = flag,
                        trendArrow = trend(t, prev?.hsTroponinNgL)
                    )
                )
            }
        }
        latest.serumCreatinineMgDl?.let { cr ->
            val flag = when {
                cr >= 3.0f -> LabFlag.CRITIQUE
                cr > 1.2f -> LabFlag.HAUT
                else -> LabFlag.NORMAL
            }
            if (flag != LabFlag.NORMAL) {
                alerts.add(
                    CrossPatientLabAlert(
                        patientId = p.patientId,
                        patientLabel = pLabel,
                        analyteName = "Créatinine — $pLabel",
                        valueWithUnit = String.format(Locale.FRANCE, "%.2f mg/dL", cr),
                        dateText = dateStr,
                        referenceRange = "0,6–1,2",
                        flag = flag,
                        trendArrow = trend(cr, prev?.serumCreatinineMgDl)
                    )
                )
            }
        }
        latest.ntProBnpPgMl?.let { bnp ->
            val flag = when {
                bnp >= 5000f -> LabFlag.CRITIQUE
                bnp > 300f -> LabFlag.HAUT
                else -> LabFlag.NORMAL
            }
            if (flag != LabFlag.NORMAL) {
                alerts.add(
                    CrossPatientLabAlert(
                        patientId = p.patientId,
                        patientLabel = pLabel,
                        analyteName = "NT-proBNP — $pLabel",
                        valueWithUnit = "${bnp.toInt()} pg/mL",
                        dateText = dateStr,
                        referenceRange = "< 300",
                        flag = flag,
                        trendArrow = trend(bnp, prev?.ntProBnpPgMl)
                    )
                )
            }
        }
        latest.hemoglobinGDl?.let { hb ->
            val flag = when {
                hb < 8.0f -> LabFlag.CRITIQUE
                hb < 12.0f -> LabFlag.BAS
                else -> LabFlag.NORMAL
            }
            if (flag != LabFlag.NORMAL) {
                alerts.add(
                    CrossPatientLabAlert(
                        patientId = p.patientId,
                        patientLabel = pLabel,
                        analyteName = "Hémoglobine — $pLabel",
                        valueWithUnit = String.format(Locale.FRANCE, "%.1f g/dL", hb),
                        dateText = dateStr,
                        referenceRange = "12,0–16,5",
                        flag = flag,
                        trendArrow = trend(hb, prev?.hemoglobinGDl)
                    )
                )
            }
        }
    }
    return alerts.sortedBy {
        when (it.flag) {
            LabFlag.CRITIQUE -> 0
            LabFlag.HAUT, LabFlag.BAS -> 1
            LabFlag.NORMAL -> 2
        }
    }
}

fun countPendingExamItems(charts: List<PatientCompleteChart>): Int {
    val active = charts.filter { !it.patient.isDischarged }
    val labAlerts = computeCrossPatientLabAlerts(active).size
    val pendingTodos = active.sumOf { c ->
        c.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
            ?.handoffTodos?.count { !it.isCompleted } ?: 0
    }
    return labAlerts + pendingTodos
}

/**
 * Cross-patient Examens tab (Screen 4 in spec):
 * Pending/critical labs + Echo/ECG summaries to review, grouped, tap opens patient detail.
 */
@Composable
fun WardExamensTabContent(
    charts: List<PatientCompleteChart>,
    onOpenPatientExamens: (String) -> Unit,
    onOpenPatientEchoEcg: (String) -> Unit,
    onOpenScanner: () -> Unit
) {
    val activeCharts = remember(charts) { charts.filter { !it.patient.isDischarged } }
    val labAlerts = remember(activeCharts) { computeCrossPatientLabAlerts(activeCharts) }
    val echoReviews = remember(activeCharts) {
        activeCharts.mapNotNull { c ->
            val latestEcho = c.echoReports.maxByOrNull { it.examDateEpochMillis } ?: return@mapNotNull null
            c to latestEcho
        }.sortedBy { it.second.lvefPercent }
    }
    val pendingTasks = remember(activeCharts) {
        activeCharts.flatMap { c ->
            val latestNote = c.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
            latestNote?.handoffTodos
                ?.filter { !it.isCompleted }
                ?.map { todo -> c to todo }
                .orEmpty()
        }
    }

    val cardioColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme

    if (labAlerts.isEmpty() && echoReviews.isEmpty() && pendingTasks.isEmpty()) {
        EmptyState(
            title = "Aucun examen en attente",
            description = "Les bilans biologiques anormaux, échographies et examens à vérifier apparaîtront ici.",
            icon = Icons.Default.Science,
            actionLabel = "Scanner un document",
            onAction = onOpenScanner,
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (labAlerts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "BIOLOGIE CRITIQUE & ANORMALE (${labAlerts.size})",
                    color = cardioColors.critical
                )
            }
            items(labAlerts) { alert ->
                LabRow(
                    analyteName = alert.analyteName,
                    valueWithUnit = alert.valueWithUnit,
                    dateText = alert.dateText,
                    referenceRange = alert.referenceRange,
                    flag = alert.flag,
                    trendArrow = alert.trendArrow,
                    onClick = { onOpenPatientExamens(alert.patientId) }
                )
            }
        }

        if (echoReviews.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "ÉCHO-ECG À REVOIR (${echoReviews.size})",
                    color = cardioColors.info
                )
            }
            items(echoReviews, key = { it.first.patient.patientId }) { (chart, echo) ->
                val p = chart.patient
                val tone = when {
                    echo.lvefPercent < 40f -> CardioStatusTone.CRITICAL
                    echo.lvefPercent < 50f -> CardioStatusTone.WARNING
                    else -> CardioStatusTone.STABLE
                }
                Card(
                    onClick = { onOpenPatientEchoEcg(p.patientId) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    border = BorderStroke(1.dp, cardioColors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${p.bedNumber.ifBlank { p.roomNumber }} · ${p.nameOrInitials}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${echo.modality.label} · DTDVG ${echo.lveddMm.toInt()} mm" +
                                    (echo.estimatedPaspMmHg?.let { " · PAPS ${it.toInt()} mmHg" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = cardioColors.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        AcuityChip(
                            label = "FEVG ${echo.lvefPercent.toInt()} %",
                            tone = tone
                        )
                    }
                }
            }
        }

        if (pendingTasks.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "EXAMENS & CONSIGNES EN ATTENTE (${pendingTasks.size})",
                    color = cardioColors.warning
                )
            }
            items(pendingTasks, key = { "${it.first.patient.patientId}_${it.second.id}" }) { (chart, todo) ->
                val p = chart.patient
                Card(
                    onClick = { onOpenPatientExamens(p.patientId) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                    border = BorderStroke(1.dp, cardioColors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = todo.taskDescription,
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "${p.bedNumber.ifBlank { p.roomNumber }} · ${p.nameOrInitials}" +
                                    if (todo.dueTimeFormatted.isNotBlank()) " · ${todo.dueTimeFormatted}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = cardioColors.subtleText
                            )
                        }
                        if (todo.isUrgent) {
                            Spacer(Modifier.width(8.dp))
                            AcuityChip(label = "URGENT", tone = CardioStatusTone.CRITICAL)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Sorties tab (Screen 5 in spec / Image 06):
 * Prêts / Brouillons chips + Live print-style COMPTE RENDU DE SORTIE preview + Partager PDF / Imprimer.
 */
@Composable
fun WardSortiesTabContent(
    allInpatientCharts: List<PatientCompleteChart>,
    onExportPdf: (PatientCompleteChart) -> Unit,
    onOpenPatientDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val readyCharts = remember(allInpatientCharts) {
        allInpatientCharts.filter {
            it.patient.status == PatientWardStatus.PLANNED_DISCHARGE || it.patient.isDischarged
        }
    }
    val draftCharts = remember(allInpatientCharts) {
        allInpatientCharts.filter {
            !it.patient.isDischarged && it.patient.status != PatientWardStatus.PLANNED_DISCHARGE
        }
    }

    var showReady by remember { mutableStateOf(readyCharts.isNotEmpty()) }
    val currentList = if (showReady) readyCharts else draftCharts
    var selectedPatientId by remember(showReady, currentList) {
        mutableStateOf(currentList.firstOrNull()?.patient?.patientId)
    }
    val selectedChart = currentList.find { it.patient.patientId == selectedPatientId } ?: currentList.firstOrNull()
    var showChuReportForChart by remember { mutableStateOf<PatientCompleteChart?>(null) }

    showChuReportForChart?.let { chart ->
        ChuSbaReportGeneratorDialog(
            chart = chart,
            onSaveNoteToChart = {},
            onDismiss = { showChuReportForChart = null }
        )
    }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Prêts / Brouillons filter chips (matching Image 06)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showReady,
                onClick = { showReady = true },
                label = {
                    Text(
                        text = "Prêts (${readyCharts.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colorScheme.primary,
                    selectedLabelColor = colorScheme.onPrimary,
                    containerColor = colorScheme.surface,
                    labelColor = colorScheme.onSurface
                ),
                modifier = Modifier.heightIn(min = 44.dp)
            )
            FilterChip(
                selected = !showReady,
                onClick = { showReady = false },
                label = {
                    Text(
                        text = "Brouillons (${draftCharts.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colorScheme.primary,
                    selectedLabelColor = colorScheme.onPrimary,
                    containerColor = colorScheme.surface,
                    labelColor = colorScheme.onSurface
                ),
                modifier = Modifier.heightIn(min = 44.dp)
            )
        }

        if (currentList.isEmpty()) {
            EmptyState(
                title = if (showReady) "Aucune sortie prête" else "Aucun brouillon en cours",
                description = if (showReady) {
                    "Les patients en statut « Sortie prévue » ou archivés apparaîtront ici."
                } else {
                    "Les patients hospitalisés en cours de séjour apparaîtront ici."
                },
                icon = Icons.Default.Description
            )
            return
        }

        // Patient selector strip when multiple charts exist
        if (currentList.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                currentList.forEach { chart ->
                    val p = chart.patient
                    FilterChip(
                        selected = selectedChart?.patient?.patientId == p.patientId,
                        onClick = { selectedPatientId = p.patientId },
                        label = {
                            Text(
                                text = "${p.bedNumber.ifBlank { p.roomNumber }} · ${p.nameOrInitials}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        shape = RoundedCornerShape(50)
                    )
                }
            }
        }

        selectedChart?.let { chart ->
            val p = chart.patient
            val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
            val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
            val latestNote = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
            val activeMeds = latestNote?.activeMedications?.filter { it.isActive }.orEmpty()

            // Live print-style COMPTE RENDU DE SORTIE card (Image 06)
            Card(
                onClick = { onOpenPatientDetail(p.patientId) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = BorderStroke(1.dp, cardioColors.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "COMPTE RENDU DE SORTIE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp
                        ),
                        color = colorScheme.onSurface
                    )
                    HorizontalDivider(thickness = 2.dp, color = colorScheme.primary)

                    DischargeFieldBlock(
                        label = "Patient",
                        value = "${p.nameOrInitials} · ${p.age} ans · ${p.bedNumber.ifBlank { p.roomNumber }}"
                    )
                    DischargeFieldBlock(
                        label = "Séjour",
                        value = "${dayOnlyFmt.format(Date(p.admissionEpochMillis))} → " +
                            (p.expectedDischargeEpochMillis?.let { dayOnlyFmt.format(Date(it)) } ?: dayOnlyFmt.format(Date()))
                    )
                    DischargeFieldBlock(
                        label = "Diagnostic",
                        value = p.allDiagnosisLabels.joinToString(", ").ifBlank { "Non renseigné" }
                    )
                    DischargeFieldBlock(
                        label = "Écho",
                        value = latestEcho?.let {
                            buildString {
                                append("FEVG ${it.lvefPercent.toInt()} %, DTDVG ${it.lveddMm.toInt()} mm")
                                it.estimatedPaspMmHg?.let { pasp -> append(", PAPS ${pasp.toInt()} mmHg") }
                                if (it.summaryConclusion.isNotBlank()) append(" — ${it.summaryConclusion}")
                            }
                        } ?: "Aucune ETT enregistrée"
                    )
                    DischargeFieldBlock(
                        label = "ECG",
                        value = buildString {
                            append("FC ${p.admissionHeartRateBpm} /min")
                            if (p.stSegmentDeviationOnEcg) append(", déviation ST à l'admission")
                        }
                    )
                    DischargeFieldBlock(
                        label = "Biologie sortie",
                        value = latestLab?.let { formatDischargeLabsLine(it) } ?: "Aucun bilan enregistré"
                    )
                    DischargeFieldBlock(
                        label = "Traitement",
                        value = if (activeMeds.isEmpty()) {
                            "Aucun traitement actif saisi"
                        } else {
                            activeMeds.joinToString(" · ") { "${it.drugName} (${it.doseAndRoute})" }
                        }
                    )
                    DischargeFieldBlock(
                        label = "Suivi",
                        value = latestNote?.plan?.ifBlank { null } ?: "Consultation cardiologie de contrôle"
                    )
                }
            }

            // Partager PDF & Imprimer buttons (Image 06)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onExportPdf(chart)
                        val pdfFile = File(File(context.filesDir, "exports"), "Discharge_${p.patientId}.pdf")
                        if (pdfFile.exists()) {
                            runCatching {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    pdfFile
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, "Compte-rendu de sortie — ${p.nameOrInitials}")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Partager le compte-rendu PDF"))
                            }
                        } else {
                            Toast.makeText(context, "PDF généré localement — appuyez à nouveau pour partager", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Partager PDF", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                OutlinedButton(
                    onClick = { showChuReportForChart = chart },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.5.dp, colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.primary)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Imprimer", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DischargeFieldBlock(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = CardioTheme.colors.subtleText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatDischargeLabsLine(lab: LabResultEntity): String {
    val parts = mutableListOf<String>()
    lab.potassiumMmolL?.let { parts.add("K+ ${String.format(Locale.FRANCE, "%.1f", it)} mmol/L") }
    lab.serumCreatinineMgDl?.let { parts.add("Créat ${String.format(Locale.FRANCE, "%.2f", it)} mg/dL") }
    lab.hsTroponinNgL?.let { parts.add("Tropo ${it.toInt()} ng/L") }
    lab.crpMgL?.let { parts.add("CRP ${it.toInt()} mg/L") }
    lab.hemoglobinGDl?.let { parts.add("Hb ${String.format(Locale.FRANCE, "%.1f", it)} g/dL") }
    return parts.joinToString(", ").ifBlank { "Valeurs enregistrées dans le dossier" }
}
