package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.SaleDAO;
import com.mycompany.oop.core.finals.model.Sale;
import com.mycompany.oop.core.finals.model.SaleItem;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for recording sales transactions and querying sales history.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final fields (`saleDAO`, `authorizationService`, `session`)
 *     protect persistence and security dependencies.
 *   - Abstraction: Abstracts line-item validation, user attribution, and transactional
 *     sale creation behind `recordSale` and query methods.
 *   - Composition: Has-a relationship with `SaleDAO`, `AuthorizationService`,
 *     and `UserSession`.
 *   - Polymorphism (Interface/Supertype References): Uses `List<SaleItem>` and
 *     `List<Sale>` interfaces backed by `ArrayList`.
 */
public class SalesService {

    private final SaleDAO saleDAO; // [OOP: Encapsulation & Composition] Private DAO for sale persistence
    private final AuthorizationService authorizationService; // [OOP: Encapsulation & Composition] Private service for sales permission checks
    private final UserSession session; // [OOP: Encapsulation & Composition] Private session reference for current user ID

    public SalesService( // Constructs SalesService with security dependencies
            AuthorizationService authorizationService, // Authorization service for access control
            UserSession session) { // Active user session

        this.saleDAO = new SaleDAO(); // [OOP: Composition] Instantiates owned SaleDAO
        this.authorizationService = authorizationService; // Stores injected AuthorizationService
        this.session = session; // Stores injected UserSession
    }

    // Records a sale containing products, bundles, or both.
    public long recordSale(List<SaleItem> items) // [OOP: Abstraction & Polymorphism] Validates items and records a sale
            throws SQLException { // Propagates database errors

        authorizationService.requireSalesAccess(); // Verifies current user has sales permission

        if (items == null || items.isEmpty()) { // Ensures sale contains at least one item
            throw new IllegalArgumentException( // Throws validation error for empty sale
                "A sale must contain at least one item." // Descriptive error message
            );
        }

        List<SaleItem> validatedItems = new ArrayList<>(); // [OOP: Polymorphism] Stores validated items behind List interface

        for (SaleItem item : items) { // Validates each line item in the sale

            if (item == null) { // Guards against null item entries
                throw new IllegalArgumentException( // Throws validation error
                    "Sale contains an invalid item." // Descriptive error message
                );
            }

            boolean validProduct = // Checks if item references a product exclusively
                item.getProductId() > 0 // Positive product ID required
                && item.getBundleId() == 0; // Bundle ID must be zero

            boolean validBundle = // Checks if item references a bundle exclusively
                item.getBundleId() > 0 // Positive bundle ID required
                && item.getProductId() == 0; // Product ID must be zero

            if (!validProduct && !validBundle) { // Ensures item is XOR product or bundle
                throw new IllegalArgumentException( // Throws validation error for ambiguous/empty target
                    "A sale item must represent exactly one " // First part of error message
                    + "product or bundle." // Second part of error message
                );
            }

            if (item.getQuantity() <= 0) { // Validates positive quantity
                throw new IllegalArgumentException( // Throws validation error
                    "Item quantity must be greater than zero." // Descriptive error message
                );
            }

            validatedItems.add(item); // Adds validated item to list
        }

        int userId = session.getCurrentUser().getUserId(); // Retrieves ID of the staff member recording the sale

        Sale sale = new Sale(userId, validatedItems); // Constructs Sale aggregate with user ID and items

        return saleDAO.createSale(sale); // Persists sale via DAO and returns generated sale ID
    }

    // Retrieves a sale by its ID.
    public Sale getSaleById(long saleId) // Fetches a single sale record by ID
            throws SQLException { // Propagates database errors

        authorizationService.requireSalesAccess(); // Verifies sales viewing permission

        if (saleId <= 0) { // Validates positive sale ID
            throw new IllegalArgumentException( // Rejects non-positive ID
                "Invalid sale ID." // Descriptive error message
            );
        }

        return saleDAO.getSaleById(saleId); // Delegates lookup to SaleDAO
    }

    // Retrieves the complete sales history.
    public List<Sale> getAllSales() // [OOP: Polymorphism] Returns all sales records via List interface
            throws SQLException { // Propagates database errors

        authorizationService.requireSalesAccess(); // Verifies sales viewing permission

        return saleDAO.getAllSales(); // Delegates full history query to SaleDAO
    }
}
