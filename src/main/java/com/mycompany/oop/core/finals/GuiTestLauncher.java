package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.dao.UserDAO;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.view.MerchInventoryPanel;

import javax.swing.SwingUtilities;

/**
 * Purpose: Launches MerchInventoryPanel with an active admin UserSession
 * so summary cards, product table, and PromosPanel sync live with Supabase.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Hides database queries and GUI setup behind UserDAO, UserSession, and MerchInventoryPanel contracts.
 * - Encapsulation: Interacts with User and UserSession through controlled public methods rather than direct field access.
 * - Polymorphism (Lambda / Functional Interface): Supplies a Runnable lambda to SwingUtilities.invokeLater for thread-safe UI initialization.
 * - Composition / Aggregation: Coordinates UserDAO, User, UserSession, and MerchInventoryPanel instances to bootstrap the test GUI.
 */
public class GuiTestLauncher { // GUI test harness class for launching MerchInventoryPanel directly

    public static void main(String[] args) { // Program entry point for the GUI test launcher
        SwingUtilities.invokeLater(() -> { // [OOP: Polymorphism] Schedules GUI creation on the Swing EDT via a Runnable lambda
            try { // Begins exception-handled block for DAO and UI initialization
                UserDAO userDAO = new UserDAO(); // [OOP: Abstraction, Composition] Instantiates UserDAO to abstract database user operations
                User admin = userDAO.findByUsername("admin_test"); // Queries the database for the test admin user
                if (admin == null) { // Checks whether the test admin user already exists
                    userDAO.createUser("admin_test", "Admin Tester", "hash", "salt", UserRole.CHAIRPERSON); // Creates a default CHAIRPERSON test user if missing
                    admin = userDAO.findByUsername("admin_test"); // Reloads the newly created User entity from the database
                }

                UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates a UserSession object to encapsulate the active user's state
                session.startSession(admin); // [OOP: Encapsulation] Starts the session with the authenticated admin user

                MerchInventoryPanel frame = new MerchInventoryPanel(session); // [OOP: Composition] Injects the active UserSession into MerchInventoryPanel
                frame.setLocationRelativeTo(null); // Centers the window on the screen
                frame.setVisible(true); // Makes the inventory GUI frame visible to the user
            } catch (Exception ex) { // Catches any database or UI initialization exceptions
                ex.printStackTrace(); // Prints the stack trace to standard error for debugging
            }
        });
    }
}
