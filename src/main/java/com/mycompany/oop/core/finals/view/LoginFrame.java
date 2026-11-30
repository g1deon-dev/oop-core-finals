package com.mycompany.oop.core.finals.view;

import com.mycompany.oop.core.finals.dao.UserDAO;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.service.AuthService;
import com.mycompany.oop.core.finals.util.PasswordUtil;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.URL;

/**
 * Login screen for CORE (supports CHAIRPERSON, BUSINESS_MANAGER, and COMMITTEE_STAFF).
 *
 * <p>OOP Pillars &amp; Concepts Used:
 * <ul>
 *   <li><b>Inheritance:</b> Extends {@code javax.swing.JFrame} to inherit top-level Swing window behavior.</li>
 *   <li><b>Encapsulation:</b> Keeps UI controls and helper methods {@code private} to protect internal state.</li>
 *   <li><b>Abstraction:</b> Delegates authentication, hashing, and persistence to {@code AuthService}, {@code PasswordUtil}, and {@code UserDAO}.</li>
 *   <li><b>Composition / Aggregation:</b> Uses {@code UserSession}, {@code AuthService}, {@code UserDAO}, and {@code DashboardPanel} to fulfill login workflows.</li>
 *   <li><b>Polymorphism:</b> Uses lambda expressions as {@code ActionListener} and {@code Runnable} implementations.</li>
 * </ul>
 */
public class LoginFrame extends JFrame { // [OOP: Inheritance] Extends Swing JFrame to create a top-level login window

    private final JTextField txtUsername = new JTextField(20); // [OOP: Encapsulation] Private input field for the username
    private final JPasswordField txtPassword = new JPasswordField(20); // [OOP: Encapsulation] Private masked input field for the password
    private final JCheckBox chkShowPassword = new JCheckBox("Show password"); // [OOP: Encapsulation] Private checkbox to toggle password visibility
    private final JLabel lblError = new JLabel(" "); // [OOP: Encapsulation] Private label for displaying validation or login errors
    private final JButton btnLogin = new JButton("Log In"); // [OOP: Encapsulation] Private button to trigger authentication

    public LoginFrame() { // Constructor that configures the login frame and initializes UI and starter accounts
        setTitle("CORE — Sign In"); // Set the window title bar text
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Terminate the application when the login window closes
        setResizable(false); // Prevent resizing to keep the login form layout fixed
        buildUI(); // Construct and arrange all Swing components
        pack(); // Size the frame to fit its preferred component dimensions
        setLocationRelativeTo(null); // Center the login window on the screen
        ensureDefaultAccounts(); // Asynchronously seed default admin accounts if missing
    }

