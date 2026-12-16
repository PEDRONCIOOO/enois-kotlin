package br.com.enois.core.database

import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase

/** Placeholder ate fase 1 trazer entities reais. */
@Entity(tableName = "db_version")
data class DbVersion(
    @PrimaryKey val id: Int = 1,
    val version: Int = 1,
)

@Database(entities = [DbVersion::class], version = 1, exportSchema = true)
abstract class EnoisDatabase : RoomDatabase()
