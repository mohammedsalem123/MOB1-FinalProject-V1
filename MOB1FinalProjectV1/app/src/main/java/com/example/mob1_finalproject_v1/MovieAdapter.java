package com.example.mob1_finalproject_v1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class MovieAdapter extends ListAdapter<Movie, MovieAdapter.MovieViewHolder> {

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    private final OnMovieClickListener listener;
    private boolean isGridView = false;

    public MovieAdapter(OnMovieClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setGridView(boolean isGridView) {
        this.isGridView = isGridView;
    }

    @Override
    public int getItemViewType(int position) {
        return isGridView ? 1 : 0;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = (viewType == 1) ? R.layout.item_movie_grid : R.layout.item_movie_linear;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = getItem(position);
        holder.bind(movie, listener);
    }

    public Movie getMovieAt(int position) {
        return getItem(position);
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivPoster;
        private final TextView tvTitle;
        private final TextView tvRating;
        private final TextView tvCategory;
        private final TextView tvYearDirector;
        private final TextView tvDescription;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvYearDirector = itemView.findViewById(R.id.tvYearDirector);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }

        public void bind(Movie movie, OnMovieClickListener listener) {
            tvTitle.setText(movie.getTitle());
            tvRating.setText(String.format(java.util.Locale.US, "%.1f", movie.getRating()));
            tvCategory.setText(movie.getCategory());

            String yearDir = movie.getYear() > 0 ? movie.getYear() + " • " + movie.getDirector() : movie.getDirector();
            if (tvYearDirector != null) {
                tvYearDirector.setText(yearDir);
            }

            if (tvDescription != null) {
                tvDescription.setText(movie.getDescription());
            }

            // Poster image loading
            ivPoster.setImageResource(R.drawable.poster_placeholder);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMovieClick(movie);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<Movie> DIFF_CALLBACK = new DiffUtil.ItemCallback<Movie>() {
        @Override
        public boolean areItemsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
            return java.util.Objects.equals(oldItem.getTitle(), newItem.getTitle()) &&
                    java.util.Objects.equals(oldItem.getCategory(), newItem.getCategory()) &&
                    oldItem.getRating() == newItem.getRating() &&
                    oldItem.getYear() == newItem.getYear();
        }
    };
}
