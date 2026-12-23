package com.example.mob1_finalproject_v1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputEditText;

public class AddEditActivity extends AppCompatActivity {

    private MovieViewModel movieViewModel;
    private int movieId = -1;
    private Movie existingMovie;

    private TextView tvAddEditHeaderTitle;
    private TextInputEditText etTitle;
    private TextInputEditText etCategory;
    private TextInputEditText etRating;
    private TextInputEditText etYear;
    private TextInputEditText etDirector;
    private TextInputEditText etDescription;
    private TextInputEditText etWebUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        ImageButton btnBackAddEdit = findViewById(R.id.btnBackAddEdit);
        tvAddEditHeaderTitle = findViewById(R.id.tvAddEditHeaderTitle);

        etTitle = findViewById(R.id.etTitle);
        etCategory = findViewById(R.id.etCategory);
        etRating = findViewById(R.id.etRating);
        etYear = findViewById(R.id.etYear);
        etDirector = findViewById(R.id.etDirector);
        etDescription = findViewById(R.id.etDescription);
        etWebUrl = findViewById(R.id.etWebUrl);

        Button btnSave = findViewById(R.id.btnSave);

        btnBackAddEdit.setOnClickListener(v -> finish());

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        if (getIntent().hasExtra(DetailsActivity.EXTRA_MOVIE_ID)) {
            movieId = getIntent().getIntExtra(DetailsActivity.EXTRA_MOVIE_ID, -1);
            tvAddEditHeaderTitle.setText(R.string.edit_movie);

            movieViewModel.getMovieById(movieId).observe(this, movie -> {
                if (movie != null && existingMovie == null) {
                    existingMovie = movie;
                    populateFields(movie);
                }
            });
        } else {
            tvAddEditHeaderTitle.setText(R.string.add_movie);
        }

        btnSave.setOnClickListener(v -> saveMovie());
    }

    private void populateFields(Movie movie) {
        etTitle.setText(movie.getTitle());
        etCategory.setText(movie.getCategory());
        etRating.setText(String.valueOf(movie.getRating()));
        etYear.setText(String.valueOf(movie.getYear()));
        etDirector.setText(movie.getDirector());
        etDescription.setText(movie.getDescription());
        etWebUrl.setText(movie.getWebUrl());
    }

    private void saveMovie() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String category = etCategory.getText() != null ? etCategory.getText().toString().trim() : "";
        String ratingStr = etRating.getText() != null ? etRating.getText().toString().trim() : "";
        String yearStr = etYear.getText() != null ? etYear.getText().toString().trim() : "";
        String director = etDirector.getText() != null ? etDirector.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String webUrl = etWebUrl.getText() != null ? etWebUrl.getText().toString().trim() : "";

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        double rating = 4.0;
        if (!ratingStr.isEmpty()) {
            try {
                rating = Double.parseDouble(ratingStr);
                if (rating < 0 || rating > 5.0) {
                    rating = Math.max(0.0, Math.min(5.0, rating));
                }
            } catch (NumberFormatException ignored) {}
        }

        int year = 2024;
        if (!yearStr.isEmpty()) {
            try {
                year = Integer.parseInt(yearStr);
            } catch (NumberFormatException ignored) {}
        }

        if (category.isEmpty()) category = "General";
        if (director.isEmpty()) director = "Unknown";
        if (webUrl.isEmpty()) webUrl = "https://www.youtube.com";

        if (movieId != -1 && existingMovie != null) {
            existingMovie.setTitle(title);
            existingMovie.setCategory(category);
            existingMovie.setRating(rating);
            existingMovie.setYear(year);
            existingMovie.setDirector(director);
            existingMovie.setDescription(description);
            existingMovie.setWebUrl(webUrl);

            movieViewModel.update(existingMovie);
            Toast.makeText(this, R.string.movie_updated, Toast.LENGTH_SHORT).show();
        } else {
            Movie newMovie = new Movie(title, category, description, rating, year, director, "", webUrl);
            movieViewModel.insert(newMovie);
            Toast.makeText(this, R.string.movie_added, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
