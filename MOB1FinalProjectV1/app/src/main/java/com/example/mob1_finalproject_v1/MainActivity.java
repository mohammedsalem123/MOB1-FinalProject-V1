package com.example.mob1_finalproject_v1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private static final String PREFS_NAME = "movie_catalog_prefs";
    private static final String KEY_IS_GRID = "is_grid_mode";

    private MovieViewModel movieViewModel;
    private MovieAdapter movieAdapter;
    private RecyclerView rvMovies;
    private LinearLayout layoutEmpty;
    private MaterialButton btnToggleLayout;
    private SharedPreferences sharedPreferences;
    private boolean isGridMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isGridMode = sharedPreferences.getBoolean(KEY_IS_GRID, false);

        rvMovies = findViewById(R.id.rvMovies);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnToggleLayout = findViewById(R.id.btnToggleLayout);
        EditText etSearch = findViewById(R.id.etSearch);
        FloatingActionButton fabAddMovie = findViewById(R.id.fabAddMovie);

        movieAdapter = new MovieAdapter(this);
        rvMovies.setAdapter(movieAdapter);

        updateLayoutManager();

        movieViewModel = new ViewModelProvider(this).get(MovieViewModel.class);
        movieViewModel.getFilteredMovies().observe(this, movies -> {
            movieAdapter.submitList(movies);
            if (movies == null || movies.isEmpty()) {
                layoutEmpty.setVisibility(View.VISIBLE);
                rvMovies.setVisibility(View.GONE);
            } else {
                layoutEmpty.setVisibility(View.GONE);
                rvMovies.setVisibility(View.VISIBLE);
            }
        });

        btnToggleLayout.setOnClickListener(v -> toggleLayoutMode());

        fabAddMovie.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivity(intent);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                movieViewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        setupSwipeToDelete();
    }

    private void updateLayoutManager() {
        movieAdapter.setGridView(isGridMode);
        if (isGridMode) {
            int spanCount = getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE ? 3 : 2;
            rvMovies.setLayoutManager(new GridLayoutManager(this, spanCount));
            btnToggleLayout.setIconResource(R.drawable.ic_list);
        } else {
            rvMovies.setLayoutManager(new LinearLayoutManager(this));
            btnToggleLayout.setIconResource(R.drawable.ic_grid);
        }
    }

    private void toggleLayoutMode() {
        isGridMode = !isGridMode;
        sharedPreferences.edit().putBoolean(KEY_IS_GRID, isGridMode).apply();
        updateLayoutManager();
        rvMovies.setAdapter(movieAdapter); // Re-bind adapter items with new view layout type

        String message = isGridMode ? getString(R.string.layout_switched_grid) : getString(R.string.layout_switched_list);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Movie deletedMovie = movieAdapter.getMovieAt(position);
                    movieViewModel.delete(deletedMovie);
                    Toast.makeText(MainActivity.this, getString(R.string.movie_deleted) + ": " + deletedMovie.getTitle(), Toast.LENGTH_SHORT).show();
                }
            }
        }).attachToRecyclerView(rvMovies);
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
        intent.putExtra("EXTRA_MOVIE_ID", movie.getId());
        startActivity(intent);
    }
}
