package edu.utsa.cs3443.sceneit.controller;

import edu.utsa.cs3443.sceneit.model.Manager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Handles navigation from the welcome screen to the main screen.
 * The existing manager is passed to the next controller so navigation does not
 * create a second collection or reload the CSV files.
 */
public class WelcomeScreenController {

    private Manager manager;
    /**
     * Supplies the collection to pass to the main screen when Continue is clicked.
     *
     * @param manager initialized manager shared by the application
     */
    public void setManager(Manager manager) {
        this.manager= manager;
    }

    /**
     * Loads the main layout, passes its controller the manager, and replaces the
     * welcome scene in the existing window. Loading failures are printed to the console.
     *
     * @param event Continue button action, used to find the current window
     */
    @FXML
    private void handleContinueButton(ActionEvent event){
        try{
            // Load the resource and let FXMLLoader inject its controller fields first.
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu.utsa.cs3443/layouts/main-screen.fxml"));
            Parent root = loader.load();

            //passing to mainscreen controller
            MainScreenController mainController = loader.getController();
            mainController.setManager(this.manager);

            // The event source is the clicked control; walk from it to the current Stage.
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Reuse the window instead of opening an additional main-screen window.
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e){
            e.printStackTrace();
        }
    }


}
