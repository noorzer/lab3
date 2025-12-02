package org.example;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;

/**
 * Controller class for the login window of the application.
 *
 * <p>This class handles:</p>
 * <ul>
 *     <li>User input validation for username and password.</li>
 *     <li>Checking user credentials against the loaded user list.</li>
 *     <li>Tracking failed login attempts via {@link UserFailureTrack}.</li>
 *     <li>Blocking users temporarily after too many failed attempts.</li>
 *     <li>Opening the welcome window upon successful login.</li>
 * </ul>
 */
public class windowSetup {

    /** Text field where the user enters the username. */
    @FXML
    private TextField usernameField;

    /** Password field where the user enters the password. */
    @FXML
    private PasswordField passwordField;

    /** Label for displaying login errors or warnings. */
    @FXML
    private Label errorLabel;

    /** List of all registered users loaded from file. */
    private ArrayList<User> usersList;

    /**
     * Sets the list of users allowed to log in.
     *
     * @param usersList list of valid users loaded from Main
     */
    public void setUsersList(ArrayList<User> usersList) {
        this.usersList = usersList;
    }

    /**
     * Opens the welcome window after successful login.
     *
     * <p>Loads the <code>welcomeWindow.fxml</code> file and replaces the current
     * login scene with the welcome scene.</p>
     */
    private void openWelcomeWindow() {
        errorLabel.setText(""); // Clear previous errors
        URL fxmlUrl = getClass().getResource("/welcomWindow.fxml");

        if (fxmlUrl == null) {
            System.err.println("ERROR: welcomWindow.fxml not found!");
            return;
        }

        try {
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.setScene(new Scene(root));
            currentStage.setTitle("Welcome");
            currentStage.show();
        } catch (IOException e) {
            System.err.println("ERROR: Failed to load welcomWindow.fxml");
            e.printStackTrace();
        }
    }

    /**
     * Handles the login button click.
     *
     * <p>This function performs:</p>
     * <ul>
     *     <li>Retrieving username and password from the fields.</li>
     *     <li>Checking if the user exists in the system.</li>
     *     <li>Checking if the user is currently blocked.</li>
     *     <li>Verifying password in a separate thread.</li>
     *     <li>Updating the failure counter and blocking logic.</li>
     * </ul>
     */
    @FXML
    private void handleLogin() {

        String username = usernameField.getText();
        String password = passwordField.getText();

        // Tracker for this user (failed attempts + block time)
        UserFailureTrack tracker = Main.userFailHashTable.get(username);

        // User does not exist in the hashtable
        if (tracker == null) {
            errorLabel.setTextFill(Color.RED);
            errorLabel.setText("User does not exist");
            return;
        }

        // User is currently blocked
        if (tracker.isBlocked()) {
            long secondsLeft = (tracker.getBlockTime() - System.currentTimeMillis()) / 1000;
            errorLabel.setTextFill(Color.RED);
            errorLabel.setText("User is blocked! Try again in " + secondsLeft + " seconds.");
            return;
        }

        // Find the matching user in the users list
        User userTemp = usersList.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);

        if (userTemp == null) {
            errorLabel.setTextFill(Color.RED);
            errorLabel.setText("User does not exist");
            return;
        }

        // Run the login validation in a separate thread to avoid UI freezing
        Thread checkThread = new Thread(() -> {

            // Successful login
            if (userTemp.getPassword().equals(password)) {
                tracker.setFailureCounter(0);
                Platform.runLater(this::openWelcomeWindow);

            } else {
                // Wrong password
                tracker.incrementFailureCounter();

                if (tracker.getFailureCounter() >= Main.counter) {
                    // Block user for configured time
                    tracker.blockTransToSeconds(Main.block_time);

                    Platform.runLater(() -> {
                        errorLabel.setTextFill(Color.RED);
                        errorLabel.setText(
                                "Maximum attempts reached! User blocked for " + Main.block_time + " seconds."
                        );
                    });

                } else {
                    // Show attempts left
                    int attemptsLeft = Main.counter - tracker.getFailureCounter();
                    Platform.runLater(() -> {
                        errorLabel.setTextFill(Color.RED);
                        errorLabel.setText("Incorrect password! Attempts left: " + attemptsLeft);
                    });
                }
            }
        });

        checkThread.start();
    }
}
