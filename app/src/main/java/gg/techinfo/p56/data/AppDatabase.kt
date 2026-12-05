package gg.techinfo.p56.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


@Database(entities = [Profil::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profilDao(): ProfilDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "echiquier.db")
                    .fallbackToDestructiveMigration()
                    .build().also { instance = it }
            }
    }
}