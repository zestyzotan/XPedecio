package hu.bme.aut.android.xpedicio.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Habit::class, Completion::class, QuickAction::class, ActionLog::class],
    version = 6,
    exportSchema = false,
)
/**
 * The app's Room database. Each schema change comes with a migration, so no data is lost
 * when the app is updated.
 */
@TypeConverters(Converters::class)
abstract class XPedicioDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun completionDao(): CompletionDao
    abstract fun quickActionDao(): QuickActionDao

    companion object {
        /** Adds the user-defined list order; existing habits keep their alphabetical order. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE habits ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0",
                )
                db.execSQL(
                    """
                    UPDATE habits SET sortOrder = (
                        SELECT COUNT(*) FROM habits other
                        WHERE other.name COLLATE NOCASE < habits.name COLLATE NOCASE
                            OR (other.name COLLATE NOCASE = habits.name COLLATE NOCASE
                                AND other.id < habits.id)
                    )
                    """.trimIndent(),
                )
            }
        }

        /**
         * Completions remember the categories they were earned in and survive the deletion of
         * their habit (the foreign key changes from CASCADE to SET NULL). SQLite cannot alter a
         * foreign key, so the table is rebuilt; existing completions get the current categories
         * of their habit.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE completions_new (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `habitId` INTEGER,
                        `date` INTEGER NOT NULL,
                        `earnedXp` INTEGER NOT NULL,
                        `categories` TEXT NOT NULL,
                        FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`)
                            ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO completions_new (id, habitId, date, earnedXp, categories)
                    SELECT c.id, c.habitId, c.date, c.earnedXp, COALESCE(h.category, '')
                    FROM completions c
                    LEFT JOIN habits h ON h.id = c.habitId
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE completions")
                db.execSQL("ALTER TABLE completions_new RENAME TO completions")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_completions_habitId_date` " +
                        "ON `completions` (`habitId`, `date`)",
                )
            }
        }

        /** Adds quick actions and the log of their presses. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quick_actions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `categories` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `isPositive` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `action_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `actionId` INTEGER,
                        `date` INTEGER NOT NULL,
                        `earnedXp` INTEGER NOT NULL,
                        `categories` TEXT NOT NULL,
                        FOREIGN KEY(`actionId`) REFERENCES `quick_actions`(`id`)
                            ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_action_logs_actionId_date` " +
                        "ON `action_logs` (`actionId`, `date`)",
                )
            }
        }

        /**
         * Version 6 adds repeating reminders and reminders at several times. Existing
         * reminders become once-a-day reminders, as they were. The columns are added with
         * defaults, so the rows need no rewriting.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN `reminderMode` TEXT NOT NULL DEFAULT 'ONCE'")
                db.execSQL("ALTER TABLE habits ADD COLUMN `reminderEndTime` INTEGER")
                db.execSQL(
                    "ALTER TABLE habits ADD COLUMN `reminderIntervalMinutes` INTEGER NOT NULL DEFAULT 120",
                )
                db.execSQL("ALTER TABLE habits ADD COLUMN `reminderTimes` TEXT NOT NULL DEFAULT ''")
            }
        }

        /**
         * Replaces the fixed difficulties with a freely chosen XP value. Old difficulties keep
         * their XP: easy 5, medium 10, hard 20. SQLite cannot drop a column on older Android
         * versions, so both tables are rebuilt. Room only turns foreign keys on after the
         * migrations, so dropping the old tables does not touch the completions or logs.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            private val difficultyToXp =
                "CASE difficulty WHEN 'EASY' THEN 5 WHEN 'HARD' THEN 20 ELSE 10 END"

            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE habits_new (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `baseXp` INTEGER NOT NULL,
                        `activeDays` TEXT NOT NULL,
                        `reminderTime` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO habits_new (id, name, iconKey, category, baseXp, activeDays,
                        reminderTime, createdAt, sortOrder)
                    SELECT id, name, iconKey, category, $difficultyToXp, activeDays,
                        reminderTime, createdAt, sortOrder
                    FROM habits
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE habits")
                db.execSQL("ALTER TABLE habits_new RENAME TO habits")

                db.execSQL(
                    """
                    CREATE TABLE quick_actions_new (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `categories` TEXT NOT NULL,
                        `baseXp` INTEGER NOT NULL,
                        `isPositive` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO quick_actions_new (id, name, iconKey, categories, baseXp,
                        isPositive, sortOrder)
                    SELECT id, name, iconKey, categories, $difficultyToXp, isPositive, sortOrder
                    FROM quick_actions
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE quick_actions")
                db.execSQL("ALTER TABLE quick_actions_new RENAME TO quick_actions")
            }
        }
    }
}
