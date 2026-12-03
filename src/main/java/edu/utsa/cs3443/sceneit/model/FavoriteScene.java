package edu.utsa.cs3443.sceneit.model;

/**
 * Stores the user's favorite-scene description, called a SceneIt.
 * A watched {@link Media} entry holds the reference to its scene. Removing
 * that reference does not delete the media entry or its rating.
 */
public class FavoriteScene {
    private String description;


    /**
     * Creates a favorite scene with a nonblank description.
     *
     * @param description scene description; surrounding whitespace is removed
     * @throws IllegalArgumentException if the description is null or blank
     */
    public FavoriteScene(String description) {
        setDescription(description);
    }


    /**
     * Updates the description after removing surrounding whitespace.
     *
     * @param description new description
     * @throws IllegalArgumentException if the description is null or blank
     */
    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be blank.");
        }

        this.description = description.trim();
    }

    /**
     * Returns the description without surrounding whitespace.
     *
     * @return nonblank scene description
     */
    public String getDescription() {
        return description;
    }
}
