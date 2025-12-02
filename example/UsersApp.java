package org.example;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

/**
 * UsersApp is a management class responsible for storing,
 * sorting, and loading User objects from a text file.
 *
 * It acts as the “backend” component for all user-related operations.
 */
public class UsersApp {

    /** A dynamic list that stores all User objects. */
    private ArrayList<User> usersList;

    /**
     * Constructor that initializes an empty list of users.
     */
    public UsersApp() {
        usersList = new ArrayList<>();
    }

    /**
     * Adds a new User object to the users list.
     *
     * @param user the User to add
     */
    public void addUser(User user) {
        usersList.add(user);
    }

    /**
     * Sorts users alphabetically by username,
     * and if usernames are equal, sorts by password.
     */
    public void sortUsers() {
        usersList.sort(
                Comparator.comparing(User::getUsername)
                        .thenComparing(User::getPassword)
        );
    }

    /**
     * Returns the list of all loaded users.
     *
     * @return ArrayList of User objects
     */
    public ArrayList<User> getUsersList() {
        return usersList;
    }

    /**
     * Loads users from a text file where each line contains:
     *      username password
     * Spaces/tabs between fields are allowed.
     * For each valid line, a new User is created and added to the list.
     *
     * @param filePath path to the users file (e.g. "src/main/resources/Users.txt")
     */
    public void loadUsersFromFile(String filePath) {
        try (Scanner reader = new Scanner(new File(filePath))) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine().trim();

                // Skip empty lines if they exist
                if (line.isEmpty()) continue;

                // Split line into fields by spaces or tabs
                String[] parts = line.split("\\s+");

                // Valid line must contain: username password
                if (parts.length >= 2) {
                    usersList.add(new User(parts[0].trim(), parts[1].trim()));
                }
            }

            // Sort users after loading
            sortUsers();

        } catch (Exception e) {
            // File not found OR failed to parse
            System.out.println("Users file not found!");
        }
    }
}
