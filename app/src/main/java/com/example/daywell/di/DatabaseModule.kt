package com.example.daywell.di

import android.content.Context
import androidx.room.Room
import com.example.daywell.data.local.dao.ActivityDao
import com.example.daywell.data.local.dao.ActivityRecordDao
import com.example.daywell.data.local.database.DaywellDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): DaywellDatabase {
        return Room.databaseBuilder(
            context,
            DaywellDatabase::class.java,
            "daywell_database"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    @Singleton
    fun provideActivityDao(database: DaywellDatabase): ActivityDao {
        return database.activityDao()
    }

    @Provides
    @Singleton
    fun provideActivityRecordDao(database: DaywellDatabase): ActivityRecordDao {
        return database.activityRecordDao()
    }
}

