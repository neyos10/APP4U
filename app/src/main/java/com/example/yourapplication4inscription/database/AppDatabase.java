package com.example.yourapplication4inscription.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Room Database class
 * Manages database creation and provides access to DAOs
 */
@Database(entities = {UserEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;
    private static final String DATABASE_NAME = "inscription_db";

    /**
     * Get UserDao instance
     * @return UserDao
     */
    public abstract UserDao userDao();

    /**
     * Get singleton instance of AppDatabase
     * @param context Application context
     * @return AppDatabase instance
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    DATABASE_NAME
            )
            .fallbackToDestructiveMigration()
            .allowMainThreadQueries() // For simplicity, can be moved to background thread
            .build();
        }
        return instance;
    }
}




