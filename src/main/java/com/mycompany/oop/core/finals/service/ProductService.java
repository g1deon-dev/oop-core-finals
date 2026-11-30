/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.model.StockStatus;
import com.mycompany.oop.core.finals.model.ProductSortField;
import com.mycompany.oop.core.finals.model.SortDirection;
import com.mycompany.oop.core.finals.dao.ProductDAO;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.StockStatus;
import com.mycompany.oop.core.finals.security.AuthorizationService;

import java.util.ArrayList;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer for product catalog management, stock filtering, and sorting.
 *
 * @author g1deon-dev
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final `productDAO` and `authorizationService` fields
 *     protect persistence and access-control dependencies.
 *   - Abstraction: Hides validation, sanitization, authorization checks, and
 *     DAO queries behind a clean product-management API.
 *   - Composition: Has-a relationship with `ProductDAO` and `AuthorizationService`.
 *   - Polymorphism (Interface/Supertype References): Uses `List<Product>` interface
 *     backed by `ArrayList` across query and filter methods.
 */
public class ProductService {
    private final ProductDAO productDAO = new ProductDAO(); // [OOP: Encapsulation & Composition] Private DAO for product persistence
    private final AuthorizationService authorizationService; // [OOP: Encapsulation & Composition] Private service for role-based access checks

    public void addProduct(Product product) throws SQLException { // [OOP: Abstraction] Validates and adds a new product
        authorizationService.requireProductManagementAccess(); // Enforces product management permission
        
        if (product == null) { // Guards against null product argument
            throw new IllegalArgumentException("Product cannot be null."); // Rejects null product
        }

        if (product.getProductName() == null || // Checks for null product name
            product.getProductName().isBlank()) { // Checks for blank product name
            throw new IllegalArgumentException("Product name is required."); // Rejects missing product name
        }

        if (product.getPriceCentavos() < 0) { // Validates non-negative price
            throw new IllegalArgumentException("Price cannot be negative."); // Rejects negative price
        }

        if (product.getQuantity() < 0) { // Validates non-negative initial stock
            throw new IllegalArgumentException("Quantity cannot be negative."); // Rejects negative quantity
        }

        if (product.getLowStockThreshold() < 0) { // Validates non-negative low-stock threshold
            throw new IllegalArgumentException("Low-stock threshold cannot be negative."); // Rejects negative threshold
        }

        String name = product.getProductName().trim(); // Trims whitespace from product name

        if (productDAO.productNameExists(name)) { // Checks uniqueness of product name
            throw new IllegalArgumentException("A product with this name already exists."); // Rejects duplicate product name
        }

        Product cleanedProduct = new Product( // Constructs sanitized active Product model
            0, // Placeholder ID before DB insert
            name, // Trimmed product name
            product.getPriceCentavos(), // Validated price in centavos
            product.getQuantity(), // Validated initial quantity
            product.getLowStockThreshold(), // Validated low-stock threshold
            true // Marks new product as active
        );

        productDAO.addProduct(cleanedProduct); // Persists sanitized product via ProductDAO
    }

    public List<Product> getAllProducts() throws SQLException { // [OOP: Polymorphism] Returns all active products via List interface
        authorizationService.requireProductViewAccess(); // Enforces product view permission
        return productDAO.getAllProducts(); // Delegates query to ProductDAO
    }

    public Product getProductById(int productId) throws SQLException { // Fetches a single product by ID
        authorizationService.requireProductViewAccess(); // Enforces product view permission

        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }

