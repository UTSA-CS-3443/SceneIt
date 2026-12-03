package edu.utsa.cs3443.sceneit.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds media entries in memory and provides lookup and collection operations.
 *
 * <p>Controllers use this model to add, replace, remove, and filter entries.
 * Changes are not automatically saved; {@link CsvStorage#save(Manager)} writes
 * the collection to disk. The SceneIt list contains media with favorite scenes,
 * not a separate set of duplicate media entries.</p>
 */
public class Manager {
    private final List<Media> mediaList;

    /** Creates an empty media collection. */
    public Manager() {
        mediaList = new ArrayList<>();
    }

    /**
     * Finds an entry by its persistent ID.
     *
     * @param id ID to search for
     * @return the stored object, or null if no entry matches
     */
    public Media findById(int id) {
        for (Media item : mediaList) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    /**
     * Chooses an ID one greater than the largest ID currently stored.
     * Removing the entry with the highest ID can allow that ID to be reused.
     *
     * @return 1 for an empty collection, otherwise the current maximum plus 1
     */
    public int getNextId() {
        int highestId = 0;
        for (Media media : mediaList) {
            if (media.getId() > highestId) {
                highestId = media.getId();
            }
        }

        return highestId + 1;
    }

    /**
     * Appends an entry whose ID is not already in this collection.
     *
     * @param media entry to store
     * @throws IllegalArgumentException if the entry is null or its ID is in use
     */
    public void addMedia(Media media) {
        // Ensure the media to be added is not null, and does not already exist
        if (media == null) {
            throw new IllegalArgumentException("Media cannot be null.");
        }
        if (findById(media.getId()) != null) {
            throw new IllegalArgumentException("Media ID already exists.");
        }
        // Add media entry to list after validating
        mediaList.add(media);
    }

    /**
     * Replaces an existing entry with another object having the same ID.
     * The original list position is preserved. Replacing the object allows an
     * edit to change a Movie to a TvShow while retaining its persistent ID.
     *
     * @param replacement completed, validated replacement entry
     * @throws IllegalArgumentException if the replacement is null or no entry
     *         has its ID
     */
    public void replaceMedia(Media replacement) {
        // Validate replacement
        if (replacement == null) {
            throw new IllegalArgumentException("Replacement cannot be null.");
        }

        // Find the matching Media entry and replace it once found
        for (int i = 0; i < mediaList.size(); i++) {
            Media existing = mediaList.get(i);
            if (existing.getId() == replacement.getId()) {
                mediaList.set(i, replacement);
                return;
            }
        }

        throw new IllegalArgumentException("Entry to replace does not exist.");
    }

    /**
     * Removes the supplied object using list equality, not an ID lookup.
     * Media does not override equality, so pass the stored object itself.
     *
     * @param media stored object to remove
     * @return true if an object was removed, otherwise false
     */
    public boolean removeMedia(Media media) {
        return mediaList.remove(media);
    }

    /**
     * Returns a separate list referring to the same stored media objects.
     * Adding or removing items from the returned list does not change this
     * collection, but changing an object in it changes that stored object.
     *
     * @return all entries in collection order
     */
    public List<Media> getMediaList() {
        return new ArrayList<>(mediaList);
    }

    /**
     * Selects entries whose stored watch status matches the requested status.
     * Use {@link #getSceneIts()} to select entries with favorite scenes.
     *
     * @param status status to match, normally WATCHED or WANT_TO_WATCH
     * @return a new list of matching stored objects in collection order
     */
    public List<Media> getByStatus(WatchStatus status) {
        List<Media> result = new ArrayList<>();
        for (Media item : mediaList) {
            if (item.getWatchStatus() == status) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Selects entries that have Sceneits
     * Each entry holds at most one scene and also remains in the Watched list.
     *
     * @return a new list of matching stored objects in collection order
     */
    public List<Media> getSceneIts() {
        List<Media> result = new ArrayList<>();

        for (Media item : mediaList) {
            if (item.getFavoriteScene() != null) {
                result.add(item);
            }
        }

        return result;
    }
}
