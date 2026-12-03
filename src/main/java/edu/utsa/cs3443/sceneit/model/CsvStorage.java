package edu.utsa.cs3443.sceneit.model;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.time.LocalDate;

/**
 * Loads and saves model data in two local CSV files
 *
 * <p>{@code media.csv} holds entry fields, and {@code scenes.csv} holds optional
 * favorite scenes linked by media ID. Dates use ISO format ({@code yyyy-MM-dd}),
 * genres are pipe-separated inside one CSV field, and an empty rating represents
 * an unwatched entry. Apache Commons CSV handles headers and CSV quoting.</p>
 */
public class CsvStorage {
    private final Path mediaFile;
    private final Path scenesFile;

    /**
     * Resolves both data file paths without opening or creating the files.
     *
     * @param dataDirectory directory containing media.csv and scenes.csv
     * @throws NullPointerException if the directory is null
     */
    public CsvStorage(Path dataDirectory) {
        mediaFile = dataDirectory.resolve("media.csv");
        scenesFile = dataDirectory.resolve("scenes.csv");
    }


    /**
     * Creates a manager object to store the media entries, then attaches their saved scenes
     * Both files must exist with their expected headers. Invalid records are
     * reported to the caller rather than silently skipped or repaired.
     *
     * @return a new manager containing the loaded entries and linked sceneits
     * @throws IOException if opening, reading, or closing a file fails
     * @throws IllegalArgumentException if a numeric or enum value is invalid,
     *         a header is missing, model validation fails, an ID is duplicated,
     *         or a scene references an unknown owner
     * @throws java.time.format.DateTimeParseException if an entry date is invalid
     * @throws IllegalStateException if a scene is attached to unwatched media
     */

    public Manager load()  throws IOException {

        // Create the manager
        Manager manager = new Manager();

        // Each new parser uses the first record of its own file as the header
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        // Load media first so scene owners can be found by ID in the next block
        try (
                Reader reader = Files.newBufferedReader(mediaFile);
                CSVParser parser = format.parse(reader);
        ) {
            for (CSVRecord record : parser) {
                // Get all the data for each media entry
                int id = Integer.parseInt(record.get("id"));
                LocalDate date = LocalDate.parse(record.get("date").trim());
                String type = record.get("type");
                String title = record.get("title");
                int releaseYear = Integer.parseInt(record.get("releaseYear"));

                String genresText = record.get("genres");
                String watchStatusText = record.get("watchStatus");
                String ratingText = record.get("rating").trim();
                String notes =  record.get("notes");

                // This is because we use | to split a list of genres
                List<String> genres = Arrays.asList(genresText.split("\\|"));
                WatchStatus watchStatus = WatchStatus.valueOf(watchStatusText);

                // Get the rating if it exists; null represents no rating
                Double rating = null;
                if (!ratingText.isEmpty()) {
                    rating = Double.parseDouble(ratingText);
                }


                // Assign the type of record and create the object
                Media media;
                if (type.equals("MOVIE")) {
                    media = new Movie(
                            id, date, title, releaseYear, genres, watchStatus, rating, notes
                    );
                } else if (type.equals("TV_SHOW")) {
                    media = new TvShow(
                            id, date, title, releaseYear, genres, watchStatus, rating, notes
                    );
                } else {
                    throw new IllegalArgumentException("Unknown record type: " + type);
                }

                // Add the entry to the manager list
                manager.addMedia(media);
            }

        }

        // IDs link scenes to the existing entries, keeping each media entry unique
        try (
                Reader reader = Files.newBufferedReader(scenesFile);
                CSVParser parser = format.parse(reader);
        ) {
            for (CSVRecord record : parser) {

                // Get all the fields
                int mediaId = Integer.parseInt(record.get("mediaId"));
                String description = record.get("description");

                // Get the corresponding 'Watched' entry it belongs to
                Media owner = manager.findById(mediaId);

                if (owner == null) {
                    throw new IllegalArgumentException("Scene references unknown media id: " + mediaId);
                }

                if (owner.getFavoriteScene() != null) {
                    throw new IllegalArgumentException("Duplicate SceneIt for media ID: " + mediaId);
                }

                // Create the Sceneit object & attach it to its existing media entry
                FavoriteScene scene = new FavoriteScene(description);
                owner.setFavoriteScene(scene);
            }
        }

        return manager;
    }

    /**
     * Overwrites both CSV files with the manager's current entries and scenes.
     * CSVPrinter handles commas, quotation marks, and newlines inside fields.
     * Entries without a scene produce no scene record, so saving also persists
     * scene removals and full entry deletions.
     *
     * <p>The directory must already exist. Files are written sequentially, not
     * as one transaction; a failure can leave a partially completed save.
     * The caller is responsible for reporting save failures.</p>
     *
     * @param manager collection to persist
     * @throws IOException if opening, writing, or closing either file fails
     * @throws NullPointerException if the manager is null
     */

    public void save(Manager manager) throws IOException {

        // Set the format for the media.csv file
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader("id", "date", "type", "title", "releaseYear",
                        "genres", "watchStatus", "rating", "notes")
                .get();

        try (
                Writer writer = Files.newBufferedWriter(mediaFile);
                CSVPrinter printer = new CSVPrinter(writer, format);
        ) {
            for (Media media : manager.getMediaList()) {
                // Field order matches the header
                printer.printRecord(
                        media.getId(),
                        media.getDate(),
                        media.getType(),
                        media.getTitle(),
                        media.getReleaseYear(),
                        // Keep all genres in one field using the pipe separator.
                        String.join("|", media.getGenres()),
                        media.getWatchStatus().name(),
                        media.getRating(),
                        media.getNotes()
                );
            }
        }

        // Set format for the scenes.csv file
        CSVFormat sceneFormat = CSVFormat.DEFAULT.builder()
                .setHeader("mediaId", "description")
                .get();

        try (
                Writer writer = Files.newBufferedWriter(scenesFile);
                CSVPrinter printer = new CSVPrinter(writer, sceneFormat);
        ) {
            // For every entry that has a Sceneit, get their ID and description and write it to scenes.csv
            for (Media media : manager.getMediaList()) {
                FavoriteScene scene = media.getFavoriteScene();
                if (scene != null) {
                    printer.printRecord(
                            media.getId(),
                            scene.getDescription()
                    );
                }
            }
        }

    }

}
