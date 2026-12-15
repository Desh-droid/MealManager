package com.example.myfirstapp.data.db;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(
    entities = {MealEntity.class, MealFoodEntity.class},
    version = 1,
    exportSchema = false
)
@TypeConverters({MealTypeConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract MealDao mealDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        "meal_tracker_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
