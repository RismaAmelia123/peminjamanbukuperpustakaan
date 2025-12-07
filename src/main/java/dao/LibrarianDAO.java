package dao;

import model.Librarian;
import util.DatabaseConnection;
import util.PasswordUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LibrarianDAO {

    public boolean insertLibrarian(Librarian librarian) {
        String sql = "INSERT INTO librarian (username, password, name, email, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, librarian.getUsername());
            stmt.setString(2, PasswordUtil.hashPassword(librarian.getPassword())); // Hash the password before storing
            stmt.setString(3, librarian.getName());
            stmt.setString(4, librarian.getEmail());
            stmt.setTimestamp(5, java.sql.Timestamp.valueOf(librarian.getCreatedAt()));

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Librarian getLibrarianById(int id) {
        String sql = "SELECT * FROM librarian WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToLibrarian(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Librarian getLibrarianByUsername(String username) {
        String sql = "SELECT * FROM librarian WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToLibrarian(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Librarian authenticate(String username, String password) {
        String sql = "SELECT * FROM librarian WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Librarian librarian = mapResultSetToLibrarian(rs);
                // Verify the password using the stored hash
                if (PasswordUtil.verifyPassword(password, librarian.getPassword())) {
                    return librarian;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Librarian> getAllLibrarians() {
        List<Librarian> librarians = new ArrayList<>();
        String sql = "SELECT * FROM librarian ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                librarians.add(mapResultSetToLibrarian(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return librarians;
    }
    
    public boolean updateLibrarian(Librarian librarian) {
        String sql;

        if (librarian.isPasswordChanged()) {
            // Update including password (will be hashed)
            sql = "UPDATE librarian SET username = ?, password = ?, name = ?, email = ? WHERE id = ?";
        } else {
            // Don't update password field
            sql = "UPDATE librarian SET username = ?, name = ?, email = ? WHERE id = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, librarian.getUsername());

            if (librarian.isPasswordChanged()) { // Password needs to be updated - hash it first
                stmt.setString(2, PasswordUtil.hashPassword(librarian.getPassword()));
                stmt.setString(3, librarian.getName());
                stmt.setString(4, librarian.getEmail());
                stmt.setInt(5, librarian.getId());
            } else { // Password should not be updated
                stmt.setString(2, librarian.getName());
                stmt.setString(3, librarian.getEmail());
                stmt.setInt(4, librarian.getId());
            }

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteLibrarian(int id) {
        String sql = "DELETE FROM librarian WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Librarian> searchLibrarians(String keyword) {
        List<Librarian> librarians = new ArrayList<>();
        String sql = "SELECT * FROM librarian WHERE name LIKE ? OR username LIKE ? OR email LIKE ? ORDER BY name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                librarians.add(mapResultSetToLibrarian(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return librarians;
    }
    
    private Librarian mapResultSetToLibrarian(ResultSet rs) throws SQLException {
        Librarian librarian = new Librarian();
        librarian.setId(rs.getInt("id"));
        librarian.setUsername(rs.getString("username"));
        librarian.setPassword(rs.getString("password"));
        librarian.setName(rs.getString("name"));
        librarian.setEmail(rs.getString("email"));
        librarian.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return librarian;
    }
}