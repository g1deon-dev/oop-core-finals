package com.mycompany.oop.core.finals.dao;

import com.mycompany.oop.core.finals.model.Bundle;
import com.mycompany.oop.core.finals.model.BundleItem;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.Sale;
import com.mycompany.oop.core.finals.model.SaleItem;
import com.mycompany.oop.core.finals.model.StockMovement;
import com.mycompany.oop.core.finals.util.CsvStorage;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Purpose: Data Access Object (DAO) for processing, validating, and persisting Sale transactions, SaleItems,
 * and bundle component snapshots across multiple CSV files, while coordinating stock deductions and audit logs.
 *
 * OOP Pillars & Concepts Used in this file:
 * - Encapsulation: Private static constants, private composed DAO fields, and private inner records
 *   (VerifiedComponent, VerifiedLine) hide internal verification structures and storage details.
 * - Abstraction: Exposes high-level sale creation and retrieval operations while hiding multi-file CSV persistence,
 *   stock validation, and overflow-safe arithmetic.
 * - Composition: SaleDAO has-a ProductDAO, BundleDAO, and StockMovementDAO to validate items, deduct stock,
 *   and record audit movements.
 */
public class SaleDAO { // [OOP: Abstraction] Coordinates multi-entity sale persistence and stock deduction

    private static final String SALES_FILE = "sales.csv"; // [OOP: Encapsulation] Private CSV filename for sales
    private static final String[] SALES_HEADERS = { // [OOP: Encapsulation] Private CSV headers for sales.csv
        "sale_id", "processed_by", "total_centavos", "sale_date" // Sale header columns
    };

    private static final String SALE_ITEMS_FILE = "sale_items.csv"; // [OOP: Encapsulation] Private CSV filename for sale items
    private static final String[] SALE_ITEMS_HEADERS = { // [OOP: Encapsulation] Private CSV headers for sale_items.csv
        "sale_item_id", "sale_id", "product_id", "bundle_id", // Line item identifier and reference columns
        "item_name_snapshot", "price_centavos_snapshot", "quantity", "subtotal_centavos" // Snapshot pricing and quantity columns
    };

    private static final String COMP_FILE = "sale_bundle_components.csv"; // [OOP: Encapsulation] Private CSV filename for bundle component snapshots
    private static final String[] COMP_HEADERS = { // [OOP: Encapsulation] Private CSV headers for sale_bundle_components.csv
        "component_id", "sale_item_id", "product_id", // Component identifier and reference columns
        "component_name_snapshot", "quantity_per_bundle", "total_deducted_quantity" // Component snapshot and deduction columns
    };

    private final ProductDAO productDAO = new ProductDAO(); // [OOP: Composition] Holds a ProductDAO for product lookup and stock adjustment
    private final BundleDAO bundleDAO = new BundleDAO(); // [OOP: Composition] Holds a BundleDAO for bundle lookup and validation
    private final StockMovementDAO movementDAO = new StockMovementDAO(); // [OOP: Composition] Holds a StockMovementDAO to log sale stock deductions

    private record VerifiedComponent(int productId, String name, int perBundle, int totalDeducted) {} // [OOP: Encapsulation] Private immutable record for verified bundle component snapshots
    private record VerifiedLine(int productId, int bundleId, String name, long price, int qty, long subtotal, List<VerifiedComponent> components) {} // [OOP: Encapsulation] Private immutable record for verified sale lines

