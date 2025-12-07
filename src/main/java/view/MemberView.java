package view;

import controller.LibraryController;
import model.Member;
import util.InputValidator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class MemberView extends JFrame {
    private JTable tableMembers;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JTextField txtMemberCode, txtName, txtEmail, txtPhone, txtAddress;
    private JComboBox<String> cmbStatus;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnBack, btnAddMember;
    private JPanel buttonPanel;
    private LibraryController libraryController;
    private JTabbedPane tabbedPane;
    private DashboardView parentDashboard;
    
    public MemberView() {
        this(null); // Default constructor calls overloaded constructor with null parent
    }

    public MemberView(DashboardView parent) {
        libraryController = new LibraryController();
        this.parentDashboard = parent;

        setTitle("Manage Members");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initializeComponents();
        loadMembersData();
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
        tabbedPane.addTab("Member List", tableTab);

        // Create form tab (without search bar)
        JPanel formTab = createFormTab();
        tabbedPane.addTab("Add Member", formTab);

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
        String[] columnNames = {"ID", "Member Code", "Name", "Email", "Phone", "Address", "Registration Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        tableMembers = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableMembers);

        // Bottom panel with add and back buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnAddMember = new JButton("Add Member");
        btnBack = new JButton("Back");
        bottomPanel.add(btnAddMember);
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Member Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel lblMemberCode = new JLabel("Member Code:");
        txtMemberCode = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblMemberCode, gbc);
        gbc.gridx = 1;
        formPanel.add(txtMemberCode, gbc);

        JLabel lblName = new JLabel("Name:");
        txtName = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblName, gbc);
        gbc.gridx = 1;
        formPanel.add(txtName, gbc);

        JLabel lblEmail = new JLabel("Email:");
        txtEmail = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblEmail, gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        JLabel lblPhone = new JLabel("Phone:");
        txtPhone = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblPhone, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPhone, gbc);

        JLabel lblAddress = new JLabel("Address:");
        txtAddress = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lblAddress, gbc);
        gbc.gridx = 1;
        formPanel.add(txtAddress, gbc);

        JLabel lblStatus = new JLabel("Status:");
        cmbStatus = new JComboBox<>();
        cmbStatus.addItem("active");
        cmbStatus.addItem("inactive");
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(lblStatus, gbc);
        gbc.gridx = 1;
        formPanel.add(cmbStatus, gbc);

        // Button panel - initially with Add, Clear, and Back buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnBack = new JButton("Back");

        // Initially show only Add, Clear, and Back buttons (for adding new members)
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

        return formTab;
    }
    
    private void setupEventHandlers() {
        btnAdd.addActionListener(new AddActionListener());
        btnUpdate.addActionListener(new UpdateActionListener());
        btnDelete.addActionListener(new DeleteActionListener());
        btnClear.addActionListener(e -> clearForm());
        btnAddMember.addActionListener(e -> switchToAddTab());

        tableMembers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedMemberToForm();
                // Switch to form tab when selecting a member to edit
                tabbedPane.setSelectedIndex(1);
                // Show Update and Delete buttons when editing
                showEditButtons();
            }
        });
    }
    
    private void loadMembersData() {
        tableModel.setRowCount(0); // Clear existing data
        List<Member> members = libraryController.getAllMembers();
        
        for (Member member : members) {
            Object[] row = {
                member.getId(),
                member.getMemberCode(),
                member.getName(),
                member.getEmail(),
                member.getPhone(),
                member.getAddress(),
                member.getRegistrationDate() != null ? member.getRegistrationDate().toString() : "",
                member.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadSelectedMemberToForm() {
        int selectedRow = tableMembers.getSelectedRow();
        if (selectedRow >= 0) {
            // Get values from the selected row
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            txtMemberCode.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtPhone.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtAddress.setText(tableModel.getValueAt(selectedRow, 5).toString());
            cmbStatus.setSelectedItem(tableModel.getValueAt(selectedRow, 7).toString());
            
            // Disable Member Code field for update operations
            txtMemberCode.setEditable(false);
        }
    }
    
    private void clearForm() {
        txtMemberCode.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        cmbStatus.setSelectedIndex(0);

        // Enable Member Code field for new entries
        txtMemberCode.setEditable(true);

        // Show Add and Clear buttons (default state)
        showAddButtons();
    }

    private void switchToAddTab() {
        clearForm();
        tabbedPane.setSelectedIndex(1); // Switch to form tab
        // Show Add and Clear buttons when adding new member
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
    
    private boolean validateForm() {
        String memberCode = txtMemberCode.getText().trim();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String address = txtAddress.getText().trim();

        // Validate required fields are not empty
        if (memberCode.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate member code format (alphanumeric with possible prefixes)
        if (!memberCode.matches("^[A-Za-z0-9_-]{3,20}$")) {
            JOptionPane.showMessageDialog(this, "Member code must be 3-20 alphanumeric characters, underscores, or hyphens!",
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

        // Validate phone if provided
        if (!phone.isEmpty()) {
            // Check if phone contains only numbers and common separators
            if (!phone.matches("^[0-9+\\-\\s().]{7,20}$")) {
                JOptionPane.showMessageDialog(this, "Phone number format is invalid!",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        // Validate address if provided
        if (!address.isEmpty()) {
            if (!InputValidator.isLengthValid(address, 5, 500)) {
                JOptionPane.showMessageDialog(this, "Address must be between 5 and 500 characters!",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        // Sanitize inputs
        txtName.setText(InputValidator.sanitizeInput(name));
        if (!email.isEmpty()) {
            txtEmail.setText(InputValidator.sanitizeInput(email));
        }
        if (!phone.isEmpty()) {
            txtPhone.setText(InputValidator.sanitizeInput(phone));
        }
        if (!address.isEmpty()) {
            txtAddress.setText(InputValidator.sanitizeInput(address));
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
        } else { // If currently in the table tab (Member List)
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

                this.dispose(); // Tutup MemberView
            });
        }
    }
    
    private class AddActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!validateForm()) return;

            Member member = new Member();
            member.setMemberCode(txtMemberCode.getText().trim());
            member.setName(txtName.getText().trim());
            member.setEmail(txtEmail.getText().trim());
            member.setPhone(txtPhone.getText().trim());
            member.setAddress(txtAddress.getText().trim());
            member.setStatus(cmbStatus.getSelectedItem().toString());
            member.setRegistrationDate(LocalDate.now()); // Set registration date to current date

            if (libraryController.addMember(member)) {
                JOptionPane.showMessageDialog(MemberView.this, "Member added successfully!");
                loadMembersData();
                clearForm();
                // Switch back to table view after adding
                tabbedPane.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(MemberView.this, "Failed to add member!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!validateForm()) return;

            int selectedRow = tableMembers.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(MemberView.this, "Please select a member to update!",
                                            "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Member member = new Member();
            member.setId((int) tableModel.getValueAt(selectedRow, 0));
            member.setMemberCode(txtMemberCode.getText().trim());
            member.setName(txtName.getText().trim());
            member.setEmail(txtEmail.getText().trim());
            member.setPhone(txtPhone.getText().trim());
            member.setAddress(txtAddress.getText().trim());
            member.setStatus(cmbStatus.getSelectedItem().toString());

            if (libraryController.updateMember(member)) {
                JOptionPane.showMessageDialog(MemberView.this, "Member updated successfully!");
                loadMembersData();
                clearForm();
                // Switch back to table view after updating
                tabbedPane.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(MemberView.this, "Failed to update member!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = tableMembers.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(MemberView.this, "Please select a member to delete!", 
                                            "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int memberId = (int) tableModel.getValueAt(selectedRow, 0);
            int choice = JOptionPane.showConfirmDialog(MemberView.this, 
                "Are you sure you want to delete this member?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (choice == JOptionPane.YES_OPTION) {
                if (libraryController.deleteMember(memberId)) {
                    JOptionPane.showMessageDialog(MemberView.this, "Member deleted successfully!");
                    loadMembersData();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(MemberView.this, "Failed to delete member!", 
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
            
            List<Member> members;
            if (keyword.isEmpty()) {
                members = libraryController.getAllMembers();
            } else {
                members = libraryController.searchMembers(keyword);
            }
            
            for (Member member : members) {
                Object[] row = {
                    member.getId(),
                    member.getMemberCode(),
                    member.getName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getAddress(),
                    member.getRegistrationDate() != null ? member.getRegistrationDate().toString() : "",
                    member.getStatus()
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

            MemberView memberView = new MemberView();
            memberView.setVisible(true);
        });
    }
}