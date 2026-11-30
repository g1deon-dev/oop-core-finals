package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.dao.ProductDAO;
import com.mycompany.oop.core.finals.model.Bundle;
import com.mycompany.oop.core.finals.model.BundleItem;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.service.BundleService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Purpose: Interactive console test that authenticates a user, creates a product Bundle via BundleService, retrieves it to verify its components, and confirms product stock remains unchanged on bundle creation.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Hides authentication, authorization, bundle persistence, and product queries behind AuthService, BundleService, and ProductDAO.
 * - Encapsulation: Uses UserSession for session state and accesses User, Product, Bundle, and BundleItem data via public getters.
 * - Polymorphism (Interface Reference): Uses List<BundleItem>, List<Product>, and List<Bundle> interfaces for collections.
 * - Composition / Object Collaboration: Composes Bundle with a list of BundleItem objects and coordinates service/DAO instances.
 */
public class BundleTest { // Interactive console test class for bundle creation and retrieval

    public static void main(String[] args) { // Program entry point for bundle management test

        Scanner scanner = new Scanner(System.in); // Creates Scanner to read login credentials from console

        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates UserSession to manage active user state
        AuthService authService = new AuthService(session); // [OOP: Abstraction, Composition] Instantiates AuthService with session

        AuthorizationService authorizationService = // [OOP: Abstraction, Composition] Instantiates AuthorizationService for permission checks
                new AuthorizationService(session); // Injects UserSession dependency

        BundleService bundleService = // [OOP: Abstraction, Composition] Instantiates BundleService for bundle operations
                new BundleService(authorizationService); // Injects AuthorizationService dependency

        ProductDAO productDAO = new ProductDAO(); // [OOP: Abstraction, Composition] Instantiates ProductDAO for direct stock inspection

        try { // Begins try block for test execution
            System.out.println("=== BUNDLE MANAGEMENT TEST ==="); // Prints test banner

            System.out.print("Username: "); // Prompts for username
            String username = scanner.nextLine(); // Reads username from console

            System.out.print("Password: "); // Prompts for password
            String password = scanner.nextLine(); // Reads password from console

            User user = authService.login(username, password); // [OOP: Abstraction] Authenticates user and starts session

            System.out.println("\nLogin successful!"); // Confirms successful login
            System.out.println("Logged in as: " + user.getFullName()); // [OOP: Encapsulation] Prints user's full name via getter
            System.out.println("Role: " + user.getRole()); // [OOP: Encapsulation] Prints user's role via getter

            System.out.println("\n=== CHECKING INVENTORY BEFORE ==="); // Prints pre-test inventory header

            List<Product> productsBefore = productDAO.getAllProducts(); // [OOP: Polymorphism] Stores all products in a List interface reference

            for (Product product : productsBefore) { // Iterates through products to display target items
                if (product.getProductId() == 1 // [OOP: Encapsulation] Checks if product ID is 1 (Org Shirt)
                        || product.getProductId() == 7) { // [OOP: Encapsulation] Or checks if product ID is 7 (Org Pen - Blue)

                    System.out.println( // Prints product name and current stock
                        product.getProductName() // [OOP: Encapsulation] Gets product name
                        + " | Stock: " + product.getQuantity() // [OOP: Encapsulation] Gets stock quantity
                    );
                }
            }

            System.out.println("\n=== CREATING TEST BUNDLE ==="); // Prints bundle creation section header

            List<BundleItem> items = new ArrayList<>(); // [OOP: Polymorphism] Creates an ArrayList referenced as List<BundleItem>

            items.add(new BundleItem(1, "Org Shirt", 2)); // [OOP: Composition] Adds 2 Org Shirts to the bundle component list
            items.add(new BundleItem(7, "Org Pen - Blue", 3)); // [OOP: Composition] Adds 3 Org Pens to the bundle component list

            Bundle bundle = new Bundle( // [OOP: Composition] Constructs a Bundle composed of its name, price, and BundleItem list
                "Test Organization Package", // Bundle display name
                55000, // Bundle price in centavos (₱550.00)
                items // Component list
            );

            bundleService.createBundle(bundle); // [OOP: Abstraction] Persists the new bundle via BundleService

            System.out.println("Bundle created successfully!"); // Confirms bundle creation

            System.out.println("\n=== RETRIEVING CREATED BUNDLE ==="); // Prints bundle retrieval header

            // Find the bundle using its unique name.
            List<Bundle> bundles = bundleService.getAllBundles(); // [OOP: Polymorphism] Fetches all bundles into a List<Bundle> reference

            Bundle retrievedBundle = null; // Initializes variable to hold the matching Bundle

            for (Bundle currentBundle : bundles) { // Searches returned bundles for the newly created bundle
                if (currentBundle.getBundleName().equals( // [OOP: Encapsulation] Compares bundle name via getter
                        "Test Organization Package")) { // Expected bundle name

                    retrievedBundle = currentBundle; // Stores matching bundle reference
                    break; // Exits loop once found
                }
            }

            if (retrievedBundle == null) { // Verifies the created bundle was found
                throw new Exception("Created bundle could not be retrieved."); // Throws if bundle lookup failed
            }

            System.out.println( // Prints retrieved bundle ID
                "Bundle ID: " + retrievedBundle.getBundleId() // [OOP: Encapsulation] Gets bundle ID
            );

            System.out.println( // Prints retrieved bundle name
                "Bundle Name: " + retrievedBundle.getBundleName() // [OOP: Encapsulation] Gets bundle name
            );

            System.out.println( // Prints retrieved bundle price in pesos
                "Bundle Price: ₱" // Peso currency prefix
                + retrievedBundle.getPriceCentavos() / 100.0 // [OOP: Encapsulation] Converts centavos to pesos
            );

            System.out.println("\nComponents:"); // Prints component list header

            for (BundleItem item : retrievedBundle.getItems()) { // [OOP: Encapsulation, Composition] Iterates through Bundle's component items
                System.out.println( // Prints each component's details
                    item.getProductName() // [OOP: Encapsulation] Gets component product name
                    + " | Product ID: " + item.getProductId() // [OOP: Encapsulation] Gets component product ID
                    + " | Quantity: " + item.getQuantity() // [OOP: Encapsulation] Gets component quantity per bundle
                );
            }

            System.out.println("\n=== CHECKING INVENTORY AFTER ==="); // Prints post-test inventory header

            List<Product> productsAfter = productDAO.getAllProducts(); // [OOP: Polymorphism] Re-fetches all products into a List<Product>

            for (Product product : productsAfter) { // Iterates through products to confirm stock did not change
                if (product.getProductId() == 1 // [OOP: Encapsulation] Checks product ID 1
                        || product.getProductId() == 7) { // [OOP: Encapsulation] Checks product ID 7

                    System.out.println( // Prints product name and unchanged stock
                        product.getProductName() // [OOP: Encapsulation] Gets product name
                        + " | Stock: " + product.getQuantity() // [OOP: Encapsulation] Gets stock quantity
                    );
                }
            }

            authService.logout(); // [OOP: Abstraction] Logs out and clears the session

            System.out.println("\n=== TEST COMPLETED ==="); // Prints completion banner

        } catch (Exception e) { // Catches any exception during bundle test
            System.out.println("\nTEST FAILED!"); // Prints failure header
            System.out.println("Reason: " + e.getMessage()); // Prints failure message
            e.printStackTrace(); // Prints stack trace

        } finally { // Ensures Scanner is closed
            scanner.close(); // Closes the Scanner resource
        }
    }
}
