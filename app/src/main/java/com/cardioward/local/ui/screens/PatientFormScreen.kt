package com.cardioward.local.ui.screens

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.LocalContext
import com.cardioward.local.ui.theme.PrototypeHeaderBar
import java.util.Calendar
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.CcsAnginaGrade
import com.cardioward.local.data.local.entity.Comorbidity
import com.cardioward.local.data.local.entity.ForresterSubset
import com.cardioward.local.data.local.entity.KillipClass
import com.cardioward.local.data.local.entity.NyhaClass
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.ui.theme.CardioCard
import com.cardioward.local.ui.theme.CardioTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val patientDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PatientFormScreen(
    existingPatient: PatientEntity? = null,
    onSavePatient: (PatientEntity) -> Unit,
    onCancel: () -> Unit
) {
    val isEditMode = existingPatient != null
    BackHandler(onBack = onCancel)

    // Demographics & Logistics
    var patientId by remember {
        mutableStateOf(existingPatient?.patientId ?: "CW-${UUID.randomUUID().toString().take(6).uppercase()}")
    }
    var nameOrInitials by remember { mutableStateOf(existingPatient?.nameOrInitials ?: "") }
    var ageText by remember { mutableStateOf(existingPatient?.age?.toString() ?: "65") }
    var sex by remember { mutableStateOf(existingPatient?.sex ?: BiologicalSex.MALE) }
    var weightText by remember { mutableStateOf(existingPatient?.weightKg?.toString() ?: "75.0") }
    var contactNextOfKin by remember { mutableStateOf(existingPatient?.contactNextOfKin ?: "") }

    var roomNumber by remember { mutableStateOf(existingPatient?.roomNumber ?: "Salle-01") }
    var bedNumber by remember { mutableStateOf(existingPatient?.bedNumber ?: "Lit A") }
    var attendingPhysician by remember { mutableStateOf(existingPatient?.attendingPhysician ?: "Dr. Messal") }
    var admissionDateText by remember {
        mutableStateOf(patientDateFmt.format(Date(existingPatient?.admissionEpochMillis ?: System.currentTimeMillis())))
    }
    var expectedDischargeDateText by remember {
        mutableStateOf(
            existingPatient?.expectedDischargeEpochMillis?.let { patientDateFmt.format(Date(it)) } ?: ""
        )
    }
    var status by remember { mutableStateOf(existingPatient?.status ?: PatientWardStatus.CRITICAL) }
    var customStatusLabel by remember { mutableStateOf(existingPatient?.customStatusLabel ?: "") }
    var showCustomStatusInput by remember { mutableStateOf(existingPatient?.customStatusLabel?.isNotBlank() == true) }

    // Diagnoses & Comorbidities (Preset + Free-Input Custom Lists)
    val selectedDiagnoses = remember {
        mutableStateListOf<PrimaryCardiologyDiagnosis>().apply {
            if (existingPatient != null) addAll(existingPatient.primaryDiagnoses)
            else add(PrimaryCardiologyDiagnosis.STEMI)
        }
    }
    val customDiagnoses = remember {
        mutableStateListOf<String>().apply {
            if (existingPatient != null) addAll(existingPatient.customDiagnoses)
        }
    }
    var newCustomDiagnosisText by remember { mutableStateOf("") }

    val selectedComorbidities = remember {
        mutableStateListOf<Comorbidity>().apply {
            if (existingPatient != null) addAll(existingPatient.comorbidities)
        }
    }
    val customComorbidities = remember {
        mutableStateListOf<String>().apply {
            if (existingPatient != null) addAll(existingPatient.customComorbidities)
        }
    }
    var newCustomComorbidityText by remember { mutableStateOf("") }

    var baselineCkdStage by remember { mutableIntStateOf(existingPatient?.baselineCkdStage ?: 1) }

    // Presentation & HPI
    var chestPainCharacteristics by remember {
        mutableStateOf(existingPatient?.chestPainCharacteristics ?: "Douleur thoracique rétrosternale constrictive, sueurs")
    }
    var hpiNarrative by remember {
        mutableStateOf(existingPatient?.hpiNarrative ?: "Patient admis pour douleur thoracique aiguë.")
    }

    // Functional & Hemodynamic Status (Preset + Custom Free Input)
    var nyhaClass by remember { mutableStateOf(existingPatient?.nyhaClass ?: NyhaClass.CLASS_II) }
    var ccsGrade by remember { mutableStateOf(existingPatient?.ccsGrade ?: CcsAnginaGrade.GRADE_III) }
    var killipClass by remember { mutableStateOf(existingPatient?.killipClass ?: KillipClass.CLASS_I) }
    var forresterSubset by remember { mutableStateOf(existingPatient?.forresterSubset ?: ForresterSubset.SUBSET_I) }
    var customFunctionalNote by remember { mutableStateOf(existingPatient?.customFunctionalNote ?: "") }

    // Vitals
    var hrText by remember { mutableStateOf(existingPatient?.admissionHeartRateBpm?.toString() ?: "82") }
    var sbpText by remember { mutableStateOf(existingPatient?.admissionSystolicBpMmHg?.toString() ?: "128") }
    var dbpText by remember { mutableStateOf(existingPatient?.admissionDiastolicBpMmHg?.toString() ?: "78") }
    var stDeviation by remember { mutableStateOf(existingPatient?.stSegmentDeviationOnEcg ?: true) }
    var cardiacArrest by remember { mutableStateOf(existingPatient?.cardiacArrestAtAdmission ?: false) }

    fun buildAndSavePatient() {
        val age = ageText.toIntOrNull() ?: 60
        val weight = weightText.toFloatOrNull() ?: 70f
        val hr = hrText.toIntOrNull() ?: 75
        val sbp = sbpText.toIntOrNull() ?: 120
        val dbp = dbpText.toIntOrNull() ?: 80

        // Include any pending text typed into the custom input boxes before saving
        if (newCustomDiagnosisText.isNotBlank() && newCustomDiagnosisText.trim() !in customDiagnoses) {
            customDiagnoses.add(newCustomDiagnosisText.trim())
        }
        if (newCustomComorbidityText.isNotBlank() && newCustomComorbidityText.trim() !in customComorbidities) {
            customComorbidities.add(newCustomComorbidityText.trim())
        }

        val parsedAdmissionEpoch = runCatching {
            patientDateFmt.parse(admissionDateText.trim())?.time
        }.getOrNull() ?: existingPatient?.admissionEpochMillis ?: System.currentTimeMillis()

        val parsedDischargeEpoch = expectedDischargeDateText.trim().takeIf { it.isNotEmpty() }?.let { txt ->
            runCatching { patientDateFmt.parse(txt)?.time }.getOrNull()
        }

        val updatedPatient = PatientEntity(
            patientId = patientId.ifBlank { "CW-${UUID.randomUUID().toString().take(6).uppercase()}" },
            nameOrInitials = nameOrInitials.ifBlank { "Patient Inconnu" },
            age = age,
            sex = sex,
            weightKg = weight,
            contactNextOfKin = contactNextOfKin,
            roomNumber = roomNumber.ifBlank { "Salle" },
            bedNumber = bedNumber.ifBlank { "Lit 1" },
            admissionEpochMillis = parsedAdmissionEpoch,
            expectedDischargeEpochMillis = parsedDischargeEpoch,
            attendingPhysician = attendingPhysician.ifBlank { "Dr. Messal" },
            status = status,
            customStatusLabel = if (showCustomStatusInput) customStatusLabel.trim() else "",
            primaryDiagnoses = if (selectedDiagnoses.isEmpty() && customDiagnoses.isEmpty()) {
                listOf(PrimaryCardiologyDiagnosis.STEMI)
            } else {
                selectedDiagnoses.toList()
            },
            customDiagnoses = customDiagnoses.toList(),
            comorbidities = selectedComorbidities.toList(),
            customComorbidities = customComorbidities.toList(),
            baselineCkdStage = baselineCkdStage,
            symptomOnsetEpochMillis = existingPatient?.symptomOnsetEpochMillis ?: System.currentTimeMillis(),
            chestPainCharacteristics = chestPainCharacteristics,
            hpiNarrative = hpiNarrative,
            nyhaClass = nyhaClass,
            ccsGrade = ccsGrade,
            killipClass = killipClass,
            forresterSubset = forresterSubset,
            customFunctionalNote = customFunctionalNote.trim(),
            admissionHeartRateBpm = hr,
            admissionSystolicBpMmHg = sbp,
            admissionDiastolicBpMmHg = dbp,
            cardiacArrestAtAdmission = cardiacArrest,
            stSegmentDeviationOnEcg = stDeviation,
            attachments = existingPatient?.attachments ?: emptyList(),
            isDischarged = existingPatient?.isDischarged ?: false
        )
        onSavePatient(updatedPatient)
    }

    val extendedColors = CardioTheme.colors
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    fun showDatePicker(currentDateStr: String, onPicked: (String) -> Unit) {
        val cal = Calendar.getInstance()
        runCatching { patientDateFmt.parse(currentDateStr.trim()) }.getOrNull()?.let { cal.time = it }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                onPicked(patientDateFmt.format(picked.time))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            PrototypeHeaderBar(
                title = if (isEditMode) "Modifier le patient" else "Nouveau patient",
                subtitle = if (isEditMode) "ID : $patientId" else "Enregistrement local hors ligne",
                onBack = onCancel
            )
        },
        bottomBar = {
            Surface(
                color = colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Column {
                    HorizontalDivider(color = extendedColors.cardBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .heightIn(min = 52.dp)
                        ) {
                            Text("Annuler", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Button(
                            onClick = ::buildAndSavePatient,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 52.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isEditMode) "Enregistrer" else "Enregistrer le patient",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section 1: Single-column Identity, Lit/Chambre right after Name, Dates & Triage
            FormSectionCard(title = "1. Identité, Lit / Chambre & Statut") {
                OutlinedTextField(
                    value = nameOrInitials,
                    onValueChange = { nameOrInitials = it },
                    label = { Text("Nom / Initiales du Patient *") },
                    placeholder = { Text("ex. J. Dupont") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = bedNumber,
                    onValueChange = { bedNumber = it },
                    label = { Text("Numéro de Lit *") },
                    placeholder = { Text("ex. Lit 3") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Chambre / Unité *") },
                    placeholder = { Text("ex. Salle-01") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it },
                    label = { Text("Âge (ans)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Poids (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Sex selection
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Sexe :", fontWeight = FontWeight.SemiBold)
                    BiologicalSex.entries.forEach { s ->
                        FilterChip(
                            selected = sex == s,
                            onClick = { sex = s },
                            label = { Text(s.label, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                OutlinedTextField(
                    value = attendingPhysician,
                    onValueChange = { attendingPhysician = it },
                    label = { Text("Cardiologue Référent *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = admissionDateText,
                    onValueChange = { admissionDateText = it },
                    label = { Text("Date d'Admission (AAAA-MM-JJ)") },
                    placeholder = { Text("2026-10-21") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker(admissionDateText) { admissionDateText = it } }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Choisir date d'admission")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = expectedDischargeDateText,
                    onValueChange = { expectedDischargeDateText = it },
                    label = { Text("Sortie Prévue (AAAA-MM-JJ)") },
                    placeholder = { Text("Optionnel") },
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker(expectedDischargeDateText) { expectedDischargeDateText = it } }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Choisir date de sortie")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = patientId,
                    onValueChange = { patientId = it },
                    enabled = !isEditMode,
                    label = { Text("Identifiant (ID)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = contactNextOfKin,
                    onValueChange = { contactNextOfKin = it },
                    label = { Text("Personne de Confiance / Contact d'Urgence") },
                    placeholder = { Text("ex. Conjoint(e) • 06 12 34 56 78") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Triage Status with Free-Input Custom Status Option
                Text("Statut de Triage (Choisir ou saisir un badge personnalisé) :", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PatientWardStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st && !showCustomStatusInput,
                            onClick = {
                                status = st
                                showCustomStatusInput = false
                            },
                            label = { Text(st.label) }
                        )
                    }
                    FilterChip(
                        selected = showCustomStatusInput,
                        onClick = { showCustomStatusInput = !showCustomStatusInput },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = {
                            Text(
                                text = if (customStatusLabel.isNotBlank()) "Perso : $customStatusLabel" else "+ Statut Personnalisé...",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorScheme.primary,
                            selectedLabelColor = colorScheme.onPrimary,
                            selectedLeadingIconColor = colorScheme.onPrimary
                        )
                    )
                }
                if (showCustomStatusInput) {
                    OutlinedTextField(
                        value = customStatusLabel,
                        onValueChange = { customStatusLabel = it },
                        label = { Text("Badge de Statut Personnalisé") },
                        placeholder = { Text("ex. Post-TAVI J1, Assistance ECMO / Impella, Télémétrie") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Section 2: Diagnoses & Comorbidities (with Free-Input Custom Chip Builders)
            FormSectionCard(title = "2. Diagnostics Cardiologiques & Comorbidités") {
                Text(
                    "Diagnostics Principaux (Sélectionner ou ajouter en saisie libre) :",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PrimaryCardiologyDiagnosis.entries.forEach { dx ->
                        val isSelected = dx in selectedDiagnoses
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    if (selectedDiagnoses.size > 1 || customDiagnoses.isNotEmpty()) {
                                        selectedDiagnoses.remove(dx)
                                    }
                                } else {
                                    selectedDiagnoses.add(dx)
                                }
                            },
                            label = { Text(dx.displayName, fontSize = 13.sp) }
                        )
                    }
                    // Render user-entered custom diagnoses as removable selected chips
                    customDiagnoses.forEach { customDx ->
                        FilterChip(
                            selected = true,
                            onClick = { customDiagnoses.remove(customDx) },
                            label = { Text(customDx, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                            trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Retirer", modifier = Modifier.size(15.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colorScheme.primaryContainer,
                                selectedLabelColor = colorScheme.onPrimaryContainer,
                                selectedTrailingIconColor = colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                // Free-input row for custom diagnosis
                FreeInputAdderRow(
                    value = newCustomDiagnosisText,
                    onValueChange = { newCustomDiagnosisText = it },
                    label = "Autre diagnostic hors liste (saisie libre)",
                    placeholder = "ex. Cardiomyopathie de Takotsubo, Brugada, Dissection Aortique",
                    onAdd = {
                        val trimmed = newCustomDiagnosisText.trim()
                        if (trimmed.isNotEmpty() && trimmed !in customDiagnoses) {
                            customDiagnoses.add(trimmed)
                            newCustomDiagnosisText = ""
                        }
                    }
                )

                HorizontalDivider(color = extendedColors.cardBorder)

                Text(
                    "Comorbidités & Facteurs de Risque (Sélectionner ou saisie libre) :",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Comorbidity.entries.forEach { com ->
                        val isSelected = com in selectedComorbidities
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedComorbidities.remove(com)
                                else selectedComorbidities.add(com)
                            },
                            label = { Text(com.label, fontSize = 13.sp) }
                        )
                    }
                    customComorbidities.forEach { customCom ->
                        FilterChip(
                            selected = true,
                            onClick = { customComorbidities.remove(customCom) },
                            label = { Text(customCom, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                            trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Retirer", modifier = Modifier.size(15.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colorScheme.secondaryContainer,
                                selectedLabelColor = colorScheme.onSecondaryContainer,
                                selectedTrailingIconColor = colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }

                // Free-input row for custom comorbidity
                FreeInputAdderRow(
                    value = newCustomComorbidityText,
                    onValueChange = { newCustomComorbidityText = it },
                    label = "Autre comorbidité / facteur de risque (saisie libre)",
                    placeholder = "ex. BPCO, SAOS, Hypothyroïdie, Néoplasie évolutive",
                    onAdd = {
                        val trimmed = newCustomComorbidityText.trim()
                        if (trimmed.isNotEmpty() && trimmed !in customComorbidities) {
                            customComorbidities.add(trimmed)
                            newCustomComorbidityText = ""
                        }
                    }
                )

                Text("Stade d'IRC de Base :", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { stage ->
                        FilterChip(
                            selected = baselineCkdStage == stage,
                            onClick = { baselineCkdStage = stage },
                            label = { Text("Stade $stage") }
                        )
                    }
                }
            }

            // Section 3: Admission Vitals & Risk Engines
            FormSectionCard(title = "3. Hémodynamique, Constantes & Classe Fonctionnelle") {
                FlowRow(maxItemsInEachRow = 3, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = sbpText,
                        onValueChange = { sbpText = it },
                        label = { Text("PAS (mmHg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = dbpText,
                        onValueChange = { dbpText = it },
                        label = { Text("PAD (mmHg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = hrText,
                        onValueChange = { hrText = it },
                        label = { Text("Fréquence Card. (bpm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Décalage du Segment ST à l'ECG :")
                    Switch(checked = stDeviation, onCheckedChange = { stDeviation = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Arrêt Cardiaque à l'Admission :")
                    Switch(checked = cardiacArrest, onCheckedChange = { cardiacArrest = it })
                }

                HorizontalDivider(color = extendedColors.cardBorder)

                // Killip & NYHA
                Text("Classe Killip (Risque SCA hospitalier) :", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    KillipClass.entries.forEach { k ->
                        FilterChip(
                            selected = killipClass == k,
                            onClick = { killipClass = k },
                            label = { Text("Killip ${k.grade}") }
                        )
                    }
                }

                Text("Classe Fonctionnelle NYHA (Insuffisance Cardiaque) :", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NyhaClass.entries.forEach { ny ->
                        FilterChip(
                            selected = nyhaClass == ny,
                            onClick = { nyhaClass = ny },
                            label = { Text("NYHA ${ny.grade}") }
                        )
                    }
                }

                Text("Score d'Angor CCS :", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CcsAnginaGrade.entries.forEach { ccs ->
                        FilterChip(
                            selected = ccsGrade == ccs,
                            onClick = { ccsGrade = ccs },
                            label = { Text("CCS ${ccs.grade}") }
                        )
                    }
                }

                Text("Profil Hémodynamique de Forrester :", fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ForresterSubset.entries.forEach { f ->
                        FilterChip(
                            selected = forresterSubset == f,
                            onClick = { forresterSubset = f },
                            label = { Text(f.code) }
                        )
                    }
                }

                OutlinedTextField(
                    value = customFunctionalNote,
                    onValueChange = { customFunctionalNote = it },
                    label = { Text("Note Fonctionnelle / Hémodynamique Personnalisée (saisie libre)") },
                    placeholder = { Text("ex. Choc SCAI Stade C, Profil INTERMACS 3, Borg 7/10") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 4: Narrative
            FormSectionCard(title = "4. Symptômes d'Admission & Histoire de la Maladie (HDM)") {
                OutlinedTextField(
                    value = chestPainCharacteristics,
                    onValueChange = { chestPainCharacteristics = it },
                    label = { Text("Caractéristiques de la Douleur / Motif d'Admission") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                OutlinedTextField(
                    value = hpiNarrative,
                    onValueChange = { hpiNarrative = it },
                    label = { Text("Histoire de la Maladie (HDM) & Prise en Charge Initiale") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }

            // Bottom action row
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
                    onClick = ::buildAndSavePatient,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isEditMode) "Enregistrer les Modifications" else "Admettre le Patient", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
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
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 20.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(color = extendedColors.cardBorder)
            content()
        }
    }
}

@Composable
fun FreeInputAdderRow(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontSize = 12.sp) },
            placeholder = { Text(placeholder, fontSize = 12.sp) },
            shape = MaterialTheme.shapes.small,
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onAdd,
            enabled = value.isNotBlank(),
            shape = MaterialTheme.shapes.small,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Ajouter", fontWeight = FontWeight.Bold)
        }
    }
}
