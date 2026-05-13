package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SettingsPanel extends JPanel {

    private MainFrame mainFrame;
    private JPanel menuPanel, cardArea;
    private CardLayout cardLayout;
    private JButton activeBtn;
    private JLabel lblMsg;
    private javax.swing.Timer msgTimer; // Class member to handle message clearing

    // Form Components
    private List<JCheckBox> platformBoxes = new ArrayList<>();
    private JTextField txtMaribankThreshold, txtGcashThreshold, txtMayaThreshold;

    private static final String[][] PLATFORMS = {
        {"MARIBANK",    "Maribank",    "Discounted load via Maribank app"},
        {"GCASH",       "GCash",       "Load & e-wallet services via GCash"},
        {"MAYA",        "Maya",        "Load & e-wallet services via Maya app"},
        {"GOTYME",      "GoTyme",      "Load via GoTyme Bank app"},
        {"TRADITIONAL", "Traditional", "Keypad phone / SIM card credits"},
    };

    public SettingsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setBackground(Theme.BLACK);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        // --- 1. SETTINGS SUB-SIDEBAR (LEFT) ---
        menuPanel = new JPanel();
        menuPanel.setBackground(new Color(15, 15, 15)); 
        menuPanel.setPreferredSize(new Dimension(220, 0));
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        JLabel settingsHeader = new JLabel("SYSTEM SETTINGS");
        settingsHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
        settingsHeader.setForeground(Theme.MUTED2);
        settingsHeader.setBorder(BorderFactory.createEmptyBorder(30, 24, 20, 0));
        menuPanel.add(settingsHeader);

        // --- 2. CONTENT AREA (RIGHT) ---
        cardLayout = new CardLayout();
        cardArea = new JPanel(cardLayout);
        cardArea.setOpaque(false);
        cardArea.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Create the individual setting screens
        cardArea.add(createAppearancePanel(), "APPEARANCE");
        cardArea.add(createPlatformsPanel(), "PLATFORMS");
        cardArea.add(createAlertsPanel(), "ALERTS");
        cardArea.add(createDatabasePanel(), "DATABASE");

        // Add Navigation Buttons to the sub-sidebar
        addNavBtn("Appearance", "APPEARANCE");
        addNavBtn("Active Platforms", "PLATFORMS");
        addNavBtn("Alert Thresholds", "ALERTS");
        addNavBtn("Database & Reset", "DATABASE");

        // Status Message at the bottom of the sidebar
        lblMsg = new JLabel(" ");
        lblMsg.setFont(Theme.FONT_SMALL);
        lblMsg.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 10));
        menuPanel.add(Box.createVerticalGlue());
        menuPanel.add(lblMsg);

        add(menuPanel, BorderLayout.WEST);
        add(cardArea, BorderLayout.CENTER);
    }

    private void addNavBtn(String title, String cardName) {
        JButton btn = new JButton(title);
        btn.setFont(Theme.FONT_BODY);
        btn.setForeground(Theme.MUTED);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 10));
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> {
            if (activeBtn != null) activeBtn.setForeground(Theme.MUTED);
            activeBtn = btn;
            btn.setForeground(Theme.YELLOW);
            cardLayout.show(cardArea, cardName);
        });

        if (activeBtn == null && cardName.equals("APPEARANCE")) {
            activeBtn = btn;
            btn.setForeground(Theme.YELLOW);
        }

        menuPanel.add(btn);
        menuPanel.add(Box.createVerticalStrut(2));
    }

    private JPanel createAppearancePanel() {
        JPanel p = createSectionHeader("Appearance", "Choose your preferred visual theme.");
        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 20));
        content.setOpaque(false);

        JButton btnDark = Theme.btnPrimary("  Dark Mode");
        JButton btnLight = Theme.btnOutline("  Light Mode");

        btnDark.addActionListener(e -> applyTheme(true));
        btnLight.addActionListener(e -> applyTheme(false));

        content.add(btnDark);
        content.add(Box.createHorizontalStrut(12));
        content.add(btnLight);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JPanel createPlatformsPanel() {
        JPanel p = createSectionHeader("Active Platforms", "Select wallets to display in your sidebar.");
        JPanel listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        List<String> active = SessionManager.getInstance().getActivePlatforms();
        for (String[] plat : PLATFORMS) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(Theme.DARK);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
            row.setMaximumSize(new Dimension(600, 55));

            JLabel name = new JLabel(plat[1]);
            name.setFont(Theme.FONT_BODY); name.setForeground(Theme.TEXT);
            
            JCheckBox cb = new JCheckBox();
            cb.setOpaque(false);
            cb.setSelected(active.contains(plat[0]));
            cb.putClientProperty("key", plat[0]);
            platformBoxes.add(cb);

            row.add(name, BorderLayout.WEST);
            row.add(cb, BorderLayout.EAST);
            listPanel.add(row);
            listPanel.add(Box.createVerticalStrut(8));
        }

        JButton btnSave = Theme.btnPrimary("Save Platforms");
        btnSave.addActionListener(e -> {
            List<String> selected = new ArrayList<>();
            for (JCheckBox cb : platformBoxes) if (cb.isSelected()) selected.add((String)cb.getClientProperty("key"));
            if (selected.isEmpty()) {
                showMsg("X Select at least one platform", false);
                return;
            }
            LoadTransactionDAO.saveSetting("platforms", String.join(",", selected));
            SessionManager.getInstance().setActivePlatforms(selected);
            showMsg("✓ Saved. Restart to apply.", true);
        });

        p.add(listPanel, BorderLayout.CENTER);
        p.add(btnSave, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createAlertsPanel() {
        JPanel p = createSectionHeader("Alert Thresholds", "Minimum balance before warning triggers.");
        JPanel form = new JPanel(new GridLayout(3, 1, 0, 20));
        form.setOpaque(false);

        txtMaribankThreshold = Theme.textField("");
        txtGcashThreshold = Theme.textField("");
        txtMayaThreshold = Theme.textField("");

        txtMaribankThreshold.setText(String.format("%.0f", LoadTransactionDAO.getAlertThreshold("MARIBANK")));
        txtGcashThreshold.setText(String.format("%.0f", LoadTransactionDAO.getAlertThreshold("GCASH")));
        txtMayaThreshold.setText(String.format("%.0f", LoadTransactionDAO.getAlertThreshold("MAYA")));

        form.add(createLabeledField("Maribank (₱)", txtMaribankThreshold));
        form.add(createLabeledField("GCash (₱)", txtGcashThreshold));
        form.add(createLabeledField("Maya (₱)", txtMayaThreshold));

        JButton btnSave = Theme.btnPrimary("Update Thresholds");
        btnSave.addActionListener(e -> {
            try {
                LoadTransactionDAO.updateAlertThreshold("MARIBANK", Double.parseDouble(txtMaribankThreshold.getText().trim()));
                LoadTransactionDAO.updateAlertThreshold("GCASH", Double.parseDouble(txtGcashThreshold.getText().trim()));
                LoadTransactionDAO.updateAlertThreshold("MAYA", Double.parseDouble(txtMayaThreshold.getText().trim()));
                showMsg("✓ Thresholds updated!", true);
            } catch (Exception ex) {
                showMsg("X Invalid numbers", false);
            }
        });

        p.add(form, BorderLayout.CENTER);
        p.add(btnSave, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createDatabasePanel() {
        JPanel p = createSectionHeader("Database & Reset", "Manage your business data records.");
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(15, 15));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel warn = new JLabel("<html><b>DANGER ZONE</b><br>This clears all transactions and history. This cannot be undone.</html>");
        warn.setForeground(Theme.DANGER);
        
        JButton btnReset = Theme.btnOutline("Reset All Data");
        btnReset.setForeground(Theme.DANGER);
        
        btnReset.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure? This will wipe the database and close the app.", 
                "CRITICAL RESET", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (LoadTransactionDAO.resetSystemData()) {
                    JOptionPane.showMessageDialog(this, "Data Cleared. Closing app.");
                    System.exit(0);
                } else {
                    showMsg("X Reset failed.", false);
                }
            }
        });

        card.add(warn, BorderLayout.CENTER);
        card.add(btnReset, BorderLayout.SOUTH);
        p.add(card, BorderLayout.NORTH);
        return p;
    }

    private JPanel createSectionHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 25));
        p.setOpaque(false);
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(Theme.FONT_LARGE); t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(subtitle); s.setFont(Theme.FONT_SMALL); s.setForeground(Theme.MUTED);
        header.add(t); header.add(s);
        p.add(header, BorderLayout.NORTH);
        return p;
    }

    private JPanel createLabeledField(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel l = new JLabel(labelText);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(Theme.MUTED);
        p.add(l, BorderLayout.NORTH); p.add(field, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(400, 60));
        return p;
    }

private void applyTheme(boolean dark) {
    // Check if we should apply dark or light mode
    if (dark) {
        Theme.applyDarkMode(); 
    } else {
        Theme.applyLightMode();
    }
    
    // Update the session and database
    SessionManager.getInstance().setDarkMode(dark);
    LoadTransactionDAO.saveSetting("theme", dark ? "DARK" : "LIGHT");
    
    // Refresh the UI
    SwingUtilities.invokeLater(() -> {
        mainFrame.applyThemeChange();
    });
}

    private void showMsg(String text, boolean success) {
        if (msgTimer != null) msgTimer.stop();
        lblMsg.setForeground(success ? Theme.SUCCESS : Theme.DANGER);
        lblMsg.setText(text);
        msgTimer = new javax.swing.Timer(3000, e -> lblMsg.setText(" "));
        msgTimer.setRepeats(false);
        msgTimer.start();
    }

    public void refresh() {}
}