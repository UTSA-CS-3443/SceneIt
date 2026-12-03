package edu.utsa.cs3443.sceneit.controller;

import edu.utsa.cs3443.sceneit.model.Media;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;


/**
 * Populates the read-only details window for Watched and Want to Watch entries.
 * It reads a supplied {@link Media} object without changing the manager or CSV
 * files. The rating row is hidden for entries without a rating.
 */
public class ViewEntryController {
    // Names and types match the controls declared with fx:id in view-entry.fxml.
    @FXML
    private Label titleLabel;
    @FXML
    private Label mediaTypeLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label releaseYearLabel;
    @FXML
    private Label ratingLabel;
    @FXML
    private HBox ratingBox;
    @FXML
    private Label genresLabel;
    @FXML
    private TextArea notesTextArea;

    /**
     * Displays an entry after FXML loading has injected the controls.
     * Unlike initialize(), this runs when the opening controller supplies the
     * chosen entry. Formatting here changes labels, not the model's stored data.
     *
     * @param media non-null entry whose details should be displayed
     */
    public void setMedia(Media media) {
        // Populate all labels
        titleLabel.setText(media.getTitle());

        /* Since getType() returns it in the following ways listed in the "if" statements below,
            we check for them and then translate them to how we want the text to be formatted
        */
        String type = media.getType();
        if (type.equals("MOVIE")) {
            mediaTypeLabel.setText("Movie");
        } else {
            mediaTypeLabel.setText("TV Show");
        }

        // Same logic above applies here
        String watchStatus = media.getWatchStatus().toString();
        if  (watchStatus.equals("WATCHED")) {
            statusLabel.setText("Watched");
        } else {
            statusLabel.setText("Want to Watch");
        }

        releaseYearLabel.setText(
                String.valueOf(media.getReleaseYear())
        );

        // Watched entry (has rating)
        if (media.getRating() != null) {
            ratingLabel.setText(String.valueOf(media.getRating()));
            ratingBox.setVisible(true);
            ratingBox.setManaged(true);
        } else { // Want to watch entry (no rating)
            ratingLabel.setText("");
            // Hide the heading and value together, without leaving an empty row
            ratingBox.setVisible(false);
            ratingBox.setManaged(false);
        }
        // Join separate genre strings only for display; the original list is unchanged.
        genresLabel.setText(String.join(", ", media.getGenres()));

        notesTextArea.setText(media.getNotes());
        notesTextArea.setWrapText(true);
        // Read-only text can still be selected and scrolled.
        notesTextArea.setEditable(false);
    }

    /** Closes this popup and reveals the main screen; no save is required. */
    @FXML
    private void handleBackButton(){
        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }


}
