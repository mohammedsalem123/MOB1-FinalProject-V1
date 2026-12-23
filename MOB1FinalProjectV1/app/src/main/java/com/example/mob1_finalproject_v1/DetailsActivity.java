package com.example.mob1_finalproject_v1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_MOVIE_ID = "EXTRA_MOVIE_ID";

    private MovieViewModel movieViewModel;
    private Movie currentMovie;

    private TextView tvDetailTitle;
    private TextView tvDetailRating;
    private TextView tvDetailCategory;
    private TextView tvDetailYearDirector;
    private TextView tvDetailDescription;
    private ImageView ivDetailBanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        ImageButton btnBack = findViewById(R.id.btnBack);
        ivDetailBanner = findViewById(R.id.ivDetailBanner);
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailRating = findViewById(R.id.tvDetailRating);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailYearDirector = findViewById(R.id.tvDetailYearDirector);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);

        MaterialButton btnWatchTrailer = findViewById(R.id.btnWatchTrailer);
        MaterialButton btnShare = findViewById(R.id.btnShare);
        MaterialButton btnEdit = findViewById(R.id.btnEdit);
        MaterialButton btnDelete = findViewById(R.id.btnDelete);

        btnBack.setOnClickListener(v -> finish());

        int movieId = getIntent().getIntExtra(EXTRA_MOVIE_ID, -1);
        if (movieId == -1) {
            Toast.makeText(this, "Error: Invalid Movie ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        movieViewModel.getMovieById(movieId).observe(this, movie -> {
            if (movie != null) {
                currentMovie = movie;
                bindMovieDetails(movie);
            }
        });

        // Implicit Intent 1: Open Trailer / Website in Browser
        btnWatchTrailer.setOnClickListener(v -> {
            if (currentMovie != null && currentMovie.getWebUrl() != null && !currentMovie.getWebUrl().isEmpty()) {
                String url = currentMovie.getWebUrl();
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://" + url;
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No trailer URL available", Toast.LENGTH_SHORT).show();
            }
        });

        // Implicit Intent 2: Share Movie Details
        btnShare.setOnClickListener(v -> {
            if (currentMovie != null) {
                String shareText = "Check out this movie: " + currentMovie.getTitle() +
                        "\nRating: " + String.format(Locale.US, "%.1f", currentMovie.getRating()) + "/5.0" +
                        "\nGenre: " + currentMovie.getCategory() +
                        "\nSynopsis: " + currentMovie.getDescription();

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, currentMovie.getTitle());
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                startActivity(Intent.createChooser(shareIntent, "Share Movie Via"));
            }
        });

        // Explicit Intent: Open AddEditActivity to Edit Movie
        btnEdit.setOnClickListener(v -> {
            if (currentMovie != null) {
                Intent intent = new Intent(DetailsActivity.this, AddEditActivity.class);
                intent.putExtra(EXTRA_MOVIE_ID, currentMovie.getId());
                startActivity(intent);
            }
        });

        // Delete Movie from Room Database
        btnDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void bindMovieDetails(Movie movie) {
        tvDetailTitle.setText(movie.getTitle());
        tvDetailRating.setText(String.format(Locale.US, "%.1f", movie.getRating()));
        tvDetailCategory.setText(movie.getCategory());

        String yearDir = movie.getYear() > 0 ? movie.getYear() + " • Director: " + movie.getDirector() : "Director: " + movie.getDirector();
        tvDetailYearDirector.setText(yearDir);
        tvDetailDescription.setText(movie.getDescription());

        ivDetailBanner.setImageResource(R.drawable.poster_placeholder);
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete)
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    if (currentMovie != null) {
                        movieViewModel.delete(currentMovie);
                        Toast.makeText(DetailsActivity.this, R.string.movie_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
