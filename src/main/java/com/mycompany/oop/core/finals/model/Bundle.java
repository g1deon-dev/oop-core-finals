
package com.mycompany.oop.core.finals.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a product bundle containing a collection of BundleItem entries at a bundle price.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields with public getters and defensive copying of the items list to prevent external mutation.
 * - Polymorphism (Method Overloading): Two overloaded constructors for existing bundles vs. new bundles.
 * - Composition / Aggregation: Has-a relationship with a List of BundleItem objects composing the bundle.
 */
public class Bundle { // Declares the Bundle model class

    private int bundleId; // [OOP: Encapsulation] Stores the unique bundle ID privately
    private String bundleName; // [OOP: Encapsulation] Stores the bundle display name privately
    private long priceCentavos; // [OOP: Encapsulation] Stores the bundle price in centavos privately
    private boolean active; // [OOP: Encapsulation] Stores whether the bundle is active privately
    private List<BundleItem> items; // [OOP: Encapsulation, Composition] Stores the list of BundleItem objects in this bundle privately

    // Constructor for retrieving an existing bundle
    public Bundle(int bundleId, String bundleName, // [OOP: Polymorphism - Method Overloading] 5-argument constructor for existing bundles
                  long priceCentavos, boolean active, // Accepts bundle price and active status
                  List<BundleItem> items) { // Accepts the list of included BundleItem entries
        this.bundleId = bundleId; // Assigns the bundle ID parameter to the instance field
        this.bundleName = bundleName; // Assigns the bundle name parameter to the instance field
        this.priceCentavos = priceCentavos; // Assigns the price in centavos parameter to the instance field
        this.active = active; // Assigns the active status parameter to the instance field
        this.items = new ArrayList<>(items); // [OOP: Encapsulation] Creates a defensive copy of the items list
    }

    // Constructor for creating a new bundle
    public Bundle(String bundleName, long priceCentavos, // [OOP: Polymorphism - Method Overloading] 3-argument constructor for new bundles
                  List<BundleItem> items) { // Accepts the list of BundleItem entries
        this(0, bundleName, priceCentavos, true, items); // Delegates to the 5-argument constructor with default ID 0 and active=true
    }

    public int getBundleId() { // [OOP: Encapsulation] Public getter exposing the bundle ID
        return bundleId; // Returns the private bundleId field
    }

    public String getBundleName() { // [OOP: Encapsulation] Public getter exposing the bundle name
        return bundleName; // Returns the private bundleName field
    }

    public long getPriceCentavos() { // [OOP: Encapsulation] Public getter exposing the bundle price in centavos
        return priceCentavos; // Returns the private priceCentavos field
    }

    public boolean isActive() { // [OOP: Encapsulation] Public getter exposing the active status
        return active; // Returns the private active flag
    }

    public List<BundleItem> getItems() { // [OOP: Encapsulation] Public getter exposing a copy of the bundle items
        return new ArrayList<>(items); // Returns a defensive copy so callers cannot mutate the internal list
    }
}
