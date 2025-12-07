package main;

import view.LoginView;

import javax.swing.SwingUtilities;

public class LibraryManagementSystem {
    public static void main(String[] args) {
        // Set the look and feel to system default
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Start the application by showing the login view
        SwingUtilities.invokeLater(() -> {
            LoginView loginView = new LoginView();
            loginView.setVisible(true);
        });
    }
}