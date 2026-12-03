package edu.utsa.cs3443.sceneit.controller;
import edu.utsa.cs3443.sceneit.model.Manager;
import edu.utsa.cs3443.sceneit.model.WatchStatus;
import edu.utsa.cs3443.sceneit.model.Media;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import edu.utsa.cs3443.sceneit.model.CsvStorage;
import javafx.stage.Modality;
import javafx.scene.input.MouseButton;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Coordinates the main screen's lists, sorting, row actions, and popup windows.
 *
 * <p>The shared {@link Manager} holds application data. This controller selects
 * and sorts the entries shown by the view, delegates entry validation to the
 * model and form controller, and requests CSV saves after changes. The SceneIt
 * tab shows media with favorite scenes rather than a separate watch status.</p>
 */
public class MainScreenController {

    /** Available display orders, remembered when switching lists or refreshing. */
    private enum SortOrder {
        /** Titles in case-insensitive alphabetical order. */
        TITLE_AZ,
        /** Titles in reverse case-insensitive alphabetical order. */
        TITLE_ZA,
        /** Most recent entry dates first. */
        DATE_NEWEST,
        /** Earliest entry dates first. */
        DATE_OLDEST,
        /** Highest user ratings first. */
        RATING_HIGHEST,
        /** Lowest user ratings first. */
        RATING_LOWEST
    }

    private Manager manager;
    private SortOrder currentSortOrder = SortOrder.TITLE_AZ;
    @FXML
    private ListView<Media> mediaListView;
    @FXML
    private Button addEntryButton;
    private WatchStatus currentWatchStatus = WatchStatus.WATCHED;
    @FXML
    private MenuItem sortByRatingHighestButton;
    @FXML
    private MenuItem sortByRatingLowestButton;

    /**
     * Supplies the shared collection and displays Watched as the initial list.
     * Call this after FXML loading has connected the controls.
     *
     * @param manager initialized collection shared by the application's screens
     */
    public void setManager(Manager manager) {
        this.manager = manager;
        showWatched(); // By default, we show the Watched list as entry to the main-screen
    }

    /**
     * Sorts the displayed items using the remembered sort order.
     * Sorting affects the ListView's list, not the manager's collection order.
     * Rating sorts do nothing in Want to Watch because those entries have no rating.
     */
    private void applyCurrentSort() {
        List<Media> entries = mediaListView.getItems();

        // Identify which sort order to apply, and sort the ListView displayed
        switch(currentSortOrder) {
            case TITLE_AZ:
                entries.sort((first, second) -> first.getTitle().compareToIgnoreCase(second.getTitle()));
                break;
            case TITLE_ZA:
                entries.sort((first, second) -> second.getTitle().compareToIgnoreCase(first.getTitle()));
                break;
            case DATE_NEWEST:
                entries.sort((first, second) -> second.getDate().compareTo(first.getDate()));
                break;
            case DATE_OLDEST:
                entries.sort((first, second) -> first.getDate().compareTo(second.getDate()));
                break;
            case RATING_HIGHEST:
                // Cannot sort via rating for WANT_TO_WATCH
                if (currentWatchStatus == WatchStatus.WANT_TO_WATCH) {
                    break;
                }

                entries.sort((first, second) -> second.getRating().compareTo(first.getRating()));
                break;
            case RATING_LOWEST:
                // Cannot sort via rating for WANT_TO_WATCH
                if (currentWatchStatus == WatchStatus.WANT_TO_WATCH) {
                    break;
                }

                entries.sort((first, second) -> first.getRating().compareTo(second.getRating()));
                break;
        }

    }

