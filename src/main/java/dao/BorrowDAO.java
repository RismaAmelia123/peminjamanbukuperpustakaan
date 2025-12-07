package dao;

import model.Borrow;
import util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {
    
    public boolean insertBorrow(Borrow borrow) {
        String sql = "INSERT INTO borrowing (member_id, book_id, librarian_id, borrow_date, due_date, status, fine_amount) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, borrow.getMemberId());
            stmt.setInt(2, borrow.getBookId());
            stmt.setInt(3, borrow.getLibrarianId());
            stmt.setDate(4, Date.valueOf(borrow.getBorrowDate()));
            stmt.setDate(5, Date.valueOf(borrow.getDueDate()));
            stmt.setString(6, borrow.getStatus());
            stmt.setDouble(7, borrow.getFineAmount());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    borrow.setId(generatedKeys.getInt(1));
                }
                // Update book's available copies
                updateBookAvailableCopies(borrow.getBookId(), -1);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public Borrow getBorrowById(int id) {
        String sql = "SELECT * FROM borrowing WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBorrow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Borrow> getAllBorrows() {
        List<Borrow> borrows = new ArrayList<>();
        String sql = "SELECT * FROM borrowing ORDER BY borrow_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                borrows.add(mapResultSetToBorrow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrows;
    }
    
    public List<Borrow> getBorrowsByMemberId(int memberId) {
        List<Borrow> borrows = new ArrayList<>();
        String sql = "SELECT * FROM borrowing WHERE member_id = ? ORDER BY borrow_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, memberId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                borrows.add(mapResultSetToBorrow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrows;
    }
    
    public List<Borrow> getActiveBorrows() {
        List<Borrow> borrows = new ArrayList<>();
        String sql = "SELECT * FROM borrowing WHERE status = 'borrowed' OR status = 'overdue' ORDER BY borrow_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                borrows.add(mapResultSetToBorrow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrows;
    }
    
    public boolean updateBorrow(Borrow borrow) {
        String sql = "UPDATE borrowing SET member_id = ?, book_id = ?, librarian_id = ?, borrow_date = ?, due_date = ?, return_date = ?, status = ?, fine_amount = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, borrow.getMemberId());
            stmt.setInt(2, borrow.getBookId());
            stmt.setInt(3, borrow.getLibrarianId());
            stmt.setDate(4, Date.valueOf(borrow.getBorrowDate()));
            stmt.setDate(5, Date.valueOf(borrow.getDueDate()));
            stmt.setDate(6, borrow.getReturnDate() != null ? Date.valueOf(borrow.getReturnDate()) : null);
            stmt.setString(7, borrow.getStatus());
            stmt.setDouble(8, borrow.getFineAmount());
            stmt.setInt(9, borrow.getId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean returnBook(int borrowId, LocalDate returnDate, double fineAmount) {
        String sql = "UPDATE borrowing SET return_date = ?, status = ?, fine_amount = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(returnDate));
            stmt.setString(2, fineAmount > 0 ? "overdue" : "returned");
            stmt.setDouble(3, fineAmount);
            stmt.setInt(4, borrowId);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Get the book id for this borrow to update available copies
                Borrow borrow = getBorrowById(borrowId);
                if (borrow != null) {
                    updateBookAvailableCopies(borrow.getBookId(), 1);
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private void updateBookAvailableCopies(int bookId, int change) {
        String sql = "UPDATE book SET available_copies = available_copies + ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, change);
            stmt.setInt(2, bookId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private Borrow mapResultSetToBorrow(ResultSet rs) throws SQLException {
        Borrow borrow = new Borrow();
        borrow.setId(rs.getInt("id"));
        borrow.setMemberId(rs.getInt("member_id"));
        borrow.setBookId(rs.getInt("book_id"));
        borrow.setLibrarianId(rs.getInt("librarian_id"));
        borrow.setBorrowDate(rs.getDate("borrow_date").toLocalDate());
        borrow.setDueDate(rs.getDate("due_date").toLocalDate());
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            borrow.setReturnDate(returnDate.toLocalDate());
        }
        borrow.setStatus(rs.getString("status"));
        borrow.setFineAmount(rs.getDouble("fine_amount"));
        return borrow;
    }
}