        return productDAO.getProductById(productId); // Delegates lookup to ProductDAO
    }

    public List<Product> getLowStockProducts() throws SQLException { // [OOP: Polymorphism] Returns products at or below low-stock threshold
        authorizationService.requireProductViewAccess(); // Enforces product view permission

        List<Product> lowStockProducts = new ArrayList<>(); // [OOP: Polymorphism] Instantiates ArrayList behind List interface

        for(Product product : productDAO.getAllProducts()) { // Iterates through all active products

            if(product.getQuantity() <= product.getLowStockThreshold()) { // Checks low-stock condition
                lowStockProducts.add(product); // Collects matching low-stock product
            }
        }

        return lowStockProducts; // Returns filtered low-stock list

    }

    public List<Product> searchProducts(String keyword) throws SQLException { // [OOP: Polymorphism] Searches products by keyword
        authorizationService.requireProductViewAccess(); // Enforces product view permission

        if(keyword == null || keyword.isBlank()) { // Validates non-empty search keyword
            throw new IllegalArgumentException("Search keyword cannot be empty."); // Rejects blank keyword
        }

        return productDAO.searchProducts(keyword.trim()); // Delegates trimmed keyword search to ProductDAO
    }

    public void restockProduct(int productId, int quantityToAdd) throws SQLException { // Increases stock quantity for a product
        authorizationService.requireProductManagementAccess(); // Enforces product management permission

        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }

        if (quantityToAdd <= 0) { // Validates positive restock amount
            throw new IllegalArgumentException("Quantity to add must be greater than zero."); // Rejects non-positive restock quantity
        }

        productDAO.restockProduct(productId, quantityToAdd); // Delegates stock increment to ProductDAO
    }

    
    public void updateProduct(Product product) throws SQLException { // Validates and updates an existing product
        authorizationService.requireProductManagementAccess(); // Enforces product management permission

        if (product == null) { // Guards against null product argument
            throw new IllegalArgumentException("Product cannot be null."); // Rejects null product
        }

        if (product.getProductId() <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }

        if (product.getProductName() == null || // Checks for null product name
            product.getProductName().isBlank()) { // Checks for blank product name
            throw new IllegalArgumentException("Product name is required."); // Rejects missing name
        }

        if (product.getPriceCentavos() < 0) { // Validates non-negative price
            throw new IllegalArgumentException("Price cannot be negative."); // Rejects negative price
        }

        if (product.getLowStockThreshold() < 0) { // Validates non-negative low-stock threshold
            throw new IllegalArgumentException("Low-stock threshold cannot be negative."); // Rejects negative threshold
        }

        String name = product.getProductName().trim(); // Trims whitespace from product name

        if (productDAO.productNameExistsForOtherProduct( // Checks if another product already uses this name
                name, product.getProductId())) { // Excludes current product ID from duplicate check
            throw new IllegalArgumentException("Another product already uses this name."); // Rejects duplicate name
        }

        Product cleanedProduct = new Product( // Constructs sanitized Product model for update
            product.getProductId(), // Preserves existing product ID
            name, // Trimmed product name
            product.getPriceCentavos(), // Validated price in centavos
            product.getQuantity(), // Preserves quantity
            product.getLowStockThreshold(), // Validated low-stock threshold
            product.isActive() // Preserves active status
        );

        productDAO.updateProduct(cleanedProduct); // Persists updated product via ProductDAO
    }
        
    public void deactivateProduct(int productId) throws SQLException { // Soft-deletes a product by marking it inactive
        authorizationService.requireProductManagementAccess(); // Enforces product management permission
        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }

        productDAO.deactivateProduct(productId); // Delegates deactivation to ProductDAO
    }

    public List<Product> getInactiveProducts() throws SQLException { // [OOP: Polymorphism] Returns all deactivated products
        authorizationService.requireProductManagementAccess(); // Restricts inactive product view to management roles
        return productDAO.getInactiveProducts(); // Delegates query to ProductDAO
    }

    public void reactivateProduct(int productId) throws SQLException { // Restores a deactivated product to active status
        authorizationService.requireProductManagementAccess(); // Enforces product management permission
        if (productId <= 0) { // Validates positive product ID
            throw new IllegalArgumentException("Invalid product ID."); // Rejects non-positive ID
        }

        productDAO.reactivateProduct(productId); // Delegates reactivation to ProductDAO
    }

    public ProductService(AuthorizationService authorizationService) { // Constructs ProductService with required AuthorizationService
        if (authorizationService == null) { // Validates authorization dependency is non-null
            throw new IllegalArgumentException( // Throws validation error for null dependency
                "Authorization service cannot be null." // Descriptive error message
            );
        }

        this.authorizationService = authorizationService; // Stores injected AuthorizationService
    }

    public List<Product> getSortedProducts( // [OOP: Polymorphism] Returns all products sorted by field and direction
            ProductSortField sortField, // Column/field to sort by
            SortDirection sortDirection) throws SQLException { // Ascending or descending order

        authorizationService.requireProductViewAccess(); // Enforces product view permission

        if (sortField == null) { // Validates sort field is provided
            throw new IllegalArgumentException( // Rejects null sort field
                "Sort field is required." // Descriptive error message
            );
        }

        if (sortDirection == null) { // Validates sort direction is provided
            throw new IllegalArgumentException( // Rejects null sort direction
                "Sort direction is required." // Descriptive error message
            );
        }

        return productDAO.getSortedProducts(sortField, sortDirection); // Delegates sorted query to ProductDAO
    }
    public List<Product> getProductsByStockStatus(StockStatus status) throws SQLException { // [OOP: Polymorphism] Filters products by StockStatus enum

        authorizationService.requireProductViewAccess(); // Enforces product view permission

        if (status == null) { // Validates stock status is provided
            throw new IllegalArgumentException( // Rejects null stock status
                "Stock status is required." // Descriptive error message
            );
        }

        List<Product> filteredProducts = new ArrayList<>(); // [OOP: Polymorphism] Instantiates ArrayList behind List interface

        for (Product product : productDAO.getAllProducts()) { // Iterates through all active products

            int quantity = product.getQuantity(); // Reads current stock quantity
            int threshold = product.getLowStockThreshold(); // Reads low-stock threshold

            switch (status) { // Applies status-specific stock rule
                case IN_STOCK -> { // Matches products above low-stock threshold
                    if (quantity > threshold) { // Checks sufficient stock
                        filteredProducts.add(product); // Adds in-stock product
                    }
                }

                case LOW_STOCK -> { // Matches products with positive stock at or below threshold
                    if (quantity > 0 && quantity <= threshold) { // Checks low-stock bounds
                        filteredProducts.add(product); // Adds low-stock product
                    }
                }

                case OUT_OF_STOCK -> { // Matches products with zero stock
                    if (quantity == 0) { // Checks zero quantity
                        filteredProducts.add(product); // Adds out-of-stock product
                    }
                }
            }
        }

        return filteredProducts; // Returns filtered product list
    }
	public List<Product> getProductsByStockStatusSorted( // [OOP: Polymorphism] Filters by stock status and sorts results
	        StockStatus status, // Target stock status filter
	        ProductSortField sortField, // Field to sort by
	        SortDirection sortDirection) throws SQLException { // Sort direction

	    authorizationService.requireProductViewAccess(); // Enforces product view permission

	    if (status == null) { // Validates stock status is provided
	        throw new IllegalArgumentException( // Rejects null stock status
	            "Stock status is required." // Descriptive error message
	        );
	    }

	    if (sortField == null) { // Validates sort field is provided
	        throw new IllegalArgumentException( // Rejects null sort field
	            "Sort field is required." // Descriptive error message
	        );
	    }

	    if (sortDirection == null) { // Validates sort direction is provided
	        throw new IllegalArgumentException( // Rejects null sort direction
	            "Sort direction is required." // Descriptive error message
	        );
	    }

	    return productDAO.getProductsByStockStatusSorted( // Delegates combined filter-and-sort query to ProductDAO
	        status, sortField, sortDirection // Passes validated filter and sort parameters
	    );
	}

    public List<Product> searchFilterAndSortProducts( // [OOP: Polymorphism] Searches by keyword, filters by status, and sorts
            String keyword, // Search keyword
            StockStatus status, // Stock status filter
            ProductSortField sortField, // Sort field
            SortDirection sortDirection) throws SQLException { // Sort direction

        authorizationService.requireProductViewAccess(); // Enforces product view permission

        if (keyword == null || keyword.isBlank()) { // Validates non-empty search keyword
            throw new IllegalArgumentException( // Rejects blank keyword
                "Search keyword cannot be empty." // Descriptive error message
            );
        }

        if (status == null || sortField == null || sortDirection == null) { // Ensures all filter/sort parameters are non-null
            throw new IllegalArgumentException( // Rejects missing filter or sort parameters
                "Stock status, sort field, and direction are required." // Descriptive error message
            );
        }

        return productDAO.searchFilterAndSortProducts( // Delegates combined search/filter/sort to ProductDAO
            keyword.trim(), status, sortField, sortDirection // Passes trimmed keyword and validated options
        );
    }

}
