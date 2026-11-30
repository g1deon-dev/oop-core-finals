package com.mycompany.oop.core.finals.security;

import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;

/**
 * Purpose: Enforces authentication and role-based access control (RBAC) checks
 * using the active {@link UserSession}.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Holds {@code session} as a {@code private final} dependency injected via constructor.
 * - Abstraction: Exposes semantic permission guards ({@code requireLogin()},
 *   {@code requireProductManagementAccess()}, etc.) that hide role-checking details from callers.
 * - Composition: Depends on and composes a {@code UserSession} instance.
 */
public class AuthorizationService { // Service class enforcing login and role-based permissions

    private final UserSession session; // [OOP: Encapsulation & Composition] Immutable reference to the active UserSession

    public AuthorizationService(UserSession session) { // Constructor injecting the UserSession dependency
        this.session = session; // Assigns the UserSession instance
    }

    public void requireLogin() { // [OOP: Abstraction] Ensures a user is currently logged in
        if (!session.isLoggedIn()) { // Checks active session state
            throw new SecurityException( // Denies access if no user is logged in
                "You must log in first." // Error message prompting login
            );
        }
    }

    public void requireProductManagementAccess() { // [OOP: Abstraction] Ensures the user has permission to manage products
        requireLogin(); // Verifies user is authenticated first

        User user = session.getCurrentUser(); // Retrieves the active User from the session

        UserRole role = user.getRole(); // Reads the user's assigned role

        if (role != UserRole.CHAIRPERSON // Checks if role is not CHAIRPERSON
                && role != UserRole.BUSINESS_MANAGER) { // Checks if role is also not BUSINESS_MANAGER
            throw new SecurityException( // Denies product management access
                "You do not have permission to manage products." // Error message for unauthorized role
            );
        }
    }

    public void requireSalesAccess() { // [OOP: Abstraction] Ensures the user has permission to record sales
        requireLogin(); // Verifies user is authenticated first

        UserRole role = session.getCurrentUser().getRole(); // Retrieves the active user's role

        if (role != UserRole.CHAIRPERSON // Checks if role is not CHAIRPERSON
                && role != UserRole.BUSINESS_MANAGER) { // Checks if role is also not BUSINESS_MANAGER
            throw new SecurityException( // Denies sales recording access
                "You do not have permission to record sales." // Error message for unauthorized role
            );
        }
    }

    public void requireProductViewAccess() { // [OOP: Abstraction] Ensures the user has permission to view products
        requireLogin(); // Verifies user is authenticated first

        UserRole role = session.getCurrentUser().getRole(); // Retrieves the active user's role

        if (role != UserRole.CHAIRPERSON // Checks if role is not CHAIRPERSON
                && role != UserRole.BUSINESS_MANAGER) { // Checks if role is also not BUSINESS_MANAGER
            throw new SecurityException( // Denies product view access
                "You do not have permission to view products." // Error message for unauthorized role
            );
        }
    }
}
