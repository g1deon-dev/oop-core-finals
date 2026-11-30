/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.oop.core.finals.view;

import com.mycompany.oop.core.finals.model.Rental;
import com.mycompany.oop.core.finals.model.RentalItem;
import com.mycompany.oop.core.finals.model.RentalStatus;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.RentalPaymentService;
import com.mycompany.oop.core.finals.service.RentalService;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Purpose: Swing JFrame panel for the Rental Service module, managing rental creation,
 * equipment selection, date/time scheduling, payment recording, and rental status updates.
 *
 * OOP Pillars & Concepts Used in This File:
 * - Inheritance: Extends javax.swing.JFrame to inherit top-level Swing window behavior.
 * - Encapsulation: Private session, service, equipment-rate map, and UI component fields
 *   hide internal rental management state.
 * - Abstraction: Delegates rental persistence, status transitions, and payment handling to
 *   RentalService and RentalPaymentService, hiding CSV/DB and domain logic.
 * - Composition / Aggregation: Has-a UserSession, RentalService, and RentalPaymentService.
 * - Polymorphism (Method Overloading): Overloads the constructor with and without UserSession.
 * - Polymorphism (Lambda / Functional Interface): Uses lambda expressions as ActionListener
 *   implementations for all button and form events.
 *
 * @author Admin
 */
