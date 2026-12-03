package edu.utsa.cs3443.sceneit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import edu.utsa.cs3443.sceneit.controller.WelcomeScreenController;
import edu.utsa.cs3443.sceneit.model.CsvStorage;
import edu.utsa.cs3443.sceneit.model.Manager;
import java.nio.file.Path;

/** Launches SceneIt by loading saved data and displaying the welcome screen. */
public class SceneitApplication extends Application {
    /**
     * Loads the shared manager and shows the initial screen in the primary window.
     *
     * @param stage primary window supplied by JavaFX
     * @throws IOException if data files or the welcome layout cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {

        // Initialize the storage object; this will allow us to create the manager object
        CsvStorage storage = new CsvStorage(Path.of("data"));
        Manager manager = storage.load();

        // Create the FXMLLoader and set it to the welcome screen, create the scene
        FXMLLoader fxmlLoader = new FXMLLoader(SceneitApplication.class.getResource("/edu.utsa.cs3443/layouts/welcome-screen.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // Get the main screen controller and set the manager to the one we made
        WelcomeScreenController controller = fxmlLoader.getController();
        controller.setManager(manager);

        // Launch the app
        stage.setTitle("Sceneit");
        stage.setScene(scene);
        stage.show();
    }
}
