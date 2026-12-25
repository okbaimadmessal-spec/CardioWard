package com.cardioward.local.di

import android.content.Context
import com.cardioward.local.data.local.dao.ClinicalNoteDao
import com.cardioward.local.data.local.dao.EchoReportDao
import com.cardioward.local.data.local.dao.LabResultDao
import com.cardioward.local.data.local.dao.PatientDao
import com.cardioward.local.data.local.database.CardioWardDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideEncryptedDatabase(
        @ApplicationContext context: Context
    ): CardioWardDatabase = CardioWardDatabase.getInstance(context)

    @Provides
    fun providePatientDao(db: CardioWardDatabase): PatientDao = db.patientDao()

    @Provides
    fun provideLabResultDao(db: CardioWardDatabase): LabResultDao = db.labResultDao()

    @Provides
    fun provideEchoReportDao(db: CardioWardDatabase): EchoReportDao = db.echoReportDao()

    @Provides
    fun provideClinicalNoteDao(db: CardioWardDatabase): ClinicalNoteDao = db.clinicalNoteDao()
}
