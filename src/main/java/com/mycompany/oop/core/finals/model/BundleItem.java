
package com.mycompany.oop.core.finals.model;

/**
 * Represents a single product line item and its quantity within a Bundle.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed only through public getter methods.
 * - Polymorphism (Method Overloading): Two overloaded constructors for existing DB items vs. new items added to a bundle.
 */
public class BundleItem { // Declares the BundleItem model class

    private int bundleItemId; // [OOP: Encapsulation] Stores the unique bundle item ID privately
    private int bundleId; // [OOP: Encapsulation] Stores the parent bundle ID privately
    private int productId; // [OOP: Encapsulation] Stores the referenced product ID privately
    private String productName; // [OOP: Encapsulation] Stores the referenced product name privately
    private int quantity; // [OOP: Encapsulation] Stores the quantity of the product in the bundle privately

    // Constructor for retrieving an existing bundle item
    public BundleItem(int bundleItemId, int bundleId, // [OOP: Polymorphism - Method Overloading] 5-argument constructor for existing bundle items
                      int productId, String productName, // Accepts product ID and product name
                      int quantity) { // Accepts item quantity
        this.bundleItemId = bundleItemId; // Assigns the bundle item ID parameter to the instance field
        this.bundleId = bundleId; // Assigns the bundle ID parameter to the instance field
        this.productId = productId; // Assigns the product ID parameter to the instance field
        this.productName = productName; // Assigns the product name parameter to the instance field
        this.quantity = quantity; // Assigns the quantity parameter to the instance field
    }

    // Constructor for adding a product to a new bundle
    public BundleItem(int productId, String productName, // [OOP: Polymorphism - Method Overloading] 3-argument constructor for new bundle items
                      int quantity) { // Accepts item quantity
        this(0, 0, productId, productName, quantity); // Delegates to the 5-argument constructor with default IDs 0
    }

    public int getBundleItemId() { // [OOP: Encapsulation] Public getter exposing the bundle item ID
        return bundleItemId; // Returns the private bundleItemId field
    }

    public int getBundleId() { // [OOP: Encapsulation] Public getter exposing the parent bundle ID
        return bundleId; // Returns the private bundleId field
    }

    public int getProductId() { // [OOP: Encapsulation] Public getter exposing the product ID
        return productId; // Returns the private productId field
    }

    public String getProductName() { // [OOP: Encapsulation] Public getter exposing the product name
        return productName; // Returns the private productName field
    }

    public int getQuantity() { // [OOP: Encapsulation] Public getter exposing the item quantity
        return quantity; // Returns the private quantity field
    }
}
