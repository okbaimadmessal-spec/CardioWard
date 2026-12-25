package com.cardioward.local.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.Base64
import android.widget.Toast
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.ValvularSeverity
import com.cardioward.local.data.local.entity.WallMotionScore
import com.cardioward.local.ui.theme.CardioTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ChuReportTemplateType(
    val title: String,
    val docHeaderTitle: String,
    val badgeLabel: String
) {
    HOSPITALISATION(
        title = "Rapport Médical d'Hospitalisation",
        docHeaderTitle = "RAPPORT MEDICAL D'HOSPITALISATION",
        badgeLabel = "Sortie / Hospitalisation"
    ),
    CONSULTATION(
        title = "Compte-Rendu de Consultation Ambulatoire",
        docHeaderTitle = "COMPTE-RENDU DE CONSULTATION CARDIOLOGIQUE",
        badgeLabel = "Consultation / Suivi"
    ),
    EXPLORATION(
        title = "Demande d'Exploration (Coroscanner / KT / ETO)",
        docHeaderTitle = "DEMANDE D'EXPLORATION",
        badgeLabel = "Exploration / Coro"
    ),
    CERTIFICAT(
        title = "Rapport Médical (Certificat / Traitement Spécifique)",
        docHeaderTitle = "Rapport Médical",
        badgeLabel = "Certificat / Protocole"
    ),
    LETTRE_LIAISON(
        title = "Lettre de Liaison Médicale & Orientation",
        docHeaderTitle = "LETTRE DE LIAISON MEDICALE",
        badgeLabel = "Liaison / Confrère"
    ),
    CERTIFICAT_REPOS(
        title = "Certificat Médical de Repos",
        docHeaderTitle = "CERTIFICAT MEDICAL DE REPOS",
        badgeLabel = "Repos / Inaptitude"
    )
}

data class ChuReportDraftData(
    val templateType: ChuReportTemplateType = ChuReportTemplateType.HOSPITALISATION,
    val dossierNumber: String = "………………",
    val reportDateStr: String = "",
    val admissionDateStr: String = "",
    val dischargeDateStr: String = "",
    val introParagraph: String = "",
    val antecedentsText: String = "",
    val clinicalStateText: String = "",
    val ecgAdmissionText: String = "",
    val ecgDischargeText: String = "",
    val echoText: String = "",
    val biologyText: String = "ci-joint",
    val treatmentTitle: String = "Traitement à la sortie :",
    val treatmentText: String = "",
    val closingOrReferralText: String = "",
    val chiefDoctorName: String = "Dr BENDAOUD.L",
    val attendingDoctorName: String = "",
    val includeLogoAndHeader: Boolean = true,
    val includeLeftStaffRoster: Boolean = true,
    val includeEcgSection: Boolean = true,
    val includeEchoSection: Boolean = true,
    val includeBiologySection: Boolean = true,
    val includeTreatmentSection: Boolean = true
)

enum class GeminiReportAiMode(
    val label: String,
    val shortBadge: String,
    val description: String
) {
    REPORT_FULL(
        label = "📄 Rédiger Rapport CHU Complet",
        shortBadge = "📄 Rapport Complet",
        description = "Génère toutes les sections du rapport CHU (Intro, ATCD, Clinique, ECG Adm/Sortie, Écho, Bio, Traitement, Conclusion)"
    ),
    ECG_READER(
        label = "⚡ Lire & Interpréter Photo ECG 12 Dérivations",
        shortBadge = "⚡ Lecture ECG Photo",
        description = "Envoie la photo ECG du patient à Gemini Local pour extraire Rythme, FC, Axe, PR, QRS, ST, Ondes T, QTc"
    ),
    ECHO_SYNTHESIS(
        label = "🫀 Synthèse Échocardiographique CHU",
        shortBadge = "🫀 Synthèse Écho",
        description = "Rédige le compte-rendu ETT structuré (VG, FEVG, Cinétique, PRVG, Valves, VD, VCI, Péricarde)"
    ),
    DISCHARGE_RX(
        label = "💊 Optimiser Ordonnance de Sortie (ESC)",
        shortBadge = "💊 Ordonnance ESC",
        description = "Propose l'ordonnance de sortie adaptée à la FEVG, au DFG, au K+, à la TA et à la FC"
    ),
    REFERRAL_LETTER(
        label = "✉️ Lettre de Liaison / Demande Coro-KT",
        shortBadge = "✉️ Lettre / Coro",
        description = "Rédige un courrier confraternel ou une demande d'exploration (Coroscanner, Coronarographie, ETO, IRM)"
    )
}

object ChuSbaRosterConstants {
    const val HOSPITAL_NAME = "Centre Hospitalo-Universitaire HASSANI Abdelkader"
    const val SERVICE_NAME = "Service de cardiologie"
    const val CHEF_DE_SERVICE = "Dr BENDAOUD.L"
    const val MCA_NAME = "Pr MEGHACHOU.K"
    val ASSISTANTS = listOf(
        "Dr GUENFOUD.F",
        "Dr NACER.C",
        "Dr ABBOU.A",
        "Dr HADJOUNI.H",
        "Dr MEGACHOU.S",
        "Dr BELARBI.Z"
    )
    val RESIDENTS = listOf(
        "DR MOSTEFAOUI .K",
        "DR DENNOUNE .R",
        "DR MESSAFEUR B.E.L",
        "DR MELAB.S.A.E.M",
        "DR HARRACHE A.O",
        "DR CHERKI C.E.D.B",
        "DR TEDJINI .R",
        "DR MESSAL .O.I.E",
        "DR HAMIDI .S",
        "DR CHEBAB .M",
        "DR BENAHMED .D.A",
        "DR RAHMANI .F",
        "DR AL-SALHI .A",
        "DR SELLAF .N",
        "DR FODIL.K .A",
        "DR ZOUDJI .A",
        "DR SOUFI.A .Y",
        "DR BEDJAOUI .N",
        "DR SAID .Z.H",
        "DR MERAH .A.B",
        "DR ABU AL HAYJA .A",
        "DR ZAAWIT .N",
        "DR FARSOONI .M.S",
        "DR AL-JURF .A",
        "DR AL-AMRI .A",
        "DR KHATIB .H",
        "DR AL-AKRAMAWI .M"
    )
}

object GeminiPatientClinicalAssistant {

    fun collectPatientPhotoFiles(context: Context, chart: PatientCompleteChart): List<File> {
        return chart.patient.attachments.mapNotNull { att ->
            File(context.filesDir, att.internalFilePath).takeIf { it.exists() }
                ?: File(att.internalFilePath).takeIf { it.exists() }
        }.distinctBy { it.absolutePath }
    }

    fun collectEcgPhotoFiles(context: Context, chart: PatientCompleteChart): List<File> {
        val ecgAttachments = chart.patient.attachments.filter { att ->
            att.category == MedicalPhotoStorage.CATEGORY_ECG_PHOTO ||
                att.title.lowercase(Locale.FRANCE).contains("ecg") ||
                att.title.lowercase(Locale.FRANCE).contains("tracé") ||
                att.title.lowercase(Locale.FRANCE).contains("électro")
        }
        val ecgFiles = ecgAttachments.mapNotNull { att ->
            File(context.filesDir, att.internalFilePath).takeIf { it.exists() }
                ?: File(att.internalFilePath).takeIf { it.exists() }
        }.distinctBy { it.absolutePath }
        return if (ecgFiles.isNotEmpty()) ecgFiles else collectPatientPhotoFiles(context, chart)
    }

    fun formatCleanClinicalText(raw: String, forceBulletsOnMultiLine: Boolean = true): String {
        if (raw.isBlank()) return ""
        val normalized = raw
            .replace("\r\n", "\n")
            .replace("**", "")
            .replace(Regex("(?<=\\S)\\s+\\*\\s+(?=[A-ZÉÈÊÀÂÎÔÛÇ0-9])"), "\n• ")
            .replace(Regex("(?<=\\S)\\s+•\\s+(?=[A-ZÉÈÊÀÂÎÔÛÇ0-9])"), "\n• ")
        val lines = normalized.lines().mapNotNull { line ->
            val t = line.trim()
            if (t.isBlank()) return@mapNotNull null
            val hadBullet = t.startsWith("*") || t.startsWith("•") || t.startsWith("-")
            val body = t.removePrefix("*").removePrefix("•").removePrefix("-").trim().removePrefix("*").trim()
            if (body.isBlank()) null else Pair(hadBullet, body)
        }
        if (lines.isEmpty()) return ""
        if (lines.size == 1 && !lines[0].first) return lines[0].second
        return lines.joinToString("\n") { (hadBullet, body) ->
            if (hadBullet || forceBulletsOnMultiLine) "• $body" else body
        }
    }

    fun extractSmartEcgFromChart(chart: PatientCompleteChart): Pair<String, String> {
        val p = chart.patient
        val hr = p.admissionHeartRateBpm

        fun cleanEcgPrefix(raw: String): String {
            return raw.trim()
                .replace(Regex("^(?i)\\[\\s*ecg(\\s+admission|\\s+sortie|\\s+du\\s+jour)?\\s*\\]\\s*:?\\s*"), "")
                .replace(Regex("^(?i)(électrocardiogramme|electrocardiogramme|ecg)(\\s+à\\s+l'admission|\\s+à\\s+la\\s+sortie|\\s+admission|\\s+sortie)?\\s*:?\\s*"), "")
                .trim()
        }

        fun isEcgLine(line: String): Boolean {
            val l = line.lowercase(Locale.FRANCE)
            if (l.isBlank()) return false
            val keywords = listOf(
                "ecg", "électrocardiogramme", "electrocardiogramme", "rythme", "sinusal",
                "fibrillation", "acfa", "flutter", "tachycardie", "bradycardie", "bav",
                "bloc de branche", "bbg", "bbd", "hbga", "qrs", "segment st", "sus-décalage",
                "sous-décalage", "onde t", "onde q", "onde p", "qtc", "espace pr", "intervalle pr",
                "pacemaker", "électro-entraîné", "electro-entraine", "extrasystole", "esv", "esa",
                "sokolow", "cornell", "s1q3", "repolarisation", "dérivation", "v1", "v2", "v3", "v4", "v5", "v6"
            )
            return keywords.any { l.contains(it) }
        }

        var explicitAdmEcg: String? = null
        var explicitSortieEcg: String? = null
        val chronologicalEcgSnippets = mutableListOf<String>()

        // 1. Check patient.customFunctionalNote for [ECG] tag (including multi-line blocks)
        if (p.customFunctionalNote.isNotBlank()) {
            val mAdm = Regex("(?is)\\[ECG\\s*Admission\\]\\s*:?\\s*(.+?)(?=\\|\\s*\\[|\\[ECG\\s*Sortie\\]|$)").find(p.customFunctionalNote)
            val mSortie = Regex("(?is)\\[ECG\\s*Sortie\\]\\s*:?\\s*(.+?)(?=\\|\\s*\\[|\\[ECG\\s*Admission\\]|$)").find(p.customFunctionalNote)
            val mGen = Regex("(?is)\\[ECG\\]\\s*:?\\s*(.+?)(?=\\|\\s*\\[|$)").find(p.customFunctionalNote)
            if (mAdm != null) explicitAdmEcg = formatCleanClinicalText(cleanEcgPrefix(mAdm.groupValues[1]))
            if (mSortie != null) explicitSortieEcg = formatCleanClinicalText(cleanEcgPrefix(mSortie.groupValues[1]))
            if (mGen != null) {
                val cleaned = formatCleanClinicalText(cleanEcgPrefix(mGen.groupValues[1]))
                if (cleaned.isNotBlank()) chronologicalEcgSnippets.add(cleaned)
            }
        }

        // 2. Scan all clinical notes from oldest (admission) to newest (discharge)
        val notesAsc = chart.clinicalNotes.sortedBy { it.timestampEpochMillis }
        notesAsc.forEach { note ->
            val combined = listOf(note.objective, note.subjective, note.assessment, note.plan)
                .filter { it.isNotBlank() }
                .joinToString("\n")
            val mAdmBlock = Regex("(?is)\\[ECG\\s*Admission\\]\\s*:?\\s*(.+?)(?=\\[ECG\\s*Sortie\\]|\\n\\[|$)").find(combined)
            val mSortieBlock = Regex("(?is)\\[ECG\\s*Sortie\\]\\s*:?\\s*(.+?)(?=\\[ECG\\s*Admission\\]|\\n\\[|$)").find(combined)
            if (mAdmBlock != null) {
                val c = formatCleanClinicalText(cleanEcgPrefix(mAdmBlock.groupValues[1]))
                if (c.isNotBlank()) explicitAdmEcg = c
            }
            if (mSortieBlock != null) {
                val c = formatCleanClinicalText(cleanEcgPrefix(mSortieBlock.groupValues[1]))
                if (c.isNotBlank()) explicitSortieEcg = c
            }
            combined.lines().forEach { rawLine ->
                val line = rawLine.trim()
                val lower = line.lowercase(Locale.FRANCE)
                when {
                    lower.contains("[ecg admission]") || lower.startsWith("ecg admission") || lower.startsWith("électrocardiogramme à l'admission") -> {
                        val c = formatCleanClinicalText(cleanEcgPrefix(line))
                        if (c.isNotBlank() && explicitAdmEcg.isNullOrBlank()) explicitAdmEcg = c
                    }
                    lower.contains("[ecg sortie]") || lower.startsWith("ecg sortie") || lower.startsWith("électrocardiogramme à la sortie") -> {
                        val c = formatCleanClinicalText(cleanEcgPrefix(line))
                        if (c.isNotBlank() && explicitSortieEcg.isNullOrBlank()) explicitSortieEcg = c
                    }
                    isEcgLine(line) -> {
                        val c = formatCleanClinicalText(cleanEcgPrefix(line), forceBulletsOnMultiLine = false)
                        if (c.isNotBlank() && !chronologicalEcgSnippets.contains(c)) {
                            chronologicalEcgSnippets.add(c)
                        }
                    }
                }
            }
        }

        // 3. Also check HPI narrative and chestPainCharacteristics
        listOf(p.hpiNarrative, p.chestPainCharacteristics).forEach { block ->
            block.lines().forEach { rawLine ->
                if (isEcgLine(rawLine)) {
                    val c = cleanEcgPrefix(rawLine)
                    if (c.isNotBlank() && !chronologicalEcgSnippets.contains(c)) {
                        chronologicalEcgSnippets.add(c)
                    }
                }
            }
        }

        // 4. Smart diagnosis-aware fallback if no explicit ECG was recorded
        val allDxCodes = p.primaryDiagnoses.map { it.name }
        val allDxText = p.allDiagnosisLabels.joinToString(" ").lowercase(Locale.FRANCE)
        val allComorbText = p.allComorbidityLabels.joinToString(" ").lowercase(Locale.FRANCE)

        val (smartDefaultAdm, smartDefaultSortie) = when {
            "STEMI" in allDxCodes || allDxText.contains("stemi") || allDxText.contains("sus-décalage") -> Pair(
                "Rythme sinusal à $hr bpm, courant de lésion sous-épicardique (sus-décalage convexe du segment ST) systématisé avec image en miroir réciproque.",
                "Rythme régulier sinusal à ${hr.coerceIn(58, 82)} bpm, régression du sus-décalage du segment ST (>50%), négativation séquellaire des ondes T dans le territoire intéressé, QTc normal."
            )
            "NSTEMI" in allDxCodes || "UNSTABLE_ANGINA" in allDxCodes || p.stSegmentDeviationOnEcg || allDxText.contains("nstemi") -> Pair(
                "Rythme régulier sinusal à $hr bpm, troubles de la repolarisation à type de sous-décalage horizontal du segment ST et/ou inversion des ondes T d'allure ischémique.",
                "Rythme régulier sinusal à ${hr.coerceIn(58, 80)} bpm, régression des troubles de la repolarisation, espace PR constant, QRS fins, QTc normal."
            )
            "AF_RVR" in allDxCodes || allDxText.contains("fibrillation") || allDxText.contains("acfa") || allComorbText.contains("fibrillation") -> Pair(
                "Arythmie complète par fibrillation atriale (ACFA) à cadence ventriculaire à $hr bpm, axe normal, QRS fins, sans trouble aigu de la repolarisation.",
                "Fibrillation atriale à cadence ventriculaire ralentie et contrôlée (${hr.coerceIn(65, 88)} bpm), QRS fins, repolarisation stable sous traitement."
            )
            "COMPLETE_HEART_BLOCK" in allDxCodes || allDxText.contains("bav") || allDxText.contains("bloc auriculo") -> Pair(
                "Bloc auriculo-ventriculaire de haut degré / complet (BAV III) avec bradycardie et rythme d'échappement à $hr bpm.",
                "Rythme électro-entraîné régulier sur stimulateur cardiaque (ou reprise sinusale conductive), bonne capture et détection, sans anomalie de la repolarisation."
            )
            "VT_STORM" in allDxCodes || allDxText.contains("tachycardie ventriculaire") -> Pair(
                "Tachycardie ventriculaire à QRS larges ($hr bpm) réduite.",
                "Rythme régulier sinusal sous traitement antiarythmique, surveillance stricte de l'intervalle QTc."
            )
            "PERICARDITIS" in allDxCodes || allDxText.contains("péricardite") || allDxText.contains("myocardite") -> Pair(
                "Rythme sinusal à $hr bpm, sus-décalage diffus concave en haut du segment ST sans image en miroir avec sous-décalage de PQ.",
                "Rythme régulier sinusal, régression du sus-décalage du segment ST et normalisation progressive de la repolarisation."
            )
            "PULMONARY_EMBOLISM" in allDxCodes || allDxText.contains("embolie pulmonaire") -> Pair(
                "Tachycardie sinusale à $hr bpm, aspect S1Q3T3, bloc de branche droit incomplet et ondes T négatives de V1 à V3.",
                "Rythme régulier sinusal à ${hr.coerceIn(65, 85)} bpm, régression des signes de surcharge électrique droite."
            )
            else -> Pair(
                "Rythme régulier sinusal à $hr bpm, axe du cœur normal, espace PR constant (160 ms), QRS fins (<100 ms), sans trouble de la repolarisation, QTc normal.",
                "Rythme régulier sinusal à ${hr.coerceIn(60, 82)} bpm, axe normal, PR constant, QRS fins, repolarisation sans anomalie évolutive."
            )
        }

        val resolvedAdm = explicitAdmEcg
            ?: chronologicalEcgSnippets.firstOrNull()
            ?: smartDefaultAdm

        val resolvedSortie = explicitSortieEcg
            ?: (if (chronologicalEcgSnippets.size > 1) chronologicalEcgSnippets.last() else null)
            ?: (if (explicitAdmEcg != null) explicitAdmEcg else smartDefaultSortie)

        return Pair(resolvedAdm, resolvedSortie)
    }

