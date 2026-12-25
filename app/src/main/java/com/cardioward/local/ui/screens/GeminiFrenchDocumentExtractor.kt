package com.cardioward.local.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.cardioward.local.ui.theme.AcuityChip
import com.cardioward.local.ui.theme.CardioStatusTone
import com.cardioward.local.ui.theme.CardioTheme
import com.cardioward.local.ui.theme.PrototypeHeaderBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.cardioward.local.data.local.entity.AcousticWindowQuality
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.CcsAnginaGrade
import com.cardioward.local.data.local.entity.Comorbidity
import com.cardioward.local.data.local.entity.DrugClassCategory
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.ExamModality
import com.cardioward.local.data.local.entity.ForresterSubset
import com.cardioward.local.data.local.entity.HandoffTodoItem
import com.cardioward.local.data.local.entity.InpatientMedicationOrder
import com.cardioward.local.data.local.entity.KillipClass
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.LvefMethod
import com.cardioward.local.data.local.entity.MyocardialTerritory
import com.cardioward.local.data.local.entity.NyhaClass
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.data.local.entity.ValvularSeverity
import com.cardioward.local.data.local.entity.WallMotionScore
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import java.io.File

data class ExtractedClinicalBundle(
    val patient: PatientEntity,
    val hasExtractedPatientInfo: Boolean,
    val labResult: LabResultEntity?,
    val extractedLabItems: List<Pair<String, String>>,
    val echoReport: EchoReportEntity?,
    val extractedEchoItems: List<Pair<String, String>>,
    val medications: List<InpatientMedicationOrder>,
    val soapSubjective: String,
    val soapObjective: String,
    val soapAssessment: String,
    val soapPlan: String,
    val todos: List<HandoffTodoItem>
)

object GeminiFrenchClinicalExtractor {

    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val invalidNamePlaceholders = setOf(
        "nom et prénom du patient",
        "nom et prenom du patient",
        "nom prénom",
        "nom prenom",
        "nouveau patient",
        "patient",
        "patiente",
        "inconnu",
        "inconnue",
        "non précisé",
        "non precise",
        "non mentionné",
        "non mentionne",
        "non visible",
        "non renseigné",
        "anonyme",
        "null",
        "n/a",
        "none",
        "compte rendu",
        "bilan biologique",
        "echocardiographie",
        "échocardiographie",
        "service de cardiologie",
        "hopital",
        "hôpital",
        "clinique"
    )

    fun isValidExtractedPatientName(candidate: String?): Boolean {
        if (candidate.isNullOrBlank()) return false
        val cleaned = candidate.trim()
        if (cleaned.length !in 2..55) return false
        val lower = cleaned.lowercase()
        if (lower in invalidNamePlaceholders) return false
        if (invalidNamePlaceholders.any { lower == it || lower.startsWith("nom et prénom") }) return false
        if (cleaned.all { it.isDigit() || !it.isLetter() }) return false
        return true
    }

    /**
     * Generates the structured French prompt to send to the local Gemini app on the phone.
     * Supports 1 or MULTIPLE attached document photos.
     */
    fun buildGeminiFrenchExtractionPrompt(): String = """
Tu es un assistant médical cardiologique expert. Analyse TOUTES les images jointes de ce dossier médical en français (tracé ECG 12 dérivations, compte-rendu d'hospitalisation, étiquette patient, lettre de liaison, bilan biologique, gaz du sang, échocardiographie ETT/ETO, ordonnance).
IMPORTANT :
1) Cherche attentivement le NOM et le PRÉNOM du patient (en haut de la feuille, sur l'étiquette d'identification, sur le tracé ECG, après "Nom / Prénom / Patient(e) / M. / Mme") et mets le nom complet réel dans le champ "nom".
2) Si une image est un tracé Électrocardiogramme (ECG 12 dérivations) ou mentionne un ECG, analyse en détail : le rythme, la fréquence cardiaque (bpm), l'axe QRS, l'espace PR (ms), la durée et morphologie du QRS (BBG, BBD, HBGA, HVG, onde Q), le segment ST (sus-décalage / sous-décalage par territoire), les ondes T, le QTc (ms) et rédige la synthèse complète dans l'objet "ecg".
Extrais TOUTES les informations présentes sur l'ensemble des pages et réponds UNIQUEMENT avec un bloc JSON valide respectant exactement cette structure (mets null si une valeur est absente du document) :

```json
{
  "patient": {
    "nom": null,
    "prenom": null,
    "age": null,
    "sexe": "H ou F",
    "poidsKg": null,
    "chambre": null,
    "lit": null,
    "medecin": null,
    "statut": "CRITICAL ou STABLE ou PRE_CATH",
    "diagnostics": [],
    "comorbidites": [],
    "douleurThoracique": null,
    "histoireMaladie": null,
    "fcBpm": null,
    "pasMmHg": null,
    "padMmHg": null,
    "nyha": null,
    "killip": null
  },
  "ecg": {
    "rythme": null,
    "frequenceBpm": null,
    "axeQrs": null,
    "espacePrMs": null,
    "dureeQrsMs": null,
    "morphologieQrs": null,
    "segmentSt": null,
    "ondesT": null,
    "qtcMs": null,
    "conclusionEcgAdmission": null,
    "conclusionEcgSortie": null
  },
  "biologie": {
    "troponineNgL": null,
    "ntProBnpPgMl": null,
    "bnpPgMl": null,
    "creatinineMgDl": null,
    "ureeMgDl": null,
    "potassiumMmolL": null,
    "sodiumMmolL": null,
    "magnesiumMgDl": null,
    "calciumMgDl": null,
    "hemoglobineGDl": null,
    "hematocritePct": null,
    "leucocytesGL": null,
    "plaquettesGL": null,
    "inr": null,
    "tpSec": null,
    "tcaSec": null,
    "dDimeresNgMl": null,
    "fibrinogeneGL": null,
    "crpMgL": null,
    "pctNgMl": null,
    "ferritineNgMl": null,
    "cstPct": null,
    "tshMiuL": null,
    "glycemieMgDl": null,
    "hba1cPct": null,
    "ldlMgDl": null,
    "hdlMgDl": null,
    "triglyceridesMgDl": null,
    "asatUL": null,
    "alatUL": null,
    "bilirubineMgDl": null,
    "albumineGDl": null,
    "lactatesMmolL": null,
    "ph": null,
    "pao2MmHg": null,
    "paco2MmHg": null,
    "hco3MmolL": null,
    "sao2Pct": null,
    "autresAnalyses": []
  },
  "echographie": {
    "modalite": "TTE",
    "fevgPct": null,
    "dtdvgMm": null,
    "dtsvgMm": null,
    "sivMm": null,
    "ppvgMm": null,
    "eaRatio": null,
    "eePrime": null,
    "vogiMlM2": null,
    "tapseMm": null,
    "trVmaxMs": null,
    "vciMm": null,
    "papsMmHg": null,
    "rao": "NONE",
    "im": "NONE",
    "it": "NONE",
    "gradAoMoyenMmHg": null,
    "svaCm2": null,
    "epanchementMm": null,
    "tamponnade": false,
    "thrombus": false,
    "vegetation": false,
    "conclusion": null
  },
  "traitements": [
    {"nom": "Nom du médicament", "posologie": "Dose et fréquence"}
  ],
  "observationSoap": {
    "subjectif": null,
    "objectif": null,
    "synthese": null,
    "plan": null
  },
  "consignes": []
}
```
Règles de conversion biologique : si la créatinine est en µmol/L (ex: 106 µmol/L), divise par 88.4 pour obtenir mg/dL (ex: 1.20). Si la glycémie est en g/L (ex: 1.15 g/L), multiplie par 100 pour mg/dL (115). Si l'hémoglobine est en g/L (ex: 135 g/L), divise par 10 pour g/dL (13.5).
""".trimIndent()

