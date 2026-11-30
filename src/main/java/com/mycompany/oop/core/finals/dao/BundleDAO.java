package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.Bundle;
import com.mycompany.oop.core.finals.model.BundleItem;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Purpose: Data Access Object (DAO) for managing Bundle entities and their associated BundleItem components in CSV files.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private constants and private helper methods (updateBundleStatus, buildBundle, validateProducts, validateBundle)
 *   restrict internal validation and CSV mapping logic.
 * - Abstraction: Exposes high-level bundle CRUD and status operations while hiding multi-file CSV persistence.
 * - Composition: BundleDAO has-a ProductDAO instance to resolve and validate component products.
 */
public class BundleDAO { // [OOP: Abstraction] Provides persistence operations for Bundle and BundleItem records

    private static final String BUNDLES_FILE = "bundles.csv"; // [OOP: Encapsulation] Private CSV filename for bundles
    private static final String[] BUNDLES_HEADERS = { // [OOP: Encapsulation] Private header definition for bundles.csv
        "bundle_id", "bundle_name", "price_centavos", "is_active" // Column headers for bundle records
    };

    private static final String ITEMS_FILE = "bundle_items.csv"; // [OOP: Encapsulation] Private CSV filename for bundle items
    private static final String[] ITEMS_HEADERS = { // [OOP: Encapsulation] Private header definition for bundle_items.csv
        "bundle_id", "product_id", "quantity" // Column headers for bundle component items
    };

    private final ProductDAO productDAO = new ProductDAO(); // [OOP: Composition] Holds a ProductDAO to validate and look up component products

    public void addBundle(Bundle bundle) throws SQLException { // [OOP: Abstraction] Validates and persists a new bundle with its items
        validateBundle(bundle); // Validates bundle fields and item constraints
        validateProducts(bundle.getItems()); // Verifies all referenced products exist and are active

        List<String[]> bundleRows = CsvStorage.readAllRows(BUNDLES_FILE, BUNDLES_HEADERS); // Reads existing bundle rows
        int bundleId = CsvStorage.nextIntId(bundleRows, 0); // Computes the next available bundle ID
        bundleRows.add(new String[]{ // Appends the new bundle header row
            String.valueOf(bundleId), // Stores generated bundle ID
            bundle.getBundleName().trim(), // Stores trimmed bundle name
            String.valueOf(bundle.getPriceCentavos()), // Stores bundle price in centavos
            "true" // Sets newly created bundle as active
        });
        CsvStorage.writeAllRows(BUNDLES_FILE, BUNDLES_HEADERS, bundleRows); // Writes updated bundle rows to CSV

        List<String[]> itemRows = CsvStorage.readAllRows(ITEMS_FILE, ITEMS_HEADERS); // Reads existing bundle item rows
        for (BundleItem item : bundle.getItems()) { // Iterates through each component item in the bundle
            itemRows.add(new String[]{ // Appends a component row linked to the new bundleId
                String.valueOf(bundleId), // Foreign key to bundle_id
                String.valueOf(item.getProductId()), // Component product_id
                String.valueOf(item.getQuantity()) // Component quantity per bundle
            });
        }
        CsvStorage.writeAllRows(ITEMS_FILE, ITEMS_HEADERS, itemRows); // Writes updated bundle items to CSV
    }

    public List<Bundle> getAllBundles() throws SQLException { // [OOP: Abstraction] Returns all active bundles sorted by name
        List<Bundle> bundles = new ArrayList<>(); // Initializes result list of active bundles
        for (String[] r : CsvStorage.readAllRows(BUNDLES_FILE, BUNDLES_HEADERS)) { // Iterates over all bundle rows
            if (Boolean.parseBoolean(r[3])) { // Includes only active bundles
                bundles.add(buildBundle(r)); // Maps CSV row and its items into a Bundle object
            }
        }
        bundles.sort(Comparator.comparing(Bundle::getBundleName, String.CASE_INSENSITIVE_ORDER)); // Sorts bundles alphabetically ignoring case
        return bundles; // Returns the sorted active bundles
    }

