package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.model.Sale;
import com.mycompany.oop.core.finals.model.SaleItem;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.service.SalesService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Purpose: Interactive console test that authenticates a chairperson, records a multi-item product sale, and retrieves the persisted Sale record for verification.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Abstraction: Delegates authentication, authorization, and transactional sale recording to AuthService, AuthorizationService, and SalesService.
 * - Encapsulation: Uses UserSession to encapsulate session state and reads User, Sale, and SaleItem properties via public getters.
 * - Polymorphism (Interface Reference): Declares the sale items collection as List<SaleItem> backed by an ArrayList.
 * - Composition / Object Collaboration: Orchestrates UserSession, AuthService, AuthorizationService, SalesService, Sale, SaleItem, and User objects.
 */
public class SalesTest { // Interactive console test class for recording and retrieving sales

    public static void main(String[] args) { // Program entry point for the sales management test

        Scanner scanner = new Scanner(System.in); // Creates a Scanner to read credentials from standard input

        UserSession session = new UserSession(); // [OOP: Encapsulation, Composition] Creates a UserSession to hold authenticated user state
        AuthService authService = new AuthService(session); // [OOP: Abstraction, Composition] Instantiates AuthService bound to the session
        AuthorizationService authorizationService = // [OOP: Abstraction, Composition] Instantiates AuthorizationService for role checks
                new AuthorizationService(session); // Injects UserSession into AuthorizationService

        SalesService salesService = // [OOP: Abstraction, Composition] Instantiates SalesService for recording and querying sales
                new SalesService(authorizationService, session); // Injects AuthorizationService and UserSession dependencies

        try { // Begins try block for login, sale recording, and verification
            System.out.println("=== SALES MANAGEMENT TEST ==="); // Prints test banner

            System.out.print("Chairperson username: "); // Prompts for chairperson username
            String username = scanner.nextLine(); // Reads username input

            System.out.print("Password: "); // Prompts for password
            String password = scanner.nextLine(); // Reads password input

            User user = authService.login(username, password); // [OOP: Abstraction] Authenticates user and starts session via AuthService

            System.out.println("\nLogin successful!"); // Confirms login succeeded
            System.out.println("Logged in as: " + user.getFullName()); // [OOP: Encapsulation] Prints full name via User getter
            System.out.println("Role: " + user.getRole()); // [OOP: Encapsulation] Prints role via User getter

            System.out.println("\n=== RECORDING TEST SALE ==="); // Prints sale recording section header

            List<SaleItem> items = new ArrayList<>(); // [OOP: Polymorphism] References an ArrayList through the List<SaleItem> interface

            // 2 Org Shirts (Product ID 1)
            items.add(new SaleItem(1, "", 0, 2, 0)); // Adds a SaleItem for 2 units of product ID 1

            // 3 Org Pens (Product ID 7)
            items.add(new SaleItem(7, "", 0, 3, 0)); // Adds a SaleItem for 3 units of product ID 7

            long saleId = salesService.recordSale(items); // [OOP: Abstraction] Records the sale atomically and returns the generated sale ID

            System.out.println("Sale recorded successfully!"); // Confirms sale was persisted
            System.out.println("Generated Sale ID: " + saleId); // Displays the generated sale ID

            System.out.println("\n=== RETRIEVING SALE ==="); // Prints sale retrieval section header

            Sale sale = salesService.getSaleById(saleId); // [OOP: Abstraction] Fetches the persisted Sale and its line items by ID

            if (sale != null) { // Verifies that the Sale record was retrieved
                System.out.println("Sale ID: " + sale.getSaleId()); // [OOP: Encapsulation] Prints sale ID via Sale getter
                System.out.println( // Prints total sale amount in pesos
                        "Total: ₱" + sale.getTotalCentavos() / 100.0 // [OOP: Encapsulation] Converts centavos to pesos via Sale getter
                );

                System.out.println("\nItems:"); // Prints line-items header

                for (SaleItem item : sale.getItems()) { // [OOP: Encapsulation] Iterates over SaleItem objects returned by Sale.getItems()
                    System.out.println( // Prints formatted details for each sold item
                            item.getProductName() // [OOP: Encapsulation] Gets product name
                            + " | Quantity: " + item.getQuantity() // [OOP: Encapsulation] Gets quantity sold
                            + " | Unit Price: ₱" // Label for unit price
                            + item.getUnitPriceCentavos() / 100.0 // [OOP: Encapsulation] Converts unit price from centavos to pesos
                            + " | Subtotal: ₱" // Label for line subtotal
                            + item.getSubtotalCentavos() / 100.0 // [OOP: Encapsulation] Converts subtotal from centavos to pesos
                    );
                }
            }

            authService.logout(); // [OOP: Abstraction] Logs out the current user and clears the session

            System.out.println("\n=== TEST COMPLETED ==="); // Prints test completion banner

        } catch (Exception e) { // Catches authentication, authorization, or database errors
            System.out.println("\nTEST FAILED!"); // Prints failure header
            System.out.println("Reason: " + e.getMessage()); // Prints exception message
            e.printStackTrace(); // Prints full stack trace
        } finally { // Ensures Scanner resource is always closed
            scanner.close(); // Closes the standard input Scanner
        }
    }
}
