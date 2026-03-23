package com.example.moviedatabaseapp;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class that reads movies.json from the assets folder
 * and converts it into a List of Movie objects.
 *
 * Error handling strategy:
 *  - File not found / IO error  → throws MovieLoadException (fatal, shown to user)
 *  - Top-level JSON invalid      → throws MovieLoadException (fatal, shown to user)
 *  - Individual bad entry        → logged + skipped (non-fatal)
 *  - Bad field inside an entry   → replaced with safe default (non-fatal)
 */
public class JsonUtils {

    private static final String TAG       = "JsonUtils";
    private static final String FILE_NAME = "movies.json";

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Loads and parses the local movie JSON asset.
     *
     * @param context Android context (needed to open assets).
     * @return List of Movie objects — never null, may be empty.
     * @throws MovieLoadException if the file is missing or the JSON is unreadable.
     */
    public static List<Movie> loadMoviesFromJson(Context context) throws MovieLoadException {
        String json = readFile(context);
        return parseJson(json);
    }

    // ── Step 1: read the file ─────────────────────────────────────────────────

    private static String readFile(Context context) throws MovieLoadException {
        StringBuilder sb = new StringBuilder();

        try (InputStream is = context.getAssets().open(FILE_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

        } catch (IOException e) {
            handleJsonException(e);
            throw new MovieLoadException(
                    "Could not open movies.json. Make sure the file is in the assets folder.", e);
        }

        return sb.toString();
    }

    // ── Step 2: parse JSON array ──────────────────────────────────────────────

    private static List<Movie> parseJson(String json) throws MovieLoadException {
        List<Movie> movies = new ArrayList<>();

        JSONArray array;
        try {
            array = new JSONArray(json);
        } catch (JSONException e) {
            handleJsonException(e);
            throw new MovieLoadException(
                    "movies.json is not valid JSON. Please check the file format.", e);
        }

        for (int i = 0; i < array.length(); i++) {
            try {
                JSONObject obj = array.getJSONObject(i);
                Movie movie = parseMovieObject(obj, i);
                if (movie != null) {
                    movies.add(movie);
                }
            } catch (JSONException e) {
                Log.w(TAG, "Entry [" + i + "] is not a JSON object, skipping. " + e.getMessage());
            }
        }

        Log.i(TAG, "Loaded " + movies.size() + " valid movies out of " + array.length() + " entries.");
        return movies;
    }

    // ── Step 3: parse one movie object ───────────────────────────────────────

    /**
     * Converts a single JSON object to a Movie.
     * Returns null if the object has absolutely no usable fields (e.g. empty {}).
     */
    private static Movie parseMovieObject(JSONObject obj, int index) {

        // ── title ─────────────────────────────────────────────────────────────
        String title = null;
        if (obj.has("title") && !obj.isNull("title")) {
            try {
                String raw = obj.getString("title").trim();
                if (!raw.isEmpty()) {
                    title = raw;
                } else {
                    Log.w(TAG, "Entry [" + index + "]: title is blank");
                }
            } catch (JSONException e) {
                Log.w(TAG, "Entry [" + index + "]: cannot read title — " + e.getMessage());
            }
        } else {
            Log.w(TAG, "Entry [" + index + "]: title is null or missing");
        }

        // ── year ──────────────────────────────────────────────────────────────
        Integer year = null;
        if (obj.has("year") && !obj.isNull("year")) {
            year = parseYear(obj, index);
        } else {
            Log.w(TAG, "Entry [" + index + "]: year is missing");
        }

        // ── genre ─────────────────────────────────────────────────────────────
        String genre = null;
        if (obj.has("genre") && !obj.isNull("genre")) {
            try {
                genre = obj.getString("genre").trim();
            } catch (JSONException e) {
                Log.w(TAG, "Entry [" + index + "]: cannot read genre — " + e.getMessage());
            }
        } else {
            Log.w(TAG, "Entry [" + index + "]: genre is null or missing");
        }

        // ── poster ────────────────────────────────────────────────────────────
        String poster = null;
        if (obj.has("poster") && !obj.isNull("poster")) {
            try {
                poster = obj.getString("poster");
            } catch (JSONException e) {
                Log.w(TAG, "Entry [" + index + "]: cannot read poster — " + e.getMessage());
            }
        }

        // Skip entries that have absolutely nothing usable
        if (title == null && year == null && genre == null && poster == null) {
            Log.w(TAG, "Entry [" + index + "]: no usable fields — skipping entirely.");
            return null;
        }

        return new Movie(title, year, genre, poster);
    }

    // ── Year parsing ──────────────────────────────────────────────────────────

    /**
     * Tries to extract a valid year integer from the "year" field.
     *
     * Handles all the broken cases in movies.json:
     *   "2014"                 → 2014  (numeric string)
     *   -1997                  → null  (negative, out of range)
     *   1972.5                 → 1972  (decimal, take integer part)
     *   "nineteen-ninety-four" → null  (text, NumberFormatException caught)
     *
     * @return valid year integer, or null if the value is unusable.
     */
    private static Integer parseYear(JSONObject obj, int index) {
        try {
            Object raw = obj.get("year");

            int candidate;

            if (raw instanceof Integer) {
                candidate = (Integer) raw;

            } else if (raw instanceof Long) {
                candidate = ((Long) raw).intValue();

            } else if (raw instanceof Double) {
                double d = (Double) raw;
                candidate = (int) d;
                Log.w(TAG, "Entry [" + index + "]: year " + d
                        + " is a decimal, using integer part " + candidate);

            } else {
                candidate = Integer.parseInt(raw.toString().trim());
            }

            if (candidate < Movie.MIN_YEAR || candidate > Movie.MAX_YEAR) {
                Log.w(TAG, "Entry [" + index + "]: year " + candidate
                        + " is outside valid range — treated as unknown.");
                return null;
            }

            return candidate;

        } catch (NumberFormatException e) {
            Log.w(TAG, "Entry [" + index + "]: year is not a number — treated as unknown.");
        } catch (JSONException e) {
            Log.w(TAG, "Entry [" + index + "]: error reading year — " + e.getMessage());
        }

        return null;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static void handleJsonException(Exception e) {
        Log.e(TAG, "JSON error: " + e.getMessage(), e);
    }
}