    public Bundle getBundleById(int bundleId) throws SQLException { // [OOP: Abstraction] Finds a single bundle by its ID
        for (String[] r : CsvStorage.readAllRows(BUNDLES_FILE, BUNDLES_HEADERS)) { // Iterates through bundle rows
            if (Integer.parseInt(r[0]) == bundleId) { // Checks for matching bundle_id
                return buildBundle(r); // Builds and returns the matching Bundle
            }
        }
        return null; // Returns null if no bundle matches bundleId
    }

    public void updateBundle(Bundle bundle) throws SQLException { // [OOP: Abstraction] Updates an existing bundle and replaces its items
        validateBundle(bundle); // Validates bundle structure and constraints
        validateProducts(bundle.getItems()); // Ensures all component products exist and are active

        List<String[]> bundleRows = CsvStorage.readAllRows(BUNDLES_FILE, BUNDLES_HEADERS); // Reads all bundle rows
        boolean found = false; // Tracks whether the bundle ID exists
        for (String[] r : bundleRows) { // Searches for the bundle row to update
            if (Integer.parseInt(r[0]) == bundle.getBundleId()) { // Matches by bundle_id
                r[1] = bundle.getBundleName().trim(); // Updates bundle name
                r[2] = String.valueOf(bundle.getPriceCentavos()); // Updates bundle price
                found = true; // Marks bundle as found
                break; // Stops searching
            }
        }
        if (!found) { // Checks if the bundle was not found
            throw new SQLException("Bundle not found."); // Throws error when bundle ID is missing
        }
        CsvStorage.writeAllRows(BUNDLES_FILE, BUNDLES_HEADERS, bundleRows); // Persists updated bundle header rows

        List<String[]> itemRows = CsvStorage.readAllRows(ITEMS_FILE, ITEMS_HEADERS); // Reads all bundle item rows
        itemRows.removeIf(r -> Integer.parseInt(r[0]) == bundle.getBundleId()); // Removes old items belonging to this bundle
        for (BundleItem item : bundle.getItems()) { // Adds the updated set of bundle items
            itemRows.add(new String[]{ // Appends new item row
                String.valueOf(bundle.getBundleId()), // Links to bundle_id
                String.valueOf(item.getProductId()), // Stores product_id
                String.valueOf(item.getQuantity()) // Stores quantity
            });
        }
        CsvStorage.writeAllRows(ITEMS_FILE, ITEMS_HEADERS, itemRows); // Persists updated bundle items to CSV
    }

    public void deactivateBundle(int bundleId) throws SQLException { // [OOP: Abstraction] Soft-deletes a bundle by setting it inactive
        updateBundleStatus(bundleId, false); // Delegates to private helper with active = false
    }

    public void reactivateBundle(int bundleId) throws SQLException { // [OOP: Abstraction] Reactivates a previously deactivated bundle
        updateBundleStatus(bundleId, true); // Delegates to private helper with active = true
    }

    private void updateBundleStatus(int bundleId, boolean active) throws SQLException { // [OOP: Encapsulation] Private helper to toggle bundle active status
        List<String[]> rows = CsvStorage.readAllRows(BUNDLES_FILE, BUNDLES_HEADERS); // Reads all bundle rows
        boolean found = false; // Tracks whether the target bundle was found
        for (String[] r : rows) { // Scans bundle rows
            if (Integer.parseInt(r[0]) == bundleId) { // Matches bundle_id
                r[3] = String.valueOf(active); // Updates is_active column
                found = true; // Marks bundle as found
                break; // Exits loop
            }
        }
        if (!found) { // Handles missing bundle ID
            throw new SQLException("Bundle not found."); // Throws SQLException if not found
        }
        CsvStorage.writeAllRows(BUNDLES_FILE, BUNDLES_HEADERS, rows); // Saves updated bundle statuses
    }

