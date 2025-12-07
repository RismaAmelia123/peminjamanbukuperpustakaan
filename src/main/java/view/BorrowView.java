package view;

import controller.LibraryController;
import model.Book;
import model.Member;
import model.Borrow;
import util.InputValidator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class BorrowView extends JFrame {
    private JTable tableBorrows;
    private DefaultTableModel tableModel;
    private JComboBox<Member> cmbMember;
    private JComboBox<Book> cmbBook;
    private JButton btnBorrow, btnClear, btnBack;
    private JTextArea txtBookInfo, txtMemberInfo;
    private LibraryController libraryController;

    public BorrowView() {
        libraryController = new LibraryController();

        setTitle("Borrow Books");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);

        initializeComponents();
        loadBorrowsData();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        // Top panel for form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Borrow Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel lblMember = new JLabel("Member:");
        cmbMember = new JComboBox<>();
        loadMembersToDropdown();
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblMember, gbc);
        gbc.gridx = 1;
        formPanel.add(cmbMember, gbc);

        JLabel lblBook = new JLabel("Book:");
        cmbBook = new JComboBox<>();
        loadBooksToDropdown();
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblBook, gbc);
        gbc.gridx = 1;
        formPanel.add(cmbBook, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnBorrow = new JButton("Borrow Book");
        btnClear = new JButton("Clear");
        btnBack = new JButton("Back");

        buttonPanel.add(btnBorrow);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnBack);

        // Info panel
        JPanel infoPanel = new JPanel(new GridLayout(1, 2));

        JPanel bookInfoPanel = new JPanel(new BorderLayout());
        bookInfoPanel.setBorder(BorderFactory.createTitledBorder("Book Info"));
        txtBookInfo = new JTextArea(5, 20);
        txtBookInfo.setEditable(false);
        bookInfoPanel.add(new JScrollPane(txtBookInfo), BorderLayout.CENTER);

        JPanel memberInfoPanel = new JPanel(new BorderLayout());
        memberInfoPanel.setBorder(BorderFactory.createTitledBorder("Member Info"));
        txtMemberInfo = new JTextArea(5, 20);
        txtMemberInfo.setEditable(false);
        memberInfoPanel.add(new JScrollPane(txtMemberInfo), BorderLayout.CENTER);

        infoPanel.add(bookInfoPanel);
        infoPanel.add(memberInfoPanel);

        // Center panel for existing borrows
        String[] columnNames = {"ID", "Member Code", "Book Title", "Borrow Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };

        tableBorrows = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableBorrows);
        JPanel borrowsPanel = new JPanel(new BorderLayout());
        borrowsPanel.setBorder(BorderFactory.createTitledBorder("Current Borrows"));
        borrowsPanel.add(scrollPane, BorderLayout.CENTER);

        // Add components to frame
        add(formPanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(borrowsPanel, BorderLayout.SOUTH);
        add(buttonPanel, BorderLayout.PAGE_END);
    }

    private void setupEventHandlers() {
        btnBorrow.addActionListener(new BorrowActionListener());
        btnClear.addActionListener(e -> clearForm());
        btnBack.addActionListener(e -> goBack());

        // Add listener for when member selection changes
        cmbMember.addActionListener(e -> updateMemberInfo());

        // Add listener for when book selection changes
        cmbBook.addActionListener(e -> updateBookInfo());
    }

    private void loadMembersToDropdown() {
        cmbMember.removeAllItems();
        List<Member> members = libraryController.getAllMembers();
        for (Member member : members) {
            cmbMember.addItem(member);
        }
    }

    private void loadBooksToDropdown() {
        cmbBook.removeAllItems();
        List<Book> books = libraryController.getAllBooks();
        for (Book book : books) {
            if (book.getAvailableCopies() > 0) { // Only add books that are available
                cmbBook.addItem(book);
            }
        }
    }

    private void updateMemberInfo() {
        Member selectedMember = (Member) cmbMember.getSelectedItem();
        if (selectedMember != null) {
            txtMemberInfo.setText("ID: " + selectedMember.getId() + "\n" +
                                "Code: " + selectedMember.getMemberCode() + "\n" +
                                "Name: " + selectedMember.getName() + "\n" +
                                "Email: " + selectedMember.getEmail() + "\n" +
                                "Status: " + selectedMember.getStatus());
        }
    }

    private void updateBookInfo() {
        Book selectedBook = (Book) cmbBook.getSelectedItem();
        if (selectedBook != null) {
            txtBookInfo.setText("ID: " + selectedBook.getId() + "\n" +
                              "Title: " + selectedBook.getTitle() + "\n" +
                              "Author: " + selectedBook.getAuthor() + "\n" +
                              "ISBN: " + selectedBook.getIsbn() + "\n" +
                              "Available: " + selectedBook.getAvailableCopies());
        }
    }

    private boolean validateForm() {
        // Check if selections are made
        if (cmbMember.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a member!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (cmbBook.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a book!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        Member selectedMember = (Member) cmbMember.getSelectedItem();
        Book selectedBook = (Book) cmbBook.getSelectedItem();

        // Validate member status
        if (!"active".equalsIgnoreCase(selectedMember.getStatus())) {
            JOptionPane.showMessageDialog(this, "Member is not active!",
                                        "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Validate book availability
        if (selectedBook.getAvailableCopies() <= 0) {
            JOptionPane.showMessageDialog(this, "Selected book is not available!",
                                        "Availability Error", JOptionPane.ERROR_MESSAGE);
            loadBooksToDropdown(); // Refresh the book list
            return false;
        }

        return true;
    }

    private void clearForm() {
        cmbMember.setSelectedIndex(-1);
        cmbBook.setSelectedIndex(-1);
        txtMemberInfo.setText("");
        txtBookInfo.setText("");
    }

    private void goBack() {
        SwingUtilities.invokeLater(() -> {
            DashboardView dashboard = new DashboardView("Librarian");
            dashboard.setVisible(true);
            this.dispose();
        });
    }

    private class BorrowActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!validateForm()) return;

            // Create a new borrow record
            Borrow borrow = new Borrow();
            Member selectedMember = (Member) cmbMember.getSelectedItem();
            Book selectedBook = (Book) cmbBook.getSelectedItem();

            borrow.setMemberId(selectedMember.getId());
            borrow.setBookId(selectedBook.getId());
            // For demo purposes, using a hardcoded librarian ID (admin)
            // In a real app, this would be the logged-in librarian's ID
            borrow.setLibrarianId(1);

            // Set borrow date to today
            borrow.setBorrowDate(LocalDate.now());

            // Set due date to 14 days from now (typical library policy)
            borrow.setDueDate(LocalDate.now().plusDays(14));

            // Set status to borrowed
            borrow.setStatus("borrowed");

            if (libraryController.borrowBook(borrow)) {
                JOptionPane.showMessageDialog(BorrowView.this, "Book borrowed successfully!");
                loadMembersToDropdown(); // Refresh member list in case of any changes
                loadBooksToDropdown();   // Refresh book list to update available copies
                clearForm();
                loadBorrowsData();
            } else {
                JOptionPane.showMessageDialog(BorrowView.this, "Failed to borrow book!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadBorrowsData() {
        tableModel.setRowCount(0); // Clear existing data

        // For demo purposes, showing all active borrows
        // In a real app, you might show only borrows for a specific member
        List<Borrow> borrows = libraryController.getActiveBorrows();

        for (Borrow borrow : borrows) {
            Member member = libraryController.getMemberById(borrow.getMemberId());
            Book book = libraryController.getBookById(borrow.getBookId());

            Object[] row = {
                borrow.getId(),
                member != null ? member.getMemberCode() : "Unknown",
                book != null ? book.getTitle() : "Unknown",
                borrow.getBorrowDate(),
                borrow.getDueDate(),
                borrow.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            BorrowView borrowView = new BorrowView();
            borrowView.setVisible(true);
        });
    }
}