    private void buildUI() { // [OOP: Encapsulation] Private helper that builds the login screen layout and event listeners
        JPanel root = new JPanel(new BorderLayout()); // Create the root container using BorderLayout
        root.setBackground(new Color(245, 245, 245)); // Set light neutral background color for the root panel

        // Top navy banner matching MerchInventoryPanel
        JPanel header = new JPanel(new BorderLayout(12, 4)); // Create the top banner panel with horizontal and vertical gaps
        header.setBackground(new Color(9, 30, 57)); // Apply the CORE navy theme color to the header
        header.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28)); // Add inner padding around the header content

        URL logoUrl = getClass().getResource("/com/mycompany/oop/core/finals/view/logo.png"); // Locate the bundled logo image resource
        if (logoUrl != null) { // Check whether the logo resource exists on the classpath
            JLabel lblLogo = new JLabel(new ImageIcon(logoUrl)); // Wrap the loaded logo image in a JLabel
            header.add(lblLogo, BorderLayout.WEST); // Place the logo on the left side of the header
        }

        JPanel titleBox = new JPanel(new GridBagLayout()); // Create a transparent container for the title and subtitle
        titleBox.setOpaque(false); // Allow the navy header background to show through
        GridBagConstraints tc = new GridBagConstraints(); // Create layout constraints for title positioning
        tc.gridx = 0; // Align title components in column 0
        tc.gridy = 0; // Place the main title in row 0
        tc.anchor = GridBagConstraints.WEST; // Left-align title text within the grid cell

        JLabel lblTitle = new JLabel("CORE"); // Create the main application title label
        lblTitle.setFont(new Font("Agency FB", Font.BOLD, 38)); // Style the title with bold Agency FB font
        lblTitle.setForeground(new Color(245, 245, 245)); // Set off-white foreground color for contrast
        titleBox.add(lblTitle, tc); // Add the title label to the title box

        tc.gridy = 1; // Move to row 1 for the subtitle
        JLabel lblSubtitle = new JLabel("Organization Inventory & Management"); // Create the subtitle label
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Style the subtitle with Segoe UI regular font
        lblSubtitle.setForeground(new Color(192, 210, 224)); // Apply light ice-blue color to the subtitle
        titleBox.add(lblSubtitle, tc); // Add the subtitle label to the title box

        header.add(titleBox, BorderLayout.CENTER); // Add the title container to the center of the header
        root.add(header, BorderLayout.NORTH); // Dock the header banner at the top of the root panel

        // Form body
        JPanel form = new JPanel(new GridBagLayout()); // Create the form container using GridBagLayout
        form.setBackground(new Color(245, 245, 245)); // Match the light neutral root background
        form.setBorder(BorderFactory.createEmptyBorder(24, 36, 28, 36)); // Add comfortable outer padding around the form

        GridBagConstraints gbc = new GridBagConstraints(); // Create layout constraints for form fields
        gbc.insets = new Insets(6, 0, 6, 0); // Set default vertical spacing between form rows
        gbc.fill = GridBagConstraints.HORIZONTAL; // Stretch inputs horizontally to fill column width
        gbc.gridx = 0; // Place all form elements in a single vertical column

        JLabel lblUser = new JLabel("Username"); // Create the username field label
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Style the label with bold Segoe UI
        lblUser.setForeground(new Color(30, 30, 30)); // Set dark charcoal text color
        gbc.gridy = 0; // Position the username label at row 0
        form.add(lblUser, gbc); // Add the username label to the form

        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Set font for username input text
        txtUsername.setPreferredSize(new Dimension(280, 36)); // Set fixed width and height for the username field
        gbc.gridy = 1; // Position the username field at row 1
        form.add(txtUsername, gbc); // Add the username field to the form

        JLabel lblPass = new JLabel("Password"); // Create the password field label
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Style the password label with bold Segoe UI
        lblPass.setForeground(new Color(30, 30, 30)); // Set dark charcoal text color
        gbc.gridy = 2; // Position the password label at row 2
        gbc.insets = new Insets(12, 0, 6, 0); // Add extra top spacing above the password section
        form.add(lblPass, gbc); // Add the password label to the form

        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Set font for password input text
        txtPassword.setPreferredSize(new Dimension(280, 36)); // Set fixed width and height for the password field
        gbc.gridy = 3; // Position the password field at row 3
        gbc.insets = new Insets(0, 0, 4, 0); // Tighten spacing below the password field
        form.add(txtPassword, gbc); // Add the password field to the form

        char defaultEcho = txtPassword.getEchoChar(); // Save the default masking character for toggling
        chkShowPassword.setOpaque(false); // Make checkbox background transparent
        chkShowPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Style checkbox text
        chkShowPassword.addActionListener(e -> // [OOP: Polymorphism] Lambda implementing ActionListener to toggle password masking
            txtPassword.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : defaultEcho) // Unmask when checked or restore echo character
        );
        gbc.gridy = 4; // Position the show-password checkbox at row 4
        gbc.insets = new Insets(0, 0, 8, 0); // Add bottom spacing below the checkbox
        form.add(chkShowPassword, gbc); // Add the checkbox to the form

        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Style the error message label
        lblError.setForeground(new Color(200, 35, 35)); // Set red text color for error visibility
        lblError.setHorizontalAlignment(SwingConstants.CENTER); // Center-align error text
        gbc.gridy = 5; // Position the error label at row 5
        gbc.insets = new Insets(2, 0, 8, 0); // Add vertical padding around the error label
        form.add(lblError, gbc); // Add the error label to the form

        btnLogin.setBackground(new Color(11, 52, 90)); // Set deep blue background for the login button
        btnLogin.setForeground(Color.WHITE); // Set white text color on the login button
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Use bold Segoe UI font for button text
        btnLogin.setPreferredSize(new Dimension(280, 40)); // Size the login button to match input width
        btnLogin.setFocusPainted(false); // Disable default Swing focus border painting
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Show hand cursor on hover
        gbc.gridy = 6; // Position the login button at row 6
        gbc.insets = new Insets(4, 0, 0, 0); // Add slight top spacing above the button
        form.add(btnLogin, gbc); // Add the login button to the form

        btnLogin.addActionListener(e -> attemptLogin()); // [OOP: Polymorphism] Trigger login attempt when button is clicked
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow()); // Move focus to password field when pressing Enter in username
        txtPassword.addActionListener(e -> attemptLogin()); // Submit login when pressing Enter in password field

        root.add(form, BorderLayout.CENTER); // Place the form panel in the center of the root container
        setContentPane(root); // Set the root panel as the JFrame content pane
    }

    private void attemptLogin() { // [OOP: Encapsulation] Private method handling user authentication and navigation
        lblError.setText(" "); // Clear any previous error message
        String username = txtUsername.getText(); // Read the entered username
        String password = new String(txtPassword.getPassword()); // Convert the password char array to a String

        UserSession session = new UserSession(); // [OOP: Composition] Create a new UserSession to hold authenticated state
        AuthService authService = new AuthService(session); // [OOP: Abstraction] Instantiate AuthService to hide credential verification details

        try { // Attempt authentication and handle validation or database errors
            User user = authService.login(username, password); // Authenticate credentials and populate the session
            DashboardPanel mainFrame = new DashboardPanel(session); // Create the main dashboard window with the active session
            mainFrame.setVisible(true); // Show the dashboard window
            this.dispose(); // Close and release the login frame
        } catch (IllegalArgumentException ex) { // Catch invalid credential or input validation errors
            setErrorText(ex.getMessage()); // Display the validation error message to the user
        } catch (Exception ex) { // Catch unexpected errors such as database connectivity issues
            setErrorText("Login error: " + ex.getMessage()); // Display a formatted error message
        }
    }

    private void setErrorText(String message) { // [OOP: Encapsulation] Private helper that safely formats and wraps error text
        if (message == null || message.isBlank()) { // Clear label if message is null or blank
            lblError.setText(" "); // Reset label text to a blank space
            return; // Exit early
        }
        String escaped = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); // Escape HTML special characters to prevent injection
        lblError.setText("<html><div style='width:260px;text-align:center;'>" + escaped + "</div></html>"); // Wrap error text in centered HTML for automatic line wrapping
        pack(); // Resize the frame to accommodate wrapped multi-line error messages
    }

    /**
     * Ensures 4 admin starter accounts exist and disables any legacy non-admin staff account.
     */
    private void ensureDefaultAccounts() { // [OOP: Encapsulation] Private background task to seed starter accounts
        new Thread(() -> { // [OOP: Polymorphism] Lambda implementing Runnable for off-EDT database seeding
            try { // Attempt to seed accounts without blocking UI startup
                UserDAO userDAO = new UserDAO(); // [OOP: Abstraction] Instantiate UserDAO to interact with the users table
                seedIfMissing(userDAO, "admin", "Chairperson Admin", "admin1234", UserRole.CHAIRPERSON); // Seed primary chairperson account if absent
                seedIfMissing(userDAO, "manager", "Business Manager", "manager1234", UserRole.BUSINESS_MANAGER); // Seed primary business manager account if absent
                seedIfMissing(userDAO, "admin2", "Admin 2", "admin1234", UserRole.CHAIRPERSON); // Seed secondary chairperson account if absent
                seedIfMissing(userDAO, "admin3", "Admin 3", "admin1234", UserRole.BUSINESS_MANAGER); // Seed secondary business manager account if absent
                User legacyStaff = userDAO.findByUsername("staff"); // Look up legacy non-admin staff account
                if (legacyStaff != null && legacyStaff.isActive()) { // Check if legacy staff account exists and is active
                    userDAO.setUserActive(legacyStaff.getUserId(), false); // Deactivate legacy staff account
                }
            } catch (Exception ignored) { // Ignore startup seeding errors when offline or DB is unreachable
                // If offline or DB unreachable, login will display the connection error.
            }
        }).start(); // Start the background seeding thread
    }

    private void seedIfMissing(UserDAO userDAO, String username, String fullName, // [OOP: Encapsulation] Private helper to insert a default user if missing
                               String rawPassword, UserRole role) throws Exception { // Declares parameters and propagates persistence/hashing exceptions
        if (userDAO.findByUsername(username) == null) { // Only create the account if the username does not already exist
            String salt = PasswordUtil.generateSalt(); // Generate a random cryptographic salt
            String hash = PasswordUtil.hashPassword(rawPassword, salt); // Hash the raw password with the generated salt
            userDAO.createUser(username, fullName, hash, salt, role); // Persist the new user record via UserDAO
        }
    }

    public static void main(String[] args) { // Application entry point launching the login screen
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true)); // [OOP: Polymorphism] Schedule LoginFrame creation on the Swing Event Dispatch Thread
    }
}
