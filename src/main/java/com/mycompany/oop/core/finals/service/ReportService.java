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
 */
public class ReportService {

    private final SaleDAO saleDAO;
    private final AuthorizationService authorizationService;
    private final UserSession session;

    public ReportService(AuthorizationService authorizationService, UserSession session) {
        this.saleDAO = new SaleDAO();
        this.authorizationService = authorizationService;
        this.session = session;
    }

    /**
     * Generates a sales report for the given inclusive date range.
     * Returns a list of {@link SaleReportEntry} containing sale ID, date, and total amount.
     */
    public List<SaleReportEntry> generateReport(LocalDate start, LocalDate end) throws SQLException {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates must be provided");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        List<Sale> allSales = getAllSales();
        List<SaleReportEntry> report = new ArrayList<>();
        for (Sale sale : allSales) {
            LocalDate saleDate = sale.getSaleDate().toLocalDate();
            if ((saleDate.isEqual(start) || saleDate.isAfter(start)) &&
                (saleDate.isEqual(end) || saleDate.isBefore(end))) {
                report.add(new SaleReportEntry(
                        sale.getSaleId(),
                        sale.getSaleDate(),
                        sale.getTotalCentavos()
                ));
            }
        }
        return report;
    }

    // Helper to retrieve all sales with proper authorization.
    private List<Sale> getAllSales() throws SQLException {
        authorizationService.requireSalesAccess();
        return saleDAO.getAllSales();
    }
}
