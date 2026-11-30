package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.view.LoginFrame;
import javax.swing.SwingUtilities;

/**
 * Purpose: Application entry point that launches the Swing login window on the Event Dispatch Thread (EDT).
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Delegates UI rendering, authentication, and window management to LoginFrame and SwingUtilities without exposing internal details.
 * - Polymorphism (Lambda / Functional Interface): Passes a Runnable lambda to SwingUtilities.invokeLater to schedule GUI startup.
 * - Composition / Object Instantiation: Instantiates LoginFrame to initiate the application's presentation layer.
 */
public class OopCoreFinals { // Main launcher class for the application

    public static void main(String[] args) { // Program entry point invoked by the JVM
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true)); // [OOP: Abstraction, Polymorphism] Schedules LoginFrame creation and display on the Swing EDT using a Runnable lambda
    }
}
