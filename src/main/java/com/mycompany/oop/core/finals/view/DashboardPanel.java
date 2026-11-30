package com.mycompany.oop.core.finals.view;

import com.mycompany.oop.core.finals.model.Bundle;
import com.mycompany.oop.core.finals.model.Product;
import com.mycompany.oop.core.finals.model.Rental;
import com.mycompany.oop.core.finals.model.RentalStatus;
import com.mycompany.oop.core.finals.model.Sale;
import com.mycompany.oop.core.finals.model.SaleItem;
import com.mycompany.oop.core.finals.model.StockMovement;
import com.mycompany.oop.core.finals.model.StockStatus;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.AuthorizationService;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.service.BundleService;
import com.mycompany.oop.core.finals.service.InventoryService;
import com.mycompany.oop.core.finals.service.ProductService;
import com.mycompany.oop.core.finals.service.RentalService;
import com.mycompany.oop.core.finals.service.SalesService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: Main dashboard Swing JFrame that provides a consolidated overview of CORE operations,
 * including total sales summary, rental calendar, low-stock indicators, recent activity feed,
 * and navigation to all sub-modules (Merch Inventory, Promos, Rental Service, Sales Report).
 *
 * OOP Pillars & Concepts Used in This File:
 * - Inheritance: Extends javax.swing.JFrame to inherit top-level Swing window behavior.
 * - Encapsulation: Private session, service, and UI state fields (cachedRentals, cachedProducts,
 *   currentMonth, selectedDate) hide internal dashboard state from external classes.
 * - Abstraction: Delegates product, inventory, sales, bundle, and rental operations to their
 *   respective service layers, hiding CSV/DB and business-rule details from the UI.
 * - Composition / Aggregation: Has-a UserSession, AuthorizationService, ProductService,
 *   InventoryService, SalesService, BundleService, and RentalService.
 * - Polymorphism (Method Overloading): Overloads navigation helper methods for different panel types.
 * - Polymorphism (Lambda / Functional Interface): Uses lambda expressions as ActionListener
 *   implementations for all navigation buttons and calendar interactions.
 *
 * @author Frich Ramos
 */
