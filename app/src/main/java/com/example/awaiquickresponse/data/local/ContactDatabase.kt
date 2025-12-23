package com.example.awaiquickresponse.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.awaiquickresponse.domain.Contact

@Database(entities = [ContactEntity::class, ProfileEntity::class], version = 3, exportSchema = false)
@TypeConverters(Converters::class)
abstract class ContactDatabase : RoomDatabase() {

    abstract fun contactDao():ContactDao
    abstract fun profileDao():ProfileDao

    companion object {
        @Volatile
        private var INSTANCE: ContactDatabase? = null

        fun getDatabase(context: Context): ContactDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ContactDatabase::class.java,
                    "contact_database_v3"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}