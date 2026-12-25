package com.cardioward.local.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.ui.theme.CardioCard
import com.cardioward.local.ui.theme.CardioEmptyState
import com.cardioward.local.ui.theme.CardioSectionHeader
import com.cardioward.local.ui.theme.CardioStatusPill
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import kotlinx.serialization.Serializable
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@Serializable
data class GeneralRoundNoteItem(
    val id: String = UUID.randomUUID().toString(),
    val dateStr: String,          // Format JJ/MM/AAAA
    val timeStr: String,          // Format HH:mm
    val roundType: String,        // Visite Générale Matinale, Contre-Visite, Staff Cardiologie, Garde
    val physician: String,        // Dr. / Pr.
    val patientLabel: String,     // "Salle Cardiologie (Général)" ou "Lit X • Nom"
    val summary: String,          // Observation générale de la visite
    val decisions: String,        // Consignes / Conduite à tenir
    val createdAtEpoch: Long = System.currentTimeMillis()
)

object GeneralRoundNotesStorage {
    private const val FILE_NAME = "general_round_notes_v1.json"

    fun todayDateStr(): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())

    fun nowTimeStr(): String =
        SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date())

    fun loadNotes(context: Context): List<GeneralRoundNoteItem> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) {
            val defaults = defaultSeedNotes()
            saveNotes(context, defaults)
            return defaults
        }
        return runCatching {
            val arr = JSONArray(file.readText(Charsets.UTF_8))
            val list = mutableListOf<GeneralRoundNoteItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    GeneralRoundNoteItem(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        dateStr = obj.optString("dateStr", todayDateStr()),
                        timeStr = obj.optString("timeStr", "08:30"),
                        roundType = obj.optString("roundType", "Visite Générale Matinale"),
                        physician = obj.optString("physician", "Dr. Messal"),
                        patientLabel = obj.optString("patientLabel", "Salle Cardiologie (Général)"),
                        summary = obj.optString("summary", ""),
                        decisions = obj.optString("decisions", ""),
                        createdAtEpoch = obj.optLong("createdAtEpoch", System.currentTimeMillis())
                    )
                )
            }
            list.sortedByDescending { it.createdAtEpoch }
        }.getOrElse { emptyList() }
    }

    fun saveNotes(context: Context, notes: List<GeneralRoundNoteItem>) {
        runCatching {
            val arr = JSONArray()
            notes.forEach { n ->
                val obj = JSONObject().apply {
                    put("id", n.id)
                    put("dateStr", n.dateStr)
                    put("timeStr", n.timeStr)
                    put("roundType", n.roundType)
                    put("physician", n.physician)
                    put("patientLabel", n.patientLabel)
                    put("summary", n.summary)
                    put("decisions", n.decisions)
                    put("createdAtEpoch", n.createdAtEpoch)
                }
                arr.put(obj)
            }
            File(context.filesDir, FILE_NAME).writeText(arr.toString(2), Charsets.UTF_8)
        }
    }

    private fun defaultSeedNotes(): List<GeneralRoundNoteItem> {
        val today = todayDateStr()
        return listOf(
            GeneralRoundNoteItem(
                dateStr = today,
                timeStr = "08:30",
                roundType = "Visite Générale Matinale",
                physician = "Dr. Messal • Staff Cardiologie",
                patientLabel = "Salle Cardiologie (Général)",
                summary = "Tour de salle matinal Cardiologie : vérification de la stabilité hémodynamique, des bilans biologiques (Troponine, NT-proBNP, Kaliémie, DFG) et réévaluation des tracés ECG 12 dérivations.",
                decisions = "• Ajustement diurétique selon bilan entrées/sorties\n• Contrôle ionogramme + créatinine à 14h\n• Préparation des dossiers pour le staff coronarographie"
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GeneralRoundNotesScreen(
    charts: List<PatientCompleteChart>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val notesList = remember {
        mutableStateListOf<GeneralRoundNoteItem>().apply {
            addAll(GeneralRoundNotesStorage.loadNotes(context))
        }
    }

    var selectedDateFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var includePatientSoapNotes by remember { mutableStateOf(true) }
    var editingNote by remember { mutableStateOf<GeneralRoundNoteItem?>(null) }
    var isEditorOpen by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    fun persistChanges() {
        GeneralRoundNotesStorage.saveNotes(context, notesList.toList())
    }

    // Collect patient SOAP notes converted into dated items if toggled
    val patientDatedNotes: List<GeneralRoundNoteItem> = remember(charts, includePatientSoapNotes) {
        if (!includePatientSoapNotes) emptyList()
        else {
            val fmtDate = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            val fmtTime = SimpleDateFormat("HH:mm", Locale.FRANCE)
            charts.flatMap { c ->
                c.clinicalNotes.map { pn ->
                    val d = Date(pn.timestampEpochMillis)
                    GeneralRoundNoteItem(
                        id = "soap_${pn.noteId}",
                        dateStr = fmtDate.format(d),
                        timeStr = fmtTime.format(d),
                        roundType = "Note Patient (SOAP)",
                        physician = pn.authorPhysician.ifBlank { c.patient.attendingPhysician },
                        patientLabel = "${c.patient.roomNumber} • ${c.patient.nameOrInitials}",
                        summary = listOfNotNull(
                            pn.subjective.takeIf { it.isNotBlank() }?.let { "S: $it" },
                            pn.objective.takeIf { it.isNotBlank() }?.let { "O: $it" },
                            pn.assessment.takeIf { it.isNotBlank() }?.let { "A: $it" }
                        ).joinToString("\n"),
                        decisions = pn.plan,
                        createdAtEpoch = pn.timestampEpochMillis
                    )
                }
            }
        }
    }

    val combinedNotes = (notesList + patientDatedNotes).sortedByDescending { it.createdAtEpoch }

    val availableDates = remember(combinedNotes) {
        combinedNotes.map { it.dateStr }.distinct()
    }

    val filteredNotes = combinedNotes.filter { note ->
        val matchesDate = selectedDateFilter == "ALL" || note.dateStr == selectedDateFilter
        val q = searchQuery.trim().lowercase()
        val matchesSearch = q.isEmpty() ||
            note.summary.lowercase().contains(q) ||
            note.decisions.lowercase().contains(q) ||
            note.patientLabel.lowercase().contains(q) ||
            note.physician.lowercase().contains(q) ||
            note.roundType.lowercase().contains(q) ||
            note.dateStr.lowercase().contains(q)
        matchesDate && matchesSearch
    }

    val groupedByDate = filteredNotes.groupBy { it.dateStr }

    if (isEditorOpen) {
        RoundNoteEditorDialog(
            initialNote = editingNote,
            charts = charts,
            onDismiss = {
                isEditorOpen = false
                editingNote = null
            },
            onSave = { saved ->
                val idx = notesList.indexOfFirst { it.id == saved.id }
                if (idx >= 0) {
                    notesList[idx] = saved
                } else {
                    notesList.add(0, saved)
                }
                persistChanges()
                isEditorOpen = false
                editingNote = null
            }
        )
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retour",
                                tint = colorScheme.onSurface
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "Visite Générale & Notes Datées",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tour de salle, staff & consignes par date",
                                style = MaterialTheme.typography.labelSmall,
                                color = cardioColors.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        Button(
                            onClick = {
                                editingNote = null
                                isEditorOpen = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .height(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nouvelle Note", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.surface,
                        titleContentColor = colorScheme.onSurface
                    )
                )
                HorizontalDivider(color = cardioColors.cardBorder)
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingNote = null
                    isEditorOpen = true
                },
                icon = { Icon(Icons.Default.EventNote, contentDescription = null) },
                text = { Text("+ Note de Visite", fontWeight = FontWeight.ExtraBold) },
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary,
                shape = MaterialTheme.shapes.medium
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
                .padding(horizontal = 12.dp)
        ) {
            // Search + Calendar Date Picker Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Rechercher date, patient, médecin, consigne…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cardioColors.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = colorScheme.primary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colorScheme.surface,
                        unfocusedContainerColor = colorScheme.surface,
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = cardioColors.cardBorder,
                        focusedTextColor = colorScheme.onSurface,
                        unfocusedTextColor = colorScheme.onSurface
                    )
                )

                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val picked = "%02d/%02d/%04d".format(d, m + 1, y)
                                selectedDateFilter = picked
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, cardioColors.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surface,
                        contentColor = colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "Calendrier",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Calendrier",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            // Date Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedDateFilter == "ALL",
                    onClick = { selectedDateFilter = "ALL" },
                    label = {
                        Text(
                            "Toutes les dates (${combinedNotes.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.primary,
                        selectedLabelColor = colorScheme.onPrimary
                    )
                )

                val today = GeneralRoundNotesStorage.todayDateStr()
                FilterChip(
                    selected = selectedDateFilter == today,
                    onClick = { selectedDateFilter = today },
                    label = {
                        Text(
                            "Aujourd'hui ($today)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.primaryContainer,
                        selectedLabelColor = colorScheme.onPrimaryContainer
                    )
                )

                availableDates.filter { it != today }.forEach { dateStr ->
                    FilterChip(
                        selected = selectedDateFilter == dateStr,
                        onClick = { selectedDateFilter = dateStr },
                        label = {
                            Text(
                                "📅 $dateStr",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorScheme.primaryContainer,
                            selectedLabelColor = colorScheme.onPrimaryContainer
                        )
                    )
                }

                FilterChip(
                    selected = includePatientSoapNotes,
                    onClick = { includePatientSoapNotes = !includePatientSoapNotes },
                    label = { Text("Inclure Notes Patients", fontSize = 11.5.sp, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.secondary,
                        selectedLabelColor = colorScheme.onSecondary
                    )
                )
            }

            // Scrollable Dated Notes List
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (groupedByDate.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CardioEmptyState(
                            title = "Aucune note de visite pour cette date.",
                            description = "Ajoutez une note de visite générale, un compte-rendu de staff ou activez les notes SOAP patients.",
                            icon = Icons.Default.EventNote,
                            actionLabel = "Ajouter une Note de Visite Générale",
                            onAction = {
                                editingNote = null
                                isEditorOpen = true
                            }
                        )
                    }
                } else {
                    groupedByDate.forEach { (dateKey, dayNotes) ->
                        // Date Section Header
                        CardioSectionHeader(
                            title = "DATE : $dateKey",
                            icon = Icons.Default.CalendarMonth,
                            badgeText = "${dayNotes.size} note(s)",
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        dayNotes.forEach { item ->
                            val isPatientSoap = item.id.startsWith("soap_")
                            CardioCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                borderColor = if (isPatientSoap) cardioColors.info.copy(alpha = 0.45f) else cardioColors.cardBorder,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            CardioStatusPill(
                                                text = item.roundType,
                                                tone = if (isPatientSoap) CardioStatusTone.INFO else CardioStatusTone.PRIMARY,
                                                leadingDot = false
                                            )
                                            CardioStatusPill(
                                                text = "🕒 ${item.timeStr}",
                                                tone = CardioStatusTone.NEUTRAL,
                                                leadingDot = false
                                            )
                                        }

                                        if (!isPatientSoap) {
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        editingNote = item
                                                        isEditorOpen = true
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Edit,
                                                        contentDescription = "Modifier",
                                                        tint = colorScheme.primary,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        notesList.removeAll { it.id == item.id }
                                                        persistChanges()
                                                    },
                                                    modifier = Modifier.size(30.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = "Supprimer",
                                                        tint = cardioColors.critical,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = item.patientLabel,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = item.physician,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = cardioColors.subtleText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (item.summary.isNotBlank()) {
                                        Text(
                                            text = item.summary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (item.decisions.isNotBlank()) {
                                        Surface(
                                            color = cardioColors.stableContainer,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, cardioColors.stable.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = cardioColors.stable,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(Modifier.width(5.dp))
                                                    Text(
                                                        text = "Décisions & Consignes de Visite :",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = cardioColors.stable
                                                    )
                                                }
                                                Text(
                                                    text = item.decisions,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                    color = colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(80.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoundNoteEditorDialog(
    initialNote: GeneralRoundNoteItem?,
    charts: List<PatientCompleteChart>,
    onDismiss: () -> Unit,
    onSave: (GeneralRoundNoteItem) -> Unit
) {
    val context = LocalContext.current
    var dateStr by remember { mutableStateOf(initialNote?.dateStr ?: GeneralRoundNotesStorage.todayDateStr()) }
    var timeStr by remember { mutableStateOf(initialNote?.timeStr ?: GeneralRoundNotesStorage.nowTimeStr()) }
    var roundType by remember { mutableStateOf(initialNote?.roundType ?: "Visite Générale Matinale") }
    var physician by remember { mutableStateOf(initialNote?.physician ?: "Dr. Messal") }
    var patientLabel by remember { mutableStateOf(initialNote?.patientLabel ?: "Salle Cardiologie (Général)") }
    var summary by remember { mutableStateOf(initialNote?.summary ?: "") }
    var decisions by remember { mutableStateOf(initialNote?.decisions ?: "") }

    val colorScheme = MaterialTheme.colorScheme
    val cardioColors = CardioTheme.colors

    val roundTypes = listOf(
        "Visite Générale Matinale",
        "Contre-Visite du Soir",
        "Staff Cardiologie",
        "Tour de Garde"
    )

    val quickTemplates = listOf(
        "Stabilité hémodynamique, apyrétique, eupnéique en air ambiant.",
        "Bonne réponse à la déplétion par Furosémide IV, régression des signes congestifs.",
        "Tracé ECG stable en rythme sinusal sans trouble de la repolarisation évolutif.",
        "Dossier discuté au Staff : coronarographie / contrôle ETT programmé."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialNote == null) "Nouvelle Note de Visite Générale" else "Modifier la Note de Visite",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = { dateStr = it },
                        label = { Text("Date (JJ/MM/AAAA)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = timeStr,
                        onValueChange = { timeStr = it },
                        label = { Text("Heure") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    IconButton(
                        onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    dateStr = "%02d/%02d/%04d".format(d, m + 1, y)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = "Choisir Date",
                            tint = colorScheme.primary
                        )
                    }
                }

                Text(
                    "Type de visite :",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    roundTypes.forEach { rt ->
                        FilterChip(
                            selected = roundType == rt,
                            onClick = { roundType = rt },
                            label = { Text(rt, fontSize = 11.5.sp, maxLines = 1) }
                        )
                    }
                }

                Text(
                    "Cible de la note :",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = patientLabel == "Salle Cardiologie (Général)",
                        onClick = { patientLabel = "Salle Cardiologie (Général)" },
                        label = { Text("🏥 Salle Cardiologie (Général)", fontSize = 11.5.sp, maxLines = 1) }
                    )
                    charts.forEach { c ->
                        val pLabel = "${c.patient.roomNumber} • ${c.patient.nameOrInitials}"
                        FilterChip(
                            selected = patientLabel == pLabel,
                            onClick = { patientLabel = pLabel },
                            label = { Text(pLabel, fontSize = 11.5.sp, maxLines = 1) }
                        )
                    }
                }

                OutlinedTextField(
                    value = physician,
                    onValueChange = { physician = it },
                    label = { Text("Médecin / Équipe") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Phrases rapides :",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cardioColors.subtleText
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickTemplates.forEachIndexed { idx, tpl ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                summary = if (summary.isBlank()) tpl else "$summary\n$tpl"
                            },
                            label = { Text("+ Modèle ${idx + 1}", fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Compte-rendu & Observations de la Visite") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = decisions,
                    onValueChange = { decisions = it },
                    label = { Text("Décisions, Consignes & Conduite à tenir") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        GeneralRoundNoteItem(
                            id = initialNote?.id ?: UUID.randomUUID().toString(),
                            dateStr = dateStr.ifBlank { GeneralRoundNotesStorage.todayDateStr() },
                            timeStr = timeStr.ifBlank { GeneralRoundNotesStorage.nowTimeStr() },
                            roundType = roundType,
                            physician = physician.ifBlank { "Dr. Messal" },
                            patientLabel = patientLabel,
                            summary = summary.trim(),
                            decisions = decisions.trim(),
                            createdAtEpoch = initialNote?.createdAtEpoch ?: System.currentTimeMillis()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Enregistrer", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
