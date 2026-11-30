/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.oop.core.finals.view;

import com.mycompany.oop.core.finals.model.Bundle;
import com.mycompany.oop.core.finals.model.BundleItem;
import com.mycompany.oop.core.finals.model.PreOrder;
import com.mycompany.oop.core.finals.model.PreOrderStatus;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.SaleItem;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.BundleService;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.service.PreOrderService;
import com.mycompany.oop.core.finals.service.ProductService;
import com.mycompany.oop.core.finals.service.SalesService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: Swing JFrame panel for the Promos module, handling bundle creation/editing,
 * component management, pre-order placement, and pre-order status updates.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Inheritance: Extends javax.swing.JFrame to inherit top-level Swing window behavior.
 * - Encapsulation: Private session, service, and UI component fields protect internal state.
 * - Abstraction: Delegates bundle and pre-order persistence to BundleService, PreOrderService,
 *   ProductService, and SalesService, hiding business rules and CSV/DB operations.
 * - Composition / Aggregation: Has-a UserSession, AuthorizationService, BundleService,
 *   PreOrderService, ProductService, and SalesService instances.
 * - Polymorphism (Method Overloading): Overloads the constructor with and without UserSession.
 * - Polymorphism (Lambda / Functional Interface): Uses lambda expressions as ActionListener
 *   functional interface implementations for button events.
 *
 * @author Admin
 */
public class PromosPanel extends javax.swing.JFrame { // [OOP: Inheritance] Extends javax.swing.JFrame to inherit top-level Swing window behavior
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(PromosPanel.class.getName()); // [OOP: Encapsulation] Private class-level constant

    private UserSession session; // [OOP: Encapsulation / Composition] Private service or session reference
    private AuthorizationService authService; // [OOP: Encapsulation / Composition] Private service or session reference
    private BundleService bundleService; // [OOP: Encapsulation / Composition] Private service or session reference
    private PreOrderService preOrderService; // [OOP: Encapsulation / Composition] Private service or session reference
    private ProductService productService; // [OOP: Encapsulation / Composition] Private service or session reference
    private SalesService salesService; // [OOP: Encapsulation / Composition] Private service or session reference
    private List<Bundle> loadedBundles = new ArrayList<>(); // [OOP: Encapsulation] Private instance field hidden from external classes
    private final javax.swing.JButton btnManageBundles = new javax.swing.JButton("MANAGE / EDIT BUNDLES"); // [OOP: Encapsulation / Composition] Private component or service field
    private final javax.swing.JButton btnManageOrders = new javax.swing.JButton("MANAGE PRE-ORDERS"); // [OOP: Encapsulation / Composition] Private component or service field

    /**
     * Creates new form PromosPanel
     */
    public PromosPanel() { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for PromosPanel
        this(null); // Executes UI or application statement
    }

