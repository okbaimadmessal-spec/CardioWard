package com.cardioward.local.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Upsert
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

/**
 * Full relational snapshot of an inpatient's chart for reactive UI rendering
 * and 1-page offline PDF discharge summary generation.
 */
data class PatientCompleteChart(
    @Embedded val patient: PatientEntity,
    @Relation(
        parentColumn = "patientId",
        entityColumn = "patientId"
    )
    val labResults: List<LabResultEntity>,
    @Relation(
        parentColumn = "patientId",
        entityColumn = "patientId"
    )
    val echoReports: List<EchoReportEntity>,
    @Relation(
        parentColumn = "patientId",
        entityColumn = "patientId"
    )
    val clinicalNotes: List<ClinicalNoteEntity>
)

/*
 * NOTE: All writes use @Upsert (INSERT ... or UPDATE) instead of
 * OnConflictStrategy.REPLACE. REPLACE deletes the existing row before inserting,
 * which triggers ON DELETE CASCADE and silently wipes the patient's labs,
 * echo reports and notes every time the patient record is edited.
 */

@Dao
interface PatientDao {

    @Transaction
    @Query("SELECT * FROM patients ORDER BY isDischarged ASC, roomNumber ASC, bedNumber ASC")
    fun observeAllPatientsWithCharts(): Flow<List<PatientCompleteChart>>

    @Transaction
    @Query("SELECT * FROM patients WHERE isDischarged = 0 ORDER BY roomNumber ASC, bedNumber ASC")
    fun observeActiveWardPatientsWithCharts(): Flow<List<PatientCompleteChart>>

    @Transaction
    @Query("SELECT * FROM patients WHERE patientId = :patientId LIMIT 1")
    fun observePatientCompleteChart(patientId: String): Flow<PatientCompleteChart?>

    @Transaction
    @Query("SELECT * FROM patients")
    suspend fun getAllPatientChartsSnapshot(): List<PatientCompleteChart>

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun countPatients(): Int

    @Upsert
    suspend fun upsertPatient(patient: PatientEntity)

    @Query("UPDATE patients SET isDischarged = :discharged WHERE patientId = :patientId")
    suspend fun setDischarged(patientId: String, discharged: Boolean)

    /** Permanently deletes the patient; labs, echos and notes are removed via ON DELETE CASCADE. */
    @Query("DELETE FROM patients WHERE patientId = :patientId")
    suspend fun deletePatient(patientId: String)
}

@Dao
interface LabResultDao {

    @Query(
        """
        SELECT * FROM lab_results 
        WHERE patientId = :patientId 
        ORDER BY collectedAtEpochMillis ASC
        """
    )
    fun observePatientLabsChronological(patientId: String): Flow<List<LabResultEntity>>

    @Upsert
    suspend fun upsertLabResult(labResult: LabResultEntity)

    @Query("DELETE FROM lab_results WHERE labId = :labId")
    suspend fun deleteLabResult(labId: String)
}

@Dao
interface EchoReportDao {

    @Query(
        """
        SELECT * FROM echo_reports 
        WHERE patientId = :patientId 
        ORDER BY examDateEpochMillis DESC
        """
    )
    fun observeEchoReportsForPatient(patientId: String): Flow<List<EchoReportEntity>>

    @Upsert
    suspend fun upsertEchoReport(echoReport: EchoReportEntity)

    @Query("DELETE FROM echo_reports WHERE echoId = :echoId")
    suspend fun deleteEchoReport(echoId: String)
}

@Dao
interface ClinicalNoteDao {

    @Query(
        """
        SELECT * FROM clinical_notes 
        WHERE patientId = :patientId 
        ORDER BY timestampEpochMillis DESC
        """
    )
    fun observeNotesForPatient(patientId: String): Flow<List<ClinicalNoteEntity>>

    @Upsert
    suspend fun upsertClinicalNote(note: ClinicalNoteEntity)

    @Query("DELETE FROM clinical_notes WHERE noteId = :noteId")
    suspend fun deleteClinicalNote(noteId: String)
}
