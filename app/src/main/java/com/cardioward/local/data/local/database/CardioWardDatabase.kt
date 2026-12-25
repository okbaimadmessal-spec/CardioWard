package com.cardioward.local.data.local.database

import android.content.Context
import android.util.Base64
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.cardioward.local.data.local.converter.CardioTypeConverters
import com.cardioward.local.data.local.dao.ClinicalNoteDao
import com.cardioward.local.data.local.dao.EchoReportDao
import com.cardioward.local.data.local.dao.LabResultDao
import com.cardioward.local.data.local.dao.PatientDao
import com.cardioward.local.data.local.entity.ClinicalNoteEntity
import com.cardioward.local.data.local.entity.EchoReportEntity
import com.cardioward.local.data.local.entity.LabResultEntity
import com.cardioward.local.data.local.entity.PatientEntity
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.security.SecureRandom

@Database(
    entities = [
        PatientEntity::class,
        LabResultEntity::class,
        EchoReportEntity::class,
        ClinicalNoteEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(CardioTypeConverters::class)
abstract class CardioWardDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao
    abstract fun labResultDao(): LabResultDao
    abstract fun echoReportDao(): EchoReportDao
    abstract fun clinicalNoteDao(): ClinicalNoteDao

    companion object {
        const val DATABASE_NAME = "cardioward_encrypted.db"
        private const val KEYSTORE_PREFS_FILE = "cardioward_sqlcipher_key_prefs"
        private const val KEY_SQLCIPHER_PASSPHRASE = "aes256_db_passphrase"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE patients ADD COLUMN customStatusLabel TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE patients ADD COLUMN customDiagnoses TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE patients ADD COLUMN customComorbidities TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE patients ADD COLUMN customFunctionalNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE echo_reports ADD COLUMN customFindings TEXT NOT NULL DEFAULT '[]'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val nullableFloatCols = listOf(
                    "ldhUL", "phosphorusMgDl", "uricAcidMgDl", "urineAcrMgG",
                    "fibrinogenGL", "albuminGDl", "procalcitoninNgMl",
                    "ferritinNgMl", "transferrinSatPercent", "tshMiuL", "freeT4NgDl",
                    "arterialPh", "pao2MmHg", "paco2MmHg", "hco3MmolL", "lactateMmolL", "sao2Percent"
                )
                nullableFloatCols.forEach { col ->
                    db.execSQL("ALTER TABLE lab_results ADD COLUMN $col REAL")
                }
                db.execSQL("ALTER TABLE lab_results ADD COLUMN customLabs TEXT NOT NULL DEFAULT '[]'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val newLabCols = listOf(
                    "troponinH3NgL", "cpkTotalUL", "myoglobinNgMl", "copeptinPmolL",
                    "sst2NgMl", "galectin3NgMl", "homocysteineUmolL",
                    "cockcroftClearanceMlMin", "cystatinCMgL", "chlorideMmolL",
                    "bicarbonateVenousMmolL", "anionGapMmolL", "plasmaOsmolalityMosmKg",
                    "urineSodiumMmolL", "urinePotassiumMmolL", "fractionalExcretionNaPercent",
                    "proteinuria24hG", "antiXaUiMl", "fibrinMonomersMgL",
                    "antithrombinPercent", "factorVPercent", "totalCholesterolMgDl",
                    "nonHdlCholesterolMgDl", "apoBGdL", "lpaMgDl", "ggtUL",
                    "alkalinePhosphataseUL", "directBilirubinMgDl", "prealbuminGDl",
                    "serumIronMcgDl", "cortisolUgDl", "baseExcessMmolL",
                    "svo2Percent", "carboxyhemoglobinPercent", "methemoglobinPercent"
                )
                newLabCols.forEach { col ->
                    runCatching { db.execSQL("ALTER TABLE lab_results ADD COLUMN $col REAL") }
                }
            }
        }

        @Volatile
        private var INSTANCE: CardioWardDatabase? = null

        fun getInstance(context: Context): CardioWardDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildEncryptedDatabase(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }

        private fun buildEncryptedDatabase(appContext: Context): CardioWardDatabase {
            // Load native SQLCipher library
            System.loadLibrary("sqlcipher")

            val passphraseBytes = getOrCreateHardwareBackedPassphrase(appContext)
            val supportFactory = SupportOpenHelperFactory(passphraseBytes)

            return Room.databaseBuilder(
                appContext,
                CardioWardDatabase::class.java,
                DATABASE_NAME
            )
                .openHelperFactory(supportFactory)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .fallbackToDestructiveMigration()
                .build()
        }

        /**
         * Generates a 256-bit cryptographically random passphrase on first launch and seals it
         * inside Android Keystore-backed EncryptedSharedPreferences.
         */
        private fun getOrCreateHardwareBackedPassphrase(context: Context): ByteArray {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            val securePrefs = EncryptedSharedPreferences.create(
                context,
                KEYSTORE_PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            val existingBase64 = securePrefs.getString(KEY_SQLCIPHER_PASSPHRASE, null)
            if (existingBase64 != null) {
                return Base64.decode(existingBase64, Base64.NO_WRAP)
            }

            val newKeyBytes = ByteArray(32) // 256 bits
            SecureRandom().nextBytes(newKeyBytes)
            val encoded = Base64.encodeToString(newKeyBytes, Base64.NO_WRAP)
            securePrefs.edit().putString(KEY_SQLCIPHER_PASSPHRASE, encoded).apply()
            return newKeyBytes
        }
    }
}
