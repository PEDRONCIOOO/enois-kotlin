package br.com.enois.core.database.di

import android.content.Context
import androidx.room.Room
import br.com.enois.core.database.EnoisDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): EnoisDatabase =
        Room.databaseBuilder(context, EnoisDatabase::class.java, "enois.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
}
