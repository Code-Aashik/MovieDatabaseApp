package com.example.moviedatabaseapp;

/**
 * Thrown when the movie JSON file cannot be found or its top-level
 * structure is too broken to parse at all.
 *
 * Individual bad entries are NOT thrown — they are skipped silently
 * with a log warning. This exception is reserved for fatal load errors.
 */
public class MovieLoadException extends Exception {

    public MovieLoadException(String message) {
        super(message);
    }

    public MovieLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}