    /**
     * Remembers alphabetical title order and applies it to the current view.
     *
     * @param event action from the title A-Z menu item
     */
    @FXML
    private void handleSortByTitleAZ(ActionEvent event) {
        currentSortOrder = SortOrder.TITLE_AZ;
        applyCurrentSort();
    }
    /**
     * Remembers reverse alphabetical title order and applies it to the current view.
     *
     * @param event action from the title Z-A menu item
     */
    @FXML
    private void handleSortByTitleZA(ActionEvent event) {
        currentSortOrder = SortOrder.TITLE_ZA;
        applyCurrentSort();
    }
    /**
     * Selects descending entry-date order for the current and subsequent views.
     *
     * @param event action from the newest-date menu item
     */
    @FXML
    private void handleSortByDateNewest(ActionEvent event) {
        currentSortOrder = SortOrder.DATE_NEWEST;
        applyCurrentSort();
    }
    /**
     * Selects ascending entry-date order for the current and subsequent views.
     *
     * @param event action from the oldest-date menu item
     */
    @FXML
    private void handleSortByDateOldest(ActionEvent event) {
        currentSortOrder = SortOrder.DATE_OLDEST;
        applyCurrentSort();
    }
    /**
     * Selects highest-rating-first order; unavailable in Want to Watch.
     *
     * @param event action from the highest-rating menu item
     */
    @FXML
    private void handleSortByRatingHighest(ActionEvent event) {
        currentSortOrder = SortOrder.RATING_HIGHEST;
        applyCurrentSort();
    }
    /**
     * Selects lowest-rating-first order; unavailable in Want to Watch.
     *
     * @param event action from the lowest-rating menu item
     */
    @FXML
    private void handleSortByRatingLowest(ActionEvent event) {
        currentSortOrder = SortOrder.RATING_LOWEST;
        applyCurrentSort();
    }

    /** Reloads watched entries, enables rating sorts and Add, and reapplies sorting. */
    @FXML
    private void showWatched() {
        currentWatchStatus = WatchStatus.WATCHED;
        // setAll refreshes the displayed list with references to current model objects.
        mediaListView.getItems().setAll(manager.getByStatus(WatchStatus.WATCHED));
        sortByRatingHighestButton.setDisable(false);
        sortByRatingLowestButton.setDisable(false);
        applyCurrentSort();
        addEntryButton.setVisible(true);
        addEntryButton.setManaged(true);
    }
    /** Reloads unwatched entries, disables rating sorts, and keeps Add available. */
    @FXML
    private void showWantToWatch() {
        currentWatchStatus = WatchStatus.WANT_TO_WATCH;
        mediaListView.getItems().setAll(manager.getByStatus(WatchStatus.WANT_TO_WATCH));
        sortByRatingHighestButton.setDisable(true);
        sortByRatingLowestButton.setDisable(true);
        applyCurrentSort();
        addEntryButton.setVisible(true);
        addEntryButton.setManaged(true);
    }
    /**
     * Reloads watched entries with favorite scenes and hides Add in this view.
     * A favorite scene can be added through a watched entry's Add/Edit form.
     */
    @FXML
    private void showSceneIts() {
        currentWatchStatus = WatchStatus.SCENEIT;
        mediaListView.getItems().setAll(manager.getSceneIts());
        sortByRatingHighestButton.setDisable(false);
        sortByRatingLowestButton.setDisable(false);
        applyCurrentSort();
        addEntryButton.setVisible(false);
        addEntryButton.setManaged(false);
    }

    /**
     * Opens the shared form in Add mode.
     *
     * @param event action from the Add Entry button
     */
    @FXML
    private void handleAddEntryButton(ActionEvent event) {
        // Passing null to signify we are creating a new entry
        openEntryForm(null);
    }
    /**
     * Opens the shared form with the chosen row's existing values.
     *
     * @param media entry selected through its row menu
     */
    private void handleEditEntryButton(Media media) {
        // Passing the current media to signify we are editing an existing entry
        openEntryForm(media);
    }
    /**
     * Confirms and removes either a favorite scene or the entire media entry.
     * Cancel leaves the collection untouched. After confirmation, this method
     * changes the model, attempts a CSV save, and refreshes the current list.
     * A save failure is reported without undoing the in-memory removal.
     *
     * @param media stored entry whose row menu requested deletion
     */
    private void handleDeleteEntryButton(Media media) {
        ButtonType deleteButton = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);

