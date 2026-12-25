package com.cardioward.local.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PotassiumAlertState

/**
 * Clinical acuity level derived from existing patient status and real clinical data.
 */
enum class WardAcuity(val label: String, val sectionTitle: String, val sortOrder: Int) {
    INSTABLE("INSTABLE", "INSTABLES", 0),
    A_SURVEILLER("À SURVEILLER", "À SURVEILLER", 1),
    STABLE("STABLE", "STABLES", 2)
}

/**
 * Derives WardAcuity purely from existing PatientCompleteChart fields (no fake data, no schema change).
 */
fun derivePatientAcuity(chart: PatientCompleteChart): WardAcuity {
    val patient = chart.patient
    val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
    val latestNote = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
    val hasCriticalK = latestLab?.potassiumAlertState == PotassiumAlertState.SEVERE_HYPOKALEMIA ||
        latestLab?.potassiumAlertState == PotassiumAlertState.SEVERE_HYPERKALEMIA
    val hasMildK = latestLab?.potassiumAlertState == PotassiumAlertState.MILD_HYPOKALEMIA ||
        latestLab?.potassiumAlertState == PotassiumAlertState.MILD_HYPERKALEMIA
    val hasUrgentTodo = latestNote?.handoffTodos?.any { !it.isCompleted && it.isUrgent } == true

    return when {
        patient.status == PatientWardStatus.CRITICAL || hasCriticalK -> WardAcuity.INSTABLE
        patient.status == PatientWardStatus.PRE_CATH ||
            patient.status == PatientWardStatus.POST_INTERVENTION ||
            hasMildK ||
            hasUrgentTodo -> WardAcuity.A_SURVEILLER
        else -> WardAcuity.STABLE
    }
}

/**
 * Lab abnormality flag (never colour alone: always paired with French label).
 */
enum class LabFlag(val label: String) {
    CRITIQUE("CRITIQUE"),
    HAUT("HAUT"),
    BAS("BAS"),
    NORMAL("NORMAL")
}

/**
 * Navy (#0B2A4A) prototype header bar with title, subtitle, optional back/extra actions,
 * and white pill "Nuit" / "Jour" dark-mode toggle button matching Images 01-07.
 */