    fun collectActiveMedications(chart: PatientCompleteChart): List<com.cardioward.local.data.local.entity.InpatientMedicationOrder> {
        return chart.clinicalNotes
            .sortedByDescending { it.timestampEpochMillis }
            .flatMap { it.activeMedications }
            .distinctBy { it.orderId.ifBlank { "${it.drugName}_${it.doseAndRoute}" } }
    }

    fun collectHandoffTodos(chart: PatientCompleteChart): List<com.cardioward.local.data.local.entity.HandoffTodoItem> {
        return chart.clinicalNotes
            .sortedByDescending { it.timestampEpochMillis }
            .flatMap { it.handoffTodos }
            .distinctBy { it.id.ifBlank { it.taskDescription } }
    }

    fun formatSingleLabLine(lab: LabResultEntity, df: SimpleDateFormat): String {
        val parts = mutableListOf<String>()
        lab.hsTroponinNgL?.let { parts.add("Troponine=${it} ng/L") }
        lab.troponinH3NgL?.let { parts.add("Troponine H3=${it} ng/L") }
        lab.ntProBnpPgMl?.let { parts.add("NT-proBNP=${it} pg/mL") }
        lab.bnpPgMl?.let { parts.add("BNP=${it} pg/mL") }
        lab.serumCreatinineMgDl?.let { parts.add("Créat=${it} mg/dL") }
        lab.calculatedEgfrMlMin?.let { parts.add("DFG=${it.toInt()} mL/min") }
        lab.bunMgDl?.let { parts.add("Urée=${it} g/L") }
        lab.potassiumMmolL?.let { parts.add("K+=${it} mmol/L") }
        lab.sodiumMmolL?.let { parts.add("Na+=${it} mmol/L") }
        lab.hemoglobinGDl?.let { parts.add("Hb=${it} g/dL") }
        lab.hematocritPercent?.let { parts.add("Hte=${it}%") }
        lab.wbcKUl?.let { parts.add("GB=${it} G/L") }
        lab.plateletsKUl?.let { parts.add("Plq=${it} G/L") }
        lab.crpMgL?.let { parts.add("CRP=${it} mg/L") }
        lab.fastingGlucoseMgDl?.let { parts.add("Glycémie=${it} g/L") }
        lab.hba1cPercent?.let { parts.add("HbA1c=${it}%") }
        lab.inr?.let { parts.add("INR=${it}") }
        lab.ptSeconds?.let { parts.add("TP=${it}%") }
        lab.apttSeconds?.let { parts.add("TCA=${it}s") }
        lab.fibrinogenGL?.let { parts.add("Fibrinogène=${it} g/L") }
        lab.dDimerNgMl?.let { parts.add("D-Dimères=${it} ng/mL") }
        lab.astUL?.let { parts.add("ASAT=${it} UI/L") }
        lab.altUL?.let { parts.add("ALAT=${it} UI/L") }
        lab.totalBilirubinMgDl?.let { parts.add("BiliT=${it} mg/L") }
        lab.albuminGDl?.let { parts.add("Albumine=${it} g/L") }
        lab.prealbuminGDl?.let { parts.add("Préalbumine=${it} g/L") }
        lab.ldlCholesterolMgDl?.let { parts.add("LDL=${it}") }
        lab.hdlCholesterolMgDl?.let { parts.add("HDL=${it}") }
        lab.triglyceridesMgDl?.let { parts.add("TG=${it}") }
        lab.tshMiuL?.let { parts.add("TSH=${it} mUI/L") }
        lab.lactateMmolL?.let { parts.add("Lactates=${it} mmol/L") }
        lab.sao2Percent?.let { parts.add("SaO2=${it}%") }
        if (lab.customLabs.isNotEmpty()) {
            parts.addAll(lab.customLabs)
        }
        return "[${df.format(Date(lab.collectedAtEpochMillis))}] " +
            (if (parts.isEmpty()) "Bilan enregistré" else parts.joinToString(" | "))
    }

    fun formatEchoProseFrench(echo: EchoReportEntity): String {
        val sb = StringBuilder()
        val lvDilated = echo.lveddMm > 56f
        val lvSysDesc = when {
            echo.lvefPercent >= 50f -> "bonne fonction systolique globale avec FEVG estimée à ${echo.lvefPercent.toInt()}%"
            echo.lvefPercent >= 40f -> "dysfonction systolique VG modérée avec FEVG estimée à ${echo.lvefPercent.toInt()}%"
            else -> "dysfonction systolique VG sévère avec FEVG estimée à ${echo.lvefPercent.toInt()}%"
        }
        val hypertrophy = if (echo.ivsdMm >= 12f || echo.lvpwdMm >= 12f) "hypertrophié (SIV=${echo.ivsdMm.toInt()}mm, PP=${echo.lvpwdMm.toInt()}mm)" else "non hypertrophié"
        sb.appendLine("• VG ${if (lvDilated) "dilaté" else "non dilaté"} (DTDVG=${echo.lveddMm.toInt()} mm, DTSVG=${echo.lvesdMm.toInt()} mm), $hypertrophy, de $lvSysDesc (${echo.lvefMethod.label}).")

        val abnormalTerritories = echo.regionalWallMotion.filter { it.value != WallMotionScore.NORMOKINETIC }
        if (abnormalTerritories.isEmpty()) {
            sb.appendLine("• Cinétique segmentaire : Homogène normokinétique sans trouble de la cinétique segmentaire.")
        } else {
            val desc = abnormalTerritories.entries.joinToString(", ") { "${it.key.label} : ${it.value.label}" }
            sb.appendLine("• Cinétique segmentaire : $desc.")
        }

        val prvgElevated = (echo.eePrimeAverage != null && echo.eePrimeAverage > 14f) || (echo.eaRatio != null && echo.eaRatio >= 2f)
        sb.appendLine(
            "• Pressions de remplissage du VG (PRVG) : ${if (prvgElevated) "élevées" else "non élevées"}" +
                listOfNotNull(
                    echo.eaRatio?.let { "E/A=$it" },
                    echo.eePrimeAverage?.let { "E/e'=$it" },
                    echo.laviMlM2?.let { "Volume OG indexé=${it.toInt()} mL/m²" }
                ).let { if (it.isEmpty()) "." else " (${it.joinToString(", ")})." }
        )

        val valveParts = mutableListOf<String>()
        if (echo.mitralRegurgitation != ValvularSeverity.NONE) valveParts.add("IM ${echo.mitralRegurgitation.label}")
        if (echo.mitralStenosis != ValvularSeverity.NONE) valveParts.add("RM ${echo.mitralStenosis.label}")
        if (echo.aorticStenosis != ValvularSeverity.NONE) {
            val extra = listOfNotNull(
                echo.meanAorticGradientMmHg?.let { "GMy=${it.toInt()} mmHg" },
                echo.aorticValveAreaCm2?.let { "SAo=$it cm²" }
            ).joinToString(", ")
            valveParts.add("RAo ${echo.aorticStenosis.label}${if (extra.isNotEmpty()) " ($extra)" else ""}")
        }
        if (echo.aorticRegurgitation != ValvularSeverity.NONE) valveParts.add("IAo ${echo.aorticRegurgitation.label}")
        if (echo.tricuspidRegurgitation != ValvularSeverity.NONE) valveParts.add("IT ${echo.tricuspidRegurgitation.label}")
        if (echo.pulmonaryRegurgitation != ValvularSeverity.NONE) valveParts.add("IP ${echo.pulmonaryRegurgitation.label}")
        sb.appendLine("• Valves : ${if (valveParts.isEmpty()) "Continentes, sans valvulopathie hémodynamiquement significative." else valveParts.joinToString(", ") + "."}")

        val rvSys = if (echo.tapseMm != null && echo.tapseMm < 17f) "fonction systolique longitudinale réduite (TAPSE=${echo.tapseMm.toInt()} mm)"
        else "bonne fonction systolique longitudinale${echo.tapseMm?.let { " (TAPSE=${it.toInt()} mm)" } ?: ""}"
        val paspStr = echo.estimatedPaspMmHg?.let { ", PAPs estimée à ${it.toInt()} mmHg" } ?: ""
        sb.appendLine("• Cavités droites : VD non dilaté, de $rvSys$paspStr.")

        val ivcStr = echo.ivcDiameterMm?.let { " (${it.toInt()} mm)" } ?: ""
        sb.appendLine("• VCI : ${if (echo.ivcCollapsibilityGreater50) "Fine et compliante" else "Dilatée / peu compliante"}$ivcStr.")

        if (echo.pericardialEffusionSizeMm > 0f) {
            sb.appendLine("• Péricarde : Épanchement péricardique de ${echo.pericardialEffusionSizeMm.toInt()} mm${if (echo.tamponadePhysiologyPresent) " avec signes de pré-tamponnade/tamponnade" else " sans signe de tamponnade"}.")
        } else {
            sb.appendLine("• Péricarde sec.")
        }

        if (echo.intracardiacThrombusDetected) sb.appendLine("• ⚠️ Thrombus intracardiaque visualisé.")
        if (echo.vegetationDetected) sb.appendLine("• ⚠️ Image de végétation valvulaire visualisée.")
        if (echo.customFindings.isNotEmpty()) {
            echo.customFindings.forEach { sb.appendLine("• $it") }
        }
        if (echo.summaryConclusion.isNotBlank()) {
            sb.appendLine("• Conclusion Écho : ${echo.summaryConclusion}")
        }
        return sb.toString().trim()
    }

