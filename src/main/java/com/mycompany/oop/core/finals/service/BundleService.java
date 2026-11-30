package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.BundleDAO;
import com.mycompany.oop.core.finals.model.Bundle;
import com.mycompany.oop.core.finals.model.BundleItem;
import com.mycompany.oop.core.finals.security.AuthorizationService;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service layer managing product bundles, component validation, and lifecycle operations.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final `bundleDAO` and `authorizationService` fields,
 *     plus private helper `validateBundle(Bundle)` protect internal state and rules.
 *   - Abstraction: Hides bundle validation rules (non-empty items, unique component
 *     products), authorization checks, and DAO calls behind a clean service API.
 *   - Composition: Has-a relationship with `BundleDAO` and `AuthorizationService`.
 *   - Polymorphism (Interface/Supertype References): Uses `List` and `Set` interfaces
 *     (backed by `HashSet`) for bundle collections and duplicate-product checks.
 */
public class BundleService {

    private final BundleDAO bundleDAO; // [OOP: Encapsulation & Composition] Private DAO for bundle persistence
    private final AuthorizationService authorizationService; // [OOP: Encapsulation & Composition] Private service for access-control checks

    public BundleService(AuthorizationService authorizationService) { // Constructs BundleService with injected AuthorizationService
        this.bundleDAO = new BundleDAO(); // [OOP: Composition] Instantiates owned BundleDAO
        this.authorizationService = authorizationService; // Stores injected AuthorizationService
    }

    public void createBundle(Bundle bundle) throws SQLException { // [OOP: Abstraction] Validates and creates a new product bundle

        authorizationService.requireProductManagementAccess(); // Restricts bundle creation to management roles

        validateBundle(bundle); // Enforces bundle and component validation rules

        if (bundleDAO.bundleNameExists(bundle.getBundleName())) { // Checks for duplicate bundle name
            throw new IllegalArgumentException( // Rejects duplicate bundle name
                "A bundle with this name already exists." // Descriptive error message
            );
        }

        bundleDAO.addBundle(bundle); // Persists new bundle via BundleDAO
    }

    public List<Bundle> getAllBundles() throws SQLException { // [OOP: Polymorphism] Returns all bundles via List interface

        authorizationService.requireLogin(); // Requires authenticated user session

        return bundleDAO.getAllBundles(); // Delegates query to BundleDAO
    }

    public Bundle getBundleById(int bundleId) throws SQLException { // Fetches a single bundle by ID

        authorizationService.requireLogin(); // Requires authenticated user session

        if (bundleId <= 0) { // Validates positive bundle ID
            throw new IllegalArgumentException("Invalid bundle ID."); // Rejects non-positive ID
        }

        return bundleDAO.getBundleById(bundleId); // Delegates lookup to BundleDAO
    }

    public void updateBundle(Bundle bundle) throws SQLException { // Validates and updates an existing bundle

        authorizationService.requireProductManagementAccess(); // Restricts bundle updates to management roles

        validateBundle(bundle); // Enforces bundle and component validation rules

        if (bundle.getBundleId() <= 0) { // Validates positive bundle ID
            throw new IllegalArgumentException("Invalid bundle ID."); // Rejects non-positive ID
        }

        Bundle existing = bundleDAO.getBundleById( // Fetches existing bundle for existence and name checks
            bundle.getBundleId() // Target bundle ID
        );

        if (existing == null) { // Ensures bundle exists before updating
            throw new IllegalArgumentException("Bundle not found."); // Rejects non-existent bundle
        }

        if (!existing.getBundleName().equalsIgnoreCase( // Checks if bundle name was changed
                bundle.getBundleName().trim()) // Compares against trimmed new name
                && bundleDAO.bundleNameExists(bundle.getBundleName())) { // Verifies new name is not taken

            throw new IllegalArgumentException( // Rejects conflicting bundle name
                "A bundle with this name already exists." // Descriptive error message
            );
        }

        bundleDAO.updateBundle(bundle); // Persists updated bundle via BundleDAO
    }

    public void deactivateBundle(int bundleId) throws SQLException { // Soft-deletes a bundle by marking it inactive

        authorizationService.requireProductManagementAccess(); // Restricts deactivation to management roles

        if (bundleId <= 0) { // Validates positive bundle ID
            throw new IllegalArgumentException("Invalid bundle ID."); // Rejects non-positive ID
        }

        bundleDAO.deactivateBundle(bundleId); // Delegates deactivation to BundleDAO
    }

    public void reactivateBundle(int bundleId) throws SQLException { // Restores a deactivated bundle to active status

        authorizationService.requireProductManagementAccess(); // Restricts reactivation to management roles

        if (bundleId <= 0) { // Validates positive bundle ID
            throw new IllegalArgumentException("Invalid bundle ID."); // Rejects non-positive ID
        }

        bundleDAO.reactivateBundle(bundleId); // Delegates reactivation to BundleDAO
    }

    private void validateBundle(Bundle bundle) { // [OOP: Encapsulation] Private helper validating bundle invariants

        if (bundle == null) { // Guards against null bundle argument
            throw new IllegalArgumentException("Bundle cannot be null."); // Rejects null bundle
        }

        if (bundle.getBundleName() == null // Checks for null bundle name
                || bundle.getBundleName().trim().isEmpty()) { // Checks for blank bundle name
            throw new IllegalArgumentException( // Rejects empty bundle name
                "Bundle name cannot be empty." // Descriptive error message
            );
        }

        if (bundle.getPriceCentavos() < 0) { // Validates non-negative bundle price
            throw new IllegalArgumentException( // Rejects negative price
                "Bundle price cannot be negative." // Descriptive error message
            );
        }

        List<BundleItem> items = bundle.getItems(); // [OOP: Polymorphism] Retrieves component items via List interface

        if (items.isEmpty()) { // Ensures bundle contains at least one product
            throw new IllegalArgumentException( // Rejects empty bundle
                "A bundle must contain at least one product." // Descriptive error message
            );
        }

        Set<Integer> productIds = new HashSet<>(); // [OOP: Polymorphism] Tracks seen product IDs behind Set interface

        for (BundleItem item : items) { // Validates each component item in the bundle

            if (item == null || item.getProductId() <= 0) { // Ensures item and product ID are valid
                throw new IllegalArgumentException( // Rejects invalid component item
                    "Invalid product in bundle." // Descriptive error message
                );
            }

            if (item.getQuantity() <= 0) { // Validates positive component quantity
                throw new IllegalArgumentException( // Rejects non-positive quantity
                    "Component quantity must be greater than zero." // Descriptive error message
                );
            }

            if (!productIds.add(item.getProductId())) { // Detects duplicate product entries in the same bundle
                throw new IllegalArgumentException( // Rejects duplicate product in bundle
                    "A product cannot appear twice in the same bundle." // Descriptive error message
                );
            }
        }
    }
}