    /**
     * Launches the local Gemini app (`com.google.android.apps.bard`) or system share sheet
     * with the prompt copied to the clipboard and 1 or MULTIPLE selected photos attached via FileProvider.
     */
    fun launchLocalGeminiWithDocument(
        context: Context,
        photoFiles: List<File>,
        promptText: String,
        preferDirectGeminiPackage: Boolean = true
    ): String {
        val geminiPackages = listOf(
            "com.google.android.apps.bard",
            "com.google.android.googlequicksearchbox"
        )
        val installedGeminiPkg = if (preferDirectGeminiPackage) {
            geminiPackages.firstOrNull { pkg ->
                runCatching {
                    context.packageManager.getPackageInfo(pkg, 0)
                    true
                }.getOrDefault(false)
            }
        } else null

        val imageUris = photoFiles.mapNotNull { file ->
            runCatching {
                if (file.exists()) {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                } else null
            }.getOrNull()
        }

        return runCatching {
            if (imageUris.isNotEmpty()) {
                // Build ClipData containing ALL image URIs so Android 11-15 grants read permission to every photo
                val multiClipData = ClipData.newUri(context.contentResolver, "Documents Médicaux", imageUris.first()).apply {
                    for (i in 1 until imageUris.size) {
                        addItem(ClipData.Item(imageUris[i]))
                    }
                }

                val sendIntent = if (imageUris.size == 1) {
                    Intent(Intent.ACTION_SEND).apply {
                        type = "image/*"
                        putExtra(Intent.EXTRA_STREAM, imageUris.first())
                        putExtra(Intent.EXTRA_TEXT, promptText)
                        clipData = multiClipData
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                        type = "image/*"
                        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList<Uri>(imageUris))
                        putExtra(Intent.EXTRA_TEXT, promptText)
                        clipData = multiClipData
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }

                if (installedGeminiPkg != null) {
                    val directIntent = Intent(sendIntent).apply { setPackage(installedGeminiPkg) }
                    val canHandle = context.packageManager.queryIntentActivities(directIntent, 0).isNotEmpty()
                    if (canHandle) {
                        context.startActivity(directIntent)
                        return@runCatching "App Gemini locale ouverte avec ${imageUris.size} photo(s) et le prompt copié dans le presse-papiers !"
                    }
                }

                val chooser = Intent.createChooser(sendIntent, "Envoyer ${imageUris.size} photo(s) vers Gemini / IA Locale").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                "Sélecteur ouvert avec ${imageUris.size} photo(s) (Choisissez Gemini). Le prompt français est déjà copié dans votre presse-papiers !"
            } else {
                if (installedGeminiPkg != null) {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(installedGeminiPkg)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                        return@runCatching "App Gemini ouverte ! Collez le prompt (déjà copié) et ajoutez vos photos."
                    }
                }
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, promptText)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(sendIntent, "Ouvrir avec Gemini / IA Locale").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                "Prompt médical copié dans le presse-papiers et prêt pour Gemini !"
            }
        }.getOrElse {
            "Prompt copié dans le presse-papiers ! Ouvrez l'application Gemini sur votre téléphone et collez-le."
        }
    }

    /**
     * Multi-Format French Patient Name Extractor:
     * Handles French hospital headers, lab reports (NOM : ... PRÉNOM : ...),
     * civility titles (M., Mme, Monsieur, Madame), Gemini Markdown (**Nom :** ...),
     * and birth/age headers across 1 or multiple OCR pages.
     */
    fun extractFrenchPatientNameFromText(rawText: String): String? {
        if (rawText.isBlank()) return null

        // Strip Markdown bold/italic/headers (`**`, `__`, `*`, `#`, `` ` ``) so Gemini Markdown parses cleanly
        val cleanText = rawText
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")

        val bannedWords = setOf(
            "COMPTE", "RENDU", "BILAN", "BIOLOGIQUE", "SERVICE", "CARDIOLOGIE",
            "HOPITAL", "HÔPITAL", "CLINIQUE", "CHU", "EPH", "LABORATOIRE",
            "ECHOCARDIOGRAPHIE", "ÉCHOCARDIOGRAPHIE", "ORDONNANCE", "EXAMEN",
            "RESULTAT", "RÉSULTAT", "DOCTEUR", "MEDECIN", "MÉDECIN", "OPERATEUR",
            "OPÉRATEUR", "PRESCRIPTEUR", "ADMISSION", "SORTIE", "URGENCE", "USIC"
        )

        fun cleanCandidateName(rawCandidate: String): String? {
            var s = rawCandidate
                .replace(Regex("""\b(Né\(e\)\s*le|Né\s*le|Née\s*le|Date\s*de\s*naissance|DDN|Âge|Age|Sexe|IPP|N°|Chambre|Service|Prénom|Prenom)\b.*$""", RegexOption.IGNORE_CASE), "")
                .replace(Regex("""[,;|•(\[\d].*$"""), "")
                .trim()
                .trim(':', '-', '.', '/', '*')
                .trim()

            // Remove leading civility if we want to keep or normalize it nicely
            s = s.replace(Regex("""^(?:Patient\(e\)|Patiente|Patient|Nom\s*et\s*Prénom(?:s)?|Nom\s*complet|Nom\s*du\s*patient|Nom\s*de\s*la\s*patiente|Identité)\s*[:\-]?\s*""", RegexOption.IGNORE_CASE), "").trim()

            if (!isValidExtractedPatientName(s)) return null
            val tokens = s.split(Regex("""\s+""")).filter { it.isNotBlank() }
            if (tokens.isEmpty() || tokens.size > 6) return null
            val nonCivilityTokens = tokens.filterNot {
                it.uppercase().trim('.') in setOf("M", "MR", "MME", "MLLE", "MONSIEUR", "MADAME", "MADEMOISELLE")
            }
            if (nonCivilityTokens.isEmpty()) return null
            if (nonCivilityTokens.all { it.uppercase() in bannedWords }) return null
            return s
        }

        // 1. Check separate "NOM : XXX" + "PRÉNOM : YYY" (very common on French/Maghreb lab & hospital sheets)
        val lastNameMatch = Regex(
            """(?:^|[\n\r,;•|])\s*(?:Nom(?:\s*de\s*famille|\s*de\s*naissance|\s*d'usage)?)\s*[:=]\s*([A-ZÀ-Ÿa-zà-ÿ][A-ZÀ-Ÿa-zà-ÿ'\-\s]{1,30}?)(?=\s+(?:Pr[ée]nom|Né|Age|Âge|Sexe|Date|DDN|IPP|Chambre|[\n\r,;•|]|$))""",
            RegexOption.IGNORE_CASE
        ).find(cleanText)

        val firstNameMatch = Regex(
            """(?:^|[\n\r,;•|\s])\s*Pr[ée]nom(?:s)?\s*[:=]\s*([A-ZÀ-Ÿa-zà-ÿ][A-ZÀ-Ÿa-zà-ÿ'\-\s]{1,25}?)(?=\s+(?:Né|Age|Âge|Sexe|Date|DDN|IPP|Chambre|[\n\r,;•|]|$))""",
            RegexOption.IGNORE_CASE
        ).find(cleanText)

        val separateLast = lastNameMatch?.groupValues?.getOrNull(1)?.let { cleanCandidateName(it) }
        val separateFirst = firstNameMatch?.groupValues?.getOrNull(1)?.let { cleanCandidateName(it) }
        if (!separateLast.isNullOrBlank() && !separateFirst.isNullOrBlank()) {
            val combined = if (separateLast.contains(separateFirst, ignoreCase = true)) {
                separateLast
            } else {
                "${separateLast.uppercase()} $separateFirst"
            }
            if (isValidExtractedPatientName(combined)) return combined
        }

        // 2. Check explicit labeled fields: "Nom et Prénom :", "Patient(e) :", "Nom du patient :", "Identité :", "Concerne :", "Assuré :"
        val labeledPatterns = listOf(
            Regex("""(?:Nom\s*(?:et|&|/|\-)\s*Pr[ée]nom(?:s)?|Nom\s*complet|Nom\s*du\s*patient|Nom\s*de\s*la\s*patiente|Identit[ée](?:\s*du\s*patient)?|Patient\(e\)|Patiente|Patient|Assur[ée]\(e\)?|B[ée]n[ée]ficiaire|Concerne)\s*[:=\-]\s*([^\n\r,;(\d]{3,45})""", RegexOption.IGNORE_CASE),
            Regex("""(?:^|[\n\r])\s*Nom\s*[:=\-]\s*([^\n\r,;(\d]{3,45})""", RegexOption.IGNORE_CASE)
        )
        for (regex in labeledPatterns) {
            for (match in regex.findAll(cleanText)) {
                val raw = match.groupValues.getOrNull(1) ?: continue
                val cleaned = cleanCandidateName(raw)
                if (cleaned != null) return cleaned
            }
        }

        // 3. Check French Civility Titles ("M. Jean DUPONT", "Mme Fatima MANSOURI", "Monsieur KARIM BENALI", "Madame ...")
        // Avoid matching "Dr." or "Médecin : M. ..."
        val civilityRegex = Regex(
            """(?<!Médecin\s{0,4}:?\s{0,4})(?<!Docteur\s{0,4})(?<!Opérateur\s{0,4}:?\s{0,4})\b(M\.|Mr\.?|Monsieur|Mme\.?|Madame|Mlle\.?|Mademoiselle)\s+([A-ZÀ-Ÿ][A-Za-zÀ-ÿ'\-]+(?:\s+[A-ZÀ-Ÿa-zà-ÿ][A-Za-zÀ-ÿ'\-]+){0,3})"""
        )
        for (match in civilityRegex.findAll(cleanText)) {
            val civ = match.groupValues.getOrNull(1)?.trim() ?: ""
            val namePart = match.groupValues.getOrNull(2)?.trim() ?: continue
            val cleanedPart = cleanCandidateName(namePart) ?: continue
            return "$civ $cleanedPart".trim()
        }

        // Case-insensitive civility when written in ALL CAPS ("MR BENALI KARIM", "MME MANSOURI FATIMA")
        val capsCivilityRegex = Regex(
            """\b(MR|MME|MLLE|MONSIEUR|MADAME)\s+([A-ZÀ-Ÿ]{2,}(?:\s+[A-ZÀ-Ÿa-zà-ÿ'\-]{2,}){0,3})"""
        )
        for (match in capsCivilityRegex.findAll(cleanText)) {
            val civ = match.groupValues.getOrNull(1)?.trim() ?: ""
            val namePart = match.groupValues.getOrNull(2)?.trim() ?: continue
            val cleanedPart = cleanCandidateName(namePart) ?: continue
            return "$civ $cleanedPart".trim()
        }

        // 4. Name followed immediately by age or birth date ("DUPONT Jean, 65 ans" or "MANSOURI FATIMA - 74 ans" or "BENALI Karim Né(e) le")
        val nameBeforeAgeRegex = Regex(
            """(?:^|[\n\r])\s*([A-ZÀ-Ÿ]{2,}(?:\s+[A-ZÀ-Ÿa-zà-ÿ][A-Za-zÀ-ÿ'\-]+){1,2})\s*(?:[,;\-•]|\s+)\s*(?:âgé\(e\)\s*de\s*)?(?:\d{2,3}\s*ans|Né\(e\)\s*le|Né\s*le|Née\s*le)"""
        )
        for (match in nameBeforeAgeRegex.findAll(cleanText)) {
            val candidate = cleanCandidateName(match.groupValues.getOrNull(1).orEmpty())
            if (candidate != null) return candidate
        }

        return separateLast ?: separateFirst
    }

    /**
     * Dual-Engine Parser:
     * 1. Parses structured JSON from Gemini (even if wrapped in markdown or conversational text)
     * 2. Falls back to / enriches with French Medical Regex NLP extraction on raw French clinical text!
     */
    fun parseClinicalInput(
        rawText: String,
        existingPatient: PatientEntity? = null
    ): ExtractedClinicalBundle {
        val trimmed = rawText.trim()

        val basePatient = existingPatient ?: PatientEntity(
            nameOrInitials = "Nouveau Patient",
            age = 65,
            sex = BiologicalSex.MALE,
            weightKg = 75f,
            contactNextOfKin = "",
            roomNumber = "Salle-01",
            bedNumber = "Lit 1",
            admissionEpochMillis = System.currentTimeMillis(),
            expectedDischargeEpochMillis = null,
            attendingPhysician = "Dr. Messal",
            status = PatientWardStatus.STABLE,
            primaryDiagnoses = emptyList(),
            comorbidities = emptyList(),
            baselineCkdStage = 1,
            symptomOnsetEpochMillis = System.currentTimeMillis(),
            chestPainCharacteristics = "",
            hpiNarrative = "",
            nyhaClass = NyhaClass.CLASS_II,
            ccsGrade = CcsAnginaGrade.GRADE_0,
            killipClass = KillipClass.CLASS_I,
            forresterSubset = ForresterSubset.SUBSET_I
        )

        val jsonObject = extractJsonObjectFromText(trimmed)
        return if (jsonObject != null) {
            parseFromJsonObject(jsonObject, basePatient, existingPatient != null, trimmed)
        } else {
            parseFromRawFrenchMedicalText(trimmed, basePatient, existingPatient != null)
        }
    }

    private fun extractJsonObjectFromText(text: String): JsonObject? {
        val fencedRegex = Regex("```(?:json)?\\s*(\\{[\\s\\S]*?\\})\\s*```", RegexOption.IGNORE_CASE)
        val candidateStrings = mutableListOf<String>()
        fencedRegex.find(text)?.groupValues?.getOrNull(1)?.let { candidateStrings.add(it) }

        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            candidateStrings.add(text.substring(firstBrace, lastBrace + 1))
        }

        for (candidate in candidateStrings) {
            val parsed = runCatching { lenientJson.parseToJsonElement(candidate).jsonObject }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private fun JsonObject.str(vararg keys: String): String? {
        for (k in keys) {
            val el = this[k] ?: entries.firstOrNull { it.key.equals(k, ignoreCase = true) }?.value
            if (el is JsonPrimitive) {
                val content = el.content.trim()
                if (content.isNotBlank() && !content.equals("null", ignoreCase = true)) {
                    return content
                }
            }
        }
        return null
    }

    private fun JsonObject.flt(vararg keys: String): Float? {
        val raw = str(*keys) ?: return null
        val cleaned = raw.replace(",", ".").replace(Regex("[^0-9.-]"), "")
        return cleaned.toFloatOrNull()
    }

    private fun JsonObject.intVal(vararg keys: String): Int? = flt(*keys)?.toInt()

    private fun JsonObject.boolVal(vararg keys: String): Boolean? {
        val raw = str(*keys)?.lowercase() ?: return null
        return when {
            raw == "true" || raw == "oui" || raw == "1" || raw == "présent" || raw == "positif" -> true
            raw == "false" || raw == "non" || raw == "0" || raw == "absent" || raw == "négatif" -> false
            else -> null
        }
    }

    private fun JsonObject.strList(vararg keys: String): List<String> {
        for (k in keys) {
            val el = this[k] ?: entries.firstOrNull { it.key.equals(k, ignoreCase = true) }?.value
            if (el is JsonArray) {
                return el.mapNotNull { item ->
                    (item as? JsonPrimitive)?.content?.trim()?.takeIf { it.isNotBlank() && it != "null" }
                }
            } else if (el is JsonPrimitive) {
                val s = el.content.trim()
                if (s.isNotBlank() && s != "null") {
                    return s.split(",", ";", "•").map { it.trim() }.filter { it.isNotBlank() }
                }
            }
        }
        return emptyList()
    }

    private fun extractPatientNameFromJsonAndFallback(
        root: JsonObject,
        pObj: JsonObject,
        fullRawText: String
    ): String? {
        // 1. Check if root["patient"] was actually a string primitive
        val patientPrimitive = (root["patient"] as? JsonPrimitive)?.content?.trim()
        if (isValidExtractedPatientName(patientPrimitive)) {
            return patientPrimitive
        }

        // 2. Check combined full name keys in pObj and root
        val fullKeys = arrayOf(
            "nomComplet", "nom_complet", "fullName", "full_name",
            "nomPrenom", "nom_prenom", "nomEtPrenom", "nom_et_prenom",
            "patientName", "patient_name", "nomPatient", "nom_patient", "identite"
        )
        val directFull = pObj.str(*fullKeys) ?: root.str(*fullKeys)
        if (isValidExtractedPatientName(directFull)) {
            return directFull!!.trim()
        }

        // 3. Check nom + prenom in pObj and root
        val nomPart = (pObj.str("nom", "lastName", "last_name", "familyName", "name", "nameOrInitials")
            ?: root.str("nom", "lastName", "name", "nameOrInitials"))
            ?.takeIf { isValidExtractedPatientName(it) }

        val prenomPart = (pObj.str("prenom", "prénom", "firstName", "first_name", "givenName")
            ?: root.str("prenom", "prénom", "firstName", "first_name"))
            ?.takeIf { isValidExtractedPatientName(it) }

        if (nomPart != null && prenomPart != null) {
            return if (nomPart.contains(prenomPart, ignoreCase = true)) {
                nomPart
            } else {
                "$nomPart $prenomPart".trim()
            }
        }
        if (nomPart != null) return nomPart
        if (prenomPart != null) return prenomPart

        // 4. Fallback to French text/OCR regex extractor across the entire text
        return extractFrenchPatientNameFromText(fullRawText)
    }

    private fun parseFromJsonObject(
        root: JsonObject,
        basePatient: PatientEntity,
        isExistingPatient: Boolean,
        fullRawText: String
    ): ExtractedClinicalBundle {
        val pObj = (root["patient"] as? JsonObject) ?: root

        val extractedName = extractPatientNameFromJsonAndFallback(root, pObj, fullRawText)
        val extractedAge = pObj.intVal("age", "âge") ?: root.intVal("age", "âge")
            ?: Regex("""(\d{2,3})\s*ans""", RegexOption.IGNORE_CASE).find(fullRawText)?.groupValues?.getOrNull(1)?.toIntOrNull()

        val sexRaw = (pObj.str("sexe", "sex", "genre") ?: root.str("sexe", "sex", "genre") ?: "").uppercase()
        val extractedSex = when {
            sexRaw.startsWith("F") || sexRaw.contains("FEM") || sexRaw.contains("MME") -> BiologicalSex.FEMALE
            sexRaw.startsWith("H") || sexRaw.startsWith("M") -> BiologicalSex.MALE
            Regex("""\b(Mme|Madame|Femme|Féminin|Patiente)\b""", RegexOption.IGNORE_CASE).containsMatchIn(fullRawText) -> BiologicalSex.FEMALE
            else -> basePatient.sex
        }
        val weight = pObj.flt("poidsKg", "poids", "weightKg", "weight") ?: basePatient.weightKg
        val room = pObj.str("chambre", "room", "roomNumber", "service") ?: basePatient.roomNumber
        val bed = pObj.str("lit", "bed", "bedNumber") ?: basePatient.bedNumber
        val doc = pObj.str("medecin", "attendingPhysician", "cardiologue", "docteur") ?: basePatient.attendingPhysician

        val statusRaw = pObj.str("statut", "status", "gravite")?.uppercase() ?: ""
        val status = when {
            statusRaw.contains("CRIT") || statusRaw.contains("USIC") || statusRaw.contains("URG") -> PatientWardStatus.CRITICAL
            statusRaw.contains("CATH") || statusRaw.contains("CORO") || statusRaw.contains("KT") -> PatientWardStatus.PRE_CATH
            statusRaw.contains("POST") || statusRaw.contains("ATL") || statusRaw.contains("STENT") -> PatientWardStatus.POST_INTERVENTION
            statusRaw.contains("SORT") || statusRaw.contains("DISCH") -> PatientWardStatus.PLANNED_DISCHARGE
            statusRaw.contains("STAB") -> PatientWardStatus.STABLE
            else -> basePatient.status
        }

        val rawDxList = pObj.strList("diagnostics", "diagnosticsPrincipaux", "diagnosticsPersonnalises", "diagnostic", "motif")
        val soapObjForContext = (root["observationSoap"] as? JsonObject) ?: (root["soap"] as? JsonObject)
        val dxContextText = if (rawDxList.isNotEmpty()) {
            rawDxList.joinToString(" ; ")
        } else {
            listOfNotNull(
                pObj.str("histoireMaladie", "hpi", "hpiNarrative", "anamnese", "motifAdmission"),
                soapObjForContext?.str("synthese", "assessment")
            ).joinToString(" ")
        }
        val (matchedPrimaryDx, customDxList) = matchFrenchDiagnoses(rawDxList, dxContextText)

        val rawComorbList = pObj.strList("comorbidites", "comorbidities", "antecedents", "atcd", "fdrc")
        val comorbContextText = if (rawComorbList.isNotEmpty()) {
            rawComorbList.joinToString(" ; ")
        } else {
            pObj.str("histoireMaladie", "hpi", "antecedents").orEmpty()
        }
        val (matchedComorb, customComorb) = matchFrenchComorbidities(rawComorbList, comorbContextText)

        val chestPain = pObj.str("douleurThoracique", "symptomes", "chestPainCharacteristics", "motifAdmission")
            ?: basePatient.chestPainCharacteristics
        val hpi = pObj.str("histoireMaladie", "hpi", "hpiNarrative", "anamnese", "histoire", "clinicalSummary")
            ?: basePatient.hpiNarrative

        val hr = pObj.intVal("fcBpm", "fc", "frequenceCardiaque", "heartRate") ?: basePatient.admissionHeartRateBpm
        val sbp = pObj.intVal("pasMmHg", "pas", "tas", "systolicBp") ?: basePatient.admissionSystolicBpMmHg
        val dbp = pObj.intVal("padMmHg", "pad", "tad", "diastolicBp") ?: basePatient.admissionDiastolicBpMmHg

        val nyhaInt = pObj.intVal("nyha", "classeNyha")
        val nyha = when (nyhaInt) {
            1 -> NyhaClass.CLASS_I
            2 -> NyhaClass.CLASS_II
            3 -> NyhaClass.CLASS_III
            4 -> NyhaClass.CLASS_IV
            else -> basePatient.nyhaClass
        }

        val killipInt = pObj.intVal("killip", "classeKillip")
        val killip = when (killipInt) {
            1 -> KillipClass.CLASS_I
            2 -> KillipClass.CLASS_II
            3 -> KillipClass.CLASS_III
            4 -> KillipClass.CLASS_IV
            else -> basePatient.killipClass
        }

        val resolvedName = when {
            !extractedName.isNullOrBlank() -> extractedName
            isExistingPatient -> basePatient.nameOrInitials
            else -> basePatient.nameOrInitials
        }

        // Parse ECG JSON object if present
        val ecgObj = (root["ecg"] as? JsonObject) ?: (root["electrocardiogramme"] as? JsonObject)
        val ecgHr = ecgObj?.intVal("frequenceBpm", "fcBpm", "fc")
        val ecgParts = mutableListOf<String>()
        ecgObj?.str("rythme")?.let { ecgParts.add(it) }
        ecgHr?.let { ecgParts.add("$it bpm") }
        ecgObj?.str("axeQrs")?.let { ecgParts.add("axe $it") }
        ecgObj?.intVal("espacePrMs")?.let { ecgParts.add("PR ${it} ms") }
        ecgObj?.intVal("dureeQrsMs")?.let { ecgParts.add("QRS ${it} ms") }
        ecgObj?.str("morphologieQrs")?.let { ecgParts.add(it) }
        ecgObj?.str("segmentSt")?.let { ecgParts.add("ST: $it") }
        ecgObj?.str("ondesT")?.let { ecgParts.add("Ondes T: $it") }
        ecgObj?.intVal("qtcMs")?.let { ecgParts.add("QTc ${it} ms") }
        val ecgAdmConclusion = ecgObj?.str("conclusionEcgAdmission", "conclusion", "synthese")
            ?: ecgParts.takeIf { it.isNotEmpty() }?.joinToString(", ")
        val ecgSortieConclusion = ecgObj?.str("conclusionEcgSortie") ?: ecgAdmConclusion

        val resolvedHr = ecgHr ?: hr
        val hasStDeviation = ecgAdmConclusion?.lowercase()?.let {
            it.contains("sus-décalage") || it.contains("sous-décalage") || it.contains("stemi") || it.contains("ischémi")
        } ?: basePatient.stSegmentDeviationOnEcg

        val mergedFunctionalNote = buildString {
            if (basePatient.customFunctionalNote.isNotBlank()) append(basePatient.customFunctionalNote.trim())
            if (!ecgAdmConclusion.isNullOrBlank()) {
                if (isNotEmpty()) append(" | ")
                append("[ECG Admission] : $ecgAdmConclusion")
            }
            if (!ecgSortieConclusion.isNullOrBlank() && ecgSortieConclusion != ecgAdmConclusion) {
                if (isNotEmpty()) append(" | ")
                append("[ECG Sortie] : $ecgSortieConclusion")
            }
        }

        val updatedPatient = basePatient.copy(
            nameOrInitials = resolvedName,
            age = extractedAge ?: basePatient.age,
            sex = extractedSex,
            weightKg = weight,
            roomNumber = room,
            bedNumber = bed,
            attendingPhysician = doc,
            status = status,
            primaryDiagnoses = (basePatient.primaryDiagnoses + matchedPrimaryDx).distinct(),
            customDiagnoses = (basePatient.customDiagnoses + customDxList).distinct(),
            comorbidities = (basePatient.comorbidities + matchedComorb).distinct(),
            customComorbidities = (basePatient.customComorbidities + customComorb).distinct(),
            chestPainCharacteristics = chestPain,
            hpiNarrative = hpi,
            admissionHeartRateBpm = resolvedHr,
            admissionSystolicBpMmHg = sbp,
            admissionDiastolicBpMmHg = dbp,
            stSegmentDeviationOnEcg = hasStDeviation,
            nyhaClass = nyha,
            killipClass = killip,
            customFunctionalNote = mergedFunctionalNote
        )

        // 2. Parse Lab Results
        val bioObj = (root["biologie"] as? JsonObject) ?: (root["labs"] as? JsonObject) ?: (root["bilan"] as? JsonObject)
        val (labEntity, labSummary) = parseLabFromJson(bioObj, updatedPatient.patientId)

        // 3. Parse Echo Report
        val echoObj = (root["echographie"] as? JsonObject) ?: (root["echo"] as? JsonObject) ?: (root["ett"] as? JsonObject)
        val (echoEntity, echoSummary) = parseEchoFromJson(echoObj, updatedPatient.patientId, updatedPatient.attendingPhysician)

        // 4. Parse Medications
        val meds = parseMedicationsFromJson(root)

        // 5. Parse SOAP Note & Todos
        val soapObj = (root["observationSoap"] as? JsonObject) ?: (root["soap"] as? JsonObject) ?: (root["observation"] as? JsonObject)
        val soapS = soapObj?.str("subjectif", "s", "subjective") ?: chestPain
        val rawSoapO = soapObj?.str("objectif", "o", "objective") ?: ""
        val soapO = buildString {
            if (rawSoapO.isNotBlank()) appendLine(rawSoapO.trim())
            if (!ecgAdmConclusion.isNullOrBlank() && !rawSoapO.contains(ecgAdmConclusion, ignoreCase = true)) {
                appendLine("[ECG Admission] : $ecgAdmConclusion")
            }
            if (!ecgSortieConclusion.isNullOrBlank() && ecgSortieConclusion != ecgAdmConclusion) {
                appendLine("[ECG Sortie] : $ecgSortieConclusion")
            }
        }.trim()
        val soapA = soapObj?.str("synthese", "a", "assessment", "conclusion") ?: hpi
        val soapP = soapObj?.str("plan", "p", "conduiteATenir") ?: ""

        val todos = root.strList("consignes", "todos", "taches").map { desc ->
            HandoffTodoItem(
                taskDescription = desc,
                dueTimeFormatted = "Garde",
                isUrgent = desc.contains("urgent", ignoreCase = true) || desc.contains("immédiat", ignoreCase = true) || desc.contains("stat", ignoreCase = true)
            )
        }

        return ExtractedClinicalBundle(
            patient = updatedPatient,
            hasExtractedPatientInfo = !extractedName.isNullOrBlank() || matchedPrimaryDx.isNotEmpty() || customDxList.isNotEmpty(),
            labResult = labEntity,
            extractedLabItems = labSummary,
            echoReport = echoEntity,
            extractedEchoItems = echoSummary,
            medications = meds,
            soapSubjective = soapS,
            soapObjective = soapO,
            soapAssessment = soapA,
            soapPlan = soapP,
            todos = todos
        )
    }

    fun extractLabExactDateEpoch(rawText: String): Long {
        val patterns = listOf(
            Regex("""(?:date\s*(?:et\s*heure\s*)?de\s*pr[ée]l[èe]vement|pr[ée]lev[ée]\s*le|bilan\s*du|pr[ée]l[èe]vement\s*du|date\s*analyse)\s*[:=]?\s*(\d{1,2})[\/\.\-](\d{1,2})[\/\.\-](\d{2,4})(?:\s*(?:[àa@]|vers)?\s*(\d{1,2})[h:](\d{2}))?""", RegexOption.IGNORE_CASE),
            Regex("""(?:date)\s*[:=]?\s*(\d{1,2})[\/\.\-](\d{1,2})[\/\.\-](\d{2,4})(?:\s*(?:[àa@]|vers)?\s*(\d{1,2})[h:](\d{2}))?""", RegexOption.IGNORE_CASE),
            Regex("""\b(\d{1,2})[\/\.\-](\d{1,2})[\/\.\-](202\d)\b(?:\s*(?:[àa@]|vers)?\s*(\d{1,2})[h:](\d{2}))?""")
        )
        for (regex in patterns) {
            val m = regex.find(rawText)
            if (m != null) {
                try {
                    val day = m.groupValues[1].toInt()
                    val month = m.groupValues[2].toInt() - 1
                    var year = m.groupValues[3].toInt()
                    if (year < 100) year += 2000
                    val hour = m.groupValues.getOrNull(4)?.takeIf { it.isNotBlank() }?.toIntOrNull() ?: 8
                    val min = m.groupValues.getOrNull(5)?.takeIf { it.isNotBlank() }?.toIntOrNull() ?: 0
                    val cal = java.util.Calendar.getInstance()
                    cal.set(year, month, day, hour, min, 0)
                    cal.set(java.util.Calendar.MILLISECOND, 0)
                    val epoch = cal.timeInMillis
                    if (epoch > 0) return epoch
                } catch (_: Exception) {}
            }
        }
        return System.currentTimeMillis()
    }

    private fun parseLabFromJson(
        bioObj: JsonObject?,
        patientId: String
    ): Pair<LabResultEntity?, List<Pair<String, String>>> {
        if (bioObj == null) return null to emptyList()

        val rawDateStr = bioObj.str("collectionDate", "date", "datePrelevement", "preleveLe")
        val epochMillis = rawDateStr?.let { extractLabExactDateEpoch(it) } ?: System.currentTimeMillis()

        val tropo = bioObj.flt("troponineNgL", "troponine", "hsTroponinNgL", "tropo")
        val tropoH3 = bioObj.flt("troponineH3NgL", "troponinH3NgL", "tropoH3")
        val ntProBnp = bioObj.flt("ntProBnpPgMl", "ntProBnp", "nt-probnp")
        val bnp = bioObj.flt("bnpPgMl", "bnp")
        val ckMb = bioObj.flt("ckMbNgMl", "ckmb")
        val cpk = bioObj.flt("cpkTotalUL", "cpk", "ck")
        val myo = bioObj.flt("myoglobinNgMl", "myoglobine")
        val ldh = bioObj.flt("ldhUL", "ldh")

        val rawCreat = bioObj.flt("creatinineMgDl", "creatinine", "creat")
        val creatMgDl = rawCreat?.let { if (it > 20f) ((it / 88.4f) * 100f).toInt() / 100f else it }
        val cystC = bioObj.flt("cystatinCMgL", "cystatineC")

        val uree = bioObj.flt("ureeMgDl", "uree", "bun")
        val k = bioObj.flt("potassiumMmolL", "potassium", "kaliemie", "k")
        val na = bioObj.flt("sodiumMmolL", "sodium", "natremie", "na")
        val cl = bioObj.flt("chlorideMmolL", "chlore", "cl")
        val ra = bioObj.flt("bicarbonateVenousMmolL", "reserveAlcaline", "ra")
        val mg = bioObj.flt("magnesiumMgDl", "magnesium", "mg")
        val ca = bioObj.flt("calciumMgDl", "calcium", "ca")
        val phos = bioObj.flt("phosphoreMgDl", "phosphorusMgDl", "phosphore")
        val uric = bioObj.flt("acideUriqueMgDl", "uricAcidMgDl", "acideUrique")

        val rawHb = bioObj.flt("hemoglobineGDl", "hemoglobine", "hb")
        val hb = rawHb?.let { if (it > 40f) it / 10f else it }
        val hte = bioObj.flt("hematocritePct", "hematocrite", "hte")
        val gb = bioObj.flt("leucocytesGL", "leucocytes", "gb", "wbc")
        val plaq = bioObj.flt("plaquettesGL", "plaquettes", "plaq")
        val inr = bioObj.flt("inr")
        val tp = bioObj.flt("tpSec", "tp")
        val tca = bioObj.flt("tcaSec", "tca", "aptt")
        val antiXa = bioObj.flt("antiXaUiMl", "antiXa", "anti-xa")
        val ddim = bioObj.flt("dDimeresNgMl", "dDimeres", "ddimeres")
        val fib = bioObj.flt("fibrinogeneGL", "fibrinogene")
        val at3 = bioObj.flt("antithrombinPercent", "antithrombine", "at3")
        val fv = bioObj.flt("factorVPercent", "facteurV")

        val crp = bioObj.flt("crpMgL", "crp")
        val vs = bioObj.flt("vsMmH", "vs")
        val pct = bioObj.flt("pctNgMl", "procalcitonine", "pct")
        val ferr = bioObj.flt("ferritineNgMl", "ferritine")
        val cst = bioObj.flt("cstPct", "cst", "tsat")
        val tsh = bioObj.flt("tshMiuL", "tsh")
        val t4l = bioObj.flt("t4lNgDl", "t4l", "freeT4")

        val rawGly = bioObj.flt("glycemieMgDl", "glycemie", "glucose")
        val glyMgDl = rawGly?.let {
            when {
                it < 4.5f -> (it * 100f)
                it in 4.5f..25f -> (it * 18f)
                else -> it
            }
        }
        val hba1c = bioObj.flt("hba1cPct", "hba1c")
        val ct = bioObj.flt("totalCholesterolMgDl", "cholesterolTotal", "ct")
        val ldl = bioObj.flt("ldlMgDl", "ldl")
        val hdl = bioObj.flt("hdlMgDl", "hdl")
        val tg = bioObj.flt("triglyceridesMgDl", "triglycerides", "tg")
        val lpa = bioObj.flt("lpaMgDl", "lpa")
        val apoB = bioObj.flt("apoBGdL", "apoB")
        val asat = bioObj.flt("asatUL", "asat", "ast", "tgo")
        val alat = bioObj.flt("alatUL", "alat", "alt", "tgp")
        val ggt = bioObj.flt("ggtUL", "ggt")
        val pal = bioObj.flt("alkalinePhosphataseUL", "pal", "phosphatasesAlcalines")
        val bili = bioObj.flt("bilirubineMgDl", "bilirubine")
        val alb = bioObj.flt("albumineGDl", "albumine")

        val lact = bioObj.flt("lactatesMmolL", "lactates", "lactate")
        val ph = bioObj.flt("ph", "arterialPh")
        val pao2 = bioObj.flt("pao2MmHg", "pao2")
        val paco2 = bioObj.flt("paco2MmHg", "paco2")
        val hco3 = bioObj.flt("hco3MmolL", "hco3", "bicarbonates")
        val be = bioObj.flt("baseExcessMmolL", "excesDeBase", "be")
        val sao2 = bioObj.flt("sao2Pct", "sao2", "spo2")
        val svo2 = bioObj.flt("svo2Percent", "svo2", "scvo2")

        val customLabs = bioObj.strList("autresAnalyses", "customLabs", "autres")

        val summary = mutableListOf<Pair<String, String>>()
        tropo?.let { summary.add("Troponine hs" to "$it ng/L") }
        tropoH3?.let { summary.add("Troponine H3" to "$it ng/L") }
        ntProBnp?.let { summary.add("NT-proBNP" to "$it pg/mL") }
        bnp?.let { summary.add("BNP" to "$it pg/mL") }
        cpk?.let { summary.add("CPK" to "${it.toInt()} U/L") }
        creatMgDl?.let { summary.add("Créatinine" to "$it mg/dL") }
        k?.let { summary.add("K+" to "$it mmol/L") }
        na?.let { summary.add("Na+" to "$it mmol/L") }
        cl?.let { summary.add("Cl-" to "$it mmol/L") }
        hb?.let { summary.add("Hb" to "$it g/dL") }
        gb?.let { summary.add("GB" to "$it G/L") }
        plaq?.let { summary.add("Plaquettes" to "$it G/L") }
        crp?.let { summary.add("CRP" to "$it mg/L") }
        inr?.let { summary.add("INR" to "$it") }
        antiXa?.let { summary.add("Anti-Xa" to "$it UI/mL") }
        ddim?.let { summary.add("D-Dimères" to "$it ng/mL") }
        glyMgDl?.let { summary.add("Glycémie" to "${it.toInt()} mg/dL") }
        hba1c?.let { summary.add("HbA1c" to "$it %") }
        ldl?.let { summary.add("LDL-C" to "$it mg/dL") }
        lpa?.let { summary.add("Lp(a)" to "$it mg/dL") }
        ggt?.let { summary.add("GGT" to "${it.toInt()} U/L") }
        lact?.let { summary.add("Lactates" to "$it mmol/L") }
        ph?.let { summary.add("pH" to "$it") }
        svo2?.let { summary.add("SvO2" to "${it.toInt()} %") }
        tsh?.let { summary.add("TSH" to "$it mUI/L") }
        ferr?.let { summary.add("Ferritine" to "$it ng/mL") }

        if (summary.isEmpty() && customLabs.isEmpty()) return null to emptyList()

        val entity = LabResultEntity(
            patientId = patientId,
            collectedAtEpochMillis = epochMillis,
            hsTroponinNgL = tropo,
            troponinH3NgL = tropoH3,
            ntProBnpPgMl = ntProBnp,
            bnpPgMl = bnp,
            ckMbNgMl = ckMb,
            cpkTotalUL = cpk,
            myoglobinNgMl = myo,
            ldhUL = ldh,
            serumCreatinineMgDl = creatMgDl,
            cystatinCMgL = cystC,
            bunMgDl = uree,
            potassiumMmolL = k,
            sodiumMmolL = na,
            chlorideMmolL = cl,
            bicarbonateVenousMmolL = ra,
            magnesiumMgDl = mg,
            calciumMgDl = ca,
            phosphorusMgDl = phos,
            uricAcidMgDl = uric,
            hemoglobinGDl = hb,
            hematocritPercent = hte,
            wbcKUl = gb,
            plateletsKUl = plaq,
            inr = inr,
            ptSeconds = tp,
            apttSeconds = tca,
            antiXaUiMl = antiXa,
            dDimerNgMl = ddim,
            fibrinogenGL = fib,
            antithrombinPercent = at3,
            factorVPercent = fv,
            crpMgL = crp,
            esrMmHr = vs,
            procalcitoninNgMl = pct,
            ferritinNgMl = ferr,
            transferrinSatPercent = cst,
            tshMiuL = tsh,
            freeT4NgDl = t4l,
            fastingGlucoseMgDl = glyMgDl,
            hba1cPercent = hba1c,
            totalCholesterolMgDl = ct,
            ldlCholesterolMgDl = ldl,
            hdlCholesterolMgDl = hdl,
            triglyceridesMgDl = tg,
            lpaMgDl = lpa,
            apoBGdL = apoB,
            astUL = asat,
            altUL = alat,
            ggtUL = ggt,
            alkalinePhosphataseUL = pal,
            totalBilirubinMgDl = bili,
            albuminGDl = alb,
            lactateMmolL = lact,
            arterialPh = ph,
            pao2MmHg = pao2,
            paco2MmHg = paco2,
            hco3MmolL = hco3,
            baseExcessMmolL = be,
            sao2Percent = sao2,
            svo2Percent = svo2,
            customLabs = customLabs
        )
        return entity to summary
    }

    private fun parseValvularSeverity(raw: String?): ValvularSeverity {
        val u = raw?.uppercase() ?: return ValvularSeverity.NONE
        return when {
            u.contains("SEV") || u.contains("SÉV") || u.contains("GRADE 4") || u.contains("GRADE IV") || u.contains("SERRE") || u.contains("SERRÉ") -> ValvularSeverity.SEVERE
            u.contains("MOD") || u.contains("MOY") || u.contains("GRADE 2") || u.contains("GRADE 3") || u.contains("GRADE II") -> ValvularSeverity.MODERATE
            u.contains("MILD") || u.contains("LEG") || u.contains("LÉG") || u.contains("MINIME") || u.contains("GRADE 1") || u.contains("GRADE I") -> ValvularSeverity.MILD
            u.contains("TRAC") -> ValvularSeverity.TRACE
            else -> ValvularSeverity.NONE
        }
    }

    private fun parseEchoFromJson(
        echoObj: JsonObject?,
        patientId: String,
        operator: String
    ): Pair<EchoReportEntity?, List<Pair<String, String>>> {
        if (echoObj == null) return null to emptyList()

        val fevg = echoObj.flt("fevgPct", "fevg", "lvefPercent", "lvef")
        val dtdvg = echoObj.flt("dtdvgMm", "dtdvg", "lveddMm")
        val dtsvg = echoObj.flt("dtsvgMm", "dtsvg", "lvesdMm")
        val siv = echoObj.flt("sivMm", "siv", "ivsdMm")
        val ppvg = echoObj.flt("ppvgMm", "ppvg", "lvpwdMm")
        val ea = echoObj.flt("eaRatio", "ea")
        val ee = echoObj.flt("eePrime", "eePrimeAverage")
        val vogi = echoObj.flt("vogiMlM2", "vogi", "lavi")
        val tapse = echoObj.flt("tapseMm", "tapse")
        val trVmax = echoObj.flt("trVmaxMs", "vmaxIt", "trVmax")
        val vci = echoObj.flt("vciMm", "vci", "ivc")
        val paps = echoObj.flt("papsMmHg", "paps")
        val gradAo = echoObj.flt("gradAoMoyenMmHg", "gradientAortique", "meanAorticGradientMmHg")
        val sva = echoObj.flt("svaCm2", "surfaceAortique", "aorticValveAreaCm2")
        val epanch = echoObj.flt("epanchementMm", "pericardialEffusionSizeMm") ?: 0f

        val rao = parseValvularSeverity(echoObj.str("rao", "aorticStenosis", "stenoseAortique"))
        val im = parseValvularSeverity(echoObj.str("im", "mitralRegurgitation", "insuffisanceMitrale"))
        val it = parseValvularSeverity(echoObj.str("it", "tricuspidRegurgitation", "insuffisanceTricuspide"))
        val tamponnade = echoObj.boolVal("tamponnade", "tamponade") ?: false
        val thrombus = echoObj.boolVal("thrombus") ?: false
        val vegetation = echoObj.boolVal("vegetation") ?: false
        val conclusion = echoObj.str("conclusion", "summaryConclusion", "synthese") ?: ""
        val custom = echoObj.strList("autresConstatations", "customFindings")

        val summary = mutableListOf<Pair<String, String>>()
        fevg?.let { summary.add("FEVG" to "${it.toInt()} %") }
        dtdvg?.let { summary.add("DTDVG" to "${it.toInt()} mm") }
        tapse?.let { summary.add("TAPSE" to "${it.toInt()} mm") }
        paps?.let { summary.add("PAPs" to "${it.toInt()} mmHg") }
        ee?.let { summary.add("E/e'" to "$it") }
        if (rao != ValvularSeverity.NONE) summary.add("RAo" to rao.label)
        if (im != ValvularSeverity.NONE) summary.add("IM" to im.label)
        if (it != ValvularSeverity.NONE) summary.add("IT" to it.label)
        if (conclusion.isNotBlank()) summary.add("Conclusion" to conclusion)

        if (fevg == null && conclusion.isBlank() && summary.isEmpty()) return null to emptyList()

        val modalityRaw = echoObj.str("modalite", "modality")?.uppercase() ?: "TTE"
        val modality = if (modalityRaw.contains("ETO") || modalityRaw.contains("TEE")) ExamModality.TEE else ExamModality.TTE

        val report = EchoReportEntity(
            patientId = patientId,
            examDateEpochMillis = System.currentTimeMillis(),
            modality = modality,
            operatorName = operator,
            acousticWindow = AcousticWindowQuality.GOOD,
            lveddMm = dtdvg ?: 52f,
            lvesdMm = dtsvg ?: 35f,
            ivsdMm = siv ?: 10f,
            lvpwdMm = ppvg ?: 10f,
            lvefPercent = fevg ?: 55f,
            lvefMethod = LvefMethod.SIMPSONS_BIPLANE,
            regionalWallMotion = mapOf(
                MyocardialTerritory.ANTERIOR to WallMotionScore.NORMOKINETIC,
                MyocardialTerritory.SEPTAL to WallMotionScore.NORMOKINETIC,
                MyocardialTerritory.INFERIOR to WallMotionScore.NORMOKINETIC,
                MyocardialTerritory.LATERAL to WallMotionScore.NORMOKINETIC,
                MyocardialTerritory.APICAL to WallMotionScore.NORMOKINETIC
            ),
            eaRatio = ea,
            eePrimeSeptal = null,
            eePrimeLateral = null,
            eePrimeAverage = ee,
            laviMlM2 = vogi,
            decelerationTimeMs = null,
            rvBasalDiameterMm = null,
            tapseMm = tapse,
            rvSPrimeCmS = null,
            rvFacPercent = null,
            trVmaxMs = trVmax,
            ivcDiameterMm = vci,
            ivcCollapsibilityGreater50 = true,
            estimatedRapMmHg = 3,
            estimatedPaspMmHg = paps,
            aorticStenosis = rao,
            mitralRegurgitation = im,
            tricuspidRegurgitation = it,
            meanAorticGradientMmHg = gradAo,
            aorticValveAreaCm2 = sva,
            pericardialEffusionSizeMm = epanch,
            tamponadePhysiologyPresent = tamponnade,
            intracardiacThrombusDetected = thrombus,
            vegetationDetected = vegetation,
            summaryConclusion = conclusion,
            customFindings = custom
        )
        return report to summary
    }

    private fun parseMedicationsFromJson(root: JsonObject): List<InpatientMedicationOrder> {
        val arr = (root["traitements"] as? JsonArray) ?: (root["medications"] as? JsonArray) ?: return emptyList()
        val orders = mutableListOf<InpatientMedicationOrder>()
        for (el in arr) {
            when (el) {
                is JsonObject -> {
                    val nom = el.str("nom", "drugName", "medicament") ?: continue
                    if (nom.equals("Nom du médicament", ignoreCase = true)) continue
                    val poso = el.str("posologie", "doseAndRoute", "dose") ?: "Selon protocole"
                    val matchedPreset = CardiologyFormulary.presets.firstOrNull {
                        it.drugName.contains(nom.take(6), ignoreCase = true) || nom.contains(it.drugName.take(6), ignoreCase = true)
                    }
                    orders.add(
                        InpatientMedicationOrder(
                            drugName = nom,
                            doseAndRoute = poso,
                            category = matchedPreset?.category ?: DrugClassCategory.OTHER_CUSTOM
                        )
                    )
                }
                is JsonPrimitive -> {
                    val line = el.content.trim()
                    if (line.isNotBlank() && !line.equals("Nom du médicament", ignoreCase = true)) {
                        orders.add(
                            InpatientMedicationOrder(
                                drugName = line,
                                doseAndRoute = "Prescrit sur compte-rendu",
                                category = DrugClassCategory.OTHER_CUSTOM
                            )
                        )
                    }
                }
                else -> {}
            }
        }
        return orders
    }

    /**
     * Engine 2: Direct French Medical Text NLP/Regex Parser (works on raw OCR, Google Lens, or Gemini Markdown text!)
     */
    private fun parseFromRawFrenchMedicalText(
        text: String,
        basePatient: PatientEntity,
        isExistingPatient: Boolean
    ): ExtractedClinicalBundle {
        // 1. Extract Patient Name using our multi-format French name extractor
        val extractedName = extractFrenchPatientNameFromText(text)

        // 2. Age & Sex (avoid matching "vit avec sa femme")
        val age = Regex("""(\d{2,3})\s*ans""", RegexOption.IGNORE_CASE).find(text)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val textWithoutWife = text.replace(Regex("""\b(sa|son)\s+femme\b""", RegexOption.IGNORE_CASE), " ")
        val isFemale = Regex("""\b(Mme|Madame|Mlle|Féminin|Patiente|Née\s+le)\b""", RegexOption.IGNORE_CASE).containsMatchIn(textWithoutWife) ||
            Regex("""Sexe\s*[:=]?\s*(?:F|Féminin)\b""", RegexOption.IGNORE_CASE).containsMatchIn(textWithoutWife)
        val isMale = Regex("""\b(M\.|Monsieur|Masculin|Patient\s+de|Né\s+le)\b""", RegexOption.IGNORE_CASE).containsMatchIn(textWithoutWife) ||
            Regex("""Sexe\s*[:=]?\s*(?:M|H|Masculin)\b""", RegexOption.IGNORE_CASE).containsMatchIn(textWithoutWife)
        val sex = when {
            isFemale && !isMale -> BiologicalSex.FEMALE
            isMale -> BiologicalSex.MALE
            else -> basePatient.sex
        }

        // 3. Weight, Room, Bed, Vitals
        val weight = Regex("""(?:Poids\s*[:=]?\s*)?(\d{2,3}(?:[.,]\d)?)\s*kg\b""", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.getOrNull(1)?.replace(",", ".")?.toFloatOrNull() ?: basePatient.weightKg
        val room = Regex("""(?:Chambre|Secteur|Unité|Salle)\s*[:\-]?\s*([A-Za-z0-9\-]+)""", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.getOrNull(1) ?: basePatient.roomNumber
        val bed = Regex("""Lit\s*[:\-]?\s*([A-Za-z0-9\-]+)""", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.getOrNull(1)?.let { "Lit $it" } ?: basePatient.bedNumber

        val bpMatch = Regex("""(?:PA|TA|Tension|Pression\s*artérielle)\s*[:=]?\s*(\d{2,3})\s*/\s*(\d{2,3})""", RegexOption.IGNORE_CASE).find(text)
        val sbp = bpMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: basePatient.admissionSystolicBpMmHg
        val dbp = bpMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: basePatient.admissionDiastolicBpMmHg
        val hr = Regex("""(?:FC|Pouls|Fréquence\s*cardiaque)\s*[:=]?\s*(\d{2,3})\s*(?:bpm|/min)?""", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: basePatient.admissionHeartRateBpm

        // 4. Diagnoses & Comorbidities
        val explicitDxBlock = Regex("""(?:Diagnostic(?:s)?(?:\s*principal|\s*retenu)?|Motif\s*d'hospitalisation|Motif\s*d'admission|Conclusion\s*clinique)\s*[:\-]\s*([^\n\r]+)""", RegexOption.IGNORE_CASE)
            .findAll(text).mapNotNull { it.groupValues.getOrNull(1)?.trim() }.toList()
        val (matchedDx, customDx) = matchFrenchDiagnoses(explicitDxBlock, text)
        val (matchedComorb, customComorb) = matchFrenchComorbidities(emptyList(), text)

        val status = when {
            text.contains("USIC", ignoreCase = true) || text.contains("STEMI", ignoreCase = true) ||
                text.contains("SCA ST+", ignoreCase = true) || text.contains("choc", ignoreCase = true) -> PatientWardStatus.CRITICAL
            text.contains("coronarographie", ignoreCase = true) -> PatientWardStatus.PRE_CATH
            else -> basePatient.status
        }

        // 5. Extract French Lab Values via Regex
        fun findNum(pattern: String): Float? =
            Regex(pattern, RegexOption.IGNORE_CASE).find(text)?.groupValues?.getOrNull(1)?.replace(",", ".")?.toFloatOrNull()

        val tropo = findNum("""Troponine(?:\s*hs|\s*us|\s*Ic|\s*T)?\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val ntProBnp = findNum("""NT[\-\s]?proBNP\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val bnp = findNum("""\bBNP\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val cpk = findNum("""\b(?:CPK|CK\s*Totale)\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val rawCreat = findNum("""Cr[ée]atinine(?:mie)?\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val creatMgDl = rawCreat?.let { if (it > 20f) ((it / 88.4f) * 100f).toInt() / 100f else it }
        val uree = findNum("""Ur[ée]e\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val k = findNum("""(?:Potassium|Kali[ée]mie|\bK\+?)\s*[:=]?\s*(\d(?:[.,]\d+)?)""")
        val na = findNum("""(?:Sodium|Natr[ée]mie|\bNa\+?)\s*[:=]?\s*(\d{3}(?:[.,]\d+)?)""")
        val cl = findNum("""(?:Chlore|Chlor[ée]mie|\bCl\-?)\s*[:=]?\s*(\d{2,3}(?:[.,]\d+)?)""")
        val rawHb = findNum("""(?:H[ée]moglobine|\bHb)\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val hb = rawHb?.let { if (it > 40f) it / 10f else it }
        val gb = findNum("""(?:Leucocytes|Globules\s*blancs|\bGB)\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val plaq = findNum("""Plaquettes\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val crp = findNum("""\bCRP\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val inr = findNum("""\bINR\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val antiXa = findNum("""Anti[\-\s]?Xa\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val ddim = findNum("""D[\-\s]?Dim[èe]res\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val rawGly = findNum("""Glyc[ée]mie\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val glyMgDl = rawGly?.let { if (it < 4.5f) it * 100f else if (it < 25f) it * 18f else it }
        val hba1c = findNum("""HbA1c\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val ldl = findNum("""\bLDL(?:\-C)?\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val lpa = findNum("""\bLp\(a\)\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val ggt = findNum("""\bGGT\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val lact = findNum("""Lactates?\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val ph = findNum("""\bpH\s*[:=]?\s*(7[.,]\d{2})""")
        val svo2 = findNum("""\b(?:SvO2|ScvO2)\s*[:=]?\s*(\d{2}(?:[.,]\d+)?)""")
        val tsh = findNum("""\bTSH\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")
        val ferr = findNum("""Ferritine\s*[:=]?\s*(\d+(?:[.,]\d+)?)""")

        val labSummary = mutableListOf<Pair<String, String>>()
        tropo?.let { labSummary.add("Troponine hs" to "$it ng/L") }
        ntProBnp?.let { labSummary.add("NT-proBNP" to "$it pg/mL") }
        bnp?.let { labSummary.add("BNP" to "$it pg/mL") }
        cpk?.let { labSummary.add("CPK" to "${it.toInt()} U/L") }
        creatMgDl?.let { labSummary.add("Créatinine" to "$it mg/dL") }
        k?.let { labSummary.add("K+" to "$it mmol/L") }
        na?.let { labSummary.add("Na+" to "$it mmol/L") }
        cl?.let { labSummary.add("Cl-" to "$it mmol/L") }
        hb?.let { labSummary.add("Hb" to "$it g/dL") }
        gb?.let { labSummary.add("GB" to "$it G/L") }
        plaq?.let { labSummary.add("Plaquettes" to "$it G/L") }
        crp?.let { labSummary.add("CRP" to "$it mg/L") }
        inr?.let { labSummary.add("INR" to "$it") }
        antiXa?.let { labSummary.add("Anti-Xa" to "$it UI/mL") }
        ddim?.let { labSummary.add("D-Dimères" to "$it ng/mL") }
        glyMgDl?.let { labSummary.add("Glycémie" to "${it.toInt()} mg/dL") }
        hba1c?.let { labSummary.add("HbA1c" to "$it %") }
        ldl?.let { labSummary.add("LDL-C" to "$it mg/dL") }
        lpa?.let { labSummary.add("Lp(a)" to "$it mg/dL") }
        ggt?.let { labSummary.add("GGT" to "${it.toInt()} U/L") }
        lact?.let { labSummary.add("Lactates" to "$it mmol/L") }
        ph?.let { labSummary.add("pH" to "$it") }
        svo2?.let { labSummary.add("SvO2" to "${it.toInt()} %") }

        val updatedPatient = basePatient.copy(
            nameOrInitials = if (!extractedName.isNullOrBlank()) extractedName else basePatient.nameOrInitials,
            age = age ?: basePatient.age,
            sex = sex,
            weightKg = weight,
            roomNumber = room,
            bedNumber = bed,
            status = status,
            primaryDiagnoses = (basePatient.primaryDiagnoses + matchedDx).distinct(),
            customDiagnoses = (basePatient.customDiagnoses + customDx).distinct(),
            comorbidities = (basePatient.comorbidities + matchedComorb).distinct(),
            customComorbidities = (basePatient.customComorbidities + customComorb).distinct(),
            hpiNarrative = text.take(700),
            admissionHeartRateBpm = hr,
            admissionSystolicBpMmHg = sbp,
            admissionDiastolicBpMmHg = dbp
        )

        val labExactEpoch = extractLabExactDateEpoch(text)
        val labEntity = if (labSummary.isNotEmpty()) {
            LabResultEntity(
                patientId = updatedPatient.patientId,
                collectedAtEpochMillis = labExactEpoch,
                hsTroponinNgL = tropo,
                ntProBnpPgMl = ntProBnp,
                bnpPgMl = bnp,
                cpkTotalUL = cpk,
                serumCreatinineMgDl = creatMgDl,
                bunMgDl = uree,
                potassiumMmolL = k,
                sodiumMmolL = na,
                chlorideMmolL = cl,
                hemoglobinGDl = hb,
                wbcKUl = gb,
                plateletsKUl = plaq,
                crpMgL = crp,
                inr = inr,
                antiXaUiMl = antiXa,
                dDimerNgMl = ddim,
                fastingGlucoseMgDl = glyMgDl,
                hba1cPercent = hba1c,
                ldlCholesterolMgDl = ldl,
                lpaMgDl = lpa,
                ggtUL = ggt,
                lactateMmolL = lact,
                arterialPh = ph,
                svo2Percent = svo2,
                tshMiuL = tsh,
                ferritinNgMl = ferr
            )
        } else null

        // 6. Extract Echo via Regex
        val fevg = findNum("""(?:FEVG|Fraction\s*d'[ée]jection)\s*(?:estim[ée]e\s*à|à|:|=)?\s*(\d{2})\s*%""")
        val dtdvg = findNum("""DTDVG\s*[:=]?\s*(\d{2}(?:[.,]\d)?)""")
        val tapse = findNum("""TAPSE\s*[:=]?\s*(\d{2}(?:[.,]\d)?)""")
        val paps = findNum("""PAPs\s*[:=]?\s*(\d{2}(?:[.,]\d)?)""")
        val ee = findNum("""E/e'\s*[:=]?\s*(\d{1,2}(?:[.,]\d)?)""")
        val echoSummary = mutableListOf<Pair<String, String>>()
        fevg?.let { echoSummary.add("FEVG" to "${it.toInt()} %") }
        dtdvg?.let { echoSummary.add("DTDVG" to "${it.toInt()} mm") }
        tapse?.let { echoSummary.add("TAPSE" to "${it.toInt()} mm") }
        paps?.let { echoSummary.add("PAPs" to "${it.toInt()} mmHg") }
        ee?.let { echoSummary.add("E/e'" to "$it") }

        val echoEntity = if (echoSummary.isNotEmpty()) {
            EchoReportEntity(
                patientId = updatedPatient.patientId,
                examDateEpochMillis = System.currentTimeMillis(),
                modality = ExamModality.TTE,
                operatorName = updatedPatient.attendingPhysician,
                acousticWindow = AcousticWindowQuality.GOOD,
                lveddMm = dtdvg ?: 52f,
                lvesdMm = 36f,
                ivsdMm = 10f,
                lvpwdMm = 10f,
                lvefPercent = fevg ?: 50f,
                lvefMethod = LvefMethod.SIMPSONS_BIPLANE,
                regionalWallMotion = mapOf(
                    MyocardialTerritory.ANTERIOR to WallMotionScore.NORMOKINETIC,
                    MyocardialTerritory.SEPTAL to WallMotionScore.NORMOKINETIC,
                    MyocardialTerritory.INFERIOR to WallMotionScore.NORMOKINETIC,
                    MyocardialTerritory.LATERAL to WallMotionScore.NORMOKINETIC,
                    MyocardialTerritory.APICAL to WallMotionScore.NORMOKINETIC
                ),
                eaRatio = null,
                eePrimeSeptal = null,
                eePrimeLateral = null,
                eePrimeAverage = ee,
                laviMlM2 = null,
                decelerationTimeMs = null,
                rvBasalDiameterMm = null,
                tapseMm = tapse,
                rvSPrimeCmS = null,
                rvFacPercent = null,
                trVmaxMs = null,
                ivcDiameterMm = null,
                estimatedRapMmHg = 3,
                estimatedPaspMmHg = paps,
                summaryConclusion = "Extrait automatiquement du compte-rendu français."
            )
        } else null

        // 7. Extract Medications matching French catalog
        val detectedMeds = mutableListOf<InpatientMedicationOrder>()
        val drugKeywords = listOf(
            "Kardégic" to ("Aspirine (Kardégic)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Aspirine" to ("Aspirine (Kardégic)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Brilique" to ("Ticagrélor (Brilique)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Ticagrélor" to ("Ticagrélor (Brilique)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Plavix" to ("Clopidogrel (Plavix)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Clopidogrel" to ("Clopidogrel (Plavix)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Efient" to ("Prasugrel (Efient)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Lovenox" to ("Énoxaparine (Lovenox)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Énoxaparine" to ("Énoxaparine (Lovenox)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Eliquis" to ("Apixaban (Eliquis)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Apixaban" to ("Apixaban (Eliquis)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Xarelto" to ("Rivaroxaban (Xarelto)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Rivaroxaban" to ("Rivaroxaban (Xarelto)" to DrugClassCategory.ANTICOAGULANT_ANTIPLATELET),
            "Cordarone" to ("Amiodarone (Cordarone)" to DrugClassCategory.ANTIARRHYTHMIC),
            "Amiodarone" to ("Amiodarone (Cordarone)" to DrugClassCategory.ANTIARRHYTHMIC),
            "Bisoprolol" to ("Bisoprolol (Cardensiel)" to DrugClassCategory.BETA_BLOCKER),
            "Nébivolol" to ("Nébivolol (Témerit)" to DrugClassCategory.BETA_BLOCKER),
            "Carvédilol" to ("Carvédilol (Kredex)" to DrugClassCategory.BETA_BLOCKER),
            "Entresto" to ("Sacubitril/Valsartan (Entresto)" to DrugClassCategory.RAAS_INHIBITOR),
            "Sacubitril" to ("Sacubitril/Valsartan (Entresto)" to DrugClassCategory.RAAS_INHIBITOR),
            "Ramipril" to ("Ramipril (Triatec)" to DrugClassCategory.RAAS_INHIBITOR),
            "Périndopril" to ("Périndopril (Coversyl)" to DrugClassCategory.RAAS_INHIBITOR),
            "Coversyl" to ("Périndopril (Coversyl)" to DrugClassCategory.RAAS_INHIBITOR),
            "Lasilix" to ("Furosémide (Lasilix)" to DrugClassCategory.LOOP_DIURETIC),
            "Furosémide" to ("Furosémide (Lasilix)" to DrugClassCategory.LOOP_DIURETIC),
            "Spironolactone" to ("Spironolactone (Aldactone)" to DrugClassCategory.MRA),
            "Aldactone" to ("Spironolactone (Aldactone)" to DrugClassCategory.MRA),
            "Éplérénone" to ("Éplérénone (Inspra)" to DrugClassCategory.MRA),
            "Dapagliflozine" to ("Dapagliflozine (Forxiga)" to DrugClassCategory.SGLT2_INHIBITOR),
            "Forxiga" to ("Dapagliflozine (Forxiga)" to DrugClassCategory.SGLT2_INHIBITOR),
            "Empagliflozine" to ("Empagliflozine (Jardiance)" to DrugClassCategory.SGLT2_INHIBITOR),
            "Jardiance" to ("Empagliflozine (Jardiance)" to DrugClassCategory.SGLT2_INHIBITOR),
            "Atorvastatine" to ("Atorvastatine (Tahor)" to DrugClassCategory.STATIN_LIPID),
            "Tahor" to ("Atorvastatine (Tahor)" to DrugClassCategory.STATIN_LIPID),
            "Rosuvastatine" to ("Rosuvastatine (Crestor)" to DrugClassCategory.STATIN_LIPID),
            "Crestor" to ("Rosuvastatine (Crestor)" to DrugClassCategory.STATIN_LIPID),
            "Dobutamine" to ("Dobutamine IVSE" to DrugClassCategory.INOTROPE_VASOPRESSOR),
            "Noradrénaline" to ("Noradrénaline IVSE" to DrugClassCategory.INOTROPE_VASOPRESSOR)
        )
        val seenDrugs = mutableSetOf<String>()
        for ((kw, pair) in drugKeywords) {
            val (canonicalName, cat) = pair
            if (canonicalName !in seenDrugs && text.contains(kw, ignoreCase = true)) {
                seenDrugs.add(canonicalName)
                val doseMatch = Regex("""$kw[^\n\r,;]{0,35}?(\d+(?:[.,]\d+)?\s*(?:mg|g|UI|µg)(?:\s*[/x]\s*\d*\s*(?:j|h|24h|min))?)""", RegexOption.IGNORE_CASE).find(text)
                val doseStr = doseMatch?.groupValues?.getOrNull(1) ?: "Selon protocole du service"
                detectedMeds.add(
                    InpatientMedicationOrder(
                        drugName = canonicalName,
                        doseAndRoute = doseStr,
                        category = cat
                    )
                )
            }
        }

        // 8. Extract ECG lines from free French text if present
        val rawEcgLines = text.lines().map { it.trim() }.filter { l ->
            val low = l.lowercase()
            low.startsWith("ecg") || low.startsWith("électrocardiogramme") || low.startsWith("electrocardiogramme") ||
                low.contains("rythme sinusal") || low.contains("fibrillation atriale") || low.contains("acfa") ||
                low.contains("sus-décalage") || low.contains("sous-décalage") || low.contains("bloc de branche") ||
                low.contains("bav ")
        }
        val extractedFreeTextEcg = rawEcgLines.firstOrNull()?.replace(Regex("^(?i)(?:électrocardiogramme|electrocardiogramme|ecg)\\s*[:\\-]?\\s*"), "")?.trim()

        val finalPatient = if (!extractedFreeTextEcg.isNullOrBlank()) {
            val existingFn = updatedPatient.customFunctionalNote.trim()
            updatedPatient.copy(
                customFunctionalNote = if (existingFn.isBlank()) "[ECG Admission] : $extractedFreeTextEcg" else "$existingFn | [ECG Admission] : $extractedFreeTextEcg"
            )
        } else updatedPatient

        val finalObjective = buildString {
            append("PA $sbp/$dbp mmHg, FC $hr bpm")
            if (!extractedFreeTextEcg.isNullOrBlank()) {
                append("\n[ECG Admission] : $extractedFreeTextEcg")
            }
        }

        return ExtractedClinicalBundle(
            patient = finalPatient,
            hasExtractedPatientInfo = true,
            labResult = labEntity,
            extractedLabItems = labSummary,
            echoReport = echoEntity,
            extractedEchoItems = echoSummary,
            medications = detectedMeds,
            soapSubjective = finalPatient.chestPainCharacteristics,
            soapObjective = finalObjective,
            soapAssessment = text.take(500),
            soapPlan = "Surveillance clinique, biologique et échocardiographique.",
            todos = emptyList()
        )
    }

    /**
     * Removes French negated clauses, differential-diagnosis exclusions, and JSON false booleans
     * so that phrases like "pas de péricardite ni d'OAP", "embolie pulmonaire éliminée",
     * "HTA : non", or "artère circonflexe" (containing "irc") never cause false-positive matches.
     */
    private fun stripFrenchNegationsAndExclusions(raw: String): String {
        val clauses = raw.lowercase().split(Regex("""[.;\n\r]+"""))
        val positiveClauses = clauses.mapNotNull { clause ->
            val trimmed = clause.trim()
            if (trimmed.isEmpty()) return@mapNotNull null

            // Drop JSON false/none lines
            if (Regex(""""[a-z0-9_]+"\s*:\s*(?:false|null|"none"|"aucun")""").containsMatchIn(trimmed)) {
                return@mapNotNull null
            }

            // Drop entire clause if it is a "diagnostics à éliminer / diagnostic différentiel" line
            if (Regex("""(?:diagnostic\s+diff[ée]rentiel|[àa]\s+[ée]liminer|hypoth[èe]se\s+[ée]cart[ée]e)""").containsMatchIn(trimmed)) {
                return@mapNotNull null
            }

            // Within a clause, remove any sub-phrase starting with a French negation up to the end of the clause
            var cleaned = trimmed
                .replace(
                    Regex(
                        """(?:\bpas\s+de\b|\bpas\s+d'|\babsence\s+de\b|\babsence\s+d'|\bsans\b|\baucun(?:e)?\b|\bni\b|\bnon\s+compliqu[ée]e?\s+de\b|\bexclut?\b|\b[ée]limine\b|\binfirme\b)[^,;:\n\r]*"""
                    ),
                    " "
                )
                // Also remove post-positioned negations like "péricardite : non", "tamponnade éliminée", "embolie pulmonaire exclue"
                .replace(
                    Regex(
                        """\b[a-zàâäéèêëîïôöùûüç\s\-]{3,35}?(?::\s*(?:non|0|absent[e]?|n[ée]gatif|aucun[e]?)|\s+(?:[ée]limin[ée]e?s?|exclue?s?|écart[ée]e?s?|absente?s?|n[ée]gative?s?))\b"""
                    ),
                    " "
                )

            cleaned.takeIf { it.isNotBlank() }
        }
        return positiveClauses.joinToString(" ; ")
    }

    private fun matchFrenchDiagnoses(
        explicitList: List<String>,
        fullText: String
    ): Pair<List<PrimaryCardiologyDiagnosis>, List<String>> {
        // If explicit diagnosis strings were extracted (from JSON or "Diagnostic :" header),
        // prioritize them so incidental mentions in Echo/History don't pollute the diagnosis list.
        val sourceText = if (explicitList.isNotEmpty()) {
            explicitList.joinToString(" ; ")
        } else {
            fullText
        }
        val combinedText = stripFrenchNegationsAndExclusions(sourceText)
        val matched = mutableListOf<PrimaryCardiologyDiagnosis>()

        val hasNstemi = Regex("""\b(nstemi|sca\s*st\-|idm\s*st\-)\b""").containsMatchIn(combinedText) ||
            combinedText.contains("sans sus-décalage") ||
            combinedText.contains("sans sus décalage")

        val textWithoutSansSus = combinedText
            .replace("sans sus-décalage", " ")
            .replace("sans sus décalage", " ")

        if (Regex("""\b(stemi|sca\s*st\+|idm\s*st\+|infarctus\s+du\s+myocarde\s+aigu)\b""").containsMatchIn(textWithoutSansSus) ||
            textWithoutSansSus.contains("sus-décalage du segment st") ||
            textWithoutSansSus.contains("sus-décalage st")
        ) {
            matched.add(PrimaryCardiologyDiagnosis.STEMI)
        }
        if (hasNstemi) {
            matched.add(PrimaryCardiologyDiagnosis.NSTEMI)
        }
        if (combinedText.contains("angor instable") || combinedText.contains("angine de poitrine instable")) {
            matched.add(PrimaryCardiologyDiagnosis.UNSTABLE_ANGINA)
        }
        if (Regex("""\b(oap|adhf)\b""").containsMatchIn(combinedText) ||
            combinedText.contains("insuffisance cardiaque aigu") ||
            combinedText.contains("insuffisance cardiaque décompens") ||
            combinedText.contains("décompensation cardiaque") ||
            combinedText.contains("œdème aigu du poumon") ||
            combinedText.contains("oedème aigu du poumon")
        ) {
            matched.add(PrimaryCardiologyDiagnosis.ADHF)
        }
        if (combinedText.contains("valvulopathie décompensée") ||
            combinedText.contains("rétrécissement aortique serré") ||
            combinedText.contains("sténose aortique serrée") ||
            combinedText.contains("insuffisance mitrale sévère") ||
            Regex("""\b(rac\s+serr[ée]|rao\s+serr[ée])\b""").containsMatchIn(combinedText)
        ) {
            matched.add(PrimaryCardiologyDiagnosis.VALVULAR_DECOMPENSATED)
        }
        if (combinedText.contains("fibrillation atriale") ||
            combinedText.contains("fibrillation auriculaire") ||
            Regex("""\b(acfa|fa\s+rapide|fa\s+paroxystique|fa\s+permanente)\b""").containsMatchIn(combinedText)
        ) {
            matched.add(PrimaryCardiologyDiagnosis.AF_RVR)
        }
        if (combinedText.contains("bav complet") ||
            Regex("""\b(bav\s*3|bav\s*iii|bav\s+de\s+haut\s+degr[ée])\b""").containsMatchIn(combinedText) ||
            combinedText.contains("bloc auriculo-ventriculaire complet")
        ) {
            matched.add(PrimaryCardiologyDiagnosis.COMPLETE_HEART_BLOCK)
        }
        if (Regex("""\bmyocardite\b""").containsMatchIn(combinedText)) {
            matched.add(PrimaryCardiologyDiagnosis.MYOCARDITIS)
        }
        if (Regex("""\b(p[ée]ricardite|tamponnade)\b""").containsMatchIn(combinedText)) {
            matched.add(PrimaryCardiologyDiagnosis.PERICARDITIS)
        }
        if (Regex("""\bendocardite\b""").containsMatchIn(combinedText)) {
            matched.add(PrimaryCardiologyDiagnosis.INFECTIVE_ENDOCARDITIS)
        }
        if (Regex("""\bembolie\s+pulmonaire\b""").containsMatchIn(combinedText)) {
            matched.add(PrimaryCardiologyDiagnosis.PULMONARY_EMBOLISM)
        }

        val custom = explicitList.filter { item ->
            item.length in 3..70 && matched.none { it.displayName.equals(item, ignoreCase = true) }
        }
        return matched.distinct() to custom.distinct()
    }

    private fun matchFrenchComorbidities(
        explicitList: List<String>,
        fullText: String
    ): Pair<List<Comorbidity>, List<String>> {
        val sourceText = if (explicitList.isNotEmpty()) {
            explicitList.joinToString(" ; ")
        } else {
            fullText
        }
        val combined = stripFrenchNegationsAndExclusions(sourceText)
        val matched = mutableListOf<Comorbidity>()

        // Use strict word boundaries (\b) so "hta" never matches "ophtalmologie",
        // "ait" never matches "traitement"/"était", and "irc" never matches "circonflexe"!
        if (Regex("""\b(hta|hypertension\s+art[ée]rielle)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.HYPERTENSION)
        }
        if (Regex("""\b(diab[èe]te|dt2|dnid|did)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.T2DM)
        }
        if (Regex("""\b(dyslipid[ée]mie|hypercholest[ée]rol[ée]mie)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.DYSLIPIDEMIA)
        }

        val isExSmoker = Regex("""\b(tabagisme\s+sevr[ée]|ex[\-\s]fumeur|ancien\s+fumeur|tabac\s+sevr[ée])\b""").containsMatchIn(combined)
        val isNonSmoker = Regex("""\b(non[\-\s]fumeur|jamais\s+fum[ée]|tabac\s*:\s*non|tabac\s*:\s*0)\b""").containsMatchIn(combined)
        if (isExSmoker) {
            matched.add(Comorbidity.EX_SMOKER)
        } else if (!isNonSmoker && Regex("""\b(tabagisme\s+actif|fumeur\s+actif|tabac\s+actif)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.ACTIVE_SMOKER)
        }

        if (Regex("""\b(avc|ait|accident\s+vasculaire\s+c[ée]r[ée]bral|accident\s+isch[ée]mique\s+transitoire)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.PRIOR_STROKE_TIA)
        }
        if (Regex("""\b(aomi|art[ée]riopathie\s+oblit[ée]rante)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.PAD)
        }
        if (Regex("""\b(atcd\s+d'?idm|ant[ée]c[ée]dent\s+d'?infarctus|pontage\s+aorto[\-\s]coronarien|pac|coronarien\s+connu|angioplastie\s+ancienne)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.PRIOR_MI_PCI_CABG)
        }
        if (Regex("""\b(irc|insuffisance\s+r[ée]nale\s+chronique|maladie\s+r[ée]nale\s+chronique)\b""").containsMatchIn(combined)) {
            matched.add(Comorbidity.CKD_STAGE_3A)
        }

        val custom = explicitList.filter { it.length in 3..60 }
        return matched.distinct() to custom.distinct()
    }

    val sampleFrenchDocuments: List<Pair<String, String>> = listOf(
        "Exemple 1 : Admission Cardiologie (SCA ST+)" to """
```json
{
  "patient": {
    "nom": "M. Jean-Pierre LAMBERT",
    "age": 62,
    "sexe": "H",
    "poidsKg": 82.0,
    "chambre": "Salle-03",
    "lit": "Lit 1",
    "medecin": "Dr. Messal",
    "statut": "CRITICAL",
    "diagnostics": ["SCA ST+ (STEMI)", "Dysfonction VG ischémique"],
    "comorbidites": ["HTA", "Diabète de Type 2", "Tabagisme Actif"],
    "douleurThoracique": "Douleur thoracique rétrosternale constrictive intense (EVA 8/10) depuis 2h avec sus-décalage ST en V1-V4",
    "histoireMaladie": "Patient de 62 ans admis en Cardiologie via SAMU pour SCA ST+ antérieur étendu à H2 du début de la douleur. Angioplastie primaire de l'IVA proximale avec pose d'un stent actif.",
    "fcBpm": 94,
    "pasMmHg": 118,
    "padMmHg": 74,
    "nyha": 2,
    "killip": 2
  },
  "biologie": {
    "troponineNgL": 1480.0,
    "ntProBnpPgMl": 1920.0,
    "creatinineMgDl": 1.18,
    "potassiumMmolL": 4.1,
    "sodiumMmolL": 138.0,
    "hemoglobineGDl": 14.2,
    "leucocytesGL": 11.4,
    "plaquettesGL": 260.0,
    "crpMgL": 24.0,
    "glycemieMgDl": 165.0,
    "hba1cPct": 7.6,
    "ldlMgDl": 148.0,
    "lactatesMmolL": 1.8,
    "ph": 7.39
  },
  "echographie": {
    "modalite": "TTE",
    "fevgPct": 42.0,
    "dtdvgMm": 55.0,
    "dtsvgMm": 41.0,
    "sivMm": 11.0,
    "ppvgMm": 10.0,
    "eaRatio": 0.9,
    "eePrime": 13.5,
    "vogiMlM2": 37.0,
    "tapseMm": 21.0,
    "papsMmHg": 36.0,
    "rao": "NONE",
    "im": "MILD",
    "it": "TRACE",
    "epanchementMm": 0.0,
    "tamponnade": false,
    "thrombus": false,
    "conclusion": "FEVG évaluée à 42% (Simpson Biplan) avec akinésie septo-apicale et antérieure. Pressions de remplissage modérément élevées (E/e' = 13.5). Fonction VD conservée (TAPSE 21 mm)."
  },
  "traitements": [
    {"nom": "Aspirine (Kardégic)", "posologie": "75 mg PO 1x/j"},
    {"nom": "Ticagrélor (Brilique)", "posologie": "90 mg PO 2x/j"},
    {"nom": "Bisoprolol (Cardensiel)", "posologie": "2.5 mg PO 1x/j"},
    {"nom": "Ramipril (Triatec)", "posologie": "2.5 mg PO 1x/j"},
    {"nom": "Atorvastatine (Tahor)", "posologie": "80 mg PO le soir"},
    {"nom": "Dapagliflozine (Forxiga)", "posologie": "10 mg PO 1x/j"}
  ],
  "consignes": [
    "Contrôle Troponine hs, Créatinine et Kaliémie à H6",
    "Surveillance du point de ponction radial droit"
  ]
}
```
        """.trimIndent(),
        "Exemple 2 : Texte Brut Français (OAP + FA)" to """
COMPTE-RENDU D'ADMISSION EN CARDIOLOGIE
NOM : MANSOURI   PRÉNOM : Fatima
Âge : 74 ans • Sexe : F • Poids : 68 kg
Chambre : C-204 • Lit 2
Motif d'hospitalisation : Insuffisance cardiaque aiguë (OAP) sur passage en Fibrillation Atriale rapide (ACFA) et rétrécissement aortique modéré.
Antécédents : HTA, Diabète de type 2, Insuffisance rénale chronique modérée.
Constantes à l'entrée : PA 148/88 mmHg, FC 128 bpm irrégulière, SpO2 93%.

BILAN BIOLOGIQUE :
Troponine hs : 46 ng/L
NT-proBNP : 6450 pg/mL
Créatinine : 132 µmol/L
Urée : 58 mg/dL
Kaliémie : 3.7 mmol/L
Natrémie : 136 mmol/L
Hémoglobine : 11.8 g/dL
Leucocytes : 7.9 G/L
Plaquettes : 215 G/L
CRP : 14 mg/L
INR : 1.1
TSH : 2.1 mUI/L
Ferritine : 45 ng/mL
Glycémie : 1.38 g/L
HbA1c : 7.1 %
LDL : 92 mg/dL
Lactates : 1.5 mmol/L
pH : 7.42

ÉCHOCARDIOGRAPHIE (ETT) :
FEVG estimée à 48 %
DTDVG : 54 mm
TAPSE : 19 mm
PAPs : 48 mmHg
E/e' : 16.2

TRAITEMENT :
Lasilix 80 mg IVSE par 24h
Apixaban 5 mg 2x/j
Bisoprolol 5 mg 1x/j
Cordarone 200 mg 1x/j
Forxiga 10 mg 1x/j
        """.trimIndent()
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GeminiDocumentExtractorScreen(
    existingPatients: List<PatientEntity>,
    preselectedPatient: PatientEntity? = null,
    initialPhotoFile: File? = null,
    initialPhotoFiles: List<File> = emptyList(),
    initialSharedText: String? = null,
    onBack: (() -> Unit)? = null,
    onApplyExtractedBundle: (
        bundle: ExtractedClinicalBundle,
        isNewPatient: Boolean,
        attachedPhotos: List<File>,
        photoCategory: String
    ) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var targetModeNewPatient by remember(preselectedPatient) {
        mutableStateOf(preselectedPatient == null)
    }
    var selectedExistingPatient by remember(preselectedPatient, existingPatients) {
        mutableStateOf(preselectedPatient ?: existingPatients.firstOrNull())
    }
    var targetPhotoCategory by remember { mutableStateOf(MedicalPhotoStorage.CATEGORY_DOC_PHOTO) }

    val attachedPhotos = remember {
        mutableStateListOf<File>().apply {
            if (initialPhotoFile != null && initialPhotoFile.exists()) add(initialPhotoFile)
            initialPhotoFiles.filter { it.exists() }.forEach { f ->
                if (none { it.absolutePath == f.absolutePath }) add(f)
            }
        }
    }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    var rawInputText by remember { mutableStateOf(initialSharedText.orEmpty()) }
    var statusFeedback by remember { mutableStateOf<String?>(null) }
    var previewBundle by remember { mutableStateOf<ExtractedClinicalBundle?>(null) }

    // Editable overrides in preview
    var overrideName by remember { mutableStateOf("") }
    var overrideAge by remember { mutableStateOf("") }
    var overrideRoom by remember { mutableStateOf("") }
    var overrideBed by remember { mutableStateOf("") }
    var overrideExtraDx by remember { mutableStateOf("") }
    var includeLabs by remember { mutableStateOf(true) }
    var includeEcho by remember { mutableStateOf(true) }
    var includeMeds by remember { mutableStateOf(true) }
    var includeNote by remember { mutableStateOf(true) }
    var amberFieldsVerified by remember { mutableStateOf(false) }

    fun triggerParse(input: String) {
        val effectiveInput = input.trim()
        if (effectiveInput.isBlank()) return
        val base = if (targetModeNewPatient) null else selectedExistingPatient
        val bundle = GeminiFrenchClinicalExtractor.parseClinicalInput(
            rawText = effectiveInput,
            existingPatient = base
        )
        previewBundle = bundle
        overrideName = bundle.patient.nameOrInitials
        overrideAge = bundle.patient.age.toString()
        overrideRoom = bundle.patient.roomNumber
        overrideBed = bundle.patient.bedNumber
        overrideExtraDx = bundle.patient.customDiagnoses.joinToString(", ")
        includeLabs = bundle.labResult != null
        includeEcho = bundle.echoReport != null
        includeMeds = bundle.medications.isNotEmpty()
        includeNote = bundle.soapAssessment.isNotBlank() || bundle.soapSubjective.isNotBlank()
        amberFieldsVerified = false
    }

    LaunchedEffect(initialSharedText) {
        if (!initialSharedText.isNullOrBlank()) {
            rawInputText = initialSharedText
            triggerParse(initialSharedText)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val f = pendingCameraFile
        if (success && f != null && f.exists() && f.length() > 0L) {
            attachedPhotos.add(f)
            statusFeedback = "${attachedPhotos.size} photo(s) prête(s). Appuyez sur « Ouvrir Gemini »."
        }
    }

    // MULTI-IMAGE Gallery Picker: allows selecting 1, 2, 5, or 10 images at once!
    val multiGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            var addedCount = 0
            uris.forEach { uri ->
                val copied = MedicalPhotoStorage.copyUriToInternalStorage(context, uri, "GEMINI_DOC")
                if (copied != null) {
                    attachedPhotos.add(copied)
                    addedCount++
                }
            }
            if (addedCount > 0) {
                statusFeedback = "$addedCount photo(s) ajoutée(s) (${attachedPhotos.size} au total). Appuyez sur « Ouvrir Gemini »."
            }
        }
    }

    Scaffold(
        topBar = {
            PrototypeHeaderBar(
                title = "Scanner & Extraction IA",
                subtitle = "Vérification champ par champ avant enregistrement",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            statusFeedback?.let { msg ->
                Surface(
                    color = CardioTheme.colors.infoContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardioTheme.colors.info.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CardioTheme.colors.info, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = msg,
                            color = CardioTheme.colors.info,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Minimalistic Card 1: Target + Photos + Local Gemini
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CardioTheme.colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                targetModeNewPatient = true
                                if (rawInputText.isNotBlank()) {
                                    triggerParse(rawInputText)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (targetModeNewPatient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (targetModeNewPatient) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Nouveau Patient",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (existingPatients.isNotEmpty()) {
                            Button(
                                onClick = {
                                    targetModeNewPatient = false
                                    if (rawInputText.isNotBlank()) {
                                        triggerParse(rawInputText)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!targetModeNewPatient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (!targetModeNewPatient) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    "Patient Existant",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (!targetModeNewPatient && existingPatients.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            existingPatients.forEach { p ->
                                FilterChip(
                                    selected = selectedExistingPatient?.patientId == p.patientId,
                                    onClick = {
                                        selectedExistingPatient = p
                                        if (rawInputText.isNotBlank()) {
                                            triggerParse(rawInputText)
                                        }
                                    },
                                    label = {
                                        Text(
                                            "${p.nameOrInitials} (${p.roomNumber})",
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = targetPhotoCategory == MedicalPhotoStorage.CATEGORY_DOC_PHOTO,
                            onClick = { targetPhotoCategory = MedicalPhotoStorage.CATEGORY_DOC_PHOTO },
                            label = { Text("📄 CR / Document", fontSize = 11.5.sp, maxLines = 1) }
                        )
                        FilterChip(
                            selected = targetPhotoCategory == MedicalPhotoStorage.CATEGORY_ECG_PHOTO,
                            onClick = { targetPhotoCategory = MedicalPhotoStorage.CATEGORY_ECG_PHOTO },
                            label = { Text("⚡ Tracé ECG 12D", fontSize = 11.5.sp, maxLines = 1) }
                        )
                        FilterChip(
                            selected = targetPhotoCategory == MedicalPhotoStorage.CATEGORY_LAB_PHOTO,
                            onClick = { targetPhotoCategory = MedicalPhotoStorage.CATEGORY_LAB_PHOTO },
                            label = { Text("🧪 Biologie", fontSize = 11.5.sp, maxLines = 1) }
                        )
                        FilterChip(
                            selected = targetPhotoCategory == MedicalPhotoStorage.CATEGORY_ECHO_PHOTO,
                            onClick = { targetPhotoCategory = MedicalPhotoStorage.CATEGORY_ECHO_PHOTO },
                            label = { Text("🫀 Écho ETT", fontSize = 11.5.sp, maxLines = 1) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    val f = MedicalPhotoStorage.createNewPhotoFile(context, "GEMINI_SCAN")
                                    pendingCameraFile = f
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        f
                                    )
                                    cameraLauncher.launch(uri)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Caméra",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { multiGalleryLauncher.launch("image/*") },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Galerie",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (attachedPhotos.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "📸 ${attachedPhotos.size} photo(s)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = { attachedPhotos.clear() },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("Vider", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = CardioTheme.colors.critical)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            attachedPhotos.forEachIndexed { idx, file ->
                                val bmp = remember(file.absolutePath) { MedicalPhotoStorage.loadScaledBitmap(file, 320) }
                                Box(
                                    modifier = Modifier
                                        .size(92.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF0F172A))
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(4.dp)
                                    ) {
                                        Text(
                                            text = "#${idx + 1}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { attachedPhotos.remove(file) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(24.dp)
                                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Retirer", tint = Color.White, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val prompt = GeminiFrenchClinicalExtractor.buildGeminiFrenchExtractionPrompt()
                            clipboard.setText(AnnotatedString(prompt))
                            statusFeedback = GeminiFrenchClinicalExtractor.launchLocalGeminiWithDocument(
                                context = context,
                                photoFiles = attachedPhotos.toList(),
                                promptText = prompt,
                                preferDirectGeminiPackage = true
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (attachedPhotos.size > 1) "Ouvrir Gemini (${attachedPhotos.size} photos)"
                            else "Ouvrir Gemini",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val prompt = GeminiFrenchClinicalExtractor.buildGeminiFrenchExtractionPrompt()
                                clipboard.setText(AnnotatedString(prompt))
                                statusFeedback = "Prompt copié !"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Copier Prompt",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val prompt = GeminiFrenchClinicalExtractor.buildGeminiFrenchExtractionPrompt()
                                clipboard.setText(AnnotatedString(prompt))
                                statusFeedback = GeminiFrenchClinicalExtractor.launchLocalGeminiWithDocument(
                                    context = context,
                                    photoFiles = attachedPhotos.toList(),
                                    promptText = prompt,
                                    preferDirectGeminiPackage = false
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Partager",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Minimalistic Card 2: Paste / Text Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CardioTheme.colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val clipText = clipboard.getText()?.text.orEmpty()
                                if (clipText.isNotBlank()) {
                                    rawInputText = clipText
                                    triggerParse(clipText)
                                    val nameFound = previewBundle?.patient?.nameOrInitials ?: ""
                                    statusFeedback = "Extrait : $nameFound"
                                } else if (rawInputText.isNotBlank()) {
                                    triggerParse(rawInputText)
                                } else {
                                    statusFeedback = "Presse-papiers vide."
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Coller & Extraire",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { triggerParse(rawInputText) },
                            enabled = rawInputText.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "Analyser",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GeminiFrenchClinicalExtractor.sampleFrenchDocuments.forEach { (label, sampleText) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    rawInputText = sampleText
                                    triggerParse(sampleText)
                                    statusFeedback = "$label chargé"
                                },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = rawInputText,
                        onValueChange = {
                            rawInputText = it
                            if (it.length > 12) triggerParse(it)
                        },
                        placeholder = { Text("Collez la réponse de Gemini ou le texte médical ici...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.5.sp),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Minimalistic Card 3: Preview & Save
            previewBundle?.let { bundle ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, CardioTheme.colors.stable)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CardioTheme.colors.stable, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Données Extraites",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CardioTheme.colors.stable
                            )
                        }

                        HorizontalDivider(color = CardioTheme.colors.cardBorder)

                        val isNameConfident = overrideName.trim().isNotBlank() &&
                            !overrideName.contains("Inconnu", ignoreCase = true) &&
                            !overrideName.contains("Patient IA", ignoreCase = true)
                        val isAgeConfident = (overrideAge.toIntOrNull() ?: 0) in 15..110
                        val isBedConfident = overrideRoom.trim().isNotBlank() && overrideBed.trim().isNotBlank()
                        val hasAmberFields = !isNameConfident || !isAgeConfident || !isBedConfident

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Identité du Patient & Diagnostics",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            AcuityChip(
                                label = if (hasAmberFields) "À VÉRIFIER" else "SÛR",
                                tone = if (hasAmberFields) CardioStatusTone.WARNING else CardioStatusTone.STABLE
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = overrideName,
                                onValueChange = { overrideName = it },
                                label = { Text(if (isNameConfident) "Nom & Prénom (Sûr)" else "Nom & Prénom (À vérifier)") },
                                singleLine = true,
                                modifier = Modifier.weight(1.6f)
                            )
                            OutlinedTextField(
                                value = overrideAge,
                                onValueChange = { overrideAge = it },
                                label = { Text(if (isAgeConfident) "Âge (Sûr)" else "Âge (À vérifier)") },
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = overrideRoom,
                                onValueChange = { overrideRoom = it },
                                label = { Text(if (isBedConfident) "Chambre (Sûr)" else "Chambre (À vérifier)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = overrideBed,
                                onValueChange = { overrideBed = it },
                                label = { Text(if (isBedConfident) "Lit (Sûr)" else "Lit (À vérifier)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (bundle.patient.primaryDiagnoses.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                bundle.patient.primaryDiagnoses.forEach { dx ->
                                    Surface(
                                        color = CardioTheme.colors.infoContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable {
                                            previewBundle = bundle.copy(
                                                patient = bundle.patient.copy(
                                                    primaryDiagnoses = bundle.patient.primaryDiagnoses.filterNot { it == dx }
                                                )
                                            )
                                        }
                                    ) {
                                        Text(
                                            text = "🩺 ${dx.displayName} ✕",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CardioTheme.colors.info,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = overrideExtraDx,
                            onValueChange = { overrideExtraDx = it },
                            label = { Text("Diagnostics complémentaires (séparés par virgule)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Extracted Labs Preview
                        if (bundle.extractedLabItems.isNotEmpty()) {
                            Surface(
                                color = CardioTheme.colors.stableContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardioTheme.colors.stable.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = includeLabs, onCheckedChange = { includeLabs = it })
                                        Icon(Icons.Default.Science, contentDescription = null, tint = CardioTheme.colors.stable, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Bilan Biologique (${bundle.extractedLabItems.size} paramètres)",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = CardioTheme.colors.stable,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        bundle.extractedLabItems.forEach { (k, v) ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surface,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, CardioTheme.colors.stable.copy(alpha = 0.45f))
                                            ) {
                                                Text(
                                                    "$k: $v",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CardioTheme.colors.stable,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Extracted Echo Preview
                        if (bundle.extractedEchoItems.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = includeEcho, onCheckedChange = { includeEcho = it })
                                        Icon(Icons.Default.MonitorHeart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Échocardiographie Extraite (ETT/ETO)",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        bundle.extractedEchoItems.forEach { (k, v) ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surface,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                            ) {
                                                Text(
                                                    "$k: $v",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Extracted Medications Preview
                        if (bundle.medications.isNotEmpty()) {
                            Surface(
                                color = CardioTheme.colors.infoContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardioTheme.colors.info.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = includeMeds, onCheckedChange = { includeMeds = it })
                                        Icon(Icons.Default.Medication, contentDescription = null, tint = CardioTheme.colors.info, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Traitements (${bundle.medications.size} médicaments)",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = CardioTheme.colors.info,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    bundle.medications.forEach { med ->
                                        Text(
                                            "• ${med.drugName} — ${med.doseAndRoute}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        val canValidateAll = !hasAmberFields || amberFieldsVerified
                        if (hasAmberFields) {
                            Surface(
                                color = CardioTheme.colors.warningContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardioTheme.colors.warning.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { amberFieldsVerified = !amberFieldsVerified }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = amberFieldsVerified,
                                        onCheckedChange = { amberFieldsVerified = it }
                                    )
                                    Text(
                                        text = "J'ai vérifié les champs signalés « À vérifier » avant validation",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = CardioTheme.colors.warning
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val finalCustomDx = overrideExtraDx.split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                                val finalPatient = bundle.patient.copy(
                                    nameOrInitials = overrideName.trim().ifBlank { bundle.patient.nameOrInitials },
                                    age = overrideAge.toIntOrNull() ?: bundle.patient.age,
                                    roomNumber = overrideRoom.trim().ifBlank { bundle.patient.roomNumber },
                                    bedNumber = overrideBed.trim().ifBlank { bundle.patient.bedNumber },
                                    customDiagnoses = finalCustomDx
                                )
                                val finalBundle = bundle.copy(
                                    patient = finalPatient,
                                    labResult = if (includeLabs) bundle.labResult?.copy(patientId = finalPatient.patientId) else null,
                                    echoReport = if (includeEcho) bundle.echoReport?.copy(patientId = finalPatient.patientId) else null,
                                    medications = if (includeMeds) bundle.medications else emptyList(),
                                    soapSubjective = if (includeNote) bundle.soapSubjective else "",
                                    soapObjective = if (includeNote) bundle.soapObjective else "",
                                    soapAssessment = if (includeNote) bundle.soapAssessment else "",
                                    soapPlan = if (includeNote) bundle.soapPlan else ""
                                )
                                onApplyExtractedBundle(
                                    finalBundle,
                                    targetModeNewPatient,
                                    attachedPhotos.toList(),
                                    targetPhotoCategory
                                )
                            },
                            enabled = canValidateAll,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (canValidateAll) "Tout valider" else "Tout valider (vérifier champs ambre)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}
