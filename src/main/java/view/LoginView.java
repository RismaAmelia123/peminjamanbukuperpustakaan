package view;

import controller.LibraryController;
import model.Librarian;
import util.InputValidator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginView extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnReset;
    private LibraryController libraryController;

    public LoginView() {
        libraryController = new LibraryController();

        setTitle("Library Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null); // Center the window
        setResizable(false);

        // Initialize components
        initializeComponents();

        // Add action listeners
        setupEventHandlers();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Header panel with title
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 102, 153)); // Blue header background
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20)); // Add padding

        JLabel lblTitle = new JLabel("LIBRARY MANAGEMENT SYSTEM");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setForeground(Color.WHITE); // White text
        headerPanel.add(lblTitle, BorderLayout.CENTER);

        // Center panel with form
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80)); // More padding
        mainPanel.setBackground(new Color(245, 245, 245)); // Light gray background

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false); // Make form panel transparent
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Arial", Font.BOLD, 14));
        lblUsername.setForeground(new Color(51, 51, 51)); // Dark gray text
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        formPanel.add(lblUsername, gbc);

        txtUsername = new JTextField(15);
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUsername.setPreferredSize(new Dimension(250, 30)); // Set preferred size
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            txtUsername.getBorder(),
            BorderFactory.createEmptyBorder(5, 5, 5, 5) // Inner padding
        ));
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weighty = 0.0; // Don't expand vertically
        formPanel.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 14));
        lblPassword.setForeground(new Color(51, 51, 51)); // Dark gray text
        gbc.gridx = 0; gbc.gridy = 1; gbc.weighty = 0.0;
        formPanel.add(lblPassword, gbc);

        txtPassword = new JPasswordField(15);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(250, 30)); // Set preferred size
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            txtPassword.getBorder(),
            BorderFactory.createEmptyBorder(5, 5, 5, 5) // Inner padding
        ));
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(txtPassword, gbc);

        // Button panel with styled buttons
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false); // Make button panel transparent
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.insets = new Insets(10, 5, 5, 5); // Add padding around buttons

        // Add login button
        gbcBtn.gridx = 0; gbcBtn.gridy = 0;
        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(120, 35)); // Larger button
        btnLogin.setBackground(new Color(0, 123, 255)); // Blue color
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(BorderFactory.createRaisedBevelBorder()); // Add button styling
        buttonPanel.add(btnLogin, gbcBtn);

        // Add reset button below login button
        gbcBtn.gridx = 0; gbcBtn.gridy = 1;
        btnReset = new JButton("Reset");
        btnReset.setFont(new Font("Arial", Font.BOLD, 14));
        btnReset.setPreferredSize(new Dimension(120, 35)); // Larger button
        btnReset.setBackground(new Color(108, 117, 125)); // Gray color
        btnReset.setForeground(Color.WHITE);
        btnReset.setFocusPainted(false);
        btnReset.setBorder(BorderFactory.createRaisedBevelBorder()); // Add button styling
        buttonPanel.add(btnReset, gbcBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        btnLogin.addActionListener(new LoginActionListener());
        btnReset.addActionListener(e -> resetForm());

        // Allow Enter key to trigger login
        txtPassword.addActionListener(new LoginActionListener());
    }

    private class LoginActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            performLogin();
        }
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Basic validation
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password!",
                                        "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate username format
        if (!username.matches("^[A-Za-z0-9_]{3,20}$")) {
            JOptionPane.showMessageDialog(this, "Invalid username format!",
                                        "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Sanitize username (though not strictly necessary for login)
        username = InputValidator.sanitizeInput(username);

        // Perform authentication with sanitized username
        Librarian authenticatedLibrarian = libraryController.authenticateLibrarian(username, password);
        if (authenticatedLibrarian != null) {
            // Open dashboard with the logged-in user's name
            SwingUtilities.invokeLater(() -> {
                DashboardView dashboard = new DashboardView(authenticatedLibrarian.getName());
                dashboard.setVisible(true);
                this.dispose(); // Close login window
            });
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password!",
                                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtUsername.requestFocus();
        }
    }

    private void resetForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtUsername.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LoginView login = new LoginView();
            login.setVisible(true);
        });
    }
}