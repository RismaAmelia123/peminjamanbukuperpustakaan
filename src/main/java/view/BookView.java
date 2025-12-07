package view;

import controller.LibraryController;
import model.Book;
import util.InputValidator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class BookView extends JFrame {
    private JTable tableBooks;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JTextField txtIsbn, txtTitle, txtAuthor, txtPublisher, txtPublicationYear, txtCategory, txtTotalCopies;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnBack, btnAddBook;
    private JPanel buttonPanel;
    private LibraryController libraryController;
    private JTabbedPane tabbedPane;
    private DashboardView parentDashboard;

    public BookView() {
        this(null); // Default constructor calls overloaded constructor with null parent
    }

    public BookView(DashboardView parent) {
        libraryController = new LibraryController();
        this.parentDashboard = parent;

        setTitle("Manage Books");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initializeComponents();
        loadBooksData();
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
        tabbedPane.addTab("Book List", tableTab);

        // Create form tab (without search bar)
        JPanel formTab = createFormTab();
        tabbedPane.addTab("Add Book", formTab);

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
        String[] columnNames = {"ID", "ISBN", "Title", "Author", "Publisher", "Year", "Category", "Total Copies", "Available Copies"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        tableBooks = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableBooks);

        // Bottom panel with add and back buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        btnAddBook = new JButton("Add Book");
        btnBack = new JButton("Back");
        bottomPanel.add(btnAddBook);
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
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel lblIsbn = new JLabel("ISBN:");
        txtIsbn = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblIsbn, gbc);
        gbc.gridx = 1;
        formPanel.add(txtIsbn, gbc);

        JLabel lblTitle = new JLabel("Title:");
        txtTitle = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblTitle, gbc);
        gbc.gridx = 1;
        formPanel.add(txtTitle, gbc);

        JLabel lblAuthor = new JLabel("Author:");
        txtAuthor = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblAuthor, gbc);
        gbc.gridx = 1;
        formPanel.add(txtAuthor, gbc);

        JLabel lblPublisher = new JLabel("Publisher:");
        txtPublisher = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblPublisher, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPublisher, gbc);

        JLabel lblPublicationYear = new JLabel("Year:");
        txtPublicationYear = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lblPublicationYear, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPublicationYear, gbc);

        JLabel lblCategory = new JLabel("Category:");
        txtCategory = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(lblCategory, gbc);
        gbc.gridx = 1;
        formPanel.add(txtCategory, gbc);

        JLabel lblTotalCopies = new JLabel("Total Copies:");
        txtTotalCopies = new JTextField(15);
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(lblTotalCopies, gbc);
        gbc.gridx = 1;
        formPanel.add(txtTotalCopies, gbc);

        // Button panel - initially with Add, Clear, and Back buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        btnBack = new JButton("Back");

        // Initially show only Add, Clear, and Back buttons (for adding new books)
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
        btnAddBook.addActionListener(e -> switchToAddTab());

        tableBooks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBookToForm();
                // Switch to form tab when selecting a book to edit
                tabbedPane.setSelectedIndex(1);
                // Show Update and Delete buttons when editing
                showEditButtons();
            }
        });
    }

    private void switchToAddTab() {
        clearForm();
        tabbedPane.setSelectedIndex(1); // Switch to form tab
        // Show Add and Clear buttons when adding new book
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

    private void loadBooksData() {
        tableModel.setRowCount(0); // Clear existing data
        List<Book> books = libraryController.getAllBooks();

        for (Book book : books) {
            Object[] row = {
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getPublicationYear(),
                book.getCategory(),
                book.getTotalCopies(),
                book.getAvailableCopies()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedBookToForm() {
        int selectedRow = tableBooks.getSelectedRow();
        if (selectedRow >= 0) {
            // Get values from the selected row
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            txtIsbn.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtTitle.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtAuthor.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtPublisher.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtPublicationYear.setText(tableModel.getValueAt(selectedRow, 5).toString());
            txtCategory.setText(tableModel.getValueAt(selectedRow, 6).toString());
            txtTotalCopies.setText(tableModel.getValueAt(selectedRow, 7).toString());

            // Disable ISBN field for update operations
            txtIsbn.setEditable(false);
        }
    }

    private void clearForm() {
        txtIsbn.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtPublisher.setText("");
        txtPublicationYear.setText("");
        txtCategory.setText("");
        txtTotalCopies.setText("");

        // Enable ISBN field for new entries
        txtIsbn.setEditable(true);

        // Show Add and Clear buttons (default state)
        showAddButtons();
    }

    private boolean validateForm() {
        String isbn = txtIsbn.getText().trim();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String publisher = txtPublisher.getText().trim();
        String yearStr = txtPublicationYear.getText().trim();
        String category = txtCategory.getText().trim();
        String totalCopiesStr = txtTotalCopies.getText().trim();

        // Validate required fields are not empty
        if (isbn.isEmpty() || title.isEmpty() || author.isEmpty() || totalCopiesStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate ISBN format
        if (!InputValidator.isValidISBN(isbn)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid ISBN (10 or 13 digits)!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate field lengths
        if (!InputValidator.isLengthValid(title, 1, 255)) {
            JOptionPane.showMessageDialog(this, "Book title must be between 1 and 255 characters!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!InputValidator.isLengthValid(author, 1, 255)) {
            JOptionPane.showMessageDialog(this, "Author name must be between 1 and 255 characters!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!InputValidator.isLengthValid(publisher, 0, 255)) {
            JOptionPane.showMessageDialog(this, "Publisher name must be between 0 and 255 characters!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!InputValidator.isLengthValid(category, 0, 100)) {
            JOptionPane.showMessageDialog(this, "Category must be between 0 and 100 characters!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate numeric fields
        int year, totalCopies;
        try {
            if (!yearStr.isEmpty()) {
                year = Integer.parseInt(yearStr);
                if (year < 1000 || year > 2025) {
                    JOptionPane.showMessageDialog(this, "Publication year must be between 1000 and current year!",
                                                "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } else {
                year = 2025; // Default to current year if not provided
                txtPublicationYear.setText("2025");
            }

            totalCopies = Integer.parseInt(totalCopiesStr);
            if (totalCopies <= 0) {
                JOptionPane.showMessageDialog(this, "Total copies must be a positive number!",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (totalCopies > 9999) {
                JOptionPane.showMessageDialog(this, "Total copies cannot exceed 9999!",
                                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Year and Total Copies!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Sanitize inputs
        txtTitle.setText(InputValidator.sanitizeInput(title));
        txtAuthor.setText(InputValidator.sanitizeInput(author));
        if (!publisher.isEmpty()) {
            txtPublisher.setText(InputValidator.sanitizeInput(publisher));
        }
        if (!category.isEmpty()) {
            txtCategory.setText(InputValidator.sanitizeInput(category));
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
        } else { // If currently in the table tab (Book List)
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

                this.dispose(); // Tutup BookView
            });
        }
    }

    private class AddActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!validateForm()) return;

            Book book = new Book();
            book.setIsbn(txtIsbn.getText().trim());
            book.setTitle(txtTitle.getText().trim());
            book.setAuthor(txtAuthor.getText().trim());
            book.setPublisher(txtPublisher.getText().trim());

            try {
                book.setPublicationYear(Integer.parseInt(txtPublicationYear.getText().trim()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(BookView.this, "Invalid publication year!");
                return;
            }

            book.setCategory(txtCategory.getText().trim());

            try {
                int totalCopies = Integer.parseInt(txtTotalCopies.getText().trim());
                book.setTotalCopies(totalCopies);
                book.setAvailableCopies(totalCopies); // Initially all copies are available
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(BookView.this, "Invalid number of copies!");
                return;
            }

            if (libraryController.addBook(book)) {
                JOptionPane.showMessageDialog(BookView.this, "Book added successfully!");
                loadBooksData();
                clearForm();
                // Switch back to table view after adding
                tabbedPane.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(BookView.this, "Failed to add book!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class UpdateActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!validateForm()) return;

            int selectedRow = tableBooks.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(BookView.this, "Please select a book to update!",
                                            "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Book book = new Book();
            book.setId((int) tableModel.getValueAt(selectedRow, 0));
            book.setIsbn(txtIsbn.getText().trim());
            book.setTitle(txtTitle.getText().trim());
            book.setAuthor(txtAuthor.getText().trim());
            book.setPublisher(txtPublisher.getText().trim());

            try {
                book.setPublicationYear(Integer.parseInt(txtPublicationYear.getText().trim()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(BookView.this, "Invalid publication year!");
                return;
            }

            book.setCategory(txtCategory.getText().trim());

            try {
                int totalCopies = Integer.parseInt(txtTotalCopies.getText().trim());
                book.setTotalCopies(totalCopies);

                // Keep available copies consistent if total copies changed
                int currentAvailable = (int) tableModel.getValueAt(selectedRow, 8);
                int oldTotal = (int) tableModel.getValueAt(selectedRow, 7);

                if (totalCopies < oldTotal) {
                    // If reducing total copies, adjust available copies accordingly
                    if (currentAvailable > totalCopies) {
                        book.setAvailableCopies(totalCopies);
                    } else {
                        book.setAvailableCopies(currentAvailable);
                    }
                } else {
                    // If increasing total copies, add to available copies
                    book.setAvailableCopies(currentAvailable + (totalCopies - oldTotal));
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(BookView.this, "Invalid number of copies!");
                return;
            }

            if (libraryController.updateBook(book)) {
                JOptionPane.showMessageDialog(BookView.this, "Book updated successfully!");
                loadBooksData();
                clearForm();
                // Switch back to table view after updating
                tabbedPane.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(BookView.this, "Failed to update book!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class DeleteActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = tableBooks.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(BookView.this, "Please select a book to delete!",
                                            "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int bookId = (int) tableModel.getValueAt(selectedRow, 0);
            int choice = JOptionPane.showConfirmDialog(BookView.this,
                "Are you sure you want to delete this book?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                if (libraryController.deleteBook(bookId)) {
                    JOptionPane.showMessageDialog(BookView.this, "Book deleted successfully!");
                    loadBooksData();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(BookView.this, "Failed to delete book!",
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

            List<Book> books;
            if (keyword.isEmpty()) {
                books = libraryController.getAllBooks();
            } else {
                books = libraryController.searchBooks(keyword);
            }

            for (Book book : books) {
                Object[] row = {
                    book.getId(),
                    book.getIsbn(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getPublisher(),
                    book.getPublicationYear(),
                    book.getCategory(),
                    book.getTotalCopies(),
                    book.getAvailableCopies()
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

            BookView bookView = new BookView();
            bookView.setVisible(true);
        });
    }
}