@Composable
fun PrototypeHeaderBar(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    extraActions: (@Composable () -> Unit)? = null
) {
    val themeController = CardioTheme.controller
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NavyHeader
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = Color(0xFFB6C8DC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (extraActions != null) {
                    extraActions()
                }
                Surface(
                    onClick = themeController.onToggleTheme,
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    modifier = Modifier.heightIn(min = 40.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (themeController.isDarkTheme) "Jour" else "Nuit",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = NavyHeader
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable offline badge ("Hors ligne — données locales").
 */
@Composable
fun OfflineBadge(
    modifier: Modifier = Modifier,
    text: String = "Hors ligne — données locales"
) {
    val extended = CardioTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = extended.infoContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, extended.info.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = extended.info,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = extended.info,
                maxLines = 1
            )
        }
    }
}

/**
 * High-contrast acuity or lab flag chip (never colour alone).
 */
@Composable
fun AcuityChip(
    label: String,
    tone: CardioStatusTone,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = tone.resolveColors()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun WardAcuity.toStatusTone(): CardioStatusTone = when (this) {
    WardAcuity.INSTABLE -> CardioStatusTone.CRITICAL
    WardAcuity.A_SURVEILLER -> CardioStatusTone.WARNING
    WardAcuity.STABLE -> CardioStatusTone.STABLE
}

fun LabFlag.toStatusTone(): CardioStatusTone = when (this) {
    LabFlag.CRITIQUE -> CardioStatusTone.CRITICAL
    LabFlag.HAUT, LabFlag.BAS -> CardioStatusTone.WARNING
    LabFlag.NORMAL -> CardioStatusTone.STABLE
}

/**
 * Reusable pill-shaped offline search bar matching Images 01 & 02.
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Rechercher nom, lit, diagnostic...",
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = cardioColors.subtleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Rechercher",
                tint = cardioColors.subtleText,
                modifier = Modifier.size(20.dp)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colorScheme.surface,
            unfocusedContainerColor = colorScheme.surface,
            focusedBorderColor = colorScheme.primary,
            unfocusedBorderColor = cardioColors.cardBorder,
            focusedTextColor = colorScheme.onSurface,
            unfocusedTextColor = colorScheme.onSurface
        )
    )
}

/**
 * Reusable uppercase acuity/category section header matching Images 01, 02, 07.
 */
@Composable
fun SectionHeader(
    title: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            ),
            color = color
        )
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Bed-first patient card matching Images 01, 02, 07:
 * Left acuity bar + "Lit/Chambre · Nom · Âge ans" + AcuityChip + short diagnosis
 * + 1 vital line + 1 pending task line + compact overflow menu preserving all actions.
 */
@Composable
fun PatientCard(
    chart: PatientCompleteChart,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    onTransferToAmbulatory: (() -> Unit)? = null,
    onToggleDischarge: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val patient = chart.patient
    val acuity = derivePatientAcuity(chart)
    val latestNote = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
    val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
    val nextTodo = latestNote?.handoffTodos
        ?.filter { !it.isCompleted }
        ?.sortedByDescending { it.isUrgent }
        ?.firstOrNull()

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors
    val stripeColor = when {
        patient.isDischarged -> colorScheme.outline
        acuity == WardAcuity.INSTABLE -> cardioColors.critical
        acuity == WardAcuity.A_SURVEILLER -> cardioColors.warning
        else -> cardioColors.stable
    }

    val bedLabel = buildString {
        val bed = patient.bedNumber.trim()
        val room = patient.roomNumber.trim()
        when {
            bed.isNotBlank() && bed.startsWith("Lit", ignoreCase = true) -> append(bed)
            bed.isNotBlank() -> append("Lit $bed")
            room.isNotBlank() -> append("Ch. $room")
            else -> append("Lit —")
        }
    }

    val shortDiagnosis = patient.allDiagnosisLabels
        .take(2)
        .joinToString(" — ")
        .ifBlank { "Diagnostic non renseigné" }

    val vitalLine = buildString {
        append("FC ${patient.admissionHeartRateBpm}")
        append(" · TA ${patient.admissionSystolicBpMmHg}/${patient.admissionDiastolicBpMmHg}")
        if (latestEcho != null) {
            append(" · FEVG ${latestEcho.lvefPercent.toInt()}%")
        } else {
            append(" · Killip ${patient.killipClass.grade}")
        }
    }

    var menuExpanded by remember { mutableStateOf(false) }
    val hasMenu = onEdit != null || onTransferToAmbulatory != null || onToggleDischarge != null || onDelete != null

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, cardioColors.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(stripeColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$bedLabel  ·  ${patient.nameOrInitials}  ·  ${patient.age} ans",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    AcuityChip(
                        label = if (patient.isDischarged) "SORTI" else acuity.label,
                        tone = if (patient.isDischarged) CardioStatusTone.NEUTRAL else acuity.toStatusTone()
                    )
                    if (hasMenu) {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Actions patient",
                                    tint = cardioColors.subtleText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                if (onEdit != null) {
                                    DropdownMenuItem(
                                        text = { Text("Modifier le patient") },
                                        onClick = { menuExpanded = false; onEdit() }
                                    )
                                }
                                if (onTransferToAmbulatory != null && !patient.isAmbulatoryOutpatient) {
                                    DropdownMenuItem(
                                        text = { Text("Transférer en ambulatoire") },
                                        onClick = { menuExpanded = false; onTransferToAmbulatory() }
                                    )
                                }
                                if (onToggleDischarge != null) {
                                    DropdownMenuItem(
                                        text = { Text(if (patient.isDischarged) "Réadmettre dans le service" else "Marquer sorti") },
                                        onClick = { menuExpanded = false; onToggleDischarge() }
                                    )
                                }
                                if (onDelete != null) {
                                    DropdownMenuItem(
                                        text = { Text("Supprimer le dossier", color = cardioColors.critical) },
                                        onClick = { menuExpanded = false; onDelete() }
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = shortDiagnosis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cardioColors.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = vitalLine,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (nextTodo != null) {
                    val todoSuffix = if (nextTodo.dueTimeFormatted.isNotBlank()) " — ${nextTodo.dueTimeFormatted}" else ""
                    Text(
                        text = "À faire : ${nextTodo.taskDescription}$todoSuffix",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = cardioColors.warning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (patient.status == PatientWardStatus.PLANNED_DISCHARGE) {
                    Text(
                        text = "À faire : Préparer sortie prévue",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = cardioColors.warning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Reusable vital metric row for the 2x2 vitals grid in Patient Detail Aperçu.
 */
@Composable
fun VitalRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = CardioTheme.colors.subtleText,
            modifier = Modifier.width(54.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Reusable lab row card matching Image 04:
 * Analyte name + date + reference + value+unit + flag chip (NORMAL/HAUT/BAS/CRITIQUE) + trend arrow.
 */
@Composable
fun LabRow(
    analyteName: String,
    valueWithUnit: String,
    dateText: String,
    referenceRange: String,
    flag: LabFlag,
    trendArrow: String = "",
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors
    val isCritical = flag == LabFlag.CRITIQUE

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(
            width = if (isCritical) 1.5.dp else 1.dp,
            color = if (isCritical) cardioColors.critical.copy(alpha = 0.55f) else cardioColors.cardBorder
        ),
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
                    text = analyteName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isCritical) cardioColors.critical else colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$dateText · Réf. $referenceRange",
                    style = MaterialTheme.typography.bodySmall,
                    color = cardioColors.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (trendArrow.isNotBlank()) "$valueWithUnit $trendArrow" else valueWithUnit,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = if (isCritical) cardioColors.critical else colorScheme.onSurface
                )
                AcuityChip(
                    label = flag.label,
                    tone = flag.toStatusTone()
                )
            }
        }
    }
}

/**
 * Single-analyte mini line chart with point markers matching Image 04.
 */
@Composable
fun MiniAnalyteChart(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val minV = values.minOrNull() ?: 0f
        val maxV = values.maxOrNull() ?: 1f
        val pad = ((maxV - minV) * 0.15f).coerceAtLeast(0.1f)
        val low = minV - pad
        val span = (maxV + pad - low).coerceAtLeast(0.01f)

        val path = Path()
        val pts = values.mapIndexed { index, v ->
            val x = (index.toFloat() / (values.size - 1).coerceAtLeast(1)) * w
            val y = h - ((v - low) / span) * h
            Offset(x, y)
        }
        pts.forEachIndexed { idx, pt ->
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        pts.forEach { pt ->
            drawCircle(color = lineColor, radius = 5.5.dp.toPx(), center = pt)
        }
    }
}

/**
 * Clean stylized ECG rhythm trace canvas matching Image 05.
 */
@Composable
fun EcgTraceCanvas(
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.65f
        val beats = 4
        val beatW = w / beats
        val path = Path()
        path.moveTo(0f, baseY)
        for (i in 0 until beats) {
            val sx = i * beatW
            // Flat before P
            path.lineTo(sx + beatW * 0.14f, baseY)
            // P wave
            path.lineTo(sx + beatW * 0.20f, baseY - h * 0.10f)
            path.lineTo(sx + beatW * 0.26f, baseY)
            // PR segment
            path.lineTo(sx + beatW * 0.34f, baseY)
            // Q dip
            path.lineTo(sx + beatW * 0.37f, baseY + h * 0.10f)
            // R spike
            path.lineTo(sx + beatW * 0.42f, baseY - h * 0.52f)
            // S dip
            path.lineTo(sx + beatW * 0.47f, baseY + h * 0.20f)
            // ST segment
            path.lineTo(sx + beatW * 0.54f, baseY)
            // T wave
            path.lineTo(sx + beatW * 0.64f, baseY - h * 0.18f)
            path.lineTo(sx + beatW * 0.74f, baseY)
            // Baseline
            path.lineTo(sx + beatW, baseY)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Reusable empty state matching prototype design.
 */
@Composable
fun EmptyState(
    title: String,
    description: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    CardioEmptyState(
        title = title,
        description = description,
        icon = icon,
        modifier = modifier,
        actionLabel = actionLabel,
        onAction = onAction
    )
}

/**
 * Reusable confirmation dialog with patient name and "Annuler" as default safe action.
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = true
) {
    val cardioColors = CardioTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = if (isDestructive) cardioColors.critical else MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = confirmLabel,
                    color = if (isDestructive) cardioColors.critical else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Annuler", fontWeight = FontWeight.Bold)
            }
        }
    )
}