    fun serializePatientDossierForGemini(chart: PatientCompleteChart): String {
        val p = chart.patient
        val df = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val sb = StringBuilder()

        val latestSpo2 = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }?.sao2Percent
        val spo2Part = latestSpo2?.let { " | SpO2 = ${it.toInt()}%" } ?: ""
        sb.appendLine("=== DOSSIER PATIENT CARDIOWARD (SERVICE DE CARDIOLOGIE) ===")
        sb.appendLine("Patient : ${p.nameOrInitials} | Âge : ${p.age} ans | Sexe : ${p.sex.label} | Poids : ${p.weightKg} kg")
        sb.appendLine("Chambre/Lit : Ch ${p.roomNumber} - ${p.bedNumber} | Statut : ${p.status.label} | Médecin : ${p.attendingPhysician}")
        sb.appendLine("Constantes d'admission/actuelles : TA = ${p.admissionSystolicBpMmHg}/${p.admissionDiastolicBpMmHg} mmHg | FC = ${p.admissionHeartRateBpm} bpm$spo2Part")
        sb.appendLine("Diagnostics principaux : ${p.allDiagnosisLabels.ifEmpty { listOf("En cours d'exploration") }.joinToString(", ")}")
        sb.appendLine("Antécédents & Facteurs de risque : ${p.allComorbidityLabels.ifEmpty { listOf("Sans antécédents particuliers") }.joinToString(", ")}")
        sb.appendLine("Classification fonctionnelle : NYHA ${p.nyhaClass.grade} | Killip ${p.killipClass.grade} | CCS ${p.ccsGrade.grade} | Forrester ${p.forresterSubset.code}")
        if (p.customFunctionalNote.isNotBlank()) {
            sb.appendLine("Note fonctionnelle : ${p.customFunctionalNote}")
        }
        if (p.hpiNarrative.isNotBlank()) {
            sb.appendLine("\n--- HISTOIRE DE LA MALADIE / MOTIF D'ADMISSION ---")
            sb.appendLine(p.hpiNarrative)
        }
        if (p.chestPainCharacteristics.isNotBlank()) {
            sb.appendLine("Caractéristiques sémiologiques : ${p.chestPainCharacteristics}")
        }

        if (chart.labResults.isNotEmpty()) {
            sb.appendLine("\n--- BILANS BIOLOGIQUES CHRONOLOGIQUES (${chart.labResults.size}) ---")
            chart.labResults.sortedByDescending { it.collectedAtEpochMillis }.forEach { lab ->
                sb.appendLine(formatSingleLabLine(lab, df))
            }
        }

        if (chart.echoReports.isNotEmpty()) {
            sb.appendLine("\n--- ÉCHOCARDIOGRAPHIE DOPPLER (${chart.echoReports.size}) ---")
            chart.echoReports.sortedByDescending { it.examDateEpochMillis }.forEach { echo ->
                sb.appendLine("[${df.format(Date(echo.examDateEpochMillis))} - Opérateur: ${echo.operatorName}]")
                sb.appendLine(formatEchoProseFrench(echo))
            }
        }

        if (chart.clinicalNotes.isNotEmpty()) {
            sb.appendLine("\n--- NOTES CLINIQUES, EXAMEN & ECG (${chart.clinicalNotes.size}) ---")
            chart.clinicalNotes.sortedByDescending { it.timestampEpochMillis }.forEach { note ->
                sb.appendLine("[${df.format(Date(note.timestampEpochMillis))} - ${note.authorPhysician}]")
                if (note.subjective.isNotBlank()) sb.appendLine("  Subjectif / Motif : ${note.subjective}")
                if (note.objective.isNotBlank()) sb.appendLine("  Objectif / Examen & ECG : ${note.objective}")
                if (note.assessment.isNotBlank()) sb.appendLine("  Synthèse / Évaluation : ${note.assessment}")
                if (note.plan.isNotBlank()) sb.appendLine("  Conduite à tenir / Plan : ${note.plan}")
            }
        }

        val activeMeds = collectActiveMedications(chart)
        if (activeMeds.isNotEmpty()) {
            sb.appendLine("\n--- TRAITEMENT ACTUEL EN COURS (${activeMeds.size}) ---")
            activeMeds.forEach { med ->
                val notePart = if (med.notes.isNotBlank()) " (${med.notes})" else ""
                sb.appendLine("- ${med.drugName} : ${med.doseAndRoute} [${med.effectiveCategoryLabel}]$notePart")
            }
        }

        val allTodos = collectHandoffTodos(chart)
        if (allTodos.isNotEmpty()) {
            sb.appendLine("\n--- CONSIGNES DE GARDE & TÂCHES ---")
            allTodos.forEach { todo ->
                sb.appendLine("- [${if (todo.isCompleted) "FAIT" else "À FAIRE"}] ${todo.taskDescription} (${todo.dueTimeFormatted})")
            }
        }

        return sb.toString().trim()
    }

    fun buildManagementPrompt(chart: PatientCompleteChart, customQuestion: String = ""): String {
        val dossier = serializePatientDossierForGemini(chart)
        val extraQ = if (customQuestion.isNotBlank()) {
            "\nQUESTION SPÉCIFIQUE DU MÉDECIN :\n$customQuestion\n"
        } else ""

        return """
Tu es un Professeur Senior de Cardiologie et Réanimation Cardiaque (référentiels ESC / SFC).
Voici le dossier complet d'un patient hospitalisé dans notre Service de Cardiologie :

$dossier
$extraQ
MISSION — PROPOSE UNE CONDUITE À TENIR (MANAGEMENT) DÉTAILLÉE ET PRATIQUE EN FRANÇAIS :
1. **Synthèse Diagnostique & Stratification du Risque** : problèmes actifs, gravité hémodynamique/rythmique/ischémique, scores pertinents.
2. **Conduite à Tenir Immédiate & Explorations Complémentaires** : examens urgents ou programmés à demander (ECG, biologie de contrôle, ETT/ETO, coroscanner, coronarographie, etc.).
3. **Optimisation Thérapeutique & Adaptation Posologique** :
   - Évalue chaque médicament actuel et propose les ajouts, arrêts ou adaptations de doses selon la fonction rénale (DFG/créatinine), la kaliémie, la TA, la FC et la FEVG (recommandations ESC).
   - Signale toute contre-indication, interaction médicamenteuse ou précaution urgente.
4. **Plan de Surveillance en Salle de Cardiologie** : paramètres cliniques, scopiques et biologiques à contrôler et dans quels délais.
5. **Critères de Sortie & Ordonnance / Suivi** : objectifs avant sortie et plan de suivi ambulatoire.
""".trimIndent()
    }

    fun buildAnalysisPrompt(chart: PatientCompleteChart, customQuestion: String = ""): String {
        val dossier = serializePatientDossierForGemini(chart)
        val extraQ = if (customQuestion.isNotBlank()) {
            "\nQUESTION SPÉCIFIQUE DU MÉDECIN :\n$customQuestion\n"
        } else ""

        return """
Tu es un Professeur Senior de Cardiologie et Biologie Médicale Clinique.
Voici le dossier complet (clinique, bilans biologiques, échocardiographie, ECG et traitements) d'un patient hospitalisé en Cardiologie :

$dossier
$extraQ
MISSION — RÉALISE UNE ANALYSE CLINIQUE, BIOLOGIQUE, ÉCHOGRAPHIQUE ET ECG EXHAUSTIVE EN FRANÇAIS :
1. **Analyse Biologique Détaillée & Cinétique** :
   - Interprète toutes les anomalies biologiques (troponine, fonction rénale créatinine/urée/DFG, ionogramme K+/Na+, FNS Hb/GB/plaquettes, hémostase TP/TCA/INR/fibrinogène, bilan hépatique ASAT/ALAT/bilirubine, CRP, bilan lipidique/glycémique, protides/albumine, ainsi que tous les bilans complémentaires et pièces jointes).
   - Analyse l'évolution temporelle (cinétique entre les prélèvements) et son retentissement clinique (ex: syndrome cardio-rénal, cytolyse hépatique / foie cardiaque, dyskaliémie sous traitement, syndrome inflammatoire/infectieux, anémie).
2. **Analyse Échocardiographique & Hémodynamique** :
   - Interprète la fonction VG (FEVG, cinétique segmentaire, PRVG), les valvulopathies, la fonction VD (TAPSE, PAPs, VCI) et le péricarde en corrélation avec le tableau clinique.
3. **Analyse Électrocardiographique (ECG) & Rythmique** :
   - Synthétise les anomalies électriques décrites ou visibles sur les tracés joints.
4. **Conclusion Physiopathologique & Alertes Pratiques** :
   - Résume les points d'alerte prioritaires et les corrections biologiques ou thérapeutiques nécessaires dès aujourd'hui.
""".trimIndent()
    }

    fun buildChuReportDraftPrompt(
        chart: PatientCompleteChart,
        templateType: ChuReportTemplateType,
        extraInstruction: String = ""
    ): String {
        return buildGeminiReportStudioPrompt(
            chart = chart,
            templateType = templateType,
            aiMode = GeminiReportAiMode.REPORT_FULL,
            extraInstruction = extraInstruction
        )
    }

    fun buildGeminiReportStudioPrompt(
        chart: PatientCompleteChart,
        templateType: ChuReportTemplateType,
        aiMode: GeminiReportAiMode,
        extraInstruction: String = ""
    ): String {
        val dossier = serializePatientDossierForGemini(chart)
        val extraLine = if (extraInstruction.isNotBlank()) "\nCONSIGNE PARTICULIÈRE DU MÉDECIN : $extraInstruction\n" else ""

        return when (aiMode) {
            GeminiReportAiMode.REPORT_FULL -> """
Tu es médecin cardiologue au CHU Hassani Abdelkader de Sidi Bel-Abbès — Service de Cardiologie (Chef de Service : Dr BENDAOUD.L).
À partir du dossier patient et des photos jointes (tracés ECG, bilans, écho), rédige un **${templateType.docHeaderTitle}** officiel en français.

$dossier
$extraLine
IMPORTANT — Réponds en utilisant EXACTEMENT les balises suivantes (sur leur propre ligne) pour que l'application CardioWard remplisse automatiquement chaque champ du rapport :

[INTRODUCTION]
(Phrase d'introduction complète : identité, âge, dates d'hospitalisation ou de consultation, motif et diagnostic principal)
[ANTECEDENTS]
(Antécédents médicaux, chirurgicaux et facteurs de risque cardiovasculaire)
[ETAT_CLINIQUE]
(État clinique et hémodynamique, TA, FC, auscultation, signes fonctionnels)
[ECG_ADMISSION]
(Interprétation cardiologique complète de l'ECG à l'admission : rythme, fréquence, axe QRS, PR, durée/morphologie QRS, segment ST, ondes T, QTc)
[ECG_SORTIE]
(Interprétation de l'ECG à la sortie et évolution électrique)
[ECHOCARDIOGRAPHIE]
(Compte-rendu structuré : VG dimensions/FEVG, cinétique segmentaire, PRVG/OG, valves, VD/TAPSE/PAPs, VCI, péricarde)
[BIOLOGIE]
(Synthèse des bilans biologiques pertinents ou mention "ci-joint" avec valeurs clés)
[TRAITEMENT]
(Ordonnance détaillée ligne par ligne avec DCI, dosage et posologie)
[CONCLUSION]
(Formule finale de sortie, consignes de suivi ou demande d'exploration)
""".trimIndent()

            GeminiReportAiMode.ECG_READER -> """
Tu es un Rythmologue et Cardiologue Senior au CHU de Sidi Bel-Abbès.
Analyse avec une grande précision le(s) tracé(s) ECG 12 dérivations joint(s) en photo ainsi que le contexte clinique du patient ci-dessous :

$dossier
$extraLine
MISSION — INTERPRÉTATION ÉLECTROCARDIOGRAPHIQUE (ECG 12 DÉRIVATIONS) :
Analyse systématiquement :
1. Rythme (sinusal, FA, flutter, électro-entraîné, jonctionnel, TV...) et Fréquence cardiaque (bpm)
2. Axe électrique du QRS (normal, gauche, droit, hypergauche) et Onde P
3. Conduction auriculo-ventriculaire : Intervalle PR (ms), BAV I / II Mobitz 1 ou 2 / BAV III
4. Complexe QRS : durée (ms), BBG/BBD complet ou incomplet, HBGA, HVG (Sokolow-Lyon / Cornell), ondes Q de nécrose
5. Repolarisation : Segment ST (sus-décalage / sous-décalage millimétrique par territoire, image en miroir), Ondes T (positives, négatives, amples, biphasiques), Intervalle QTc (ms)

Réponds en utilisant EXACTEMENT ces deux balises pour remplissage automatique dans le rapport médical :
[ECG_ADMISSION]
(Rédige la phrase synthétique officielle pour le champ "Électrocardiogramme à l'admission" du rapport CHU)
[ECG_SORTIE]
(Rédige la phrase synthétique officielle pour le champ "Électrocardiogramme à la sortie" ou l'évolution électrique)
""".trimIndent()

            GeminiReportAiMode.ECHO_SYNTHESIS -> """
Tu es Cardiologue Échocardiographiste Senior (référentiel EACVI / ESC).
À partir des données échocardiographiques et cliniques du patient (et des photos éventuelles), rédige la synthèse échocardiographique officielle pour le rapport médical CHU :

$dossier
$extraLine
Réponds avec la balise exacte suivante :
[ECHOCARDIOGRAPHIE]
• VG (diamètres DTD/DTS, parois SIV/PP, FEVG Simpson Biplan)
• Cinétique segmentaire (par paroi/territoire coronaire)
• Pressions de remplissage du VG (E/A, E/e', volume OG indexé)
• Valves (mitrale, aortique, tricuspide, pulmonaire)
• Cavités droites (VD, TAPSE, onde S' tricuspide, PAPs)
• VCI et Péricarde
""".trimIndent()

            GeminiReportAiMode.DISCHARGE_RX -> """
Tu es Professeur de Cardiologie Clinique (référentiels ESC 2023/2024).
À partir du dossier complet (diagnostics, FEVG, créatinine/DFG, kaliémie, TA, FC, traitements actuels), propose l'ordonnance de sortie optimale et les consignes de suivi :

$dossier
$extraLine
Réponds en utilisant EXACTEMENT ces deux balises :
[TRAITEMENT]
(Liste numérotée ou à tirets des médicaments avec DCI, dosage précis, posologie matin/midi/soir et adaptation rénale/hémodynamique)
[CONCLUSION]
(Modalités de sortie, surveillance biologique à J7/J15, objectifs tensionnels/LDL/FC et date du prochain RDV)
""".trimIndent()

            GeminiReportAiMode.REFERRAL_LETTER -> """
Tu es Cardiologue au CHU Hassani Abdelkader de Sidi Bel-Abbès.
Rédige une demande d'exploration spécialisée (Coronarographie / Coroscanner / ETO / IRM cardiaque / Rythmologie) ou une lettre de liaison confraternelle pour ce patient :

$dossier
$extraLine
Réponds en utilisant EXACTEMENT ces balises :
[INTRODUCTION]
(Présentation clinique concise du patient et motif de la demande)
[ECG_ADMISSION]
(Synthèse ECG)
[ECHOCARDIOGRAPHIE]
(Synthèse Écho essentielle)
[CONCLUSION]
(Formule confraternelle : "Je vous le/la confie pour réalisation de... et vous remercie de votre précieuse collaboration.")
""".trimIndent()
        }
    }

