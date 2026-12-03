package edu.utsa.cs3443.sceneit.model;

import java.util.List;
import java.time.LocalDate;

/**
 * Represents a TV show using the shared fields and validation in {@link Media}.
 * A tracked season can have its own entry with the season in the title
 * For example, you'd have two entries: "Stranger Things S1" and "Stranger Things S2"
 */
public class TvShow extends Media {
    /**
     * Creates a TV show and delegates field validation to {@link Media}.
     *
     * @param id entry ID
     * @param date entry log date
     * @param title show title
     * @param releaseYear release year
     * @param genres A list of genre names, stored as pipe-separated text in the CSV file
     * @param watchStatus WANT_TO_WATCH or WATCHED
     * @param rating rating from 1.0 to 5.0 (NULL for WANT_TO_WATCH)
     * @param notes optional general notes; null becomes an empty string
     * @throws IllegalArgumentException if a value violates Media's validation rules
     */
    public TvShow(int id, LocalDate date, String title, int releaseYear, List<String> genres, WatchStatus watchStatus, Double rating, String notes) {
        super(id, date, title, releaseYear, genres, watchStatus, rating, notes);
    }

    /**
     * Returns the TV show identifier used in CSV records.
     *
     * @return {@code TV_SHOW}
     */
    @Override
    public String getType() {
        return "TV_SHOW";
    }
}
