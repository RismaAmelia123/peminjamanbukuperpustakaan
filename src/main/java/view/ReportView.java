package view;

import controller.LibraryController;
import model.Borrow;
import model.Book;
import model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ReportView extends JFrame {
    private JTabbedPane tabbedPane;
    private LibraryController libraryController;
    private DashboardView parentDashboard;
    
    public ReportView(DashboardView parent) {
        this.parentDashboard = parent;
        libraryController = new LibraryController();
        
        setTitle("Library Reports");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        initializeComponents();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        
        tabbedPane = new JTabbedPane();
        
        // Add different report tabs
        tabbedPane.addTab("Active Borrows", createActiveBorrowsPanel());
        tabbedPane.addTab("Overdue Books", createOverdueBooksPanel());
        tabbedPane.addTab("Borrowing History", createBorrowingHistoryPanel());
        tabbedPane.addTab("Book Availability", createBookAvailabilityPanel());
        
        // Back button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnBack = new JButton("Back to Dashboard");
        buttonPanel.add(btnBack);

        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createActiveBorrowsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnNames = {"Borrow ID", "Member Name", "Member Code", "Book Title", "Borrow Date", "Due Date", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        loadActiveBorrowsData(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createOverdueBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnNames = {"Borrow ID", "Member Name", "Member Code", "Book Title", "Borrow Date", "Due Date", "Days Overdue"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        loadOverdueBooksData(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBorrowingHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnNames = {"Borrow ID", "Member Name", "Book Title", "Borrow Date", "Due Date", "Return Date", "Fine Amount", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        loadAllBorrowsData(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBookAvailabilityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columnNames = {"Book ID", "Title", "Author", "Total Copies", "Available Copies", "Borrowed Copies"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        loadBookAvailabilityData(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadActiveBorrowsData(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        List<Borrow> borrows = libraryController.getActiveBorrows();
        
        for (Borrow borrow : borrows) {
            Member member = libraryController.getMemberById(borrow.getMemberId());
            Book book = libraryController.getBookById(borrow.getBookId());
            
            Object[] row = {
                borrow.getId(),
                member != null ? member.getName() : "Unknown",
                member != null ? member.getMemberCode() : "Unknown",
                book != null ? book.getTitle() : "Unknown",
                borrow.getBorrowDate(),
                borrow.getDueDate(),
                borrow.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadOverdueBooksData(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        List<Borrow> borrows = libraryController.getActiveBorrows();
        
        for (Borrow borrow : borrows) {
            if (borrow.getDueDate().isBefore(LocalDate.now())) {
                Member member = libraryController.getMemberById(borrow.getMemberId());
                Book book = libraryController.getBookById(borrow.getBookId());
                
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(borrow.getDueDate(), LocalDate.now());
                
                Object[] row = {
                    borrow.getId(),
                    member != null ? member.getName() : "Unknown",
                    member != null ? member.getMemberCode() : "Unknown",
                    book != null ? book.getTitle() : "Unknown",
                    borrow.getBorrowDate(),
                    borrow.getDueDate(),
                    daysOverdue
                };
                tableModel.addRow(row);
            }
        }
    }
    
    private void loadAllBorrowsData(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        List<Borrow> borrows = libraryController.getAllBorrows();
        
        for (Borrow borrow : borrows) {
            Member member = libraryController.getMemberById(borrow.getMemberId());
            Book book = libraryController.getBookById(borrow.getBookId());
            
            Object[] row = {
                borrow.getId(),
                member != null ? member.getName() : "Unknown",
                book != null ? book.getTitle() : "Unknown",
                borrow.getBorrowDate(),
                borrow.getDueDate(),
                borrow.getReturnDate() != null ? borrow.getReturnDate() : "Not Returned",
                borrow.getFineAmount(),
                borrow.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadBookAvailabilityData(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        List<Book> books = libraryController.getAllBooks();
        
        for (Book book : books) {
            int borrowedCopies = calculateBorrowedCopies(book.getId());
            
            Object[] row = {
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                borrowedCopies
            };
            tableModel.addRow(row);
        }
    }
    
    private int calculateBorrowedCopies(int bookId) {
        List<Borrow> activeBorrows = libraryController.getActiveBorrows();
        int borrowedCount = 0;
        
        for (Borrow borrow : activeBorrows) {
            if (borrow.getBookId() == bookId && "borrowed".equals(borrow.getStatus())) {
                borrowedCount++;
            }
        }
        return borrowedCount;
    }
    
    private void setupEventHandlers() {
        JButton btnBack = (JButton) ((JPanel) getContentPane().getComponent(1)).getComponent(0);
        btnBack.addActionListener(e -> goBack());
    }
    
    private void goBack() {
        if (parentDashboard != null && !parentDashboard.isVisible()) {
            parentDashboard.setVisible(true);
            parentDashboard.toFront();
        } else {
            DashboardView dashboard = new DashboardView("Librarian");
            dashboard.setVisible(true);
        }
        this.dispose();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            ReportView reportView = new ReportView(null);
            reportView.setVisible(true);
        });
    }
}