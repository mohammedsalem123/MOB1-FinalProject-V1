package com.example.mob1_finalproject_v1;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class MovieRepository {

    private final MovieDao movieDao;
    private final LiveData<List<Movie>> allMovies;

    public MovieRepository(Application application) {
        MovieDatabase db = MovieDatabase.getDatabase(application);
        movieDao = db.movieDao();
        allMovies = movieDao.getAllMovies();
    }

    public LiveData<List<Movie>> getAllMovies() {
        return allMovies;
    }

    public LiveData<List<Movie>> searchMovies(String query) {
        return movieDao.searchMovies(query);
    }

    public LiveData<Movie> getMovieById(int id) {
        return movieDao.getMovieById(id);
    }

    public void insert(Movie movie) {
        MovieDatabase.databaseWriteExecutor.execute(() -> movieDao.insert(movie));
    }

    public void update(Movie movie) {
        MovieDatabase.databaseWriteExecutor.execute(() -> movieDao.update(movie));
    }

    public void delete(Movie movie) {
        MovieDatabase.databaseWriteExecutor.execute(() -> movieDao.delete(movie));
    }
}
