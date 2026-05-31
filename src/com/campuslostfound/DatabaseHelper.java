package com.campuslostfound;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper implements Searchable {

    private static final String DB_URL = "jdbc:sqlite:campuslostfound.db";

    // ─── CONNECTION ──────────────────────────────────────────────────────────

    public static Connection connect() throws DatabaseException {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to database.", e);
        }
    }

    // ─── INIT ────────────────────────────────────────────────────────────────

    public static void initializeDatabase() {
        String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT NOT NULL UNIQUE," +
                "password TEXT NOT NULL)";

        String createItems = "CREATE TABLE IF NOT EXISTS items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "description TEXT," +
                "location TEXT," +
                "type TEXT NOT NULL," +
                "date TEXT," +
                "contact TEXT," +
                "reported_by TEXT," +
                "status TEXT NOT NULL DEFAULT 'active')";

        // Add status column to existing db if it doesn't have it yet
        String addStatusCol = "ALTER TABLE items ADD COLUMN status TEXT NOT NULL DEFAULT 'active'";

        String insertAdmin = "INSERT OR IGNORE INTO users (username, password) VALUES ('admin', 'admin123')";

        Connection conn = null;
        Statement stmt = null;
        try {
            conn = connect();
            stmt = conn.createStatement();
            stmt.execute(createUsers);
            stmt.execute(createItems);
            stmt.execute(insertAdmin);
            // Try to add status column — will fail silently if it already exists
            try { stmt.execute(addStatusCol); } catch (SQLException ignored) {}
        } catch (DatabaseException e) {
            System.out.println("DB init error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("SQL error during init: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Cleanup error: " + e.getMessage());
            }
        }
    }

    // ─── LOGIN ───────────────────────────────────────────────────────────────

    public static boolean validateLogin(String username, String password) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new DatabaseException("Login query failed.", e);
        }
    }

    // ─── REGISTER ────────────────────────────────────────────────────────────

    public static void registerUser(String username, String password) throws DatabaseException {
        String checkSql = "SELECT id FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = connect();
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                throw new DatabaseException("Username already taken.");
            }
            try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                insert.setString(1, username);
                insert.setString(2, password);
                insert.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Registration failed.", e);
        }
    }

    // ─── INSERT ITEM ─────────────────────────────────────────────────────────

    public static void insertItem(String name, String description, String location,
                                   String type, String date, String contact) throws DatabaseException {
        String sql = "INSERT INTO items (name, description, location, type, date, contact, reported_by, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 'active')";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setString(3, location);
            pstmt.setString(4, type);
            pstmt.setString(5, date);
            pstmt.setString(6, contact);
            pstmt.setString(7, SessionManager.getUser());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to insert item.", e);
        }
    }

    // ─── MARK AS CLAIMED ─────────────────────────────────────────────────────

    public static void markAsClaimed(String id) throws DatabaseException {
        String sql = "UPDATE items SET status = 'claimed' WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update item status.", e);
        }
    }

    // ─── GET ALL (implements Searchable) ─────────────────────────────────────

    @Override
    public List<String[]> getItems() throws DatabaseException {
        return getItemsByStatus("all");
    }

    public List<String[]> getItemsByStatus(String status) throws DatabaseException {
        List<String[]> items = new ArrayList<>();
        String sql;
        if (status.equals("all")) {
            sql = "SELECT id, name, description, location, type, date, contact, reported_by, status FROM items";
        } else {
            sql = "SELECT id, name, description, location, type, date, contact, reported_by, status FROM items WHERE status = '" + status + "'";
        }
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                items.add(new String[]{
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getString("type"),
                        rs.getString("date"),
                        rs.getString("contact"),
                        rs.getString("reported_by"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch items.", e);
        }
        return items;
    }

    // ─── SEARCH (implements Searchable) ──────────────────────────────────────

    @Override
    public List<String[]> searchItems(String keyword) throws DatabaseException {
        List<String[]> items = new ArrayList<>();
        String sql = "SELECT id, name, description, location, type, date, contact, reported_by, status FROM items " +
                     "WHERE name LIKE ? OR description LIKE ? OR location LIKE ? OR type LIKE ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            pstmt.setString(1, k); pstmt.setString(2, k);
            pstmt.setString(3, k); pstmt.setString(4, k);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                items.add(new String[]{
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getString("type"),
                        rs.getString("date"),
                        rs.getString("contact"),
                        rs.getString("reported_by"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            throw new DatabaseException("Search query failed.", e);
        }
        return items;
    }

    // ─── MERGE SORT (Week 5) ─────────────────────────────────────────────────

    public static List<String[]> mergeSort(List<String[]> list, int columnIndex) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        List<String[]> left  = mergeSort(new ArrayList<>(list.subList(0, mid)), columnIndex);
        List<String[]> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())), columnIndex);
        return merge(left, right, columnIndex);
    }

    private static List<String[]> merge(List<String[]> left, List<String[]> right, int columnIndex) {
        List<String[]> result = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            String leftVal  = left.get(i)[columnIndex]  != null ? left.get(i)[columnIndex]  : "";
            String rightVal = right.get(j)[columnIndex] != null ? right.get(j)[columnIndex] : "";
            if (leftVal.compareToIgnoreCase(rightVal) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }
}