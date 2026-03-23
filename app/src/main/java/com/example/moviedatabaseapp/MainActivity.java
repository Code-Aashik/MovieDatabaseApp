package com.example.moviedatabaseapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Main (and only) screen of the Movie Database App.
 *
 * Responsibilities:
 *  1. Set up the RecyclerView with a MovieAdapter.
 *  2. Load movie data from JSON via JsonUtils.
 *  3. Show a user-friendly error message if loading fails completely.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView     errorText;
    private MovieAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupRecyclerView();
        loadMovieData();
    }

    /**
     * Initialises the RecyclerView with a LinearLayoutManager and an empty adapter.
     */
    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.recyclerView);
        errorText    = findViewById(R.id.errorText);

        adapter = new MovieAdapter(null);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    /**
     * Reads and parses movies.json.
     * On success  → updates the adapter with the movie list.
     * On failure  → hides the RecyclerView and shows a readable error message.
     */
    private void loadMovieData() {
        try {
            List<Movie> movies = JsonUtils.loadMoviesFromJson(this);

            if (movies.isEmpty()) {
                showError("No valid movies found in the data file.\nPlease check movies.json.");
            } else {
                adapter.updateMovies(movies);
            }

        } catch (MovieLoadException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Hides the list and shows a full-screen error message instead.
     */
    private void showError(String message) {
        recyclerView.setVisibility(View.GONE);
        errorText.setVisibility(View.VISIBLE);
        errorText.setText(message);
    }
}