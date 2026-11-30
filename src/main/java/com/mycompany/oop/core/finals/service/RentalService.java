package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.RentalDAO;
import com.mycompany.oop.core.finals.dao.RentalItemDAO;
import com.mycompany.oop.core.finals.dao.RentalPaymentDAO;
import com.mycompany.oop.core.finals.model.Rental;
import com.mycompany.oop.core.finals.model.RentalItem;
import com.mycompany.oop.core.finals.model.RentalPayment;
import com.mycompany.oop.core.finals.model.RentalStatus;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer managing equipment/venue rental lifecycles, items, and initial payments.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final DAO fields and private helper `requireExistingRental`
 *     protect internal dependencies and lookup logic.
 *   - Abstraction: Hides multi-DAO coordination (Rental, RentalItem, RentalPayment)
 *     and state-transition rules behind clean service methods.
 *   - Composition: Has-a relationship with `RentalDAO`, `RentalItemDAO`, and
 *     `RentalPaymentDAO`.
 *   - Polymorphism (Method Overloading): Overloads constructors (`RentalService()`)
 *     and lifecycle methods (`startRental(int)` vs `startRental(Rental)`,
 *     `returnRental(int)` vs `returnRental(Rental)`, `cancelRental(int)` vs `cancelRental(Rental)`).
 */
public class RentalService {

    private final RentalDAO rentalDAO; // [OOP: Encapsulation & Composition] Private DAO for rental header persistence
    private final RentalItemDAO rentalItemDAO; // [OOP: Encapsulation & Composition] Private DAO for rental line-item persistence
    private final RentalPaymentDAO rentalPaymentDAO; // [OOP: Encapsulation & Composition] Private DAO for rental payment persistence

    public RentalService() { // [OOP: Polymorphism - Method Overloading] Default no-arg constructor
        this(new RentalDAO(), new RentalItemDAO(), new RentalPaymentDAO()); // Delegates to parameterized constructor with default DAOs
    }

