package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) responsible for persisting, retrieving, and updating User records in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants (FILE, HEADERS) hide internal storage paths and schema layout.
 * - Abstraction: Exposes high-level user persistence operations (createUser, findByUsername, getAllUsers, setUserActive)
 *   while hiding CSV file reading, row parsing, and ID generation details.
 */
public class UserDAO { // [OOP: Abstraction] Provides a clean persistence API for User entities

    private static final String FILE = "users.csv"; // [OOP: Encapsulation] Private constant storing the CSV filename
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private constant defining CSV column headers
        "user_id", "username", "full_name", "password_hash", "password_salt", "role", "is_active" // Column names for users.csv
    };

    public void createUser( // [OOP: Abstraction] Abstracts user creation and persistence into a single method
            String username, // Account username
            String fullName, // User's full display name
            String passwordHash, // Hashed password string
            String passwordSalt, // Salt used for password hashing
            UserRole role) throws SQLException { // Assigned role enum for the user
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all existing user rows from CSV
        int id = CsvStorage.nextIntId(rows, 0); // Generates the next sequential integer user ID
        rows.add(new String[]{ // Appends a new user record row to the list
            String.valueOf(id), // Converts generated ID to string
            username, // Stores username
            fullName, // Stores full name
            passwordHash, // Stores password hash
            passwordSalt, // Stores password salt
            role.name(), // Converts UserRole enum to its string name
            "true" // Marks new user as active by default
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Persists the updated rows back to CSV
    }

    public User findByUsername(String username) throws SQLException { // [OOP: Abstraction] Looks up a user by username
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Loads all user rows from CSV
        for (String[] r : rows) { // Iterates through each CSV row
            if (r[1].equals(username)) { // Checks if the username column matches the target
                return new User( // Constructs and returns a full User model including credentials
                    Integer.parseInt(r[0]), // Parses user_id
                    r[1], // Extracts username
                    r[2], // Extracts full_name
                    UserRole.valueOf(r[5]), // Parses UserRole enum from string
                    Boolean.parseBoolean(r[6]), // Parses is_active flag
                    r[3], // Extracts password_hash
                    r[4] // Extracts password_salt
                );
            }
        }
        return null; // Returns null if no matching username was found
    }

    public List<User> getAllUsers() throws SQLException { // [OOP: Abstraction] Retrieves all users sorted by ID
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all user rows from CSV
        List<User> users = new ArrayList<>(); // Initializes list to hold mapped User objects
        for (String[] r : rows) { // Iterates over each raw CSV row
            users.add(new User( // Maps row to a User object without exposing password hash/salt
                Integer.parseInt(r[0]), // Parses user_id
                r[1], // Extracts username
                r[2], // Extracts full_name
                UserRole.valueOf(r[5]), // Parses UserRole enum
                Boolean.parseBoolean(r[6]) // Parses is_active flag
            ));
        }
        users.sort(Comparator.comparingInt(User::getUserId)); // Sorts users in ascending order of userId
        return users; // Returns the sorted list of users
    }

    public void setUserActive(int userId, boolean active) throws SQLException { // [OOP: Abstraction] Updates a user's active status
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all user rows from CSV
        boolean found = false; // Tracks whether the target user ID was located
        for (String[] r : rows) { // Scans rows for matching user ID
            if (Integer.parseInt(r[0]) == userId) { // Compares parsed user_id with target userId
                r[6] = String.valueOf(active); // Updates the is_active column
                found = true; // Marks that the user was found
                break; // Exits loop early once updated
            }
        }
        if (!found) { // Checks if no matching user ID existed
            throw new SQLException("User not found."); // Signals failure when user does not exist
        }
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Saves modified rows back to CSV
    }
}
