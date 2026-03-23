package com.example.moviedatabaseapp;

/**
 * Model class representing a single Movie.
 * Validates all fields on construction — invalid values get safe defaults.
 */
public class Movie {

    // ── Constants ─────────────────────────────────────────────────────────────
    public static final String UNKNOWN_TITLE = "Unknown Title";
    public static final String UNKNOWN_GENRE = "Unknown Genre";
    public static final int    MIN_YEAR      = 1888; // first film ever made
    public static final int    MAX_YEAR      = 2100;

    // ── Fields ────────────────────────────────────────────────────────────────
    private String  title;
    private Integer year;          // null = missing / invalid
    private String  genre;
    private String  posterResource; // null = no poster

    // ── Constructor ───────────────────────────────────────────────────────────
    public Movie(String title, Integer year, String genre, String posterResource) {
        setTitle(title);
        setYear(year);
        setGenre(genre);
        setPosterResource(posterResource);
    }

    // ── Setters (with validation) ─────────────────────────────────────────────

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            this.title = UNKNOWN_TITLE;
        } else {
            this.title = title.trim();
        }
    }

    public void setYear(Integer year) {
        if (year == null || year < MIN_YEAR || year > MAX_YEAR) {
            this.year = null;
        } else {
            this.year = year;
        }
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            this.genre = UNKNOWN_GENRE;
        } else {
            this.genre = genre.trim();
        }
    }

    public void setPosterResource(String posterResource) {
        this.posterResource = posterResource;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String  getTitle()          { return title; }
    public Integer getYear()           { return year; }
    public String  getGenre()          { return genre; }
    public String  getPosterResource() { return posterResource; }

    /** Returns year as a display string, or "Year Unknown" when invalid. */
    public String getDisplayYear() {
        return (year != null) ? String.valueOf(year) : "Year Unknown";
    }

    @Override
    public String toString() {
        return "Movie{title='" + title + "', year=" + year
                + ", genre='" + genre + "', poster='" + posterResource + "'}";
    }
}