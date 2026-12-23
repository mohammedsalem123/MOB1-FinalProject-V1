package com.example.mob1_finalproject_v1;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Movie.class}, version = 1, exportSchema = false)
public abstract class MovieDatabase extends RoomDatabase {

    public abstract MovieDao movieDao();

    private static volatile MovieDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static MovieDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (MovieDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    MovieDatabase.class, "movie_database")
                            .addCallback(sRoomDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                MovieDao dao = INSTANCE.movieDao();

                dao.insert(new Movie(
                        "Interstellar",
                        "Sci-Fi",
                        "When Earth becomes uninhabitable, a team of astronauts travels through a wormhole in search of a new home for humanity.",
                        4.7,
                        2014,
                        "Christopher Nolan",
                        "",
                        "https://www.youtube.com/watch?v=zSWdZVtXT7E"
                ));

                dao.insert(new Movie(
                        "Inception",
                        "Action / Sci-Fi",
                        "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
                        4.8,
                        2010,
                        "Christopher Nolan",
                        "",
                        "https://www.youtube.com/watch?v=YoHD9XEInc0"
                ));

                dao.insert(new Movie(
                        "The Dark Knight",
                        "Action / Crime",
                        "When the menace known as the Joker wreaks havoc and chaos on Gotham, Batman must accept one of the greatest psychological tests of his ability to fight injustice.",
                        4.9,
                        2008,
                        "Christopher Nolan",
                        "",
                        "https://www.youtube.com/watch?v=EXeTwQWrcwY"
                ));

                dao.insert(new Movie(
                        "Avatar: The Way of Water",
                        "Sci-Fi / Adventure",
                        "Jake Sully lives with his newfound family formed on the extrasolar moon Pandora. Once a familiar threat returns, Jake must work with Neytiri and Pandora's army.",
                        4.5,
                        2022,
                        "James Cameron",
                        "",
                        "https://www.youtube.com/watch?v=d9MyW72ELq0"
                ));
            });
        }
    };
}
