package org.example;

public class User {
    // Private fields for username and password
    private String username;
    private String password;

    // Constructor: validates and sets username and password
    public User(String username, String password) throws Exception {
        checkUserName(username); // Validate username
        checkPassword(password); // Validate password
        this.username = username;
        this.password = password;
    }

    // Method to validate the username
    public static void checkUserName(String username) throws Exception {
        // Regular expression for a valid email format
        String userName = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+(\\.[A-Za-z]{2,})+$";

        // Check if username matches email pattern
        if (!username.matches(userName)) {
            throw new Exception("Please enter a valid Email as username");
        }

        // Check maximum length of username
        if (username.length() > 50) {
            throw new Exception("Username is too long, try something shorter");
        }
    }

    // Method to validate the password
    public static void checkPassword(String password) throws Exception {
        // Check minimum length
        if (password.length() < 8) {
            throw new Exception("Your password is too short, add more characters");
        }

        // Check maximum length
        if (password.length() > 12) {
            throw new Exception("Your password is too long, try a shorter one");
        }

        // Regular expression to enforce at least:
        // - one letter
        // - one digit
        // - one special character from !@#$%^&*()_+
        // And length between 8 and 12
        String passWord = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()_+])[A-Za-z\\d!@#$%^&*()_+]{8,12}$";

        // Check if password matches the pattern
        if (!password.matches(passWord)) {
            throw new Exception("Please enter a valid password");
        }
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Getter for password
    public String getPassword() {
        return password;
    }
}
