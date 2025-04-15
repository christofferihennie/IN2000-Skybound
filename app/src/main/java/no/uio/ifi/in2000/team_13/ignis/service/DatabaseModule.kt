package no.uio.ifi.in2000.team_13.ignis.service

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.IgnisDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): IgnisDatabase =
        Room.databaseBuilder(
            appContext, IgnisDatabase::class.java, "ignis_database"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideLocationsDao(database: IgnisDatabase) = database.locationsDao()

    @Provides
    fun provideContactInformationDao(database: IgnisDatabase) = database.contactInformationDao()
}