    public PromosPanel(UserSession session) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for PromosPanel
        initComponents(); // Initializes NetBeans-generated Swing components
        initBackend(session); // Initializes backend services, layout polish, and event listeners
    }

    private void initBackend(UserSession session) { // [OOP: Encapsulation] Private helper method initBackend encapsulating internal UI/business logic
        this.session = session; // Assigns or updates variable/field value
        polishLayout(); // Applies custom layout styling and screen-fit adjustments
        setupListeners(); // Wires action and interaction listeners for UI controls

        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        this.authService = new AuthorizationService(session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.bundleService = new BundleService(authService); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.preOrderService = new PreOrderService(authService, session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.productService = new ProductService(authService); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.salesService = new SalesService(authService, session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        jLabel1.setText(session.getCurrentUser().getRole().name()); // Sets display text on the UI component
        jLabel2.setText(session.getCurrentUser().getFullName()); // Sets display text on the UI component

        btnAddBundle.setEnabled(true); // Enables or disables user interaction on the component
        btnAddBundleSymbol.setEnabled(true); // Enables or disables user interaction on the component

        loadPromosData(); // Executes UI or application statement
    }

    private void setupListeners() { // [OOP: Encapsulation] Private helper method setupListeners encapsulating internal UI/business logic
        btnMerchInventory.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new MerchInventoryPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        btnDashboard.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new DashboardPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        btnRentalService.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new RentalServicePanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        jButton5.addActionListener(e -> {  // Log Out
            int confirm = javax.swing.JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                this, "Are you sure you want to log out?", "Log Out", javax.swing.JOptionPane.YES_NO_OPTION); // Executes UI or application statement
            if (confirm == javax.swing.JOptionPane.YES_OPTION) { // Conditional branch checking state or validation rule
                if (session != null) session.endSession(); // Conditional branch checking state or validation rule
                new LoginFrame().setVisible(true); // [OOP: Composition] Opens target application frame
                this.dispose(); // Closes and disposes the current frame
            }
        });
        btnAddBundleSymbol.addActionListener(e -> handleCreateBundle()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnBundle1.addActionListener(e -> showBundleDetails(0)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnBundle3.addActionListener(e -> showBundleDetails(2)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnManageBundles.addActionListener(e -> handleManageBundles()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnManageOrders.addActionListener(e -> handleManagePreOrders()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
    }

    /**
     * Rebuilds the sidebar so PROMOS is left-aligned (highlighted) rather than right-shifted,
     * and makes the Log Out button clearly visible.
     */
    private void polishLayout() { // [OOP: Encapsulation] Private helper method polishLayout encapsulating internal UI/business logic
        // ── Sidebar button styles ──────────────────────────────────────────────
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

        // PROMOS = active: left accent bar + navy bg, stays left-aligned
        btnPromos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnPromos.setBorder(javax.swing.BorderFactory.createCompoundBorder( // Applies border styling or padding
            javax.swing.BorderFactory.createMatteBorder(0, 3, 0, 0, new java.awt.Color(192, 210, 224)), // Executes UI or application statement
            javax.swing.BorderFactory.createEmptyBorder(0, 9, 0, 12) // Executes UI or application statement
        ));
        btnPromos.setMaximumSize(null); // Configures component sizing constraints
        btnPromos.setMinimumSize(null); // Configures component sizing constraints
        btnPromos.setPreferredSize(null); // Configures component sizing constraints
        btnPromos.setOpaque(true);  // needed for bg color to show

        btnRentalService.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRentalService.setBorder(navPadding); // Applies border styling or padding
        btnRentalService.setMaximumSize(null); // Configures component sizing constraints
        btnRentalService.setMinimumSize(null); // Configures component sizing constraints
        btnRentalService.setPreferredSize(null); // Configures component sizing constraints

        // Settings
        jButton6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton6.setBorder(navPadding); // Applies border styling or padding
        jButton6.setMaximumSize(null); // Configures component sizing constraints
        jButton6.setMinimumSize(null); // Configures component sizing constraints
        jButton6.setPreferredSize(null); // Configures component sizing constraints

        // Log Out — make it visible: larger font, cyan accent color, border
        jButton5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton5.setBorder(navPadding); // Applies border styling or padding
        jButton5.setMaximumSize(null); // Configures component sizing constraints
        jButton5.setMinimumSize(null); // Configures component sizing constraints
        jButton5.setPreferredSize(null); // Configures component sizing constraints
        jButton5.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.PLAIN, 12)); // Configures component font family, style, and size
        jButton5.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color

        // ── Rebuild sidebar layout (all buttons left-aligned, uniform) ─────────
        javax.swing.GroupLayout sidebarLayout = new javax.swing.GroupLayout(jPanel2); // Instantiates Swing UI component
        jPanel2.removeAll(); // Executes UI or application statement
        jPanel2.setLayout(sidebarLayout); // Assigns layout manager to container

        // Find the logo label (jLabel component that holds the logo in MerchInventory uses jLabel1,
        // but PromosPanel sidebar has no logo — we keep it empty above nav items)
        sidebarLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(sidebarLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addGroup(sidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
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
                .addGap(158, 158, 158)   // same top gap as MerchInventory (logo height + padding)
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
                .addGap(32, 32, 32)) // Configures GroupLayout positioning and spacing
        );
        rebuildSidebar(); // Executes UI or application statement
    }

    private void rebuildSidebar() { // [OOP: Encapsulation] Private helper method rebuildSidebar encapsulating internal UI/business logic
        // Allow sidebar to stretch to full frame height
        jPanel2.setPreferredSize(null); // Configures component sizing constraints
        jPanel2.setMinimumSize(null); // Configures component sizing constraints
        jPanel2.setMaximumSize(null); // Configures component sizing constraints
        jPanel2.removeAll(); // Executes UI or application statement
        jPanel2.setLayout(new java.awt.BorderLayout()); // Assigns layout manager to container

        // Top nav buttons + logo
        JPanel navigation = new JPanel(); // Instantiates object or helper structure
        navigation.setOpaque(false); // Configures Swing component paint behavior
        navigation.setLayout(new javax.swing.BoxLayout(navigation, javax.swing.BoxLayout.Y_AXIS)); // Assigns layout manager to container
        navigation.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 14, 0, 14)); // Applies border styling or padding

        JLabel lblLogo = new JLabel(); // Instantiates object or helper structure
        lblLogo.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT); // Executes UI or application statement
        lblLogo.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 86)); // Configures component sizing constraints
        lblLogo.setPreferredSize(new java.awt.Dimension(210, 86)); // Configures component sizing constraints
        java.net.URL logoUrl = getClass().getResource("/com/mycompany/oop/core/finals/view/logo.png"); // Assigns or updates variable/field value
        if (logoUrl != null) { // Conditional branch checking state or validation rule
            lblLogo.setIcon(new javax.swing.ImageIcon(logoUrl)); // Executes UI or application statement
            lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        } else { // Fallback branch when prior conditions are false
            lblLogo.setText("CORE"); // Sets display text on the UI component
            lblLogo.setFont(new java.awt.Font("Agency FB", java.awt.Font.BOLD, 36)); // Configures component font family, style, and size
            lblLogo.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        }
        navigation.add(lblLogo); // Adds child component or item to container/collection
        navigation.add(javax.swing.Box.createVerticalStrut(48)); // Adds child component or item to container/collection

        addSidebarButton(navigation, btnDashboard); // Executes UI or application statement
        addSidebarButton(navigation, btnMerchInventory); // Executes UI or application statement
        addSidebarButton(navigation, btnPromos); // Executes UI or application statement
        addSidebarButton(navigation, btnRentalService); // Executes UI or application statement
        jPanel2.add(navigation, java.awt.BorderLayout.NORTH); // Adds child component or item to container/collection

        // Bottom: Log Out only (Settings removed)
        JPanel accountActions = new JPanel(); // Instantiates object or helper structure
        accountActions.setOpaque(false); // Configures Swing component paint behavior
        accountActions.setLayout(new javax.swing.BoxLayout(accountActions, javax.swing.BoxLayout.Y_AXIS)); // Assigns layout manager to container
        accountActions.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 14, 32, 14)); // Applies border styling or padding

        jButton5.setContentAreaFilled(false); // Configures Swing component paint behavior
        jButton5.setOpaque(false); // Configures Swing component paint behavior
        jButton5.setForeground(new java.awt.Color(192, 210, 224)); // Sets foreground text color
        jButton5.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.PLAIN, 12)); // Configures component font family, style, and size
        // Reset vertical alignment quirks set by initComponents()
        jButton5.setVerticalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jButton5.setVerticalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jButton5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment

        addSidebarButton(accountActions, jButton5); // Executes UI or application statement
        jPanel2.add(accountActions, java.awt.BorderLayout.SOUTH); // Adds child component or item to container/collection

        jPanel2.revalidate(); // Refreshes container layout and repaints UI
        jPanel2.repaint(); // Refreshes container layout and repaints UI

        // Pin sidebar to WEST so Log Out stays at the bottom of the visible window,
        // collapse the old sidebar slot inside jPanel1 so there is no gap,
        // and wrap main content (jPanel1) in a JScrollPane
        JPanel zeroSpacer = new JPanel(); // Instantiates object or helper structure
        zeroSpacer.setOpaque(false); // Configures Swing component paint behavior
        zeroSpacer.setPreferredSize(new java.awt.Dimension(0, 0)); // Configures component sizing constraints
        zeroSpacer.setMinimumSize(new java.awt.Dimension(0, 0)); // Configures component sizing constraints
        zeroSpacer.setMaximumSize(new java.awt.Dimension(0, 0)); // Configures component sizing constraints
        if (jPanel1.getLayout() instanceof javax.swing.GroupLayout gl) { // Conditional branch checking state or validation rule
            gl.replace(jPanel2, zeroSpacer); // Executes UI or application statement
        }
        jPanel1.setPreferredSize(new java.awt.Dimension(1035, 800)); // Configures component sizing constraints
        btnAddBundleSymbol.setMargin(new java.awt.Insets(0, 0, 0, 0)); // Executes UI or application statement

        // Add Manage Bundles button to jPanel5 header
        btnManageBundles.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color
        btnManageBundles.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.BOLD, 12)); // Configures component font family, style, and size
        btnManageBundles.setForeground(new java.awt.Color(9, 30, 57)); // Sets foreground text color
        btnManageBundles.setFocusPainted(false); // Configures Swing component paint behavior
        btnManageBundles.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback
        javax.swing.GroupLayout bundlePanelLayout = new javax.swing.GroupLayout(jPanel5); // Instantiates Swing UI component
        jPanel5.setLayout(bundlePanelLayout); // Assigns layout manager to container
        bundlePanelLayout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            bundlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, bundlePanelLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(31, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(21, 21, 21)) // Configures GroupLayout positioning and spacing
            .addGroup(bundlePanelLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnManageBundles, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(21, 21, 21)) // Configures GroupLayout positioning and spacing
        );
        bundlePanelLayout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            bundlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, bundlePanelLayout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(bundlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER) // Configures GroupLayout positioning and spacing
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnManageBundles, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addGroup(bundlePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15)) // Configures GroupLayout positioning and spacing
        );

        // Place ADD NEW ORDER and MANAGE PRE-ORDERS side-by-side in jPanel16
        jButton1.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.BOLD, 18)); // Configures component font family, style, and size
        btnManageOrders.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color
        btnManageOrders.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.BOLD, 16)); // Configures component font family, style, and size
        btnManageOrders.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnManageOrders.setFocusPainted(false); // Configures Swing component paint behavior
        jPanel16.removeAll(); // Executes UI or application statement
        jPanel16.setLayout(new GridLayout(1, 2, 12, 0)); // Assigns layout manager to container
        jPanel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 18, 16, 18)); // Applies border styling or padding
        jPanel16.add(jButton1); // Adds child component or item to container/collection
        jPanel16.add(btnManageOrders); // Adds child component or item to container/collection

        javax.swing.JButton[] actionBtns = { // Opens code block
            btnAddBundle, btnAddBundleSymbol, btnAddBundle1, jButton1, btnManageOrders, btnManageBundles, btnBundle1, btnBundle2, btnBundle3 // Executes UI or application statement
        };
        for (javax.swing.JButton b : actionBtns) { // Iterates over collection or index range
            b.setFocusPainted(false); // Configures Swing component paint behavior
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback
        }

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(jPanel1); // Instantiates Swing UI component
        scroll.setBorder(null); // Applies border styling or padding
        scroll.getVerticalScrollBar().setUnitIncrement(16); // Executes UI or application statement
        scroll.getHorizontalScrollBar().setUnitIncrement(16); // Executes UI or application statement

        jPanel2.setPreferredSize(new java.awt.Dimension(245, 800)); // Configures component sizing constraints
        getContentPane().removeAll(); // Executes UI or application statement
        getContentPane().setLayout(new java.awt.BorderLayout()); // Assigns layout manager to container
        getContentPane().add(jPanel2, java.awt.BorderLayout.WEST); // Adds child component or item to container/collection
        getContentPane().add(scroll, java.awt.BorderLayout.CENTER); // Adds child component or item to container/collection

        java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize(); // Assigns or updates variable/field value
        int width = Math.min(1280, screen.width - 40); // Assigns or updates variable/field value
        int height = Math.min(800, screen.height - 60); // Assigns or updates variable/field value
        setSize(width, height); // Executes UI or application statement
        setLocationRelativeTo(null); // Positions window relative to parent or screen center
    }

    private void addSidebarButton(JPanel container, javax.swing.JButton button) { // [OOP: Encapsulation] Private helper method addSidebarButton encapsulating internal UI/business logic
        button.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT); // Executes UI or application statement
        button.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 36)); // Configures component sizing constraints
        button.setMinimumSize(new java.awt.Dimension(100, 36)); // Configures component sizing constraints
        button.setPreferredSize(new java.awt.Dimension(210, 36)); // Configures component sizing constraints
        container.add(button); // Adds child component or item to container/collection
        container.add(javax.swing.Box.createVerticalStrut(6)); // Adds child component or item to container/collection
    }

    private void showAccountSettings() { // [OOP: Encapsulation] Private helper method showAccountSettings encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "No active user session.", "Settings", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }

        UserRole role = session.getCurrentUser().getRole(); // Assigns or updates variable/field value
        boolean isAdmin = role == UserRole.CHAIRPERSON || role == UserRole.BUSINESS_MANAGER; // Assigns or updates variable/field value
        String info = "User: " + session.getCurrentUser().getFullName() // Executes UI or application statement
            + "\nUsername: " + session.getCurrentUser().getUsername() // Executes UI or application statement
            + "\nRole: " + role.name() // Executes UI or application statement
            + "\nAccess Level: " + (isAdmin ? "Admin (Full Inventory & Approval Access)" : "Staff (View, Search, Sales, Request)"); // Executes UI or application statement

        if (role == UserRole.CHAIRPERSON) { // Conditional branch checking state or validation rule
            Object[] options = {"Create New Account", "Close"}; // Assigns or updates variable/field value
            int choice = JOptionPane.showOptionDialog(this, info, "Account & System Info", // Displays a modal dialog prompt or notification to the user
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[1]); // Executes UI or application statement
            if (choice == 0) { // Conditional branch checking state or validation rule
                createUserAccount(); // Executes UI or application statement
            }
        } else { // Fallback branch when prior conditions are false
            JOptionPane.showMessageDialog(this, info, "Account & System Info", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void createUserAccount() { // [OOP: Encapsulation] Private helper method createUserAccount encapsulating internal UI/business logic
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

        int result = JOptionPane.showConfirmDialog(this, form, "Create User Account", // Displays a modal dialog prompt or notification to the user
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE); // Executes UI or application statement
        if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            new AuthService(session).createUser(usernameField.getText(), fullNameField.getText(), // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
                new String(passwordField.getPassword()), (UserRole) roleBox.getSelectedItem()); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Account created successfully!", "User Management", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Settings", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void loadPromosData() { // [OOP: Encapsulation] Private helper method loadPromosData encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            loadedBundles = bundleService.getAllBundles(); // Assigns or updates variable/field value
            javax.swing.JButton[] bundleButtons = { btnBundle1, btnBundle2, btnBundle3 }; // Assigns or updates variable/field value
            for (int i = 0; i < bundleButtons.length; i++) { // Iterates over collection or index range
                if (i < loadedBundles.size()) { // Conditional branch checking state or validation rule
                    Bundle b = loadedBundles.get(i); // Assigns or updates variable/field value
                    bundleButtons[i].setText(String.format("%s (PHP %,.2f)", b.getBundleName(), b.getPriceCentavos() / 100.0)); // Sets display text on the UI component
                    bundleButtons[i].setEnabled(true); // Enables or disables user interaction on the component
                } else { // Fallback branch when prior conditions are false
                    bundleButtons[i].setText("Empty Slot"); // Sets display text on the UI component
                    bundleButtons[i].setEnabled(false); // Enables or disables user interaction on the component
                }
            }

            List<PreOrder> orders = preOrderService.getAllOrders(); // Assigns or updates variable/field value
            JLabel[] idLabels = { lbOrderI01, lbOrderI02, lbOrderI03 }; // Assigns or updates variable/field value
            JLabel[] nameLabels = { lblCustomerName1, lblCustomerName2, lblCustomerName3 }; // Assigns or updates variable/field value
            JLabel[] bundleLabels = { lblBundleNum1, lblBundleNum2, lblBundleNum3 }; // Assigns or updates variable/field value
            JLabel[] qtyLabels = { lblQuantity1, lblQuantity2, lblQuantity3 }; // Assigns or updates variable/field value
            JLabel[] totalLabels = { lblTotal1, lblTotal2, lblTotal3 }; // Assigns or updates variable/field value
            JLabel[] statusLabels = { lblStatus1, lblStatus2, lblStatus3 }; // Assigns or updates variable/field value

            for (int i = 0; i < 3; i++) { // Iterates over collection or index range
                totalLabels[i].setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12)); // Configures component font family, style, and size
                statusLabels[i].setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12)); // Configures component font family, style, and size
                if (i < orders.size()) { // Conditional branch checking state or validation rule
                    PreOrder o = orders.get(i); // Assigns or updates variable/field value
                    idLabels[i].setText("PO-" + o.getOrderId()); // Sets display text on the UI component
                    nameLabels[i].setText(o.getCustomerName()); // Sets display text on the UI component
                    bundleLabels[i].setText(o.getBundleId() != null ? "Bundle #" + o.getBundleId() : "Prod #" + o.getProductId()); // Sets display text on the UI component
                    qtyLabels[i].setText(String.valueOf(o.getQuantity())); // Sets display text on the UI component
                    totalLabels[i].setText(String.format("PHP %,.2f", o.getTotalCentavos() / 100.0)); // Sets display text on the UI component
                    statusLabels[i].setText(o.getStatus().name()); // Sets display text on the UI component
                } else { // Fallback branch when prior conditions are false
                    idLabels[i].setText("-"); // Sets display text on the UI component
                    nameLabels[i].setText("-"); // Sets display text on the UI component
                    bundleLabels[i].setText("-"); // Sets display text on the UI component
                    qtyLabels[i].setText("-"); // Sets display text on the UI component
                    totalLabels[i].setText("-"); // Sets display text on the UI component
                    statusLabels[i].setText("-"); // Sets display text on the UI component
                }
            }

            List<Product> products = productService.getAllProducts(); // Assigns or updates variable/field value
            JLabel[] codeLabels = { lblProductCode1, lblProductCode2, lblProductCode3, lblProductCode4 }; // Assigns or updates variable/field value
            JLabel[] descLabels = { lblProductDescription1, lblProductDescription2, lblProductDescription3, lblProductDescription4 }; // Assigns or updates variable/field value
            JLabel[] stockLabels = { lblProductStatus2, lblProductStatus4, lblProductStatus6, lblProductStatus8 }; // Assigns or updates variable/field value
            JLabel[] priceLabels = { lblProductStatus3, lblProductStatus5, lblProductStatus7, lblProductStatus9 }; // Assigns or updates variable/field value

            for (int i = 0; i < 4; i++) { // Iterates over collection or index range
                priceLabels[i].setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11)); // Configures component font family, style, and size
                if (i < products.size()) { // Conditional branch checking state or validation rule
                    Product p = products.get(i); // Assigns or updates variable/field value
                    codeLabels[i].setText("#" + p.getProductId()); // Sets display text on the UI component
                    descLabels[i].setText(p.getProductName()); // Sets display text on the UI component
                    stockLabels[i].setText("Qty: " + p.getQuantity()); // Sets display text on the UI component
                    priceLabels[i].setText(String.format("PHP %,.2f", p.getPriceCentavos() / 100.0)); // Sets display text on the UI component
                } else { // Fallback branch when prior conditions are false
                    codeLabels[i].setText("-"); // Sets display text on the UI component
                    descLabels[i].setText("-"); // Sets display text on the UI component
                    stockLabels[i].setText("-"); // Sets display text on the UI component
                    priceLabels[i].setText("-"); // Sets display text on the UI component
                }
            }
        } catch (SecurityException | SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void showBundleDetails(int index) { // [OOP: Encapsulation] Private helper method showBundleDetails encapsulating internal UI/business logic
        if (index < 0 || index >= loadedBundles.size()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            Bundle b = bundleService.getBundleById(loadedBundles.get(index).getBundleId()); // Assigns or updates variable/field value
            if (b == null) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Bundle not found.", "Promos", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            showBundleDetailsDialog(b); // Executes UI or application statement
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void showBundleDetailsDialog(Bundle b) { // [OOP: Encapsulation] Private helper method showBundleDetailsDialog encapsulating internal UI/business logic
        StringBuilder details = new StringBuilder(); // Instantiates object or helper structure
        details.append("Bundle #").append(b.getBundleId()).append(": ").append(b.getBundleName()).append("\n"); // Executes UI or application statement
        details.append(String.format("Price: PHP %,.2f\n\nItems:\n", b.getPriceCentavos() / 100.0)); // Executes UI or application statement
        b.getItems().forEach(item -> // Executes UI or application statement
            details.append(" - ").append(item.getProductName()).append(" x").append(item.getQuantity()).append("\n") // Executes UI or application statement
        );

        Object[] options = {"Close", "Edit Bundle", "Deactivate Bundle"}; // Assigns or updates variable/field value
        int choice = JOptionPane.showOptionDialog(this, details.toString(), "Bundle Details", // Displays a modal dialog prompt or notification to the user
            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]); // Executes UI or application statement
        if (choice == 1) { // Conditional branch checking state or validation rule
            handleEditBundle(b); // Executes UI or application statement
        } else if (choice == 2) { // Alternative conditional branch
            try { // Begins exception-handling block for service/database operations
                bundleService.deactivateBundle(b.getBundleId()); // Executes UI or application statement
                loadPromosData(); // Executes UI or application statement
                JOptionPane.showMessageDialog(this, "Bundle deactivated.", "Promos", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        }
    }

    private void handleEditBundle(Bundle existing) { // [OOP: Encapsulation] Private helper method handleEditBundle encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || bundleService == null || productService == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Product> products = productService.getAllProducts(); // Assigns or updates variable/field value
            if (products.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No active products available.", "Edit Bundle", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            java.util.Map<Integer, Integer> existingQty = new java.util.HashMap<>(); // Instantiates object or helper structure
            for (BundleItem bi : existing.getItems()) { // Iterates over collection or index range
                existingQty.put(bi.getProductId(), bi.getQuantity()); // Executes UI or application statement
            }

            JTextField nameField = new JTextField(existing.getBundleName()); // Instantiates object or helper structure
            JTextField priceField = new JTextField(String.format("%.2f", existing.getPriceCentavos() / 100.0)); // Instantiates object or helper structure

            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                new String[]{"Include", "ID", "Product Name", "Stock", "Bundle Qty"}, 0 // Executes UI or application statement
            ) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public Class<?> getColumnClass(int columnIndex) { // Public method getColumnClass
                    return switch (columnIndex) { // Returns result or exits current method
                        case 0 -> Boolean.class; // Switch case branch
                        case 1, 3, 4 -> Integer.class; // Switch case branch
                        default -> String.class; // Switch case branch
                    };
                }

                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return column == 0 || column == 4; // Returns result or exits current method
                }
            };

            for (Product p : products) { // Iterates over collection or index range
                Integer q = existingQty.get(p.getProductId()); // Assigns or updates variable/field value
                model.addRow(new Object[]{q != null, p.getProductId(), p.getProductName(), p.getQuantity(), q != null ? q : 1}); // Appends a data row to the table model
            }

            javax.swing.JTable itemTable = new javax.swing.JTable(model); // Instantiates Swing UI component
            itemTable.setRowHeight(24); // Configures JTable display and selection properties
            itemTable.getColumnModel().getColumn(0).setMaxWidth(60); // Executes UI or application statement
            itemTable.getColumnModel().getColumn(1).setMaxWidth(50); // Executes UI or application statement
            itemTable.getColumnModel().getColumn(3).setMaxWidth(65); // Executes UI or application statement
            itemTable.getColumnModel().getColumn(4).setMaxWidth(85); // Executes UI or application statement

            javax.swing.JScrollPane tableScroll = new javax.swing.JScrollPane(itemTable); // Instantiates Swing UI component
            tableScroll.setPreferredSize(new java.awt.Dimension(460, 180)); // Configures component sizing constraints

            JPanel topFields = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
            topFields.add(new JLabel("Bundle Name:")); // Adds child component or item to container/collection
            topFields.add(nameField); // Adds child component or item to container/collection
            topFields.add(new JLabel("Bundle Price (PHP):")); // Adds child component or item to container/collection
            topFields.add(priceField); // Adds child component or item to container/collection

            JPanel container = new JPanel(new java.awt.BorderLayout(0, 10)); // Instantiates object or helper structure
            container.add(topFields, java.awt.BorderLayout.NORTH); // Adds child component or item to container/collection
            container.add(new JLabel("Update products & quantities:"), java.awt.BorderLayout.CENTER); // Adds child component or item to container/collection
            container.add(tableScroll, java.awt.BorderLayout.SOUTH); // Adds child component or item to container/collection

            int result = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                this, container, "Edit Bundle #" + existing.getBundleId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE // Executes UI or application statement
            );
            if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
                return; // Exits method early
            }
            if (itemTable.isEditing()) { // Conditional branch checking state or validation rule
                itemTable.getCellEditor().stopCellEditing(); // Executes UI or application statement
            }

            long priceCentavos = Math.round(Double.parseDouble(priceField.getText().trim()) * 100); // Assigns or updates variable/field value
            List<BundleItem> items = new ArrayList<>(); // Instantiates object or helper structure
            for (int r = 0; r < model.getRowCount(); r++) { // Iterates over collection or index range
                if (Boolean.TRUE.equals(model.getValueAt(r, 0))) { // Conditional branch checking state or validation rule
                    Object qtyObj = model.getValueAt(r, 4); // Assigns or updates variable/field value
                    int qty = qtyObj instanceof Number ? ((Number) qtyObj).intValue() : Integer.parseInt(qtyObj.toString().trim()); // Assigns or updates variable/field value
                    if (qty <= 0) { // Conditional branch checking state or validation rule
                        JOptionPane.showMessageDialog(this, "Bundle quantity must be > 0.", "Edit Bundle", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
                        return; // Exits method early
                    }
                    Product p = products.get(r); // Assigns or updates variable/field value
                    items.add(new BundleItem(p.getProductId(), p.getProductName(), qty)); // Adds child component or item to container/collection
                }
            }
            if (items.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Select at least one product.", "Edit Bundle", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            bundleService.updateBundle(new Bundle(existing.getBundleId(), nameField.getText(), priceCentavos, existing.isActive(), items)); // Executes UI or application statement
            loadPromosData(); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Bundle updated successfully!", "Promos", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (NumberFormatException nfe) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Enter valid numbers for price and quantities.", "Edit Bundle", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Edit Bundle", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void handleManageBundles() { // [OOP: Encapsulation] Private helper method handleManageBundles encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || bundleService == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "All Active Bundles", true); // Instantiates Swing UI component
        dialog.setLayout(new java.awt.BorderLayout(8, 8)); // Assigns layout manager to container

        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
            new String[]{"ID", "Bundle Name", "Price (PHP)", "Items"}, 0 // Executes UI or application statement
        ) { // Opens code block
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                return false; // Returns result or exits current method
            }
        };
        javax.swing.JTable table = new javax.swing.JTable(model); // Instantiates Swing UI component
        table.setRowHeight(24); // Configures JTable display and selection properties
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION); // Configures JTable display and selection properties

        Runnable reload = () -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            model.setRowCount(0); // Clears existing rows from the table model
            try { // Begins exception-handling block for service/database operations
                loadedBundles = bundleService.getAllBundles(); // Assigns or updates variable/field value
                for (Bundle b : loadedBundles) { // Iterates over collection or index range
                    String summary = b.getItems().stream() // Executes UI or application statement
                        .map(i -> i.getProductName() + " x" + i.getQuantity()) // Executes UI or application statement
                        .reduce((a, c) -> a + ", " + c).orElse("-"); // Executes UI or application statement
                    model.addRow(new Object[]{ // Appends a data row to the table model
                        b.getBundleId(), // Executes UI or application statement
                        b.getBundleName(), // Executes UI or application statement
                        String.format("PHP %,.2f", b.getPriceCentavos() / 100.0), // Executes UI or application statement
                        summary // Executes UI or application statement
                    });
                }
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Bundles", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        };
        reload.run(); // Executes UI or application statement

        javax.swing.JButton btnEdit = new javax.swing.JButton("Edit"); // Instantiates Swing UI component
        javax.swing.JButton btnDeactivate = new javax.swing.JButton("Deactivate"); // Instantiates Swing UI component
        javax.swing.JButton btnReactivate = new javax.swing.JButton("Reactivate by ID"); // Instantiates Swing UI component
        javax.swing.JButton btnClose = new javax.swing.JButton("Close"); // Instantiates Swing UI component

        btnEdit.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) return; // Conditional branch checking state or validation rule
            int id = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                Bundle b = bundleService.getBundleById(id); // Assigns or updates variable/field value
                if (b != null) { // Conditional branch checking state or validation rule
                    handleEditBundle(b); // Executes UI or application statement
                    reload.run(); // Executes UI or application statement
                }
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Bundles", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnDeactivate.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) return; // Conditional branch checking state or validation rule
            int id = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                bundleService.deactivateBundle(id); // Executes UI or application statement
                reload.run(); // Executes UI or application statement
                loadPromosData(); // Executes UI or application statement
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Bundles", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnReactivate.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            String input = JOptionPane.showInputDialog(dialog, "Enter Bundle ID to reactivate:"); // Displays a modal dialog prompt or notification to the user
            if (input == null || input.isBlank()) return; // Conditional branch checking state or validation rule
            try { // Begins exception-handling block for service/database operations
                int id = Integer.parseInt(input.trim()); // Assigns or updates variable/field value
                bundleService.reactivateBundle(id); // Executes UI or application statement
                reload.run(); // Executes UI or application statement
                loadPromosData(); // Executes UI or application statement
                JOptionPane.showMessageDialog(dialog, "Bundle #" + id + " reactivated."); // Displays a modal dialog prompt or notification to the user
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Bundles", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnClose.addActionListener(e -> dialog.dispose()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JPanel btnBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT)); // Instantiates object or helper structure
        btnBar.add(btnEdit); // Adds child component or item to container/collection
        btnBar.add(btnDeactivate); // Adds child component or item to container/collection
        btnBar.add(btnReactivate); // Adds child component or item to container/collection
        btnBar.add(btnClose); // Adds child component or item to container/collection

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(table); // Instantiates Swing UI component
        scroll.setPreferredSize(new java.awt.Dimension(640, 260)); // Configures component sizing constraints
        dialog.add(scroll, java.awt.BorderLayout.CENTER); // Adds child component or item to container/collection
        dialog.add(btnBar, java.awt.BorderLayout.SOUTH); // Adds child component or item to container/collection
        dialog.pack(); // Executes UI or application statement
        dialog.setLocationRelativeTo(this); // Executes UI or application statement
        dialog.setVisible(true); // Updates window or component visibility
    }

    private void handleManagePreOrders() { // [OOP: Encapsulation] Private helper method handleManagePreOrders encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || preOrderService == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Manage Pre-Orders", true); // Instantiates Swing UI component
        dialog.setLayout(new java.awt.BorderLayout(8, 8)); // Assigns layout manager to container

        JComboBox<String> filterBox = new JComboBox<>(new String[]{"ALL", "PENDING", "READY", "FULFILLED", "CANCELLED"}); // Instantiates object or helper structure
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
            new String[]{"Order ID", "Customer", "Contact", "Target", "Qty", "Total (PHP)", "Status", "Notes"}, 0 // Executes UI or application statement
        ) { // Opens code block
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                return false; // Returns result or exits current method
            }
        };
        javax.swing.JTable table = new javax.swing.JTable(model); // Instantiates Swing UI component
        table.setRowHeight(24); // Configures JTable display and selection properties
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION); // Configures JTable display and selection properties

        Runnable reload = () -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            model.setRowCount(0); // Clears existing rows from the table model
            try { // Begins exception-handling block for service/database operations
                List<PreOrder> orders = switch (filterBox.getSelectedIndex()) { // Dispatches branch based on value
                    case 1 -> preOrderService.getPendingOrders(); // Switch case branch
                    case 2 -> preOrderService.getReadyOrders(); // Switch case branch
                    case 3 -> preOrderService.getOrdersByStatus(PreOrderStatus.FULFILLED); // Switch case branch
                    case 4 -> preOrderService.getOrdersByStatus(PreOrderStatus.CANCELLED); // Switch case branch
                    default -> preOrderService.getAllOrders(); // Switch case branch
                };
                for (PreOrder o : orders) { // Iterates over collection or index range
                    model.addRow(new Object[]{ // Appends a data row to the table model
                        o.getOrderId(), // Executes UI or application statement
                        o.getCustomerName(), // Executes UI or application statement
                        o.getContactNumber(), // Executes UI or application statement
                        o.getBundleId() != null ? "Bundle #" + o.getBundleId() : "Prod #" + o.getProductId(), // Executes UI or application statement
                        o.getQuantity(), // Executes UI or application statement
                        String.format("PHP %,.2f", o.getTotalCentavos() / 100.0), // Executes UI or application statement
                        o.getStatus().name(), // Executes UI or application statement
                        o.getNotes() // Executes UI or application statement
                    });
                }
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Pre-Orders", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        };
        filterBox.addActionListener(e -> reload.run()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        reload.run(); // Executes UI or application statement

        JPanel topBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT)); // Instantiates object or helper structure
        topBar.add(new JLabel("Status Filter:")); // Adds child component or item to container/collection
        topBar.add(filterBox); // Adds child component or item to container/collection

        javax.swing.JButton btnDetails = new javax.swing.JButton("View Details"); // Instantiates Swing UI component
        javax.swing.JButton btnReady = new javax.swing.JButton("Mark Ready"); // Instantiates Swing UI component
        javax.swing.JButton btnFulfill = new javax.swing.JButton("Fulfill Order"); // Instantiates Swing UI component
        javax.swing.JButton btnCancel = new javax.swing.JButton("Cancel Order"); // Instantiates Swing UI component
        javax.swing.JButton btnClose = new javax.swing.JButton("Close"); // Instantiates Swing UI component

        btnDetails.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) return; // Conditional branch checking state or validation rule
            int id = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                PreOrder o = preOrderService.getOrderById(id); // Assigns or updates variable/field value
                String msg = "Order: PO-" + o.getOrderId() // Executes UI or application statement
                    + "\nCustomer: " + o.getCustomerName() // Executes UI or application statement
                    + "\nContact: " + o.getContactNumber() // Executes UI or application statement
                    + "\nItem: " + (o.getBundleId() != null ? "Bundle #" + o.getBundleId() : "Product #" + o.getProductId()) // Executes UI or application statement
                    + "\nQuantity: " + o.getQuantity() // Executes UI or application statement
                    + String.format("\nTotal: PHP %,.2f", o.getTotalCentavos() / 100.0) // Executes UI or application statement
                    + "\nStatus: " + o.getStatus() // Executes UI or application statement
                    + "\nNotes: " + o.getNotes(); // Executes UI or application statement
                JOptionPane.showMessageDialog(dialog, msg, "Pre-Order Details", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Pre-Orders", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnReady.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) return; // Conditional branch checking state or validation rule
            int id = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                preOrderService.markReady(id); // Executes UI or application statement
                reload.run(); // Executes UI or application statement
                loadPromosData(); // Executes UI or application statement
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Pre-Orders", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnFulfill.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) return; // Conditional branch checking state or validation rule
            int id = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                PreOrder o = preOrderService.getOrderById(id); // Assigns or updates variable/field value
                int deduct = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                    dialog, // Executes UI or application statement
                    "Record this pre-order as a completed sale and deduct inventory stock?", // Executes UI or application statement
                    "Fulfill PO-" + id, // Executes UI or application statement
                    JOptionPane.YES_NO_CANCEL_OPTION // Executes UI or application statement
                );
                if (deduct == JOptionPane.CANCEL_OPTION) return; // Conditional branch checking state or validation rule
                if (deduct == JOptionPane.YES_OPTION && salesService != null) { // Conditional branch checking state or validation rule
                    long unitPrice = o.getQuantity() > 0 ? (o.getTotalCentavos() / o.getQuantity()) : o.getTotalCentavos(); // Assigns or updates variable/field value
                    SaleItem si = o.getBundleId() != null // Executes UI or application statement
                        ? SaleItem.forBundle(o.getBundleId(), "Bundle #" + o.getBundleId(), unitPrice, o.getQuantity(), o.getTotalCentavos()) // Executes UI or application statement
                        : new SaleItem(o.getProductId(), "Product #" + o.getProductId(), unitPrice, o.getQuantity(), o.getTotalCentavos()); // Executes UI or application statement
                    salesService.recordSale(java.util.List.of(si)); // Executes UI or application statement
                }
                preOrderService.fulfillOrder(id); // Executes UI or application statement
                reload.run(); // Executes UI or application statement
                loadPromosData(); // Executes UI or application statement
                JOptionPane.showMessageDialog(dialog, "Pre-order PO-" + id + " fulfilled!"); // Displays a modal dialog prompt or notification to the user
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Pre-Orders", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnCancel.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) return; // Conditional branch checking state or validation rule
            int id = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                preOrderService.cancelOrder(id); // Executes UI or application statement
                reload.run(); // Executes UI or application statement
                loadPromosData(); // Executes UI or application statement
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Pre-Orders", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });

        btnClose.addActionListener(e -> dialog.dispose()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JPanel btnBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT)); // Instantiates object or helper structure
        btnBar.add(btnDetails); // Adds child component or item to container/collection
        btnBar.add(btnReady); // Adds child component or item to container/collection
        btnBar.add(btnFulfill); // Adds child component or item to container/collection
        btnBar.add(btnCancel); // Adds child component or item to container/collection
        btnBar.add(btnClose); // Adds child component or item to container/collection

        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(table); // Instantiates Swing UI component
        scroll.setPreferredSize(new java.awt.Dimension(780, 320)); // Configures component sizing constraints
        dialog.add(topBar, java.awt.BorderLayout.NORTH); // Adds child component or item to container/collection
        dialog.add(scroll, java.awt.BorderLayout.CENTER); // Adds child component or item to container/collection
        dialog.add(btnBar, java.awt.BorderLayout.SOUTH); // Adds child component or item to container/collection
        dialog.pack(); // Executes UI or application statement
        dialog.setLocationRelativeTo(this); // Executes UI or application statement
        dialog.setVisible(true); // Updates window or component visibility
    }

    private void handleCreateBundle() { // [OOP: Encapsulation] Private helper method handleCreateBundle encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || bundleService == null || productService == null) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "No active user session.", "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Product> products = productService.getAllProducts(); // Assigns or updates variable/field value
            if (products.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No active products available to include in a bundle.", "Add Bundle", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            JTextField nameField = new JTextField(); // Instantiates object or helper structure
            JTextField priceField = new JTextField(); // Instantiates object or helper structure

            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                new String[]{"Include", "ID", "Product Name", "Stock", "Bundle Qty"}, 0 // Executes UI or application statement
            ) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public Class<?> getColumnClass(int columnIndex) { // Public method getColumnClass
                    return switch (columnIndex) { // Returns result or exits current method
                        case 0 -> Boolean.class; // Switch case branch
                        case 1, 3, 4 -> Integer.class; // Switch case branch
                        default -> String.class; // Switch case branch
                    };
                }

                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return column == 0 || column == 4; // Returns result or exits current method
                }
            };

            for (Product p : products) { // Iterates over collection or index range
                model.addRow(new Object[]{Boolean.FALSE, p.getProductId(), p.getProductName(), p.getQuantity(), 1}); // Appends a data row to the table model
            }

            javax.swing.JTable itemTable = new javax.swing.JTable(model); // Instantiates Swing UI component
            itemTable.setRowHeight(24); // Configures JTable display and selection properties
            itemTable.getColumnModel().getColumn(0).setMaxWidth(60); // Executes UI or application statement
            itemTable.getColumnModel().getColumn(1).setMaxWidth(50); // Executes UI or application statement
            itemTable.getColumnModel().getColumn(3).setMaxWidth(65); // Executes UI or application statement
            itemTable.getColumnModel().getColumn(4).setMaxWidth(85); // Executes UI or application statement

            javax.swing.JScrollPane tableScroll = new javax.swing.JScrollPane(itemTable); // Instantiates Swing UI component
            tableScroll.setPreferredSize(new java.awt.Dimension(460, 180)); // Configures component sizing constraints

            JPanel topFields = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
            topFields.add(new JLabel("Bundle Name:")); // Adds child component or item to container/collection
            topFields.add(nameField); // Adds child component or item to container/collection
            topFields.add(new JLabel("Bundle Price (PHP):")); // Adds child component or item to container/collection
            topFields.add(priceField); // Adds child component or item to container/collection

            JPanel container = new JPanel(new java.awt.BorderLayout(0, 10)); // Instantiates object or helper structure
            container.add(topFields, java.awt.BorderLayout.NORTH); // Adds child component or item to container/collection
            container.add(new JLabel("Select products & quantities to include:"), java.awt.BorderLayout.CENTER); // Adds child component or item to container/collection
            container.add(tableScroll, java.awt.BorderLayout.SOUTH); // Adds child component or item to container/collection

            int result = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                this, container, "Create New Bundle (Multi-Item)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE // Executes UI or application statement
            );
            if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
                return; // Exits method early
            }
            if (itemTable.isEditing()) { // Conditional branch checking state or validation rule
                itemTable.getCellEditor().stopCellEditing(); // Executes UI or application statement
            }

            long priceCentavos = Math.round(Double.parseDouble(priceField.getText().trim()) * 100); // Assigns or updates variable/field value
            List<BundleItem> items = new ArrayList<>(); // Instantiates object or helper structure
            for (int r = 0; r < model.getRowCount(); r++) { // Iterates over collection or index range
                boolean selected = Boolean.TRUE.equals(model.getValueAt(r, 0)); // Assigns or updates variable/field value
                if (selected) { // Conditional branch checking state or validation rule
                    Object qtyObj = model.getValueAt(r, 4); // Assigns or updates variable/field value
                    int qty = qtyObj instanceof Number ? ((Number) qtyObj).intValue() : Integer.parseInt(qtyObj.toString().trim()); // Assigns or updates variable/field value
                    if (qty <= 0) { // Conditional branch checking state or validation rule
                        JOptionPane.showMessageDialog(this, "Bundle quantity must be > 0 for all selected items.", "Add Bundle", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
                        return; // Exits method early
                    }
                    Product p = products.get(r); // Assigns or updates variable/field value
                    items.add(new BundleItem(p.getProductId(), p.getProductName(), qty)); // Adds child component or item to container/collection
                }
            }

            if (items.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Please select at least one product for the bundle.", "Add Bundle", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            bundleService.createBundle(new Bundle(nameField.getText(), priceCentavos, items)); // Executes UI or application statement
            loadPromosData(); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, "Bundle created with " + items.size() + " item(s)!", "Promos", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (NumberFormatException nfe) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and quantities.", "Add Bundle", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Add Bundle", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void handleCreatePreOrder() { // [OOP: Encapsulation] Private helper method handleCreatePreOrder encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || preOrderService == null || productService == null) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "No active user session.", "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Product> products = productService.getAllProducts(); // Assigns or updates variable/field value
            if (loadedBundles.isEmpty() && products.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No active bundles or products available to pre-order.", "Promos", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            JComboBox<String> itemBox = new JComboBox<>(); // Instantiates object or helper structure
            List<Boolean> isBundleChoice = new ArrayList<>(); // Instantiates object or helper structure
            List<Integer> choiceIds = new ArrayList<>(); // Instantiates object or helper structure
            List<Long> choicePrices = new ArrayList<>(); // Instantiates object or helper structure

            for (Bundle b : loadedBundles) { // Iterates over collection or index range
                itemBox.addItem("[Bundle] " + b.getBundleName() + String.format(" (PHP %,.2f)", b.getPriceCentavos() / 100.0)); // Executes UI or application statement
                isBundleChoice.add(true); // Adds child component or item to container/collection
                choiceIds.add(b.getBundleId()); // Adds child component or item to container/collection
                choicePrices.add(b.getPriceCentavos()); // Adds child component or item to container/collection
            }
            for (Product p : products) { // Iterates over collection or index range
                itemBox.addItem("[Product] " + p.getProductName() + String.format(" (PHP %,.2f | Stock: %d)", p.getPriceCentavos() / 100.0, p.getQuantity())); // Executes UI or application statement
                isBundleChoice.add(false); // Adds child component or item to container/collection
                choiceIds.add(p.getProductId()); // Adds child component or item to container/collection
                choicePrices.add((long) p.getPriceCentavos()); // Adds child component or item to container/collection
            }

            JTextField customerField = new JTextField(); // Instantiates object or helper structure
            JTextField contactField = new JTextField(); // Instantiates object or helper structure
            JTextField qtyField = new JTextField("1"); // Instantiates object or helper structure
            JTextField notesField = new JTextField(); // Instantiates object or helper structure

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
            form.add(new JLabel("Customer Name:")); // Adds child component or item to container/collection
            form.add(customerField); // Adds child component or item to container/collection
            form.add(new JLabel("Contact Number:")); // Adds child component or item to container/collection
            form.add(contactField); // Adds child component or item to container/collection
            form.add(new JLabel("Bundle or Singular Product:")); // Adds child component or item to container/collection
            form.add(itemBox); // Adds child component or item to container/collection
            form.add(new JLabel("Quantity:")); // Adds child component or item to container/collection
            form.add(qtyField); // Adds child component or item to container/collection
            form.add(new JLabel("Notes:")); // Adds child component or item to container/collection
            form.add(notesField); // Adds child component or item to container/collection

            int result = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                this, form, "New Pre-Order", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE // Executes UI or application statement
            );
            if (result != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
                return; // Exits method early
            }

            int idx = itemBox.getSelectedIndex(); // Assigns or updates variable/field value
            int qty = Integer.parseInt(qtyField.getText().trim()); // Assigns or updates variable/field value
            long totalCentavos = choicePrices.get(idx) * qty; // Assigns or updates variable/field value
            Integer bundleId = isBundleChoice.get(idx) ? choiceIds.get(idx) : null; // Assigns or updates variable/field value
            Integer productId = isBundleChoice.get(idx) ? null : choiceIds.get(idx); // Assigns or updates variable/field value

            int orderId = preOrderService.createPreOrder( // Executes UI or application statement
                customerField.getText(), // Executes UI or application statement
                contactField.getText(), // Executes UI or application statement
                bundleId, // Executes UI or application statement
                productId, // Executes UI or application statement
                qty, // Executes UI or application statement
                totalCentavos, // Executes UI or application statement
                notesField.getText() // Executes UI or application statement
            );
            JOptionPane.showMessageDialog(this, "Pre-Order PO-" + orderId + " created!"); // Displays a modal dialog prompt or notification to the user
            loadPromosData(); // Executes UI or application statement
        } catch (NumberFormatException nfe) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Quantity must be a valid integer.", "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SecurityException | IllegalArgumentException | SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Promos", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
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
        jPanel2 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnDashboard = new javax.swing.JButton(); // Instantiates Swing UI component
        btnMerchInventory = new javax.swing.JButton(); // Instantiates Swing UI component
        btnPromos = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRentalService = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton5 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton6 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel3 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblPromos = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel4 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnAddBundle = new javax.swing.JButton(); // Instantiates Swing UI component
        btnAddBundleSymbol = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel5 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel8 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnBundle2 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel9 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnBundle1 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel10 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnBundle3 = new javax.swing.JButton(); // Instantiates Swing UI component
        jLabel3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel6 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel11 = new javax.swing.JPanel(); // Instantiates Swing UI component
        pnlPreOrder = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblCustomerName = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblBundleNum = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblQuantity = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblTotal = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblStatus = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel12 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lbOrderI01 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblCustomerName1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblBundleNum1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblQuantity1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblTotal1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblStatus1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel13 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lbOrderI02 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblCustomerName2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblBundleNum2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblQuantity2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblTotal2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblStatus2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel14 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lbOrderI03 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblCustomerName3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblBundleNum3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblQuantity3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblTotal3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblStatus3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel7 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel15 = new javax.swing.JPanel(); // Instantiates Swing UI component
        btnAddBundle1 = new javax.swing.JButton(); // Instantiates Swing UI component
        lblProductCode = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductDescription = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel17 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblProductCode1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductDescription1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel18 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblProductCode2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductDescription2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus5 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel19 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblProductCode3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductDescription3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus6 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus7 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel20 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lblProductCode4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductDescription4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus8 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lblProductStatus9 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel16 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jButton1 = new javax.swing.JButton(); // Instantiates Swing UI component

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE); // Configures window close behavior
        setPreferredSize(new java.awt.Dimension(1280, 800)); // Executes UI or application statement

        jPanel1.setPreferredSize(new java.awt.Dimension(1280, 800)); // Configures component sizing constraints

        jPanel2.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder(null, new java.awt.Color(192, 192, 192))); // Applies border styling or padding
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
        btnPromos.setBorder(javax.swing.BorderFactory.createEtchedBorder()); // Applies border styling or padding
        btnPromos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnPromos.setMaximumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnPromos.setMinimumSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints
        btnPromos.setPreferredSize(new java.awt.Dimension(90, 20)); // Configures component sizing constraints

        btnRentalService.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnRentalService.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        btnRentalService.setText("RENTAL SERVICE"); // Sets display text on the UI component
        btnRentalService.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0)); // Applies border styling or padding
        btnRentalService.setContentAreaFilled(false); // Configures Swing component paint behavior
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
            .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(14, 14, 14) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRentalService, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnDashboard, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnMerchInventory, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(34, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(30, 30, 30)) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(46, 46, 46)) // Configures GroupLayout positioning and spacing
                    .addComponent(btnPromos, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
        );
        jPanel2Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel2Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(199, 199, 199) // Configures GroupLayout positioning and spacing
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(6, 6, 6) // Configures GroupLayout positioning and spacing
                .addComponent(btnMerchInventory, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRentalService, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(47, 47, 47)) // Configures GroupLayout positioning and spacing
        );

        jPanel3.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color
        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 130)); // Configures component sizing constraints

        lblPromos.setFont(new java.awt.Font("Agency FB", 1, 50)); // NOI18N - Configures component font family, style, and size
        lblPromos.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        lblPromos.setText("PROMOS"); // Sets display text on the UI component
        lblPromos.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        jLabel1.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jLabel1.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel1.setText("Technicals"); // Sets display text on the UI component
        jLabel1.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment
        jLabel1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel1.setVerticalTextPosition(javax.swing.SwingConstants.TOP); // Configures component content alignment

        jLabel2.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        jLabel2.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel2.setText("Elijah Yanto"); // Sets display text on the UI component
        jLabel2.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        jLabel2.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        jLabel4.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        jLabel4.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel4.setText("Create merchandise bundles, manage promotional offers, and monitor customer pre-orders."); // Sets display text on the UI component
        jLabel4.setVerticalAlignment(javax.swing.SwingConstants.TOP); // Configures component content alignment

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3); // Instantiates Swing UI component
        jPanel3.setLayout(jPanel3Layout); // Assigns layout manager to container
        jPanel3Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 705, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(172, 172, 172) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel3Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(lblPromos, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, 0) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15)) // Configures GroupLayout positioning and spacing
        );

        jPanel4.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color

        btnAddBundle.setBackground(new java.awt.Color(218, 245, 228)); // Sets background fill color
        btnAddBundle.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnAddBundle.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnAddBundle.setText("ADD BUNDLE"); // Sets display text on the UI component
        btnAddBundle.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnAddBundle.addActionListener(this::btnAddBundleActionPerformed); // Registers an ActionListener callback on the UI control

        btnAddBundleSymbol.setFont(new java.awt.Font("Segoe UI Historic", 1, 52)); // NOI18N - Configures component font family, style, and size
        btnAddBundleSymbol.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnAddBundleSymbol.setText("+"); // Sets display text on the UI component
        btnAddBundleSymbol.setContentAreaFilled(false); // Configures Swing component paint behavior

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4); // Instantiates Swing UI component
        jPanel4.setLayout(jPanel4Layout); // Assigns layout manager to container
        jPanel4Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnAddBundleSymbol, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(40, 40, 40)) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel4Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                .addComponent(btnAddBundle) // Configures GroupLayout positioning and spacing
                .addContainerGap(17, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel4Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel4Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(34, 34, 34) // Configures GroupLayout positioning and spacing
                .addComponent(btnAddBundleSymbol, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnAddBundle) // Configures GroupLayout positioning and spacing
                .addContainerGap(28, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel5.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        btnBundle2.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnBundle2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnBundle2.setText("BUNDLE 2"); // Sets display text on the UI component
        btnBundle2.setBorder(null); // Applies border styling or padding
        btnBundle2.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnBundle2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnBundle2.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnBundle2.addActionListener(this::btnBundle2ActionPerformed); // Registers an ActionListener callback on the UI control

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8); // Instantiates Swing UI component
        jPanel8.setLayout(jPanel8Layout); // Assigns layout manager to container
        jPanel8Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel8Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(btnBundle2, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(125, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel8Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(56, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnBundle2, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );

        btnBundle1.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnBundle1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnBundle1.setText("BUNDLE 1"); // Sets display text on the UI component
        btnBundle1.setBorder(null); // Applies border styling or padding
        btnBundle1.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnBundle1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnBundle1.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9); // Instantiates Swing UI component
        jPanel9.setLayout(jPanel9Layout); // Assigns layout manager to container
        jPanel9Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel9Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(btnBundle1, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(125, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel9Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(56, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnBundle1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );

        btnBundle3.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnBundle3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnBundle3.setText("BUNDLE 3"); // Sets display text on the UI component
        btnBundle3.setBorder(null); // Applies border styling or padding
        btnBundle3.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnBundle3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnBundle3.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10); // Instantiates Swing UI component
        jPanel10.setLayout(jPanel10Layout); // Assigns layout manager to container
        jPanel10Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel10Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(btnBundle3, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(125, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel10Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(56, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnBundle3, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI Historic", 1, 24)); // NOI18N - Configures component font family, style, and size
        jLabel3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jLabel3.setText("BUNDLE SELECTION"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5); // Instantiates Swing UI component
        jPanel5.setLayout(jPanel5Layout); // Assigns layout manager to container
        jPanel5Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(31, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(21, 21, 21)) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel5Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel5Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15)) // Configures GroupLayout positioning and spacing
        );

        jPanel6.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        jPanel11.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color

        pnlPreOrder.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        pnlPreOrder.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        pnlPreOrder.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        pnlPreOrder.setText("PRE-ORDER LISTINGS"); // Sets display text on the UI component
        pnlPreOrder.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11); // Instantiates Swing UI component
        jPanel11.setLayout(jPanel11Layout); // Assigns layout manager to container
        jPanel11Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGap(0, 0, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel11Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                    .addGap(146, 146, 146) // Configures GroupLayout positioning and spacing
                    .addComponent(pnlPreOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addContainerGap(161, Short.MAX_VALUE))) // Configures GroupLayout positioning and spacing
        );
        jPanel11Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGap(0, 42, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                    .addContainerGap() // Configures GroupLayout positioning and spacing
                    .addComponent(pnlPreOrder, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addContainerGap())) // Configures GroupLayout positioning and spacing
        );

        lbOrderId.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId.setText("Order ID"); // Sets display text on the UI component

        lblCustomerName.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblCustomerName.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblCustomerName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblCustomerName.setText("Customer Name"); // Sets display text on the UI component

        lblBundleNum.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblBundleNum.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblBundleNum.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblBundleNum.setText("Bundle"); // Sets display text on the UI component

        lblQuantity.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblQuantity.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblQuantity.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblQuantity.setText("Quantity"); // Sets display text on the UI component

        lblTotal.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblTotal.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblTotal.setText("Total"); // Sets display text on the UI component

        lblStatus.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblStatus.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblStatus.setText("Status"); // Sets display text on the UI component

        lbOrderI01.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderI01.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderI01.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderI01.setText("JK-001"); // Sets display text on the UI component

        lblCustomerName1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblCustomerName1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblCustomerName1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblCustomerName1.setText("Frich Ramos"); // Sets display text on the UI component

        lblBundleNum1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblBundleNum1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblBundleNum1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblBundleNum1.setText("1"); // Sets display text on the UI component

        lblQuantity1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblQuantity1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblQuantity1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblQuantity1.setText("2"); // Sets display text on the UI component

        lblTotal1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblTotal1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblTotal1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblTotal1.setText("300.00"); // Sets display text on the UI component

        lblStatus1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblStatus1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblStatus1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblStatus1.setText("Pending"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12); // Instantiates Swing UI component
        jPanel12.setLayout(jPanel12Layout); // Assigns layout manager to container
        jPanel12Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel12Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderI01, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblCustomerName1, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblBundleNum1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblQuantity1, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblTotal1, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(14, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel12Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel12Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderI01, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblCustomerName1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblBundleNum1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblQuantity1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblTotal1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
        );

        lbOrderI02.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderI02.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderI02.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderI02.setText("JK-002"); // Sets display text on the UI component

        lblCustomerName2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblCustomerName2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblCustomerName2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblCustomerName2.setText("Kyla Tychingco"); // Sets display text on the UI component

        lblBundleNum2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblBundleNum2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblBundleNum2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblBundleNum2.setText("2"); // Sets display text on the UI component

        lblQuantity2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblQuantity2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblQuantity2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblQuantity2.setText("1"); // Sets display text on the UI component

        lblTotal2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblTotal2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblTotal2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblTotal2.setText("150.00"); // Sets display text on the UI component

        lblStatus2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblStatus2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblStatus2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblStatus2.setText("Pending"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13); // Instantiates Swing UI component
        jPanel13.setLayout(jPanel13Layout); // Assigns layout manager to container
        jPanel13Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderI02, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblCustomerName2, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblBundleNum2, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblQuantity2, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblTotal2, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblStatus2, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(14, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel13Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderI02, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblCustomerName2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblBundleNum2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblQuantity2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblTotal2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblStatus2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
        );

        lbOrderI03.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderI03.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderI03.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderI03.setText("JK-003"); // Sets display text on the UI component

        lblCustomerName3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblCustomerName3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblCustomerName3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblCustomerName3.setText("Elijah Yanto"); // Sets display text on the UI component

        lblBundleNum3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblBundleNum3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblBundleNum3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblBundleNum3.setText("3"); // Sets display text on the UI component

        lblQuantity3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblQuantity3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblQuantity3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblQuantity3.setText("3"); // Sets display text on the UI component

        lblTotal3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblTotal3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblTotal3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblTotal3.setText("450.00"); // Sets display text on the UI component

        lblStatus3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblStatus3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblStatus3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblStatus3.setText("Pending"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14); // Instantiates Swing UI component
        jPanel14.setLayout(jPanel14Layout); // Assigns layout manager to container
        jPanel14Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel14Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderI03, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblCustomerName3, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblBundleNum3, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblQuantity3, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblTotal3, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblStatus3, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(14, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel14Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel14Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderI03, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblCustomerName3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblBundleNum3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblQuantity3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblTotal3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblStatus3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6); // Instantiates Swing UI component
        jPanel6.setLayout(jPanel6Layout); // Assigns layout manager to container
        jPanel6Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(12, 12, 12) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(lbOrderId, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(lblCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(lblBundleNum, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(lblQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                            .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                        .addGap(12, 12, 12))) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel6Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblCustomerName, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblBundleNum, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(71, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel7.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        jPanel15.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color

        btnAddBundle1.setBackground(new java.awt.Color(218, 245, 228)); // Sets background fill color
        btnAddBundle1.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        btnAddBundle1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnAddBundle1.setText("STOCK INVENTORY"); // Sets display text on the UI component
        btnAddBundle1.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnAddBundle1.addActionListener(this::btnAddBundle1ActionPerformed); // Registers an ActionListener callback on the UI control

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15); // Instantiates Swing UI component
        jPanel15.setLayout(jPanel15Layout); // Assigns layout manager to container
        jPanel15Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(26, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(btnAddBundle1, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(25, 25, 25)) // Configures GroupLayout positioning and spacing
        );
        jPanel15Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel15Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(btnAddBundle1) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        lblProductCode.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductCode.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductCode.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductCode.setText("Code"); // Sets display text on the UI component

        lblProductDescription.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductDescription.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductDescription.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductDescription.setText("Description"); // Sets display text on the UI component

        lblProductStatus.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus.setText("Status"); // Sets display text on the UI component

        lblProductStatus1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductStatus1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus1.setText("Quantity"); // Sets display text on the UI component

        lblProductCode1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductCode1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductCode1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductCode1.setText("K1"); // Sets display text on the UI component

        lblProductDescription1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductDescription1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductDescription1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductDescription1.setText("Keychain"); // Sets display text on the UI component

        lblProductStatus2.setBackground(new java.awt.Color(254, 225, 224)); // Sets background fill color
        lblProductStatus2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus2.setForeground(new java.awt.Color(224, 46, 42)); // Sets foreground text color
        lblProductStatus2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus2.setText("Low"); // Sets display text on the UI component
        lblProductStatus2.setOpaque(true); // Configures Swing component paint behavior

        lblProductStatus3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductStatus3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus3.setText("7"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17); // Instantiates Swing UI component
        jPanel17.setLayout(jPanel17Layout); // Assigns layout manager to container
        jPanel17Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel17Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductCode1) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductDescription1, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel17Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel17Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductCode1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductDescription1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(7, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        lblProductCode2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductCode2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductCode2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductCode2.setText("L1"); // Sets display text on the UI component

        lblProductDescription2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductDescription2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductDescription2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductDescription2.setText("Lanyards"); // Sets display text on the UI component

        lblProductStatus4.setBackground(new java.awt.Color(254, 225, 224)); // Sets background fill color
        lblProductStatus4.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus4.setForeground(new java.awt.Color(224, 46, 42)); // Sets foreground text color
        lblProductStatus4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus4.setText("Low"); // Sets display text on the UI component
        lblProductStatus4.setOpaque(true); // Configures Swing component paint behavior

        lblProductStatus5.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus5.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductStatus5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus5.setText("2"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18); // Instantiates Swing UI component
        jPanel18.setLayout(jPanel18Layout); // Assigns layout manager to container
        jPanel18Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel18Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductCode2) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductDescription2, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus4, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus5, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel18Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel18Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductCode2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductDescription2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus4, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus5, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(7, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        lblProductCode3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductCode3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductCode3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductCode3.setText("BP1"); // Sets display text on the UI component

        lblProductDescription3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductDescription3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductDescription3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductDescription3.setText("Button Pins"); // Sets display text on the UI component

        lblProductStatus6.setBackground(new java.awt.Color(254, 243, 199)); // Sets background fill color
        lblProductStatus6.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus6.setForeground(new java.awt.Color(180, 83, 9)); // Sets foreground text color
        lblProductStatus6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus6.setText("Mid"); // Sets display text on the UI component
        lblProductStatus6.setOpaque(true); // Configures Swing component paint behavior

        lblProductStatus7.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus7.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductStatus7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus7.setText("7"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19); // Instantiates Swing UI component
        jPanel19.setLayout(jPanel19Layout); // Assigns layout manager to container
        jPanel19Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel19Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductCode3) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductDescription3, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus6, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus7, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel19Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel19Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductCode3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductDescription3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus6, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus7, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(7, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        lblProductCode4.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductCode4.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductCode4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductCode4.setText("S1"); // Sets display text on the UI component

        lblProductDescription4.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductDescription4.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductDescription4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductDescription4.setText("Shirts"); // Sets display text on the UI component

        lblProductStatus8.setBackground(new java.awt.Color(218, 245, 228)); // Sets background fill color
        lblProductStatus8.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus8.setForeground(new java.awt.Color(21, 128, 61)); // Sets foreground text color
        lblProductStatus8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus8.setText("High"); // Sets display text on the UI component
        lblProductStatus8.setOpaque(true); // Configures Swing component paint behavior

        lblProductStatus9.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lblProductStatus9.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lblProductStatus9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lblProductStatus9.setText("7"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20); // Instantiates Swing UI component
        jPanel20.setLayout(jPanel20Layout); // Assigns layout manager to container
        jPanel20Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel20Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductCode4) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductDescription4, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus8, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(lblProductStatus9, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel20Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel20Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductCode4, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductDescription4, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus8, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus9, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(7, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7); // Instantiates Swing UI component
        jPanel7.setLayout(jPanel7Layout); // Assigns layout manager to container
        jPanel7Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel7Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(21, 21, 21) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(lblProductCode) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lblProductDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lblProductStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lblProductStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel17, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel18, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel19, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel20, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(20, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel7Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel7Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(16, 16, 16) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductCode, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lblProductStatus1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(118, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel16.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color

        jButton1.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color
        jButton1.setFont(new java.awt.Font("Segoe UI Historic", 1, 24)); // NOI18N - Configures component font family, style, and size
        jButton1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jButton1.setText("ADD NEW ORDER"); // Sets display text on the UI component
        jButton1.setBorder(null); // Applies border styling or padding
        jButton1.setContentAreaFilled(false); // Configures Swing component paint behavior
        jButton1.addActionListener(this::jButton1ActionPerformed); // Registers an ActionListener callback on the UI control

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16); // Instantiates Swing UI component
        jPanel16.setLayout(jPanel16Layout); // Assigns layout manager to container
        jPanel16Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel16Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(31, 31, 31) // Configures GroupLayout positioning and spacing
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 487, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(59, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel16Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(24, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(19, 19, 19)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1); // Instantiates Swing UI component
        jPanel1.setLayout(jPanel1Layout); // Assigns layout manager to container
        jPanel1Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addGap(31, 31, 31) // Configures GroupLayout positioning and spacing
                                        .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                                .addGap(8, 8, 8)) // Configures GroupLayout positioning and spacing
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addGap(46, 46, 46) // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addGap(20, 20, 20))))) // Configures GroupLayout positioning and spacing
                .addContainerGap()) // Configures GroupLayout positioning and spacing
        );
        jPanel1Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(24, 24, 24) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(27, 27, 27)) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(20, 20, 20) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(0, 0, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 19, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(27, 27, 27)))) // Configures GroupLayout positioning and spacing
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane()); // Instantiates Swing UI component
        getContentPane().setLayout(layout); // Assigns layout manager to container
        layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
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
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton5ActionPerformed - Executes UI or application statement

    private void btnAddBundleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddBundleActionPerformed - [OOP: Encapsulation] Private helper method btnAddBundleActionPerformed encapsulating internal UI/business logic
        handleCreateBundle(); // Executes UI or application statement
    }//GEN-LAST:event_btnAddBundleActionPerformed - Executes UI or application statement

    private void btnBundle2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBundle2ActionPerformed - [OOP: Encapsulation] Private helper method btnBundle2ActionPerformed encapsulating internal UI/business logic
        showBundleDetails(1); // Executes UI or application statement
    }//GEN-LAST:event_btnBundle2ActionPerformed - Executes UI or application statement

    private void btnAddBundle1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddBundle1ActionPerformed - [OOP: Encapsulation] Private helper method btnAddBundle1ActionPerformed encapsulating internal UI/business logic
        new MerchInventoryPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
        this.dispose(); // Closes and disposes the current frame
    }//GEN-LAST:event_btnAddBundle1ActionPerformed - Executes UI or application statement

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed - [OOP: Encapsulation] Private helper method jButton1ActionPerformed encapsulating internal UI/business logic
        handleCreatePreOrder(); // Executes UI or application statement
    }//GEN-LAST:event_jButton1ActionPerformed - Executes UI or application statement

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
        java.awt.EventQueue.invokeLater(() -> new PromosPanel().setVisible(true)); // [OOP: Composition] Opens target application frame
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddBundle; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnAddBundle1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnAddBundleSymbol; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnBundle1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnBundle2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnBundle3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnDashboard; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnMerchInventory; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRentalService; // [OOP: Encapsulation / Composition] Private service or session reference
    private javax.swing.JButton jButton1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel11; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel12; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel13; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel14; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel15; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel16; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel17; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel18; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel19; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel20; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderI01; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderI02; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderI03; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblBundleNum; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblBundleNum1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblBundleNum2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblBundleNum3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblCustomerName; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblCustomerName1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblCustomerName2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblCustomerName3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductCode; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductCode1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductCode2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductCode3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductCode4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductDescription; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductDescription1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductDescription2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductDescription3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductDescription4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblProductStatus9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblQuantity; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblQuantity1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblQuantity2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblQuantity3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblStatus; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblStatus1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblStatus2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblStatus3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblTotal; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblTotal1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblTotal2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblTotal3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel pnlPreOrder; // [OOP: Encapsulation] Private instance field hidden from external classes
    // End of variables declaration//GEN-END:variables
}