        // Create the alert message based on the following checks:
        String message;

        // If it's Sceneit, we delete only the Sceneit
        if (currentWatchStatus == WatchStatus.SCENEIT) {
            message = "Remove the favorite scene for \"" + media.getTitle()
                    + "\"? The Watched entry will be kept.";
        } else { // If it's Watched/Want to Watch, check if the Sceneit exists, and
                // assign message accordingly
            if (media.getFavoriteScene() != null) {
                message = "Delete \"" + media.getTitle()
                        + "\" and its Sceneit?";
            } else { // Has no sceneit
                message = "Delete \"" + media.getTitle() + "\"?";
            }
        }

        // Create the alert
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                message, deleteButton, ButtonType.CANCEL);

        confirmation.setTitle("Delete entry");
        confirmation.setHeaderText("This cannot be undone");
        confirmation.initOwner(mediaListView.getScene().getWindow());

        // Closing the dialog without a result is treated the same as Cancel.
        ButtonType choice = confirmation.showAndWait().orElse(ButtonType.CANCEL);
        if (choice != deleteButton) {
            return;
        }

        // SceneIt deletion clears only the scene; other tabs delete the whole entry.
        if (currentWatchStatus == WatchStatus.SCENEIT) {
            media.removeFavoriteScene();
        } else {
            manager.removeMedia(media);
        }

        // Update the files & save them
        try {
            CsvStorage storage = new CsvStorage(Path.of("data"));
            storage.save(manager);
        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR, "There was an error while attempting to save the files");
            error.showAndWait();
        }

        // Refresh the view after
        if (currentWatchStatus == WatchStatus.WATCHED) {
            showWatched();
        } else if  (currentWatchStatus == WatchStatus.WANT_TO_WATCH) {
            showWantToWatch();
        } else {
            showSceneIts();
        }
    }

    /**
     * Loads and displays the modal form shared by Add and Edit.
     * The form changes the shared manager; after it closes, this method attempts
     * to save both CSV files and reloads the active list. This continuation also
     * runs after Cancel, when the form has not applied changes.
     *
     * @param media entry to edit, or null to create a new entry
     */
    private void openEntryForm(Media media) {
        try {
            // Load FXML file for the add/edit entry layout
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu.utsa.cs3443/layouts/add-edit-entry-screen.fxml"));
            Parent root = loader.load();

            // Get controller for FXML layout and manager class
            // load() injects FXML fields and runs initialize() before these setters.
            AddEditEntryController controller = loader.getController();
            controller.setManager(this.manager);

            // Pass the current entry (null opens "Add" mode, otherwise if passed an entry,
            // then it will open the "Edit" mode)
            controller.setMedia(media);

            if (media == null) {
                // We use the current tab for the status to add new entry for this category
                controller.setCurrentStatus(currentWatchStatus);
            }

            // open the popup window
            Stage stage = new Stage();

            // Assign the correct title based on the mode
            if (media == null) {
                stage.setTitle("Add New Entry");
            } else {
                stage.setTitle("Edit Entry");
            }
            // Create scene and show it
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            // Pause this method until the modal form closes, then save and refresh.
            stage.showAndWait();

            // save to CSV storage
            CsvStorage storage = new CsvStorage(Path.of("data"));
            storage.save(this.manager);

            // refresh your main screen UI list (based on whichever view you were currently on)
            if (currentWatchStatus == WatchStatus.WATCHED) {
                showWatched();
            } else if (currentWatchStatus == WatchStatus.WANT_TO_WATCH) {
                showWantToWatch();
            } else {
                showSceneIts();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the read-only media details window without saving any data.
     * FXML loading errors are displayed in an alert.
     *
     * @param media non-null entry to display from Watched or Want to Watch
     */
    private void openViewEntryView(Media media) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/edu.utsa.cs3443/layouts/view-entry.fxml"
            ));
            Parent root = loader.load();

            ViewEntryController controller = loader.getController();
            controller.setMedia(media);

            Stage stage = new Stage();
            stage.setTitle("View Entry");
            stage.setScene(new Scene(root));
            stage.initOwner(mediaListView.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR,
                    "Error opening the entry: " + e.getMessage()
            );
            error.showAndWait();
        }
    }

    /**
     * Opens the read-only favorite-scene window for an entry in the SceneIt view.
     * FXML loading errors are displayed in an alert.
     *
     * @param media watched entry with a favorite scene to display
     */
    private void openSceneitView(Media media) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/edu.utsa.cs3443/layouts/view-sceneit.fxml"
            ));
            Parent root = loader.load();

            ViewSceneitController controller = loader.getController();
            controller.setMedia(media);

            Stage stage = new Stage();
            stage.setTitle("View Sceneit");
            stage.setScene(new Scene(root));
            stage.initOwner(mediaListView.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            Alert error = new Alert(Alert.AlertType.ERROR,
                    "Error opening the Sceneit: " + e.getMessage()
            );
            error.showAndWait();
        }
    }
    /**
     * Configures custom list cells after the FXML controls have been injected.
     * Each nonempty cell displays title/rating text, an entry date, and an
     * Edit/Delete menu. Double-clicking opens the view appropriate to the active tab.
     */
    @FXML
    void initialize() {
        // The factory creates cells; JavaFX later reuses them for different items.
        mediaListView.setCellFactory(listView -> new ListCell<Media>() {
            /**
             * Rebuilds a cell's visual content for its currently assigned entry.
             *
             * @param media entry assigned by JavaFX, possibly null for an empty cell
             * @param empty whether JavaFX considers this cell empty
             */
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);

                // An empty reused cell shouldn't keep the previous entry's HBox
                if (empty || media == null) {
                    setGraphic(null);
                    return;
                }


                // Build text for the cell (row item)
                String text = media.getTitle();
                if (media.getRating() != null) {
                    text += " · " + media.getRating() + "/5";
                }

                // Create a label item with the text we just made
                Label title = new Label(text);

                // Make the label have no max width
                title.setMaxWidth(Double.MAX_VALUE);

                // Store a growth constraint on the label for its future HBox parent
                HBox.setHgrow(title, Priority.ALWAYS);

                // Format only the display date (model still uses regular LocalDate format)
                Label date = new Label();
                date.setText(media.getDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)));
                date.setStyle("-fx-font-size: 18px");

                // Create the two menu choices that will pop up when clicking three dots button on each cell
                MenuItem edit = new MenuItem("Edit");
                MenuItem delete = new MenuItem("Delete");

                // These lambdas run on menu selection and capture this row's entry
                edit.setOnAction(event -> handleEditEntryButton(media));
                delete.setOnAction(event -> handleDeleteEntryButton(media));

                MenuButton options = new MenuButton("•••", null, edit, delete);

                // Arrange and display row
                HBox row = new HBox(10, title, date, options);
                row.setAlignment(Pos.CENTER_LEFT);

                setGraphic(row);

                // Query the cell's current item at click time; ignore empty cells.
                setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY
                            && event.getClickCount() == 2
                            && !isEmpty()
                            && getItem() != null) {


                        // Upon double clicking an entry, check if it is a Sceneit
                        // If so, then open the separate view FXML for it
                        if (currentWatchStatus == WatchStatus.SCENEIT) {
                            openSceneitView(getItem());
                        } else { // Otherwise, it is "Watched" or "Want to Watch" so we can open the view for them
                            // This works because openViewEntryView works for both lists, all it does is hide Rating
                            // it is a "Want to Watch"
                            openViewEntryView(getItem());
                        }
                    }
                });
            }
        });
    }
}
