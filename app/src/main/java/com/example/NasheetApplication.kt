package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.database.NasheetRepository

class NasheetApplication : Application() {

    // Lazy Room Database setup managed centrally in the Application level
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "nasheet_db"
        )
        .addMigrations(
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7
        )
        // Destructive fallback removed to prevent silent loss of children's
        // profiles and progress. Only allow it on downgrades (developer-only
        // path) so a user reinstalling an older build doesn't crash.
        .fallbackToDestructiveMigrationOnDowngrade()
        .build()
    }

    // Repository initialized lazily with the Dao dependency
    val repository: NasheetRepository by lazy {
        NasheetRepository(database.appDao())
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: NasheetApplication
            private set

        // Room Database Migrations declared as static values for clean structure
        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS educational_content")
            }
        }

        private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                safeAddColumn(db, "child_profiles", "parentName", "TEXT NOT NULL DEFAULT ''")
                safeAddColumn(db, "child_profiles", "parentPhone", "TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                safeAddColumn(db, "child_profiles", "parentCode", "TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                safeAddColumn(db, "child_profiles", "teacherCode", "TEXT NOT NULL DEFAULT ''")
                safeAddColumn(db, "child_profiles", "parentEmail", "TEXT NOT NULL DEFAULT ''")
                safeAddColumn(db, "child_profiles", "levelProgress", "INTEGER NOT NULL DEFAULT 0")
            }
        }

        private fun safeAddColumn(db: androidx.sqlite.db.SupportSQLiteDatabase, tableName: String, columnName: String, typeAndDefault: String) {
            try {
                db.query(androidx.sqlite.db.SimpleSQLiteQuery("PRAGMA table_info($tableName)")).use { cursor ->
                    var exists = false
                    val nameIndex = cursor.getColumnIndex("name")
                    if (nameIndex != -1) {
                        while (cursor.moveToNext()) {
                            if (cursor.getString(nameIndex) == columnName) {
                                exists = true
                                break
                            }
                        }
                    }
                    if (!exists) {
                        db.execSQL("ALTER TABLE $tableName ADD COLUMN $columnName $typeAndDefault")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("NasheetApplication", "Error adding column $columnName", e)
            }
        }
    }
}
