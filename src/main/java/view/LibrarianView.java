package view;

import controller.LibraryController;
import model.Librarian;
import util.InputValidator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LibrarianView extends JFrame {
    private JTable tableLibrarians;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtName, txtEmail;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnBack, btnAddLibrarian;
    private JPanel buttonPanel;
    private LibraryController libraryController;
    private JTabbedPane tabbedPane;
    private DashboardView parentDashboard;

    public LibrarianView() {
        this(null); // Default constructor calls overloaded constructor with null parent
    }
    
    public LibrarianView(DashboardView parent) {
        libraryController = new LibraryController();
        this.parentDashboard = parent;

        setTitle("Manage Librarians");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initializeComponents();
        loadLibrariansData();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Create top panel (without back button)
        JPanel topPanel = new JPanel(new FlowLayout());

        // Create tabbed pane
        tabbedPane = new JTabbedPane();

        // Create table tab with search bar
        JPanel tableTab = createTableTab();
        tabbedPane.addTab("Librarian List", tableTab);

        // Create form tab (without search bar)
        JPanel formTab = createFormTab();
        tabbedPane.addTab("Add Librarian", formTab);

        // Set initial tab to table view
        tabbedPane.setSelectedIndex(0);

        // Add top panel and tabbed pane to main frame
        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createTableTab() {
        JPanel tableTab = new JPanel(new BorderLayout());

        // Top panel for search
        JPanel searchPanel = new JPanel(new FlowLayout());
        JLabel lblSearch = new JLabel("Search:");
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Search");

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        // Center panel for table
        String[] columnNames = {"ID", "Username", "Name", "Email", "Created At"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        tableLibrarians = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableLibrarians);

        // Bottom panel with add and back buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnAddLibrarian = new JButton("Add Librarian");
        btnBack = new JButton("Back");
        bottomPanel.add(btnAddLibrarian);
        bottomPanel.add(btnBack);

        // Add search panel, table, and bottom panel to table tab
        tableTab.add(searchPanel, BorderLayout.NORTH);
        tableTab.add(scrollPane, BorderLayout.CENTER);
        tableTab.add(bottomPanel, BorderLayout.SOUTH);

        // Set up event handler for search button and back button
        btnSearch.addActionListener(new SearchActionListener());
        btnBack.addActionListener(e -> goBack());

        return tableTab;
    }

    private JPanel createFormTab() {
        JPanel formTab = new JPanel(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Librarian Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel lblUsername = new JLabel("Username:");
        txtUsername = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblUsername, gbc);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password:");
        txtPassword = new JPasswordField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblPassword, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);

        JLabel lblName = new JLabel("Name:");
        txtName = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblName, gbc);
        gbc.gridx = 1;
        formPanel.add(txtName, gbc);

        JLabel lblEmail = new JLabel("Email:");
        txtEmail = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblEmail, gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        // Button panel - initially with Add, Clear, and Back buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnBack = new JButton("Back");

        // Initially show only Add, Clear, and Back buttons (for adding new librarians)
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnBack);

        // Store buttons in a way that allows for dynamic addition/removal
        this.btnAdd = btnAdd;
        this.btnUpdate = btnUpdate;
        this.btnDelete = btnDelete;
        this.btnClear = btnClear;
        this.btnBack = btnBack;
        this.buttonPanel = buttonPanel;

        // Add components to form tab
        formTab.add(formPanel, BorderLayout.CENTER);
        formTab.add(buttonPanel, BorderLayout.SOUTH);

        // Set up event handler for back button
        btnBack.addActionListener(e -> goBack());

        return formTab;
    }

    private void setupEventHandlers() {
        btnAdd.addActionListener(new AddActionListener());
        btnUpdate.addActionListener(new UpdateActionListener());
        btnDelete.addActionListener(new DeleteActionListener());
        btnClear.addActionListener(e -> clearForm());
        btnAddLibrarian.addActionListener(e -> switchToAddTab());

        tableLibrarians.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedLibrarianToForm();
                // Switch to form tab when selecting a librarian to edit
                tabbedPane.setSelectedIndex(1);
                // Show Update and Delete buttons when editing
                showEditButtons();
            }
        });
    }

    private void switchToAddTab() {
        clearForm();
        tabbedPane.setSelectedIndex(1); // Switch to form tab
        // Show Add and Clear buttons when adding new librarian
        showAddButtons();
    }

    private void showAddButtons() {
        // Remove Update and Delete buttons if they exist
        if (buttonPanel.isAncestorOf(btnUpdate)) {
            buttonPanel.remove(btnUpdate);
        }
        if (buttonPanel.isAncestorOf(btnDelete)) {
            buttonPanel.remove(btnDelete);
        }

        // Ensure Add, Clear, and Back buttons are in the panel
        if (!buttonPanel.isAncestorOf(btnAdd)) {
            buttonPanel.add(btnAdd);
        }
        if (!buttonPanel.isAncestorOf(btnClear)) {
            buttonPanel.add(btnClear);
        }
        if (!buttonPanel.isAncestorOf(btnBack)) {
            buttonPanel.add(btnBack);
        }

        // Refresh the panel
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    private void showEditButtons() {
        // Remove Add button if it exists
        if (buttonPanel.isAncestorOf(btnAdd)) {
            buttonPanel.remove(btnAdd);
        }

        // Ensure Update, Delete, Clear, and Back buttons are in the panel
        if (!buttonPanel.isAncestorOf(btnUpdate)) {
            buttonPanel.add(btnUpdate);
        }
        if (!buttonPanel.isAncestorOf(btnDelete)) {
            buttonPanel.add(btnDelete);
        }
        if (!buttonPanel.isAncestorOf(btnClear)) {
            buttonPanel.add(btnClear);
        }
        if (!buttonPanel.isAncestorOf(btnBack)) {
            buttonPanel.add(btnBack);
        }

        // Refresh the panel
        buttonPanel.revalidate();
        buttonPanel.repaint();
    }

    private void loadLibrariansData() {
        tableModel.setRowCount(0); // Clear existing data
        List<Librarian> librarians = libraryController.getAllLibrarians();

        for (Librarian librarian : librarians) {
            Object[] row = {
                librarian.getId(),
                librarian.getUsername(),
                librarian.getName(),
                librarian.getEmail(),
                librarian.getCreatedAt() != null ? librarian.getCreatedAt().toString() : ""
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedLibrarianToForm() {
        int selectedRow = tableLibrarians.getSelectedRow();
        if (selectedRow >= 0) {
            // Get values from the selected row
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            txtUsername.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPassword.setText(""); // Don't show password
            txtName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());

            // Disable Username field for update operations
            txtUsername.setEditable(false);
        }
    }

    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtName.setText("");
        txtEmail.setText("");

        // Enable Username field for new entries
        txtUsername.setEditable(true);

        // Show Add and Clear buttons (default state)
        showAddButtons();
    }

    private boolean validateForm() {
        String username = txtUsername.getText().trim();
        char[] passwordChars = txtPassword.getPassword();
        String password = new String(passwordChars);
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();

        // Validate required fields are not empty
        if (username.isEmpty() || password.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate username format
        if (!username.matches("^[A-Za-z0-9_]{3,20}$")) {
            JOptionPane.showMessageDialog(this, "Username must be 3-20 alphanumeric characters or underscores!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate password strength
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate name format
        if (!InputValidator.isAlphanumericWithSpaces(name)) {
            JOptionPane.showMessageDialog(this, "Name should contain only letters, numbers, and spaces!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!InputValidator.isLengthValid(name, 2, 100)) {
            JOptionPane.showMessageDialog(this, "Name must be between 2 and 100 characters!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate email if provided
        if (!email.isEmpty()) {
            if (!InputValidator.isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address!",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (!InputValidator.isLengthValid(email, 5, 100)) {
                JOptionPane.showMessageDialog(this, "Email must be between 5 and 100 characters!",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        // Sanitize inputs
        txtName.setText(InputValidator.sanitizeInput(name));
        if (!email.isEmpty()) {
            txtEmail.setText(InputValidator.sanitizeInput(email));
        }

        return true;
    }

    private void goBack() {
        // Check which tab is currently selected
        int currentTabIndex = tabbedPane.getSelectedIndex();

        if (currentTabIndex == 1) { // If currently in the form tab (Add/Edit)
            // Switch to the table tab instead of going back to dashboard
            tabbedPane.setSelectedIndex(0);

            // Also clear the form to reset the input fields when returning to table view
            clearForm();
        } else { // If currently in the table tab (Librarian List)
            // Go back to dashboard
            SwingUtilities.invokeLater(() -> {
                if (parentDashboard != null && !parentDashboard.isVisible()) {
                    // Jika ada referensi ke parent dashboard dan tidak terlihat
                    parentDashboard.setVisible(true);
                    parentDashboard.toFront();
                } else {
                    // Jika tidak ada referensi atau referensi tidak valid, cari window
                    boolean dashboardFound = false;
                    for (java.awt.Window window : java.awt.Window.getWindows()) {
                        if (window instanceof DashboardView && !window.isVisible()) {
                            // Jika menemukan DashboardView yang tidak terlihat (di-hide)
                            window.setVisible(true); // Tampilkan kembali
                            window.toFront(); // Bawa ke depan
                            dashboardFound = true;
                            break;
                        }
                    }

                    // Jika tidak menemukan DashboardView yang di-hide, buat instance baru
                    if (!dashboardFound) {
                        DashboardView dashboard = new DashboardView("Librarian");
                        dashboard.setVisible(true);
                    }
                }

                this.dispose(); // Tutup LibrarianView
            });
        }
    }

    private class AddActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                if (!validateForm()) return;

                Librarian librarian = new Librarian();
                librarian.setUsername(txtUsername.getText().trim());
                // The password will be hashed in the DAO layer
                librarian.setPassword(new String(txtPassword.getPassword()));
                librarian.setName(txtName.getText().trim());
                librarian.setEmail(txtEmail.getText().trim());
                librarian.setCreatedAt(java.time.LocalDateTime.now()); // Set created at to current time

                if (libraryController.addLibrarian(librarian)) {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Librarian added successfully!");
                    loadLibrariansData();
                    clearForm();
                    // Switch back to table view after adding
                    tabbedPane.setSelectedIndex(0);
                } else {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Failed to add librarian!",
                                                "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace(); // Ini akan menampilkan error sebenarnya ke console
                JOptionPane.showMessageDialog(LibrarianView.this, "Error occurred while adding librarian: " + ex.getMessage(),
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                if (!validateForm()) return;

                int selectedRow = tableLibrarians.getSelectedRow();
                if (selectedRow < 0) {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Please select a librarian to update!",
                                                "Selection Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Librarian librarian = new Librarian();
                librarian.setId((int) tableModel.getValueAt(selectedRow, 0));
                librarian.setUsername(txtUsername.getText().trim());

                // If password is not empty, update it and mark as changed; otherwise get the old password and mark as unchanged
                String newPassword = new String(txtPassword.getPassword());
                if (!newPassword.isEmpty()) {
                    // The password will be hashed in the DAO layer
                    librarian.setPassword(newPassword);
                    // setPassword automatically sets passwordChanged to true
                } else {
                    // Get the old password to maintain it without changing
                    librarian.setPassword(getCurrentPassword(librarian.getId()));
                    librarian.setPasswordChanged(false); // Mark that password has not changed
                }

                librarian.setName(txtName.getText().trim());
                librarian.setEmail(txtEmail.getText().trim());

                if (libraryController.updateLibrarian(librarian)) {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Librarian updated successfully!");
                    loadLibrariansData();
                    clearForm();
                    // Switch back to table view after updating
                    tabbedPane.setSelectedIndex(0);
                } else {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Failed to update librarian!",
                                                "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace(); // Ini akan menampilkan error sebenarnya ke console
                JOptionPane.showMessageDialog(LibrarianView.this, "Error occurred while updating librarian: " + ex.getMessage(),
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Helper method to get current password (in a real app, this would be from the database)
    private String getCurrentPassword(int librarianId) {
        Librarian currentLibrarian = libraryController.getLibrarianById(librarianId);
        return currentLibrarian != null ? currentLibrarian.getPassword() : "";
    }

    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = tableLibrarians.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(LibrarianView.this, "Please select a librarian to delete!",
                                            "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int librarianId = (int) tableModel.getValueAt(selectedRow, 0);
            int choice = JOptionPane.showConfirmDialog(LibrarianView.this,
                "Are you sure you want to delete this librarian?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                if (libraryController.deleteLibrarian(librarianId)) {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Librarian deleted successfully!");
                    loadLibrariansData();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(LibrarianView.this, "Failed to delete librarian!",
                                                "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private class SearchActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String keyword = txtSearch.getText().trim();
            tableModel.setRowCount(0); // Clear existing data

            List<Librarian> librarians;
            if (keyword.isEmpty()) {
                librarians = libraryController.getAllLibrarians();
            } else {
                librarians = libraryController.searchLibrarians(keyword); // Assuming this method exists in library controller
            }

            for (Librarian librarian : librarians) {
                Object[] row = {
                    librarian.getId(),
                    librarian.getUsername(),
                    librarian.getName(),
                    librarian.getEmail(),
                    librarian.getCreatedAt() != null ? librarian.getCreatedAt().toString() : ""
                };
                tableModel.addRow(row);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LibrarianView librarianView = new LibrarianView();
            librarianView.setVisible(true);
        });
    }
}