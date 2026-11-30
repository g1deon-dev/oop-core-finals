/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.oop.core.finals.view;

import com.mycompany.oop.core.finals.model.Rental;
import com.mycompany.oop.core.finals.model.RentalItem;
import com.mycompany.oop.core.finals.model.RentalPayment;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.RentalPaymentService;
import com.mycompany.oop.core.finals.service.RentalService;

import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.table.DefaultTableModel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Purpose: Secondary Rental Service Swing JFrame panel for viewing all rental records,
 * updating rental statuses (Reserved → Ongoing → Returned / Cancelled), recording actual
 * return dates, managing cancellation requests, and viewing payment details per rental.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Inheritance: Extends javax.swing.JFrame to inherit top-level Swing window behavior.
 * - Encapsulation: Private session, service, and table model fields protect internal state.
 * - Abstraction: Delegates rental status transitions and payment operations to RentalService
 *   and RentalPaymentService, hiding domain logic and CSV/DB operations.
 * - Composition / Aggregation: Has-a UserSession, RentalService, and RentalPaymentService.
 * - Polymorphism (Method Overloading): Overloads the constructor with and without UserSession.
 * - Polymorphism (Method Overriding): Uses MouseAdapter to override mouseClicked for context menus.
 * - Polymorphism (Lambda / Functional Interface): Uses lambda expressions as ActionListener
 *   implementations for context menu items.
 *
 * @author Admin
 */
