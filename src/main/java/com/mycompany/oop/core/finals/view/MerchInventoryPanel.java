/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.oop.core.finals.view;

import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.ProductSortField;
import com.mycompany.oop.core.finals.model.SortDirection;
import com.mycompany.oop.core.finals.model.StockMovement;
import com.mycompany.oop.core.finals.model.StockStatus;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.service.InventoryService;
import com.mycompany.oop.core.finals.service.ProductService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Purpose: Swing JFrame panel for the Merchandise Inventory module, providing product CRUD,
 * stock adjustment, search/filter/sort, audit log viewing, and inactive product management.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Inheritance: Extends javax.swing.JFrame to inherit top-level Swing window behavior.
 * - Encapsulation: Private session, service, and UI component fields hide internal state.
 * - Abstraction: Delegates product persistence, stock adjustment, and audit logging to
 *   ProductService and InventoryService, hiding CSV/DB operations from the UI.
 * - Composition / Aggregation: Has-a UserSession, AuthorizationService, ProductService,
 *   and InventoryService to fulfill inventory management workflows.
 * - Polymorphism (Method Overloading): Overloads the constructor with and without UserSession.
 * - Polymorphism (Method Overriding): Uses lambda expressions as ActionListener / MouseListener
 *   functional interface implementations.
 *
 * @author Admin
 */
