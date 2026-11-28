package com.mycompany.oop.core.finals.model;

import java.time.LocalDateTime;

/**
 * Simple DTO representing a sales report entry.
 */
public class SaleReportEntry {
    private final long saleId;
    private final LocalDateTime saleDate;
    private final long totalCentavos;

    public SaleReportEntry(long saleId, LocalDateTime saleDate, long totalCentavos) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.totalCentavos = totalCentavos;
    }

    public long getSaleId() {
        return saleId;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public long getTotalCentavos() {
        return totalCentavos;
    }

    @Override
    public String toString() {
        return "SaleReportEntry{" +
                "saleId=" + saleId +
                ", saleDate=" + saleDate +
                ", totalCentavos=" + totalCentavos +
                '}';
    }
}
