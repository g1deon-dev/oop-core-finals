package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.ProductSortField;
import com.mycompany.oop.core.finals.model.SortDirection;
import com.mycompany.oop.core.finals.model.StockStatus;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Purpose: Data Access Object (DAO) for managing Product persistence, stock adjustments, filtering, and sorting in CSV storage.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private constants (FILE, HEADERS) and private helper methods (setProductActive, matchesStatus,
 *   buildComparator, mapRow) hide internal CSV structure and mapping details.
 * - Abstraction: Exposes clean inventory CRUD, search, and stock adjustment methods while abstracting away CSV I/O.
 */
public class ProductDAO { // [OOP: Abstraction] Provides persistence and query operations for Product entities

    private static final String FILE = "products.csv"; // [OOP: Encapsulation] Private constant for products CSV filename
    private static final String[] HEADERS = { // [OOP: Encapsulation] Private constant defining CSV column headers
        "product_id", "product_name", "price_centavos", "quantity", "low_stock_threshold", "is_active" // Product table columns
    };

    public void addProduct(Product product) throws SQLException { // [OOP: Abstraction] Adds a new product without returning its ID
        addProductAndReturnId(product); // Delegates to addProductAndReturnId
    }

    public int addProductAndReturnId(Product product) throws SQLException { // [OOP: Abstraction] Persists a new product and returns its generated ID
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all existing product rows
        int id = CsvStorage.nextIntId(rows, 0); // Generates next sequential product ID
        rows.add(new String[]{ // Appends new product row
            String.valueOf(id), // Stores generated product_id
            product.getProductName(), // Stores product name
            String.valueOf(product.getPriceCentavos()), // Stores price in centavos
            String.valueOf(product.getQuantity()), // Stores initial stock quantity
            String.valueOf(product.getLowStockThreshold()), // Stores low stock threshold
            "true" // Marks new product as active
        });
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated product list to CSV
        return id; // Returns generated product ID
    }

    public void adjustStock(Connection conn, int productId, int delta) throws SQLException { // [OOP: Abstraction] Atomically adjusts stock for an active product
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Loads all product rows
        boolean updated = false; // Tracks whether stock was successfully updated
        for (String[] r : rows) { // Searches for matching active product
            if (Integer.parseInt(r[0]) == productId && Boolean.parseBoolean(r[5])) { // Checks product_id and is_active
                int current = Integer.parseInt(r[3]); // Parses current stock quantity
                if (current + delta < 0) { // Prevents negative stock balance
                    throw new SQLException("Product not found, inactive, or insufficient stock for deduction."); // Throws on insufficient stock
                }
                r[3] = String.valueOf(current + delta); // Updates quantity column
                updated = true; // Marks update complete
                break; // Exits loop
            }
        }
        if (!updated) { // Checks if product was missing or inactive
            throw new SQLException("Product not found, inactive, or insufficient stock for deduction."); // Throws error if not updated
        }
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Saves updated stock quantities to CSV
    }

