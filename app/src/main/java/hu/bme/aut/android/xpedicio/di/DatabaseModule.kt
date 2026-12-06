package hu.bme.aut.android.xpedicio.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.xpedicio.data.CompletionDao
import hu.bme.aut.android.xpedicio.data.HabitDao
import hu.bme.aut.android.xpedicio.data.QuickActionDao
import hu.bme.aut.android.xpedicio.data.XPedicioDatabase
import javax.inject.Singleton

/** Hilt module that provides the database and its DAOs. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): XPedicioDatabase =
        Room.databaseBuilder(
            context,
            XPedicioDatabase::class.java,
            "xpedicio.db",
        )
            .addMigrations(
                XPedicioDatabase.MIGRATION_1_2,
                XPedicioDatabase.MIGRATION_2_3,
                XPedicioDatabase.MIGRATION_3_4,
                XPedicioDatabase.MIGRATION_4_5,
                XPedicioDatabase.MIGRATION_5_6,
            )
            .build()

    @Provides
    fun provideHabitDao(database: XPedicioDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideCompletionDao(database: XPedicioDatabase): CompletionDao = database.completionDao()

    @Provides
    fun provideQuickActionDao(database: XPedicioDatabase): QuickActionDao =
        database.quickActionDao()
}