    public long createSale(Sale sale) throws SQLException { // [OOP: Abstraction] Validates, persists, and deducts stock for a complete sale
        if (sale == null || sale.getItems().isEmpty()) { // Ensures sale is non-null and has at least one item
            throw new SQLException("A sale must contain at least one item."); // Rejects empty sales
        }
        if (sale.getProcessedBy() <= 0) { // Validates staff user ID
            throw new SQLException("Invalid staff account."); // Rejects invalid staff reference
        }

        List<SaleItem> requestedItems = sale.getItems(); // Retrieves requested sale line items
        Map<Integer, Bundle> bundles = new HashMap<>(); // Caches loaded bundles by bundleId
        Map<Integer, Long> requiredStock = new TreeMap<>(); // Aggregates total required stock per productId in sorted order

        for (SaleItem item : requestedItems) { // First pass: validate items and aggregate stock requirements
            if (item == null || item.getQuantity() <= 0) { // Checks item validity and positive quantity
                throw new SQLException("Invalid sale item."); // Rejects invalid line item
            }
            boolean validProduct = item.getProductId() > 0 && item.getBundleId() == 0; // True if line represents a single product
            boolean validBundle = item.getBundleId() > 0 && item.getProductId() == 0; // True if line represents a bundle
            if (!validProduct && !validBundle) { // Ensures XOR between product and bundle
                throw new SQLException("A sale item must represent exactly one product or bundle."); // Rejects ambiguous line item
            }
            if (validProduct) { // Accumulates stock requirement for standalone product
                requiredStock.put(item.getProductId(), // Maps product_id to cumulative required quantity
                    Math.addExact(requiredStock.getOrDefault(item.getProductId(), 0L), item.getQuantity())); // Overflow-safe addition
            } else { // Handles bundle line item
                Bundle b = bundles.get(item.getBundleId()); // Checks bundle cache first
                if (b == null) { // Loads bundle if not yet cached
                    b = bundleDAO.getBundleById(item.getBundleId()); // Fetches bundle via composed BundleDAO
                    if (b == null) { // Checks bundle existence
                        throw new SQLException("Bundle not found: " + item.getBundleId()); // Throws if bundle is missing
                    }
                    if (!b.isActive()) { // Checks bundle active status
                        throw new SQLException("Bundle " + b.getBundleName() + " is inactive."); // Rejects inactive bundles
                    }
                    if (b.getItems().isEmpty()) { // Ensures bundle contains components
                        throw new SQLException("Bundle " + b.getBundleId() + " has no components."); // Rejects empty bundles
                    }
                    bundles.put(b.getBundleId(), b); // Caches validated bundle
                }
                for (BundleItem bi : b.getItems()) { // Accumulates stock required for each component in the bundle
                    long compQty = Math.multiplyExact((long) bi.getQuantity(), item.getQuantity()); // Overflow-safe component total
                    requiredStock.put(bi.getProductId(), // Updates required stock for component product
                        Math.addExact(requiredStock.getOrDefault(bi.getProductId(), 0L), compQty)); // Overflow-safe addition
                }
            }
        }

        Map<Integer, Product> products = new HashMap<>(); // Caches validated Product models by productId
        for (Map.Entry<Integer, Long> entry : requiredStock.entrySet()) { // Second pass: verify product availability and stock levels
            int pid = entry.getKey(); // Target product_id
            long req = entry.getValue(); // Total required quantity
            if (req > Integer.MAX_VALUE) { // Guards against integer overflow during stock deduction
                throw new SQLException("Required stock quantity is too large."); // Rejects excessive quantity
            }
            Product p = productDAO.getProductById(pid); // Fetches product via composed ProductDAO
            if (p == null) { // Checks product existence
                throw new SQLException("Product not found: " + pid); // Throws if product is missing
            }
            if (!p.isActive()) { // Checks product active status
                throw new SQLException(p.getProductName() + " is inactive."); // Rejects inactive products
            }
            if (req > p.getQuantity()) { // Verifies sufficient stock on hand
                throw new SQLException("Insufficient stock for " + p.getProductName() // Throws detailed insufficient stock error
                    + ". Required: " + req + ", Available: " + p.getQuantity()); // Includes required vs available counts
            }
            products.put(pid, p); // Caches validated product
        }

        List<VerifiedLine> verified = new ArrayList<>(); // Holds verified sale lines with snapshot pricing
        long totalCentavos = 0; // Accumulates grand total in centavos
        for (SaleItem item : requestedItems) { // Third pass: compute subtotals and build verified snapshot records
            if (!item.isBundle()) { // Processes standalone product line
                Product p = products.get(item.getProductId()); // Retrieves cached product
                long sub = Math.multiplyExact((long) p.getPriceCentavos(), item.getQuantity()); // Overflow-safe line subtotal
                totalCentavos = Math.addExact(totalCentavos, sub); // Overflow-safe total accumulation
                verified.add(new VerifiedLine(p.getProductId(), 0, p.getProductName(), p.getPriceCentavos(), item.getQuantity(), sub, List.of())); // Adds verified product line
            } else { // Processes bundle line
                Bundle b = bundles.get(item.getBundleId()); // Retrieves cached bundle
                List<VerifiedComponent> comps = new ArrayList<>(); // Holds verified component snapshots
                for (BundleItem bi : b.getItems()) { // Iterates over bundle components
                    Product p = products.get(bi.getProductId()); // Retrieves cached component product
                    int totalDeducted = Math.toIntExact(Math.multiplyExact((long) bi.getQuantity(), item.getQuantity())); // Computes total units deducted
                    comps.add(new VerifiedComponent(p.getProductId(), p.getProductName(), bi.getQuantity(), totalDeducted)); // Adds component snapshot
                }
                long sub = Math.multiplyExact(b.getPriceCentavos(), item.getQuantity()); // Overflow-safe bundle subtotal
                totalCentavos = Math.addExact(totalCentavos, sub); // Overflow-safe total accumulation
                verified.add(new VerifiedLine(0, b.getBundleId(), b.getBundleName(), b.getPriceCentavos(), item.getQuantity(), sub, comps)); // Adds verified bundle line
            }
        }

        // Write sale header
        List<String[]> saleRows = CsvStorage.readAllRows(SALES_FILE, SALES_HEADERS); // Reads existing sale header rows
        long saleId = CsvStorage.nextLongId(saleRows, 0); // Generates next sequential sale ID
        saleRows.add(new String[]{ // Appends new sale header row
            String.valueOf(saleId), // Stores sale_id
            String.valueOf(sale.getProcessedBy()), // Stores staff user ID
            String.valueOf(totalCentavos), // Stores computed total_centavos
            LocalDateTime.now().toString() // Stores current sale_date timestamp
        });
        CsvStorage.writeAllRows(SALES_FILE, SALES_HEADERS, saleRows); // Persists sale header rows to CSV

        // Write sale items & components
        List<String[]> itemRows = CsvStorage.readAllRows(SALE_ITEMS_FILE, SALE_ITEMS_HEADERS); // Reads existing sale item rows
        List<String[]> compRows = CsvStorage.readAllRows(COMP_FILE, COMP_HEADERS); // Reads existing component snapshot rows
        long nextItemId = CsvStorage.nextLongId(itemRows, 0); // Computes starting sale_item_id
        long nextCompId = CsvStorage.nextLongId(compRows, 0); // Computes starting component_id

        for (VerifiedLine line : verified) { // Persists each verified line and its components
            long saleItemId = nextItemId++; // Assigns unique sale_item_id
            itemRows.add(new String[]{ // Appends sale item row
                String.valueOf(saleItemId), // Stores sale_item_id
                String.valueOf(saleId), // Links to parent sale_id
                line.bundleId() > 0 ? "" : String.valueOf(line.productId()), // Stores product_id if not a bundle
                line.bundleId() > 0 ? String.valueOf(line.bundleId()) : "", // Stores bundle_id if a bundle
                line.name(), // Stores item_name_snapshot
                String.valueOf(line.price()), // Stores price_centavos_snapshot
                String.valueOf(line.qty()), // Stores quantity sold
                String.valueOf(line.subtotal()) // Stores subtotal_centavos
            });
            for (VerifiedComponent vc : line.components()) { // Persists component snapshots for bundle lines
                compRows.add(new String[]{ // Appends component snapshot row
                    String.valueOf(nextCompId++), // Stores component_id
                    String.valueOf(saleItemId), // Links to parent sale_item_id
                    String.valueOf(vc.productId()), // Stores component product_id
                    vc.name(), // Stores component_name_snapshot
                    String.valueOf(vc.perBundle()), // Stores quantity_per_bundle
                    String.valueOf(vc.totalDeducted()) // Stores total_deducted_quantity
                });
            }
        }
        CsvStorage.writeAllRows(SALE_ITEMS_FILE, SALE_ITEMS_HEADERS, itemRows); // Writes sale items to CSV
        CsvStorage.writeAllRows(COMP_FILE, COMP_HEADERS, compRows); // Writes bundle components to CSV

        // Deduct stock and record audit movement
        for (Map.Entry<Integer, Long> entry : requiredStock.entrySet()) { // Deducts stock and logs audit movement per product
            int qty = Math.toIntExact(entry.getValue()); // Converts required quantity to int
            int pid = entry.getKey(); // Target product_id
            productDAO.adjustStock(null, pid, -qty); // Deducts stock via composed ProductDAO
            movementDAO.recordMovement(new StockMovement(pid, -qty, "SALE", saleId, sale.getProcessedBy())); // Logs audit movement via composed StockMovementDAO
        }

        return saleId; // Returns generated sale ID
    }

