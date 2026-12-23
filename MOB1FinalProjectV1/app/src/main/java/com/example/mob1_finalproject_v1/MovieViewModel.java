package com.example.mob1_finalproject_v1;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

public class MovieViewModel extends AndroidViewModel {

    private final MovieRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Movie>> filteredMovies;

    public MovieViewModel(@NonNull Application application) {
        super(application);
        repository = new MovieRepository(application);

        filteredMovies = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllMovies();
            } else {
                return repository.searchMovies(query.trim());
            }
        });
    }

    public LiveData<List<Movie>> getFilteredMovies() {
        return filteredMovies;
    }

    public LiveData<Movie> getMovieById(int id) {
        return repository.getMovieById(id);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void insert(Movie movie) {
        repository.insert(movie);
    }

    public void update(Movie movie) {
        repository.update(movie);
    }

    public void delete(Movie movie) {
        repository.delete(movie);
    }
}
