/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oop.core.finals.model;

/**
 * Represents a system user account with identity, role, status, and credential hash data.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed only through public getter methods.
 * - Polymorphism (Method Overloading): Two overloaded constructors for creating User instances with or without password credentials.
 * - Composition / Aggregation: Has-a relationship with UserRole to represent the user's assigned role.
 *
 * @author g1deon-dev
 */

public class User { // Declares the User model class
    private int userId; // [OOP: Encapsulation] Stores the unique user ID privately
    private String username; // [OOP: Encapsulation] Stores the login username privately
    private String fullName; // [OOP: Encapsulation] Stores the user's full display name privately
    private UserRole role; // [OOP: Encapsulation, Composition] Stores the user's assigned UserRole enum privately
    private boolean active; // [OOP: Encapsulation] Tracks whether the user account is active privately
    private String passwordHash; // [OOP: Encapsulation] Stores the hashed password privately
    private String passwordSalt; // [OOP: Encapsulation] Stores the cryptographic password salt privately

    public User(int userId, String username, String fullName, // [OOP: Polymorphism - Method Overloading] 5-argument constructor for User without credentials
                UserRole role, boolean active) { // Accepts role and active flag parameters
        this(userId, username, fullName, role, active, null, null); // Delegates to the 7-argument constructor with null credentials
    }

    public User(int userId, String username, String fullName, // [OOP: Polymorphism - Method Overloading] 7-argument constructor for User including credentials
                UserRole role, boolean active, // Accepts role and active status parameters
                String passwordHash, String passwordSalt) { // Accepts password hash and salt parameters
        this.userId = userId; // Assigns the user ID parameter to the instance field
        this.username = username; // Assigns the username parameter to the instance field
        this.fullName = fullName; // Assigns the full name parameter to the instance field
        this.role = role; // Assigns the UserRole parameter to the instance field
        this.active = active; // Assigns the active status parameter to the instance field
        this.passwordHash = passwordHash; // Assigns the password hash parameter to the instance field
        this.passwordSalt = passwordSalt; // Assigns the password salt parameter to the instance field
    }

    public int getUserId() { // [OOP: Encapsulation] Public getter exposing the user ID
        return userId; // Returns the private userId field
    }

    public String getUsername() { // [OOP: Encapsulation] Public getter exposing the username
        return username; // Returns the private username field
    }

    public String getFullName() { // [OOP: Encapsulation] Public getter exposing the full name
        return fullName; // Returns the private fullName field
    }

    public UserRole getRole() { // [OOP: Encapsulation] Public getter exposing the user's role
        return role; // Returns the private UserRole field
    }

    public boolean isActive() { // [OOP: Encapsulation] Public getter exposing the active status
        return active; // Returns the private active flag
    }

    public String getPasswordHash() { // [OOP: Encapsulation] Public getter exposing the password hash
        return passwordHash; // Returns the private passwordHash field
    }

    public String getPasswordSalt() { // [OOP: Encapsulation] Public getter exposing the password salt
        return passwordSalt; // Returns the private passwordSalt field
    }
}