    public RentalService(RentalDAO rentalDAO, RentalItemDAO rentalItemDAO, RentalPaymentDAO rentalPaymentDAO) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for dependency injection
        this.rentalDAO = rentalDAO; // Assigns RentalDAO dependency
        this.rentalItemDAO = rentalItemDAO; // Assigns RentalItemDAO dependency
        this.rentalPaymentDAO = rentalPaymentDAO; // Assigns RentalPaymentDAO dependency
    }

    // ── Database-backed operations ───────────────────────────────────────────

    public int createRental( // [OOP: Abstraction] Coordinates rental, item, and payment creation
            String customerName, // Name of the customer renting items
            String contactNumber, // Customer contact number
            String venue, // Event or usage venue
            LocalDateTime rentalStart, // Scheduled start date/time
            LocalDateTime expectedReturn, // Scheduled return date/time
            List<RentalItem> items, // [OOP: Polymorphism] List interface of rental items
            String paymentMethod, // Payment method (e.g., CASH, GCASH)
            boolean paidNow // Flag indicating whether payment is settled immediately
    ) throws SQLException { // Propagates SQL errors
        if (customerName == null || customerName.isBlank()) { // Validates customer name is provided
            throw new IllegalArgumentException("Customer name is required."); // Rejects blank customer name
        }
        if (rentalStart == null || expectedReturn == null) { // Validates both timestamps are non-null
            throw new IllegalArgumentException("Rental start and expected return dates are required."); // Rejects missing dates
        }
        if (!expectedReturn.isAfter(rentalStart)) { // Ensures return time is strictly after start time
            throw new IllegalArgumentException("Expected return must be after rental start."); // Rejects invalid date range
        }
        if (items == null || items.isEmpty()) { // Ensures at least one item is included
            throw new IllegalArgumentException("At least one rental item is required."); // Rejects empty item list
        }

        int totalCentavos = 0; // Accumulator for total rental cost in centavos
        for (RentalItem item : items) { // Validates each rental item and sums total price
            if (item == null || item.getProductName() == null || item.getProductName().isBlank()) { // Checks item and product name validity
                throw new IllegalArgumentException("All rental items must have a valid product name."); // Rejects invalid item
            }
            if (item.getQuantity() <= 0) { // Validates positive item quantity
                throw new IllegalArgumentException("Item quantity must be greater than zero."); // Rejects non-positive quantity
            }
            if (item.getRentalPriceCentavos() < 0) { // Validates non-negative rental price
                throw new IllegalArgumentException("Item price cannot be negative."); // Rejects negative price
            }
            totalCentavos += item.getTotalPriceCentavos(); // Adds item subtotal to total centavos
        }

        Rental rental = new Rental( // Constructs sanitized Rental model
                0, // Placeholder ID before DB insert
                customerName.trim(), // Trims customer name
                contactNumber == null ? "" : contactNumber.trim(), // Normalizes contact number
                venue == null ? "" : venue.trim(), // Normalizes venue
                rentalStart, // Sets start timestamp
                expectedReturn // Sets expected return timestamp
        );

        int rentalId = rentalDAO.createRental(null, rental); // Inserts rental record and gets generated ID

        for (RentalItem item : items) { // Persists each associated rental item
            item.setRentalId(rentalId); // Links item to newly created rental ID
            rentalItemDAO.addRentalItem(null, item); // Inserts rental item via DAO
        }

        if (totalCentavos > 0) { // Creates payment record if rental has a positive total
            String method = (paymentMethod == null || paymentMethod.isBlank()) // Checks if payment method was specified
                    ? "CASH" // Defaults to CASH when blank
                    : paymentMethod.trim().toUpperCase(); // Normalizes payment method to uppercase
            RentalPayment payment = new RentalPayment( // Constructs RentalPayment model
                    0, // Placeholder payment ID
                    rentalId, // Associates payment with rental ID
                    totalCentavos, // Sets total amount in centavos
                    method, // Sets normalized payment method
                    paidNow ? LocalDateTime.now() : null, // Sets payment timestamp if paid now
                    paidNow ? "PAID" : "PENDING" // Sets payment status based on paidNow flag
            );
            rentalPaymentDAO.createPayment(null, payment); // Persists payment record via DAO
        }

        return rentalId; // Returns generated rental ID
    }

    public List<Rental> getAllRentals() throws SQLException { // [OOP: Polymorphism] Returns all rentals via List interface
        return rentalDAO.getAllRentals(); // Delegates query to RentalDAO
    }

    public List<Rental> getRentalsByStatus(RentalStatus status) throws SQLException { // [OOP: Polymorphism] Returns rentals filtered by status
        return rentalDAO.getRentalsByStatus(status); // Delegates status query to RentalDAO
    }

    public List<Rental> searchRentals(String keyword) throws SQLException { // [OOP: Polymorphism] Searches rentals by keyword
        return rentalDAO.searchRentals(keyword); // Delegates search to RentalDAO
    }

    public Rental getRentalById(int rentalId) throws SQLException { // Fetches a single rental by ID
        return rentalDAO.getRentalById(rentalId); // Delegates lookup to RentalDAO
    }

    public List<RentalItem> getRentalItems(int rentalId) throws SQLException { // [OOP: Polymorphism] Fetches line items for a rental
        return rentalItemDAO.getItemsByRentalId(rentalId); // Delegates item lookup to RentalItemDAO
    }

    public void startRental(int rentalId) throws SQLException { // [OOP: Polymorphism - Method Overloading] Starts a rental by ID and persists status
        Rental rental = requireExistingRental(rentalId); // Loads rental or throws if missing
        startRental(rental); // Delegates domain validation/transition to overloaded method
        rentalDAO.updateStatus(rentalId, RentalStatus.ONGOING); // Persists ONGOING status in database
    }

    public void returnRental(int rentalId) throws SQLException { // [OOP: Polymorphism - Method Overloading] Marks a rental returned by ID and persists
        Rental rental = requireExistingRental(rentalId); // Loads rental or throws if missing
        returnRental(rental); // Delegates domain transition to overloaded method
        rentalDAO.markReturned(rentalId, rental.getActualReturn()); // Persists return timestamp and status
    }

    public void cancelRental(int rentalId) throws SQLException { // [OOP: Polymorphism - Method Overloading] Cancels a rental by ID and persists
        Rental rental = requireExistingRental(rentalId); // Loads rental or throws if missing
        cancelRental(rental); // Delegates domain transition to overloaded method
        rentalDAO.updateStatus(rentalId, RentalStatus.CANCELLED); // Persists CANCELLED status in database
    }

    private Rental requireExistingRental(int rentalId) throws SQLException { // [OOP: Encapsulation] Private helper ensuring rental exists
        Rental rental = rentalDAO.getRentalById(rentalId); // Queries rental by ID
        if (rental == null) { // Checks if rental record is absent
            throw new IllegalArgumentException("Rental #" + rentalId + " not found."); // Throws exception for missing rental
        }
        return rental; // Returns found Rental object
    }

    // ── Domain state-transition helpers ──────────────────────────────────────

    public void startRental(Rental rental) { // [OOP: Polymorphism - Method Overloading] Transitions a Rental object to ONGOING
        if (rental == null) { // Guards against null Rental argument
            throw new IllegalArgumentException("Rental cannot be null."); // Throws validation error
        }
        if (rental.getStatus() != RentalStatus.RESERVED) { // Enforces RESERVED -> ONGOING precondition
            throw new IllegalStateException("Only reserved rentals can be started."); // Rejects invalid state transition
        }
        rental.startRental(); // Delegates state mutation to Rental domain model
    }

    public void returnRental(Rental rental) { // [OOP: Polymorphism - Method Overloading] Transitions a Rental object to RETURNED
        if (rental == null) { // Guards against null Rental argument
            throw new IllegalArgumentException("Rental cannot be null."); // Throws validation error
        }
        if (rental.getStatus() != RentalStatus.ONGOING) { // Enforces ONGOING -> RETURNED precondition
            throw new IllegalStateException("Only ongoing rentals can be returned."); // Rejects invalid state transition
        }
        rental.returnRental(LocalDateTime.now()); // Records actual return timestamp on Rental model
    }

    public void cancelRental(Rental rental) { // [OOP: Polymorphism - Method Overloading] Transitions a Rental object to CANCELLED
        if (rental == null) { // Guards against null Rental argument
            throw new IllegalArgumentException("Rental cannot be null."); // Throws validation error
        }
        if (rental.getStatus() != RentalStatus.RESERVED) { // Enforces RESERVED -> CANCELLED precondition
            throw new IllegalStateException("Only reserved rentals can be cancelled."); // Rejects invalid state transition
        }
        rental.setStatus(RentalStatus.CANCELLED); // Updates status to CANCELLED
    }

    public boolean isOverdue(Rental rental) { // Determines whether an ongoing rental has passed its expected return time
        if (rental == null) { // Guards against null Rental argument
            throw new IllegalArgumentException("Rental cannot be null."); // Throws validation error
        }
        if (rental.getStatus() != RentalStatus.ONGOING || rental.getExpectedReturn() == null) { // Only ongoing rentals with a due date can be overdue
            return false; // Returns false if not ongoing or missing due date
        }
        return LocalDateTime.now().isAfter(rental.getExpectedReturn()); // Compares current time against expected return time
    }
}