    public Sale getSaleById(long saleId) throws SQLException { // [OOP: Abstraction] Looks up a sale and its items by ID
        for (Sale s : getAllSales()) { // Iterates through all sales
            if (s.getSaleId() == saleId) { // Matches saleId
                return s; // Returns matching Sale
            }
        }
        return null; // Returns null if not found
    }

    public List<Sale> getAllSales() throws SQLException { // [OOP: Abstraction] Retrieves all sales with their line items in reverse chronological order
        List<String[]> saleRows = CsvStorage.readAllRows(SALES_FILE, SALES_HEADERS); // Reads all sale header rows
        List<String[]> itemRows = CsvStorage.readAllRows(SALE_ITEMS_FILE, SALE_ITEMS_HEADERS); // Reads all sale item rows

        Map<Long, List<SaleItem>> itemsBySale = new HashMap<>(); // Groups SaleItem objects by sale_id
        for (String[] ir : itemRows) { // Iterates over sale item rows
            long saleId = Long.parseLong(ir[1]); // Parses parent sale_id
            int productId = ir[2].isEmpty() ? 0 : Integer.parseInt(ir[2]); // Parses optional product_id
            int bundleId = ir[3].isEmpty() ? 0 : Integer.parseInt(ir[3]); // Parses optional bundle_id
            itemsBySale.computeIfAbsent(saleId, k -> new ArrayList<>()).add(new SaleItem( // Adds mapped SaleItem to its sale's list
                Long.parseLong(ir[0]), // Parses sale_item_id
                saleId, // Sets parent sale_id
                productId, // Sets product_id
                bundleId, // Sets bundle_id
                ir[4], // Extracts item_name_snapshot
                Long.parseLong(ir[5]), // Parses price_centavos_snapshot
                Integer.parseInt(ir[6]), // Parses quantity
                Long.parseLong(ir[7]) // Parses subtotal_centavos
            ));
        }

        List<Sale> sales = new ArrayList<>(); // Initializes list of Sale models
        for (String[] sr : saleRows) { // Maps each sale header row to a Sale object
            long id = Long.parseLong(sr[0]); // Parses sale_id
            sales.add(new Sale( // Constructs Sale with its associated items
                id, // Sale ID
                Integer.parseInt(sr[1]), // Parses processed_by user ID
                Long.parseLong(sr[2]), // Parses total_centavos
                CsvStorage.parseNullableDateTime(sr[3]), // Parses nullable sale_date
                itemsBySale.getOrDefault(id, List.of()) // Attaches grouped SaleItems or empty list
            ));
        }
        Collections.reverse(sales); // Reverses list so newest sales appear first
        return sales; // Returns all sales
    }
}
