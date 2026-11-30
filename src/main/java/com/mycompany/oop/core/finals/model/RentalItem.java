package com.mycompany.oop.core.finals.model;

/**
 * Purpose: Represents a single line item belonging to a {@link Rental}, tracking the rented
 * product, quantity, and unit rental price in centavos.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields accessed and mutated through public getters/setters,
 *   plus a derived calculation method {@code getTotalPriceCentavos()}.
 */
public class RentalItem { // Domain model class representing an individual item within a rental

    private int rentalItemId; // [OOP: Encapsulation] Stores the unique rental item ID privately
    private int rentalId; // [OOP: Encapsulation] Stores the parent rental ID privately
    private int productId; // [OOP: Encapsulation] Stores the rented product ID privately
    private String productName; // [OOP: Encapsulation] Stores the rented product name privately
    private int quantity; // [OOP: Encapsulation] Stores the rented quantity privately
    private int rentalPriceCentavos; // [OOP: Encapsulation] Stores the unit rental price in centavos privately

    public RentalItem(int rentalItemId, int rentalId, int productId, // Constructor initializing all rental item fields
                  String productName, int quantity, // Product name and quantity parameters
                  int rentalPriceCentavos) { // Unit rental price parameter

    this.rentalItemId = rentalItemId; // Assigns the rental item ID
    this.rentalId = rentalId; // Assigns the parent rental ID
    this.productId = productId; // Assigns the product ID
    this.productName = productName; // Assigns the product name
    this.quantity = quantity; // Assigns the rented quantity
    this.rentalPriceCentavos = rentalPriceCentavos; // Assigns the unit rental price in centavos
}

    public int getRentalItemId() { // [OOP: Encapsulation] Returns the rental item ID
        return rentalItemId; // Returns private rentalItemId field
    }

    public void setRentalItemId(int rentalItemId) { // [OOP: Encapsulation] Updates the rental item ID
        this.rentalItemId = rentalItemId; // Assigns the new rental item ID
    }

    public int getRentalId() { // [OOP: Encapsulation] Returns the parent rental ID
        return rentalId; // Returns private rentalId field
    }

    public void setRentalId(int rentalId) { // [OOP: Encapsulation] Updates the parent rental ID
        this.rentalId = rentalId; // Assigns the new parent rental ID
    }

    public int getProductId() { // [OOP: Encapsulation] Returns the product ID
        return productId; // Returns private productId field
    }

    public void setProductId(int productId) { // [OOP: Encapsulation] Updates the product ID
        this.productId = productId; // Assigns the new product ID
    }

    public String getProductName() { // [OOP: Encapsulation] Returns the product name
        return productName; // Returns private productName field
    }

    public void setProductName(String productName) { // [OOP: Encapsulation] Updates the product name
        this.productName = productName; // Assigns the new product name
    }

    public int getQuantity() { // [OOP: Encapsulation] Returns the rented quantity
        return quantity; // Returns private quantity field
    }

    public void setQuantity(int quantity) { // [OOP: Encapsulation] Updates the rented quantity
        this.quantity = quantity; // Assigns the new quantity
    }

    public int getRentalPriceCentavos() { // [OOP: Encapsulation] Returns the unit rental price in centavos
        return rentalPriceCentavos; // Returns private rentalPriceCentavos field
    }

    public void setRentalPriceCentavos(int rentalPriceCentavos) { // [OOP: Encapsulation] Updates the unit rental price
        this.rentalPriceCentavos = rentalPriceCentavos; // Assigns the new unit rental price in centavos
    }
    
    public int getTotalPriceCentavos() { // [OOP: Encapsulation] Computes the line-item subtotal in centavos
    return rentalPriceCentavos * quantity; // Multiplies unit rental price by quantity
}
}