    public boolean bundleNameExists(String bundleName) throws SQLException { // [OOP: Abstraction] Checks if a bundle name already exists
        String target = bundleName.trim().toLowerCase(); // Normalizes target name for case-insensitive comparison
        for (String[] r : CsvStorage.readAllRows(BUNDLES_FILE, BUNDLES_HEADERS)) { // Iterates over all bundle rows
            if (r[1].trim().toLowerCase().equals(target)) { // Compares normalized bundle names
                return true; // Returns true on first match
            }
        }
        return false; // Returns false if no duplicate name is found
    }

    private Bundle buildBundle(String[] r) throws SQLException { // [OOP: Encapsulation] Private mapper constructing a Bundle with its items
        int bundleId = Integer.parseInt(r[0]); // Parses bundle_id from row
        List<BundleItem> items = new ArrayList<>(); // Holds component items for this bundle
        for (String[] ir : CsvStorage.readAllRows(ITEMS_FILE, ITEMS_HEADERS)) { // Reads all bundle item rows
            if (Integer.parseInt(ir[0]) == bundleId) { // Filters items belonging to this bundle
                int productId = Integer.parseInt(ir[1]); // Parses component product_id
                Product p = productDAO.getProductById(productId); // Fetches product details via composed ProductDAO
                String name = p != null ? p.getProductName() : ("Product #" + productId); // Resolves display name or fallback
                items.add(new BundleItem(0, bundleId, productId, name, Integer.parseInt(ir[2]))); // Adds mapped BundleItem
            }
        }
        items.sort(Comparator.comparingInt(BundleItem::getProductId)); // Sorts bundle items by product_id
        return new Bundle( // Constructs and returns the complete Bundle object
            bundleId, // Bundle ID
            r[1], // Bundle name
            Long.parseLong(r[2]), // Price in centavos
            Boolean.parseBoolean(r[3]), // Active flag
            items // Sorted list of component items
        );
    }

    private void validateProducts(List<BundleItem> items) throws SQLException { // [OOP: Encapsulation] Private helper validating component products
        for (BundleItem item : items) { // Iterates over each bundle item
            Product p = productDAO.getProductById(item.getProductId()); // Looks up product via ProductDAO
            if (p == null) { // Checks if product exists
                throw new SQLException("Product not found: " + item.getProductId()); // Throws error for missing product
            }
            if (!p.isActive()) { // Checks if product is active
                throw new SQLException("Cannot add inactive product: " + p.getProductName()); // Rejects inactive products
            }
        }
    }

    private void validateBundle(Bundle bundle) { // [OOP: Encapsulation] Private helper validating bundle invariants
        if (bundle == null) { // Ensures bundle reference is non-null
            throw new IllegalArgumentException("Bundle cannot be null."); // Rejects null bundle
        }
        if (bundle.getBundleName() == null || bundle.getBundleName().trim().isEmpty()) { // Ensures bundle name is non-blank
            throw new IllegalArgumentException("Bundle name cannot be empty."); // Rejects empty name
        }
        if (bundle.getPriceCentavos() < 0) { // Ensures price is non-negative
            throw new IllegalArgumentException("Bundle price cannot be negative."); // Rejects negative price
        }
        if (bundle.getItems() == null || bundle.getItems().isEmpty()) { // Ensures bundle has at least one item
            throw new IllegalArgumentException("A bundle must contain at least one product."); // Rejects empty item list
        }
        Set<Integer> productIds = new HashSet<>(); // Tracks seen product IDs to prevent duplicates
        for (BundleItem item : bundle.getItems()) { // Validates each component item
            if (item == null || item.getProductId() <= 0) { // Checks for valid item and positive product ID
                throw new IllegalArgumentException("Invalid product in bundle."); // Rejects invalid product reference
            }
            if (item.getQuantity() <= 0) { // Checks for positive component quantity
                throw new IllegalArgumentException("Component quantity must be greater than zero."); // Rejects non-positive quantity
            }
            if (!productIds.add(item.getProductId())) { // Checks for duplicate product ID in the same bundle
                throw new IllegalArgumentException("A product cannot appear twice in the same bundle."); // Rejects duplicate products
            }
        }
    }
}
