package edu.utsa.cs3443.sceneit.controller;

import edu.utsa.cs3443.sceneit.model.FavoriteScene;
import edu.utsa.cs3443.sceneit.model.Media;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * Populates the read-only SceneIt window with a media entry and its favorite scene.
 * The main screen opens this view from the SceneIt list, whose entries already
 * have favorite scenes. This controller does not modify or save application data.
 */
public class ViewSceneitController {
    // FXML injects the labels and description area before setMedia() is called.
    @FXML
    private Label titleLabel;
    @FXML
    private Label mediaTypeLabel;
    @FXML
    private Label releaseYearLabel;
    @FXML
    private Label ratingLabel;
    @FXML
    private Label genresLabel;
    @FXML
    private TextArea sceneItTextArea;

    /**
     * Displays media details and, if present, the favorite-scene description.
     * Call after FXML loading. A missing scene leaves the description area as it
     * is; the normal SceneIt-list path supplies an entry that has a scene.
     *
     * @param media non-null watched entry selected from the SceneIt list
     */
    public void setMedia(Media media) {
        // Populate all the fields
        titleLabel.setText(media.getTitle());
        if (media.getType().equals("MOVIE")) {
            mediaTypeLabel.setText("Movie");
        } else {
            mediaTypeLabel.setText("TV Show");
        }
        releaseYearLabel.setText(String.valueOf(media.getReleaseYear()));
        ratingLabel.setText(String.valueOf(media.getRating()));
        genresLabel.setText(String.join(", ", media.getGenres()));

        // Make sure the Sceneit has a valid description
        if (media.getFavoriteScene() != null) {
            sceneItTextArea.setText(
                    media.getFavoriteScene().getDescription()
            );
        }
        // Disable editing for Sceneit text area
        sceneItTextArea.setWrapText(true);
        sceneItTextArea.setEditable(false);

    }

    /** Closes the SceneIt popup without changing the entry or its favorite scene. */
    @FXML
    private void handleBackButton() {
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }
}
