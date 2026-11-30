package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Purpose: Represents an equipment/item rental transaction, including customer details,
 * venue, rental schedule, and current lifecycle status.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private fields exposed via public getters/setters and state-transition methods
 *   ({@code startRental()}, {@code returnRental(LocalDateTime)}).
 * - Composition: Holds a {@code RentalStatus} enum and {@code LocalDateTime} instances.
 */
public class Rental { // Domain model class representing a rental transaction

    private int rentalId; // [OOP: Encapsulation] Stores the unique rental ID privately
    private String customerName; // [OOP: Encapsulation] Stores the customer's name privately
    private String contactNumber; // [OOP: Encapsulation] Stores the customer's contact number privately
    private String venue; // [OOP: Encapsulation] Stores the event/delivery venue privately

    private LocalDateTime rentalStart; // [OOP: Encapsulation & Composition] Stores the scheduled rental start date/time
    private LocalDateTime expectedReturn; // [OOP: Encapsulation & Composition] Stores the expected return date/time
    private LocalDateTime actualReturn; // [OOP: Encapsulation & Composition] Stores the actual return date/time (null until returned)

    private RentalStatus status; // [OOP: Encapsulation & Composition] Holds the current rental lifecycle status

    public Rental(int rentalId, String customerName, String contactNumber, // Constructor initializing a rental record
              String venue, LocalDateTime rentalStart, // Venue and rental start parameters
              LocalDateTime expectedReturn) { // Expected return parameter

    this.rentalId = rentalId; // Assigns the rental ID
    this.customerName = customerName; // Assigns the customer name
    this.contactNumber = contactNumber; // Assigns the contact number
    this.venue = venue; // Assigns the venue
    this.rentalStart = rentalStart; // Assigns the rental start timestamp
    this.expectedReturn = expectedReturn; // Assigns the expected return timestamp
    this.actualReturn = null; // Initializes actualReturn to null since items are not yet returned
    this.status = RentalStatus.RESERVED; // Defaults initial rental status to RESERVED
}

    public int getRentalId() { // [OOP: Encapsulation] Returns the rental ID
        return rentalId; // Returns private rentalId field
    }

    public void setRentalId(int rentalId) { // [OOP: Encapsulation] Updates the rental ID
        this.rentalId = rentalId; // Assigns the new rental ID
    }

    public String getCustomerName() { // [OOP: Encapsulation] Returns the customer name
        return customerName; // Returns private customerName field
    }

    public void setCustomerName(String customerName) { // [OOP: Encapsulation] Updates the customer name
        this.customerName = customerName; // Assigns the new customer name
    }

    public String getContactNumber() { // [OOP: Encapsulation] Returns the contact number
        return contactNumber; // Returns private contactNumber field
    }

    public void setContactNumber(String contactNumber) { // [OOP: Encapsulation] Updates the contact number
        this.contactNumber = contactNumber; // Assigns the new contact number
    }

    public String getVenue() { // [OOP: Encapsulation] Returns the rental venue
        return venue; // Returns private venue field
    }

    public void setVenue(String venue) { // [OOP: Encapsulation] Updates the rental venue
        this.venue = venue; // Assigns the new venue
    }

    public LocalDateTime getRentalStart() { // [OOP: Encapsulation] Returns the rental start timestamp
        return rentalStart; // Returns private rentalStart field
    }

    public void setRentalStart(LocalDateTime rentalStart) { // [OOP: Encapsulation] Updates the rental start timestamp
        this.rentalStart = rentalStart; // Assigns the new rental start timestamp
    }

    public LocalDateTime getExpectedReturn() { // [OOP: Encapsulation] Returns the expected return timestamp
        return expectedReturn; // Returns private expectedReturn field
    }

    public void setExpectedReturn(LocalDateTime expectedReturn) { // [OOP: Encapsulation] Updates the expected return timestamp
        this.expectedReturn = expectedReturn; // Assigns the new expected return timestamp
    }

    public LocalDateTime getActualReturn() { // [OOP: Encapsulation] Returns the actual return timestamp
        return actualReturn; // Returns private actualReturn field
    }

    public void setActualReturn(LocalDateTime actualReturn) { // [OOP: Encapsulation] Updates the actual return timestamp
        this.actualReturn = actualReturn; // Assigns the new actual return timestamp
    }

    public RentalStatus getStatus() { // [OOP: Encapsulation] Returns the current rental status
        return status; // Returns private status field
    }

    public void setStatus(RentalStatus status) { // [OOP: Encapsulation] Updates the rental status
        this.status = status; // Assigns the new rental status
    }
    
    public void startRental() { // [OOP: Encapsulation] Transitions the rental into the ONGOING state
    this.status = RentalStatus.ONGOING; // Sets status to ONGOING
    }

    public void returnRental(LocalDateTime actualReturn) { // [OOP: Encapsulation] Records item return and transitions to RETURNED
    this.actualReturn = actualReturn; // Records the actual return timestamp
    this.status = RentalStatus.RETURNED; // Sets status to RETURNED
}
}