    fun parseGeminiResponseIntoReportFields(
        rawResponse: String,
        currentDraft: ChuReportDraftData,
        aiMode: GeminiReportAiMode
    ): ChuReportDraftData {
        val cleaned = rawResponse.trim()
        if (cleaned.isBlank()) return currentDraft

        fun extractSection(tags: List<String>, allKnownTags: List<String>): String? {
            for (tag in tags) {
                val escaped = Regex.escape(tag)
                val stopAlternatives = allKnownTags.filter { ! it.equals(tag, ignoreCase = true) }
                    .joinToString("|") { Regex.escape(it) }
                val pattern = Regex(
                    "(?is)(?:\\[\\s*$escaped\\s*\\]|\\*\\*\\s*$escaped\\s*:?\\s*\\*\\*|^\\s*$escaped\\s*:)\\s*(.+?)(?=\\[\\s*(?:$stopAlternatives)\\s*\\]|\\*\\*\\s*(?:$stopAlternatives)\\s*:?\\s*\\*\\*|$)"
                )
                val match = pattern.find(cleaned)
                if (match != null) {
                    val value = match.groupValues[1].trim().trimStart(':', '-', ' ')
                    if (value.isNotBlank()) return value
                }
            }
            return null
        }

        val allMarkers = listOf(
            "INTRODUCTION", "Introduction",
            "ANTECEDENTS", "Antécédents et FdR", "Antécédents",
            "ETAT_CLINIQUE", "Etat clinique à la sortie", "État clinique à la sortie", "Etat clinique",
            "ECG_ADMISSION", "Electrocardiogramme à l'admission", "Électrocardiogramme à l'admission", "Electrocardiogramme", "ECG Admission", "ECG",
            "ECG_SORTIE", "Electrocardiogramme à la sortie", "Électrocardiogramme à la sortie", "ECG Sortie",
            "ECHOCARDIOGRAPHIE", "Echocardiographie", "Échocardiographie",
            "BIOLOGIE", "Bilan biologique",
            "TRAITEMENT", "Traitement à la sortie", "Traitement",
            "CONCLUSION", "Conclusion / Formule finale", "Conclusion"
        )

        val intro = extractSection(listOf("INTRODUCTION", "Introduction"), allMarkers)?.let { formatCleanClinicalText(it, forceBulletsOnMultiLine = false) }
        val atcd = extractSection(listOf("ANTECEDENTS", "Antécédents et FdR", "Antécédents"), allMarkers)?.let { formatCleanClinicalText(it) }
        val clin = extractSection(listOf("ETAT_CLINIQUE", "Etat clinique à la sortie", "État clinique à la sortie", "Etat clinique"), allMarkers)?.let { formatCleanClinicalText(it) }
        val ecgAdm = extractSection(listOf("ECG_ADMISSION", "Electrocardiogramme à l'admission", "Électrocardiogramme à l'admission", "Electrocardiogramme", "ECG Admission", "ECG"), allMarkers)?.let { formatCleanClinicalText(it) }
        val ecgSortie = extractSection(listOf("ECG_SORTIE", "Electrocardiogramme à la sortie", "Électrocardiogramme à la sortie", "ECG Sortie"), allMarkers)?.let { formatCleanClinicalText(it) }
        val echo = extractSection(listOf("ECHOCARDIOGRAPHIE", "Echocardiographie", "Échocardiographie"), allMarkers)?.let { formatCleanClinicalText(it) }
        val bio = extractSection(listOf("BIOLOGIE", "Bilan biologique"), allMarkers)?.let { formatCleanClinicalText(it) }
        val trt = extractSection(listOf("TRAITEMENT", "Traitement à la sortie", "Traitement"), allMarkers)?.let { formatCleanClinicalText(it) }
        val concl = extractSection(listOf("CONCLUSION", "Conclusion / Formule finale", "Conclusion"), allMarkers)?.let { formatCleanClinicalText(it, forceBulletsOnMultiLine = false) }

        val anyTagMatched = listOf(intro, atcd, clin, ecgAdm, ecgSortie, echo, bio, trt, concl).any { it != null }

        if (anyTagMatched) {
            return currentDraft.copy(
                introParagraph = intro ?: currentDraft.introParagraph,
                antecedentsText = atcd ?: currentDraft.antecedentsText,
                clinicalStateText = clin ?: currentDraft.clinicalStateText,
                ecgAdmissionText = ecgAdm ?: currentDraft.ecgAdmissionText,
                ecgDischargeText = ecgSortie ?: ecgAdm ?: currentDraft.ecgDischargeText,
                echoText = echo ?: currentDraft.echoText,
                biologyText = bio ?: currentDraft.biologyText,
                treatmentText = trt ?: currentDraft.treatmentText,
                closingOrReferralText = concl ?: currentDraft.closingOrReferralText
            )
        }

        // Fallback if Gemini answered in free prose without brackets: route by active AI mode
        val cleanedProse = formatCleanClinicalText(cleaned)
        return when (aiMode) {
            GeminiReportAiMode.ECG_READER -> currentDraft.copy(
                ecgAdmissionText = cleanedProse,
                ecgDischargeText = currentDraft.ecgDischargeText.ifBlank { cleanedProse }
            )
            GeminiReportAiMode.ECHO_SYNTHESIS -> currentDraft.copy(echoText = cleanedProse)
            GeminiReportAiMode.DISCHARGE_RX -> currentDraft.copy(treatmentText = cleanedProse)
            GeminiReportAiMode.REFERRAL_LETTER -> currentDraft.copy(closingOrReferralText = formatCleanClinicalText(cleaned, false))
            GeminiReportAiMode.REPORT_FULL -> currentDraft.copy(closingOrReferralText = formatCleanClinicalText(cleaned, false))
        }
    }

    fun buildInitialChuReportDraft(
        chart: PatientCompleteChart,
        templateType: ChuReportTemplateType = ChuReportTemplateType.HOSPITALISATION
    ): ChuReportDraftData {
        val p = chart.patient
        val dfDate = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
        val todayStr = dfDate.format(Date())
        val admDateStr = dfDate.format(Date(p.admissionEpochMillis))
        val civility = if (p.sex.name == "FEMALE") "La patiente" else "Le patient"
        val ageWord = if (p.sex.name == "FEMALE") "âgée" else "âgé"
        val admisWord = if (p.sex.name == "FEMALE") "admise" else "admis"
        val conscientWord = if (p.sex.name == "FEMALE") "Patiente consciente coopérante" else "Patient conscient coopérant"
        val sortantWord = if (p.sex.name == "FEMALE") "la patiente est mise sortante" else "le patient est mis sortant"
        val confieWord = if (p.sex.name == "FEMALE") "Je vous la confie" else "Je vous le confie"

        val mainDx = p.allDiagnosisLabels.ifEmpty { listOf("une pathologie cardiovasculaire") }.joinToString(", ")
        val atcd = p.allComorbidityLabels.ifEmpty { listOf("Sans antécédents particuliers") }.joinToString(", ")

        val intro = when (templateType) {
            ChuReportTemplateType.HOSPITALISATION ->
                "$civility ${p.nameOrInitials}, $ageWord de ${p.age} ans, est $admisWord à notre service du $admDateStr au $todayStr pour la prise en charge de : $mainDx."
            ChuReportTemplateType.CONSULTATION ->
                "Vu en consultation externe de cardiologie le $todayStr : $civility ${p.nameOrInitials}, $ageWord de ${p.age} ans, pour le suivi et la prise en charge de : $mainDx."
            ChuReportTemplateType.EXPLORATION ->
                "C'est ${civility.lowercase(Locale.FRANCE)} ${p.nameOrInitials}, $ageWord de ${p.age} ans, $admisWord à notre service du $admDateStr au $todayStr pour la prise en charge de : $mainDx."
            ChuReportTemplateType.CERTIFICAT ->
                "$civility ${p.nameOrInitials}, $ageWord de ${p.age} ans, aux ATCD : $atcd, $admisWord à notre service le $admDateStr pour la prise en charge de : $mainDx."
            ChuReportTemplateType.LETTRE_LIAISON ->
                "Cher(e) Confrère,\nJe vous adresse ${civility.lowercase(Locale.FRANCE)} ${p.nameOrInitials}, $ageWord de ${p.age} ans, pour avis spécialisé et prise en charge complémentaire dans le cadre de : $mainDx."
            ChuReportTemplateType.CERTIFICAT_REPOS ->
                "Je soussigné, Médecin au Service de Cardiologie du CHU Hassani Abdelkader de Sidi Bel-Abbès, certifie avoir examiné ce jour ${civility.lowercase(Locale.FRANCE)} ${p.nameOrInitials}, $ageWord de ${p.age} ans."
        }

        // Intelligent ECG recognition from chart notes, functional tags, HPI, and diagnoses
        val (defaultEcgAdm, defaultEcgSortie) = extractSmartEcgFromChart(chart)

        val bpCmHgSys = String.format(Locale.FRANCE, "%.1f", p.admissionSystolicBpMmHg / 10f).replace(".0", "")
        val bpCmHgDia = String.format(Locale.FRANCE, "%.1f", p.admissionDiastolicBpMmHg / 10f).replace(".0", "")
        val clinicalState = "$conscientWord. Stable sur le plan hémodynamique. TA= $bpCmHgSys/$bpCmHgDia cmHg (${p.admissionSystolicBpMmHg}/${p.admissionDiastolicBpMmHg} mmHg), FC= ${p.admissionHeartRateBpm} bpm."

        val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
        val echoNarrative = if (latestEcho != null) {
            formatEchoProseFrench(latestEcho)
        } else {
            "• VG non dilaté, non hypertrophié, de bonne fonction systolique globale et segmentaire.\n" +
                "• PRVG non élevées, OG non dilatée.\n" +
                "• Valves continentes.\n" +
                "• Cavités droites non dilatées, de bonne fonction systolique longitudinale.\n" +
                "• VCI fine et compliante. Péricarde sec."
        }

        val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
        val bioSummary = if (latestLab != null) {
            val dfShort = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            "ci-joint (${formatSingleLabLine(latestLab, dfShort)})"
        } else {
            "ci-joint"
        }

        val activeMeds = collectActiveMedications(chart)
        val medsText = if (activeMeds.isNotEmpty()) {
            activeMeds.joinToString("\n") { med ->
                val noteSuffix = if (med.notes.isNotBlank()) " (${med.notes})" else ""
                "- ${med.drugName} ${med.doseAndRoute}$noteSuffix"
            }
        } else {
            "- Traitement médical optimisé selon ordonnance jointe"
        }

        val closing = when (templateType) {
            ChuReportTemplateType.HOSPITALISATION ->
                "Vu l'amélioration de l'état clinique, $sortantWord le $todayStr avec un rapport médical, un carton de sortie, une ordonnance de traitement et un RDV de contrôle."
            ChuReportTemplateType.CONSULTATION ->
                "Conduite à tenir : Poursuite du traitement médical bien toléré. Surveillance tensionnelle et pondérale. Prochain RDV en consultation externe."
            ChuReportTemplateType.EXPLORATION ->
                "$confieWord pour réalisation d'un coroscanner / d'une exploration cardiologique spécialisée."
            ChuReportTemplateType.CERTIFICAT -> {
                val hypoAlb = latestLab?.albuminGDl?.let { "une hypoalbuminémie à $it g/L" } ?: "une indication clinique spécifique"
                "Le patient présente $hypoAlb nécessitant la prise en charge / correction par :\n$medsText"
            }
            ChuReportTemplateType.LETTRE_LIAISON ->
                "Je reste à votre entière disposition pour tout complément d'information et vous remercie vivement pour votre collaboration confraternelle."
            ChuReportTemplateType.CERTIFICAT_REPOS ->
                "Et certifie que son état de santé cardiovasculaire nécessite un repos médical d'une durée de 21 (vingt-et-un) jours à compter de ce jour, sous réserve de complications ultérieures.\nCertificat établi à la demande de l'intéressé(e) pour servir et valoir ce que de droit."
        }

        return ChuReportDraftData(
            templateType = templateType,
            dossierNumber = p.patientId.takeIf { !it.startsWith("PAT-") } ?: "………………",
            reportDateStr = todayStr,
            admissionDateStr = admDateStr,
            dischargeDateStr = todayStr,
            introParagraph = intro,
            antecedentsText = atcd,
            clinicalStateText = clinicalState,
            ecgAdmissionText = defaultEcgAdm,
            ecgDischargeText = defaultEcgSortie,
            echoText = echoNarrative,
            biologyText = bioSummary,
            treatmentTitle = if (templateType == ChuReportTemplateType.CERTIFICAT) "Indication & Traitement prescrit :" else "Traitement à la sortie :",
            treatmentText = medsText,
            closingOrReferralText = closing,
            chiefDoctorName = ChuSbaRosterConstants.CHEF_DE_SERVICE,
            attendingDoctorName = p.attendingPhysician
        )
    }
}

object ChuSbaReportExporter {

    const val MIME_WORD_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    const val MIME_PDF = "application/pdf"

    data class StructuredReportLine(
        val isBullet: Boolean,
        val boldPrefix: String?,
        val bodyText: String
    )

    /**
     * Nettoie le texte brut (supprime les astérisques Markdown `*` et `**`, découpe les listes
     * en ligne du type `* Cardiovasculaires : ... * Facteurs de risque : ...`) et extrait
     * proprement les sous-titres en gras (`Label : Valeur`).
     */
    fun parseStructuredLines(rawText: String): List<StructuredReportLine> {
        if (rawText.isBlank()) return emptyList()
        // Normalize inline bullets like " ... * Facteurs de risque :" onto their own lines
        val normalized = rawText
            .replace("\r\n", "\n")
            .replace("**", "")
            .replace(Regex("(?<=\\S)\\s+\\*\\s+(?=[A-ZÉÈÊÀÂÎÔÛÇ0-9])"), "\n• ")
            .replace(Regex("(?<=\\S)\\s+•\\s+(?=[A-ZÉÈÊÀÂÎÔÛÇ0-9])"), "\n• ")

        val result = mutableListOf<StructuredReportLine>()
        for (rawLine in normalized.lines()) {
            val trimmed = rawLine.trim()
            if (trimmed.isBlank()) continue

            val isBullet = trimmed.startsWith("*") || trimmed.startsWith("•") || trimmed.startsWith("-")
            val cleaned = trimmed
                .removePrefix("*")
                .removePrefix("•")
                .removePrefix("-")
                .trim()
                .removePrefix("*")
                .trim()
            if (cleaned.isBlank()) continue

            val colonIdx = cleaned.indexOf(':')
            if (colonIdx in 2..48) {
                val prefix = cleaned.substring(0, colonIdx + 1).trim()
                val rest = cleaned.substring(colonIdx + 1).trim()
                if (rest.isNotBlank()) {
                    result.add(StructuredReportLine(isBullet = true, boldPrefix = prefix, bodyText = rest))
                    continue
                }
            }
            result.add(StructuredReportLine(isBullet = isBullet, boldPrefix = null, bodyText = cleaned))
        }
        return result
    }

