package com.campuslostfound;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize database before any UI loads
        DatabaseHelper.initializeDatabase();

        // Run UI on the Event Dispatch Thread (Swing requirement)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
