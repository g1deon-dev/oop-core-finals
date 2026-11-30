/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oop.core.finals.model;

/**
 * Represents an inventory product with pricing, stock quantity, low-stock threshold, and active status.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields protected from direct external modification, exposed via public getter methods.
 *
 * @author g1deon-dev
 */
public class Product { // Declares the Product model class
    private int productId; // [OOP: Encapsulation] Stores the unique product ID privately
    private String productName; // [OOP: Encapsulation] Stores the product display name privately
    private int priceCentavos; // [OOP: Encapsulation] Stores the unit price in centavos privately to avoid floating-point errors
    private int quantity; // [OOP: Encapsulation] Stores the current stock quantity privately
    private int lowStockThreshold; // [OOP: Encapsulation] Stores the threshold below which stock is considered low privately
    private boolean active; // [OOP: Encapsulation] Stores whether the product is active/available privately
    
    public Product(int productId, String productName, int priceCentavos, int quantity, int lowStockThreshold, boolean active) { // Constructor initializing all Product fields
        this.productId = productId; // Assigns the product ID parameter to the instance field
        this.productName = productName; // Assigns the product name parameter to the instance field
        this.priceCentavos = priceCentavos; // Assigns the price in centavos parameter to the instance field
        this.quantity = quantity; // Assigns the stock quantity parameter to the instance field
        this.lowStockThreshold = lowStockThreshold; // Assigns the low-stock threshold parameter to the instance field
        this.active = active; // Assigns the active status parameter to the instance field
    }
    
    public int getProductId() { // [OOP: Encapsulation] Public getter exposing the product ID
        return productId; // Returns the private productId field
    }
    
    public String getProductName() { // [OOP: Encapsulation] Public getter exposing the product name
        return productName; // Returns the private productName field
    }
    
    public int getPriceCentavos() { // [OOP: Encapsulation] Public getter exposing the price in centavos
        return priceCentavos; // Returns the private priceCentavos field
    }
    
    public int getQuantity() { // [OOP: Encapsulation] Public getter exposing the current stock quantity
        return quantity; // Returns the private quantity field
    }
    
    public int getLowStockThreshold() { // [OOP: Encapsulation] Public getter exposing the low-stock threshold
        return lowStockThreshold; // Returns the private lowStockThreshold field
    }

    public boolean isActive() { // [OOP: Encapsulation] Public getter exposing the active status
        return active; // Returns the private active flag
    }
    
}
