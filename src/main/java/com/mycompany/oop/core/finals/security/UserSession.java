package com.mycompany.oop.core.finals.security;

import com.mycompany.oop.core.finals.model.User;

/**
 * Purpose: Manages the currently authenticated {@link User} session state, supporting
 * login validation, retrieval of the active user, and logout.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Keeps {@code currentUser} private and enforces active-user validation
 *   inside {@code startSession(User)}.
 * - Aggregation / Composition: Holds a reference to the active {@code User} model object.
 */
public class UserSession { // Session state manager for the logged-in user

    private User currentUser; // [OOP: Encapsulation & Aggregation] Holds the currently authenticated User privately

    public void startSession(User user) { // [OOP: Encapsulation] Starts a session after validating the user
        if (user == null || !user.isActive()) { // Rejects null or inactive user accounts
            throw new IllegalArgumentException( // Throws exception when user cannot log in
                "Cannot start a session for an invalid user." // Error message for invalid/inactive user
            );
        }

        this.currentUser = user; // Stores the validated user as the active session user
    }

    public User getCurrentUser() { // [OOP: Encapsulation] Returns the currently logged-in user
        return currentUser; // Returns private currentUser reference
    }

    public boolean isLoggedIn() { // [OOP: Encapsulation] Checks whether a user session is active
        return currentUser != null; // True if currentUser is non-null
    }

    public void endSession() { // [OOP: Encapsulation] Clears the active user session on logout
        currentUser = null; // Resets currentUser to null
    }
}
