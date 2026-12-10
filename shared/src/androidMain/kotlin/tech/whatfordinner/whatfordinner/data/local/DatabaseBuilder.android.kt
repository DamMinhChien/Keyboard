package tech.whatfordinner.whatfordinner.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

object AndroidContextProvider {
    lateinit var context: Context
}

actual fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val context = AndroidContextProvider.context
    val dbFile = context.getDatabasePath("whatfordinner.db")
    return Room.databaseBuilder<AppDatabase>(
        context = context,
        name = dbFile.absolutePath
    )
}
