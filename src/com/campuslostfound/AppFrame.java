package com.campuslostfound;

import javax.swing.*;
import java.awt.*;

// Base class (Week 2 — inheritance/class hierarchy, Week 3 — class hierarchy design).
// LoginFrame and MainFrame both extend AppFrame instead of JFrame directly.
// AppFrame extends JFrame, so they still get all JFrame functionality through
// the chain: LoginFrame -> AppFrame -> JFrame.
// Common setup shared by all windows lives here so we don't repeat it.
public abstract class AppFrame extends JFrame {

    // Colors shared across all windows — defined once here
    public static final Color BG_DARK     = new Color(15, 15, 25);
    public static final Color BG_PANEL    = new Color(25, 25, 40);
    public static final Color BG_CARD     = new Color(35, 35, 55);
    public static final Color ACCENT_BLUE = new Color(88, 130, 220);
    public static final Color ACCENT_RED  = new Color(200, 60, 60);
    public static final Color TEXT_WHITE  = new Color(240, 240, 255);
    public static final Color TEXT_GREY   = new Color(160, 160, 185);
    public static final Color SUCCESS     = new Color(80, 200, 120);

    public AppFrame(String title) {
        super(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        // Set a consistent font across all frames
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 12));
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 12));
    }

    // Abstract method — every subclass MUST implement this.
    // Forces LoginFrame and MainFrame to define how they build their UI.
    protected abstract void buildUI();

    // Shared helper: creates a styled button
    protected JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    // Shared helper: creates a styled label
    protected JLabel createLabel(String text, Color color, int size, int style) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", style, size));
        return label;
    }

    // Shared helper: creates a styled text field
    protected JTextField createTextField(int cols) {
        JTextField field = new JTextField(cols);
        field.setBackground(new Color(45, 45, 68));
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(TEXT_WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 100), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }
}
