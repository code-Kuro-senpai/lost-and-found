package com.campuslostfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class MainFrame extends AppFrame {

    private DefaultTableModel tableModel;
    private final DatabaseHelper db = new DatabaseHelper();

    public MainFrame() {
        super("Campus Lost & Found — " + SessionManager.getUser());
        setSize(900, 600);
        buildUI();
        setLocationRelativeTo(null);
    }

    @Override
    protected void buildUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);
        add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_PANEL);
        tabs.setForeground(TEXT_WHITE);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("  Report Item  ", buildReportPanel());
        tabs.addTab("  Browse & Search  ", buildBrowsePanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel appName = createLabel("Campus Lost & Found", TEXT_WHITE, 15, Font.BOLD);
        JLabel user    = createLabel("  ·  " + SessionManager.getUser(), TEXT_GREY, 12, Font.PLAIN);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        left.setBackground(BG_PANEL);
        left.add(appName);
        left.add(user);

        JButton logoutBtn = createButton("Logout", ACCENT_RED);
        logoutBtn.setPreferredSize(new Dimension(90, 30));
        logoutBtn.addActionListener(e -> {
            SessionManager.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });

        bar.add(left, BorderLayout.WEST);
        bar.add(logoutBtn, BorderLayout.EAST);
        return bar;
    }

    // ─── REPORT PANEL ────────────────────────────────────────────────────────

    private JPanel buildReportPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_DARK);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 90), 1),
            BorderFactory.createEmptyBorder(28, 36, 28, 36)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = createLabel("Report a Lost or Found Item", TEXT_WHITE, 16, Font.BOLD);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(heading, gbc);

        gbc.gridwidth = 1;
        String[] labelTexts = {"Item Name *", "Description", "Location *", "Date (YYYY-MM-DD)", "Contact Info *"};
        JTextField[] fields = new JTextField[5];
        for (int i = 0; i < labelTexts.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1;
            card.add(createLabel(labelTexts[i], TEXT_GREY, 12, Font.PLAIN), gbc);
            fields[i] = createTextField(22);
            gbc.gridx = 1;
            card.add(fields[i], gbc);
        }

        gbc.gridx = 0; gbc.gridy = 6;
        card.add(createLabel("Type *", TEXT_GREY, 12, Font.PLAIN), gbc);
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Lost", "Found"});
        typeBox.setBackground(new Color(45, 45, 68));
        typeBox.setForeground(TEXT_WHITE);
        gbc.gridx = 1;
        card.add(typeBox, gbc);

        JButton submitBtn = createButton("Submit Report", ACCENT_BLUE);
        submitBtn.setPreferredSize(new Dimension(0, 38));
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 4, 8);
        card.add(submitBtn, gbc);

        JLabel statusLabel = createLabel("", SUCCESS, 12, Font.PLAIN);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 8; gbc.insets = new Insets(4, 8, 4, 8);
        card.add(statusLabel, gbc);

        submitBtn.addActionListener(e -> {
            String name    = fields[0].getText().trim();
            String desc    = fields[1].getText().trim();
            String loc     = fields[2].getText().trim();
            String date    = fields[3].getText().trim();
            String contact = fields[4].getText().trim();
            String type    = (String) typeBox.getSelectedItem();

            if (name.isEmpty() || loc.isEmpty() || contact.isEmpty()) {
                statusLabel.setForeground(new Color(220, 80, 80));
                statusLabel.setText("Name, location, and contact are required.");
                return;
            }
            try {
                DatabaseHelper.insertItem(name, desc, loc, type, date, contact);
                statusLabel.setForeground(SUCCESS);
                statusLabel.setText("Item reported successfully!");
                for (JTextField f : fields) f.setText("");
            } catch (DatabaseException ex) {
                statusLabel.setForeground(new Color(220, 80, 80));
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });

        wrapper.add(card);
        return wrapper;
    }

    // ─── BROWSE PANEL ────────────────────────────────────────────────────────

    private JPanel buildBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setBackground(BG_DARK);

        JTextField searchField = createTextField(22);
        JButton searchBtn  = createButton("Search", ACCENT_BLUE);
        JButton showAllBtn = createButton("Show All", new Color(70, 70, 100));
        JButton claimBtn   = createButton("Mark as Claimed", new Color(60, 140, 80));

        JLabel sortLabel = createLabel("Sort:", TEXT_GREY, 12, Font.PLAIN);
        String[] sortOptions = {"None", "Name (A-Z)", "Type", "Date", "Location"};
        JComboBox<String> sortBox = new JComboBox<>(sortOptions);
        sortBox.setBackground(new Color(45, 45, 68));
        sortBox.setForeground(TEXT_WHITE);

        JLabel filterLabel = createLabel("Show:", TEXT_GREY, 12, Font.PLAIN);
        String[] filterOptions = {"Active", "Claimed", "All"};
        JComboBox<String> filterBox = new JComboBox<>(filterOptions);
        filterBox.setBackground(new Color(45, 45, 68));
        filterBox.setForeground(TEXT_WHITE);

        controls.add(createLabel("Search:", TEXT_GREY, 12, Font.PLAIN));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(showAllBtn);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(filterLabel);
        controls.add(filterBox);
        controls.add(sortLabel);
        controls.add(sortBox);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(claimBtn);

        // Table — now has 9 columns including Status
        String[] columns = {"ID", "Name", "Description", "Location", "Type", "Date", "Contact", "Reported By", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(new Color(55, 55, 80));
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_PANEL);
        header.setForeground(TEXT_WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));

        int[] widths = {35, 110, 150, 100, 60, 85, 110, 100, 70};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(BG_CARD);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(55, 55, 80), 1));

        panel.add(controls, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Sort column map: None, Name(1), Type(4), Date(5), Location(3)
        int[] sortColMap = {-1, 1, 4, 5, 3};

        // Load active items by default
        loadItems(safeGetByStatus("active"));

        // Filter changed
        filterBox.addActionListener(e -> {
            String filter = filterBox.getSelectedItem().toString().toLowerCase();
            List<String[]> items = safeGetByStatus(filter);
            int idx = sortBox.getSelectedIndex();
            if (idx > 0) items = DatabaseHelper.mergeSort(items, sortColMap[idx]);
            loadItems(items);
        });

        // Sort changed
        sortBox.addActionListener(e -> {
            String filter = filterBox.getSelectedItem().toString().toLowerCase();
            List<String[]> items = safeGetByStatus(filter);
            int idx = sortBox.getSelectedIndex();
            if (idx > 0) items = DatabaseHelper.mergeSort(items, sortColMap[idx]);
            loadItems(items);
        });

        // Search
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                try {
                    List<String[]> results = db.searchItems(keyword);
                    int idx = sortBox.getSelectedIndex();
                    if (idx > 0) results = DatabaseHelper.mergeSort(results, sortColMap[idx]);
                    loadItems(results);
                } catch (DatabaseException ex) {
                    JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Show all
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            sortBox.setSelectedIndex(0);
            filterBox.setSelectedIndex(0);
            loadItems(safeGetByStatus("active"));
        });

        // Mark as claimed
        claimBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select an item first.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id     = (String) tableModel.getValueAt(row, 0);
            String name   = (String) tableModel.getValueAt(row, 1);
            String status = (String) tableModel.getValueAt(row, 8);

            if ("claimed".equals(status)) {
                JOptionPane.showMessageDialog(this, "This item is already claimed.", "Already Claimed", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Mark \"" + name + "\" as claimed?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    DatabaseHelper.markAsClaimed(id);
                    String filter = filterBox.getSelectedItem().toString().toLowerCase();
                    loadItems(safeGetByStatus(filter));
                } catch (DatabaseException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private List<String[]> safeGetByStatus(String status) {
        try {
            return db.getItemsByStatus(status);
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Could not load items: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            return new java.util.ArrayList<>();
        }
    }

    private void loadItems(List<String[]> items) {
        tableModel.setRowCount(0);
        for (String[] item : items) tableModel.addRow(item);
    }
}