public class RentalServicePanel extends javax.swing.JFrame { // [OOP: Inheritance] Extends javax.swing.JFrame to inherit top-level Swing window behavior
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RentalServicePanel.class.getName()); // [OOP: Encapsulation] Private class-level constant
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // [OOP: Encapsulation] Private class-level constant
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm"); // [OOP: Encapsulation] Private class-level constant

    private UserSession session; // [OOP: Encapsulation / Composition] Private service or session reference
    private RentalService rentalService; // [OOP: Encapsulation / Composition] Private service or session reference
    private RentalPaymentService paymentService; // [OOP: Encapsulation / Composition] Private service or session reference

    private final Map<String, Integer> equipmentRatesCentavos = new LinkedHashMap<>(); // [OOP: Encapsulation / Composition] Private component or service field
    private final List<Rental> displayedPendingRentals = new ArrayList<>(); // [OOP: Encapsulation / Composition] Private component or service field

    /**
     * Creates new form RentalServicePanel
     */
    public RentalServicePanel() { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for RentalServicePanel
        this(null); // Executes UI or application statement
    }

    public RentalServicePanel(UserSession session) { // [OOP: Polymorphism - Method Overloading] Overloaded constructor for RentalServicePanel
        initComponents(); // Initializes NetBeans-generated Swing components
        initBackend(session); // Initializes backend services, layout polish, and event listeners
    }

    private void initBackend(UserSession session) { // [OOP: Encapsulation] Private helper method initBackend encapsulating internal UI/business logic
        this.session = session; // Assigns or updates variable/field value
        this.rentalService = new RentalService(); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic
        this.paymentService = new RentalPaymentService(); // [OOP: Abstraction / Composition] Instantiates service layer object to delegate business logic

        polishLayout(); // Applies custom layout styling and screen-fit adjustments
        populateFormOptions(); // Executes UI or application statement
        setupListeners(); // Wires action and interaction listeners for UI controls

        if (session != null && session.isLoggedIn()) { // Conditional branch checking state or validation rule
            jLabel2.setText(session.getCurrentUser().getFullName()); // Sets display text on the UI component
            jLabel1.setText(session.getCurrentUser().getRole().name()); // Sets display text on the UI component
            loadPendingCancellations(); // Executes UI or application statement
        } else { // Fallback branch when prior conditions are false
            clearCancellationCards(); // Executes UI or application statement
        }
    }

    private void polishLayout() { // [OOP: Encapsulation] Private helper method polishLayout encapsulating internal UI/business logic
        jLabel5.setText("Manage equipment rentals, monitor booking statuses, and track equipment returns."); // Sets display text on the UI component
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

        JLabel lblLogo = new JLabel(); // Instantiates object or helper structure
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

        jLabel6.setFont(new java.awt.Font("Segoe UI Historic", java.awt.Font.BOLD, 14)); // Configures component font family, style, and size
        jLabel6.setText("Total Amount: PHP 0.00"); // Sets display text on the UI component

        pack(); // Sizes window to fit preferred component dimensions
        setLocationRelativeTo(null); // Positions window relative to parent or screen center
    }

    private void populateFormOptions() { // [OOP: Encapsulation] Private helper method populateFormOptions encapsulating internal UI/business logic
        equipmentRatesCentavos.clear(); // Executes UI or application statement
        equipmentRatesCentavos.put("Speakers(2) + Sound System + Wireless Mics(2 with receiver) - Inside BUCS (PHP 350.00/day)", 35000); // Executes UI or application statement
        equipmentRatesCentavos.put("Speakers(2) + Sound System + Wireless Mics(2 with receiver) - Outside BUCS (PHP 450.00/day)", 45000); // Executes UI or application statement

        DefaultComboBoxModel<String> equipModel = new DefaultComboBoxModel<>(); // Instantiates object or helper structure
        equipModel.addElement("-- Select Equipment --"); // Executes UI or application statement
        for (String label : equipmentRatesCentavos.keySet()) { // Iterates over collection or index range
            equipModel.addElement(label); // Executes UI or application statement
        }
        jComboBox1.setModel(equipModel); // Binds data model to Swing component

        List<String> dates = new ArrayList<>(); // Instantiates object or helper structure
        dates.add("-- Select Date --"); // Adds child component or item to container/collection
        LocalDate today = LocalDate.now(); // Assigns or updates variable/field value
        for (int i = 0; i <= 30; i++) { // Iterates over collection or index range
            dates.add(today.plusDays(i).format(DATE_FMT)); // Adds child component or item to container/collection
        }
        jComboBox2.setModel(new DefaultComboBoxModel<>(dates.toArray(new String[0]))); // Binds data model to Swing component
        jComboBox4.setModel(new DefaultComboBoxModel<>(dates.toArray(new String[0]))); // Binds data model to Swing component
        jComboBox6.setModel(new DefaultComboBoxModel<>(dates.toArray(new String[0]))); // Binds data model to Swing component
        jComboBox6.setSelectedIndex(1); // default actual return to today

        List<String> times = new ArrayList<>(); // Instantiates object or helper structure
        times.add("--Time--"); // Adds child component or item to container/collection
        for (int h = 8; h <= 20; h++) { // Iterates over collection or index range
            times.add(String.format("%02d:00", h)); // Adds child component or item to container/collection
        }
        jComboBox3.setModel(new DefaultComboBoxModel<>(times.toArray(new String[0]))); // Binds data model to Swing component
        jComboBox5.setModel(new DefaultComboBoxModel<>(times.toArray(new String[0]))); // Binds data model to Swing component
        jComboBox7.setModel(new DefaultComboBoxModel<>(times.toArray(new String[0]))); // Binds data model to Swing component
        jComboBox7.setSelectedItem("12:00"); // Executes UI or application statement

        jComboBox8.setModel(new DefaultComboBoxModel<>(new String[] { // Binds data model to Swing component
            "-- Select Condition --", "Good", "Minor Wear", "Damaged" // Executes UI or application statement
        }));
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
        btnRentalService.addActionListener(e -> loadPendingCancellations()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton6.addActionListener(e -> showAccountSettings()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton2.addActionListener(e -> { // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
            new RentalServicePanel2(session).setVisible(true); // [OOP: Composition] Opens target application frame
            this.dispose(); // Closes and disposes the current frame
        });

        jComboBox1.addActionListener(e -> updateTotalAmount()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jComboBox2.addActionListener(e -> updateTotalAmount()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jComboBox3.addActionListener(e -> updateTotalAmount()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jComboBox4.addActionListener(e -> updateTotalAmount()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jComboBox5.addActionListener(e -> updateTotalAmount()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        jButton3.addActionListener(e -> handleSaveBooking()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton10.addActionListener(e -> handleRecordReturn()); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface

        jButton7.addActionListener(e -> handleCancellationAction(0, true)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton4.addActionListener(e -> handleCancellationAction(0, false)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton8.addActionListener(e -> handleCancellationAction(1, true)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
        jButton9.addActionListener(e -> handleCancellationAction(1, false)); // [OOP: Polymorphism] Lambda expression implementing functional listener/callback interface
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
        jPanel6 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel7 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        btnRenterName = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRenterName1 = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRenterName2 = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRenterName3 = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRenterName4 = new javax.swing.JButton(); // Instantiates Swing UI component
        txtRenterName = new javax.swing.JTextField(); // Instantiates Swing UI component
        txtContactNum = new javax.swing.JTextField(); // Instantiates Swing UI component
        txtRenterAddress = new javax.swing.JTextField(); // Instantiates Swing UI component
        txtEventVenue = new javax.swing.JTextField(); // Instantiates Swing UI component
        jTextField5 = new javax.swing.JTextField(); // Instantiates Swing UI component
        btnRenterName5 = new javax.swing.JButton(); // Instantiates Swing UI component
        jComboBox1 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        btnRenterName6 = new javax.swing.JButton(); // Instantiates Swing UI component
        jComboBox2 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        btnRenterName7 = new javax.swing.JButton(); // Instantiates Swing UI component
        jComboBox3 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        btnRenterName8 = new javax.swing.JButton(); // Instantiates Swing UI component
        btnRenterName9 = new javax.swing.JButton(); // Instantiates Swing UI component
        jComboBox4 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        jComboBox5 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        jPanel8 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jLabel6 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jButton3 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel9 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel11 = new javax.swing.JPanel(); // Instantiates Swing UI component
        pnlPreOrder = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId2 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId3 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jPanel10 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lbOrderId4 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId5 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId6 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jButton7 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton4 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel12 = new javax.swing.JPanel(); // Instantiates Swing UI component
        lbOrderId7 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId8 = new javax.swing.JLabel(); // Instantiates Swing UI component
        lbOrderId9 = new javax.swing.JLabel(); // Instantiates Swing UI component
        jButton8 = new javax.swing.JButton(); // Instantiates Swing UI component
        jButton9 = new javax.swing.JButton(); // Instantiates Swing UI component
        jPanel13 = new javax.swing.JPanel(); // Instantiates Swing UI component
        jPanel14 = new javax.swing.JPanel(); // Instantiates Swing UI component
        pnlPreOrder1 = new javax.swing.JLabel(); // Instantiates Swing UI component
        btnRenterName10 = new javax.swing.JButton(); // Instantiates Swing UI component
        txtContactNum1 = new javax.swing.JTextField(); // Instantiates Swing UI component
        A = new javax.swing.JButton(); // Instantiates Swing UI component
        jComboBox6 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        jComboBox7 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        Condition = new javax.swing.JButton(); // Instantiates Swing UI component
        jComboBox8 = new javax.swing.JComboBox<>(); // Instantiates Swing UI component
        Condition1 = new javax.swing.JButton(); // Instantiates Swing UI component
        txtContactNum2 = new javax.swing.JTextField(); // Instantiates Swing UI component
        Condition2 = new javax.swing.JButton(); // Instantiates Swing UI component
        Condition3 = new javax.swing.JButton(); // Instantiates Swing UI component
        txtContactNum3 = new javax.swing.JTextField(); // Instantiates Swing UI component
        txtContactNum4 = new javax.swing.JTextField(); // Instantiates Swing UI component
        jButton10 = new javax.swing.JButton(); // Instantiates Swing UI component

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
        jLabel5.setText("Create merchandise bundles, manage promotional offers, and monitor customer pre-orders."); // Sets display text on the UI component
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

        jButton1.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color
        jButton1.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton1.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        jButton1.setText("Rental Booking"); // Sets display text on the UI component

        jButton2.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        jButton2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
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

        jPanel6.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        jPanel7.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color

        jLabel3.setFont(new java.awt.Font("Segoe UI Historic", 1, 18)); // NOI18N - Configures component font family, style, and size
        jLabel3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel3.setText("RENTAL BOOKING FORM"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7); // Instantiates Swing UI component
        jPanel7.setLayout(jPanel7Layout); // Assigns layout manager to container
        jPanel7Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel7Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(71, 71, 71) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(98, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel7Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel7Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(10, 10, 10) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addGap(10, 10, 10)) // Configures GroupLayout positioning and spacing
        );

        btnRenterName.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName.setText("Renter Name:"); // Sets display text on the UI component
        btnRenterName.setBorder(null); // Applies border styling or padding
        btnRenterName.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName.addActionListener(this::btnRenterNameActionPerformed); // Registers an ActionListener callback on the UI control

        btnRenterName1.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName1.setText("Contact Number:"); // Sets display text on the UI component
        btnRenterName1.setBorder(null); // Applies border styling or padding
        btnRenterName1.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName1.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName1.addActionListener(this::btnRenterName1ActionPerformed); // Registers an ActionListener callback on the UI control

        btnRenterName2.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName2.setText("Rental Purpose:"); // Sets display text on the UI component
        btnRenterName2.setBorder(null); // Applies border styling or padding
        btnRenterName2.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName2.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName2.addActionListener(this::btnRenterName2ActionPerformed); // Registers an ActionListener callback on the UI control

        btnRenterName3.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName3.setText("Event Venue/Location:"); // Sets display text on the UI component
        btnRenterName3.setBorder(null); // Applies border styling or padding
        btnRenterName3.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName3.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName3.addActionListener(this::btnRenterName3ActionPerformed); // Registers an ActionListener callback on the UI control

        btnRenterName4.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName4.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName4.setText("Renter Adress"); // Sets display text on the UI component
        btnRenterName4.setBorder(null); // Applies border styling or padding
        btnRenterName4.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName4.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName4.addActionListener(this::btnRenterName4ActionPerformed); // Registers an ActionListener callback on the UI control

        txtRenterName.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        txtRenterName.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        txtContactNum.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        txtRenterAddress.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        txtRenterAddress.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        txtEventVenue.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        txtEventVenue.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        jTextField5.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jTextField5.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        btnRenterName5.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName5.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName5.setText("Select an Equipment:"); // Sets display text on the UI component
        btnRenterName5.setBorder(null); // Applies border styling or padding
        btnRenterName5.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName5.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName5.addActionListener(this::btnRenterName5ActionPerformed); // Registers an ActionListener callback on the UI control

        jComboBox1.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Equipment --", "Speaker", "Sound System with Microphone", " " })); // Binds data model to Swing component

        btnRenterName6.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName6.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName6.setText("Pick-up Date:"); // Sets display text on the UI component
        btnRenterName6.setBorder(null); // Applies border styling or padding
        btnRenterName6.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName6.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName6.addActionListener(this::btnRenterName6ActionPerformed); // Registers an ActionListener callback on the UI control

        jComboBox2.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Date --" })); // Binds data model to Swing component

        btnRenterName7.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName7.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName7.setText("Time:"); // Sets display text on the UI component
        btnRenterName7.setBorder(null); // Applies border styling or padding
        btnRenterName7.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName7.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName7.addActionListener(this::btnRenterName7ActionPerformed); // Registers an ActionListener callback on the UI control

        jComboBox3.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Time--", " " })); // Binds data model to Swing component
        jComboBox3.addActionListener(this::jComboBox3ActionPerformed); // Registers an ActionListener callback on the UI control

        btnRenterName8.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName8.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName8.setText("Return Date:"); // Sets display text on the UI component
        btnRenterName8.setBorder(null); // Applies border styling or padding
        btnRenterName8.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName8.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName8.addActionListener(this::btnRenterName8ActionPerformed); // Registers an ActionListener callback on the UI control

        btnRenterName9.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName9.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName9.setText("Time:"); // Sets display text on the UI component
        btnRenterName9.setBorder(null); // Applies border styling or padding
        btnRenterName9.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName9.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName9.addActionListener(this::btnRenterName9ActionPerformed); // Registers an ActionListener callback on the UI control

        jComboBox4.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox4.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Date --" })); // Binds data model to Swing component

        jComboBox5.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox5.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Time--", " ", " " })); // Binds data model to Swing component

        jPanel8.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        jLabel6.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        jLabel6.setText("Total Amount"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8); // Instantiates Swing UI component
        jPanel8.setLayout(jPanel8Layout); // Assigns layout manager to container
        jPanel8Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel8Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(27, 27, 27) // Configures GroupLayout positioning and spacing
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(29, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel8Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel8Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(66, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jButton3.setBackground(new java.awt.Color(163, 190, 211)); // Sets background fill color
        jButton3.setFont(new java.awt.Font("Segoe UI Historic", 1, 18)); // NOI18N - Configures component font family, style, and size
        jButton3.setForeground(new java.awt.Color(76, 129, 163)); // Sets foreground text color
        jButton3.setText("Save Receipt"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6); // Instantiates Swing UI component
        jPanel6.setLayout(jPanel6Layout); // Assigns layout manager to container
        jPanel6Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING) // Configures GroupLayout positioning and spacing
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                            .addGap(10, 10, 10) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING) // Configures GroupLayout positioning and spacing
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                        .addGap(231, 231, 231) // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName1, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                    .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                    .addComponent(btnRenterName4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                    .addGap(6, 6, 6) // Configures GroupLayout positioning and spacing
                                    .addComponent(txtRenterName, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                    .addGap(23, 23, 23) // Configures GroupLayout positioning and spacing
                                    .addComponent(txtContactNum)))) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                            .addContainerGap() // Configures GroupLayout positioning and spacing
                            .addComponent(txtRenterAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 508, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(10, 10, 10) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING) // Configures GroupLayout positioning and spacing
                                .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 508, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                    .addComponent(btnRenterName3, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addGap(6, 6, 6) // Configures GroupLayout positioning and spacing
                                        .addComponent(txtEventVenue, javax.swing.GroupLayout.PREFERRED_SIZE, 508, javax.swing.GroupLayout.PREFERRED_SIZE)))) // Configures GroupLayout positioning and spacing
                            .addComponent(btnRenterName2, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName5, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                        .addGap(117, 117, 117)) // Configures GroupLayout positioning and spacing
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 228, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))) // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                                        .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName6, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                        .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName7, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                                        .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName8, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                        .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                                        .addComponent(btnRenterName9, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                        .addGap(57, 57, 57) // Configures GroupLayout positioning and spacing
                                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))))))) // Configures GroupLayout positioning and spacing
                .addContainerGap(14, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel6Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(15, 15, 15) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(12, 12, 12) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRenterName1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRenterName, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(txtRenterName, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(txtContactNum, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRenterName4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(txtRenterAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRenterName3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(txtEventVenue, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(btnRenterName2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRenterName5, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRenterName6, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRenterName7, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                            .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addComponent(btnRenterName9, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addComponent(btnRenterName8, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel6Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                            .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                            .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(11, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel9.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        jPanel11.setBackground(new java.awt.Color(9, 30, 57)); // Sets background fill color

        pnlPreOrder.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        pnlPreOrder.setForeground(new java.awt.Color(245, 245, 245)); // Sets foreground text color
        pnlPreOrder.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        pnlPreOrder.setText("CANCELLATION REQUEST"); // Sets display text on the UI component
        pnlPreOrder.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11); // Instantiates Swing UI component
        jPanel11.setLayout(jPanel11Layout); // Assigns layout manager to container
        jPanel11Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(95, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(pnlPreOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(86, 86, 86)) // Configures GroupLayout positioning and spacing
        );
        jPanel11Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addComponent(pnlPreOrder, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );

        lbOrderId.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId.setText("Rental ID"); // Sets display text on the UI component

        lbOrderId1.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId1.setText("Customer Name"); // Sets display text on the UI component

        lbOrderId2.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId2.setText("Reason"); // Sets display text on the UI component

        lbOrderId3.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId3.setText("Action"); // Sets display text on the UI component

        lbOrderId4.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId4.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId4.setText("SP-01"); // Sets display text on the UI component

        lbOrderId5.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId5.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId5.setText("Frich Ramos"); // Sets display text on the UI component

        lbOrderId6.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId6.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId6.setText("Not Needed "); // Sets display text on the UI component

        jButton7.setBackground(new java.awt.Color(218, 245, 228)); // Sets background fill color
        jButton7.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); // NOI18N - Configures component font family, style, and size
        jButton7.setForeground(new java.awt.Color(21, 128, 61)); // Sets foreground text color
        jButton7.setText("✔"); // Sets display text on the UI component

        jButton4.setBackground(new java.awt.Color(254, 225, 224)); // Sets background fill color
        jButton4.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); // NOI18N - Configures component font family, style, and size
        jButton4.setForeground(new java.awt.Color(224, 46, 42)); // Sets foreground text color
        jButton4.setText("✘"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10); // Instantiates Swing UI component
        jPanel10.setLayout(jPanel10Layout); // Assigns layout manager to container
        jPanel10Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel10Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderId4, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderId5, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderId6, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel10Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel10Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(10, 10, 10) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId4, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId5, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId6, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(10, 10, 10)) // Configures GroupLayout positioning and spacing
        );

        lbOrderId7.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId7.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId7.setText("SP-01"); // Sets display text on the UI component

        lbOrderId8.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId8.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId8.setText("Frich Ramos"); // Sets display text on the UI component

        lbOrderId9.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N - Configures component font family, style, and size
        lbOrderId9.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        lbOrderId9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        lbOrderId9.setText("Not Needed "); // Sets display text on the UI component

        jButton8.setBackground(new java.awt.Color(218, 245, 228)); // Sets background fill color
        jButton8.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); // NOI18N - Configures component font family, style, and size
        jButton8.setForeground(new java.awt.Color(21, 128, 61)); // Sets foreground text color
        jButton8.setText("✔"); // Sets display text on the UI component

        jButton9.setBackground(new java.awt.Color(254, 225, 224)); // Sets background fill color
        jButton9.setFont(new java.awt.Font("Segoe UI Emoji", 1, 12)); // NOI18N - Configures component font family, style, and size
        jButton9.setForeground(new java.awt.Color(224, 46, 42)); // Sets foreground text color
        jButton9.setText("✘"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12); // Instantiates Swing UI component
        jPanel12.setLayout(jPanel12Layout); // Assigns layout manager to container
        jPanel12Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel12Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap() // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderId7, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderId8, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(lbOrderId9, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel12Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel12Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(10, 10, 10) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId8, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId9, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton8, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jButton9, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addGap(10, 10, 10)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9); // Instantiates Swing UI component
        jPanel9.setLayout(jPanel9Layout); // Assigns layout manager to container
        jPanel9Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel9Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel9Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(12, 12, 12) // Configures GroupLayout positioning and spacing
                        .addComponent(lbOrderId, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lbOrderId1, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lbOrderId2, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(lbOrderId3, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );
        jPanel9Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel9Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(14, 14, 14) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(lbOrderId3, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addContainerGap(66, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        jPanel13.setBackground(new java.awt.Color(227, 232, 238)); // Sets background fill color

        jPanel14.setBackground(new java.awt.Color(191, 205, 221)); // Sets background fill color

        pnlPreOrder1.setFont(new java.awt.Font("Segoe UI Historic", 1, 14)); // NOI18N - Configures component font family, style, and size
        pnlPreOrder1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        pnlPreOrder1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); // Configures component content alignment
        pnlPreOrder1.setText("RETURN ITEM FORM"); // Sets display text on the UI component
        pnlPreOrder1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER); // Configures component content alignment

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14); // Instantiates Swing UI component
        jPanel14.setLayout(jPanel14Layout); // Assigns layout manager to container
        jPanel14Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(95, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(pnlPreOrder1, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(86, 86, 86)) // Configures GroupLayout positioning and spacing
        );
        jPanel14Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addComponent(pnlPreOrder1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
        );

        btnRenterName10.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        btnRenterName10.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        btnRenterName10.setText("Rental ID:"); // Sets display text on the UI component
        btnRenterName10.setBorder(null); // Applies border styling or padding
        btnRenterName10.setContentAreaFilled(false); // Configures Swing component paint behavior
        btnRenterName10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        btnRenterName10.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        btnRenterName10.addActionListener(this::btnRenterName10ActionPerformed); // Registers an ActionListener callback on the UI control

        txtContactNum1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        A.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        A.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        A.setText("Actual Return Date:"); // Sets display text on the UI component
        A.setBorder(null); // Applies border styling or padding
        A.setContentAreaFilled(false); // Configures Swing component paint behavior
        A.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        A.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        A.addActionListener(this::AActionPerformed); // Registers an ActionListener callback on the UI control

        jComboBox6.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox6.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Date --" })); // Binds data model to Swing component

        jComboBox7.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox7.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox7.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Time--", " " })); // Binds data model to Swing component
        jComboBox7.addActionListener(this::jComboBox7ActionPerformed); // Registers an ActionListener callback on the UI control

        Condition.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        Condition.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        Condition.setText("Condition:"); // Sets display text on the UI component
        Condition.setBorder(null); // Applies border styling or padding
        Condition.setContentAreaFilled(false); // Configures Swing component paint behavior
        Condition.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        Condition.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        Condition.addActionListener(this::ConditionActionPerformed); // Registers an ActionListener callback on the UI control

        jComboBox8.setFont(new java.awt.Font("Segoe UI Historic", 0, 12)); // NOI18N - Configures component font family, style, and size
        jComboBox8.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        jComboBox8.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Select Condition--" })); // Binds data model to Swing component

        Condition1.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        Condition1.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        Condition1.setText("Late Fee:"); // Sets display text on the UI component
        Condition1.setBorder(null); // Applies border styling or padding
        Condition1.setContentAreaFilled(false); // Configures Swing component paint behavior
        Condition1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        Condition1.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        Condition1.addActionListener(this::Condition1ActionPerformed); // Registers an ActionListener callback on the UI control

        txtContactNum2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        Condition2.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        Condition2.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        Condition2.setText("Remarks:"); // Sets display text on the UI component
        Condition2.setBorder(null); // Applies border styling or padding
        Condition2.setContentAreaFilled(false); // Configures Swing component paint behavior
        Condition2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        Condition2.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        Condition2.addActionListener(this::Condition2ActionPerformed); // Registers an ActionListener callback on the UI control

        Condition3.setFont(new java.awt.Font("Segoe UI Historic", 1, 12)); // NOI18N - Configures component font family, style, and size
        Condition3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color
        Condition3.setText("Repair Fee:"); // Sets display text on the UI component
        Condition3.setBorder(null); // Applies border styling or padding
        Condition3.setContentAreaFilled(false); // Configures Swing component paint behavior
        Condition3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT); // Configures component content alignment
        Condition3.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM); // Configures component content alignment
        Condition3.addActionListener(this::Condition3ActionPerformed); // Registers an ActionListener callback on the UI control

        txtContactNum3.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        txtContactNum4.setForeground(new java.awt.Color(33, 86, 124)); // Sets foreground text color

        jButton10.setBackground(new java.awt.Color(163, 190, 211)); // Sets background fill color
        jButton10.setFont(new java.awt.Font("Segoe UI Historic", 1, 18)); // NOI18N - Configures component font family, style, and size
        jButton10.setForeground(new java.awt.Color(76, 129, 163)); // Sets foreground text color
        jButton10.setText("Record Return"); // Sets display text on the UI component

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13); // Instantiates Swing UI component
        jPanel13.setLayout(jPanel13Layout); // Assigns layout manager to container
        jPanel13Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(17, 17, 17) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(6, 6, 6) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(A, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(jComboBox7, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(btnRenterName10, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(txtContactNum1, javax.swing.GroupLayout.PREFERRED_SIZE, 354, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(Condition, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(jComboBox8, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(Condition2, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(txtContactNum2)) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(Condition1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(txtContactNum3, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                                .addComponent(Condition3, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addComponent(txtContactNum4))))) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                .addComponent(jButton10, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGap(136, 136, 136)) // Configures GroupLayout positioning and spacing
        );
        jPanel13Layout.setVerticalGroup( // Configures GroupLayout positioning and spacing
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel13Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addGap(14, 14, 14) // Configures GroupLayout positioning and spacing
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(btnRenterName10, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(txtContactNum1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false) // Configures GroupLayout positioning and spacing
                    .addComponent(A, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(jComboBox6, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                    .addComponent(jComboBox7)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                    .addComponent(Condition, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(jComboBox8)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(txtContactNum2, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addComponent(Condition2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                        .addComponent(txtContactNum3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addComponent(Condition1, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE) // Configures GroupLayout positioning and spacing
                        .addComponent(Condition3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addComponent(txtContactNum4, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addComponent(jButton10) // Configures GroupLayout positioning and spacing
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)) // Configures GroupLayout positioning and spacing
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1); // Instantiates Swing UI component
        jPanel1.setLayout(jPanel1Layout); // Assigns layout manager to container
        jPanel1Layout.setHorizontalGroup( // Configures GroupLayout positioning and spacing
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE) // Configures GroupLayout positioning and spacing
                                    .addComponent(jPanel13, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))) // Configures GroupLayout positioning and spacing
                            .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)) // Configures GroupLayout positioning and spacing
                    .addGroup(jPanel1Layout.createSequentialGroup() // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE) // Configures GroupLayout positioning and spacing
                        .addGap(18, 18, 18) // Configures GroupLayout positioning and spacing
                        .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))) // Configures GroupLayout positioning and spacing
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

    private void btnRenterNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterNameActionPerformed - [OOP: Encapsulation] Private helper method btnRenterNameActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterNameActionPerformed - Executes UI or application statement

    private void btnRenterName1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName1ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName1ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName1ActionPerformed - Executes UI or application statement

    private void btnRenterName2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName2ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName2ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName2ActionPerformed - Executes UI or application statement

    private void btnRenterName3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName3ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName3ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName3ActionPerformed - Executes UI or application statement

    private void btnRenterName4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName4ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName4ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName4ActionPerformed - Executes UI or application statement

    private void btnRenterName5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName5ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName5ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName5ActionPerformed - Executes UI or application statement

    private void btnRenterName6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName6ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName6ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName6ActionPerformed - Executes UI or application statement

    private void btnRenterName7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName7ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName7ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName7ActionPerformed - Executes UI or application statement

    private void btnRenterName8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName8ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName8ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName8ActionPerformed - Executes UI or application statement

    private void btnRenterName9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName9ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName9ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName9ActionPerformed - Executes UI or application statement

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed - [OOP: Encapsulation] Private helper method jComboBox3ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox3ActionPerformed - Executes UI or application statement

    private void btnRenterName10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenterName10ActionPerformed - [OOP: Encapsulation] Private helper method btnRenterName10ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRenterName10ActionPerformed - Executes UI or application statement

    private void AActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AActionPerformed - [OOP: Encapsulation] Private helper method AActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_AActionPerformed - Executes UI or application statement

    private void jComboBox7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox7ActionPerformed - [OOP: Encapsulation] Private helper method jComboBox7ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox7ActionPerformed - Executes UI or application statement

    private void ConditionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ConditionActionPerformed - [OOP: Encapsulation] Private helper method ConditionActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_ConditionActionPerformed - Executes UI or application statement

    private void Condition1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Condition1ActionPerformed - [OOP: Encapsulation] Private helper method Condition1ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_Condition1ActionPerformed - Executes UI or application statement

    private void Condition2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Condition2ActionPerformed - [OOP: Encapsulation] Private helper method Condition2ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_Condition2ActionPerformed - Executes UI or application statement

    private void Condition3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Condition3ActionPerformed - [OOP: Encapsulation] Private helper method Condition3ActionPerformed encapsulating internal UI/business logic
        // TODO add your handling code here:
    }//GEN-LAST:event_Condition3ActionPerformed - Executes UI or application statement

    private int calculateTotalCentavos() { // [OOP: Encapsulation] Private helper method calculateTotalCentavos encapsulating internal UI/business logic
        String selectedEquip = (String) jComboBox1.getSelectedItem(); // Assigns or updates variable/field value
        if (selectedEquip == null || !equipmentRatesCentavos.containsKey(selectedEquip)) { // Conditional branch checking state or validation rule
            return 0; // Returns result or exits current method
        }
        int dailyRate = equipmentRatesCentavos.get(selectedEquip); // Assigns or updates variable/field value
        LocalDateTime start = parseDateTime(jComboBox2, jComboBox3); // Assigns or updates variable/field value
        LocalDateTime end = parseDateTime(jComboBox4, jComboBox5); // Assigns or updates variable/field value
        long days = 1; // Assigns or updates variable/field value
        if (start != null && end != null && end.isAfter(start)) { // Conditional branch checking state or validation rule
            long between = ChronoUnit.DAYS.between(start.toLocalDate(), end.toLocalDate()); // Assigns or updates variable/field value
            days = Math.max(1, between); // Assigns or updates variable/field value
        }
        return (int) (dailyRate * days); // Returns result or exits current method
    }

    private void updateTotalAmount() { // [OOP: Encapsulation] Private helper method updateTotalAmount encapsulating internal UI/business logic
        int totalCentavos = calculateTotalCentavos(); // Assigns or updates variable/field value
        jLabel6.setText(String.format("Total Amount: PHP %,.2f", totalCentavos / 100.0)); // Sets display text on the UI component
    }

    private LocalDateTime parseDateTime(JComboBox<String> dateBox, JComboBox<String> timeBox) { // [OOP: Encapsulation] Private helper method parseDateTime encapsulating internal UI/business logic
        Object dObj = dateBox.getSelectedItem(); // Assigns or updates variable/field value
        Object tObj = timeBox.getSelectedItem(); // Assigns or updates variable/field value
        if (dObj == null || tObj == null) { // Conditional branch checking state or validation rule
            return null; // Returns result or exits current method
        }
        String dStr = dObj.toString().trim(); // Assigns or updates variable/field value
        String tStr = tObj.toString().trim(); // Assigns or updates variable/field value
        if (dStr.startsWith("--") || tStr.startsWith("--") || dStr.isEmpty() || tStr.isEmpty()) { // Conditional branch checking state or validation rule
            return null; // Returns result or exits current method
        }
        try { // Begins exception-handling block for service/database operations
            LocalDate date = LocalDate.parse(dStr, DATE_FMT); // Assigns or updates variable/field value
            LocalTime time = LocalTime.parse(tStr, TIME_FMT); // Assigns or updates variable/field value
            return LocalDateTime.of(date, time); // Returns result or exits current method
        } catch (Exception ex) { // Handles exception thrown within try block
            return null; // Returns result or exits current method
        }
    }

    private void handleSaveBooking() { // [OOP: Encapsulation] Private helper method handleSaveBooking encapsulating internal UI/business logic
        String renterName = txtRenterName.getText().trim(); // Assigns or updates variable/field value
        String contactNum = txtContactNum.getText().trim(); // Assigns or updates variable/field value
        String venue = txtEventVenue.getText().trim(); // Assigns or updates variable/field value
        String selectedEquip = (String) jComboBox1.getSelectedItem(); // Assigns or updates variable/field value

        if (renterName.isEmpty()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Renter name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            txtRenterName.requestFocus(); // Executes UI or application statement
            return; // Exits method early
        }
        if (selectedEquip == null || !equipmentRatesCentavos.containsKey(selectedEquip)) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Please select equipment to rent.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }

        LocalDateTime start = parseDateTime(jComboBox2, jComboBox3); // Assigns or updates variable/field value
        LocalDateTime expectedReturn = parseDateTime(jComboBox4, jComboBox5); // Assigns or updates variable/field value
        if (start == null || expectedReturn == null) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Please select both pick-up and return dates and times.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        if (!expectedReturn.isAfter(start)) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Return date/time must be after pick-up date/time.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }

        String equipName = selectedEquip.contains(" (") // Executes UI or application statement
                ? selectedEquip.substring(0, selectedEquip.indexOf(" (")) // Executes UI or application statement
                : selectedEquip; // Executes UI or application statement
        int totalCentavos = calculateTotalCentavos(); // Assigns or updates variable/field value

        String[] methods = {"CASH", "GCASH", "BANK_TRANSFER"}; // Assigns or updates variable/field value
        JComboBox<String> cmbMethod = new JComboBox<>(methods); // Instantiates object or helper structure
        JComboBox<String> cmbPaid = new JComboBox<>(new String[]{"Paid Now", "Pay Later (Pending)"}); // Instantiates object or helper structure
        JPanel payPanel = new JPanel(new GridLayout(0, 2, 8, 8)); // Instantiates object or helper structure
        payPanel.add(new JLabel("Total Amount:")); // Adds child component or item to container/collection
        payPanel.add(new JLabel(String.format("PHP %,.2f", totalCentavos / 100.0))); // Adds child component or item to container/collection
        payPanel.add(new JLabel("Payment Method:")); // Adds child component or item to container/collection
        payPanel.add(cmbMethod); // Adds child component or item to container/collection
        payPanel.add(new JLabel("Payment Status:")); // Adds child component or item to container/collection
        payPanel.add(cmbPaid); // Adds child component or item to container/collection

        int confirm = JOptionPane.showConfirmDialog( // Displays a modal dialog prompt or notification to the user
                this, payPanel, "Confirm Rental Booking", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE); // Executes UI or application statement
        if (confirm != JOptionPane.OK_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }

        String paymentMethod = (String) cmbMethod.getSelectedItem(); // Assigns or updates variable/field value
        boolean paidNow = cmbPaid.getSelectedIndex() == 0; // Assigns or updates variable/field value

        List<RentalItem> items = new ArrayList<>(); // Instantiates object or helper structure
        items.add(new RentalItem(0, 0, 0, equipName, 1, totalCentavos)); // Adds child component or item to container/collection

        try { // Begins exception-handling block for service/database operations
            int rentalId = rentalService.createRental( // Executes UI or application statement
                    renterName, contactNum, venue, start, expectedReturn, items, paymentMethod, paidNow); // Executes UI or application statement
            JOptionPane.showMessageDialog(this, // Displays a modal dialog prompt or notification to the user
                    String.format("Rental #%d saved!\nRenter: %s\nEquipment: %s\nTotal: PHP %,.2f (%s)", // Executes UI or application statement
                            rentalId, renterName, equipName, totalCentavos / 100.0, // Executes UI or application statement
                            paidNow ? "PAID" : "PENDING"), // Executes UI or application statement
                    "Booking Saved", // Executes UI or application statement
                    JOptionPane.INFORMATION_MESSAGE); // Executes UI or application statement
            clearBookingForm(); // Executes UI or application statement
            loadPendingCancellations(); // Executes UI or application statement
        } catch (IllegalArgumentException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
        } catch (SQLException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private void clearBookingForm() { // [OOP: Encapsulation] Private helper method clearBookingForm encapsulating internal UI/business logic
        txtRenterName.setText(""); // Sets display text on the UI component
        txtContactNum.setText(""); // Sets display text on the UI component
        txtRenterAddress.setText(""); // Sets display text on the UI component
        txtEventVenue.setText(""); // Sets display text on the UI component
        jTextField5.setText(""); // Sets display text on the UI component
        jComboBox1.setSelectedIndex(0); // Executes UI or application statement
        jComboBox2.setSelectedIndex(0); // Executes UI or application statement
        jComboBox3.setSelectedIndex(0); // Executes UI or application statement
        jComboBox4.setSelectedIndex(0); // Executes UI or application statement
        jComboBox5.setSelectedIndex(0); // Executes UI or application statement
        updateTotalAmount(); // Executes UI or application statement
    }

    private void handleRecordReturn() { // [OOP: Encapsulation] Private helper method handleRecordReturn encapsulating internal UI/business logic
        String idText = txtContactNum1.getText().trim(); // Assigns or updates variable/field value
        if (idText.isEmpty()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "Please enter a Rental ID.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            txtContactNum1.requestFocus(); // Executes UI or application statement
            return; // Exits method early
        }
        int rentalId; // Executes UI or application statement
        try { // Begins exception-handling block for service/database operations
            rentalId = Integer.parseInt(idText.replaceAll("[^0-9]", "")); // Assigns or updates variable/field value
        } catch (NumberFormatException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Rental ID must be a valid number.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }

        int lateFeeCentavos = parsePesosToCentavos(txtContactNum3.getText().trim(), "Late Fee"); // Assigns or updates variable/field value
        if (lateFeeCentavos < 0) return; // Conditional branch checking state or validation rule
        int repairFeeCentavos = parsePesosToCentavos(txtContactNum4.getText().trim(), "Repair Fee"); // Assigns or updates variable/field value
        if (repairFeeCentavos < 0) return; // Conditional branch checking state or validation rule

        try { // Begins exception-handling block for service/database operations
            Rental rental = rentalService.getRentalById(rentalId); // Assigns or updates variable/field value
            if (rental == null) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Rental #" + rentalId + " was not found.", "Not Found", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            if (rental.getStatus() == RentalStatus.RETURNED) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Rental #" + rentalId + " is already marked as RETURNED.", "Already Returned", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            if (rental.getStatus() == RentalStatus.CANCELLED) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, "Rental #" + rentalId + " was CANCELLED and cannot be returned.", "Cancelled", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return; // Exits method early
            }
            if (rental.getStatus() == RentalStatus.RESERVED) { // Conditional branch checking state or validation rule
                rentalService.startRental(rentalId); // Executes UI or application statement
            }
            rentalService.returnRental(rentalId); // Executes UI or application statement

            int totalExtraFees = lateFeeCentavos + repairFeeCentavos; // Assigns or updates variable/field value
            if (totalExtraFees > 0) { // Conditional branch checking state or validation rule
                paymentService.recordPayment(rentalId, totalExtraFees, "CASH", true); // Executes UI or application statement
            }

            String condition = (String) jComboBox8.getSelectedItem(); // Assigns or updates variable/field value
            String remarks = txtContactNum2.getText().trim(); // Assigns or updates variable/field value
            JOptionPane.showMessageDialog(this, // Displays a modal dialog prompt or notification to the user
                    String.format("Rental #%d marked as RETURNED.\nCondition: %s\nExtra Fees Recorded: PHP %,.2f%s", // Executes UI or application statement
                            rentalId, // Executes UI or application statement
                            (condition == null || condition.startsWith("--")) ? "Not specified" : condition, // Executes UI or application statement
                            totalExtraFees / 100.0, // Executes UI or application statement
                            remarks.isEmpty() ? "" : "\nRemarks: " + remarks), // Executes UI or application statement
                    "Return Recorded", // Executes UI or application statement
                    JOptionPane.INFORMATION_MESSAGE); // Executes UI or application statement

            txtContactNum1.setText(""); // Sets display text on the UI component
            txtContactNum2.setText(""); // Sets display text on the UI component
            txtContactNum3.setText(""); // Sets display text on the UI component
            txtContactNum4.setText(""); // Sets display text on the UI component
            jComboBox8.setSelectedIndex(0); // Executes UI or application statement
            loadPendingCancellations(); // Executes UI or application statement
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Error recording return: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
        }
    }

    private int parsePesosToCentavos(String text, String fieldName) { // [OOP: Encapsulation] Private helper method parsePesosToCentavos encapsulating internal UI/business logic
        if (text == null || text.isEmpty()) { // Conditional branch checking state or validation rule
            return 0; // Returns result or exits current method
        }
        try { // Begins exception-handling block for service/database operations
            double pesos = Double.parseDouble(text.replace(",", "").trim()); // Assigns or updates variable/field value
            if (pesos < 0) { // Conditional branch checking state or validation rule
                JOptionPane.showMessageDialog(this, fieldName + " cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
                return -1; // Returns result or exits current method
            }
            return (int) Math.round(pesos * 100.0); // Returns result or exits current method
        } catch (NumberFormatException ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, fieldName + " must be a valid number.", "Validation Error", JOptionPane.WARNING_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return -1; // Returns result or exits current method
        }
    }

    private void loadPendingCancellations() { // [OOP: Encapsulation] Private helper method loadPendingCancellations encapsulating internal UI/business logic
        displayedPendingRentals.clear(); // Executes UI or application statement
        try { // Begins exception-handling block for service/database operations
            List<Rental> reserved = rentalService.getRentalsByStatus(RentalStatus.RESERVED); // Assigns or updates variable/field value
            for (int i = 0; i < Math.min(2, reserved.size()); i++) { // Iterates over collection or index range
                displayedPendingRentals.add(reserved.get(i)); // Adds child component or item to container/collection
            }
        } catch (SQLException ex) { // Handles exception thrown within try block
            logger.warning("Could not load reserved rentals: " + ex.getMessage()); // Executes UI or application statement
        }

        if (displayedPendingRentals.size() >= 1) { // Conditional branch checking state or validation rule
            Rental r = displayedPendingRentals.get(0); // Assigns or updates variable/field value
            jPanel10.setVisible(true); // Updates window or component visibility
            lbOrderId4.setText("R-" + r.getRentalId()); // Sets display text on the UI component
            lbOrderId5.setText(r.getCustomerName()); // Sets display text on the UI component
            lbOrderId6.setText("RESERVED"); // Sets display text on the UI component
        } else { // Fallback branch when prior conditions are false
            jPanel10.setVisible(true); // Updates window or component visibility
            lbOrderId4.setText("-"); // Sets display text on the UI component
            lbOrderId5.setText("No pending rentals"); // Sets display text on the UI component
            lbOrderId6.setText("-"); // Sets display text on the UI component
        }

        if (displayedPendingRentals.size() >= 2) { // Conditional branch checking state or validation rule
            Rental r = displayedPendingRentals.get(1); // Assigns or updates variable/field value
            jPanel12.setVisible(true); // Updates window or component visibility
            lbOrderId7.setText("R-" + r.getRentalId()); // Sets display text on the UI component
            lbOrderId8.setText(r.getCustomerName()); // Sets display text on the UI component
            lbOrderId9.setText("RESERVED"); // Sets display text on the UI component
        } else { // Fallback branch when prior conditions are false
            jPanel12.setVisible(false); // Updates window or component visibility
        }
    }

    private void clearCancellationCards() { // [OOP: Encapsulation] Private helper method clearCancellationCards encapsulating internal UI/business logic
        displayedPendingRentals.clear(); // Executes UI or application statement
        lbOrderId4.setText("-"); // Sets display text on the UI component
        lbOrderId5.setText("Not connected"); // Sets display text on the UI component
        lbOrderId6.setText("-"); // Sets display text on the UI component
        jPanel12.setVisible(false); // Updates window or component visibility
    }

    private void handleCancellationAction(int slotIndex, boolean cancelRental) { // [OOP: Encapsulation] Private helper method handleCancellationAction encapsulating internal UI/business logic
        if (slotIndex >= displayedPendingRentals.size()) { // Conditional branch checking state or validation rule
            JOptionPane.showMessageDialog(this, "No reserved rental in this slot.", "Rental Service", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            return; // Exits method early
        }
        Rental rental = displayedPendingRentals.get(slotIndex); // Assigns or updates variable/field value
        String actionText = cancelRental // Executes UI or application statement
                ? "Cancel Rental #" + rental.getRentalId() + " (" + rental.getCustomerName() + ")?" // Executes UI or application statement
                : "Start Rental #" + rental.getRentalId() + " (" + rental.getCustomerName() + ") as ONGOING?"; // Executes UI or application statement
        int confirm = JOptionPane.showConfirmDialog(this, actionText, "Confirm Action", JOptionPane.YES_NO_OPTION); // Displays a modal dialog prompt or notification to the user
        if (confirm != JOptionPane.YES_OPTION) { // Conditional branch checking state or validation rule
            return; // Exits method early
        }
        try { // Begins exception-handling block for service/database operations
            if (cancelRental) { // Conditional branch checking state or validation rule
                rentalService.cancelRental(rental.getRentalId()); // Executes UI or application statement
                JOptionPane.showMessageDialog(this, "Rental #" + rental.getRentalId() + " cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            } else { // Fallback branch when prior conditions are false
                rentalService.startRental(rental.getRentalId()); // Executes UI or application statement
                JOptionPane.showMessageDialog(this, "Rental #" + rental.getRentalId() + " is now ONGOING.", "Started", JOptionPane.INFORMATION_MESSAGE); // Displays a modal dialog prompt or notification to the user
            }
            loadPendingCancellations(); // Executes UI or application statement
        } catch (Exception ex) { // Handles exception thrown within try block
            JOptionPane.showMessageDialog(this, "Action failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); // Displays a modal dialog prompt or notification to the user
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
        java.awt.EventQueue.invokeLater(() -> new RentalServicePanel().setVisible(true)); // [OOP: Composition] Opens target application frame
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton A; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton Condition; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton Condition1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton Condition2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton Condition3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnDashboard; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnMerchInventory; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRentalService; // [OOP: Encapsulation / Composition] Private service or session reference
    private javax.swing.JButton btnRenterName; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton btnRenterName9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JButton jButton9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JComboBox<String> jComboBox8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel jLabel6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel10; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel11; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel12; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel13; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel14; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JPanel jPanel9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField jTextField5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId5; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId6; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId7; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId8; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lbOrderId9; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel lblPromos; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel pnlPreOrder; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JLabel pnlPreOrder1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtContactNum; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtContactNum1; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtContactNum2; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtContactNum3; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtContactNum4; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtEventVenue; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtRenterAddress; // [OOP: Encapsulation] Private instance field hidden from external classes
    private javax.swing.JTextField txtRenterName; // [OOP: Encapsulation] Private instance field hidden from external classes
    // End of variables declaration//GEN-END:variables
}
