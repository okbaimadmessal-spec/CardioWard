package com.cardioward.local.data.repository

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.cardioward.local.data.local.dao.ClinicalNoteDao
import com.cardioward.local.data.local.dao.EchoReportDao
import com.cardioward.local.data.local.dao.LabResultDao
import com.cardioward.local.data.local.dao.PatientCompleteChart
import com.cardioward.local.data.local.dao.PatientDao
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.PatientEntity
import com.cardioward.local.domain.calculator.ClinicalCalculators
import com.cardioward.local.ui.screens.GeneralRoundNoteItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class EncryptedWardBackupPayload(
    val exportedAtEpochMillis: Long,
    val appVersion: String = "1.0.0-offline",
    val patients: List<PatientEntity>,
    val labs: List<LabResultEntity>,
    val echos: List<EchoReportEntity>,
    val notes: List<ClinicalNoteEntity>,
    val roundNotes: List<GeneralRoundNoteItem> = emptyList()
)

@Singleton
class CardioWardRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val patientDao: PatientDao,
    private val labResultDao: LabResultDao,
    private val echoReportDao: EchoReportDao,
    private val clinicalNoteDao: ClinicalNoteDao
) {
    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // --- Reactive Ward & Patient Streams ---

    fun observeActiveWardCharts(): Flow<List<PatientCompleteChart>> =
        patientDao.observeActiveWardPatientsWithCharts()

    /** Active + discharged patients (discharged ones sorted last). */
    fun observeAllCharts(): Flow<List<PatientCompleteChart>> =
        patientDao.observeAllPatientsWithCharts()

    fun observePatientChart(patientId: String): Flow<PatientCompleteChart?> =
        patientDao.observePatientCompleteChart(patientId)

    fun observePatientLabs(patientId: String): Flow<List<LabResultEntity>> =
        labResultDao.observePatientLabsChronological(patientId)

    fun observeEchoReports(patientId: String): Flow<List<EchoReportEntity>> =
        echoReportDao.observeEchoReportsForPatient(patientId)

    fun observeClinicalNotes(patientId: String): Flow<List<ClinicalNoteEntity>> =
        clinicalNoteDao.observeNotesForPatient(patientId)

    // --- Local Persistence Mutations ---

    suspend fun upsertPatient(patient: PatientEntity) = withContext(Dispatchers.IO) {
        patientDao.upsertPatient(patient)
    }

    /**
     * Automatically calculates eGFR via the 2021 CKD-EPI formula before saving a LabResultEntity.
     */
    suspend fun recordLabResult(
        patient: PatientEntity,
        labResult: LabResultEntity
    ) = withContext(Dispatchers.IO) {
        val autoEgfr = labResult.serumCreatinineMgDl?.let { scr ->
            ClinicalCalculators.calculateCkdEpiEgfr(scr, patient.age, patient.sex)
        }
        labResultDao.upsertLabResult(
            labResult.copy(calculatedEgfrMlMin = autoEgfr)
        )
    }

    suspend fun recordEchoReport(echoReport: EchoReportEntity) = withContext(Dispatchers.IO) {
        val (rap, pasp) = ClinicalCalculators.calculateEchoPasp(
            trVmaxMs = echoReport.trVmaxMs,
            ivcDiameterMm = echoReport.ivcDiameterMm,
            ivcCollapsibilityGreater50 = echoReport.ivcCollapsibilityGreater50
        )
        echoReportDao.upsertEchoReport(
            echoReport.copy(
                estimatedRapMmHg = rap ?: echoReport.estimatedRapMmHg,
                estimatedPaspMmHg = pasp ?: echoReport.estimatedPaspMmHg
            )
        )
    }

    // --- Deletion & Discharge ---

    suspend fun deletePatient(patientId: String) = withContext(Dispatchers.IO) {
        patientDao.deletePatient(patientId)
    }

    suspend fun setPatientDischarged(patientId: String, discharged: Boolean) =
        withContext(Dispatchers.IO) {
            patientDao.setDischarged(patientId, discharged)
        }

    suspend fun deleteLabResult(labId: String) = withContext(Dispatchers.IO) {
        labResultDao.deleteLabResult(labId)
    }

    suspend fun deleteEchoReport(echoId: String) = withContext(Dispatchers.IO) {
        echoReportDao.deleteEchoReport(echoId)
    }

    suspend fun deleteClinicalNote(noteId: String) = withContext(Dispatchers.IO) {
        clinicalNoteDao.deleteClinicalNote(noteId)
    }

    // --- One-time demo data seeding ---

    private val appPrefs by lazy {
        context.getSharedPreferences("cardioward_app_state", Context.MODE_PRIVATE)
    }

    /**
     * Returns true exactly once (first launch on an empty database), so demo patients
     * are never re-created after the user edits or deletes them.
     */
    suspend fun shouldSeedDemoData(): Boolean = withContext(Dispatchers.IO) {
        if (appPrefs.getBoolean(KEY_DEMO_SEEDED, false)) return@withContext false
        appPrefs.edit().putBoolean(KEY_DEMO_SEEDED, true).apply()
        patientDao.countPatients() == 0
    }

    suspend fun upsertClinicalNote(note: ClinicalNoteEntity) = withContext(Dispatchers.IO) {
        clinicalNoteDao.upsertClinicalNote(note)
    }

    // --- 100% Offline 1-Page Clinical PDF Discharge / Ward Summary ---

    suspend fun generateOfflineDischargePdf(chart: PatientCompleteChart): File =
        withContext(Dispatchers.IO) {
            val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "Discharge_${chart.patient.patientId}.pdf")

            val pdfDocument = PdfDocument()
            // A4 standard dimensions in PostScript points (595 x 842)
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(15, 44, 89)
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(15, 44, 89)
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val p = chart.patient
            var y = 40f

            // Header
            canvas.drawText("CARDIOWARD — COMPTE-RENDU D'HOSPITALISATION & SYNTHÈSE DE SORTIE", 36f, y, titlePaint)
            y += 16f
            canvas.drawText(
                "Généré hors-ligne : ${df.format(Date())} | ID Patient : ${p.patientId} | Cardiologue : ${p.attendingPhysician}",
                36f,
                y,
                bodyPaint
            )
            y += 10f
            canvas.drawLine(36f, y, 559f, y, linePaint)
            y += 18f

            // 1. Demographics & Admission Logistics
            canvas.drawText("1. IDENTITÉ DU PATIENT & LOGISTIQUE D'HOSPITALISATION", 36f, y, sectionPaint)
            y += 14f
            canvas.drawText(
                "Nom/Initiales : ${p.nameOrInitials}   |   Âge/Sexe : ${p.age} ans / ${p.sex.label}   |   Poids : ${p.weightKg} kg",
                36f,
                y,
                bodyPaint
            )
            y += 13f
            canvas.drawText(
                "Localisation : Chambre ${p.roomNumber} - ${p.bedNumber}   |   Statut : ${p.status.label}   |   Admis le : ${df.format(Date(p.admissionEpochMillis))}",
                36f,
                y,
                bodyPaint
            )
            y += 18f

            // 2. Diagnoses & Functional Classification
            canvas.drawText("2. DIAGNOSTICS CARDIOLOGIQUES & PROFIL HÉMODYNAMIQUE", 36f, y, sectionPaint)
            y += 14f
            canvas.drawText(
                "Diagnostics : ${p.primaryDiagnoses.joinToString { "${it.displayName} (${it.icdCode})" }}",
                36f,
                y,
                bodyPaint
            )
            y += 13f
            canvas.drawText(
                "Comorbidités : ${p.comorbidities.joinToString { it.label }.ifBlank { "Aucune enregistrée" }}",
                36f,
                y,
                bodyPaint
            )
            y += 13f
            canvas.drawText(
                "Fonctionnel / Hémodynamique : NYHA ${p.nyhaClass.grade} | CCS ${p.ccsGrade.grade} | Killip ${p.killipClass.grade} | Forrester ${p.forresterSubset.code}",
                36f,
                y,
                bodyPaint
            )
            y += 18f

            // 3. Latest Laboratory Profile
            val latestLab = chart.labResults.maxByOrNull { it.collectedAtEpochMillis }
            canvas.drawText("3. DERNIER BILAN BIOLOGIQUE", 36f, y, sectionPaint)
            y += 14f
            if (latestLab != null) {
                canvas.drawText(
                    "Troponine hs : ${latestLab.hsTroponinNgL ?: "-"} ng/L | NT-proBNP : ${latestLab.ntProBnpPgMl ?: "-"} pg/mL | Créat : ${latestLab.serumCreatinineMgDl ?: "-"} mg/dL (DFGe ${latestLab.calculatedEgfrMlMin ?: "-"} mL/min)",
                    36f,
                    y,
                    bodyPaint
                )
                y += 13f
                canvas.drawText(
                    "K+ : ${latestLab.potassiumMmolL ?: "-"} mmol/L | Na+ : ${latestLab.sodiumMmolL ?: "-"} mmol/L | Hb : ${latestLab.hemoglobinGDl ?: "-"} g/dL | INR : ${latestLab.inr ?: "-"} | LDL-C : ${latestLab.ldlCholesterolMgDl ?: "-"} mg/dL",
                    36f,
                    y,
                    bodyPaint
                )
            } else {
                canvas.drawText("Aucun bilan biologique enregistré.", 36f, y, bodyPaint)
            }
            y += 18f

            // 4. Structured Echocardiography Summary
            val latestEcho = chart.echoReports.maxByOrNull { it.examDateEpochMillis }
            canvas.drawText("4. SYNTHÈSE ÉCHOCARDIOGRAPHIQUE (ETT / ETO)", 36f, y, sectionPaint)
            y += 14f
            if (latestEcho != null) {
                canvas.drawText(
                    "${latestEcho.modality.label} (${latestEcho.lvefMethod.label}) : FEVG ${latestEcho.lvefPercent}% | DTDVG ${latestEcho.lveddMm}mm | E/e' ${latestEcho.eePrimeAverage ?: "-"} | VOGi ${latestEcho.laviMlM2 ?: "-"} mL/m²",
                    36f,
                    y,
                    bodyPaint
                )
                y += 13f
                canvas.drawText(
                    "VD & Valves : TAPSE ${latestEcho.tapseMm ?: "-"}mm | PAPs est. ${latestEcho.estimatedPaspMmHg ?: "-"} mmHg | RAo : ${latestEcho.aorticStenosis.label} | IM : ${latestEcho.mitralRegurgitation.label} | IT : ${latestEcho.tricuspidRegurgitation.label}",
                    36f,
                    y,
                    bodyPaint
                )
                y += 13f
                canvas.drawText(
                    "Conclusion : ${latestEcho.summaryConclusion.ifBlank { "Examen standard en cours d'hospitalisation." }}",
                    36f,
                    y,
                    bodyPaint
                )
            } else {
                canvas.drawText("Aucun compte-rendu d'échocardiographie enregistré.", 36f, y, bodyPaint)
            }
            y += 18f

            // 5. Clinical SOAP Assessment, Plan & Active Medications
            val latestNote = chart.clinicalNotes.maxByOrNull { it.timestampEpochMillis }
            canvas.drawText("5. SYNTHÈSE CLINIQUE, PLAN & TRAITEMENTS ACTIFS", 36f, y, sectionPaint)
            y += 14f
            if (latestNote != null) {
                canvas.drawText("Synthèse : ${latestNote.assessment.take(100)}", 36f, y, bodyPaint)
                y += 13f
                canvas.drawText("Plan : ${latestNote.plan.take(100)}", 36f, y, bodyPaint)
                y += 15f
                canvas.drawText("Traitements Actifs Hospitaliers / Ordonnance de Sortie :", 36f, y, sectionPaint)
                y += 13f
                latestNote.activeMedications.filter { it.isActive }.take(8).forEach { med ->
                    canvas.drawText("• [${med.category.label}] ${med.drugName} — ${med.doseAndRoute}", 44f, y, bodyPaint)
                    y += 12f
                }
            }

            pdfDocument.finishPage(page)
            FileOutputStream(outFile).use { pdfDocument.writeTo(it) }
            pdfDocument.close()
            outFile
        }

    // --- 100% Offline AES-256-GCM Encrypted JSON Peer-to-Peer Backup & Restore ---

    suspend fun exportEncryptedWardBackup(passphrase: CharArray): File =
        withContext(Dispatchers.IO) {
            val allCharts = patientDao.getAllPatientChartsSnapshot()
            val payload = EncryptedWardBackupPayload(
                exportedAtEpochMillis = System.currentTimeMillis(),
                patients = allCharts.map { it.patient },
                labs = allCharts.flatMap { it.labResults },
                echos = allCharts.flatMap { it.echoReports },
                notes = allCharts.flatMap { it.clinicalNotes }
            )
            val plainBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)

            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val secretKey = deriveAes256Key(passphrase, salt)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val cipherText = cipher.doFinal(plainBytes)

            val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
            val backupFile = File(exportDir, "cardioward_backup_${System.currentTimeMillis()}.cwenc")
            FileOutputStream(backupFile).use { fos ->
                fos.write(salt)
                fos.write(iv)
                fos.write(cipherText)
            }
            backupFile
        }

    suspend fun importEncryptedWardBackup(backupFile: File, passphrase: CharArray) =
        withContext(Dispatchers.IO) {
            val allBytes = backupFile.readBytes()
            require(allBytes.size > 28) { "Invalid encrypted backup file" }

            val salt = allBytes.copyOfRange(0, 16)
            val iv = allBytes.copyOfRange(16, 28)
            val cipherText = allBytes.copyOfRange(28, allBytes.size)

            val secretKey = deriveAes256Key(passphrase, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val plainJson = String(cipher.doFinal(cipherText), Charsets.UTF_8)

            val payload = json.decodeFromString<EncryptedWardBackupPayload>(plainJson)
            payload.patients.forEach { patientDao.upsertPatient(it) }
            payload.labs.forEach { labResultDao.upsertLabResult(it) }
            payload.echos.forEach { echoReportDao.upsertEchoReport(it) }
            payload.notes.forEach { clinicalNoteDao.upsertClinicalNote(it) }
        }

    private fun deriveAes256Key(passphrase: CharArray, salt: ByteArray): SecretKeySpec {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(passphrase, salt, 120_000, 256)
        val secret = factory.generateSecret(spec)
        return SecretKeySpec(secret.encoded, "AES")
    }

    private companion object {
        const val KEY_DEMO_SEEDED = "demo_data_seeded_v1"
    }
}