    private fun escapeXml(raw: String): String {
        return buildString(raw.length + 16) {
            for (ch in raw) {
                when (ch) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&apos;")
                    else -> if (ch.code >= 32 || ch == '\n' || ch == '\t') append(ch)
                }
            }
        }
    }

    private fun saveCopyToDownloads(context: Context, file: File, mimeType: String) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                // Delete any prior file with the same name in Downloads/CardioWard so insert never collides
                runCatching {
                    resolver.delete(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        "${MediaStore.Downloads.DISPLAY_NAME} = ?",
                        arrayOf(file.name)
                    )
                }
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, file.name)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/CardioWard")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { inp -> inp.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            }
        }
    }

    private fun wParagraph(
        text: String,
        bold: Boolean = false,
        underline: Boolean = false,
        fontSizeHalfPt: Int = 21,
        colorHex: String = "000000",
        align: String = "both",
        spaceBeforeTwips: Int = 0,
        spaceAfterTwips: Int = 90,
        leftIndentTwips: Int = 0
    ): String {
        val indTag = if (leftIndentTwips > 0) "<w:ind w:left=\"$leftIndentTwips\"/>" else ""
        val boldTag = if (bold) "<w:b/><w:bCs/>" else ""
        val uTag = if (underline) "<w:u w:val=\"single\"/>" else ""
        return "<w:p><w:pPr><w:spacing w:before=\"$spaceBeforeTwips\" w:after=\"$spaceAfterTwips\" w:line=\"260\" w:lineRule=\"auto\"/>$indTag<w:jc w:val=\"$align\"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii=\"Cambria\" w:hAnsi=\"Cambria\" w:cs=\"Cambria\"/>$boldTag$uTag<w:color w:val=\"$colorHex\"/><w:sz w:val=\"$fontSizeHalfPt\"/><w:szCs w:val=\"$fontSizeHalfPt\"/></w:rPr><w:t xml:space=\"preserve\">${escapeXml(text)}</w:t></w:r></w:p>"
    }

    private fun wSectionHeader(title: String): String {
        return "<w:p><w:pPr><w:spacing w:before=\"140\" w:after=\"60\"/><w:pBdr><w:bottom w:val=\"single\" w:sz=\"6\" w:space=\"2\" w:color=\"0F2C59\"/></w:pBdr><w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"F1F5F9\"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii=\"Cambria\" w:hAnsi=\"Cambria\" w:cs=\"Cambria\"/><w:b/><w:bCs/><w:color w:val=\"0F2C59\"/><w:sz w:val=\"22\"/><w:szCs w:val=\"22\"/></w:rPr><w:t xml:space=\"preserve\">${escapeXml(title.uppercase(Locale.FRANCE))}</w:t></w:r></w:p>"
    }

    private fun wStructuredBlock(rawText: String): String {
        val lines = parseStructuredLines(rawText)
        if (lines.isEmpty()) return ""
        return buildString {
            for (line in lines) {
                val bulletSymbol = if (line.isBullet) "• " else ""
                val indent = if (line.isBullet) 180 else 0
                if (line.boldPrefix != null) {
                    append("<w:p><w:pPr><w:spacing w:before=\"20\" w:after=\"65\" w:line=\"255\" w:lineRule=\"auto\"/><w:ind w:left=\"$indent\"/><w:jc w:val=\"both\"/></w:pPr>")
                    append("<w:r><w:rPr><w:rFonts w:ascii=\"Cambria\" w:hAnsi=\"Cambria\" w:cs=\"Cambria\"/><w:b/><w:bCs/><w:color w:val=\"0F2C59\"/><w:sz w:val=\"20\"/><w:szCs w:val=\"20\"/></w:rPr><w:t xml:space=\"preserve\">${escapeXml("$bulletSymbol${line.boldPrefix} ")}</w:t></w:r>")
                    append("<w:r><w:rPr><w:rFonts w:ascii=\"Cambria\" w:hAnsi=\"Cambria\" w:cs=\"Cambria\"/><w:color w:val=\"111827\"/><w:sz w:val=\"20\"/><w:szCs w:val=\"20\"/></w:rPr><w:t xml:space=\"preserve\">${escapeXml(line.bodyText)}</w:t></w:r></w:p>")
                } else {
                    append(
                        wParagraph(
                            text = "$bulletSymbol${line.bodyText}",
                            bold = false,
                            fontSizeHalfPt = 20,
                            colorHex = "111827",
                            align = "both",
                            spaceBeforeTwips = 20,
                            spaceAfterTwips = 70,
                            leftIndentTwips = indent
                        )
                    )
                }
            }
        }
    }

    /**
     * Génère un vrai fichier Microsoft Word OpenXML (.docx) natif (archive ZIP OpenXML)
     * basé sur le package officiel CHU Sidi Bel-Abbès (avec logo officiel intégré)
     * compatible à 100% avec Microsoft Word Mobile (Android), Google Docs, WPS Office et Word Windows.
     */
    suspend fun exportWordDocFile(
        context: Context,
        chart: PatientCompleteChart,
        draft: ChuReportDraftData
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = chart.patient.nameOrInitials.replace(Regex("[^A-Za-z0-9_-]"), "_").take(25)
        val typeSlug = draft.templateType.name.lowercase(Locale.ROOT)
        val outFile = File(exportDir, "Rapport_CHU_SBA_${typeSlug}_${safeName}.docx")

        val leftStaffColumnXml = buildString {
            append(wParagraph("Chef de Service :", bold = true, underline = true, fontSizeHalfPt = 18, colorHex = "0F2C59", align = "left", spaceAfterTwips = 20))
            append(wParagraph(ChuSbaRosterConstants.CHEF_DE_SERVICE, bold = true, fontSizeHalfPt = 17, colorHex = "000000", align = "left", spaceAfterTwips = 90))

            append(wParagraph("Maître de conférences A :", bold = true, underline = true, fontSizeHalfPt = 17, colorHex = "0F2C59", align = "left", spaceAfterTwips = 20))
            append(wParagraph(ChuSbaRosterConstants.MCA_NAME, bold = true, fontSizeHalfPt = 17, colorHex = "000000", align = "left", spaceAfterTwips = 90))

            append(wParagraph("Assistants :", bold = true, underline = true, fontSizeHalfPt = 18, colorHex = "0F2C59", align = "left", spaceAfterTwips = 20))
            ChuSbaRosterConstants.ASSISTANTS.forEach { assistant ->
                append(wParagraph(assistant, bold = true, fontSizeHalfPt = 16, colorHex = "1E293B", align = "left", spaceAfterTwips = 18))
            }

            append(wParagraph("Résidents :", bold = true, underline = true, fontSizeHalfPt = 17, colorHex = "0F2C59", align = "left", spaceBeforeTwips = 70, spaceAfterTwips = 20))
            ChuSbaRosterConstants.RESIDENTS.forEach { resident ->
                append(wParagraph(resident, bold = false, fontSizeHalfPt = 15, colorHex = "334155", align = "left", spaceAfterTwips = 12))
            }
        }

        val rightReportBodyXml = buildString {
            when (draft.templateType) {
                ChuReportTemplateType.CERTIFICAT, ChuReportTemplateType.CERTIFICAT_REPOS -> {
                    append(wStructuredBlock(draft.introParagraph))
                    append(wStructuredBlock(draft.closingOrReferralText))
                    append(wParagraph("Le Médecin Chef : ${draft.chiefDoctorName}", bold = true, fontSizeHalfPt = 22, align = "left", spaceBeforeTwips = 280))
                    append(wParagraph("Le Médecin Traitant : ${draft.attendingDoctorName}", bold = true, fontSizeHalfPt = 22, align = "right", spaceBeforeTwips = 120))
                }
                else -> {
                    if (draft.introParagraph.isNotBlank()) {
                        append(wSectionHeader("Motif & Synthèse d'Admission"))
                        append(wStructuredBlock(draft.introParagraph))
                    }
                    if (draft.antecedentsText.isNotBlank()) {
                        append(wSectionHeader("Antécédents & Facteurs de Risque"))
                        append(wStructuredBlock(draft.antecedentsText))
                    }
                    if (draft.clinicalStateText.isNotBlank()) {
                        val clinTitle = if (draft.templateType == ChuReportTemplateType.HOSPITALISATION) "Examen & État Clinique" else "État Clinique"
                        append(wSectionHeader(clinTitle))
                        append(wStructuredBlock(draft.clinicalStateText))
                    }
                    if (draft.includeEcgSection) {
                        if (draft.ecgAdmissionText.isNotBlank()) {
                            val ecgTitle = if (draft.templateType == ChuReportTemplateType.HOSPITALISATION) "Électrocardiogramme (ECG Admission)" else "Électrocardiogramme (ECG 12 Dérivations)"
                            append(wSectionHeader(ecgTitle))
                            append(wStructuredBlock(draft.ecgAdmissionText))
                        }
                        if (draft.templateType == ChuReportTemplateType.HOSPITALISATION && draft.ecgDischargeText.isNotBlank()) {
                            append(wSectionHeader("Électrocardiogramme de Sortie / Contrôle"))
                            append(wStructuredBlock(draft.ecgDischargeText))
                        }
                    }
                    if (draft.includeEchoSection && draft.echoText.isNotBlank()) {
                        append(wSectionHeader("Échocardiographie Doppler Transthoracique"))
                        append(wStructuredBlock(draft.echoText))
                    }
                    if (draft.includeBiologySection && draft.biologyText.isNotBlank()) {
                        append(wSectionHeader("Bilan Biologique"))
                        append(wStructuredBlock(draft.biologyText))
                    }
                    if (draft.includeTreatmentSection && draft.treatmentText.isNotBlank()) {
                        append(wSectionHeader(draft.treatmentTitle.removeSuffix(":")))
                        append(wStructuredBlock(draft.treatmentText))
                    }
                    if (draft.closingOrReferralText.isNotBlank()) {
                        append(wSectionHeader("Conclusion & Conduite à Tenir"))
                        append(wStructuredBlock(draft.closingOrReferralText))
                    }
                    append(
                        wParagraph(
                            text = "Le Médecin : ${draft.attendingDoctorName}",
                            bold = true,
                            underline = true,
                            fontSizeHalfPt = 21,
                            colorHex = "0F2C59",
                            align = "right",
                            spaceBeforeTwips = 220,
                            spaceAfterTwips = 60
                        )
                    )
                }
            }
        }

        // Load official CHU SBA template package entries (with official logo image, styles, theme, settings)
        val templateEntries = mutableMapOf<String, ByteArray>()
        runCatching {
            context.assets.open("chu_sba_template.docx").use { rawIn ->
                ZipInputStream(rawIn).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            templateEntries[entry.name] = zis.readBytes()
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            }
        }

        val tplDocXml = templateEntries["word/document.xml"]
            ?.toString(Charsets.UTF_8)
            ?.trimStart('\uFEFF', ' ', '\t', '\r', '\n')

        val docPrefixWithLogo: String = if (tplDocXml != null && tplDocXml.contains("<w:body>")) {
            val bIdx = tplDocXml.indexOf("<w:body>")
            val p1End = tplDocXml.indexOf("</w:p>", bIdx)
            if (p1End > bIdx) {
                tplDocXml.substring(0, p1End + 6)
            } else {
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>" +
                    wParagraph(ChuSbaRosterConstants.HOSPITAL_NAME, bold = true, fontSizeHalfPt = 28, colorHex = "0F2C59", align = "center", spaceAfterTwips = 30)
            }
        } else {
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>" +
                wParagraph(ChuSbaRosterConstants.HOSPITAL_NAME, bold = true, fontSizeHalfPt = 28, colorHex = "0F2C59", align = "center", spaceAfterTwips = 30)
        }

        val documentXml = buildString {
            append(docPrefixWithLogo)
            append(wParagraph(ChuSbaRosterConstants.SERVICE_NAME, bold = true, fontSizeHalfPt = 25, colorHex = "1E293B", align = "center", spaceAfterTwips = 80))
            append(wParagraph("Numéro du dossier : ${draft.dossierNumber}          |          Sidi Bel Abbès, le ${draft.reportDateStr}", bold = true, fontSizeHalfPt = 20, colorHex = "334155", align = "center", spaceAfterTwips = 120))
            append(wParagraph(draft.templateType.docHeaderTitle, bold = true, underline = true, fontSizeHalfPt = 28, colorHex = "0F2C59", align = "center", spaceBeforeTwips = 40, spaceAfterTwips = 160))
            append("<w:tbl><w:tblPr><w:tblW w:w=\"5000\" w:type=\"pct\"/><w:tblBorders><w:top w:val=\"single\" w:sz=\"6\" w:space=\"0\" w:color=\"CBD5E1\"/><w:left w:val=\"none\" w:sz=\"0\" w:space=\"0\" w:color=\"auto\"/><w:bottom w:val=\"none\" w:sz=\"0\" w:space=\"0\" w:color=\"auto\"/><w:right w:val=\"none\" w:sz=\"0\" w:space=\"0\" w:color=\"auto\"/><w:insideH w:val=\"none\" w:sz=\"0\" w:space=\"0\" w:color=\"auto\"/><w:insideV w:val=\"single\" w:sz=\"8\" w:space=\"0\" w:color=\"0F2C59\"/></w:tblBorders><w:tblCellMar><w:top w:w=\"100\" w:type=\"dxa\"/><w:left w:w=\"120\" w:type=\"dxa\"/><w:bottom w:w=\"100\" w:type=\"dxa\"/><w:right w:w=\"120\" w:type=\"dxa\"/></w:tblCellMar></w:tblPr><w:tblGrid><w:gridCol w:w=\"2500\"/><w:gridCol w:w=\"7900\"/></w:tblGrid><w:tr><w:tc><w:tcPr><w:tcW w:w=\"1200\" w:type=\"pct\"/><w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"F8FAFC\"/></w:tcPr>")
            append(leftStaffColumnXml)
            append("</w:tc><w:tc><w:tcPr><w:tcW w:w=\"3800\" w:type=\"pct\"/></w:tcPr>")
            append(rightReportBodyXml)
            append("</w:tc></w:tr></w:tbl>")
            append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/><w:pgMar w:top=\"567\" w:right=\"680\" w:bottom=\"567\" w:left=\"680\" w:header=\"400\" w:footer=\"400\" w:gutter=\"0\"/></w:sectPr></w:body></w:document>")
        }

        ZipOutputStream(FileOutputStream(outFile)).use { zip ->
            if (templateEntries.isNotEmpty()) {
                for ((entryName, bytes) in templateEntries) {
                    if (entryName == "word/document.xml") continue
                    zip.putNextEntry(ZipEntry(entryName))
                    zip.write(bytes)
                    zip.closeEntry()
                }
                zip.putNextEntry(ZipEntry("word/document.xml"))
                zip.write(documentXml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            } else {
                fun addEntry(path: String, xml: String) {
                    zip.putNextEntry(ZipEntry(path))
                    zip.write(xml.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
                addEntry(
                    "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/><Override PartName=\"/word/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml\"/></Types>"
                )
                addEntry(
                    "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/></Relationships>"
                )
                addEntry(
                    "word/_rels/document.xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rIdStyles\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>"
                )
                addEntry(
                    "word/styles.xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><w:styles xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii=\"Cambria\" w:hAnsi=\"Cambria\" w:cs=\"Cambria\"/><w:sz w:val=\"21\"/><w:szCs w:val=\"21\"/></w:rPr></w:rPrDefault></w:docDefaults></w:styles>"
                )
                addEntry("word/document.xml", documentXml)
            }
        }

        saveCopyToDownloads(context, outFile, MIME_WORD_DOCX)
        outFile
    }

    /**
     * Génère un PDF multi-pages complet, structuré et professionnel aux couleurs du CHU Hassani Abdelkader
     * Sidi Bel-Abbès, sans aucune coupure de texte ni chevauchement de pied de page.
     */
    suspend fun exportPdfFile(
        context: Context,
        chart: PatientCompleteChart,
        draft: ChuReportDraftData
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = chart.patient.nameOrInitials.replace(Regex("[^A-Za-z0-9_-]"), "_").take(25)
        val typeSlug = draft.templateType.name.lowercase(Locale.ROOT)
        val outFile = File(exportDir, "Rapport_CHU_SBA_${typeSlug}_${safeName}.pdf")

        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val maxBodyY = 776f

        val serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val serifRegular = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        val sansBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

        var currentPageNum = 1
        var currentPage = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNum).create())
        var canvas: Canvas = currentPage.canvas
        var contentX = 162f
        var contentWidth = 402
        var cy = 132f

        val navyColor = AndroidColor.rgb(15, 44, 89)
        val slateColor = AndroidColor.rgb(51, 65, 85)
        val lightHeaderFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(241, 245, 249)
            style = Paint.Style.FILL
        }
        val accentStripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyColor
            style = Paint.Style.FILL
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateColor
            textSize = 8.2f
            typeface = serifRegular
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(180, 195, 210)
            strokeWidth = 1.0f
        }

        fun drawPageFooter(isContinuation: Boolean) {
            canvas.drawLine(28f, 804f, 567f, 804f, dividerPaint)
            val leftFooter = "${ChuSbaRosterConstants.HOSPITAL_NAME} • ${ChuSbaRosterConstants.SERVICE_NAME} • Dossier ${draft.dossierNumber}"
            canvas.drawText(leftFooter, 28f, 818f, footerPaint)
            val rightFooter = if (isContinuation) "Page $currentPageNum (Suite page ${currentPageNum + 1}…)" else "Page $currentPageNum"
            val rw = footerPaint.measureText(rightFooter)
            canvas.drawText(rightFooter, 567f - rw, 818f, footerPaint)
        }

        fun drawFirstPageHeaderAndRoster() {
            // Draw CHU SBA Logo
            runCatching {
                context.assets.open("chu_sba_logo.jpeg").use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        val dst = Rect(28, 22, 92, 86)
                        canvas.drawBitmap(bmp, null, dst, null)
                        bmp.recycle()
                    }
                }
            }

            val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyColor
                textSize = 13.5f
                typeface = serifBold
                textAlign = Paint.Align.CENTER
            }
            val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(30, 41, 59)
                textSize = 12.0f
                typeface = serifBold
                textAlign = Paint.Align.CENTER
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = slateColor
                textSize = 9.2f
                typeface = serifBold
            }

            canvas.drawText(ChuSbaRosterConstants.HOSPITAL_NAME, 336f, 40f, headerTitlePaint)
            canvas.drawText(ChuSbaRosterConstants.SERVICE_NAME, 336f, 57f, headerSubPaint)
            canvas.drawText("Numéro du dossier : ${draft.dossierNumber}", 104f, 78f, metaPaint)
            val dateText = "Sidi Bel Abbès, le ${draft.reportDateStr}"
            val dateWidth = metaPaint.measureText(dateText)
            canvas.drawText(dateText, 565f - dateWidth, 78f, metaPaint)

            // Main Report Title Banner
            val bannerRect = RectF(104f, 86f, 565f, 112f)
            canvas.drawRoundRect(bannerRect, 6f, 6f, lightHeaderFill)
            val docTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyColor
                textSize = 12.5f
                typeface = serifBold
                isUnderlineText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(draft.templateType.docHeaderTitle, 334f, 103f, docTitlePaint)

            // Left Staff Roster Box
            val rosterBgRect = RectF(24f, 120f, 150f, 796f)
            val rosterFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(248, 250, 252)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(rosterBgRect, 6f, 6f, rosterFillPaint)
            canvas.drawLine(153f, 120f, 153f, 796f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyColor
                strokeWidth = 1.3f
            })

            val rosterHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyColor
                textSize = 8.0f
                typeface = serifBold
                isUnderlineText = true
            }
            val rosterBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.BLACK
                textSize = 7.8f
                typeface = serifBold
            }
            val rosterItemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = slateColor
                textSize = 7.0f
                typeface = serifRegular
            }

            var ry = 134f
            val rx = 29f
            canvas.drawText("Chef de Service :", rx, ry, rosterHeaderPaint)
            ry += 11f
            canvas.drawText(ChuSbaRosterConstants.CHEF_DE_SERVICE, rx, ry, rosterBoldPaint)
            ry += 14f

            canvas.drawText("Maître de conférences A", rx, ry, rosterHeaderPaint)
            ry += 11f
            canvas.drawText(ChuSbaRosterConstants.MCA_NAME, rx, ry, rosterBoldPaint)
            ry += 14f

            canvas.drawText("Assistants :", rx, ry, rosterHeaderPaint)
            ry += 11f
            ChuSbaRosterConstants.ASSISTANTS.forEach { assistant ->
                canvas.drawText(assistant, rx, ry, rosterBoldPaint)
                ry += 10.2f
            }
            ry += 5f

            canvas.drawText("Résidents :", rx, ry, rosterHeaderPaint)
            ry += 10.5f
            ChuSbaRosterConstants.RESIDENTS.forEach { resident ->
                if (ry < 790f) {
                    canvas.drawText(resident, rx, ry, rosterItemPaint)
                    ry += 9.2f
                }
            }

            contentX = 162f
            contentWidth = (565f - contentX).toInt()
            cy = 124f
        }

        fun startContinuationPage() {
            drawPageFooter(isContinuation = true)
            pdfDocument.finishPage(currentPage)
            currentPageNum++
            currentPage = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNum).create())
            canvas = currentPage.canvas

            // Continuation Running Header
            canvas.drawRoundRect(RectF(28f, 24f, 567f, 52f), 6f, 6f, lightHeaderFill)
            canvas.drawRect(28f, 24f, 32f, 52f, accentStripePaint)
            val contHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = navyColor
                textSize = 9.5f
                typeface = serifBold
            }
            canvas.drawText(
                "${ChuSbaRosterConstants.HOSPITAL_NAME} — ${draft.templateType.docHeaderTitle} (${chart.patient.nameOrInitials})",
                40f,
                41f,
                contHeaderPaint
            )
            val pageTag = "Page $currentPageNum"
            val pw = contHeaderPaint.measureText(pageTag)
            canvas.drawText(pageTag, 558f - pw, 41f, contHeaderPaint)

            contentX = 34f
            contentWidth = (565f - contentX).toInt()
            cy = 66f
        }

        fun ensureSpace(neededHeight: Float) {
            if (cy + neededHeight > maxBodyY) {
                startContinuationPage()
            }
        }

        val bodyTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(17, 24, 39)
            textSize = 9.6f
            typeface = serifRegular
        }
        val sectionHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyColor
            textSize = 10.0f
            typeface = sansBold
        }

        fun drawSectionHeader(title: String) {
            ensureSpace(36f)
            cy += 3f
            val barRect = RectF(contentX, cy, contentX + contentWidth, cy + 17f)
            canvas.drawRoundRect(barRect, 4f, 4f, lightHeaderFill)
            canvas.drawRect(contentX, cy, contentX + 3.5f, cy + 17f, accentStripePaint)
            canvas.drawText(title.uppercase(Locale.FRANCE), contentX + 9f, cy + 12.2f, sectionHeaderPaint)
            cy += 21f
        }

        fun drawStructuredSectionBody(rawText: String) {
            val lines = parseStructuredLines(rawText)
            for (line in lines) {
                val spanBuilder = SpannableStringBuilder()
                val bulletPrefix = if (line.isBullet) "• " else ""
                if (line.boldPrefix != null) {
                    val fullPrefix = "$bulletPrefix${line.boldPrefix} "
                    spanBuilder.append(fullPrefix)
                    spanBuilder.setSpan(
                        StyleSpan(Typeface.BOLD),
                        0,
                        fullPrefix.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    spanBuilder.setSpan(
                        ForegroundColorSpan(navyColor),
                        0,
                        fullPrefix.length,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    spanBuilder.append(line.bodyText)
                } else {
                    spanBuilder.append("$bulletPrefix${line.bodyText}")
                }

                val indentPx = if (line.isBullet) 6f else 0f
                val effectiveWidth = (contentWidth - indentPx.toInt()).coerceAtLeast(120)
                val layout = StaticLayout.Builder
                    .obtain(spanBuilder, 0, spanBuilder.length, bodyTextPaint, effectiveWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(1.4f, 1.05f)
                    .setIncludePad(false)
                    .build()

                ensureSpace(layout.height + 5f)
                canvas.save()
                canvas.translate(contentX + indentPx, cy)
                layout.draw(canvas)
                canvas.restore()
                cy += layout.height + 4.5f
            }
            cy += 3f
        }

        // Start Page 1
        drawFirstPageHeaderAndRoster()

        when (draft.templateType) {
            ChuReportTemplateType.CERTIFICAT, ChuReportTemplateType.CERTIFICAT_REPOS -> {
                drawStructuredSectionBody(draft.introParagraph)
                cy += 8f
                drawStructuredSectionBody(draft.closingOrReferralText)
                ensureSpace(64f)
                val sigY = cy + 24f
                val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = navyColor
                    textSize = 10.2f
                    typeface = serifBold
                }
                canvas.drawText("Le Médecin Chef :", contentX, sigY, sigPaint)
                canvas.drawText(draft.chiefDoctorName, contentX, sigY + 14f, bodyTextPaint)
                canvas.drawText("Le Médecin :", contentX + contentWidth - 150f, sigY, sigPaint)
                canvas.drawText(draft.attendingDoctorName, contentX + contentWidth - 150f, sigY + 14f, bodyTextPaint)
            }
            else -> {
                if (draft.introParagraph.isNotBlank()) {
                    drawSectionHeader("Motif & Synthèse d'Admission")
                    drawStructuredSectionBody(draft.introParagraph)
                }
                if (draft.antecedentsText.isNotBlank()) {
                    drawSectionHeader("Antécédents & Facteurs de Risque")
                    drawStructuredSectionBody(draft.antecedentsText)
                }
                if (draft.clinicalStateText.isNotBlank()) {
                    val clinTitle = if (draft.templateType == ChuReportTemplateType.HOSPITALISATION) {
                        "Examen & État Clinique"
                    } else {
                        "État Clinique"
                    }
                    drawSectionHeader(clinTitle)
                    drawStructuredSectionBody(draft.clinicalStateText)
                }
                if (draft.includeEcgSection) {
                    if (draft.ecgAdmissionText.isNotBlank()) {
                        val ecgTitle = if (draft.templateType == ChuReportTemplateType.HOSPITALISATION) {
                            "Électrocardiogramme (ECG d'Admission)"
                        } else {
                            "Électrocardiogramme (ECG 12 Dérivations)"
                        }
                        drawSectionHeader(ecgTitle)
                        drawStructuredSectionBody(draft.ecgAdmissionText)
                    }
                    if (draft.templateType == ChuReportTemplateType.HOSPITALISATION && draft.ecgDischargeText.isNotBlank()) {
                        drawSectionHeader("Électrocardiogramme de Sortie / Contrôle")
                        drawStructuredSectionBody(draft.ecgDischargeText)
                    }
                }
                if (draft.includeEchoSection && draft.echoText.isNotBlank()) {
                    drawSectionHeader("Échocardiographie Doppler Transthoracique")
                    drawStructuredSectionBody(draft.echoText)
                }
                if (draft.includeBiologySection && draft.biologyText.isNotBlank()) {
                    drawSectionHeader("Bilan Biologique")
                    drawStructuredSectionBody(draft.biologyText)
                }
                if (draft.includeTreatmentSection && draft.treatmentText.isNotBlank()) {
                    drawSectionHeader(draft.treatmentTitle.removeSuffix(":"))
                    drawStructuredSectionBody(draft.treatmentText)
                }
                if (draft.closingOrReferralText.isNotBlank()) {
                    drawSectionHeader("Conclusion & Conduite à Tenir")
                    drawStructuredSectionBody(draft.closingOrReferralText)
                }

                // Doctor Signature Box (Never overlaps text or footer)
                ensureSpace(52f)
                val sigY = cy + 16f
                val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = navyColor
                    textSize = 10.0f
                    typeface = serifBold
                    isUnderlineText = true
                }
                val sigDocPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.BLACK
                    textSize = 9.8f
                    typeface = serifBold
                }
                val sigX = (contentX + contentWidth - 210f).coerceAtLeast(contentX)
                canvas.drawText("Le Médecin / Service de Cardiologie :", sigX, sigY, sigPaint)
                canvas.drawText(draft.attendingDoctorName, sigX, sigY + 14f, sigDocPaint)
                cy = sigY + 26f
            }
        }

        drawPageFooter(isContinuation = false)
        pdfDocument.finishPage(currentPage)
        FileOutputStream(outFile).use { pdfDocument.writeTo(it) }
        pdfDocument.close()

        saveCopyToDownloads(context, outFile, MIME_PDF)
        outFile
    }

    fun openExportedFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            Toast.makeText(
                context,
                "Enregistré dans Téléchargements/CardioWard : ${file.name}",
                Toast.LENGTH_LONG
            ).show()
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                clipData = ClipData.newRawUri(file.name, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(viewIntent)
            } catch (_: Exception) {
                shareExportedFile(context, file, mimeType, chooserTitle)
            }
        }.onFailure {
            shareExportedFile(context, file, mimeType, chooserTitle)
        }
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            Toast.makeText(
                context,
                "Enregistré dans Téléchargements/CardioWard : ${file.name}",
                Toast.LENGTH_LONG
            ).show()
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(file.name, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.onFailure { err ->
            Toast.makeText(context, "Fichier généré : ${file.name} (${err.localizedMessage})", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun GeminiPatientAssistantDialog(
    chart: PatientCompleteChart,
    initialMode: String = "MANAGEMENT", // "MANAGEMENT" or "ANALYSIS"
    onDismiss: () -> Unit,
    onSaveNoteToChart: (ClinicalNoteEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedMode by remember { mutableStateOf(initialMode) }
    var customQuestion by remember { mutableStateOf("") }
    var attachPatientPhotos by remember { mutableStateOf(true) }
    var pastedGeminiResponse by remember { mutableStateOf("") }
    var showPromptPreview by remember { mutableStateOf(false) }

    val patientPhotos = remember(chart.patient.attachments) {
        GeminiPatientClinicalAssistant.collectPatientPhotoFiles(context, chart)
    }

    val activePrompt = remember(chart, selectedMode, customQuestion) {
        if (selectedMode == "ANALYSIS") {
            GeminiPatientClinicalAssistant.buildAnalysisPrompt(chart, customQuestion)
        } else {
            GeminiPatientClinicalAssistant.buildManagementPrompt(chart, customQuestion)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    CardioTheme.colors.headerGradientStart,
                                    CardioTheme.colors.headerGradientEnd,
                                    MaterialTheme.colorScheme.primary
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "🤖 ASSISTANT CLINIQUE IA GEMINI LOCAL",
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "${chart.patient.nameOrInitials} (${chart.patient.age} ans) • Ch ${chart.patient.roomNumber}-${chart.patient.bedNumber}",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mode Selector: Management vs Analysis
                    Text(
                        "1. Choisissez le type d'expertise à demander à l'application Gemini :",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isMgmt = selectedMode == "MANAGEMENT"
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedMode = "MANAGEMENT" },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMgmt) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isMgmt) 2.dp else 1.dp,
                                color = if (isMgmt) MaterialTheme.colorScheme.primary else CardioTheme.colors.cardBorder
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "🩺 Conduite à Tenir (Management)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (isMgmt) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Adaptation des doses (DFG/K+/TA/FEVG), bilans urgents, recommandations ESC & plan de sortie",
                                    fontSize = 11.sp,
                                    color = CardioTheme.colors.subtleText,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        val isAnalysis = selectedMode == "ANALYSIS"
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedMode = "ANALYSIS" },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAnalysis) CardioTheme.colors.infoContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isAnalysis) 2.dp else 1.dp,
                                color = if (isAnalysis) CardioTheme.colors.info else CardioTheme.colors.cardBorder
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "🔬 Analyse Bio, Écho & ECG",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (isAnalysis) CardioTheme.colors.info else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Cinétique biologique complète, interprétation écho/ECG, corrélation physiopathologique",
                                    fontSize = 11.sp,
                                    color = CardioTheme.colors.subtleText,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }

                    // Summary of patient data included
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, CardioTheme.colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "📋 Données du patient envoyées automatiquement à Gemini :",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val activeMedsCount = GeminiPatientClinicalAssistant.collectActiveMedications(chart).size
                            Text(
                                "• Identité, Constantes (${chart.patient.admissionSystolicBpMmHg}/${chart.patient.admissionDiastolicBpMmHg} mmHg, ${chart.patient.admissionHeartRateBpm} bpm), Diagnostics & ATCD\n" +
                                    "• ${chart.labResults.size} bilan(s) biologique(s) complet(s) + paramètres complémentaires\n" +
                                    "• ${chart.echoReports.size} échocardiographie(s) + ${chart.clinicalNotes.size} note(s) clinique(s) / ECG\n" +
                                    "• $activeMedsCount médicament(s) actif(s) en cours",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                            if (patientPhotos.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = attachPatientPhotos,
                                        onCheckedChange = { attachPatientPhotos = it }
                                    )
                                    Text(
                                        "Joindre les ${patientPhotos.size} photo(s) du dossier (ECG, bilans, écho) à Gemini",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Optional custom question
                    OutlinedTextField(
                        value = customQuestion,
                        onValueChange = { customQuestion = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Question clinique spécifique (optionnel)") },
                        placeholder = { Text("Ex: Faut-il introduire la spironolactone vu la créatinine et le K+ ? Conduite devant la cytolyse hépatique ?") },
                        minLines = 2
                    )

                    // Action Buttons to Launch Local Gemini App
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val filesToSend = if (attachPatientPhotos) patientPhotos.take(10) else emptyList()
                                GeminiFrenchClinicalExtractor.launchLocalGeminiWithDocument(
                                    context = context,
                                    photoFiles = filesToSend,
                                    promptText = activePrompt,
                                    preferDirectGeminiPackage = true
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (selectedMode == "ANALYSIS") "Ouvrir Gemini (Analyse)" else "Ouvrir Gemini (Conduite à Tenir)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("CARDIOWARD_GEMINI_PROMPT", activePrompt))
                                Toast.makeText(context, "Prompt + Dossier copiés dans le presse-papiers !", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copier", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    TextButton(
                        onClick = { showPromptPreview = !showPromptPreview },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            if (showPromptPreview) "▲ Masquer l'aperçu du prompt envoyé à Gemini" else "▼ Voir l'aperçu du dossier & prompt envoyé à Gemini",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CardioTheme.colors.subtleText
                        )
                    }

                    if (showPromptPreview) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = activePrompt,
                                modifier = Modifier.padding(10.dp),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(color = CardioTheme.colors.cardBorder)

                    // Paste back Gemini's answer & save to patient's clinical notes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "2. Enregistrer la réponse de Gemini dans le dossier :",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clipText = cb.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                if (clipText.isNotBlank()) {
                                    pastedGeminiResponse = clipText
                                    Toast.makeText(context, "Réponse collée depuis le presse-papiers !", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Presse-papiers vide", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Coller", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedTextField(
                        value = pastedGeminiResponse,
                        onValueChange = { pastedGeminiResponse = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Collez ici l'analyse ou la conduite à tenir générée par Gemini") },
                        minLines = 4
                    )

                    Button(
                        onClick = {
                            if (pastedGeminiResponse.isBlank()) {
                                Toast.makeText(context, "Veuillez d'abord coller la réponse de Gemini.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val titleLabel = if (selectedMode == "ANALYSIS") "Analyse Biologique, Écho & ECG (IA Gemini)" else "Conduite à Tenir & Optimisation Thérapeutique (IA Gemini)"
                            val newNote = ClinicalNoteEntity(
                                patientId = chart.patient.patientId,
                                timestampEpochMillis = System.currentTimeMillis(),
                                authorPhysician = "${chart.patient.attendingPhysician} (Assistant IA Gemini)",
                                subjective = customQuestion.ifBlank { titleLabel },
                                objective = "Synthèse basée sur ${chart.labResults.size} bilan(s) et ${chart.echoReports.size} écho(s)",
                                assessment = if (selectedMode == "ANALYSIS") pastedGeminiResponse.trim() else titleLabel,
                                plan = if (selectedMode == "MANAGEMENT") pastedGeminiResponse.trim() else "Voir analyse détaillée ci-dessus."
                            )
                            onSaveNoteToChart(newNote)
                            Toast.makeText(context, "Enregistré dans les Notes Cliniques du patient !", Toast.LENGTH_LONG).show()
                            onDismiss()
                        },
                        enabled = pastedGeminiResponse.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Enregistrer dans les Notes / Plan du Patient", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun ChuSbaReportGeneratorDialog(
    chart: PatientCompleteChart,
    initialTemplate: ChuReportTemplateType = if (chart.patient.isAmbulatoryOutpatient) ChuReportTemplateType.CONSULTATION else ChuReportTemplateType.HOSPITALISATION,
    onSaveNoteToChart: ((ClinicalNoteEntity) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTemplate by remember(chart, initialTemplate) { mutableStateOf(initialTemplate) }
    var draft by remember(chart, initialTemplate) {
        mutableStateOf(
            GeminiPatientClinicalAssistant.buildInitialChuReportDraft(
                chart = chart,
                templateType = initialTemplate
            )
        )
    }

    // Integrated Local Gemini AI Studio state
    var selectedAiMode by remember { mutableStateOf(GeminiReportAiMode.REPORT_FULL) }
    var customGeminiInstruction by remember { mutableStateOf("") }
    var attachPhotosToGemini by remember { mutableStateOf(true) }
    var pastedGeminiReportText by remember { mutableStateOf("") }
    var showGeminiStudioOptions by remember { mutableStateOf(false) }
    var ecgQuickTarget by remember { mutableStateOf("ADMISSION") } // "ADMISSION" or "SORTIE"

    val allPatientPhotos = remember(chart.patient.attachments) {
        GeminiPatientClinicalAssistant.collectPatientPhotoFiles(context, chart)
    }
    val ecgPriorityPhotos = remember(chart.patient.attachments) {
        GeminiPatientClinicalAssistant.collectEcgPhotoFiles(context, chart)
    }

    val ecgQuickTemplates = remember(chart.patient.admissionHeartRateBpm) {
        val hr = chart.patient.admissionHeartRateBpm
        listOf(
            "RS Normal" to "• Rythme régulier sinusal à $hr bpm.\n• Axe du cœur normal, espace PR constant à 160 ms, QRS fins (<100 ms).\n• Repolarisation sans anomalie, QTc normal.",
            "ACFA" to "• Arythmie complète par fibrillation atriale (ACFA) à cadence ventriculaire moyenne à $hr bpm.\n• Axe normal, QRS fins, absence de trouble aigu de la repolarisation.",
            "STEMI Antérieur" to "• Rythme sinusal à $hr bpm.\n• Courant de lésion sous-épicardique (sus-décalage convexe du segment ST) en territoire antérieur étendu (V1-V6, DI, aVL) avec miroir inférieur.",
            "STEMI Inférieur" to "• Rythme sinusal à $hr bpm.\n• Courant de lésion sous-épicardique (sus-décalage du segment ST) en territoire inférieur (DII, DIII, aVF) avec miroir en DI-aVL.",
            "NSTEMI Sous-ST" to "• Rythme régulier sinusal à $hr bpm.\n• Sous-décalage horizontal du segment ST et inversion symétrique des ondes T d'allure ischémique.",
            "Sortie SCA" to "• Rythme régulier sinusal à 68 bpm.\n• Régression complète du sus-décalage du segment ST, ondes T négatives séquellaires dans le territoire revascularisé, QTc normal.",
            "BAV III Complet" to "• Dissociation auriculo-ventriculaire complète (BAV du 3e degré) avec rythme d'échappement ventriculaire lent à $hr bpm.",
            "BBG Complet" to "• Rythme régulier sinusal à $hr bpm.\n• Bloc de branche gauche complet (QRS larges ≥ 120 ms, aspect QS en V1 et onde R exclusive rabotée en V5-V6, DI, aVL) avec troubles secondaires de la repolarisation.",
            "BBD Complet" to "• Rythme régulier sinusal à $hr bpm.\n• Bloc de branche droit complet (QRS ≥ 120 ms, aspect rsR' en V1-V2 et onde S empâtée en V5-V6).",
            "Pacemaker" to "• Rythme électro-entraîné régulier sur stimulateur cardiaque à $hr bpm.\n• Bonne capture et bonne détection, sans anomalie de la repolarisation.",
            "HVG Sokolow" to "• Rythme régulier sinusal à $hr bpm.\n• Hypertrophie ventriculaire gauche électrique (indice de Sokolow-Lyon > 35 mm / Cornell positif) avec surcharge systolique.",
            "Péricardite" to "• Rythme sinusal à $hr bpm.\n• Sus-décalage diffus concave en haut du segment ST sans image en miroir avec sous-décalage de PQ."
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.97f)
                .fillMaxHeight(0.95f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    CardioTheme.colors.headerGradientStart,
                                    CardioTheme.colors.headerGradientEnd,
                                    Color(0xFF0D9488)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "📄 RAPPORTS OFFICIELS & STUDIO IA — CHU SIDI BEL-ABBÈS",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                "Service de Cardiologie (Dr BENDAOUD.L) • Word (.docx) & PDF Multi-Pages",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Template Switcher (6 CHU SBA Models)
                    Text(
                        "1. Modèle de Rapport CHU Hassani Abdelkader Sidi Bel-Abbès :",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ChuReportTemplateType.entries.forEach { tmpl ->
                            FilterChip(
                                selected = selectedTemplate == tmpl,
                                onClick = {
                                    selectedTemplate = tmpl
                                    draft = GeminiPatientClinicalAssistant.buildInitialChuReportDraft(chart, tmpl)
                                },
                                label = {
                                    Text(
                                        tmpl.badgeLabel,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                            )
                        }
                    }

                    // Action bar: Open/View Word (.docx) & PDF (.pdf) + Share buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val docFile = ChuSbaReportExporter.exportWordDocFile(context, chart, draft)
                                    ChuSbaReportExporter.openExportedFile(
                                        context = context,
                                        file = docFile,
                                        mimeType = ChuSbaReportExporter.MIME_WORD_DOCX,
                                        chooserTitle = "Ouvrir le Rapport Word (.docx)"
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Word (.docx)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                        }

                        OutlinedIconButton(
                            onClick = {
                                scope.launch {
                                    val docFile = ChuSbaReportExporter.exportWordDocFile(context, chart, draft)
                                    ChuSbaReportExporter.shareExportedFile(
                                        context = context,
                                        file = docFile,
                                        mimeType = ChuSbaReportExporter.MIME_WORD_DOCX,
                                        chooserTitle = "Partager le Rapport Word (.docx)"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Partager Word", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    val pdfFile = ChuSbaReportExporter.exportPdfFile(context, chart, draft)
                                    ChuSbaReportExporter.openExportedFile(
                                        context = context,
                                        file = pdfFile,
                                        mimeType = ChuSbaReportExporter.MIME_PDF,
                                        chooserTitle = "Ouvrir le Rapport PDF (.pdf)"
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("PDF (.pdf)", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
                        }

                        OutlinedIconButton(
                            onClick = {
                                scope.launch {
                                    val pdfFile = ChuSbaReportExporter.exportPdfFile(context, chart, draft)
                                    ChuSbaReportExporter.shareExportedFile(
                                        context = context,
                                        file = pdfFile,
                                        mimeType = ChuSbaReportExporter.MIME_PDF,
                                        chooserTitle = "Partager le Rapport PDF (.pdf)"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Partager PDF", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    // COMPACT INTEGRATED LOCAL GEMINI AI STUDIO CARD (Never stretches vertically)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🤖 2. Studio IA Gemini Local (Rédaction & ECG)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { showGeminiStudioOptions = !showGeminiStudioOptions },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text(
                                        text = if (showGeminiStudioOptions) "▲ Réduire" else "▼ Options / Texte",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // 5 AI Mode Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GeminiReportAiMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = selectedAiMode == mode,
                                        onClick = { selectedAiMode = mode },
                                        label = {
                                            Text(
                                                mode.shortBadge,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    )
                                }
                            }

                            // 1-Click Action Row: Open Gemini, Copy Prompt, Paste & Distribute 1-Click
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val prompt = GeminiPatientClinicalAssistant.buildGeminiReportStudioPrompt(
                                            chart = chart,
                                            templateType = selectedTemplate,
                                            aiMode = selectedAiMode,
                                            extraInstruction = customGeminiInstruction
                                        )
                                        val photosToSend = if (!attachPhotosToGemini) {
                                            emptyList()
                                        } else if (selectedAiMode == GeminiReportAiMode.ECG_READER) {
                                            ecgPriorityPhotos.take(6)
                                        } else {
                                            allPatientPhotos.take(8)
                                        }
                                        GeminiFrenchClinicalExtractor.launchLocalGeminiWithDocument(
                                            context = context,
                                            photoFiles = photosToSend,
                                            promptText = prompt,
                                            preferDirectGeminiPackage = true
                                        )
                                    },
                                    modifier = Modifier.weight(1.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (selectedAiMode == GeminiReportAiMode.ECG_READER) "Lire ECG IA" else "Ouvrir Gemini",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val prompt = GeminiPatientClinicalAssistant.buildGeminiReportStudioPrompt(
                                            chart = chart,
                                            templateType = selectedTemplate,
                                            aiMode = selectedAiMode,
                                            extraInstruction = customGeminiInstruction
                                        )
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("CHU_REPORT_GEMINI_PROMPT", prompt))
                                        Toast.makeText(context, "Prompt copié dans le presse-papiers !", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(9.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Copier", fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                }

                                Button(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = cb.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                        if (clip.isNotBlank()) {
                                            pastedGeminiReportText = clip
                                            draft = GeminiPatientClinicalAssistant.parseGeminiResponseIntoReportFields(
                                                rawResponse = clip,
                                                currentDraft = draft,
                                                aiMode = selectedAiMode
                                            )
                                            Toast.makeText(
                                                context,
                                                "✨ Réponse Gemini collée et répartie dans le rapport !",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            showGeminiStudioOptions = true
                                            Toast.makeText(context, "Presse-papiers vide. Collez la réponse ci-dessous.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1.1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                ) {
                                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Coller 1-Clic", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, maxLines = 1)
                                }
                            }

                            if (showGeminiStudioOptions || pastedGeminiReportText.isNotBlank()) {
                                HorizontalDivider(color = CardioTheme.colors.cardBorder)

                                if (allPatientPhotos.isNotEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Checkbox(
                                            checked = attachPhotosToGemini,
                                            onCheckedChange = { attachPhotosToGemini = it }
                                        )
                                        Text(
                                            text = "Joindre les ${allPatientPhotos.size} photo(s) du dossier (ECG, bilans, écho)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = customGeminiInstruction,
                                    onValueChange = { customGeminiInstruction = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Consigne spécifique pour Gemini (optionnel)") },
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = pastedGeminiReportText,
                                    onValueChange = { pastedGeminiReportText = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Réponse de Gemini (collez ici si besoin)") },
                                    minLines = 2,
                                    maxLines = 4
                                )

                                if (pastedGeminiReportText.isNotBlank()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                draft = GeminiPatientClinicalAssistant.parseGeminiResponseIntoReportFields(
                                                    rawResponse = pastedGeminiReportText,
                                                    currentDraft = draft,
                                                    aiMode = selectedAiMode
                                                )
                                                Toast.makeText(
                                                    context,
                                                    "✨ Champs du rapport mis à jour !",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondary,
                                                contentColor = MaterialTheme.colorScheme.onSecondary
                                            )
                                        ) {
                                            Text("🧩 Appliquer aux Champs", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                                        }

                                        if (onSaveNoteToChart != null) {
                                            OutlinedButton(
                                                onClick = {
                                                    val note = ClinicalNoteEntity(
                                                        patientId = chart.patient.patientId,
                                                        timestampEpochMillis = System.currentTimeMillis(),
                                                        authorPhysician = "${draft.attendingDoctorName.ifBlank { chart.patient.attendingPhysician }} (Gemini IA)",
                                                        subjective = "Synthèse Rapport / ECG (${selectedAiMode.shortBadge})",
                                                        objective = "[ECG Admission] : ${draft.ecgAdmissionText}\n[ECG Sortie] : ${draft.ecgDischargeText}",
                                                        assessment = pastedGeminiReportText.trim(),
                                                        plan = draft.treatmentText
                                                    )
                                                    onSaveNoteToChart(note)
                                                    Toast.makeText(context, "Enregistré dans le dossier patient !", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text("💾 Sauver Dossier", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Editable Fields Card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, CardioTheme.colors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "3. Aperçu & Édition du ${selectedTemplate.docHeaderTitle}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Section Visibility Toggles
                            if (selectedTemplate != ChuReportTemplateType.CERTIFICAT && selectedTemplate != ChuReportTemplateType.CERTIFICAT_REPOS) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Sections :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CardioTheme.colors.subtleText)
                                    FilterChip(
                                        selected = draft.includeEcgSection,
                                        onClick = { draft = draft.copy(includeEcgSection = !draft.includeEcgSection) },
                                        label = { Text("⚡ ECG", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    )
                                    FilterChip(
                                        selected = draft.includeEchoSection,
                                        onClick = { draft = draft.copy(includeEchoSection = !draft.includeEchoSection) },
                                        label = { Text("🫀 Écho", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    )
                                    FilterChip(
                                        selected = draft.includeBiologySection,
                                        onClick = { draft = draft.copy(includeBiologySection = !draft.includeBiologySection) },
                                        label = { Text("🧪 Biologie", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    )
                                    FilterChip(
                                        selected = draft.includeTreatmentSection,
                                        onClick = { draft = draft.copy(includeTreatmentSection = !draft.includeTreatmentSection) },
                                        label = { Text("💊 Traitement", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = draft.dossierNumber,
                                    onValueChange = { draft = draft.copy(dossierNumber = it) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Numéro du dossier") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = draft.reportDateStr,
                                    onValueChange = { draft = draft.copy(reportDateStr = it) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Sidi Bel Abbès, le") },
                                    singleLine = true
                                )
                            }

                            OutlinedTextField(
                                value = draft.introParagraph,
                                onValueChange = { draft = draft.copy(introParagraph = it) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Paragraphe d'introduction (Identité, Dates, Motif d'hospitalisation)") },
                                minLines = 2
                            )

                            if (selectedTemplate != ChuReportTemplateType.CERTIFICAT && selectedTemplate != ChuReportTemplateType.CERTIFICAT_REPOS) {
                                OutlinedTextField(
                                    value = draft.antecedentsText,
                                    onValueChange = { draft = draft.copy(antecedentsText = it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Antécédents et FdR") },
                                    minLines = 2
                                )

                                OutlinedTextField(
                                    value = draft.clinicalStateText,
                                    onValueChange = { draft = draft.copy(clinicalStateText = it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("État clinique") },
                                    minLines = 2
                                )

                                // ORGANIZED INTELLIGENT ECG COMPOSER & RECOGNITION BLOCK (Never stretches vertically)
                                if (draft.includeEcgSection) {
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = CardioTheme.colors.warningContainer.copy(alpha = 0.55f)),
                                        border = BorderStroke(1.dp, CardioTheme.colors.warning.copy(alpha = 0.55f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "⚡ Électrocardiogramme (ECG 12 Dérivations)",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp,
                                                    color = CardioTheme.colors.warning,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(
                                                    onClick = {
                                                        draft = draft.copy(
                                                            ecgAdmissionText = GeminiPatientClinicalAssistant.formatCleanClinicalText(draft.ecgAdmissionText),
                                                            ecgDischargeText = GeminiPatientClinicalAssistant.formatCleanClinicalText(draft.ecgDischargeText)
                                                        )
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                    modifier = Modifier.height(28.dp)
                                                ) {
                                                    Text(
                                                        "🧹 Structurer",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = CardioTheme.colors.warning
                                                    )
                                                }
                                            }

                                            if (selectedTemplate == ChuReportTemplateType.HOSPITALISATION) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "Insérer modèle dans :",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CardioTheme.colors.warning
                                                    )
                                                    FilterChip(
                                                        selected = ecgQuickTarget == "ADMISSION",
                                                        onClick = { ecgQuickTarget = "ADMISSION" },
                                                        label = { Text("ECG Admission", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                                    )
                                                    FilterChip(
                                                        selected = ecgQuickTarget == "SORTIE",
                                                        onClick = { ecgQuickTarget = "SORTIE" },
                                                        label = { Text("ECG Sortie", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                                    )
                                                }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                ecgQuickTemplates.forEach { (badge, ecgText) ->
                                                    AssistChip(
                                                        onClick = {
                                                            if (selectedTemplate == ChuReportTemplateType.HOSPITALISATION && ecgQuickTarget == "SORTIE") {
                                                                draft = draft.copy(ecgDischargeText = ecgText)
                                                            } else {
                                                                draft = draft.copy(ecgAdmissionText = ecgText)
                                                            }
                                                        },
                                                        label = { Text("+ $badge", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                                    )
                                                }
                                            }

                                            OutlinedTextField(
                                                value = draft.ecgAdmissionText,
                                                onValueChange = { draft = draft.copy(ecgAdmissionText = it) },
                                                modifier = Modifier.fillMaxWidth(),
                                                label = {
                                                    Text(
                                                        if (selectedTemplate == ChuReportTemplateType.HOSPITALISATION)
                                                            "Électrocardiogramme à l'admission"
                                                        else "Électrocardiogramme (12 dérivations)"
                                                    )
                                                },
                                                minLines = 3
                                            )

                                            if (selectedTemplate == ChuReportTemplateType.HOSPITALISATION) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.End
                                                ) {
                                                    TextButton(
                                                        onClick = { draft = draft.copy(ecgDischargeText = draft.ecgAdmissionText) },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                        modifier = Modifier.height(26.dp)
                                                    ) {
                                                        Text(
                                                            "⤵ Copier l'ECG d'admission vers la sortie",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = CardioTheme.colors.warning
                                                        )
                                                    }
                                                }
                                                OutlinedTextField(
                                                    value = draft.ecgDischargeText,
                                                    onValueChange = { draft = draft.copy(ecgDischargeText = it) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    label = { Text("Électrocardiogramme à la sortie") },
                                                    minLines = 3
                                                )
                                            }
                                        }
                                    }
                                }

                                if (draft.includeEchoSection) {
                                    OutlinedTextField(
                                        value = draft.echoText,
                                        onValueChange = { draft = draft.copy(echoText = it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Échocardiographie (VG, FEVG, Cinétique, PRVG, Valves, VD, VCI, Péricarde)") },
                                        minLines = 5
                                    )
                                }

                                if (draft.includeBiologySection) {
                                    OutlinedTextField(
                                        value = draft.biologyText,
                                        onValueChange = { draft = draft.copy(biologyText = it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Bilan biologique") },
                                        minLines = 1
                                    )
                                }

                                if (draft.includeTreatmentSection) {
                                    OutlinedTextField(
                                        value = draft.treatmentText,
                                        onValueChange = { draft = draft.copy(treatmentText = it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text(draft.treatmentTitle) },
                                        minLines = 4
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = draft.closingOrReferralText,
                                onValueChange = { draft = draft.copy(closingOrReferralText = it) },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text(
                                        when (selectedTemplate) {
                                            ChuReportTemplateType.HOSPITALISATION -> "Conclusion de sortie (carton de sortie, ordonnance, RDV)"
                                            ChuReportTemplateType.CONSULTATION -> "Conduite à tenir de consultation & consignes"
                                            ChuReportTemplateType.EXPLORATION -> "Motif d'exploration (ex: Je vous le confie pour un coroscanner...)"
                                            ChuReportTemplateType.CERTIFICAT -> "Indication médicale & Traitement spécifique"
                                            ChuReportTemplateType.LETTRE_LIAISON -> "Formule de liaison confraternelle"
                                            ChuReportTemplateType.CERTIFICAT_REPOS -> "Durée de repos prescrite et mentions légales"
                                        }
                                    )
                                },
                                minLines = 3
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (selectedTemplate == ChuReportTemplateType.CERTIFICAT || selectedTemplate == ChuReportTemplateType.CERTIFICAT_REPOS) {
                                    OutlinedTextField(
                                        value = draft.chiefDoctorName,
                                        onValueChange = { draft = draft.copy(chiefDoctorName = it) },
                                        modifier = Modifier.weight(1f),
                                        label = { Text("Le médecin chef") },
                                        singleLine = true
                                    )
                                }
                                OutlinedTextField(
                                    value = draft.attendingDoctorName,
                                    onValueChange = { draft = draft.copy(attendingDoctorName = it) },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Le médecin traitant") },
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
