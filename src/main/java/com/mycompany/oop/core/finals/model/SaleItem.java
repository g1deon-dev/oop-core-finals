package com.mycompany.oop.core.finals.model;

/**
 * Purpose: Represents an individual line item in a {@link Sale}, supporting either
 * a standalone product or a product bundle.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed only through public getters and a static factory
 *   method ({@code forBundle(...)}) that hides bundle-construction details.
 * - Polymorphism (Method Overloading): Three overloaded constructors supporting DB retrieval,
 *   unified product/bundle creation, and new standalone product items.
 */
public class SaleItem { // Domain model class representing a single line item in a sale

    private long saleItemId; // [OOP: Encapsulation] Stores the unique sale item ID privately
    private long saleId; // [OOP: Encapsulation] Stores the parent sale ID privately
    private int productId; // [OOP: Encapsulation] Stores the product ID privately (0 if bundle)
    private int bundleId; // [OOP: Encapsulation] Stores the bundle ID privately (0 if standalone product)
    private String productName; // [OOP: Encapsulation] Stores the product or bundle display name privately
    private long unitPriceCentavos; // [OOP: Encapsulation] Stores the unit price in centavos privately
    private int quantity; // [OOP: Encapsulation] Stores the quantity sold privately
    private long subtotalCentavos; // [OOP: Encapsulation] Stores the line-item subtotal in centavos privately

    // Constructor for retrieving an existing sale item from the database
    public SaleItem(long saleItemId, long saleId, int productId, // [OOP: Polymorphism - Method Overloading] Constructor for loading a product sale item from DB
                    String productName, long unitPriceCentavos, // Product name and unit price parameters
                    int quantity, long subtotalCentavos) { // Quantity and subtotal parameters
        this(saleItemId, saleId, productId, 0, productName, // Delegates to unified constructor with bundleId = 0
             unitPriceCentavos, quantity, subtotalCentavos); // Passes price, quantity, and subtotal
    }

    // Constructor supporting both product and bundle sale items
    public SaleItem(long saleItemId, long saleId, // [OOP: Polymorphism - Method Overloading] Full constructor supporting both products and bundles
                    int productId, int bundleId, // Product ID and bundle ID parameters
                    String productName, long unitPriceCentavos, // Display name and unit price parameters
                    int quantity, long subtotalCentavos) { // Quantity and subtotal parameters
        this.saleItemId = saleItemId; // Assigns the sale item ID
        this.saleId = saleId; // Assigns the parent sale ID
        this.productId = productId; // Assigns the product ID
        this.bundleId = bundleId; // Assigns the bundle ID
        this.productName = productName; // Assigns the product or bundle name
        this.unitPriceCentavos = unitPriceCentavos; // Assigns the unit price in centavos
        this.quantity = quantity; // Assigns the quantity sold
        this.subtotalCentavos = subtotalCentavos; // Assigns the line subtotal in centavos
    }

    // Constructor for a new individual product sale item
    public SaleItem(int productId, String productName, // [OOP: Polymorphism - Method Overloading] Overloaded constructor for a new standalone product item
                    long unitPriceCentavos, int quantity, // Unit price and quantity parameters
                    long subtotalCentavos) { // Subtotal parameter
        this(0, 0, productId, 0, productName, // Delegates to unified constructor with zeroed IDs
             unitPriceCentavos, quantity, subtotalCentavos); // Passes price, quantity, and subtotal
    }

    // Factory method for creating a new bundle sale item
    public static SaleItem forBundle(int bundleId, String bundleName, // [OOP: Encapsulation] Static factory method encapsulating bundle item creation
                                      long unitPriceCentavos, int quantity, // Bundle unit price and quantity parameters
                                      long subtotalCentavos) { // Subtotal parameter
        return new SaleItem(0, 0, 0, bundleId, bundleName, // Constructs a SaleItem with productId = 0 and given bundleId
                            unitPriceCentavos, quantity, subtotalCentavos); // Passes price, quantity, and subtotal
    }

    public long getSaleItemId() { // [OOP: Encapsulation] Returns the sale item ID
        return saleItemId; // Returns private saleItemId field
    }

    public long getSaleId() { // [OOP: Encapsulation] Returns the parent sale ID
        return saleId; // Returns private saleId field
    }

    public int getProductId() { // [OOP: Encapsulation] Returns the product ID
        return productId; // Returns private productId field
    }

    public int getBundleId() { // [OOP: Encapsulation] Returns the bundle ID
        return bundleId; // Returns private bundleId field
    }

    public boolean isBundle() { // [OOP: Encapsulation] Indicates whether this line item represents a bundle
        return bundleId > 0; // True when a positive bundleId is assigned
    }

    public String getProductName() { // [OOP: Encapsulation] Returns the product or bundle name
        return productName; // Returns private productName field
    }

    public long getUnitPriceCentavos() { // [OOP: Encapsulation] Returns the unit price in centavos
        return unitPriceCentavos; // Returns private unitPriceCentavos field
    }

    public int getQuantity() { // [OOP: Encapsulation] Returns the quantity sold
        return quantity; // Returns private quantity field
    }

    public long getSubtotalCentavos() { // [OOP: Encapsulation] Returns the line-item subtotal in centavos
        return subtotalCentavos; // Returns private subtotalCentavos field
    }
}