public class RentalServicePanel2 extends javax.swing.JFrame { // [OOP: Inheritance] Extends javax.swing.JFrame to inherit top-level Swing window behavior
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RentalServicePanel2.class.getName()); // [OOP: Encapsulation] Private class-level constant
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"); // [OOP: Encapsulation] Private class-level constant

    private UserSession session; // [OOP: Encapsulation / Composition] Private service or session reference
    private RentalService rentalService; // [OOP: Encapsulation / Composition] Private service or session reference
    private RentalPaymentService paymentService; // [OOP: Encapsulation / Composition] Private service or session reference

    /**
     * Creates new form RentalServicePanel2
     */
    public RentalServicePanel2() { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for RentalServicePanel2
        this(null); // Executes UI or application statement
    }

    public RentalServicePanel2(UserSession session) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for RentalServicePanel2
        initComponents(); // Initializes NetBeans-generated Swing components
        initBackend(session); // Initializes backend services, layout polish, and event listeners
    }

    private void initBackend(UserSession session) { // [OOP: Encapsulation] Private helper method initBackend encapsulating internal UI/business logic
        this.session = session; // Assigns or updates variable/field value
        this.rentalService = new RentalService(); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.paymentService = new RentalPaymentService(); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic

        polishLayout(); // Applies custom layout styling and screen-fit adjustments
        setupListeners(); // Wires action and interaction listeners for UI controls

        if (session != null && session.isLoggedIn()) { // Conditional branch checking state or validation rule
            jLabel2.setText(session.getCurrentUser().getFullName()); // Sets display text on the UI component
            jLabel1.setText(session.getCurrentUser().getRole().name()); // Sets display text on the UI component
            loadRentals(null, false); // Executes UI or application statement
        }
    }

    private void polishLayout() { // [OOP: Encapsulation] Private helper method polishLayout encapsulating internal UI/business logic
        jPanel4.setVisible(false); // Updates window or component visibility

        javax.swing.border.Border navPadding = javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12); // Assigns or updates variable/field value

        btnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnDashboard.setBorder(navPadding); // Applies border styling or padding
        btnDashboard.setMaximumSize(null); // Configures component sizing constraints
        btnDashboard.setMinimumSize(null); // Configures component sizing constraints
        btnDashboard.setPreferredSize(null); // Configures component sizing constraints

        btnMerchInventory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnMerchInventory.setBorder(navPadding); // Applies border styling or padding
        btnMerchInventory.setMaximumSize(null); // Configures component sizing constraints
        btnMerchInventory.setMinimumSize(null); // Configures component sizing constraints
        btnMerchInventory.setPreferredSize(null); // Configures component sizing constraints

        btnPromos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnPromos.setBorder(navPadding); // Applies border styling or padding
        btnPromos.setMaximumSize(null); // Configures component sizing constraints
        btnPromos.setMinimumSize(null); // Configures component sizing constraints
        btnPromos.setPreferredSize(null); // Configures component sizing constraints
        btnPromos.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color

        btnRentalService.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRentalService.setBorder(javax.swing.BorderFactory.createCompoundBorder( // Applies border styling or padding
            javax.swing.BorderFactory.createMatteBorder(0, 3, 0, 0, new java.awt.Color(192, 210, 224)), // Executes UI or application statement
            javax.swing.BorderFactory.createEmptyBorder(0, 9, 0, 12) // Executes UI or application statement
        ));
        btnRentalService.setMaximumSize(null); // Configures component sizing constraints
        btnRentalService.setMinimumSize(null); // Configures component sizing constraints
        btnRentalService.setPreferredSize(null); // Configures component sizing constraints
        btnRentalService.setOpaque(true); // Configures Swing component paint behavior

        jButton6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton6.setBorder(navPadding); // Applies border styling or padding
        jButton6.setMaximumSize(null); // Configures component sizing constraints
        jButton6.setMinimumSize(null); // Configures component sizing constraints
        jButton6.setPreferredSize(null); // Configures component sizing constraints

        jButton5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton5.setBorder(navPadding); // Applies border styling or padding
        jButton5.setMaximumSize(null); // Configures component sizing constraints
        jButton5.setMinimumSize(null); // Configures component sizing constraints
        jButton5.setPreferredSize(null); // Configures component sizing constraints
        jButton5.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color

        javax.swing.JLabel lblLogo = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        java.net.URL logoUrl = getClass().getResource("/com/mycompany/oop/core/finals/view/logo.png"); // Assigns or updates variable/field value
        if (logoUrl != null) { // Conditional branch checking state or validation rule
            lblLogo.setIcon(new javax.swing.ImageIcon(logoUrl)); // Executes UI or application statement
        }

        javax.swing.GroupLayout sidebarLayout = new javax.swing.GroupLayout(jPanel2); // Instantiates Swing UI component
        jPanel2.removeAll(); // Executes UI or application statement
        jPanel2.setLayout(sidebarLayout); // Assigns layout manager to container
        sidebarLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(sidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addGroup(sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, 209, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnMerchInventory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnPromos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRentalService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16)) // Configures GroupLayout positioning and spacing
        );
        sidebarLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(sidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(24, 24, 24) // Configures GroupLayout positioning and spacing
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(48, 48, 48) // Configures GroupLayout positioning and spacing
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnMerchInventory, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRentalService, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(47, 47, 47)) // Configures GroupLayout positioning and spacing
        );

        btnEdit.setText("Sort by ID"); // Sets display text on the UI component
        btnEdit1.setText("Sort by Name"); // Sets display text on the UI component

        pack(); // Sizes window to fit preferred component dimensions
        setLocationRelativeTo(null); // Positions window relative to parent or screen center
    }

    private void setupListeners() { // [OOP: Encapsulation] Private helper method setupListeners encapsulating internal UI/business logic
        btnDashboard.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new DashboardPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        btnMerchInventory.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new MerchInventoryPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        btnPromos.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new PromosPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        btnRentalService.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new RentalServicePanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        jButton6.addActionListener(e -> showAccountSettings()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton1.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new RentalServicePanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        jButton2.addActionListener(e -> loadRentals(txtSearch.getText().trim(), false)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        btnSearch.addActionListener(e -> loadRentals(txtSearch.getText().trim(), false)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        txtSearch.addActionListener(e -> loadRentals(txtSearch.getText().trim(), false)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnEdit.addActionListener(e -> loadRentals(txtSearch.getText().trim(), false)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnEdit1.addActionListener(e -> loadRentals(txtSearch.getText().trim(), true)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        setupTableContextMenu(); // Executes UI or application statement
    }

    private void setupTableContextMenu() { // [OOP: Encapsulation] Private helper method setupTableContextMenu encapsulating internal UI/business logic
        JPopupMenu menu = new JPopupMenu(); // Instantiates object or helper structure

        JMenuItem miDetails = new JMenuItem("View Items & Payments"); // Instantiates object or helper structure
        miDetails.addActionListener(e -> handleViewDetails()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JMenuItem miStart = new JMenuItem("Start Rental (Mark ONGOING)"); // Instantiates object or helper structure
        miStart.addActionListener(e -> handleStatusAction("START")); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JMenuItem miReturn = new JMenuItem("Mark Returned"); // Instantiates object or helper structure
        miReturn.addActionListener(e -> handleStatusAction("RETURN")); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JMenuItem miCancel = new JMenuItem("Cancel Rental"); // Instantiates object or helper structure
        miCancel.addActionListener(e -> handleStatusAction("CANCEL")); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JMenuItem miPay = new JMenuItem("Mark Pending Payment Paid"); // Instantiates object or helper structure
        miPay.addActionListener(e -> handleMarkPaid()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        menu.add(miDetails); // Adds child component or item to container/collection
        menu.addSeparator(); // Executes UI or application statement
        menu.add(miStart); // Adds child component or item to container/collection
        menu.add(miReturn); // Adds child component or item to container/collection
        menu.add(miCancel); // Adds child component or item to container/collection
        menu.addSeparator(); // Executes UI or application statement
        menu.add(miPay); // Adds child component or item to container/collection

        tblProducts.setComponentPopupMenu(menu); // Executes UI or application statement
        tblProducts.addMouseListener(new MouseAdapter() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public void mousePressed(MouseEvent e) { // Public method mousePressed
                int row = tblProducts.rowAtPoint(e.getPoint()); // Assigns or updates variable/field value
                if (row >= 0 && row < tblProducts.getRowCount()) { // Conditional branch checking state or validation rule
                    tblProducts.setRowSelectionInterval(row, row); // Executes UI or application statement
                }
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked") // Suppresses compiler warnings for NetBeans-generated Swing code
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() { // [OOP: Encapsulation] Private helper method initComponents encapsulating internal UI/business logic

        jLabel4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel1 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel2 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnDashboard = new javax.swing.JButton(); // Instantiates Swing UI component
        btnMerchInventory = new javax.swing.JButton(); // Instantiates Swing UI component
        btnPromos = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRentalService = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton5 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton6 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel3 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblPromos = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel5 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel4 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel5 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jButton1 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton2 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel15 = new javax.swing.JPanel(); // Instantiates Swing UI component
        txtSearch = new javax.swing.JTextField(); // Instantiates Swing UI component
        btnSearch = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel11 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblProductManagement1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jScrollPane1 = new javax.swing.JScrollPane(); // Instantiates Swing UI component
        tblProducts = new javax.swing.JTable(); // Instantiates Swing UI component
        btnEdit = new javax.swing.JButton(); // Instantiates Swing UI component
        btnEdit1 = new javax.swing.JButton(); // Instantiates Swing UI component

        jLabel4.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        jLabel4.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel4.setText("Create merchandise bundles, manage promotional offers, and monitor customer pre-orders."); // Sets display text on the UI component
        jLabel4.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE); // Configures window close behavior

        jPanel1.setPreferredSize(new java.awt.Dimension(1280, 800)); // Configures component sizing constraints

        jPanel2.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder()); // Applies border styling or padding
        jPanel2.setPreferredSize(new java.awt.Dimension(245, 800)); // Configures component sizing constraints

        btnDashboard.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnDashboard.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnDashboard.setText("DASHBOARD"); // Sets display text on the UI component
        btnDashboard.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0)); // Applies border styling or padding
        btnDashboard.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnDashboard.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnDashboard.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnDashboard.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints

        btnMerchInventory.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnMerchInventory.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnMerchInventory.setText("MERCH INVENTORY"); // Sets display text on the UI component
        btnMerchInventory.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0)); // Applies border styling or padding
        btnMerchInventory.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnMerchInventory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnMerchInventory.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnMerchInventory.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnMerchInventory.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints

        btnPromos.setBackground(new java.awt.Color(11, 52, 90)); // Sets background fill color
        btnPromos.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnPromos.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        btnPromos.setText("PROMOS"); // Sets display text on the UI component
        btnPromos.setBorder(null); // Applies border styling or padding
        btnPromos.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnPromos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnPromos.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnPromos.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnPromos.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints

        btnRentalService.setBackground(new java.awt.Color(11, 52, 90)); // Sets background fill color
        btnRentalService.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnRentalService.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnRentalService.setText("RENTAL SERVICE"); // Sets display text on the UI component
        btnRentalService.setBorder(javax.swing.BorderFactory.createEtchedBorder()); // Applies border styling or padding
        btnRentalService.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRentalService.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnRentalService.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnRentalService.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints

        jButton5.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jButton5.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton5.setText("Log Out"); // Sets display text on the UI component
        jButton5.setContentAreaFilled(false); // Configures Swing component paint behavior
        jButton5.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        jButton5.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        jButton5.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        jButton5.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment
        jButton5.setVerticalTextPosition(javax.swing.SwingConstants.TOP); // Configures component content alignment
        jButton5.addActionListener(this::jButton5ActionPerformed); // Registers an ActionListener callback on the UI control

        jButton6.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton6.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton6.setText("Settings"); // Sets display text on the UI component
        jButton6.setContentAreaFilled(false); // Configures Swing component paint behavior
        jButton6.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        jButton6.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        jButton6.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        jButton6.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2); // Instantiates Swing UI component
        jPanel2.setLayout(jPanel2Layout); // Assigns layout manager to container
        jPanel2Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(0, 0, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRentalService, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                            .addComponent(btnMerchInventory, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 227, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                            .addComponent(btnDashboard, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                        .addComponent(btnPromos, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)))) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(44, 44, 44) // Configures GroupLayout positioning and spacing
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(25, 25, 25) // Configures GroupLayout positioning and spacing
                        .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(39, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel2Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(199, 199, 199) // Configures GroupLayout positioning and spacing
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnMerchInventory, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRentalService, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 321, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(47, 47, 47)) // Configures GroupLayout positioning and spacing
        );

        jPanel3.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color
        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 130)); // Configures component sizing constraints

        lblPromos.setFont(new java.awt.Font("Agency FB", 1, 50)); // NOI18N - Configures component font family, style, and size
        lblPromos.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblPromos.setText("Rental Service"); // Sets display text on the UI component
        lblPromos.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        jLabel5.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        jLabel5.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel5.setText("Manage equipment rentals, monitor booking statuses, and track equipment returns.\n"); // Sets display text on the UI component
        jLabel5.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment

        jLabel2.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        jLabel2.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel2.setText("Elijah Yanto"); // Sets display text on the UI component
        jLabel2.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        jLabel2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        jLabel1.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jLabel1.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel1.setText("Technicals"); // Sets display text on the UI component
        jLabel1.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment
        jLabel1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel1.setVerticalTextPosition(javax.swing.SwingConstants.TOP); // Configures component content alignment

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3); // Instantiates Swing UI component
        jPanel3.setLayout(jPanel3Layout); // Assigns layout manager to container
        jPanel3Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 705, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 172, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(lblPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel3Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addGap(18, 18, 18)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4); // Instantiates Swing UI component
        jPanel4.setLayout(jPanel4Layout); // Assigns layout manager to container
        jPanel4Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGap(0, 804, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );
        jPanel4Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGap(0, 316, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );

        jButton1.setBackground(new java.awt.Color(245, 245, 245)); // Sets background fill color
        jButton1.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jButton1.setText("Rental Booking"); // Sets display text on the UI component

        jButton2.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color
        jButton2.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton2.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton2.setText("Rental Records"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5); // Instantiates Swing UI component
        jPanel5.setLayout(jPanel5Layout); // Assigns layout manager to container
        jPanel5Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel5Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel5Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel5Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel15.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        txtSearch.setBackground(new java.awt.Color(245, 245, 245)); // Sets background fill color

        btnSearch.setBackground(new java.awt.Color(163, 190, 211)); // Sets background fill color
        btnSearch.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnSearch.setForeground(new java.awt.Color(76, 129, 163)); // Sets foreground text color
        btnSearch.setText("Search"); // Sets display text on the UI component

        jPanel11.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color

        lblProductManagement1.setFont(new java.awt.Font("Segoe UI Historic", 1, 24)); // NOI18N - Configures component font family, style, and size
        lblProductManagement1.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblProductManagement1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductManagement1.setText("RENTAL RECORDS\n"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11); // Instantiates Swing UI component
        jPanel11.setLayout(jPanel11Layout); // Assigns layout manager to container
        jPanel11Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(326, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductManagement1, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(314, 314, 314)) // Configures GroupLayout positioning and spacing
        );
        jPanel11Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel11Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(lblProductManagement1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(8, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jScrollPane1.setBorder(null); // Applies border styling or padding

        tblProducts.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        tblProducts.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        tblProducts.setModel(new javax.swing.table.DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
            new Object [][] { // Opens code block
                {null, null, null, null, null, null}, // Executes UI or application statement
                {null, null, null, null, null, null}, // Executes UI or application statement
                {null, null, null, null, null, null}, // Executes UI or application statement
                {null, null, null, null, null, null} // Executes UI or application statement
            },
            new String [] { // Opens code block
                "Rental ID", "Customer Name", "Equipment", "Start Time", "Return Time", "Status" // Executes UI or application statement
            }
        ) { // Opens code block
            Class[] types = new Class [] { // Instantiates object or helper structure
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class // Executes UI or application statement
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

        btnEdit.setBackground(new java.awt.Color(222, 239, 255)); // Sets background fill color
        btnEdit.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnEdit.setForeground(new java.awt.Color(2, 133, 255)); // Sets foreground text color
        btnEdit.setText("By Product ID"); // Sets display text on the UI component

        btnEdit1.setBackground(new java.awt.Color(254, 225, 224)); // Sets background fill color
        btnEdit1.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnEdit1.setForeground(new java.awt.Color(224, 46, 42)); // Sets foreground text color
        btnEdit1.setText("By Name\n"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15); // Instantiates Swing UI component
        jPanel15.setLayout(jPanel15Layout); // Assigns layout manager to container
        jPanel15Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(27, 27, 27)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(19, 19, 19) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 831, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(btnSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                                .addGap(1, 1, 1)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(btnEdit1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 964, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, Short.MAX_VALUE))) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel15Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(24, 24, 24) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnEdit) // Configures GroupLayout positioning and spacing
                    .addComponent(btnEdit1)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(139, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1); // Instantiates Swing UI component
        jPanel1.setLayout(jPanel1Layout); // Assigns layout manager to container
        jPanel1Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addGap(0, 0, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addGap(6, 6, 6) // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addGap(0, 0, Short.MAX_VALUE))))) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel1Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(0, 0, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane()); // Instantiates Swing UI component
        getContentPane().setLayout(layout); // Assigns layout manager to container
        layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );

        pack(); // Sizes window to fit preferred component dimensions
    }// </editor-fold>//GEN-END:initComponents

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed - [OOP: Encapsulation] Private helper method jButton5ActionPerformed encapsulating internal UI/business logic
        int confirm = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
            this, "Are you sure you want to log out?", "Log Out", JOptionPane.YES_NO_OPTION); // Executes UI or application statement
        if (confirm == JOptionPane.YES_OPTION) { // Conditional branch checking state or validation rule
            if (session != null) session.endSession(); // Conditional branch checking state or validation rule
            new LoginFrame().setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        }
    }//GEN-LAST:event_jButton5ActionPerformed - Executes UI or application statement

    private void loadRentals(String keyword, boolean sortByName) { // [OOP: Encapsulation] Private helper method loadRentals encapsulating internal UI/business logic
        try { // Begins exception-handling block for service/database operations
            List<Rental> rentals = (keyword == null || keyword.isBlank()) // Executes UI or application statement
                    ? rentalService.getAllRentals() // Executes UI or application statement
                    : rentalService.searchRentals(keyword.trim()); // Executes UI or application statement

            if (sortByName) { // Conditional branch checking state or validation rule
                rentals.sort(Comparator.comparing( // Executes UI or application statement
                        r -> r.getCustomerName() == null ? "" : r.getCustomerName(), // Executes UI or application statement
                        String.CASE_INSENSITIVE_ORDER)); // Executes UI or application statement
            } else { // Fallback branch when prior conditions are false
                rentals.sort(Comparator.comparingInt(Rental::getRentalId).reversed()); // Executes UI or application statement
            }

            DefaultTableModel model = new DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                    new String[]{"Rental ID", "Customer Name", "Equipment", "Start Time", "Return Time", "Status"}, 0) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return false; // Returns result or exits current method
                }
            };

            for (Rental r : rentals) { // Iterates over collection or index range
                String equipSummary = "-"; // Assigns or updates variable/field value
                try { // Begins exception-handling block for service/database operations
                    List<RentalItem> items = rentalService.getRentalItems(r.getRentalId()); // Assigns or updates variable/field value
                    if (!items.isEmpty()) { // Conditional branch checking state or validation rule
                        equipSummary = items.stream() // Executes UI or application statement
                                .map(it -> it.getProductName() + (it.getQuantity() > 1 ? " x" + it.getQuantity() : "")) // Executes UI or application statement
                                .collect(Collectors.joining(", ")); // Executes UI or application statement
                    }
                } catch (SQLException ignored) { // Handles exception thrown within try block
                }

                String startStr = r.getRentalStart() != null ? r.getRentalStart().format(DT_FMT) : "-"; // Assigns or updates variable/field value
                String returnStr = r.getActualReturn() != null // Executes UI or application statement
                        ? r.getActualReturn().format(DT_FMT) // Executes UI or application statement
                        : (r.getExpectedReturn() != null ? r.getExpectedReturn().format(DT_FMT) : "-"); // Assigns or updates variable/field value
                String statusStr = r.getStatus() != null ? r.getStatus().name() : "-"; // Assigns or updates variable/field value
                if (rentalService.isOverdue(r)) { // Conditional branch checking state or validation rule
                    statusStr = statusStr + " (OVERDUE)"; // Assigns or updates variable/field value
                }

                model.addRow(new Object[]{ // Appends a data row to the table model
                    r.getRentalId(), // Executes UI or application statement
                    r.getCustomerName(), // Executes UI or application statement
                    equipSummary, // Executes UI or application statement
                    startStr, // Executes UI or application statement
                    returnStr, // Executes UI or application statement
                    statusStr // Executes UI or application statement
                });
            }
            tblProducts.setModel(model); // Binds data model to Swing component
        } catch (SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Failed to load rentals: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private Integer getSelectedRentalId() { // [OOP: Encapsulation] Private helper method getSelectedRentalId encapsulating internal UI/business logic
        int row = tblProducts.getSelectedRow(); // Assigns or updates variable/field value
        if (row < 0) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Please select a rental row first.", "No Selection", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return null; // Returns result or exits current method
        }
        Object val = tblProducts.getValueAt(row, 0); // Assigns or updates variable/field value
        if (val instanceof Integer) { // Conditional branch checking state or validation rule
            return (Integer) val; // Returns result or exits current method
        }
        try { // Begins exception-handling block for service/database operations
            return Integer.parseInt(String.valueOf(val)); // Returns result or exits current method
        } catch (NumberFormatException ex) { // Handles exception thrown within try block
            return null; // Returns result or exits current method
        }
    }

    private void handleViewDetails() { // [OOP: Encapsulation] Private helper method handleViewDetails encapsulating internal UI/business logic
        Integer rentalId = getSelectedRentalId(); // Assigns or updates variable/field value
        if (rentalId == null) return; // Conditional branch checking state or validation rule
        try { // Begins exception-handling block for service/database operations
            Rental r = rentalService.getRentalById(rentalId); // Assigns or updates variable/field value
            if (r == null) return; // Conditional branch checking state or validation rule
            List<RentalItem> items = rentalService.getRentalItems(rentalId); // Assigns or updates variable/field value
            List<RentalPayment> payments = paymentService.getPaymentsByRentalId(rentalId); // Assigns or updates variable/field value

            StringBuilder sb = new StringBuilder(); // Instantiates object or helper structure
            sb.append("Rental #").append(r.getRentalId()).append(" (").append(r.getStatus()).append(")\n"); // Executes UI or application statement
            sb.append("Customer: ").append(r.getCustomerName()).append("\n"); // Executes UI or application statement
            sb.append("Contact: ").append(r.getContactNumber()).append("\n"); // Executes UI or application statement
            sb.append("Venue: ").append(r.getVenue()).append("\n\n"); // Executes UI or application statement
            sb.append("Items:\n"); // Executes UI or application statement
            for (RentalItem it : items) { // Iterates over collection or index range
                sb.append(String.format(" - %s x%d (PHP %,.2f)\n", // Executes UI or application statement
                        it.getProductName(), it.getQuantity(), it.getTotalPriceCentavos() / 100.0)); // Executes UI or application statement
            }
            sb.append("\nPayments:\n"); // Executes UI or application statement
            if (payments.isEmpty()) { // Conditional branch checking state or validation rule
                sb.append(" - None recorded\n"); // Executes UI or application statement
            } else { // Fallback branch when prior conditions are false
                for (RentalPayment p : payments) { // Iterates over collection or index range
                    sb.append(String.format(" - Payment #%d: PHP %,.2f [%s] (%s)\n", // Executes UI or application statement
                            p.getPaymentId(), p.getAmountCentavos() / 100.0, p.getPaymentMethod(), p.getPaymentStatus())); // Executes UI or application statement
                }
            }
            JOptionPane.showMessageDialog(this, sb.toString(), "Rental Details", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void handleStatusAction(String action) { // [OOP: Encapsulation] Private helper method handleStatusAction encapsulating internal UI/business logic
        Integer rentalId = getSelectedRentalId(); // Assigns or updates variable/field value
        if (rentalId == null) return; // Conditional branch checking state or validation rule
        try { // Begins exception-handling block for service/database operations
            switch (action) { // Dispatches branch based on value
                case "START" -> rentalService.startRental(rentalId); // Switch case branch
                case "RETURN" -> rentalService.returnRental(rentalId); // Switch case branch
                case "CANCEL" -> rentalService.cancelRental(rentalId); // Switch case branch
            }
            JOptionPane.showMessageDialog(this, "Rental #" + rentalId + " updated.", "Success", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            loadRentals(txtSearch.getText().trim(), false); // Executes UI or application statement
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Failed", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void handleMarkPaid() { // [OOP: Encapsulation] Private helper method handleMarkPaid encapsulating internal UI/business logic
        Integer rentalId = getSelectedRentalId(); // Assigns or updates variable/field value
        if (rentalId == null) return; // Conditional branch checking state or validation rule
        try { // Begins exception-handling block for service/database operations
            List<RentalPayment> payments = paymentService.getPaymentsByRentalId(rentalId); // Assigns or updates variable/field value
            RentalPayment pending = payments.stream() // Executes UI or application statement
                    .filter(p -> !"PAID".equalsIgnoreCase(p.getPaymentStatus())) // Executes UI or application statement
                    .findFirst() // Executes UI or application statement
                    .orElse(null); // Executes UI or application statement
            if (pending == null) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No pending payment found for Rental #" + rentalId + ".", "Payments", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            paymentService.markPaymentAsPaid(pending.getPaymentId()); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, // Displays a modal dialog prompt or notification to the user
                    String.format("Payment #%d (PHP %,.2f) marked as PAID.", // Executes UI or application statement
                            pending.getPaymentId(), pending.getAmountCentavos() / 100.0), // Executes UI or application statement
                    "Payment Updated", // Executes UI or application statement
                    JOptionPane.INFORMATION_MESSAGE); // Executes UI or application statement
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void showAccountSettings() { // [OOP: Encapsulation] Private helper method showAccountSettings encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Not logged in.", "Settings", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        String info = "User: " + session.getCurrentUser().getFullName() // Executes UI or application statement
                + "\nUsername: " + session.getCurrentUser().getUsername() // Executes UI or application statement
                + "\nRole: " + session.getCurrentUser().getRole().name(); // Executes UI or application statement
        JOptionPane.showMessageDialog(this, info, "Account & System Info", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
    }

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
        java.awt.EventQueue.invokeLater(() -> new RentalServicePanel2().setVisible(true)); // [OOP: Composition] Opens target application frame
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDashboard; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnEdit; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnEdit1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnMerchInventory; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRentalService; // [OOP: Encapsulation / Composition] Private service or session reference
    private javax.swing.JButton btnSearch; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel11; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel15; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JScrollPane jScrollPane1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductManagement1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTable tblProducts; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtSearch; // [OOP: Encapsulation] Private instance field hidden from external classes
    // End of variables declaration//GEN-END:variables
}
