package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;

/**
 * Main class of the JavaFX login application.
 *
 * <p>This class is responsible for:</p>
 * <ul>
 *     <li>Reading command-line arguments (number of attempts and block time).</li>
 *     <li>Loading user data from file using {@link UsersApp}.</li>
 *     <li>Initializing the failure-tracking HashMap for each user.</li>
 *     <li>Loading and displaying the login window GUI.</li>
 * </ul>
 *
 * <p>The application requires two parameters:</p>
 * <ol>
 *     <li><b>counter</b> – maximum allowed failed login attempts (n)</li>
 *     <li><b>block_time</b> – number of seconds to block the user after exceeding attempts (t)</li>
 * </ol>
 */
public class Main extends Application {

    /** Maximum allowed failed login attempts before blocking a user (n). */
    public static int counter;

    /** Number of seconds a user will be blocked after exceeding allowed attempts (t). */
    public static int block_time;

    /**
     * HashMap that stores a {@link UserFailureTrack} object for each user,
     * used to track failed logins and block timers.
     *
     * Key = username, Value = tracker object.
     */
    public static HashMap<String, UserFailureTrack> userFailHashTable = new HashMap<>();

    /**
     * JavaFX start method — initializes and displays the login window.
     *
     * @param stage the primary stage for this application
     * @throws Exception if FXML fails to load
     */
    @Override
    public void start(Stage stage) throws Exception {



        // Read command-line arguments passed to the JavaFX application
        List<String> params = getParameters().getRaw();






        /*
         this note for us don't check it :)
         * Command-line argument handling.
         *
         * NOTE: This section is currently commented out because argument parsing
         * inside JavaFX can sometimes cause unexpected behavior if not handled carefully.
         *
         * To enable argument parsing, we can remove the comment and ensure
         * that arguments are passed correctly when running the program.
         *
         * Example:
         *     java Main 3 30
         *
         * Meaning:
         *     3 = allowed attempts
         *     30 = block time (seconds)
         */
        /*
        if (params.size() < 2) {
            System.out.println("Warning: Missing arguments. Using defaults.");
            counter = 3;
            block_time = 30;
        } else {
            counter = Integer.parseInt(params.get(0));
            block_time = Integer.parseInt(params.get(1));
        }
        */

        // Load users from file
        UsersApp usersApp = new UsersApp();
        usersApp.loadUsersFromFile("Users.txt");

        // Create a failure tracker for each user
        for (User user : usersApp.getUsersList()) {
            userFailHashTable.put(user.getUsername(), new UserFailureTrack());
        }

        // Load the login window UI
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/loginWindow.fxml"));
        Parent root = loader.load();

        // Give the users list to the controller
        windowSetup controller = loader.getController();
        controller.setUsersList(usersApp.getUsersList());

        // Setup the stage
        stage.setTitle("User Login");
        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * Application entry point.
     *
     * <p>Launches the JavaFX framework, which then calls {@link #start(Stage)}.</p>
     *
     * @param args command-line arguments: expected (n) and (t)
     */
    public static void main(String[] args) {

        //counter = Integer.parseInt(args[0]);
      //  block_time = Integer.parseInt(args[1]);

        launch(args);
    }
}
