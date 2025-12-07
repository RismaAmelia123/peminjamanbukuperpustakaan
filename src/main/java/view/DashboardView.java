package view;

import controller.LibraryController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DashboardView extends JFrame {
    private JButton btnBooks;
    private JButton btnMembers;
    private JButton btnLibrarians;
    private JButton btnBorrow;
    private JButton btnReturn;
    private JButton btnReports;
    private JButton btnLogout;
    private JLabel lblWelcome;
    private int currentLibrarianId;
    private LibraryController libraryController;
    
    public DashboardView(String librarianName) {
        libraryController = new LibraryController();
        setTitle("Library Management System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null); // Center the window

        // Initialize components
        initializeComponents();

        // Set welcome message
        lblWelcome.setText("Welcome, " + librarianName + "!");

        // Add action listeners
        setupEventHandlers();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Top panel with welcome message and header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel lblTitle = new JLabel("LIBRARY MANAGEMENT SYSTEM");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setForeground(new Color(0, 102, 153)); // Custom blue color
        topPanel.add(lblTitle, BorderLayout.NORTH);

        // Welcome message
        lblWelcome = new JLabel("Welcome!");
        lblWelcome.setFont(new Font("Arial", Font.PLAIN, 16));
        lblWelcome.setHorizontalAlignment(JLabel.CENTER);
        topPanel.add(lblWelcome, BorderLayout.CENTER);

        // Center panel with buttons in grid
        JPanel centerPanel = new JPanel(new GridLayout(3, 2, 30, 30)); // Increased spacing
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80)); // More padding

        // Create buttons with custom styling
        btnBooks = createStyledButton("Manage Books", new Color(0, 123, 255));
        btnMembers = createStyledButton("Manage Members", new Color(40, 167, 69));
        btnLibrarians = createStyledButton("Manage Librarians", new Color(108, 117, 125));
        btnBorrow = createStyledButton("Borrow Books", new Color(255, 193, 7));
        btnReturn = createStyledButton("Return Books", new Color(220, 53, 69));
        btnReports = createStyledButton("Reports", new Color(108, 117, 255));
        btnLogout = createStyledButton("Logout", new Color(111, 66, 193));

        centerPanel.add(btnBooks);
        centerPanel.add(btnMembers);
        centerPanel.add(btnLibrarians);
        centerPanel.add(btnBorrow);
        centerPanel.add(btnReturn);
        centerPanel.add(btnReports);
        centerPanel.add(btnLogout);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    // Helper method to create styled buttons
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(250, 70));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        return button;
    }
    
    private void setupEventHandlers() {
        btnBooks.addActionListener(e -> openBooksView());
        btnMembers.addActionListener(e -> openMembersView());
        btnLibrarians.addActionListener(e -> openLibrariansView());
        btnBorrow.addActionListener(e -> openBorrowView());
        btnReturn.addActionListener(e -> openReturnView());
        btnReports.addActionListener(e -> openReportsView());
        btnLogout.addActionListener(e -> logout());
    }
    
    // Method to open Books view
    private void openBooksView() {
        SwingUtilities.invokeLater(() -> {
            try {
                BookView bookView = new BookView(this); // Kirim referensi ke DashboardView ini
                bookView.setVisible(true);
                this.setVisible(false); // Hide current window
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Books view: " + ex.getMessage());
            }
        });
    }
    
    // Method to open Members view
    private void openMembersView() {
        SwingUtilities.invokeLater(() -> {
            try {
                MemberView memberView = new MemberView(this); // Kirim referensi ke DashboardView ini
                memberView.setVisible(true);
                this.setVisible(false); // Hide current window
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Members view: " + ex.getMessage());
            }
        });
    }
    
    // Method to open Librarians view
    private void openLibrariansView() {
        SwingUtilities.invokeLater(() -> {
            try {
                LibrarianView librarianView = new LibrarianView(this); // Kirim referensi ke DashboardView ini
                librarianView.setVisible(true);
                this.setVisible(false); // Hide current window
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Librarians view: " + ex.getMessage());
            }
        });
    }
    
    // Method to open Borrow view
    private void openBorrowView() {
        SwingUtilities.invokeLater(() -> {
            try {
                BorrowView borrowView = new BorrowView();
                borrowView.setVisible(true);
                this.setVisible(false); // Hide current window
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Borrow view: " + ex.getMessage());
            }
        });
    }
    
    // Method to open Return view
    private void openReturnView() {
        SwingUtilities.invokeLater(() -> {
            try {
                ReturnView returnView = new ReturnView();
                returnView.setVisible(true);
                this.setVisible(false); // Hide current window
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Return view: " + ex.getMessage());
            }
        });
    }
    
    // Method to open Reports view
    private void openReportsView() {
        SwingUtilities.invokeLater(() -> {
            try {
                ReportView reportView = new ReportView(this); // Kirim referensi ke DashboardView ini
                reportView.setVisible(true);
                this.setVisible(false); // Hide current window
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Reports view: " + ex.getMessage());
            }
        });
    }

    // Method to handle logout
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            SwingUtilities.invokeLater(() -> {
                LoginView loginView = new LoginView();
                loginView.setVisible(true);
                this.dispose(); // Close current window
            });
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }

            DashboardView dashboard = new DashboardView("Admin");
            dashboard.setVisible(true);
        });
    }
}