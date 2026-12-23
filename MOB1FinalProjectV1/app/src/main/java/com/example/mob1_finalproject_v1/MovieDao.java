package com.example.mob1_finalproject_v1;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MovieDao {

    @Insert
    void insert(Movie movie);

    @Update
    void update(Movie movie);

    @Delete
    void delete(Movie movie);

    @Query("SELECT * FROM movies ORDER BY id DESC")
    LiveData<List<Movie>> getAllMovies();

    @Query("SELECT * FROM movies WHERE title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY id DESC")
    LiveData<List<Movie>> searchMovies(String query);

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    LiveData<Movie> getMovieById(int id);
}