public class MerchInventoryPanel extends javax.swing.JFrame { // [OOP: Inheritance] Extends javax.swing.JFrame to inherit top-level Swing window behavior
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MerchInventoryPanel.class.getName()); // [OOP: Encapsulation] Private class-level constant

    private UserSession session; // [OOP: Encapsulation / Composition] Private service or session reference
    private AuthorizationService authService; // [OOP: Encapsulation / Composition] Private service or session reference
    private ProductService productService; // [OOP: Encapsulation / Composition] Private service or session reference
    private InventoryService inventoryService; // [OOP: Encapsulation / Composition] Private service or session reference
    private final javax.swing.JButton btnAuditLog = new javax.swing.JButton("Audit Log"); // [OOP: Encapsulation / Composition] Private component or service field
    private final JComboBox<String> cmbStockFilter = new JComboBox<>(new String[]{"All Statuses", "IN STOCK", "LOW STOCK", "OUT OF STOCK"}); // [OOP: Encapsulation / Composition] Private component or service field
    private final JComboBox<String> cmbSortField = new JComboBox<>(new String[]{"Default Order", "Name", "Price", "Quantity"}); // [OOP: Encapsulation / Composition] Private component or service field
    private final JComboBox<String> cmbSortDir = new JComboBox<>(new String[]{"ASC", "DESC"}); // [OOP: Encapsulation / Composition] Private component or service field

    /**
     * Creates new form MerchInventoryPanel
     */
    public MerchInventoryPanel() { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for MerchInventoryPanel
        this(null); // Executes UI or application statement
    }

    public MerchInventoryPanel(UserSession session) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for MerchInventoryPanel
        initComponents(); // Initializes NetBeans-generated Swing components
        initBackend(session); // Initializes backend services, layout polish, and event listeners
    }

    private void initBackend(UserSession session) { // [OOP: Encapsulation] Private helper method initBackend encapsulating internal UI/business logic
        polishLayout(); // Applies custom layout styling and screen-fit adjustments
        this.session = session; // Assigns or updates variable/field value
        setupListeners(); // Wires action and interaction listeners for UI controls

        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        this.authService = new AuthorizationService(session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.productService = new ProductService(authService); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.inventoryService = new InventoryService(authService, session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic

        lblUsername.setText(session.getCurrentUser().getFullName()); // Sets display text on the UI component
        lblUsername1.setText(session.getCurrentUser().getRole().name()); // Sets display text on the UI component

        btnAddProduct.setEnabled(true); // Enables or disables user interaction on the component
        btnEdit.setEnabled(true); // Enables or disables user interaction on the component
        btnDeactivate.setEnabled(true); // Enables or disables user interaction on the component

        refreshData(); // Executes UI or application statement
    }

    private void setupListeners() { // [OOP: Encapsulation] Private helper method setupListeners encapsulating internal UI/business logic
        btnSearch.addActionListener(e -> searchProducts()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        txtSearch.addActionListener(e -> searchProducts()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        cmbStockFilter.addActionListener(e -> applyFiltersAndSort()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        cmbSortField.addActionListener(e -> applyFiltersAndSort()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        cmbSortDir.addActionListener(e -> applyFiltersAndSort()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnRefresh.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            txtSearch.setText(""); // Sets display text on the UI component
            cmbStockFilter.setSelectedIndex(0); // Executes UI or application statement
            cmbSortField.setSelectedIndex(0); // Executes UI or application statement
            cmbSortDir.setSelectedIndex(0); // Executes UI or application statement
            refreshData(); // Executes UI or application statement
        });
        btnAddProduct.addActionListener(e -> handleAddProduct()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnEdit.addActionListener(e -> handleEditProduct()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnAuditLog.addActionListener(e -> handleViewAllAuditLogs()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnMerchInventory.addActionListener(e -> refreshData()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnRentalService.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new RentalServicePanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });

        setupTableContextMenu(); // Executes UI or application statement
    }

    private void setupTableContextMenu() { // [OOP: Encapsulation] Private helper method setupTableContextMenu encapsulating internal UI/business logic
        JPopupMenu menu = new JPopupMenu(); // Instantiates object or helper structure

        JMenuItem miRestockOrRequest = new JMenuItem("Adjust Stock (+/-)"); // Instantiates object or helper structure
        miRestockOrRequest.addActionListener(e -> handleRestockOrRequest()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JMenuItem miMovements = new JMenuItem("View Stock Movement History"); // Instantiates object or helper structure
        miMovements.addActionListener(e -> handleViewStockMovements()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JMenuItem miReactivate = new JMenuItem("View / Reactivate Inactive Products"); // Instantiates object or helper structure
        miReactivate.addActionListener(e -> handleReactivateProducts()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        menu.add(miRestockOrRequest); // Adds child component or item to container/collection
        menu.add(miMovements); // Adds child component or item to container/collection
        menu.addSeparator(); // Executes UI or application statement
        menu.add(miReactivate); // Adds child component or item to container/collection

        tblProducts.addMouseListener(new MouseAdapter() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            private void maybeShowPopup(MouseEvent e) { // [OOP: Encapsulation] Private helper method maybeShowPopup encapsulating internal UI/business logic
                int row = tblProducts.rowAtPoint(e.getPoint()); // Assigns or updates variable/field value
                if (row >= 0) { // Conditional branch checking state or validation rule
                    tblProducts.setRowSelectionInterval(row, row); // Executes UI or application statement
                }
                if (e.isPopupTrigger()) { // Conditional branch checking state or validation rule
                    menu.show(e.getComponent(), e.getX(), e.getY()); // Executes UI or application statement
                }
            }

            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public void mousePressed(MouseEvent e) { // Public method mousePressed
                maybeShowPopup(e); // Executes UI or application statement
            }

            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public void mouseReleased(MouseEvent e) { // Public method mouseReleased
                maybeShowPopup(e); // Executes UI or application statement
            }

            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public void mouseClicked(MouseEvent e) { // Public method mouseClicked
                if (e.getClickCount() == 2 && tblProducts.getSelectedRow() >= 0) { // Conditional branch checking state or validation rule
                    handleViewStockMovements(); // Executes UI or application statement
                }
            }
        });
    }

    /**
     * Cleans up alignment and screen-fit without altering NetBeans' initComponents().
     */
    private void polishLayout() { // [OOP: Encapsulation] Private helper method polishLayout encapsulating internal UI/business logic
        jLabel2.setText(""); // Sets display text on the UI component

        // ── Sidebar ──────────────────────────────────────────────────────────
        javax.swing.GroupLayout sidebarLayout = new javax.swing.GroupLayout(pnlSidebar); // Instantiates Swing UI component
        pnlSidebar.removeAll(); // Executes UI or application statement
        pnlSidebar.setLayout(sidebarLayout); // Assigns layout manager to container

        javax.swing.border.Border navPadding = javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12); // Assigns or updates variable/field value
        btnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnDashboard.setBorder(navPadding); // Applies border styling or padding
        btnPromos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnPromos.setBorder(navPadding); // Applies border styling or padding
        btnRentalService.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRentalService.setBorder(navPadding); // Applies border styling or padding
        btnMerchInventory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnMerchInventory.setBorder(javax.swing.BorderFactory.createCompoundBorder( // Applies border styling or padding
            javax.swing.BorderFactory.createMatteBorder(0, 3, 0, 0, new java.awt.Color(192, 210, 224)), // Executes UI or application statement
            javax.swing.BorderFactory.createEmptyBorder(0, 9, 0, 12) // Executes UI or application statement
        ));
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnLogout.setBorder(navPadding); // Applies border styling or padding

        sidebarLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(sidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addGroup(sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 209, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnMerchInventory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnPromos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRentalService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16)) // Configures GroupLayout positioning and spacing
        );
        sidebarLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(sidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(24, 24, 24) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(48, 48, 48) // Configures GroupLayout positioning and spacing
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnMerchInventory, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRentalService, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(32, 32, 32)) // Configures GroupLayout positioning and spacing
        );

        // ── Summary cards ─────────────────────────────────────────────────────
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        // ── Table renderers ───────────────────────────────────────────────────
        // Center renderer (ID, Price, Qty, Threshold)
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer(); // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
        centerRenderer.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        // Left-padded renderer for Product Name
        javax.swing.table.DefaultTableCellRenderer nameRenderer = new javax.swing.table.DefaultTableCellRenderer() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public java.awt.Component getTableCellRendererComponent( // Executes UI or application statement
                    javax.swing.JTable table, Object value, boolean isSelected, // Executes UI or application statement
                    boolean hasFocus, int row, int column) { // Opens code block
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column); // Executes UI or application statement
                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)); // Executes UI or application statement
                setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Executes UI or application statement
                return this; // Returns result or exits current method
            }
        };

        // Colored stock status renderer
        javax.swing.table.DefaultTableCellRenderer statusRenderer = new javax.swing.table.DefaultTableCellRenderer() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public java.awt.Component getTableCellRendererComponent( // Executes UI or application statement
                    javax.swing.JTable table, Object value, boolean isSelected, // Executes UI or application statement
                    boolean hasFocus, int row, int column) { // Opens code block
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column); // Executes UI or application statement
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Executes UI or application statement
                if (!isSelected) { // Conditional branch checking state or validation rule
                    String v = value == null ? "" : value.toString(); // Assigns or updates variable/field value
                    if ("OUT OF STOCK".equals(v)) { // Conditional branch checking state or validation rule
                        setForeground(new java.awt.Color(200, 30, 30)); // Executes UI or application statement
                        setFont(getFont().deriveFont(java.awt.Font.BOLD)); // Executes UI or application statement
                    } else if ("LOW STOCK".equals(v)) { // Alternative conditional branch
                        setForeground(new java.awt.Color(190, 100, 0)); // Executes UI or application statement
                        setFont(getFont().deriveFont(java.awt.Font.BOLD)); // Executes UI or application statement
                    } else { // Fallback branch when prior conditions are false
                        setForeground(new java.awt.Color(0, 140, 60)); // Executes UI or application statement
                        setFont(getFont().deriveFont(java.awt.Font.BOLD)); // Executes UI or application statement
                    }
                } else { // Fallback branch when prior conditions are false
                    setForeground(table.getSelectionForeground()); // Executes UI or application statement
                    setFont(getFont().deriveFont(java.awt.Font.BOLD)); // Executes UI or application statement
                }
                return this; // Returns result or exits current method
            }
        };

        // Override Integer default renderer so numeric cols are centered, not right-aligned
        tblProducts.setDefaultRenderer(Integer.class, centerRenderer); // Executes UI or application statement
        tblProducts.setDefaultRenderer(Object.class, centerRenderer); // Executes UI or application statement

        tblProducts.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12)); // Configures component font family, style, and size
        tblProducts.setDefaultEditor(Object.class, null); // Executes UI or application statement
        tblProducts.setDefaultEditor(Integer.class, null); // Executes UI or application statement
        tblProducts.setDefaultEditor(String.class, null); // Executes UI or application statement

        // Per-column renderers (applied after setDefaultRenderer so they take priority)
        tblProducts.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);   // Product ID
        tblProducts.getColumnModel().getColumn(1).setCellRenderer(nameRenderer);     // Product Name
        tblProducts.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);   // Price
        tblProducts.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);   // Quantity
        tblProducts.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);   // Low Stock Threshold
        tblProducts.getColumnModel().getColumn(5).setCellRenderer(statusRenderer);   // Stock Status

        // Center all column headers
        javax.swing.table.JTableHeader header = tblProducts.getTableHeader(); // Assigns or updates variable/field value
        ((javax.swing.table.DefaultTableCellRenderer) header.getDefaultRenderer()) // Executes UI or application statement
            .setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        // Set preferred column widths (proportional, table auto-resizes)
        tblProducts.getColumnModel().getColumn(0).setPreferredWidth(80);   // Product ID
        tblProducts.getColumnModel().getColumn(1).setPreferredWidth(220);  // Product Name
        tblProducts.getColumnModel().getColumn(2).setPreferredWidth(110);  // Price
        tblProducts.getColumnModel().getColumn(3).setPreferredWidth(80);   // Quantity
        tblProducts.getColumnModel().getColumn(4).setPreferredWidth(140);  // Low Stock Threshold
        tblProducts.getColumnModel().getColumn(5).setPreferredWidth(110);  // Stock Status

        // ── Product Management toolbar: add Audit Log and Filter/Sort controls ──
        btnAuditLog.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color
        btnAuditLog.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.BOLD, 12)); // Configures component font family, style, and size
        btnAuditLog.setForeground(new java.awt.Color(9, 30, 57)); // Sets foreground text color
        btnAuditLog.setFocusPainted(false); // Configures Swing component paint behavior
        btnAuditLog.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback

        javax.swing.GroupLayout toolbarLayout = new javax.swing.GroupLayout(jPanel2); // Instantiates Swing UI component
        jPanel2.setLayout(toolbarLayout); // Assigns layout manager to container
        toolbarLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            toolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(toolbarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(19, 19, 19) // Configures GroupLayout positioning and spacing
                .addGroup(toolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductManagement, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(toolbarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(btnAddProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnDeactivate) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnRefresh) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnAuditLog)) // Configures GroupLayout positioning and spacing
                    .addGroup(toolbarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 480, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(cmbStockFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(cmbSortField, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(cmbSortDir, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addComponent(jScrollPane1)) // Configures GroupLayout positioning and spacing
                .addContainerGap(18, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        toolbarLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            toolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(toolbarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(19, 19, 19) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductManagement, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addGroup(toolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(cmbStockFilter, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(cmbSortField, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(cmbSortDir, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(toolbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnAddProduct) // Configures GroupLayout positioning and spacing
                    .addComponent(btnEdit) // Configures GroupLayout positioning and spacing
                    .addComponent(btnDeactivate) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRefresh) // Configures GroupLayout positioning and spacing
                    .addComponent(btnAuditLog)) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(24, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        // ── Scroll wrapper for smaller screens ────────────────────────────────
        javax.swing.JScrollPane mainScroll = new javax.swing.JScrollPane(pnlMain); // Instantiates Swing UI component
        mainScroll.setBorder(null); // Applies border styling or padding
        mainScroll.getVerticalScrollBar().setUnitIncrement(16); // Executes UI or application statement

        getContentPane().removeAll(); // Executes UI or application statement
        getContentPane().setLayout(new java.awt.BorderLayout()); // Assigns layout manager to container
        getContentPane().add(pnlSidebar, java.awt.BorderLayout.WEST); // Adds child component or item to container/collection
        getContentPane().add(mainScroll, java.awt.BorderLayout.CENTER); // Adds child component or item to container/collection

        java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize(); // Assigns or updates variable/field value
        int width = Math.min(1280, screen.width - 40); // Assigns or updates variable/field value
        int height = Math.min(800, screen.height - 60); // Assigns or updates variable/field value
        setSize(width, height); // Executes UI or application statement
        setLocationRelativeTo(null); // Positions window relative to parent or screen center
    }

    private void refreshData() { // [OOP: Encapsulation] Private helper method refreshData encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Product> products = productService.getAllProducts(); // Assigns or updates variable/field value
            populateTable(products); // Executes UI or application statement
            jLabel3.setText(String.valueOf(inventoryService.getTotalProductCount())); // Sets display text on the UI component
            jLabel9.setText(String.valueOf(inventoryService.getTotalStockUnits())); // Sets display text on the UI component
            jLabel11.setText(String.valueOf(inventoryService.getLowStockCount())); // Sets display text on the UI component
        } catch (SecurityException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void searchProducts() { // [OOP: Encapsulation] Private helper method searchProducts encapsulating internal UI/business logic
        applyFiltersAndSort(); // Executes UI or application statement
    }

    private void applyFiltersAndSort() { // [OOP: Encapsulation] Private helper method applyFiltersAndSort encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        String keyword = txtSearch.getText(); // Assigns or updates variable/field value
        boolean hasKeyword = keyword != null && !keyword.isBlank(); // Assigns or updates variable/field value

        StockStatus status = switch (cmbStockFilter.getSelectedIndex()) { // Dispatches branch based on value
            case 1 -> StockStatus.IN_STOCK; // Switch case branch
            case 2 -> StockStatus.LOW_STOCK; // Switch case branch
            case 3 -> StockStatus.OUT_OF_STOCK; // Switch case branch
            default -> null; // Switch case branch
        };

        ProductSortField sortField = switch (cmbSortField.getSelectedIndex()) { // Dispatches branch based on value
            case 1 -> ProductSortField.NAME; // Switch case branch
            case 2 -> ProductSortField.PRICE; // Switch case branch
            case 3 -> ProductSortField.QUANTITY; // Switch case branch
            default -> null; // Switch case branch
        };
        SortDirection sortDir = cmbSortDir.getSelectedIndex() == 1 ? SortDirection.DESCENDING : SortDirection.ASCENDING; // Assigns or updates variable/field value

        try { // Begins exception-handling block for service/database operations
            List<Product> results; // Executes UI or application statement
            if (hasKeyword && status != null) { // Conditional branch checking state or validation rule
                ProductSortField effectiveSort = sortField != null ? sortField : ProductSortField.NAME; // Assigns or updates variable/field value
                results = productService.searchFilterAndSortProducts(keyword, status, effectiveSort, sortDir); // Assigns or updates variable/field value
            } else if (hasKeyword) { // Alternative conditional branch
                results = productService.searchProducts(keyword); // Assigns or updates variable/field value
            } else if (status != null && sortField != null) { // Alternative conditional branch
                results = productService.getProductsByStockStatusSorted(status, sortField, sortDir); // Assigns or updates variable/field value
            } else if (status != null) { // Alternative conditional branch
                results = productService.getProductsByStockStatus(status); // Assigns or updates variable/field value
            } else if (sortField != null) { // Alternative conditional branch
                results = productService.getSortedProducts(sortField, sortDir); // Assigns or updates variable/field value
            } else { // Fallback branch when prior conditions are false
                results = productService.getAllProducts(); // Assigns or updates variable/field value
            }
            populateTable(results); // Executes UI or application statement
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void handleAddProduct() { // [OOP: Encapsulation] Private helper method handleAddProduct encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        JTextField nameField = new JTextField(); // Instantiates object or helper structure
        JTextField priceField = new JTextField(); // Instantiates object or helper structure
        JTextField qtyField = new JTextField("0"); // Instantiates object or helper structure
        JTextField thresholdField = new JTextField("5"); // Instantiates object or helper structure

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
        form.add(new JLabel("Product Name:")); // Adds child component or item to container/collection
        form.add(nameField); // Adds child component or item to container/collection
        form.add(new JLabel("Price (PHP):")); // Adds child component or item to container/collection
        form.add(priceField); // Adds child component or item to container/collection
        form.add(new JLabel("Initial Quantity:")); // Adds child component or item to container/collection
        form.add(qtyField); // Adds child component or item to container/collection
        form.add(new JLabel("Low Stock Threshold:")); // Adds child component or item to container/collection
        form.add(thresholdField); // Adds child component or item to container/collection

        int result = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
            this, form, "Add Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE // Executes UI or application statement
        );
        if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        try { // Begins exception-handling block for service/database operations
            int priceCentavos = (int) Math.round(Double.parseDouble(priceField.getText().trim()) * 100); // Assigns or updates variable/field value
            int quantity = Integer.parseInt(qtyField.getText().trim()); // Assigns or updates variable/field value
            int threshold = Integer.parseInt(thresholdField.getText().trim()); // Assigns or updates variable/field value

            inventoryService.addProductWithAudit(new Product(0, nameField.getText(), priceCentavos, quantity, threshold, true)); // Executes UI or application statement
            refreshData(); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Product added successfully!", "Merch Inventory", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (NumberFormatException nfe) { // Handles exception thrown within try block
            showError("Please enter valid numbers for price, quantity, and threshold."); // Executes UI or application statement
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void handleEditProduct() { // [OOP: Encapsulation] Private helper method handleEditProduct encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        Integer productId = getSelectedProductId(); // Assigns or updates variable/field value
        if (productId == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        try { // Begins exception-handling block for service/database operations
            Product existing = productService.getProductById(productId); // Assigns or updates variable/field value
            if (existing == null) { // Conditional branch checking state or validation rule
                showError("Selected product was not found."); // Executes UI or application statement
                return; // Exits method early
            }

            JTextField nameField = new JTextField(existing.getProductName()); // Instantiates object or helper structure
            JTextField priceField = new JTextField(String.format("%.2f", existing.getPriceCentavos() / 100.0)); // Instantiates object or helper structure
            JTextField thresholdField = new JTextField(String.valueOf(existing.getLowStockThreshold())); // Instantiates object or helper structure
            JTextField adjustField = new JTextField("0"); // Instantiates object or helper structure
            JTextField reasonField = new JTextField(); // Instantiates object or helper structure

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
            form.add(new JLabel("Product Name:")); // Adds child component or item to container/collection
            form.add(nameField); // Adds child component or item to container/collection
            form.add(new JLabel("Price (PHP):")); // Adds child component or item to container/collection
            form.add(priceField); // Adds child component or item to container/collection
            form.add(new JLabel("Low Stock Threshold:")); // Adds child component or item to container/collection
            form.add(thresholdField); // Adds child component or item to container/collection
            form.add(new JLabel("Adjust Stock (+/- Qty, e.g. 5 or -3):")); // Adds child component or item to container/collection
            form.add(adjustField); // Adds child component or item to container/collection
            form.add(new JLabel("Adjustment Reason (optional):")); // Adds child component or item to container/collection
            form.add(reasonField); // Adds child component or item to container/collection

            int result = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                this, form, "Edit Product #" + productId + " (Current Qty: " + existing.getQuantity() + ")", // Executes UI or application statement
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE // Executes UI or application statement
            );
            if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
                return; // Exits method early
            }

            int priceCentavos = (int) Math.round(Double.parseDouble(priceField.getText().trim()) * 100); // Assigns or updates variable/field value
            int threshold = Integer.parseInt(thresholdField.getText().trim()); // Assigns or updates variable/field value
            int adjustQty = Integer.parseInt(adjustField.getText().trim()); // Assigns or updates variable/field value

            productService.updateProduct(new Product( // Executes UI or application statement
                existing.getProductId(), // Executes UI or application statement
                nameField.getText(), // Executes UI or application statement
                priceCentavos, // Executes UI or application statement
                existing.getQuantity(), // Executes UI or application statement
                threshold, // Executes UI or application statement
                existing.isActive() // Executes UI or application statement
            ));
            if (adjustQty != 0) { // Conditional branch checking state or validation rule
                inventoryService.adjustStock(productId, adjustQty, reasonField.getText()); // Executes UI or application statement
            }
            refreshData(); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Product updated successfully!", "Merch Inventory", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (NumberFormatException nfe) { // Handles exception thrown within try block
            showError("Please enter valid numbers for price, threshold, and stock adjustment."); // Executes UI or application statement
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void handleRestockOrRequest() { // [OOP: Encapsulation] Private helper method handleRestockOrRequest encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        Integer productId = getSelectedProductId(); // Assigns or updates variable/field value
        if (productId == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        JTextField qtyField = new JTextField("1"); // Instantiates object or helper structure
        JTextField reasonField = new JTextField(); // Instantiates object or helper structure
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
        form.add(new JLabel("Adjust Qty (+ add / - subtract):")); // Adds child component or item to container/collection
        form.add(qtyField); // Adds child component or item to container/collection
        form.add(new JLabel("Reason (optional):")); // Adds child component or item to container/collection
        form.add(reasonField); // Adds child component or item to container/collection

        String title = "Adjust Stock — Product #" + productId; // Assigns or updates variable/field value
        int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE); // Displays a modal dialog prompt or notification to the user
        if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        try { // Begins exception-handling block for service/database operations
            int qty = Integer.parseInt(qtyField.getText().trim()); // Assigns or updates variable/field value
            inventoryService.adjustStock(productId, qty, reasonField.getText()); // Executes UI or application statement
            refreshData(); // Executes UI or application statement
            String verb = qty > 0 ? ("Added +" + qty) : ("Deducted " + qty); // Assigns or updates variable/field value
            JOptionPane.showMessageDialog(this, verb + " units.", "Stock Updated", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (NumberFormatException nfe) { // Handles exception thrown within try block
            showError("Quantity must be a valid integer."); // Executes UI or application statement
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void handleViewStockMovements() { // [OOP: Encapsulation] Private helper method handleViewStockMovements encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        Integer productId = getSelectedProductId(); // Assigns or updates variable/field value
        if (productId == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<StockMovement> movements = inventoryService.getMovementsByProductId(productId); // Assigns or updates variable/field value
            if (movements.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No stock movements recorded for Product #" + productId + ".", "Stock Movement History", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            DefaultTableModel model = new DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                new String[]{"ID", "Change", "Reason", "Ref ID", "User ID", "Timestamp"}, 0 // Executes UI or application statement
            ) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return false; // Returns result or exits current method
                }
            };
            for (StockMovement m : movements) { // Iterates over collection or index range
                model.addRow(new Object[]{ // Appends a data row to the table model
                    m.getMovementId(), // Executes UI or application statement
                    (m.getChangeAmount() > 0 ? "+" : "") + m.getChangeAmount(), // Executes UI or application statement
                    m.getReason(), // Executes UI or application statement
                    m.getReferenceId() == null ? "-" : m.getReferenceId(), // Executes UI or application statement
                    m.getCreatedBy(), // Executes UI or application statement
                    m.getCreatedAt() == null ? "-" : m.getCreatedAt().toString() // Executes UI or application statement
                });
            }
            JTable table = new JTable(model); // Instantiates object or helper structure
            JScrollPane scroll = new JScrollPane(table); // Instantiates object or helper structure
            scroll.setPreferredSize(new Dimension(640, 260)); // Configures component sizing constraints
            JOptionPane.showMessageDialog(this, scroll, "Stock Movements — Product #" + productId, JOptionPane.PLAIN_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void handleViewAllAuditLogs() { // [OOP: Encapsulation] Private helper method handleViewAllAuditLogs encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<StockMovement> movements = inventoryService.getAllMovements(); // Assigns or updates variable/field value
            if (movements.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No audit movements recorded yet.", "Inventory Audit Log", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            DefaultTableModel model = new DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                new String[]{"Move ID", "Product ID", "Change", "Reason", "Ref ID", "User ID", "Timestamp"}, 0 // Executes UI or application statement
            ) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return false; // Returns result or exits current method
                }
            };
            for (StockMovement m : movements) { // Iterates over collection or index range
                model.addRow(new Object[]{ // Appends a data row to the table model
                    m.getMovementId(), // Executes UI or application statement
                    m.getProductId(), // Executes UI or application statement
                    (m.getChangeAmount() > 0 ? "+" : "") + m.getChangeAmount(), // Executes UI or application statement
                    m.getReason(), // Executes UI or application statement
                    m.getReferenceId() == null ? "-" : m.getReferenceId(), // Executes UI or application statement
                    m.getCreatedBy(), // Executes UI or application statement
                    m.getCreatedAt() == null ? "-" : m.getCreatedAt().toString() // Executes UI or application statement
                });
            }
            JTable table = new JTable(model); // Instantiates object or helper structure
            table.setRowHeight(26); // Configures JTable display and selection properties
            JScrollPane scroll = new JScrollPane(table); // Instantiates object or helper structure
            scroll.setPreferredSize(new Dimension(720, 340)); // Configures component sizing constraints
            JOptionPane.showMessageDialog(this, scroll, "Inventory Audit Log (All Stock Movements)", JOptionPane.PLAIN_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SecurityException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void handleReactivateProducts() { // [OOP: Encapsulation] Private helper method handleReactivateProducts encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Product> inactive = productService.getInactiveProducts(); // Assigns or updates variable/field value
            if (inactive.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "There are no inactive products.", "Inactive Products", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            String[] choices = new String[inactive.size()]; // Instantiates object or helper structure
            for (int i = 0; i < inactive.size(); i++) { // Iterates over collection or index range
                Product p = inactive.get(i); // Assigns or updates variable/field value
                choices[i] = "#" + p.getProductId() + " — " + p.getProductName() + " (Qty: " + p.getQuantity() + ")"; // Assigns or updates variable/field value
            }
            Object selected = JOptionPane.showInputDialog( // Displays a modal dialog prompt or notification to the user
                this, // Executes UI or application statement
                "Select a product to reactivate:", // Executes UI or application statement
                "Reactivate Product", // Executes UI or application statement
                JOptionPane.PLAIN_MESSAGE, // Executes UI or application statement
                null, // Executes UI or application statement
                choices, // Executes UI or application statement
                choices[0] // Executes UI or application statement
            );
            if (selected == null) { // Conditional branch checking state or validation rule
                return; // Exits method early
            }
            String selStr = selected.toString(); // Assigns or updates variable/field value
            int id = Integer.parseInt(selStr.substring(1, selStr.indexOf(" "))); // Assigns or updates variable/field value
            inventoryService.reactivateProductWithAudit(id); // Executes UI or application statement
            refreshData(); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Product #" + id + " reactivated.", "Reactivate", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void populateTable(List<Product> products) { // [OOP: Encapsulation] Private helper method populateTable encapsulating internal UI/business logic
        DefaultTableModel model = (DefaultTableModel) tblProducts.getModel(); // Assigns or updates variable/field value
        model.setRowCount(0); // Clears existing rows from the table model
        for (Product p : products) { // Iterates over collection or index range
            model.addRow(new Object[]{ // Appends a data row to the table model
                p.getProductId(), // Executes UI or application statement
                p.getProductName(), // Executes UI or application statement
                String.format("PHP %,.2f", p.getPriceCentavos() / 100.0), // Executes UI or application statement
                p.getQuantity(), // Executes UI or application statement
                p.getLowStockThreshold(), // Executes UI or application statement
                computeStockStatus(p) // Executes UI or application statement
            });
        }
    }

    private String computeStockStatus(Product p) { // [OOP: Encapsulation] Private helper method computeStockStatus encapsulating internal UI/business logic
        if (p.getQuantity() <= 0) { // Conditional branch checking state or validation rule
            return "OUT OF STOCK"; // Returns result or exits current method
        }
        if (p.getQuantity() <= p.getLowStockThreshold()) { // Conditional branch checking state or validation rule
            return "LOW STOCK"; // Returns result or exits current method
        }
        return "IN STOCK"; // Returns result or exits current method
    }

    private Integer getSelectedProductId() { // [OOP: Encapsulation] Private helper method getSelectedProductId encapsulating internal UI/business logic
        int row = tblProducts.getSelectedRow(); // Assigns or updates variable/field value
        if (row < 0) { // Conditional branch checking state or validation rule
            showError("Please select a product row first."); // Executes UI or application statement
            return null; // Returns result or exits current method
        }
        Object val = tblProducts.getValueAt(row, 0); // Assigns or updates variable/field value
        if (val instanceof Number) { // Conditional branch checking state or validation rule
            return ((Number) val).intValue(); // Returns result or exits current method
        }
        showError("Invalid product row selected."); // Executes UI or application statement
        return null; // Returns result or exits current method
    }

    private boolean ensureConnected() { // [OOP: Encapsulation] Private helper method ensureConnected encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || productService == null) { // Conditional branch checking state or validation rule
            showError("No active user session. Open this screen with a logged-in UserSession."); // Executes UI or application statement
            return false; // Returns result or exits current method
        }
        return true; // Returns result or exits current method
    }

    private void showError(String message) { // [OOP: Encapsulation] Private helper method showError encapsulating internal UI/business logic
        JOptionPane.showMessageDialog(this, message, "Merch Inventory", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked") // Suppresses compiler warnings for NetBeans-generated Swing code
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() { // [OOP: Encapsulation] Private helper method initComponents encapsulating internal UI/business logic

        jPanel1 = new javax.swing.JPanel(); // Instantiates Swing UI component
        pnlSidebar = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        btnDashboard = new javax.swing.JButton(); // Instantiates Swing UI component
        btnMerchInventory = new javax.swing.JButton(); // Instantiates Swing UI component
        btnPromos = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRentalService = new javax.swing.JButton(); // Instantiates Swing UI component
        btnSettings = new javax.swing.JButton(); // Instantiates Swing UI component
        btnLogout = new javax.swing.JButton(); // Instantiates Swing UI component
        pnlMain = new javax.swing.JPanel(); // Instantiates Swing UI component
        pnlHeader = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblPageTitle = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblPageTitleDescription = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblUsername = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblUsername1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        pnlTotalProducts = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel6 = new javax.swing.JLabel(); // Instantiates Swing UI component
        pnlTotalStock = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel9 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel10 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel2 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblProductManagement = new javax.swing.JLabel(); // Instantiates Swing UI component
        txtSearch = new javax.swing.JTextField(); // Instantiates Swing UI component
        btnSearch = new javax.swing.JButton(); // Instantiates Swing UI component
        btnAddProduct = new javax.swing.JButton(); // Instantiates Swing UI component
        btnEdit = new javax.swing.JButton(); // Instantiates Swing UI component
        btnDeactivate = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRefresh = new javax.swing.JButton(); // Instantiates Swing UI component
        jScrollPane1 = new javax.swing.JScrollPane(); // Instantiates Swing UI component
        tblProducts = new javax.swing.JTable(); // Instantiates Swing UI component
        pnlLowStock = new javax.swing.JPanel(); // Instantiates Swing UI component
        ;
        jLabel11 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel12 = new javax.swing.JLabel(); // Instantiates Swing UI component

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1); // Instantiates Swing UI component
        jPanel1.setLayout(jPanel1Layout); // Assigns layout manager to container
        jPanel1Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGap(0, 100, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );
        jPanel1Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGap(0, 100, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE); // Configures window close behavior

        pnlSidebar.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEtchedBorder(null, java.awt.Color.lightGray)); // Applies border styling or padding
        pnlSidebar.setForeground(new java.awt.Color(160, 160, 160)); // Sets foreground text color
        pnlSidebar.setPreferredSize(new java.awt.Dimension(245, 800)); // Configures component sizing constraints

        jLabel1.setFont(new java.awt.Font("Segoe UI Historic", 3, 36)); // NOI18N - Configures component font family, style, and size
        jLabel1.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/com/mycompany/oop/core/finals/view/logo.png"))); // NOI18N - Executes UI or application statement

        btnDashboard.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnDashboard.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnDashboard.setText("DASHBOARD"); // Sets display text on the UI component
        btnDashboard.setBorder(null); // Applies border styling or padding
        btnDashboard.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnDashboard.addActionListener(this::btnDashboardActionPerformed); // Registers an ActionListener callback on the UI control

        btnMerchInventory.setBackground(new java.awt.Color(11, 52, 90)); // Sets background fill color
        btnMerchInventory.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnMerchInventory.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        btnMerchInventory.setText("MERCH INVENTORY"); // Sets display text on the UI component
        btnMerchInventory.setBorder(javax.swing.BorderFactory.createEtchedBorder()); // Applies border styling or padding
        btnMerchInventory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment

        btnPromos.setBackground(new java.awt.Color(160, 160, 160)); // Sets background fill color
        btnPromos.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnPromos.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnPromos.setText("PROMOS"); // Sets display text on the UI component
        btnPromos.setBorder(null); // Applies border styling or padding
        btnPromos.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnPromos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnPromos.addActionListener(this::btnPromosActionPerformed); // Registers an ActionListener callback on the UI control

        btnRentalService.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnRentalService.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnRentalService.setText("RENTAL SERVICE"); // Sets display text on the UI component
        btnRentalService.setBorder(null); // Applies border styling or padding
        btnRentalService.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRentalService.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment

        btnSettings.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnSettings.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnSettings.setText("Settings"); // Sets display text on the UI component
        btnSettings.setBorder(null); // Applies border styling or padding
        btnSettings.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnSettings.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnSettings.addActionListener(this::btnSettingsActionPerformed); // Registers an ActionListener callback on the UI control

        btnLogout.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        btnLogout.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        btnLogout.setText("Log Out"); // Sets display text on the UI component
        btnLogout.setBorder(null); // Applies border styling or padding
        btnLogout.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnLogout.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment
        btnLogout.addActionListener(this::btnLogoutActionPerformed); // Registers an ActionListener callback on the UI control

        javax.swing.GroupLayout pnlSidebarLayout = new javax.swing.GroupLayout(pnlSidebar); // Instantiates Swing UI component
        pnlSidebar.setLayout(pnlSidebarLayout); // Assigns layout manager to container
        pnlSidebarLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(34, 34, 34) // Configures GroupLayout positioning and spacing
                .addComponent(btnSettings, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(30, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
            .addGroup(pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(14, 14, 14) // Configures GroupLayout positioning and spacing
                .addGroup(pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(btnDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRentalService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnMerchInventory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(30, 30, 30) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addContainerGap()))) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(55, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGroup(pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(51, 51, 51)) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(btnPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(59, 59, 59)))) // Configures GroupLayout positioning and spacing
        );
        pnlSidebarLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlSidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(24, 24, 24) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(84, 84, 84) // Configures GroupLayout positioning and spacing
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnMerchInventory, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRentalService, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnSettings, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(51, 51, 51)) // Configures GroupLayout positioning and spacing
        );

        pnlMain.setBackground(new java.awt.Color(245, 245, 245)); // Sets background fill color
        pnlMain.setPreferredSize(new java.awt.Dimension(1035, 800)); // Configures component sizing constraints

        pnlHeader.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color
        pnlHeader.setPreferredSize(new java.awt.Dimension(1035, 130)); // Configures component sizing constraints

        lblPageTitle.setBackground(new java.awt.Color(245, 245, 245)); // Sets background fill color
        lblPageTitle.setFont(new java.awt.Font("Agency FB", 1, 50)); // NOI18N - Configures component font family, style, and size
        lblPageTitle.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblPageTitle.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        lblPageTitle.setText("Merch Inventory"); // Sets display text on the UI component
        lblPageTitle.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        lblPageTitle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0)); // Applies border styling or padding
        lblPageTitle.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        lblPageTitle.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        lblPageTitleDescription.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblPageTitleDescription.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblPageTitleDescription.setText("Manage your organization's merchandise and stocks"); // Sets display text on the UI component
        lblPageTitleDescription.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment

        jLabel2.setText("jLabel2"); // Sets display text on the UI component

        lblUsername.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        lblUsername.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblUsername.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblUsername.setText("Elijah Gideon Yanto"); // Sets display text on the UI component
        lblUsername.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        lblUsername1.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        lblUsername1.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblUsername1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblUsername1.setText("Technicals"); // Sets display text on the UI component
        lblUsername1.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader); // Instantiates Swing UI component
        pnlHeader.setLayout(pnlHeaderLayout); // Assigns layout manager to container
        pnlHeaderLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(lblPageTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblPageTitleDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 357, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(483, 483, 483) // Configures GroupLayout positioning and spacing
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addComponent(lblUsername, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addGap(36, 36, 36))) // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(lblUsername1, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addContainerGap()))) // Configures GroupLayout positioning and spacing
        );
        pnlHeaderLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(20, 20, 20) // Configures GroupLayout positioning and spacing
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lblUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lblUsername1, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlHeaderLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(lblPageTitle) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lblPageTitleDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(12, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        pnlTotalProducts.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color
        pnlTotalProducts.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        pnlTotalProducts.setPreferredSize(new java.awt.Dimension(300, 100)); // Configures component sizing constraints

        jLabel3.setFont(new java.awt.Font("Segoe UI Historic", 1, 52)); // NOI18N - Configures component font family, style, and size
        jLabel3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jLabel3.setText("18"); // Sets display text on the UI component

        jLabel6.setFont(new java.awt.Font("Segoe UI Historic", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel6.setForeground(new java.awt.Color(9, 30, 57)); // Sets foreground text color
        jLabel6.setText("Total Products"); // Sets display text on the UI component

        javax.swing.GroupLayout pnlTotalProductsLayout = new javax.swing.GroupLayout(pnlTotalProducts); // Instantiates Swing UI component
        pnlTotalProducts.setLayout(pnlTotalProductsLayout); // Assigns layout manager to container
        pnlTotalProductsLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            pnlTotalProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlTotalProductsLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(22, 22, 22) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel6) // Configures GroupLayout positioning and spacing
                .addContainerGap(62, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        pnlTotalProductsLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            pnlTotalProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlTotalProductsLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGroup(pnlTotalProductsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlTotalProductsLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addContainerGap() // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlTotalProductsLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(14, 14, 14) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(22, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        pnlTotalStock.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color
        pnlTotalStock.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        pnlTotalStock.setPreferredSize(new java.awt.Dimension(300, 100)); // Configures component sizing constraints

        jLabel9.setFont(new java.awt.Font("Segoe UI Historic", 1, 52)); // NOI18N - Configures component font family, style, and size
        jLabel9.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jLabel9.setText("127"); // Sets display text on the UI component

        jLabel10.setBackground(new java.awt.Color(222, 239, 255)); // Sets background fill color
        jLabel10.setFont(new java.awt.Font("Segoe UI Historic", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel10.setForeground(new java.awt.Color(9, 30, 57)); // Sets foreground text color
        jLabel10.setText("Total Stocks"); // Sets display text on the UI component

        javax.swing.GroupLayout pnlTotalStockLayout = new javax.swing.GroupLayout(pnlTotalStock); // Instantiates Swing UI component
        pnlTotalStock.setLayout(pnlTotalStockLayout); // Assigns layout manager to container
        pnlTotalStockLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            pnlTotalStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlTotalStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(22, 22, 22) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel9) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel10) // Configures GroupLayout positioning and spacing
                .addContainerGap(67, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        pnlTotalStockLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            pnlTotalStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlTotalStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGroup(pnlTotalStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlTotalStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addContainerGap() // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlTotalStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(22, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel2.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        lblProductManagement.setFont(new java.awt.Font("Segoe UI Historic", 1, 24)); // NOI18N - Configures component font family, style, and size
        lblProductManagement.setForeground(new java.awt.Color(30, 30, 30)); // Sets foreground text color
        lblProductManagement.setText("Product Management"); // Sets display text on the UI component

        txtSearch.setBackground(new java.awt.Color(245, 245, 245)); // Sets background fill color

        btnSearch.setBackground(new java.awt.Color(163, 190, 211)); // Sets background fill color
        btnSearch.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnSearch.setForeground(new java.awt.Color(76, 129, 163)); // Sets foreground text color
        btnSearch.setText("Search"); // Sets display text on the UI component

        btnAddProduct.setBackground(new java.awt.Color(218, 245, 228)); // Sets background fill color
        btnAddProduct.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnAddProduct.setForeground(new java.awt.Color(13, 13, 13)); // Sets foreground text color
        btnAddProduct.setText("+ Add Product"); // Sets display text on the UI component

        btnEdit.setBackground(new java.awt.Color(222, 239, 255)); // Sets background fill color
        btnEdit.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnEdit.setForeground(new java.awt.Color(2, 133, 255)); // Sets foreground text color
        btnEdit.setText("Edit"); // Sets display text on the UI component

        btnDeactivate.setBackground(new java.awt.Color(254, 225, 224)); // Sets background fill color
        btnDeactivate.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnDeactivate.setForeground(new java.awt.Color(224, 46, 42)); // Sets foreground text color
        btnDeactivate.setText("Deactivate"); // Sets display text on the UI component
        btnDeactivate.addActionListener(this::btnDeactivateActionPerformed); // Registers an ActionListener callback on the UI control

        btnRefresh.setBackground(new java.awt.Color(242, 242, 242)); // Sets background fill color
        btnRefresh.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRefresh.setForeground(new java.awt.Color(13, 13, 20)); // Sets foreground text color
        btnRefresh.setText("Refresh"); // Sets display text on the UI component
        btnRefresh.setHorizontalAlignment(javax.swing.SwingConstants.LEADING); // Configures component content alignment

        jScrollPane1.setBorder(null); // Applies border styling or padding

        tblProducts.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        tblProducts.setForeground(new java.awt.Color(30, 30, 30)); // Sets foreground text color
        tblProducts.setModel(new javax.swing.table.DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
            new Object [][] { // Opens code block
                {null, null, null, null, null, null}, // Executes UI or application statement
                {null, null, null, null, null, null}, // Executes UI or application statement
                {null, null, null, null, null, null}, // Executes UI or application statement
                {null, null, null, null, null, null} // Executes UI or application statement
            },
            new String [] { // Opens code block
                "Product ID", "Product Name", "Price", "Quantity", "Low Stock Threshold", "Stock Status" // Executes UI or application statement
            }
        ) { // Opens code block
            Class[] types = new Class [] { // Instantiates object or helper structure
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class // Executes UI or application statement
            };

            public Class getColumnClass(int columnIndex) { // Public method getColumnClass
                return types [columnIndex]; // Returns result or exits current method
            }
        });
        tblProducts.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS); // Configures JTable display and selection properties
        tblProducts.setGridColor(new java.awt.Color(224, 230, 235)); // Configures JTable display and selection properties
        tblProducts.setRowHeight(36); // Configures JTable display and selection properties
        tblProducts.setSelectionBackground(new java.awt.Color(205, 235, 250)); // Configures JTable display and selection properties
        tblProducts.setSelectionForeground(new java.awt.Color(23, 59, 86)); // Configures JTable display and selection properties
        tblProducts.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION); // Configures JTable display and selection properties
        tblProducts.setShowVerticalLines(true); // Configures JTable display and selection properties
        jScrollPane1.setViewportView(tblProducts); // Attaches component inside the JScrollPane viewport

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2); // Instantiates Swing UI component
        jPanel2.setLayout(jPanel2Layout); // Assigns layout manager to container
        jPanel2Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(19, 19, 19) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductManagement, javax.swing.GroupLayout.PREFERRED_SIZE, 396, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(btnAddProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnDeactivate) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnRefresh)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 831, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addComponent(jScrollPane1)) // Configures GroupLayout positioning and spacing
                .addContainerGap(18, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel2Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(19, 19, 19) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductManagement, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnAddProduct) // Configures GroupLayout positioning and spacing
                    .addComponent(btnEdit) // Configures GroupLayout positioning and spacing
                    .addComponent(btnDeactivate) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRefresh)) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(24, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        pnlLowStock.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color
        pnlLowStock.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        pnlLowStock.setPreferredSize(new java.awt.Dimension(300, 100)); // Configures component sizing constraints

        jLabel11.setFont(new java.awt.Font("Segoe UI Historic", 1, 52)); // NOI18N - Configures component font family, style, and size
        jLabel11.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jLabel11.setText("8"); // Sets display text on the UI component

        jLabel12.setBackground(new java.awt.Color(222, 239, 255)); // Sets background fill color
        jLabel12.setFont(new java.awt.Font("Segoe UI Historic", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel12.setForeground(new java.awt.Color(9, 30, 57)); // Sets foreground text color
        jLabel12.setText("Low Stocks"); // Sets display text on the UI component

        javax.swing.GroupLayout pnlLowStockLayout = new javax.swing.GroupLayout(pnlLowStock); // Instantiates Swing UI component
        pnlLowStock.setLayout(pnlLowStockLayout); // Assigns layout manager to container
        pnlLowStockLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlLowStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(33, 33, 33) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel11) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel12) // Configures GroupLayout positioning and spacing
                .addContainerGap(124, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        pnlLowStockLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlLowStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(pnlLowStockLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlLowStockLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(8, 8, 8) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(22, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout pnlMainLayout = new javax.swing.GroupLayout(pnlMain); // Instantiates Swing UI component
        pnlMain.setLayout(pnlMainLayout); // Assigns layout manager to container
        pnlMainLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlMainLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(pnlMainLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(20, 20, 20) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
            .addGroup(pnlMainLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(pnlTotalProducts, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(30, 30, 30) // Configures GroupLayout positioning and spacing
                .addComponent(pnlTotalStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(30, 30, 30) // Configures GroupLayout positioning and spacing
                .addComponent(pnlLowStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(48, 48, 48)) // Configures GroupLayout positioning and spacing
        );
        pnlMainLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(pnlMainLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15) // Configures GroupLayout positioning and spacing
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(pnlTotalStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(pnlLowStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(pnlTotalProducts, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(31, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane()); // Instantiates Swing UI component
        getContentPane().setLayout(layout); // Assigns layout manager to container
        layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(pnlSidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(0, 0, 0) // Configures GroupLayout positioning and spacing
                .addComponent(pnlMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(0, 0, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addComponent(pnlSidebar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
            .addGroup(layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(pnlMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(0, 0, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        pack(); // Sizes window to fit preferred component dimensions
    }// </editor-fold>//GEN-END:initComponents

    private void btnSettingsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSettingsActionPerformed - [OOP: Encapsulation] Private helper method btnSettingsActionPerformed encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "No active user session.", "Settings", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        UserRole role = session.getCurrentUser().getRole(); // Assigns or updates variable/field value
        boolean isAdmin = (role == UserRole.CHAIRPERSON || role == UserRole.BUSINESS_MANAGER); // Assigns or updates variable/field value
        String info = "User: " + session.getCurrentUser().getFullName() // Executes UI or application statement
            + "\nUsername: " + session.getCurrentUser().getUsername() // Executes UI or application statement
            + "\nRole: " + role.name() // Executes UI or application statement
            + "\nAccess Level: " + (isAdmin ? "Admin (Full Inventory & Approval Access)" : "Staff (View, Search, Sales, Request)") // Executes UI or application statement
            + "\nDatabase: Supabase PostgreSQL (Connected)"; // Executes UI or application statement

        if (role == UserRole.CHAIRPERSON) { // Conditional branch checking state or validation rule
            Object[] options = {"Create New Account", "Close"}; // Assigns or updates variable/field value
            int choice = JOptionPane.showOptionDialog( // Displays a modal dialog prompt or notification to the user
                this, info, "Account & System Info", // Executes UI or application statement
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, // Executes UI or application statement
                null, options, options[1] // Executes UI or application statement
            );
            if (choice == 0) { // Conditional branch checking state or validation rule
                handleCreateUserAccount(); // Executes UI or application statement
            }
        } else { // Fallback branch when prior conditions are false
            JOptionPane.showMessageDialog(this, info, "Account & System Info", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }//GEN-LAST:event_btnSettingsActionPerformed - Executes UI or application statement

    private void handleCreateUserAccount() { // [OOP: Encapsulation] Private helper method handleCreateUserAccount encapsulating internal UI/business logic
        JTextField usernameField = new JTextField(); // Instantiates object or helper structure
        JTextField fullNameField = new JTextField(); // Instantiates object or helper structure
        JPasswordField passwordField = new JPasswordField(); // Instantiates object or helper structure
        JComboBox<UserRole> roleBox = new JComboBox<>(new UserRole[]{UserRole.CHAIRPERSON, UserRole.BUSINESS_MANAGER}); // Instantiates object or helper structure

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
        form.add(new JLabel("Username:")); // Adds child component or item to container/collection
        form.add(usernameField); // Adds child component or item to container/collection
        form.add(new JLabel("Full Name:")); // Adds child component or item to container/collection
        form.add(fullNameField); // Adds child component or item to container/collection
        form.add(new JLabel("Password (min 8 chars):")); // Adds child component or item to container/collection
        form.add(passwordField); // Adds child component or item to container/collection
        form.add(new JLabel("Role:")); // Adds child component or item to container/collection
        form.add(roleBox); // Adds child component or item to container/collection

        int result = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
            this, form, "Create User Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE // Executes UI or application statement
        );
        if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        try { // Begins exception-handling block for service/database operations
            AuthService authService = new AuthService(session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
            authService.createUser( // Executes UI or application statement
                usernameField.getText(), // Executes UI or application statement
                fullNameField.getText(), // Executes UI or application statement
                new String(passwordField.getPassword()), // Executes UI or application statement
                (UserRole) roleBox.getSelectedItem() // Executes UI or application statement
            );
            JOptionPane.showMessageDialog(this, "Account created successfully!", "User Management", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (Exception ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed - [OOP: Encapsulation] Private helper method btnLogoutActionPerformed encapsulating internal UI/business logic
        int confirm = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
            this, // Executes UI or application statement
            "Are you sure you want to log out?", // Executes UI or application statement
            "Log Out", // Executes UI or application statement
            JOptionPane.YES_NO_OPTION // Executes UI or application statement
        );
        if (confirm != JOptionPane.YES_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        if (session != null) { // Conditional branch checking state or validation rule
            session.endSession(); // Executes UI or application statement
        }
        new LoginFrame().setVisible(true); // [OOP: Composition] Opens target application frame
        this.dispose(); // Closes and disposes the current frame
    }//GEN-LAST:event_btnLogoutActionPerformed - Executes UI or application statement

    private void btnPromosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPromosActionPerformed - [OOP: Encapsulation] Private helper method btnPromosActionPerformed encapsulating internal UI/business logic
        new PromosPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
        this.dispose(); // Closes and disposes the current frame
    }//GEN-LAST:event_btnPromosActionPerformed - Executes UI or application statement

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDashboardActionPerformed - [OOP: Encapsulation] Private helper method btnDashboardActionPerformed encapsulating internal UI/business logic
        new DashboardPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
        this.dispose(); // Closes and disposes the current frame
    }//GEN-LAST:event_btnDashboardActionPerformed - Executes UI or application statement

    private void btnDeactivateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeactivateActionPerformed - [OOP: Encapsulation] Private helper method btnDeactivateActionPerformed encapsulating internal UI/business logic
        if (!ensureConnected()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        Integer productId = getSelectedProductId(); // Assigns or updates variable/field value
        if (productId == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        int confirm = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
            this, // Executes UI or application statement
            "Deactivate product #" + productId + "?", // Executes UI or application statement
            "Confirm Deactivate", // Executes UI or application statement
            JOptionPane.YES_NO_OPTION // Executes UI or application statement
        );
        if (confirm != JOptionPane.YES_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            inventoryService.deactivateProductWithAudit(productId); // Executes UI or application statement
            refreshData(); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Product #" + productId + " deactivated.", "Merch Inventory", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            showError(ex.getMessage()); // Executes UI or application statement
        }
    }//GEN-LAST:event_btnDeactivateActionPerformed - Executes UI or application statement

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) { // Public method main
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try { // Begins exception-handling block for service/database operations
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) { // Iterates over collection or index range
                if ("Nimbus".equals(info.getName())) { // Conditional branch checking state or validation rule
                    javax.swing.UIManager.setLookAndFeel(info.getClassName()); // Executes UI or application statement
                    break; // Executes UI or application statement
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) { // Handles exception thrown within try block
            logger.log(java.util.logging.Level.SEVERE, null, ex); // Executes UI or application statement
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MerchInventoryPanel().setVisible(true)); // [OOP: Composition] Opens target application frame
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddProduct; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnDashboard; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnDeactivate; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnEdit; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnLogout; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnMerchInventory; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRefresh; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRentalService; // [OOP: Encapsulation / Composition] Private service or session reference
    private javax.swing.JButton btnSearch; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnSettings; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel11; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel12; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JScrollPane jScrollPane1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblPageTitle; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblPageTitleDescription; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductManagement; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblUsername; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblUsername1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel pnlHeader; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel pnlLowStock; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel pnlMain; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel pnlSidebar; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel pnlTotalProducts; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel pnlTotalStock; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTable tblProducts; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtSearch; // [OOP: Encapsulation] Private instance field hidden from external classes
    // End of variables declaration//GEN-END:variables
}
