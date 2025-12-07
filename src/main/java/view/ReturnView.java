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
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ReturnView extends JFrame {
    private JTable tableBorrows;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnReturn, btnClear, btnBack, btnSearch;
    private JTextArea txtBookInfo, txtMemberInfo;
    private LibraryController libraryController;
    
    public ReturnView() {
        libraryController = new LibraryController();
        
        setTitle("Return Books");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        
        initializeComponents();
        loadBorrowsData();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        // Top panel for search
        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel lblSearch = new JLabel("Search (Member Code):");
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Search");
        btnBack = new JButton("Back");
        
        topPanel.add(lblSearch);
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(btnBack);
        
        // Center panel for active borrows table
        String[] columnNames = {"ID", "Member Code", "Book Title", "Borrow Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        tableBorrows = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableBorrows);
        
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
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnReturn = new JButton("Return Selected Book");
        btnClear = new JButton("Clear");
        
        buttonPanel.add(btnReturn);
        buttonPanel.add(btnClear);
        
        // Add components to frame
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.SOUTH);
        add(buttonPanel, BorderLayout.PAGE_END);
    }
    
    private void setupEventHandlers() {
        btnReturn.addActionListener(new ReturnActionListener());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(new SearchActionListener());
        btnBack.addActionListener(e -> goBack());
        
        tableBorrows.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBorrowToForm();
            }
        });
    }
    
    private void loadBorrowsData() {
        tableModel.setRowCount(0); // Clear existing data
        List<Borrow> borrows = libraryController.getActiveBorrows(); // Only active borrows
        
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
    
    private void loadSelectedBorrowToForm() {
        int selectedRow = tableBorrows.getSelectedRow();
        if (selectedRow >= 0) {
            int borrowId = (int) tableModel.getValueAt(selectedRow, 0);
            Borrow borrow = libraryController.getBorrowById(borrowId);
            
            if (borrow != null) {
                Member member = libraryController.getMemberById(borrow.getMemberId());
                Book book = libraryController.getBookById(borrow.getBookId());
                
                if (member != null) {
                    txtMemberInfo.setText("ID: " + member.getId() + "\n" +
                                        "Code: " + member.getMemberCode() + "\n" +
                                        "Name: " + member.getName() + "\n" +
                                        "Email: " + member.getEmail() + "\n" +
                                        "Phone: " + member.getPhone());
                }
                
                if (book != null) {
                    txtBookInfo.setText("ID: " + book.getId() + "\n" +
                                      "Title: " + book.getTitle() + "\n" +
                                      "Author: " + book.getAuthor() + "\n" +
                                      "ISBN: " + book.getIsbn() + "\n" +
                                      "Publisher: " + book.getPublisher());
                }
            }
        }
    }
    
    private void clearForm() {
        txtSearch.setText("");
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
    
    private class ReturnActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = tableBorrows.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(ReturnView.this, "Please select a borrow record to return!", 
                                            "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int borrowId = (int) tableModel.getValueAt(selectedRow, 0);
            Borrow borrow = libraryController.getBorrowById(borrowId);
            
            if (borrow == null) {
                JOptionPane.showMessageDialog(ReturnView.this, "Borrow record not found!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Calculate fine if overdue
            double fineAmount = 0.0;
            LocalDate returnDate = LocalDate.now();
            
            if (borrow.getDueDate().isBefore(returnDate)) {
                long daysOverdue = ChronoUnit.DAYS.between(borrow.getDueDate(), returnDate);
                // Fine calculation: $1 per day overdue (adjust as needed)
                fineAmount = daysOverdue * 1.0;
                
                int choice = JOptionPane.showConfirmDialog(ReturnView.this, 
                    "This book is " + daysOverdue + " days overdue.\n" +
                    "Fine amount: $" + String.format("%.2f", fineAmount) + "\n" +
                    "Do you want to proceed with return?", 
                    "Overdue Book", 
                    JOptionPane.YES_NO_OPTION);
                
                if (choice != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            // Update borrow status to returned
            if (libraryController.returnBook(borrowId, returnDate, fineAmount)) {
                JOptionPane.showMessageDialog(ReturnView.this, 
                    "Book returned successfully!" + 
                    (fineAmount > 0 ? "\nFine applied: $" + String.format("%.2f", fineAmount) : ""));
                loadBorrowsData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(ReturnView.this, "Failed to return book!", 
                                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class SearchActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String keyword = txtSearch.getText().trim();

            // Validate the search keyword
            if (!keyword.isEmpty()) {
                if (!keyword.matches("^[A-Za-z0-9_-]{3,20}$")) {
                    JOptionPane.showMessageDialog(ReturnView.this, "Invalid search term format!",
                                                "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                // Sanitize the input
                keyword = InputValidator.sanitizeInput(keyword);
                txtSearch.setText(keyword);
            }

            tableModel.setRowCount(0); // Clear existing data

            List<Borrow> borrows;
            if (keyword.isEmpty()) {
                borrows = libraryController.getActiveBorrows();
            } else {
                // In a real implementation, you would search by member code
                // For simplicity, we'll just reload all active borrows
                borrows = libraryController.getActiveBorrows();

                // Filter the results to only show borrows for the specified member
                Member member = libraryController.getMemberByCode(keyword);
                if (member != null) {
                    borrows.removeIf(borrow -> borrow.getMemberId() != member.getId());
                }
            }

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
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }

            ReturnView returnView = new ReturnView();
            returnView.setVisible(true);
        });
    }
}