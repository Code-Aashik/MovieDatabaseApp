package com.example.moviedatabaseapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter that binds a List<Movie> to item_movie.xml cards.
 *
 * Missing / invalid fields are already normalised by the Movie class,
 * so every TextView is guaranteed to show a human-readable string.
 */
public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movies;

    // ── Constructor ───────────────────────────────────────────────────────────

    public MovieAdapter(List<Movie> movies) {
        this.movies = (movies != null) ? movies : new ArrayList<>();
    }

    // ── RecyclerView.Adapter overrides ────────────────────────────────────────

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.bind(movie);
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    // ── Public helper ─────────────────────────────────────────────────────────

    /**
     * Replaces the data set and refreshes the list.
     */
    public void updateMovies(List<Movie> newMovies) {
        this.movies = (newMovies != null) ? newMovies : new ArrayList<>();
        notifyDataSetChanged();
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    /**
     * Holds references to the three TextViews inside item_movie.xml
     * and binds a Movie object to them.
     */
    public static class MovieViewHolder extends RecyclerView.ViewHolder {

        private final TextView titleText;
        private final TextView yearText;
        private final TextView genreText;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.titleText);
            yearText  = itemView.findViewById(R.id.yearText);
            genreText = itemView.findViewById(R.id.genreText);
        }

        /**
         * Populates the card with movie data.
         * All getters always return a non-null string — no extra null checks needed.
         */
        public void bind(Movie movie) {
            titleText.setText(movie.getTitle());
            yearText.setText(movie.getDisplayYear());
            genreText.setText(movie.getGenre());
        }
    }
}