    public List<Product> getAllProducts() throws SQLException { // [OOP: Abstraction] Retrieves all active products sorted by ID
        List<Product> products = new ArrayList<>(); // Initializes list for active products
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Reads and iterates over CSV rows
            Product p = mapRow(r); // Maps raw CSV row to Product model
            if (p.isActive()) { // Filters out inactive products
                products.add(p); // Adds active product to list
            }
        }
        products.sort(Comparator.comparingInt(Product::getProductId)); // Sorts active products by productId ascending
        return products; // Returns sorted active products
    }

    public List<Product> searchProducts(String keyword) throws SQLException { // [OOP: Abstraction] Searches active products by name keyword
        String lower = keyword.toLowerCase(); // Normalizes search keyword to lowercase
        List<Product> products = new ArrayList<>(); // Holds matching products
        for (Product p : getAllProducts()) { // Iterates over active products
            if (p.getProductName().toLowerCase().contains(lower)) { // Checks case-insensitive substring match
                products.add(p); // Adds matching product
            }
        }
        products.sort(Comparator.comparing(Product::getProductName, String.CASE_INSENSITIVE_ORDER)); // Sorts matches alphabetically
        return products; // Returns matching products
    }

    public Product getProductById(int productId) throws SQLException { // [OOP: Abstraction] Retrieves a product (active or inactive) by ID
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Scans all product rows
            if (Integer.parseInt(r[0]) == productId) { // Matches product_id
                return mapRow(r); // Maps and returns matching Product
            }
        }
        return null; // Returns null if product ID does not exist
    }

    public void restockProduct(int productId, int quantityToAdd) throws SQLException { // [OOP: Abstraction] Adds stock to an active product
        adjustStock(null, productId, quantityToAdd); // Delegates to adjustStock with positive delta
    }

    public void updateProduct(Product product) throws SQLException { // [OOP: Abstraction] Updates name, price, and threshold of an active product
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all product rows
        boolean found = false; // Tracks whether active product was found
        for (String[] r : rows) { // Searches for matching active product
            if (Integer.parseInt(r[0]) == product.getProductId() && Boolean.parseBoolean(r[5])) { // Matches ID and active status
                r[1] = product.getProductName(); // Updates product name
                r[2] = String.valueOf(product.getPriceCentavos()); // Updates price in centavos
                r[4] = String.valueOf(product.getLowStockThreshold()); // Updates low stock threshold
                found = true; // Marks product as updated
                break; // Exits loop
            }
        }
        if (!found) { // Checks if product was not found or inactive
            throw new SQLException("Product not found or inactive."); // Throws error on failure
        }
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Saves updated product rows to CSV
    }

    public void deactivateProduct(int productId) throws SQLException { // [OOP: Abstraction] Soft-deletes a product by marking it inactive
        setProductActive(productId, false); // Delegates to private helper with active = false
    }

    public List<Product> getInactiveProducts() throws SQLException { // [OOP: Abstraction] Retrieves all inactive products sorted by ID
        List<Product> products = new ArrayList<>(); // Holds inactive products
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Iterates over all CSV rows
            Product p = mapRow(r); // Maps row to Product
            if (!p.isActive()) { // Filters for inactive products only
                products.add(p); // Adds inactive product
            }
        }
        products.sort(Comparator.comparingInt(Product::getProductId)); // Sorts by productId ascending
        return products; // Returns inactive products
    }

    public void reactivateProduct(int productId) throws SQLException { // [OOP: Abstraction] Restores an inactive product to active status
        setProductActive(productId, true); // Delegates to private helper with active = true
    }

    public boolean productNameExists(String productName) throws SQLException { // [OOP: Abstraction] Checks if a product name already exists
        String target = productName.trim().toLowerCase(); // Normalizes target name
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Scans all product rows
            if (r[1].trim().toLowerCase().equals(target)) { // Compares normalized names
                return true; // Returns true if duplicate exists
            }
        }
        return false; // Returns false if name is unique
    }

    public boolean productNameExistsForOtherProduct(String productName, int productId) throws SQLException { // [OOP: Abstraction] Checks name uniqueness excluding a specific product ID
        String target = productName.trim().toLowerCase(); // Normalizes target name
        for (String[] r : CsvStorage.readAllRows(FILE, HEADERS)) { // Scans all product rows
            if (Integer.parseInt(r[0]) != productId && r[1].trim().toLowerCase().equals(target)) { // Checks different ID and matching name
                return true; // Returns true if another product uses this name
            }
        }
        return false; // Returns false if no conflict exists
    }

    public List<Product> getSortedProducts(ProductSortField sortField, SortDirection sortDirection) throws SQLException { // [OOP: Abstraction] Returns active products sorted by given criteria
        List<Product> products = getAllProducts(); // Fetches all active products
        products.sort(buildComparator(sortField, sortDirection)); // Sorts using constructed comparator
        return products; // Returns sorted list
    }

    public List<Product> getProductsByStockStatusSorted( // [OOP: Abstraction] Filters active products by StockStatus and sorts them
            StockStatus status, ProductSortField sortField, SortDirection sortDirection) throws SQLException { // Filter and sort parameters
        List<Product> filtered = new ArrayList<>(); // Holds filtered products
        for (Product p : getAllProducts()) { // Iterates over active products
            if (matchesStatus(p, status)) { // Checks if product matches requested stock status
                filtered.add(p); // Adds matching product
            }
        }
        filtered.sort(buildComparator(sortField, sortDirection)); // Sorts filtered products
        return filtered; // Returns filtered and sorted list
    }

    public List<Product> searchFilterAndSortProducts( // [OOP: Abstraction] Combines keyword search, stock status filter, and sorting
            String keyword, StockStatus status, ProductSortField sortField, SortDirection sortDirection) throws SQLException { // Search, filter, and sort parameters
        String lower = keyword.toLowerCase(); // Normalizes search keyword
        List<Product> filtered = new ArrayList<>(); // Holds matching products
        for (Product p : getAllProducts()) { // Iterates over active products
            if (p.getProductName().toLowerCase().contains(lower) && matchesStatus(p, status)) { // Applies both name and stock status filters
                filtered.add(p); // Adds matching product
            }
        }
        filtered.sort(buildComparator(sortField, sortDirection)); // Sorts matching products
        return filtered; // Returns final filtered and sorted list
    }

    private void setProductActive(int productId, boolean active) throws SQLException { // [OOP: Encapsulation] Private helper to toggle product active flag
        List<String[]> rows = CsvStorage.readAllRows(FILE, HEADERS); // Reads all product rows
        boolean found = false; // Tracks whether product ID was found
        for (String[] r : rows) { // Searches for matching product ID
            if (Integer.parseInt(r[0]) == productId) { // Matches product_id
                r[5] = String.valueOf(active); // Updates is_active column
                found = true; // Marks as found
                break; // Exits loop
            }
        }
        if (!found) { // Handles missing product ID
            throw new SQLException("Product not found."); // Throws SQLException if not found
        }
        CsvStorage.writeAllRows(FILE, HEADERS, rows); // Writes updated rows to CSV
    }

    private boolean matchesStatus(Product p, StockStatus status) { // [OOP: Encapsulation] Private helper evaluating a product's StockStatus
        int q = p.getQuantity(); // Current product quantity
        int t = p.getLowStockThreshold(); // Low stock threshold
        return switch (status) { // Evaluates stock condition based on StockStatus enum
            case IN_STOCK -> q > t; // Above low stock threshold
            case LOW_STOCK -> q > 0 && q <= t; // Positive but at or below threshold
            case OUT_OF_STOCK -> q == 0; // Zero quantity remaining
        };
    }

    private Comparator<Product> buildComparator(ProductSortField sortField, SortDirection sortDirection) { // [OOP: Encapsulation] Private helper building a Product Comparator
        Comparator<Product> cmp = switch (sortField) { // Selects base comparator by sort field
            case ID -> Comparator.comparingInt(Product::getProductId); // Sort by product ID
            case NAME -> Comparator.comparing(Product::getProductName, String.CASE_INSENSITIVE_ORDER); // Sort by name ignoring case
            case PRICE -> Comparator.comparingInt(Product::getPriceCentavos); // Sort by price
            case QUANTITY -> Comparator.comparingInt(Product::getQuantity); // Sort by quantity
        };
        return sortDirection == SortDirection.DESCENDING ? cmp.reversed() : cmp; // Reverses comparator if descending order requested
    }

    private Product mapRow(String[] r) { // [OOP: Encapsulation] Private helper mapping a CSV row array to a Product object
        return new Product( // Constructs Product model from parsed CSV columns
            Integer.parseInt(r[0]), // Parses product_id
            r[1], // Extracts product_name
            Integer.parseInt(r[2]), // Parses price_centavos
            Integer.parseInt(r[3]), // Parses quantity
            Integer.parseInt(r[4]), // Parses low_stock_threshold
            Boolean.parseBoolean(r[5]) // Parses is_active flag
        );
    }
}