public class DashboardPanel extends javax.swing.JFrame { // [OOP: Inheritance] Extends javax.swing.JFrame to inherit top-level Swing window behavior
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DashboardPanel.class.getName()); // [OOP: Encapsulation] Private class-level constant
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy"); // [OOP: Encapsulation] Private class-level constant

    private UserSession session; // [OOP: Encapsulation / Composition] Private service or session reference
    private AuthorizationService authService; // [OOP: Encapsulation / Composition] Private service or session reference
    private ProductService productService; // [OOP: Encapsulation / Composition] Private service or session reference
    private InventoryService inventoryService; // [OOP: Encapsulation / Composition] Private service or session reference
    private SalesService salesService; // [OOP: Encapsulation / Composition] Private service or session reference
    private BundleService bundleService; // [OOP: Encapsulation / Composition] Private service or session reference
    private final RentalService rentalService = new RentalService(); // [OOP: Encapsulation / Composition] Private component or service field

    private final JButton btnPromosNav = new JButton("PROMOS"); // [OOP: Encapsulation / Composition] Private component or service field
    private final JButton btnSalesReportNav = new JButton("SALES REPORT"); // [OOP: Encapsulation / Composition] Private component or service field
    private YearMonth currentMonth = YearMonth.now(); // [OOP: Encapsulation] Private instance field hidden from external classes
    private LocalDate selectedDate = LocalDate.now(); // [OOP: Encapsulation] Private instance field hidden from external classes
    private List<Rental> cachedRentals = new ArrayList<>(); // [OOP: Encapsulation] Private instance field hidden from external classes
    private List<Product> cachedProducts = new ArrayList<>(); // [OOP: Encapsulation] Private instance field hidden from external classes
    private List<StockMovement> cachedMovements = new ArrayList<>(); // [OOP: Encapsulation] Private instance field hidden from external classes
    private DefaultTableModel dashboardStockModel; // [OOP: Encapsulation] Private instance field hidden from external classes
    private DefaultListModel<String> activityListModel; // [OOP: Encapsulation] Private instance field hidden from external classes

    /**
     * Creates new form DashboardPanel
     */
    public DashboardPanel() { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for DashboardPanel
        this(null); // Executes UI or application statement
    }

    public DashboardPanel(UserSession session) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for DashboardPanel
        initComponents(); // Initializes NetBeans-generated Swing components
        initBackend(session); // Initializes backend services, layout polish, and event listeners
    }

    private void initBackend(UserSession session) { // [OOP: Encapsulation] Private helper method initBackend encapsulating internal UI/business logic
        this.session = session; // Assigns or updates variable/field value
        polishLayout(); // Applies custom layout styling and screen-fit adjustments
        setupDashboardWidgets(); // Executes UI or application statement
        setupListeners(); // Wires action and interaction listeners for UI controls

        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        this.authService = new AuthorizationService(session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.productService = new ProductService(authService); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.inventoryService = new InventoryService(authService, session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.salesService = new SalesService(authService, session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.bundleService = new BundleService(authService); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic

        String fullName = session.getCurrentUser().getFullName(); // Assigns or updates variable/field value
        jLabel2.setText("Welcome back, " + fullName + "!"); // Sets display text on the UI component
        jLabel5.setText(fullName); // Sets display text on the UI component
        jLabel4.setText(""); // Sets display text on the UI component
        jLabel4.setVisible(false); // Updates window or component visibility

        loadDashboardData(); // Executes UI or application statement
    }

    private void polishLayout() { // [OOP: Encapsulation] Private helper method polishLayout encapsulating internal UI/business logic
        setTitle("CORE — Dashboard"); // Executes UI or application statement
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Configures window close behavior

        Color sidebarBg = new Color(30, 30, 30); // Instantiates object or helper structure
        Color headerNavy = new Color(9, 30, 57); // Instantiates object or helper structure
        Color activeNavBg = new Color(11, 52, 90); // Instantiates object or helper structure
        Color accentIce = new Color(192, 210, 224); // Instantiates object or helper structure
        Color textLight = new Color(245, 245, 245); // Instantiates object or helper structure
        Color cardBg = new Color(227, 232, 238); // Instantiates object or helper structure
        Color subTitleBlue = new Color(33, 86, 124); // Instantiates object or helper structure

        // ── Sidebar (matched to MerchInventoryPanel & PromosPanel) ───────────
        jPanel2.setBackground(sidebarBg); // Sets background fill color
        jPanel2.setBorder(BorderFactory.createEtchedBorder(null, Color.lightGray)); // Applies border styling or padding
        jPanel2.removeAll(); // Executes UI or application statement
        jPanel2.setLayout(new BorderLayout()); // Assigns layout manager to container

        JPanel navPanel = new JPanel(); // Instantiates object or helper structure
        navPanel.setOpaque(false); // Configures Swing component paint behavior
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS)); // Assigns layout manager to container
        navPanel.setBorder(BorderFactory.createEmptyBorder(24, 16, 0, 16)); // Applies border styling or padding

        JLabel lblLogo = new JLabel(); // Instantiates object or helper structure
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT); // Executes UI or application statement
        lblLogo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86)); // Configures component sizing constraints
        lblLogo.setPreferredSize(new Dimension(210, 86)); // Configures component sizing constraints
        URL logoUrl = getClass().getResource("/com/mycompany/oop/core/finals/view/logo.png"); // Assigns or updates variable/field value
        if (logoUrl != null) { // Conditional branch checking state or validation rule
            lblLogo.setIcon(new ImageIcon(logoUrl)); // Executes UI or application statement
            lblLogo.setHorizontalAlignment(SwingConstants.CENTER); // Configures component content alignment
        } else { // Fallback branch when prior conditions are false
            lblLogo.setText("CORE"); // Sets display text on the UI component
            lblLogo.setFont(new Font("Agency FB", Font.BOLD, 36)); // Configures component font family, style, and size
            lblLogo.setForeground(accentIce); // Sets foreground text color
        }
        navPanel.add(lblLogo); // Adds child component or item to container/collection
        navPanel.add(Box.createVerticalStrut(48)); // Adds child component or item to container/collection

        // Active: DASHBOARD
        jbtnDashBoard.setText("DASHBOARD"); // Sets display text on the UI component
        styleSidebarButton(jbtnDashBoard, true, activeNavBg, accentIce, textLight); // Executes UI or application statement
        navPanel.add(jbtnDashBoard); // Adds child component or item to container/collection
        navPanel.add(Box.createVerticalStrut(6)); // Adds child component or item to container/collection

        // Inactive nav items
        jButton3.setText("MERCH INVENTORY"); // Sets display text on the UI component
        styleSidebarButton(jButton3, false, activeNavBg, accentIce, textLight); // Executes UI or application statement
        navPanel.add(jButton3); // Adds child component or item to container/collection
        navPanel.add(Box.createVerticalStrut(6)); // Adds child component or item to container/collection

        styleSidebarButton(btnPromosNav, false, activeNavBg, accentIce, textLight); // Executes UI or application statement
        navPanel.add(btnPromosNav); // Adds child component or item to container/collection
        navPanel.add(Box.createVerticalStrut(6)); // Adds child component or item to container/collection

        jButton7.setText("RENTAL SERVICE"); // Sets display text on the UI component
        styleSidebarButton(jButton7, false, activeNavBg, accentIce, textLight); // Executes UI or application statement
        navPanel.add(jButton7); // Adds child component or item to container/collection

        jPanel2.add(navPanel, BorderLayout.NORTH); // Adds child component or item to container/collection

        JPanel bottomPanel = new JPanel(); // Instantiates object or helper structure
        bottomPanel.setOpaque(false); // Configures Swing component paint behavior
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS)); // Assigns layout manager to container
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 32, 16)); // Applies border styling or padding

        jButton5.setText("Settings"); // Sets display text on the UI component
        styleSidebarButton(jButton5, false, activeNavBg, accentIce, accentIce); // Executes UI or application statement
        jButton5.setFont(new Font("Segoe UI Historic", Font.PLAIN, 12)); // Configures component font family, style, and size
        bottomPanel.add(jButton5); // Adds child component or item to container/collection
        bottomPanel.add(Box.createVerticalStrut(4)); // Adds child component or item to container/collection

        jButton6.setText("Log Out"); // Sets display text on the UI component
        styleSidebarButton(jButton6, false, activeNavBg, accentIce, accentIce); // Executes UI or application statement
        jButton6.setFont(new Font("Segoe UI Historic", Font.PLAIN, 12)); // Configures component font family, style, and size
        bottomPanel.add(jButton6); // Adds child component or item to container/collection

        jPanel2.add(bottomPanel, BorderLayout.SOUTH); // Adds child component or item to container/collection

        // ── Header (matched to MerchInventoryPanel) ──────────────────────────
        jPanel3.setBackground(headerNavy); // Sets background fill color
        jLabel2.setFont(new Font("Agency FB", Font.BOLD, 44)); // Configures component font family, style, and size
        jLabel2.setForeground(textLight); // Sets foreground text color
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 22, 650, 52)); // Adds child component or item to container/collection

        jLabel3.setFont(new Font("Segoe UI Historic", Font.PLAIN, 14)); // Configures component font family, style, and size
        jLabel3.setForeground(textLight); // Sets foreground text color
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(24, 82, 500, 24)); // Adds child component or item to container/collection

        jLabel5.setFont(new Font("Segoe UI Historic", Font.BOLD, 12)); // Configures component font family, style, and size
        jLabel5.setForeground(textLight); // Sets foreground text color
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER); // Configures component content alignment
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 56, 150, 20)); // Adds child component or item to container/collection

        jLabel4.setFont(new Font("Segoe UI Historic", Font.PLAIN, 12)); // Configures component font family, style, and size
        jLabel4.setForeground(accentIce); // Sets foreground text color
        jLabel4.setHorizontalAlignment(SwingConstants.CENTER); // Configures component content alignment
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 76, 150, 20)); // Adds child component or item to container/collection

        // ── Main Content & Cards (matched to MerchInventoryPanel) ────────────
        Color cardMedium = new Color(191, 205, 221); // Instantiates object or helper structure
        Color darkText = new Color(30, 30, 30); // Instantiates object or helper structure

        jPanel1.setBackground(textLight); // Sets background fill color
        jPanel6.setBackground(cardBg); // Sets background fill color
        jPanel7.setBackground(cardBg); // Sets background fill color
        jPanel8.setBackground(cardBg); // Sets background fill color

        jPanel14.setBackground(cardMedium); // Sets background fill color
        jPanel15.setBackground(textLight); // Sets background fill color
        jPanel9.setBackground(textLight); // Sets background fill color
        jPanel10.setBackground(textLight); // Sets background fill color
        jPanel11.setBackground(textLight); // Sets background fill color
        jPanel12.setBackground(textLight); // Sets background fill color
        jPanel13.setBackground(textLight); // Sets background fill color

        // Card section headers
        jLabel14.setFont(new Font("Segoe UI Historic", Font.BOLD, 18)); // Configures component font family, style, and size
        jLabel14.setForeground(headerNavy); // Sets foreground text color
        jLabel9.setFont(new Font("Segoe UI Historic", Font.BOLD, 14)); // Configures component font family, style, and size
        jLabel9.setForeground(subTitleBlue); // Sets foreground text color
        jLabel8.setFont(new Font("Segoe UI Historic", Font.BOLD, 18)); // Configures component font family, style, and size
        jLabel8.setForeground(headerNavy); // Sets foreground text color

        JLabel[] dayHeaders = { jLabel7, jLabel11, jLabel12, jLabel13, jLabel54, jLabel55, jLabel56 }; // Assigns or updates variable/field value
        for (JLabel dh : dayHeaders) { // Iterates over collection or index range
            dh.setFont(new Font("Segoe UI Historic", Font.BOLD, 13)); // Configures component font family, style, and size
            dh.setForeground(subTitleBlue); // Sets foreground text color
        }

        // Calendar day numbers on light card
        JLabel[] calDays = { // Opens code block
            jLabel26, jLabel66, jLabel67, jLabel68, jLabel69, jLabel70, jLabel71, // Executes UI or application statement
            jLabel72, jLabel73, jLabel74, jLabel75, jLabel76, jLabel77, jLabel78, // Executes UI or application statement
            jLabel80, jLabel81, jLabel82, jLabel83, jLabel85, jLabel86, jLabel87, // Executes UI or application statement
            jLabel88, jLabel90, jLabel91, jLabel92, jLabel93, jLabel95, jLabel96, // Executes UI or application statement
            jLabel97, jLabel98 // Executes UI or application statement
        };
        for (JLabel cd : calDays) { // Iterates over collection or index range
            cd.setForeground(subTitleBlue); // Sets foreground text color
        }

        // Total Sales card typography (matched to pnlTotalStock)
        jLabel27.setFont(new Font("Segoe UI Historic", Font.BOLD, 16)); // Configures component font family, style, and size
        jLabel27.setForeground(headerNavy); // Sets foreground text color
        jLabel21.setText("PHP"); // Sets display text on the UI component
        jLabel21.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Configures component font family, style, and size
        jLabel21.setForeground(subTitleBlue); // Sets foreground text color
        jPanel14.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(35, 85, 40, 30)); // Adds child component or item to container/collection
        jLabel23.setFont(new Font("Segoe UI", Font.BOLD, 42)); // Configures component font family, style, and size
        jLabel23.setForeground(subTitleBlue); // Sets foreground text color
        jLabel24.setFont(new Font("Segoe UI Historic", Font.BOLD, 13)); // Configures component font family, style, and size
        jLabel24.setForeground(headerNavy); // Sets foreground text color
        jLabel22.setFont(new Font("Segoe UI Historic", Font.PLAIN, 13)); // Configures component font family, style, and size
        jLabel22.setForeground(headerNavy); // Sets foreground text color
        jLabel20.setFont(new Font("Segoe UI Historic", Font.PLAIN, 13)); // Configures component font family, style, and size
        jLabel20.setForeground(headerNavy); // Sets foreground text color

        // Stock Status card typography
        jLabel28.setFont(new Font("Segoe UI Historic", Font.BOLD, 16)); // Configures component font family, style, and size
        jLabel28.setForeground(headerNavy); // Sets foreground text color
        JLabel[] stockLabels = { jLabel29, jLabel30, jLabel31, jLabel32, jLabel25 }; // Assigns or updates variable/field value
        for (JLabel sl : stockLabels) { // Iterates over collection or index range
            sl.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Configures component font family, style, and size
            sl.setForeground(darkText); // Sets foreground text color
        }

        // Recent Activities labels
        jPanel10.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 10, 435, 20)); // Adds child component or item to container/collection
        jPanel11.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 10, 435, 20)); // Adds child component or item to container/collection
        jPanel12.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 10, 435, 20)); // Adds child component or item to container/collection
        jPanel13.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 10, 435, 20)); // Adds child component or item to container/collection
        JLabel[] actLabels = { jLabel16, jLabel17, jLabel18, jLabel15 }; // Assigns or updates variable/field value
        for (JLabel al : actLabels) { // Iterates over collection or index range
            al.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Configures component font family, style, and size
            al.setForeground(subTitleBlue); // Sets foreground text color
        }

        // Wrap jPanel1 in a JScrollPane so it fits smaller laptop screens
        JScrollPane scroll = new JScrollPane(jPanel1); // Instantiates object or helper structure
        scroll.setBorder(null); // Applies border styling or padding
        scroll.getVerticalScrollBar().setUnitIncrement(16); // Executes UI or application statement
        scroll.getHorizontalScrollBar().setUnitIncrement(16); // Executes UI or application statement

        getContentPane().removeAll(); // Executes UI or application statement
        getContentPane().setLayout(new BorderLayout()); // Assigns layout manager to container
        getContentPane().add(scroll, BorderLayout.CENTER); // Adds child component or item to container/collection

        // Adjust to fill the entire screen and eliminate blank margins
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize(); // Assigns or updates variable/field value
        setSize(screen); // Executes UI or application statement
        // Maximize the window (covers the task bar as well)
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Executes UI or application statement
        setLocationRelativeTo(null); // Positions window relative to parent or screen center
        // Ensure UI recomputes layout on any resize
        addComponentListener(new java.awt.event.ComponentAdapter() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public void componentResized(java.awt.event.ComponentEvent e) { // Public method componentResized
                revalidate(); // Executes UI or application statement
                repaint(); // Executes UI or application statement
            }
        });
    }

    private void styleSidebarButton(JButton btn, boolean active, Color activeBg, Color accentIce, Color fg) { // [OOP: Encapsulation] Private helper method styleSidebarButton encapsulating internal UI/business logic
        btn.setFont(new Font("Segoe UI Historic", Font.BOLD, 14)); // Configures component font family, style, and size
        btn.setForeground(fg); // Sets foreground text color
        btn.setHorizontalAlignment(SwingConstants.LEFT); // Configures component content alignment
        btn.setVerticalAlignment(SwingConstants.CENTER); // Configures component content alignment
        btn.setFocusPainted(false); // Configures Swing component paint behavior
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback
        btn.setAlignmentX(Component.LEFT_ALIGNMENT); // Executes UI or application statement
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36)); // Configures component sizing constraints
        btn.setPreferredSize(new Dimension(210, 36)); // Configures component sizing constraints
        if (active) { // Conditional branch checking state or validation rule
            btn.setBackground(activeBg); // Sets background fill color
            btn.setOpaque(true); // Configures Swing component paint behavior
            btn.setContentAreaFilled(true); // Configures Swing component paint behavior
            btn.setBorder(BorderFactory.createCompoundBorder( // Applies border styling or padding
                BorderFactory.createMatteBorder(0, 3, 0, 0, accentIce), // Executes UI or application statement
                BorderFactory.createEmptyBorder(0, 9, 0, 12) // Executes UI or application statement
            ));
        } else { // Fallback branch when prior conditions are false
            btn.setOpaque(false); // Configures Swing component paint behavior
            btn.setContentAreaFilled(false); // Configures Swing component paint behavior
            btn.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12)); // Applies border styling or padding
        }
    }

    private void setupDashboardWidgets() { // [OOP: Encapsulation] Private helper method setupDashboardWidgets encapsulating internal UI/business logic
        Color headerNavy = new Color(9, 30, 57); // Instantiates object or helper structure
        Color subTitleBlue = new Color(33, 86, 124); // Instantiates object or helper structure
        Color textLight = new Color(245, 245, 245); // Instantiates object or helper structure
        Color darkText = new Color(30, 30, 30); // Instantiates object or helper structure
        Color borderSoft = new Color(206, 214, 224); // Instantiates object or helper structure

        // 1. Make Stock Status card (jPanel15) scrollable with live table
        jPanel15.removeAll(); // Executes UI or application statement
        jPanel15.setLayout(new BorderLayout(0, 8)); // Assigns layout manager to container
        jPanel15.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18)); // Applies border styling or padding

        jLabel28.setText("Stock Status"); // Sets display text on the UI component
        jLabel28.setFont(new Font("Segoe UI Historic", Font.BOLD, 16)); // Configures component font family, style, and size
        jLabel28.setForeground(headerNavy); // Sets foreground text color
        jPanel15.add(jLabel28, BorderLayout.NORTH); // Adds child component or item to container/collection

        dashboardStockModel = new DefaultTableModel(new String[]{"Product", "Qty", "Status"}, 0) { // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                return false; // Returns result or exits current method
            }
        };
        JTable tblStock = new JTable(dashboardStockModel); // Instantiates object or helper structure
        tblStock.setBackground(Color.WHITE); // Sets background fill color
        tblStock.setForeground(darkText); // Sets foreground text color
        tblStock.setGridColor(borderSoft); // Configures JTable display and selection properties
        tblStock.setRowHeight(26); // Configures JTable display and selection properties
        tblStock.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Configures component font family, style, and size
        tblStock.getTableHeader().setFont(new Font("Segoe UI Historic", Font.BOLD, 12)); // Configures component font family, style, and size
        tblStock.getTableHeader().setForeground(headerNavy); // Sets foreground text color
        tblStock.getColumnModel().getColumn(1).setPreferredWidth(60); // Executes UI or application statement
        tblStock.getColumnModel().getColumn(1).setMaxWidth(80); // Executes UI or application statement
        tblStock.getColumnModel().getColumn(2).setPreferredWidth(115); // Executes UI or application statement
        tblStock.getColumnModel().getColumn(2).setMaxWidth(135); // Executes UI or application statement
        tblStock.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) { // Public method getTableCellRendererComponent
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col); // Assigns or updates variable/field value
                String s = value != null ? value.toString() : ""; // Assigns or updates variable/field value
                if ("OUT OF STOCK".equals(s)) { // Conditional branch checking state or validation rule
                    c.setForeground(new Color(185, 28, 28)); // Sets foreground text color
                } else if ("LOW STOCK".equals(s)) { // Alternative conditional branch
                    c.setForeground(new Color(180, 83, 9)); // Sets foreground text color
                } else { // Fallback branch when prior conditions are false
                    c.setForeground(new Color(21, 128, 61)); // Sets foreground text color
                }
                setFont(getFont().deriveFont(Font.BOLD)); // Executes UI or application statement
                setHorizontalAlignment(SwingConstants.CENTER); // Executes UI or application statement
                return c; // Returns result or exits current method
            }
        });
        tblStock.setName("tblDashboardStock"); // Executes UI or application statement

        JScrollPane stockScroll = new JScrollPane(tblStock); // Instantiates object or helper structure
        stockScroll.setBorder(BorderFactory.createLineBorder(borderSoft)); // Applies border styling or padding
        stockScroll.getViewport().setBackground(Color.WHITE); // Sets background fill color
        jPanel15.add(stockScroll, BorderLayout.CENTER); // Adds child component or item to container/collection
        jPanel15.revalidate(); // Refreshes container layout and repaints UI
        jPanel15.repaint(); // Refreshes container layout and repaints UI

        // 2. Make Calendar (jPanel6 + jPanel9) interactive with < and > month controls
        JButton btnPrevMonth = new JButton("<"); // Instantiates object or helper structure
        JButton btnNextMonth = new JButton(">"); // Instantiates object or helper structure
        for (JButton b : new JButton[]{btnPrevMonth, btnNextMonth}) { // Iterates over collection or index range
            b.setMargin(new Insets(1, 6, 1, 6)); // Executes UI or application statement
            b.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Configures component font family, style, and size
            b.setForeground(headerNavy); // Sets foreground text color
            b.setFocusPainted(false); // Configures Swing component paint behavior
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback
        }
        btnPrevMonth.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            currentMonth = currentMonth.minusMonths(1); // Assigns or updates variable/field value
            renderCalendar(); // Executes UI or application statement
        });
        btnNextMonth.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            currentMonth = currentMonth.plusMonths(1); // Assigns or updates variable/field value
            renderCalendar(); // Executes UI or application statement
        });
        jPanel6.add(btnPrevMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(305, 10, 38, 26)); // Adds child component or item to container/collection
        jPanel6.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(348, 10, 115, 26)); // Adds child component or item to container/collection
        jPanel6.add(btnNextMonth, new org.netbeans.lib.awtextra.AbsoluteConstraints(468, 10, 38, 26)); // Adds child component or item to container/collection
        jLabel9.setHorizontalAlignment(SwingConstants.CENTER); // Configures component content alignment

        jPanel9.removeAll(); // Executes UI or application statement
        jPanel9.setLayout(new GridLayout(6, 7, 4, 4)); // Assigns layout manager to container
        jPanel9.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6)); // Applies border styling or padding

        // 3. Make Recent Activities / Selected Date & Stock Status (jPanel8) scrollable with styled renderer
        jPanel8.removeAll(); // Executes UI or application statement
        jPanel8.setLayout(new BorderLayout(0, 8)); // Assigns layout manager to container
        jPanel8.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18)); // Applies border styling or padding

        jLabel8.setText("Schedule & Recent Activity"); // Sets display text on the UI component
        jLabel8.setFont(new Font("Segoe UI Historic", Font.BOLD, 18)); // Configures component font family, style, and size
        jLabel8.setForeground(headerNavy); // Sets foreground text color
        jPanel8.add(jLabel8, BorderLayout.NORTH); // Adds child component or item to container/collection

        activityListModel = new DefaultListModel<>(); // Instantiates object or helper structure
        JList<String> activityList = new JList<>(activityListModel); // Instantiates object or helper structure
        activityList.setBackground(Color.WHITE); // Sets background fill color
        activityList.setForeground(darkText); // Sets foreground text color
        activityList.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Configures component font family, style, and size
        activityList.setFixedCellHeight(28); // Executes UI or application statement
        activityList.setCellRenderer(new javax.swing.DefaultListCellRenderer() { // [OOP: Inheritance / Polymorphism] Customizes Swing behavior via subclassing
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, // Executes UI or application statement
                                                          boolean isSelected, boolean cellHasFocus) { // Opens code block
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus); // Assigns or updates variable/field value
                String text = value == null ? "" : value.toString(); // Assigns or updates variable/field value
                lbl.setBorder(BorderFactory.createCompoundBorder( // Applies border styling or padding
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(238, 241, 246)), // Executes UI or application statement
                    BorderFactory.createEmptyBorder(4, 10, 4, 10) // Executes UI or application statement
                ));
                if (!isSelected) { // Conditional branch checking state or validation rule
                    if (text.startsWith("SECTION:")) { // Conditional branch checking state or validation rule
                        lbl.setText(text.substring("SECTION:".length())); // Sets display text on the UI component
                        lbl.setBackground(new Color(227, 232, 238)); // Sets background fill color
                        lbl.setForeground(headerNavy); // Sets foreground text color
                        lbl.setFont(new Font("Segoe UI Historic", Font.BOLD, 12)); // Configures component font family, style, and size
                    } else if (text.startsWith("Selected Date:")) { // Alternative conditional branch
                        lbl.setBackground(new Color(239, 245, 251)); // Sets background fill color
                        lbl.setForeground(headerNavy); // Sets foreground text color
                        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Configures component font family, style, and size
                    } else { // Fallback branch when prior conditions are false
                        lbl.setBackground(Color.WHITE); // Sets background fill color
                        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Configures component font family, style, and size
                        if (text.contains("STOCK_DEDUCTION") || text.contains("PRODUCT_DELETED") || text.matches(".*\\s-\\d+\\s.*")) { // Conditional branch checking state or validation rule
                            lbl.setForeground(new Color(185, 28, 28)); // Sets foreground text color
                        } else if (text.contains("[RENTAL")) { // Alternative conditional branch
                            lbl.setForeground(text.contains("(RETURNED)") ? new Color(100, 116, 139) : new Color(11, 52, 90)); // Sets foreground text color
                        } else if (text.matches(".*\\s\\+\\d+\\s.*")) { // Alternative conditional branch
                            lbl.setForeground(new Color(21, 128, 61)); // Sets foreground text color
                        } else { // Fallback branch when prior conditions are false
                            lbl.setForeground(subTitleBlue); // Sets foreground text color
                        }
                    }
                }
                return lbl; // Returns result or exits current method
            }
        });
        JScrollPane actScroll = new JScrollPane(activityList); // Instantiates object or helper structure
        actScroll.setBorder(BorderFactory.createLineBorder(borderSoft)); // Applies border styling or padding
        actScroll.getViewport().setBackground(Color.WHITE); // Sets background fill color
        jPanel8.add(actScroll, BorderLayout.CENTER); // Adds child component or item to container/collection
        jPanel8.revalidate(); // Refreshes container layout and repaints UI
        jPanel8.repaint(); // Refreshes container layout and repaints UI

        // 4. Add + New Sale and Sales History buttons to Total Sales card (jPanel14)
        JButton btnNewSale = new JButton("+ New Sale"); // Instantiates object or helper structure
        JButton btnSalesHistory = new JButton("Sales History"); // Instantiates object or helper structure
        for (JButton b : new JButton[]{btnNewSale, btnSalesHistory}) { // Iterates over collection or index range
            b.setBackground(new Color(192, 210, 224)); // Sets background fill color
            b.setForeground(headerNavy); // Sets foreground text color
            b.setFont(new Font("Segoe UI Historic", Font.BOLD, 11)); // Configures component font family, style, and size
            b.setMargin(new Insets(2, 6, 2, 6)); // Executes UI or application statement
            b.setFocusPainted(false); // Configures Swing component paint behavior
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback
        }
        btnNewSale.addActionListener(e -> handleNewSale()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        btnSalesHistory.addActionListener(e -> handleSalesHistory()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jPanel14.add(btnNewSale, new org.netbeans.lib.awtextra.AbsoluteConstraints(175, 18, 100, 28)); // Adds child component or item to container/collection
        jPanel14.add(btnSalesHistory, new org.netbeans.lib.awtextra.AbsoluteConstraints(282, 18, 104, 28)); // Adds child component or item to container/collection
        jPanel14.revalidate(); // Refreshes container layout and repaints UI
        jPanel14.repaint(); // Refreshes container layout and repaints UI
    }

    private void setupListeners() { // [OOP: Encapsulation] Private helper method setupListeners encapsulating internal UI/business logic
        jbtnDashBoard.addActionListener(e -> loadDashboardData()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton3.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new MerchInventoryPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        btnPromosNav.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new PromosPanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        jButton7.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new RentalServicePanel(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });
        jButton5.addActionListener(e -> showAccountSettings()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
    }

    private void loadDashboardData() { // [OOP: Encapsulation] Private helper method loadDashboardData encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            // 1. Total Sales
            List<Sale> sales = salesService.getAllSales(); // Assigns or updates variable/field value
            long totalCentavos = 0; // Assigns or updates variable/field value
            for (Sale s : sales) { // Iterates over collection or index range
                totalCentavos += s.getTotalCentavos(); // Assigns or updates variable/field value
            }
            jLabel23.setText(String.format("%,.2f", totalCentavos / 100.0)); // Sets display text on the UI component
            jLabel20.setText(LocalDate.now().format(MONTH_FMT)); // Sets display text on the UI component
            jLabel24.setText(sales.size() + " sales"); // Sets display text on the UI component
            jLabel22.setText("CORE Inventory"); // Sets display text on the UI component

            // 2. Stock Status (all active products in scrollable table)
            cachedProducts = productService.getAllProducts(); // Assigns or updates variable/field value
            if (dashboardStockModel != null) { // Conditional branch checking state or validation rule
                dashboardStockModel.setRowCount(0); // Clears existing rows from the table model
                for (Product p : cachedProducts) { // Iterates over collection or index range
                    StockStatus st = computeStockStatus(p); // Assigns or updates variable/field value
                    String statusLabel = switch (st) { // Dispatches branch based on value
                        case OUT_OF_STOCK -> "OUT OF STOCK"; // Switch case branch
                        case LOW_STOCK -> "LOW STOCK"; // Switch case branch
                        case IN_STOCK -> "IN STOCK"; // Switch case branch
                    };
                    dashboardStockModel.addRow(new Object[]{p.getProductName(), p.getQuantity(), statusLabel}); // Appends a data row to the table model
                }
            }

            // 3. Recent Activities (latest stock movements)
            cachedMovements = inventoryService.getAllMovements(); // Assigns or updates variable/field value

            // 4. Rentals for Calendar
            try { // Begins exception-handling block for service/database operations
                cachedRentals = rentalService.getAllRentals(); // Assigns or updates variable/field value
            } catch (SQLException ex) { // Handles exception thrown within try block
                cachedRentals = new ArrayList<>(); // Instantiates object or helper structure
                logger.warning("Could not load rentals for calendar: " + ex.getMessage()); // Executes UI or application statement
            }

            renderCalendar(); // Executes UI or application statement
            updateSelectedDateDetails(selectedDate); // Executes UI or application statement
        } catch (SecurityException | SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dashboard", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void renderCalendar() { // [OOP: Encapsulation] Private helper method renderCalendar encapsulating internal UI/business logic
        Color headerNavy = new Color(9, 30, 57); // Instantiates object or helper structure
        Color activeNavBg = new Color(11, 52, 90); // Instantiates object or helper structure
        Color subTitleBlue = new Color(33, 86, 124); // Instantiates object or helper structure
        Color cardBg = new Color(227, 232, 238); // Instantiates object or helper structure

        jLabel9.setText(currentMonth.format(MONTH_FMT)); // Sets display text on the UI component
        jPanel9.removeAll(); // Executes UI or application statement

        LocalDate firstDay = currentMonth.atDay(1); // Assigns or updates variable/field value
        int startOffset = firstDay.getDayOfWeek().getValue() % 7; // Sun=0, Mon=1, ..., Sat=6
        int daysInMonth = currentMonth.lengthOfMonth(); // Assigns or updates variable/field value
        LocalDate today = LocalDate.now(); // Assigns or updates variable/field value

        for (int cell = 0; cell < 42; cell++) { // Iterates over collection or index range
            int dayNum = cell - startOffset + 1; // Assigns or updates variable/field value
            if (dayNum < 1 || dayNum > daysInMonth) { // Conditional branch checking state or validation rule
                JLabel blank = new JLabel(""); // Instantiates object or helper structure
                jPanel9.add(blank); // Adds child component or item to container/collection
                continue; // Executes UI or application statement
            }
            LocalDate date = currentMonth.atDay(dayNum); // Assigns or updates variable/field value
            boolean hasActiveRental = hasActiveRentalOnDate(date); // Assigns or updates variable/field value
            boolean hasAnyRental = hasRentalOnDate(date); // Assigns or updates variable/field value
            boolean isToday = date.equals(today); // Assigns or updates variable/field value
            boolean isSelected = date.equals(selectedDate); // Assigns or updates variable/field value

            JButton dayBtn = new JButton(String.valueOf(dayNum)); // Instantiates object or helper structure
            dayBtn.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Configures component font family, style, and size
            dayBtn.setMargin(new Insets(0, 0, 0, 0)); // Executes UI or application statement
            dayBtn.setFocusPainted(false); // Configures Swing component paint behavior
            dayBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Sets mouse cursor style for hover feedback

            if (isSelected) { // Conditional branch checking state or validation rule
                dayBtn.setBackground(activeNavBg); // Sets background fill color
                dayBtn.setForeground(Color.WHITE); // Sets foreground text color
                dayBtn.setBorder(BorderFactory.createLineBorder(new Color(0, 140, 210), 2)); // Applies border styling or padding
            } else if (hasActiveRental) { // Alternative conditional branch
                dayBtn.setBackground(new Color(21, 128, 61)); // Sets background fill color
                dayBtn.setForeground(Color.WHITE); // Sets foreground text color
                dayBtn.setToolTipText("Has active/reserved rental(s)"); // Executes UI or application statement
            } else if (hasAnyRental) { // Alternative conditional branch
                dayBtn.setBackground(new Color(148, 163, 184)); // Sets background fill color
                dayBtn.setForeground(Color.WHITE); // Sets foreground text color
                dayBtn.setToolTipText("Completed/returned rental(s)"); // Executes UI or application statement
            } else if (isToday) { // Alternative conditional branch
                dayBtn.setBackground(subTitleBlue); // Sets background fill color
                dayBtn.setForeground(Color.WHITE); // Sets foreground text color
            } else { // Fallback branch when prior conditions are false
                dayBtn.setBackground(cardBg); // Sets background fill color
                dayBtn.setForeground(headerNavy); // Sets foreground text color
            }

            dayBtn.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
                selectedDate = date; // Assigns or updates variable/field value
                renderCalendar(); // Executes UI or application statement
                updateSelectedDateDetails(date); // Executes UI or application statement
            });
            jPanel9.add(dayBtn); // Adds child component or item to container/collection
        }
        jPanel9.revalidate(); // Refreshes container layout and repaints UI
        jPanel9.repaint(); // Refreshes container layout and repaints UI
    }

    private boolean hasActiveRentalOnDate(LocalDate date) { // [OOP: Encapsulation] Private helper method hasActiveRentalOnDate encapsulating internal UI/business logic
        for (Rental r : cachedRentals) { // Iterates over collection or index range
            if (r.getStatus() == RentalStatus.CANCELLED || r.getStatus() == RentalStatus.RETURNED) continue; // Conditional branch checking state or validation rule
            if (r.getRentalStart() == null || r.getExpectedReturn() == null) continue; // Conditional branch checking state or validation rule
            LocalDate start = r.getRentalStart().toLocalDate(); // Assigns or updates variable/field value
            LocalDate end = r.getExpectedReturn().toLocalDate(); // Assigns or updates variable/field value
            if (!date.isBefore(start) && !date.isAfter(end)) { // Conditional branch checking state or validation rule
                return true; // Returns result or exits current method
            }
        }
        return false; // Returns result or exits current method
    }

    private boolean hasRentalOnDate(LocalDate date) { // [OOP: Encapsulation] Private helper method hasRentalOnDate encapsulating internal UI/business logic
        for (Rental r : cachedRentals) { // Iterates over collection or index range
            if (r.getStatus() == RentalStatus.CANCELLED) continue; // Conditional branch checking state or validation rule
            if (r.getRentalStart() == null || r.getExpectedReturn() == null) continue; // Conditional branch checking state or validation rule
            LocalDate start = r.getRentalStart().toLocalDate(); // Assigns or updates variable/field value
            LocalDate end = r.getExpectedReturn().toLocalDate(); // Assigns or updates variable/field value
            if (!date.isBefore(start) && !date.isAfter(end)) { // Conditional branch checking state or validation rule
                return true; // Returns result or exits current method
            }
        }
        return false; // Returns result or exits current method
    }

    private void updateSelectedDateDetails(LocalDate date) { // [OOP: Encapsulation] Private helper method updateSelectedDateDetails encapsulating internal UI/business logic
        if (activityListModel == null) return; // Conditional branch checking state or validation rule
        activityListModel.clear(); // Executes UI or application statement
        activityListModel.addElement("Selected Date: " + date.toString()); // Executes UI or application statement

        int rentalCount = 0; // Assigns or updates variable/field value
        for (Rental r : cachedRentals) { // Iterates over collection or index range
            if (r.getStatus() == RentalStatus.CANCELLED) continue; // Conditional branch checking state or validation rule
            if (r.getRentalStart() == null || r.getExpectedReturn() == null) continue; // Conditional branch checking state or validation rule
            LocalDate start = r.getRentalStart().toLocalDate(); // Assigns or updates variable/field value
            LocalDate end = r.getExpectedReturn().toLocalDate(); // Assigns or updates variable/field value
            if (!date.isBefore(start) && !date.isAfter(end)) { // Conditional branch checking state or validation rule
                rentalCount++; // Executes UI or application statement
                activityListModel.addElement("  [RENTAL #" + r.getRentalId() + "] " // Executes UI or application statement
                        + r.getCustomerName() + " (" + r.getStatus() + ") - " + r.getVenue()); // Executes UI or application statement
            }
        }
        if (rentalCount == 0) { // Conditional branch checking state or validation rule
            activityListModel.addElement("  No rentals scheduled on this date."); // Executes UI or application statement
        }

        activityListModel.addElement("SECTION:Recent Stock Movements"); // Executes UI or application statement
        if (cachedMovements.isEmpty()) { // Conditional branch checking state or validation rule
            activityListModel.addElement("  No recent stock movements."); // Executes UI or application statement
        } else { // Fallback branch when prior conditions are false
            int limit = Math.min(8, cachedMovements.size()); // Assigns or updates variable/field value
            for (int i = 0; i < limit; i++) { // Iterates over collection or index range
                StockMovement m = cachedMovements.get(i); // Assigns or updates variable/field value
                String sign = m.getChangeAmount() > 0 ? "+" : ""; // Assigns or updates variable/field value
                activityListModel.addElement(String.format( // Executes UI or application statement
                        "  Product #%d  %s%d  (%s)", // Executes UI or application statement
                        m.getProductId(), sign, m.getChangeAmount(), m.getReason() // Executes UI or application statement
                ));
            }
        }
    }

    private StockStatus computeStockStatus(Product p) { // [OOP: Encapsulation] Private helper method computeStockStatus encapsulating internal UI/business logic
        if (p.getQuantity() <= 0) { // Conditional branch checking state or validation rule
            return StockStatus.OUT_OF_STOCK; // Returns result or exits current method
        }
        if (p.getQuantity() <= p.getLowStockThreshold()) { // Conditional branch checking state or validation rule
            return StockStatus.LOW_STOCK; // Returns result or exits current method
        }
        return StockStatus.IN_STOCK; // Returns result or exits current method
    }

    private void showAccountSettings() { // [OOP: Encapsulation] Private helper method showAccountSettings encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "No active user session.", "Settings", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        UserRole role = session.getCurrentUser().getRole(); // Assigns or updates variable/field value
        String info = "User: " + session.getCurrentUser().getFullName() // Executes UI or application statement
            + "\nUsername: " + session.getCurrentUser().getUsername() // Executes UI or application statement
            + "\nRole: " + role.name() // Executes UI or application statement
            + "\nAccess Level: Admin (Full System Access)"; // Executes UI or application statement

        if (role == UserRole.CHAIRPERSON) { // Conditional branch checking state or validation rule
            Object[] options = {"Manage Users", "Create New Account", "Close"}; // Assigns or updates variable/field value
            int choice = JOptionPane.showOptionDialog(this, info, "Account & System Info", // Displays a modal dialog prompt or notification to the user
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[2]); // Executes UI or application statement
            if (choice == 0) { // Conditional branch checking state or validation rule
                handleManageUsers(); // Executes UI or application statement
            } else if (choice == 1) { // Alternative conditional branch
                createUserAccount(); // Executes UI or application statement
            }
        } else { // Fallback branch when prior conditions are false
            JOptionPane.showMessageDialog(this, info, "Account & System Info", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void handleManageUsers() { // [OOP: Encapsulation] Private helper method handleManageUsers encapsulating internal UI/business logic
        AuthService auth = new AuthService(session); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "User Account Management", true); // Instantiates Swing UI component
        dialog.setLayout(new BorderLayout(8, 8)); // Assigns layout manager to container

        DefaultTableModel model = new DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
            new String[]{"ID", "Username", "Full Name", "Role", "Active"}, 0 // Executes UI or application statement
        ) { // Opens code block
            @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
            public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                return false; // Returns result or exits current method
            }
        };
        JTable table = new JTable(model); // Instantiates object or helper structure
        table.setRowHeight(24); // Configures JTable display and selection properties
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION); // Configures JTable display and selection properties

        Runnable reload = () -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            model.setRowCount(0); // Clears existing rows from the table model
            try { // Begins exception-handling block for service/database operations
                for (User u : auth.getAllUsers()) { // Iterates over collection or index range
                    model.addRow(new Object[]{ // Appends a data row to the table model
                        u.getUserId(), // Executes UI or application statement
                        u.getUsername(), // Executes UI or application statement
                        u.getFullName(), // Executes UI or application statement
                        u.getRole().name(), // Executes UI or application statement
                        u.isActive() ? "YES" : "NO" // Executes UI or application statement
                    });
                }
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "User Management", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        };
        reload.run(); // Executes UI or application statement

        JButton btnCreate = new JButton("Create Account"); // Instantiates object or helper structure
        JButton btnToggle = new JButton("Activate / Deactivate"); // Instantiates object or helper structure
        JButton btnClose = new JButton("Close"); // Instantiates object or helper structure

        btnCreate.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            createUserAccount(); // Executes UI or application statement
            reload.run(); // Executes UI or application statement
        });
        btnToggle.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            int row = table.getSelectedRow(); // Assigns or updates variable/field value
            if (row < 0) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(dialog, "Select a user first."); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            int userId = ((Number) model.getValueAt(row, 0)).intValue(); // Assigns or updates variable/field value
            boolean currentlyActive = "YES".equals(model.getValueAt(row, 4)); // Assigns or updates variable/field value
            try { // Begins exception-handling block for service/database operations
                auth.setUserActive(userId, !currentlyActive); // Executes UI or application statement
                reload.run(); // Executes UI or application statement
            } catch (Exception ex) { // Handles exception thrown within try block
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "User Management", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
        });
        btnClose.addActionListener(e -> dialog.dispose()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        JPanel btnBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT)); // Instantiates object or helper structure
        btnBar.add(btnCreate); // Adds child component or item to container/collection
        btnBar.add(btnToggle); // Adds child component or item to container/collection
        btnBar.add(btnClose); // Adds child component or item to container/collection

        JScrollPane scroll = new JScrollPane(table); // Instantiates object or helper structure
        scroll.setPreferredSize(new Dimension(600, 260)); // Configures component sizing constraints
        dialog.add(scroll, BorderLayout.CENTER); // Adds child component or item to container/collection
        dialog.add(btnBar, BorderLayout.SOUTH); // Adds child component or item to container/collection
        dialog.pack(); // Executes UI or application statement
        dialog.setLocationRelativeTo(this); // Executes UI or application statement
        dialog.setVisible(true); // Updates window or component visibility
    }

    private void handleNewSale() { // [OOP: Encapsulation] Private helper method handleNewSale encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || salesService == null || productService == null || bundleService == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Product> products = productService.getAllProducts(); // Assigns or updates variable/field value
            List<Bundle> bundles = bundleService.getAllBundles(); // Assigns or updates variable/field value
            if (products.isEmpty() && bundles.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No active products or bundles available to sell.", "New Sale", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            DefaultTableModel model = new DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                new String[]{"Select", "Type", "ID", "Item Name", "Price (PHP)", "Stock", "Qty Sold", "Subtotal (PHP)"}, 0 // Executes UI or application statement
            ) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public Class<?> getColumnClass(int columnIndex) { // Public method getColumnClass
                    return switch (columnIndex) { // Returns result or exits current method
                        case 0 -> Boolean.class; // Switch case branch
                        case 2, 6 -> Integer.class; // Switch case branch
                        default -> String.class; // Switch case branch
                    };
                }

                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return column == 0 || column == 6; // Returns result or exits current method
                }
            };

            for (Product p : products) { // Iterates over collection or index range
                model.addRow(new Object[]{ // Appends a data row to the table model
                    Boolean.FALSE, "PRODUCT", p.getProductId(), p.getProductName(), // Executes UI or application statement
                    String.format("%,.2f", p.getPriceCentavos() / 100.0), String.valueOf(p.getQuantity()), 1, "0.00" // Executes UI or application statement
                });
            }
            for (Bundle b : bundles) { // Iterates over collection or index range
                model.addRow(new Object[]{ // Appends a data row to the table model
                    Boolean.FALSE, "BUNDLE", b.getBundleId(), b.getBundleName(), // Executes UI or application statement
                    String.format("%,.2f", b.getPriceCentavos() / 100.0), "-", 1, "0.00" // Executes UI or application statement
                });
            }

            JTable table = new JTable(model); // Instantiates object or helper structure
            table.setRowHeight(26); // Configures JTable display and selection properties
            table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION); // Configures JTable display and selection properties
            table.getColumnModel().getColumn(0).setMaxWidth(55); // Executes UI or application statement
            table.getColumnModel().getColumn(1).setMaxWidth(75); // Executes UI or application statement
            table.getColumnModel().getColumn(2).setMaxWidth(45); // Executes UI or application statement
            table.getColumnModel().getColumn(5).setMaxWidth(55); // Executes UI or application statement
            table.getColumnModel().getColumn(6).setMaxWidth(70); // Executes UI or application statement
            table.getColumnModel().getColumn(7).setPreferredWidth(100); // Executes UI or application statement

            JScrollPane scroll = new JScrollPane(table); // Instantiates object or helper structure
            scroll.setPreferredSize(new Dimension(700, 260)); // Configures component sizing constraints

            JLabel lblRunningTotal = new JLabel("Estimated Total: PHP 0.00 (0 items)"); // Instantiates object or helper structure
            lblRunningTotal.setFont(new Font("Segoe UI Historic", Font.BOLD, 14)); // Configures component font family, style, and size
            lblRunningTotal.setForeground(new Color(9, 30, 57)); // Sets foreground text color

            final boolean[] updating = {false}; // Assigns or updates variable/field value
            Runnable updateTotal = () -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
                if (updating[0]) return; // Conditional branch checking state or validation rule
                updating[0] = true; // Assigns or updates variable/field value
                try { // Begins exception-handling block for service/database operations
                    long sum = 0; // Assigns or updates variable/field value
                    int totalUnits = 0; // Assigns or updates variable/field value
                    int prodCount = products.size(); // Assigns or updates variable/field value
                    for (int r = 0; r < model.getRowCount(); r++) { // Iterates over collection or index range
                        boolean selected = Boolean.TRUE.equals(model.getValueAt(r, 0)); // Assigns or updates variable/field value
                        Object qObj = model.getValueAt(r, 6); // Assigns or updates variable/field value
                        int qty = qObj instanceof Number ? ((Number) qObj).intValue() : 0; // Assigns or updates variable/field value
                        if (qty < 0) { // Conditional branch checking state or validation rule
                            qty = 0; // Assigns or updates variable/field value
                            model.setValueAt(0, r, 6); // Executes UI or application statement
                        }
                        long unit = r < prodCount ? products.get(r).getPriceCentavos() : bundles.get(r - prodCount).getPriceCentavos(); // Assigns or updates variable/field value
                        long rowSub = selected && qty > 0 ? unit * qty : 0L; // Assigns or updates variable/field value
                        model.setValueAt(String.format("%,.2f", rowSub / 100.0), r, 7); // Executes UI or application statement
                        if (selected && qty > 0) { // Conditional branch checking state or validation rule
                            sum += rowSub; // Assigns or updates variable/field value
                            totalUnits += qty; // Assigns or updates variable/field value
                        }
                    }
                    lblRunningTotal.setText(String.format("Estimated Total: PHP %,.2f (%d units)", sum / 100.0, totalUnits)); // Sets display text on the UI component
                } finally { // Opens code block
                    updating[0] = false; // Assigns or updates variable/field value
                }
            };

            model.addTableModelListener(ev -> { // Opens code block
                if (updating[0]) return; // Conditional branch checking state or validation rule
                int row = ev.getFirstRow(); // Assigns or updates variable/field value
                int col = ev.getColumn(); // Assigns or updates variable/field value
                if (row >= 0 && col == 6) { // Conditional branch checking state or validation rule
                    Object qObj = model.getValueAt(row, 6); // Assigns or updates variable/field value
                    int qty = qObj instanceof Number ? ((Number) qObj).intValue() : 0; // Assigns or updates variable/field value
                    updating[0] = true; // Assigns or updates variable/field value
                    model.setValueAt(qty > 0, row, 0); // Executes UI or application statement
                    updating[0] = false; // Assigns or updates variable/field value
                }
                updateTotal.run(); // Executes UI or application statement
            });

            JButton btnMinus = new JButton("-1 Qty"); // Instantiates object or helper structure
            JButton btnPlus = new JButton("+1 Qty"); // Instantiates object or helper structure
            JButton btnSetQty = new JButton("Set Qty..."); // Instantiates object or helper structure
            java.util.function.IntConsumer adjustSelectedQty = delta -> { // Opens code block
                if (table.isEditing()) table.getCellEditor().stopCellEditing(); // Conditional branch checking state or validation rule
                int row = table.getSelectedRow(); // Assigns or updates variable/field value
                if (row < 0) { // Conditional branch checking state or validation rule
                    JOptionPane.showMessageDialog(this, "Select a product or bundle row first.", "New Sale", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                    return; // Exits method early
                }
                int cur = ((Number) model.getValueAt(row, 6)).intValue(); // Assigns or updates variable/field value
                int next = Math.max(0, cur + delta); // Assigns or updates variable/field value
                model.setValueAt(next, row, 6); // Executes UI or application statement
                model.setValueAt(next > 0, row, 0); // Executes UI or application statement
            };
            btnMinus.addActionListener(e -> adjustSelectedQty.accept(-1)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            btnPlus.addActionListener(e -> adjustSelectedQty.accept(1)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            btnSetQty.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
                if (table.isEditing()) table.getCellEditor().stopCellEditing(); // Conditional branch checking state or validation rule
                int row = table.getSelectedRow(); // Assigns or updates variable/field value
                if (row < 0) { // Conditional branch checking state or validation rule
                    JOptionPane.showMessageDialog(this, "Select a product or bundle row first.", "New Sale", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                    return; // Exits method early
                }
                String input = JOptionPane.showInputDialog(this, "Enter quantity sold:", model.getValueAt(row, 6)); // Displays a modal dialog prompt or notification to the user
                if (input == null || input.isBlank()) return; // Conditional branch checking state or validation rule
                try { // Begins exception-handling block for service/database operations
                    int val = Math.max(0, Integer.parseInt(input.trim())); // Assigns or updates variable/field value
                    model.setValueAt(val, row, 6); // Executes UI or application statement
                    model.setValueAt(val > 0, row, 0); // Executes UI or application statement
                } catch (NumberFormatException nfe) { // Handles exception thrown within try block
                    JOptionPane.showMessageDialog(this, "Enter a valid whole number.", "New Sale", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
                }
            });

            JPanel qtyControls = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0)); // Instantiates object or helper structure
            qtyControls.add(btnMinus); // Adds child component or item to container/collection
            qtyControls.add(btnPlus); // Adds child component or item to container/collection
            qtyControls.add(btnSetQty); // Adds child component or item to container/collection

            JPanel bottomBar = new JPanel(new BorderLayout(12, 0)); // Instantiates object or helper structure
            bottomBar.add(qtyControls, BorderLayout.WEST); // Adds child component or item to container/collection
            bottomBar.add(lblRunningTotal, BorderLayout.EAST); // Adds child component or item to container/collection

            JPanel posPanel = new JPanel(new BorderLayout(0, 8)); // Instantiates object or helper structure
            posPanel.add(scroll, BorderLayout.CENTER); // Adds child component or item to container/collection
            posPanel.add(bottomBar, BorderLayout.SOUTH); // Adds child component or item to container/collection

            int res = JOptionPane.showConfirmDialog(this, posPanel, "Record New Sale (POS)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE); // Displays a modal dialog prompt or notification to the user
            if (res != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
                return; // Exits method early
            }
            if (table.isEditing()) { // Conditional branch checking state or validation rule
                table.getCellEditor().stopCellEditing(); // Executes UI or application statement
            }

            List<SaleItem> items = new ArrayList<>(); // Instantiates object or helper structure
            int prodCount = products.size(); // Assigns or updates variable/field value
            for (int r = 0; r < model.getRowCount(); r++) { // Iterates over collection or index range
                if (Boolean.TRUE.equals(model.getValueAt(r, 0))) { // Conditional branch checking state or validation rule
                    int qty = ((Number) model.getValueAt(r, 6)).intValue(); // Assigns or updates variable/field value
                    if (qty <= 0) { // Conditional branch checking state or validation rule
                        JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.", "New Sale", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
                        return; // Exits method early
                    }
                    if (r < prodCount) { // Conditional branch checking state or validation rule
                        Product p = products.get(r); // Assigns or updates variable/field value
                        items.add(new SaleItem(p.getProductId(), p.getProductName(), p.getPriceCentavos(), qty, (long) p.getPriceCentavos() * qty)); // Adds child component or item to container/collection
                    } else { // Fallback branch when prior conditions are false
                        Bundle b = bundles.get(r - prodCount); // Assigns or updates variable/field value
                        items.add(SaleItem.forBundle(b.getBundleId(), b.getBundleName(), b.getPriceCentavos(), qty, b.getPriceCentavos() * qty)); // Adds child component or item to container/collection
                    }
                }
            }

            if (items.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Select at least one item to sell.", "New Sale", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            long saleId = salesService.recordSale(items); // Assigns or updates variable/field value
            Sale recorded = salesService.getSaleById(saleId); // Assigns or updates variable/field value
            loadDashboardData(); // Executes UI or application statement
            JOptionPane.showMessageDialog( // Displays a modal dialog prompt or notification to the user
                this, // Executes UI or application statement
                String.format("Sale #%d recorded! Total: PHP %,.2f", saleId, recorded != null ? recorded.getTotalCentavos() / 100.0 : 0.0), // Executes UI or application statement
                "Sale Recorded", // Executes UI or application statement
                JOptionPane.INFORMATION_MESSAGE // Executes UI or application statement
            );
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "New Sale", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void handleSalesHistory() { // [OOP: Encapsulation] Private helper method handleSalesHistory encapsulating internal UI/business logic
        if (session == null || !session.isLoggedIn() || salesService == null) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            List<Sale> sales = salesService.getAllSales(); // Assigns or updates variable/field value
            if (sales.isEmpty()) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "No sales recorded yet.", "Sales History", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }

            javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Sales History", true); // Instantiates Swing UI component
            dialog.setLayout(new BorderLayout(8, 8)); // Assigns layout manager to container

            DefaultTableModel model = new DefaultTableModel( // [OOP: Inheritance / Polymorphism] Creates table model (anonymous subclass if overridden)
                new String[]{"Sale ID", "Processed By", "Total (PHP)", "Date", "Items"}, 0 // Executes UI or application statement
            ) { // Opens code block
                @Override // [OOP: Polymorphism - Method Overriding] Overrides superclass or interface method
                public boolean isCellEditable(int row, int column) { // Public method isCellEditable
                    return false; // Returns result or exits current method
                }
            };
            for (Sale s : sales) { // Iterates over collection or index range
                model.addRow(new Object[]{ // Appends a data row to the table model
                    s.getSaleId(), // Executes UI or application statement
                    s.getProcessedBy(), // Executes UI or application statement
                    String.format("PHP %,.2f", s.getTotalCentavos() / 100.0), // Executes UI or application statement
                    s.getSaleDate() == null ? "-" : s.getSaleDate().toString(), // Executes UI or application statement
                    s.getItems().size() // Executes UI or application statement
                });
            }

            JTable table = new JTable(model); // Instantiates object or helper structure
            table.setRowHeight(24); // Configures JTable display and selection properties
            table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION); // Configures JTable display and selection properties

            JButton btnDetails = new JButton("View Sale Receipt"); // Instantiates object or helper structure
            JButton btnClose = new JButton("Close"); // Instantiates object or helper structure
            btnDetails.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
                int row = table.getSelectedRow(); // Assigns or updates variable/field value
                if (row < 0) return; // Conditional branch checking state or validation rule
                long saleId = ((Number) model.getValueAt(row, 0)).longValue(); // Assigns or updates variable/field value
                try { // Begins exception-handling block for service/database operations
                    Sale s = salesService.getSaleById(saleId); // Assigns or updates variable/field value
                    if (s == null) return; // Conditional branch checking state or validation rule
                    StringBuilder sb = new StringBuilder(); // Instantiates object or helper structure
                    sb.append("Sale #").append(s.getSaleId()) // Executes UI or application statement
                      .append("\nDate: ").append(s.getSaleDate()) // Executes UI or application statement
                      .append("\nProcessed By User #").append(s.getProcessedBy()) // Executes UI or application statement
                      .append(String.format("\nTotal: PHP %,.2f\n\nItems:\n", s.getTotalCentavos() / 100.0)); // Executes UI or application statement
                    for (SaleItem item : s.getItems()) { // Iterates over collection or index range
                        sb.append(String.format(" - %s x%d @ PHP %,.2f = PHP %,.2f\n", // Executes UI or application statement
                            item.getProductName(), // Executes UI or application statement
                            item.getQuantity(), // Executes UI or application statement
                            item.getUnitPriceCentavos() / 100.0, // Executes UI or application statement
                            item.getSubtotalCentavos() / 100.0)); // Executes UI or application statement
                    }
                    JOptionPane.showMessageDialog(dialog, sb.toString(), "Sale Receipt #" + saleId, JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                } catch (Exception ex) { // Handles exception thrown within try block
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Sales History", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
                }
            });
            btnClose.addActionListener(e -> dialog.dispose()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

            JPanel btnBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT)); // Instantiates object or helper structure
            btnBar.add(btnDetails); // Adds child component or item to container/collection
            btnBar.add(btnClose); // Adds child component or item to container/collection

            JScrollPane scroll = new JScrollPane(table); // Instantiates object or helper structure
            scroll.setPreferredSize(new Dimension(620, 280)); // Configures component sizing constraints
            dialog.add(scroll, BorderLayout.CENTER); // Adds child component or item to container/collection
            dialog.add(btnBar, BorderLayout.SOUTH); // Adds child component or item to container/collection
            dialog.pack(); // Executes UI or application statement
            dialog.setLocationRelativeTo(this); // Executes UI or application statement
            dialog.setVisible(true); // Updates window or component visibility
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sales History", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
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
        jLabel1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jButton3 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton5 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel4 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel6 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jButton6 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton7 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel5 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jbtnDashBoard = new javax.swing.JButton(); // Instantiates Swing UI component
        jLabel10 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel3 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel5 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel6 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel7 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel9 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel11 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel12 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel13 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel54 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel55 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel56 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel9 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel26 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel66 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel67 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel68 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel69 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel70 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel71 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel72 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel73 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel74 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel75 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel76 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel77 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel78 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel80 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel81 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel82 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel83 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel85 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel86 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel87 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel88 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel90 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel91 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel92 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel93 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel95 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel96 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel97 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel98 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel14 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel7 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel14 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel20 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel21 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel22 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel23 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel24 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel27 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel15 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel25 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel28 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel29 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel30 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel31 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jLabel32 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel8 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel8 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel10 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel16 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel11 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel17 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel12 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel18 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel13 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel15 = new javax.swing.JLabel(); // Instantiates Swing UI component

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE); // Configures window close behavior
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jPanel1.setBackground(new java.awt.Color(245, 245, 245)); // Sets background fill color
        jPanel1.setName("⤷ Promo"); // NOI18N - Executes UI or application statement
        jPanel1.setPreferredSize(new java.awt.Dimension(1280, 800)); // Configures component sizing constraints
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jPanel2.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jPanel2.setPreferredSize(new java.awt.Dimension(245, 800)); // Configures component sizing constraints
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N - Configures component font family, style, and size
        jLabel1.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel1.setText("ꜜ"); // Sets display text on the UI component
        jLabel1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel1.setPreferredSize(new java.awt.Dimension(20, 20)); // Configures component sizing constraints
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 260, -1, -1)); // Adds child component or item to container/collection

        jButton3.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jButton3.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton3.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton3.setText("Merch Inventory"); // Sets display text on the UI component
        jButton3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton3.setPreferredSize(new java.awt.Dimension(205, 45)); // Configures component sizing constraints
        jPanel2.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 230, -1, -1)); // Adds child component or item to container/collection

        jButton5.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jButton5.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton5.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton5.setText("Settings"); // Sets display text on the UI component
        jButton5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton5.setPreferredSize(new java.awt.Dimension(205, 45)); // Configures component sizing constraints
        jPanel2.add(jButton5, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 570, -1, -1)); // Adds child component or item to container/collection

        jPanel4.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jPanel4.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jPanel4.setToolTipText(""); // Executes UI or application statement
        jPanel4.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jPanel4.setPreferredSize(new java.awt.Dimension(205, 45)); // Configures component sizing constraints
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel6.setFont(new java.awt.Font("Segoe UI Symbol", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel6.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel6.setText("⤷ Promo"); // Sets display text on the UI component
        jLabel6.setToolTipText(""); // Executes UI or application statement
        jPanel4.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 10, 99, 20)); // Adds child component or item to container/collection

        jPanel2.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, -1, -1)); // Adds child component or item to container/collection

        jButton6.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jButton6.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton6.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton6.setText("Log Out"); // Sets display text on the UI component
        jButton6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton6.setPreferredSize(new java.awt.Dimension(205, 45)); // Configures component sizing constraints
        jButton6.addActionListener(this::jButton6ActionPerformed); // Registers an ActionListener callback on the UI control
        jPanel2.add(jButton6, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 660, -1, -1)); // Adds child component or item to container/collection

        jButton7.setBackground(new java.awt.Color(30, 30, 30)); // Sets background fill color
        jButton7.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton7.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton7.setText("Rental Service"); // Sets display text on the UI component
        jButton7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jButton7.setPreferredSize(new java.awt.Dimension(205, 45)); // Configures component sizing constraints
        jPanel2.add(jButton7, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 390, -1, -1)); // Adds child component or item to container/collection

        jPanel5.setBackground(new java.awt.Color(163, 189, 211)); // Sets background fill color
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jbtnDashBoard.setBackground(new java.awt.Color(163, 189, 211)); // Sets background fill color
        jbtnDashBoard.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jbtnDashBoard.setForeground(new java.awt.Color(30, 30, 30)); // Sets foreground text color
        jbtnDashBoard.setText("Dashboard"); // Sets display text on the UI component
        jbtnDashBoard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        jbtnDashBoard.setPreferredSize(new java.awt.Dimension(205, 45)); // Configures component sizing constraints
        jPanel5.add(jbtnDashBoard, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1)); // Adds child component or item to container/collection

        jPanel2.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 140, 250, 70)); // Adds child component or item to container/collection

        jLabel10.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel10.setFont(new java.awt.Font("Bodoni MT Black", 1, 36)); // NOI18N - Configures component font family, style, and size
        jLabel10.setForeground(new java.awt.Color(0, 204, 255)); // Sets foreground text color
        jLabel10.setText("CORE"); // Sets display text on the UI component
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 50, -1, -1)); // Adds child component or item to container/collection

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1)); // Adds child component or item to container/collection

        jPanel3.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel3.setPreferredSize(new java.awt.Dimension(1035, 135)); // Configures component sizing constraints
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N - Configures component font family, style, and size
        jLabel2.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel2.setText("Welcome back, Elijah Yanto!"); // Sets display text on the UI component
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 30, 490, 50)); // Adds child component or item to container/collection

        jLabel3.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel3.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel3.setText("Let's take a detailed look at your inventory today."); // Sets display text on the UI component
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 90, -1, -1)); // Adds child component or item to container/collection

        jLabel4.setFont(new java.awt.Font("Yu Gothic UI", 0, 12)); // NOI18N - Configures component font family, style, and size
        jLabel4.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel4.setText("Organization Member"); // Sets display text on the UI component
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 80, -1, -1)); // Adds child component or item to container/collection

        jLabel5.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel5.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel5.setText("Elijah Yanto"); // Sets display text on the UI component
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(1000, 60, -1, -1)); // Adds child component or item to container/collection

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(245, 0, 1180, 140)); // Adds child component or item to container/collection

        jPanel6.setBackground(new java.awt.Color(206, 208, 211)); // Sets background fill color
        jPanel6.setForeground(java.awt.Color.white); // Sets foreground text color
        jPanel6.setPreferredSize(new java.awt.Dimension(515, 300)); // Configures component sizing constraints
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel7.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel7.setText("Fri "); // Sets display text on the UI component
        jPanel6.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 60, 30, -1)); // Adds child component or item to container/collection

        jLabel9.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel9.setText("November 2026"); // Sets display text on the UI component
        jPanel6.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 110, -1)); // Adds child component or item to container/collection

        jLabel11.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel11.setText("Sat "); // Sets display text on the UI component
        jPanel6.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 60, 30, -1)); // Adds child component or item to container/collection

        jLabel12.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel12.setText("Sun "); // Sets display text on the UI component
        jPanel6.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 60, 30, -1)); // Adds child component or item to container/collection

        jLabel13.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel13.setText("Mon "); // Sets display text on the UI component
        jPanel6.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 60, 40, -1)); // Adds child component or item to container/collection

        jLabel54.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel54.setText("Tue "); // Sets display text on the UI component
        jPanel6.add(jLabel54, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 60, 30, -1)); // Adds child component or item to container/collection

        jLabel55.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel55.setText("Wed "); // Sets display text on the UI component
        jPanel6.add(jLabel55, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 60, 40, -1)); // Adds child component or item to container/collection

        jLabel56.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel56.setText("Thu "); // Sets display text on the UI component
        jPanel6.add(jLabel56, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 60, 30, -1)); // Adds child component or item to container/collection

        jPanel9.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel26.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel26.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel26.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel26.setText("   29"); // Sets display text on the UI component
        jPanel9.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 40, 30)); // Adds child component or item to container/collection

        jLabel66.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel66.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel66.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel66.setText("   1"); // Sets display text on the UI component
        jLabel66.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jPanel9.add(jLabel66, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel67.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel67.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel67.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel67.setText("   8"); // Sets display text on the UI component
        jPanel9.add(jLabel67, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel68.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel68.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel68.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel68.setText("   15"); // Sets display text on the UI component
        jPanel9.add(jLabel68, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel69.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel69.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel69.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel69.setText("   22"); // Sets display text on the UI component
        jPanel9.add(jLabel69, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 40, 30)); // Adds child component or item to container/collection

        jLabel70.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel70.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel70.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel70.setText("   2"); // Sets display text on the UI component
        jPanel9.add(jLabel70, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel71.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel71.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel71.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel71.setText("   9"); // Sets display text on the UI component
        jPanel9.add(jLabel71, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel72.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel72.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel72.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel72.setText("   16"); // Sets display text on the UI component
        jPanel9.add(jLabel72, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel73.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel73.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel73.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel73.setText("   23"); // Sets display text on the UI component
        jPanel9.add(jLabel73, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 130, 40, 30)); // Adds child component or item to container/collection

        jLabel74.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel74.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel74.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel74.setText("   30"); // Sets display text on the UI component
        jPanel9.add(jLabel74, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 170, 40, 30)); // Adds child component or item to container/collection

        jLabel75.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel75.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel75.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel75.setText("   3"); // Sets display text on the UI component
        jPanel9.add(jLabel75, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel76.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel76.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel76.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel76.setText("   10"); // Sets display text on the UI component
        jPanel9.add(jLabel76, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel77.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel77.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel77.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel77.setText("   17"); // Sets display text on the UI component
        jPanel9.add(jLabel77, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel78.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel78.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel78.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel78.setText("   24"); // Sets display text on the UI component
        jPanel9.add(jLabel78, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 130, 40, 30)); // Adds child component or item to container/collection

        jLabel80.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel80.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel80.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel80.setText("   4"); // Sets display text on the UI component
        jPanel9.add(jLabel80, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel81.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel81.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel81.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel81.setText("   11"); // Sets display text on the UI component
        jPanel9.add(jLabel81, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel82.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel82.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel82.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel82.setText("   18"); // Sets display text on the UI component
        jPanel9.add(jLabel82, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel83.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel83.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel83.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel83.setText("   25"); // Sets display text on the UI component
        jPanel9.add(jLabel83, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 130, 40, 30)); // Adds child component or item to container/collection

        jLabel85.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel85.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel85.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel85.setText("   5"); // Sets display text on the UI component
        jPanel9.add(jLabel85, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel86.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel86.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel86.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel86.setText("   12"); // Sets display text on the UI component
        jPanel9.add(jLabel86, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel87.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel87.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel87.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel87.setText("   19"); // Sets display text on the UI component
        jPanel9.add(jLabel87, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel88.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel88.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel88.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel88.setText("   26"); // Sets display text on the UI component
        jPanel9.add(jLabel88, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 130, 40, 30)); // Adds child component or item to container/collection

        jLabel90.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel90.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel90.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel90.setText("   6"); // Sets display text on the UI component
        jPanel9.add(jLabel90, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel91.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel91.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel91.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel91.setText("   13"); // Sets display text on the UI component
        jPanel9.add(jLabel91, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel92.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel92.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel92.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel92.setText("   20"); // Sets display text on the UI component
        jPanel9.add(jLabel92, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel93.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel93.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel93.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel93.setText("   27"); // Sets display text on the UI component
        jPanel9.add(jLabel93, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 130, 40, 30)); // Adds child component or item to container/collection

        jLabel95.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel95.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel95.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel95.setText("   7"); // Sets display text on the UI component
        jPanel9.add(jLabel95, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 10, 40, 30)); // Adds child component or item to container/collection

        jLabel96.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel96.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel96.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel96.setText("   14"); // Sets display text on the UI component
        jPanel9.add(jLabel96, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 50, 40, 30)); // Adds child component or item to container/collection

        jLabel97.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel97.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel97.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel97.setText("   21"); // Sets display text on the UI component
        jPanel9.add(jLabel97, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 90, 40, 30)); // Adds child component or item to container/collection

        jLabel98.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jLabel98.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel98.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel98.setText("   28"); // Sets display text on the UI component
        jPanel9.add(jLabel98, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 130, 40, 30)); // Adds child component or item to container/collection

        jPanel6.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 470, 220)); // Adds child component or item to container/collection

        jLabel14.setFont(new java.awt.Font("Yu Gothic UI", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel14.setText("Calendar"); // Sets display text on the UI component
        jPanel6.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 90, -1)); // Adds child component or item to container/collection

        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 160, -1, 320)); // Adds child component or item to container/collection

        jPanel7.setBackground(new java.awt.Color(206, 208, 211)); // Sets background fill color
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jPanel14.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel20.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel20.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel20.setText("November 2026"); // Sets display text on the UI component
        jLabel20.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel14.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 170, 110, -1)); // Adds child component or item to container/collection

        jLabel21.setFont(new java.awt.Font("Yu Gothic UI", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel21.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel21.setText("₱"); // Sets display text on the UI component
        jLabel21.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel14.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 70, 20, 30)); // Adds child component or item to container/collection

        jLabel22.setFont(new java.awt.Font("Yu Gothic UI", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel22.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel22.setText("123-456-7890"); // Sets display text on the UI component
        jLabel22.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel14.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 170, 150, 40)); // Adds child component or item to container/collection

        jLabel23.setFont(new java.awt.Font("Yu Gothic UI", 1, 48)); // NOI18N - Configures component font family, style, and size
        jLabel23.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel23.setText("3, 000. 50"); // Sets display text on the UI component
        jLabel23.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel14.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 70, 260, 70)); // Adds child component or item to container/collection

        jLabel24.setFont(new java.awt.Font("Yu Gothic UI", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel24.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel24.setText("****"); // Sets display text on the UI component
        jLabel24.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel14.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 150, 40, 40)); // Adds child component or item to container/collection

        jLabel27.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel27.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel27.setText("Total Sales"); // Sets display text on the UI component
        jLabel27.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel14.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 110, -1)); // Adds child component or item to container/collection

        jPanel7.add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 40, 400, 240)); // Adds child component or item to container/collection

        jPanel15.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel15.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel25.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel25.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel25.setText("Stickers____________________________________________________________ 90"); // Sets display text on the UI component
        jLabel25.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel15.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 180, 440, -1)); // Adds child component or item to container/collection

        jLabel28.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel28.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel28.setText("Stock Status"); // Sets display text on the UI component
        jLabel28.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel15.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 110, -1)); // Adds child component or item to container/collection

        jLabel29.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel29.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel29.setText("Shirt ______________________________________________________________ 40"); // Sets display text on the UI component
        jLabel29.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel15.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 60, 490, -1)); // Adds child component or item to container/collection

        jLabel30.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel30.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel30.setText("Tote Bag__________________________________________________________ 19"); // Sets display text on the UI component
        jLabel30.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel15.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 90, 430, -1)); // Adds child component or item to container/collection

        jLabel31.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel31.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel31.setText("Button Pins_______________________________________________________ 115"); // Sets display text on the UI component
        jLabel31.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel15.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 120, 430, -1)); // Adds child component or item to container/collection

        jLabel32.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel32.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jLabel32.setText("Keychain___________________________________________________________ 35"); // Sets display text on the UI component
        jLabel32.setPreferredSize(new java.awt.Dimension(180, 30)); // Configures component sizing constraints
        jPanel15.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 150, 440, -1)); // Adds child component or item to container/collection

        jPanel7.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 310, 510, 250)); // Adds child component or item to container/collection

        jPanel1.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 160, 610, 590)); // Adds child component or item to container/collection

        jPanel8.setBackground(new java.awt.Color(206, 208, 211)); // Sets background fill color
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel8.setFont(new java.awt.Font("Yu Gothic UI", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel8.setText("Recent Activities"); // Sets display text on the UI component
        jPanel8.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 150, -1)); // Adds child component or item to container/collection

        jPanel10.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel16.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel16.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel16.setText("Activity 1"); // Sets display text on the UI component
        jPanel10.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 100, -1)); // Adds child component or item to container/collection

        jPanel8.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 40, 460, 40)); // Adds child component or item to container/collection

        jPanel11.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel11.setPreferredSize(new java.awt.Dimension(460, 50)); // Configures component sizing constraints
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel17.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel17.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel17.setText("Activity 2"); // Sets display text on the UI component
        jPanel11.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 100, -1)); // Adds child component or item to container/collection

        jPanel8.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 90, 460, 40)); // Adds child component or item to container/collection

        jPanel12.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel12.setPreferredSize(new java.awt.Dimension(460, 50)); // Configures component sizing constraints
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel18.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel18.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel18.setText("Activity 3"); // Sets display text on the UI component
        jPanel12.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 100, -1)); // Adds child component or item to container/collection

        jPanel8.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 140, -1, 40)); // Adds child component or item to container/collection

        jPanel13.setBackground(new java.awt.Color(13, 47, 90)); // Sets background fill color
        jPanel13.setPreferredSize(new java.awt.Dimension(460, 50)); // Configures component sizing constraints
        jPanel13.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout()); // Assigns layout manager to container

        jLabel15.setFont(new java.awt.Font("Yu Gothic UI", 1, 14)); // NOI18N - Configures component font family, style, and size
        jLabel15.setForeground(new java.awt.Color(204, 204, 204)); // Sets foreground text color
        jLabel15.setText("Activity 4"); // Sets display text on the UI component
        jPanel13.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 100, -1)); // Adds child component or item to container/collection

        jPanel8.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 190, -1, 40)); // Adds child component or item to container/collection

        jPanel1.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(890, 490, 520, 260)); // Adds child component or item to container/collection

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1420, 770)); // Adds child component or item to container/collection

        pack(); // Sizes window to fit preferred component dimensions
    }// </editor-fold>//GEN-END:initComponents

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed - [OOP: Encapsulation] Private helper method jButton6ActionPerformed encapsulating internal UI/business logic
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
    }//GEN-LAST:event_jButton6ActionPerformed - Executes UI or application statement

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
        java.awt.EventQueue.invokeLater(() -> new DashboardPanel().setVisible(true)); // [OOP: Composition] Opens target application frame
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel11; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel12; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel13; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel14; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel15; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel16; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel17; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel18; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel20; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel21; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel22; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel23; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel24; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel25; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel26; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel27; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel28; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel29; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel30; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel31; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel32; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel54; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel55; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel56; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel66; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel67; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel68; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel69; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel70; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel71; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel72; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel73; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel74; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel75; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel76; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel77; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel78; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel80; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel81; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel82; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel83; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel85; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel86; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel87; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel88; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel90; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel91; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel92; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel93; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel95; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel96; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel97; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel98; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel11; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel12; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel13; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel14; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel15; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jbtnDashBoard; // [OOP: Encapsulation] Private instance field hidden from external classes
    // End of variables declaration//GEN-END:variables
}
