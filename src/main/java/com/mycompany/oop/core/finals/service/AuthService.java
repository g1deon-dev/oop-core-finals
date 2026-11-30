/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.UserDAO;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.util.PasswordUtil;

import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer handling user authentication, session lifecycle, and account management.
 *
 * @author g1deon-dev
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final `userDAO` and `session` fields, plus private
 *     helper `createAccount(...)` restrict direct access to account creation logic.
 *   - Abstraction: Hides password salting/hashing (`PasswordUtil`), DAO queries,
 *     and role-based security checks behind high-level authentication methods.
 *   - Composition: Has-a relationship with `UserDAO` and `UserSession`.
 *   - Polymorphism (Interface/Supertype References): Uses `List<User>` interface
 *     as the return type of `getAllUsers()`.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO(); // [OOP: Encapsulation & Composition] Private DAO for user persistence
    private final UserSession session; // [OOP: Encapsulation & Composition] Private session manager for active user state

    public AuthService(UserSession session) { // Constructs AuthService with required UserSession
        if (session == null) { // Validates session dependency is non-null
            throw new IllegalArgumentException( // Throws validation error for null session
                "User session cannot be null." // Descriptive error message
            );
        }

        this.session = session; // Stores injected UserSession reference
    }

    // Authenticate an existing user
    public User login(String username, String password) // [OOP: Abstraction] Authenticates credentials and starts session
            throws SQLException, GeneralSecurityException { // Propagates SQL and cryptographic errors

        if (username == null || username.isBlank() // Checks for missing or blank username
                || password == null || password.isEmpty()) { // Checks for missing or empty password
            throw new IllegalArgumentException( // Rejects incomplete login credentials
                "Username and password are required." // Descriptive error message
            );
        }

        User user = userDAO.findByUsername(username.trim()); // Looks up user record by trimmed username

        if (user == null || !user.isActive()) { // Rejects unknown or deactivated accounts
            throw new IllegalArgumentException( // Uses generic error to avoid leaking account existence
                "Invalid username or password." // Generic authentication failure message
            );
        }

        boolean valid = PasswordUtil.verifyPassword( // Verifies plaintext password against stored salt and hash
            password, // Supplied plaintext password
            user.getPasswordSalt(), // Stored per-user salt
            user.getPasswordHash() // Stored password hash
        );

        if (!valid) { // Rejects mismatched password
            throw new IllegalArgumentException( // Throws generic authentication failure
                "Invalid username or password." // Generic authentication failure message
            );
        }

        session.startSession(user); // Registers authenticated user in active session

        return user; // Returns authenticated User model
    }

    // Log out the current user
    public void logout() { // Terminates the current user session
        session.endSession(); // Clears active user from UserSession
    }

    // Create a user account
    // Only the Chairperson can create accounts through this method.
    public void createUser(String username, String fullName, // Creates a new staff/admin user account
                           String password, UserRole role) // Account credentials and assigned role
            throws SQLException, GeneralSecurityException { // Propagates SQL and hashing exceptions

        User currentUser = session.getCurrentUser(); // Retrieves currently logged-in user

        if (currentUser == null // Ensures a user is logged in
                || currentUser.getRole() != UserRole.CHAIRPERSON) { // Restricts account creation to CHAIRPERSON role
            throw new SecurityException( // Throws security error for unauthorized caller
                "Only the Chairperson can create user accounts." // Descriptive authorization message
            );
        }

        createAccount(username, fullName, password, role); // Delegates validated account creation to private helper
    }

    // One-time setup for the first Chairperson account
    public void createInitialChairperson( // Bootstraps the very first CHAIRPERSON account
            String username, String fullName, String password) // Initial admin credentials
            throws SQLException, GeneralSecurityException { // Propagates SQL and hashing exceptions

        if (!userDAO.getAllUsers().isEmpty()) { // Ensures setup only runs when zero users exist
            throw new SecurityException( // Blocks re-running initial setup
                "Initial account setup has already been completed." // Descriptive security error
            );
        }

        createAccount( // Creates the initial account with CHAIRPERSON role
            username, // Admin username
            fullName, // Admin full name
            password, // Admin password
            UserRole.CHAIRPERSON // Assigns top-level CHAIRPERSON role
        );
    }

    private void createAccount(String username, String fullName, // [OOP: Encapsulation] Private helper centralizing validation, hashing, and persistence
                               String password, UserRole role) // Account details and role
            throws SQLException, GeneralSecurityException { // Propagates SQL and hashing exceptions

        if (username == null || username.isBlank()) { // Validates non-blank username
            throw new IllegalArgumentException( // Rejects blank username
                "Username is required." // Descriptive error message
            );
        }

        if (fullName == null || fullName.isBlank()) { // Validates non-blank full name
            throw new IllegalArgumentException( // Rejects blank full name
                "Full name is required." // Descriptive error message
            );
        }

        if (password == null || password.length() < 8) { // Enforces minimum 8-character password policy
            throw new IllegalArgumentException( // Rejects short passwords
                "Password must contain at least 8 characters." // Descriptive error message
            );
        }

        if (role == null) { // Validates a UserRole is provided
            throw new IllegalArgumentException( // Rejects null role
                "User role is required." // Descriptive error message
            );
        }

        String cleanUsername = username.trim(); // Normalizes username whitespace
        String cleanFullName = fullName.trim(); // Normalizes full name whitespace

        if (userDAO.findByUsername(cleanUsername) != null) { // Checks for duplicate username
            throw new IllegalArgumentException( // Rejects already-taken username
                "Username is already taken." // Descriptive error message
            );
        }

        String salt = PasswordUtil.generateSalt(); // Generates cryptographic random salt

        String hash = PasswordUtil.hashPassword(password, salt); // Hashes password with generated salt

        userDAO.createUser( // Persists new user record via UserDAO
            cleanUsername, // Trimmed username
            cleanFullName, // Trimmed full name
            hash, // Computed password hash
            salt, // Generated salt
            role // Assigned UserRole
        );
    }

    public List<User> getAllUsers() throws SQLException { // [OOP: Polymorphism] Returns all user accounts via List interface
        User currentUser = session.getCurrentUser(); // Retrieves currently logged-in user

        if (currentUser == null // Ensures user is authenticated
                || currentUser.getRole() != UserRole.CHAIRPERSON) { // Restricts user listing to CHAIRPERSON
            throw new SecurityException( // Throws security error for unauthorized access
                "Access denied." // Authorization failure message
            );
        }

        return userDAO.getAllUsers(); // Delegates query to UserDAO
    }

    public void setUserActive(int userId, boolean active) // Activates or deactivates a user account
            throws SQLException { // Propagates SQL errors

        User currentUser = session.getCurrentUser(); // Retrieves currently logged-in user

        if (currentUser == null // Ensures user is authenticated
                || currentUser.getRole() != UserRole.CHAIRPERSON) { // Restricts account status changes to CHAIRPERSON
            throw new SecurityException( // Throws security error for unauthorized access
                "Access denied." // Authorization failure message
            );
        }

        if (currentUser.getUserId() == userId && !active) { // Prevents Chairperson from deactivating themselves
            throw new IllegalArgumentException( // Rejects self-deactivation
                "You cannot deactivate your own account." // Descriptive error message
            );
        }

        userDAO.setUserActive(userId, active); // Persists updated active flag via UserDAO
    }
}
