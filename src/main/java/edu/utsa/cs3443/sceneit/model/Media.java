package edu.utsa.cs3443.sceneit.model;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

/**
 * Common data and validation rules for movie and TV show entries.
 *
 * <p>This MVC model stores entry details without displaying controls or saving
 * files. Controllers apply changes through its methods, while {@link CsvStorage}
 * handles persistence. Watched entries require ratings and may have one favorite
 * scene; Want to Watch entries have neither a rating nor a favorite scene.</p>
 */
public abstract class Media {
    // The ID stays unchanged so a saved scene continues to reference its owner
    private final int id;
    private LocalDate date;
    private String title;
    private int releaseYear;
    private List<String> genres;
    private WatchStatus watchStatus;
    private Double rating; // null means the entry has not been rated (Want to Watch)
    private String notes;
    private FavoriteScene favoriteScene; // null means no SceneIt; otherwise one Sceneit per entry

    /**
     * Creates an entry and validates its initial values.
     *
     * @param id entry ID
     * @param date entry log date
     * @param title show media title
     * @param releaseYear release year
     * @param genres A list of genre names, stored as pipe-separated text in the CSV file
     * @param watchStatus WANT_TO_WATCH or WATCHED
     * @param rating rating from 1.0 to 5.0 (NULL for WANT_TO_WATCH)
     * @param notes optional general notes; null becomes an empty string
     * @throws IllegalArgumentException if required data is missing, a value is
     *         invalid, or the rating does not match the watch status
     */
    protected Media(int id, LocalDate date, String title, int releaseYear, List<String> genres,
                    WatchStatus watchStatus, Double rating, String notes) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }
        if (watchStatus == null) {
            throw new IllegalArgumentException("Watch status is required.");
        }

        this.id = id;

        // Construction and later edits share the same field validation.
        setDate(date);
        setTitle(title);
        setReleaseYear(releaseYear);
        setGenres(genres);
        setNotes(notes);

        // Assign status and rating together to keep the entry consistent.
        if (watchStatus == WatchStatus.WATCHED) {
            if (rating == null) {
                throw new IllegalArgumentException(
                        "Watched media must have a rating.");
            }
            markWatched(rating);
        } else {
            if (rating != null) {
                throw new IllegalArgumentException(
                        "Want to Watch media cannot have a rating.");
            }
            this.watchStatus = WatchStatus.WANT_TO_WATCH;
        }
    }

    /**
     * Returns the storage identifier supplied by the concrete media type.
     *
     * @return {@code MOVIE} or {@code TV_SHOW}, rather than a display label
     */
    public abstract String getType();

    /**
     * Returns the entry's fixed ID.
     *
     * @return ID used by the manager and scene CSV records
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the date selected for this entry.
     *
     * @return entry date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the title without surrounding whitespace.
     *
     * @return movie or show title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the release year, separate from the user's entry date.
     *
     * @return positive release year
     */
    public int getReleaseYear() {
        return releaseYear;
    }

    /**
     * Returns a copy of the entry's genre list.
     *
     * @return genres; changing the returned list does not change the entry
     */
    public List<String> getGenres() {
        return new ArrayList<>(genres);
    }

    /**
     * Returns whether the entry is watched or waiting to be watched.
     *
     * @return current watch status
     */
    public WatchStatus getWatchStatus() {
        return watchStatus;
    }

    /**
     * Returns the user's rating if the entry has been watched.
     *
     * @return rating from 1 to 5, or null for Want to Watch
     */
    public Double getRating() {
        return rating;
    }

    /**
     * Returns general notes, separate from the favorite-scene description.
     *
     * @return notes, possibly empty but never null
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the favorite scene attached to this entry.
     *
     * @return the scene object, or null if no SceneIt is recorded
     */
    public FavoriteScene getFavoriteScene() {
        return favoriteScene;
    }

    /**
     * Updates the title after removing surrounding whitespace.
     *
     * @param title new movie or show title
     * @throws IllegalArgumentException if the title is null or blank
     */
    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank.");
        }
        this.title = title.trim();
    }

    /**
     * Updates the user-selected entry date.
     *
     * @param date new entry date
     * @throws IllegalArgumentException if the date is null
     */
    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        this.date = date;
    }

    /**
     * Updates the release year.
     *
     * @param releaseYear new release year
     * @throws IllegalArgumentException if the year is not positive
     */
    public void setReleaseYear(int releaseYear) {
        if (releaseYear <= 0) {
            throw new IllegalArgumentException("Year must be positive.");
        }
        this.releaseYear = releaseYear;
    }

    /**
     * Validates and copies a new genre list, trimming each genre.
     *
     * @param genres nonempty list of genre names
     * @throws IllegalArgumentException if the list is null or empty, or a genre
     *         is null, blank, or contains {@code |}
     */
    public void setGenres(List<String> genres) {
        // Genres list cannot be empty
        if (genres == null || genres.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one genre is required.");
        }

        // Create new genres list
        List<String> cleanedGenres = new ArrayList<>();

        // Check each genre
        for (String genre : genres) {
            if (genre == null || genre.trim().isEmpty()) {
                throw new IllegalArgumentException("Genre cannot be blank.");
            }
            if (genre.contains("|")) {
                // CSV storage reserves pipes for separating genres in one field.
                throw new IllegalArgumentException(
                        "Genre cannot contain the | separator.");
            }

            cleanedGenres.add(genre.trim());
        }

        // Replace entry genres after validating every new genre
        this.genres = cleanedGenres;
    }

    /**
     * Updates general notes, trimming surrounding whitespace.
     *
     * @param notes new notes; null clears the notes to an empty string
     */
    public void setNotes(String notes) {
        if (notes == null) {
            this.notes = "";
        } else {
            this.notes = notes.trim();
        }
    }

    /**
     * Marks the entry watched and assigns a valid rating together.
     * Existing notes and any favorite scene are preserved.
     *
     * @param rating finite user rating from 1 to 5, inclusive
     * @throws IllegalArgumentException if the rating is outside the range,
     *         infinite, or NaN
     */
    public void markWatched(double rating) {
        if (!Double.isFinite(rating) || rating < 1.0 || rating > 5.0) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }

        this.rating = rating;
        this.watchStatus = WatchStatus.WATCHED;
    }

    /**
     * Moves the entry to Want to Watch and clears its rating and favorite scene.
     * Other entry details, including general notes, are preserved.
     */
    public void markWantToWatch() {
        this.watchStatus = WatchStatus.WANT_TO_WATCH;
        this.rating = null;
        this.favoriteScene = null;
    }

    /**
     * Attaches or replaces the entry's single favorite scene.
     *
     * @param favoriteScene scene to associate with this watched entry
     * @throws IllegalStateException if the entry is not watched
     * @throws IllegalArgumentException if the scene is null
     */
    public void setFavoriteScene(FavoriteScene favoriteScene) {
        // Ensure that it is a WATCHED entry
        if (watchStatus != WatchStatus.WATCHED) {
            throw new IllegalStateException(
                    "Only Watched media can have a SceneIt.");
        }
        if (favoriteScene == null) {
            throw new IllegalArgumentException("Favorite scene is required.");
        }
        // Set the Sceneit
        this.favoriteScene = favoriteScene;
    }

    /**
     * Removes only the favorite scene, keeping the media entry and its review.
     * Calling this when no scene exists has no effect.
     */
    public void removeFavoriteScene() {
        this.favoriteScene = null;
    }
}
