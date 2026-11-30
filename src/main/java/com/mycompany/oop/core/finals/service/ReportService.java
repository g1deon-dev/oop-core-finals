package com.mycompany.oop.core.finals.service;

import com.mycompany.oop.core.finals.dao.SaleDAO;
import com.mycompany.oop.core.finals.model.Sale;
import com.mycompany.oop.core.finals.model.SaleReportEntry;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service providing reporting capabilities.
 *
 * OOP Pillars & Concepts Used:
 *   - Encapsulation: Private final fields (`saleDAO`, `authorizationService`, `session`)
 *     and private helper `getAllSales()` protect internal access and authorization flow.
 *   - Abstraction: Abstracts raw `Sale` records into `SaleReportEntry` DTOs
 *     filtered by date range.
 *   - Composition: Has-a relationship with `SaleDAO`, `AuthorizationService`,
 *     and `UserSession`.
 *   - Polymorphism (Interface/Supertype References): Uses `List` interface backed
 *     by `ArrayList` for report results.
 */
public class ReportService {

    private final SaleDAO saleDAO; // [OOP: Encapsulation & Composition] Private DAO for querying sales records
    private final AuthorizationService authorizationService; // [OOP: Encapsulation & Composition] Private service for access-control checks
    private final UserSession session; // [OOP: Encapsulation & Composition] Private session reference for user context

    public ReportService(AuthorizationService authorizationService, UserSession session) { // Constructs ReportService with security dependencies
        this.saleDAO = new SaleDAO(); // [OOP: Composition] Instantiates owned SaleDAO
        this.authorizationService = authorizationService; // Stores injected AuthorizationService
        this.session = session; // Stores injected UserSession
    }

    /**
     * Generates a sales report for the given inclusive date range.
     * Returns a list of {@link SaleReportEntry} containing sale ID, date, and total amount.
     */
    public List<SaleReportEntry> generateReport(LocalDate start, LocalDate end) throws SQLException { // [OOP: Abstraction & Polymorphism] Generates date-filtered report entries
        if (start == null || end == null) { // Validates both date bounds are provided
            throw new IllegalArgumentException("Start and end dates must be provided"); // Rejects null date bounds
        }
        if (end.isBefore(start)) { // Validates chronological order of date range
            throw new IllegalArgumentException("End date cannot be before start date"); // Rejects inverted date range
        }
        List<Sale> allSales = getAllSales(); // [OOP: Polymorphism] Fetches all authorized sales via List interface
        List<SaleReportEntry> report = new ArrayList<>(); // [OOP: Polymorphism] Instantiates ArrayList behind List interface
        for (Sale sale : allSales) { // Iterates through all retrieved sales
            LocalDate saleDate = sale.getSaleDate().toLocalDate(); // Extracts LocalDate from sale timestamp
            if ((saleDate.isEqual(start) || saleDate.isAfter(start)) && // Checks inclusive lower date bound
                (saleDate.isEqual(end) || saleDate.isBefore(end))) { // Checks inclusive upper date bound
                report.add(new SaleReportEntry( // Maps matching Sale into a SaleReportEntry summary
                        sale.getSaleId(), // Copies sale ID
                        sale.getSaleDate(), // Copies sale timestamp
                        sale.getTotalCentavos() // Copies sale total in centavos
                ));
            }
        }
        return report; // Returns filtered list of report entries
    }

    // Helper to retrieve all sales with proper authorization.
    private List<Sale> getAllSales() throws SQLException { // [OOP: Encapsulation] Private helper enforcing sales access before DAO call
        authorizationService.requireSalesAccess(); // Verifies current user has sales viewing permission
        return saleDAO.getAllSales(); // Delegates full sales retrieval to SaleDAO
    }
}
