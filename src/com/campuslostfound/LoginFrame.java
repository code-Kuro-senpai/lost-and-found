package com.campuslostfound;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends AppFrame {

    public LoginFrame() {
        super("Campus Lost & Found — Login");
        setSize(440, 380);
        setResizable(false);
        buildUI();
        setLocationRelativeTo(null);
    }

    @Override
    protected void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = createLabel("Campus Lost & Found", TEXT_WHITE, 20, Font.BOLD);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        root.add(title, gbc);

        JLabel subtitle = createLabel("Sign in to continue", TEXT_GREY, 12, Font.PLAIN);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        root.add(subtitle, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(60, 60, 90));
        gbc.gridy = 2; gbc.insets = new Insets(4, 0, 12, 0);
        root.add(sep, gbc);

        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.gridwidth = 1;

        root.add(createLabel("Username", TEXT_GREY, 12, Font.PLAIN), labelGbc(gbc, 3));
        JTextField usernameField = createTextField(20);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        root.add(usernameField, gbc);

        root.add(createLabel("Password", TEXT_GREY, 12, Font.PLAIN), labelGbc(gbc, 5));
        JPasswordField passwordField = styledPasswordField();
        gbc.gridy = 6;
        root.add(passwordField, gbc);

        JButton loginBtn = createButton("Sign In", ACCENT_BLUE);
        loginBtn.setPreferredSize(new Dimension(0, 38));
        gbc.gridy = 7; gbc.insets = new Insets(14, 8, 4, 8);
        root.add(loginBtn, gbc);

        JButton registerBtn = createButton("Create Account", new Color(55, 55, 80));
        registerBtn.setPreferredSize(new Dimension(0, 34));
        gbc.gridy = 8; gbc.insets = new Insets(4, 8, 4, 8);
        root.add(registerBtn, gbc);

        JLabel msgLabel = createLabel("", new Color(220, 80, 80), 12, Font.PLAIN);
        msgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 9; gbc.insets = new Insets(2, 8, 2, 8);
        root.add(msgLabel, gbc);

        // Login action
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                msgLabel.setText("Please fill in all fields.");
                return;
            }
            try {
                if (DatabaseHelper.validateLogin(username, password)) {
                    SessionManager.setUser(username);
                    dispose();
                    new MainFrame().setVisible(true);
                } else {
                    msgLabel.setText("Invalid username or password.");
                }
            } catch (DatabaseException ex) {
                msgLabel.setText("Database error: " + ex.getMessage());
            }
        });

        // Register action — opens registration dialog
        registerBtn.addActionListener(e -> showRegisterDialog(msgLabel));

        passwordField.addActionListener(e -> loginBtn.doClick());
        usernameField.addActionListener(e -> loginBtn.doClick());

        setContentPane(root);
    }

    private void showRegisterDialog(JLabel msgLabel) {
        JDialog dialog = new JDialog(this, "Create Account", true);
        dialog.setSize(360, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;

        JLabel heading = createLabel("Create New Account", TEXT_WHITE, 15, Font.BOLD);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(heading, gbc);

        panel.add(createLabel("Username", TEXT_GREY, 12, Font.PLAIN), labelGbc(gbc, 1));
        JTextField newUser = createTextField(18);
        gbc.gridy = 2; panel.add(newUser, gbc);

        panel.add(createLabel("Password", TEXT_GREY, 12, Font.PLAIN), labelGbc(gbc, 3));
        JPasswordField newPass = styledPasswordField();
        gbc.gridy = 4; panel.add(newPass, gbc);

        panel.add(createLabel("Confirm Password", TEXT_GREY, 12, Font.PLAIN), labelGbc(gbc, 5));
        JPasswordField confirmPass = styledPasswordField();
        gbc.gridy = 6; panel.add(confirmPass, gbc);

        JButton submitBtn = createButton("Register", ACCENT_BLUE);
        submitBtn.setPreferredSize(new Dimension(0, 36));
        gbc.gridy = 7; gbc.insets = new Insets(14, 8, 4, 8);
        panel.add(submitBtn, gbc);

        JLabel dialogMsg = createLabel("", new Color(220, 80, 80), 11, Font.PLAIN);
        dialogMsg.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 8; gbc.insets = new Insets(2, 8, 2, 8);
        panel.add(dialogMsg, gbc);

        submitBtn.addActionListener(e -> {
            String username = newUser.getText().trim();
            String password = new String(newPass.getPassword()).trim();
            String confirm  = new String(confirmPass.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                dialogMsg.setText("All fields are required.");
                return;
            }
            if (username.length() < 3) {
                dialogMsg.setText("Username must be at least 3 characters.");
                return;
            }
            if (password.length() < 4) {
                dialogMsg.setText("Password must be at least 4 characters.");
                return;
            }
            if (!password.equals(confirm)) {
                dialogMsg.setText("Passwords do not match.");
                return;
            }
            try {
                DatabaseHelper.registerUser(username, password);
                dialog.dispose();
                msgLabel.setForeground(new Color(80, 200, 120));
                msgLabel.setText("Account created! You can now sign in.");
            } catch (DatabaseException ex) {
                dialogMsg.setText(ex.getMessage());
            }
        });

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    // ─── helpers ─────────────────────────────────────────────────────────────

    private GridBagConstraints labelGbc(GridBagConstraints gbc, int row) {
        GridBagConstraints c = (GridBagConstraints) gbc.clone();
        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        c.insets = new Insets(6, 8, 1, 8);
        return c;
    }

    private JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField(20);
        f.setBackground(new Color(45, 45, 68));
        f.setForeground(TEXT_WHITE);
        f.setCaretColor(TEXT_WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 100), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return f;
    }
}