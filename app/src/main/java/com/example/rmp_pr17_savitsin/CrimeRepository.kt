package com.example.rmp_pr17_savitsin

import android.content.Context
import androidx.room.Room

private const val DATABASE_NAME = "crimedatabase"

class CrimeRepository private constructor(context: Context) {
    private val database: CrimeDatabase = Room.databaseBuilder(
        context.applicationContext,
        CrimeDatabase::class.java,
        DATABASE_NAME
    )
        .addMigrations(migration_1_2, migration_2_3, migration_3_4, migration_4_5)
        .build()

    private val crimeDao = database.crimeDao()

    fun getCrimes(): List<Crime> = crimeDao.getCrimes()
    fun getCrime(id: String): Crime? = crimeDao.getCrime(id)
    fun addCrime(crime: Crime) = crimeDao.addCrime(crime)
    fun updateCrime(crime: Crime) = crimeDao.updateCrime(crime)

    companion object {
        private var INSTANCE: CrimeRepository? = null

        fun initialize(context: Context) {
            if (INSTANCE == null) {
                INSTANCE = CrimeRepository(context)
            }
        }

        fun get(): CrimeRepository {
            return INSTANCE ?: throw IllegalStateException("CrimeRepository must be initialized")
        }
    }
}