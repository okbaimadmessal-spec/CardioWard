package com.cardioward.local.data.local.converter

import androidx.room.TypeConverter
import com.cardioward.local.data.local.entity.AcousticWindowQuality
import com.cardioward.local.data.local.entity.BiologicalSex
import com.cardioward.local.data.local.entity.CcsAnginaGrade
import com.cardioward.local.data.local.entity.Comorbidity
import com.cardioward.local.data.local.entity.ExamModality
import com.cardioward.local.data.local.entity.ForresterSubset
import com.cardioward.local.data.local.entity.HandoffTodoItem
import com.cardioward.local.data.local.entity.InpatientMedicationOrder
import com.cardioward.local.data.local.entity.KillipClass
import com.cardioward.local.data.local.entity.LocalAttachment
import com.cardioward.local.data.local.entity.LvefMethod
import com.cardioward.local.data.local.entity.MyocardialTerritory
import com.cardioward.local.data.local.entity.NyhaClass
import com.cardioward.local.data.local.entity.PatientWardStatus
import com.cardioward.local.data.local.entity.PrimaryCardiologyDiagnosis
import com.cardioward.local.data.local.entity.ValvularSeverity
import com.cardioward.local.data.local.entity.WallMotionScore
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CardioTypeConverters {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // Enums
    @TypeConverter
    fun fromBiologicalSex(value: BiologicalSex): String = value.name

    @TypeConverter
    fun toBiologicalSex(value: String): BiologicalSex = BiologicalSex.valueOf(value)

    @TypeConverter
    fun fromWardStatus(value: PatientWardStatus): String = value.name

    @TypeConverter
    fun toWardStatus(value: String): PatientWardStatus = PatientWardStatus.valueOf(value)

    @TypeConverter
    fun fromNyhaClass(value: NyhaClass): String = value.name

    @TypeConverter
    fun toNyhaClass(value: String): NyhaClass = NyhaClass.valueOf(value)

    @TypeConverter
    fun fromCcsGrade(value: CcsAnginaGrade): String = value.name

    @TypeConverter
    fun toCcsGrade(value: String): CcsAnginaGrade = CcsAnginaGrade.valueOf(value)

    @TypeConverter
    fun fromKillipClass(value: KillipClass): String = value.name

    @TypeConverter
    fun toKillipClass(value: String): KillipClass = KillipClass.valueOf(value)

    @TypeConverter
    fun fromForresterSubset(value: ForresterSubset): String = value.name

    @TypeConverter
    fun toForresterSubset(value: String): ForresterSubset = ForresterSubset.valueOf(value)

    @TypeConverter
    fun fromExamModality(value: ExamModality): String = value.name

    @TypeConverter
    fun toExamModality(value: String): ExamModality = ExamModality.valueOf(value)

    @TypeConverter
    fun fromAcousticWindow(value: AcousticWindowQuality): String = value.name

    @TypeConverter
    fun toAcousticWindow(value: String): AcousticWindowQuality = AcousticWindowQuality.valueOf(value)

    @TypeConverter
    fun fromLvefMethod(value: LvefMethod): String = value.name

    @TypeConverter
    fun toLvefMethod(value: String): LvefMethod = LvefMethod.valueOf(value)

    @TypeConverter
    fun fromValvularSeverity(value: ValvularSeverity): String = value.name

    @TypeConverter
    fun toValvularSeverity(value: String): ValvularSeverity = ValvularSeverity.valueOf(value)

    // Lists & Maps
    @TypeConverter
    fun fromPrimaryDiagnoses(list: List<PrimaryCardiologyDiagnosis>): String =
        json.encodeToString(list)

    @TypeConverter
    fun toPrimaryDiagnoses(data: String): List<PrimaryCardiologyDiagnosis> =
        if (data.isBlank()) emptyList() else json.decodeFromString(data)

    @TypeConverter
    fun fromComorbidities(list: List<Comorbidity>): String =
        json.encodeToString(list)

    @TypeConverter
    fun toComorbidities(data: String): List<Comorbidity> =
        if (data.isBlank()) emptyList() else json.decodeFromString(data)

    @TypeConverter
    fun fromAttachments(list: List<LocalAttachment>): String =
        json.encodeToString(list)

    @TypeConverter
    fun toAttachments(data: String): List<LocalAttachment> =
        if (data.isBlank()) emptyList() else json.decodeFromString(data)

    @TypeConverter
    fun fromRegionalWallMotion(map: Map<MyocardialTerritory, WallMotionScore>): String =
        json.encodeToString(map)

    @TypeConverter
    fun toRegionalWallMotion(data: String): Map<MyocardialTerritory, WallMotionScore> =
        if (data.isBlank()) emptyMap() else json.decodeFromString(data)

    @TypeConverter
    fun fromSegment17Scores(map: Map<Int, WallMotionScore>): String =
        json.encodeToString(map)

    @TypeConverter
    fun toSegment17Scores(data: String): Map<Int, WallMotionScore> =
        if (data.isBlank()) emptyMap() else json.decodeFromString(data)

    @TypeConverter
    fun fromHandoffTodos(list: List<HandoffTodoItem>): String =
        json.encodeToString(list)

    @TypeConverter
    fun toHandoffTodos(data: String): List<HandoffTodoItem> =
        if (data.isBlank()) emptyList() else json.decodeFromString(data)

    @TypeConverter
    fun fromMedicationOrders(list: List<InpatientMedicationOrder>): String =
        json.encodeToString(list)

    @TypeConverter
    fun toMedicationOrders(data: String): List<InpatientMedicationOrder> =
        if (data.isBlank()) emptyList() else json.decodeFromString(data)

    @TypeConverter
    fun fromStringList(list: List<String>): String =
        json.encodeToString(list)

    @TypeConverter
    fun toStringList(data: String): List<String> =
        if (data.isBlank()) emptyList() else json.decodeFromString(data)
}
