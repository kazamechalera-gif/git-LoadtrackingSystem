package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SetupFrame extends JFrame {

    private List<JCheckBox> checkBoxes = new ArrayList<>();

    private static final String[][] PLATFORMS = {
        {"MARIBANK",    "Maribank",    "Discounted load via Maribank app"},
        {"GCASH",       "GCash",       "Load & e-wallet services via GCash"},
        {"MAYA",        "Maya",        "Load & e-wallet services via Maya app"},
        {"GOTYME",      "GoTyme",      "Load via GoTyme Bank app"},
        {"TRADITIONAL", "Traditional", "Keypad phone / SIM card credits"},
    };

    public SetupFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("LoadTrackPro — Setup");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main wrapper
        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(Theme.BLACK);
        main.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        // ---- HEADER ----
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("LOADTRACKPRO");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(Theme.YELLOW);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome! Let's set up your account.");
        welcome.setFont(Theme.FONT_MEDIUM);
        welcome.setForeground(Theme.TEXT);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instruction = new JLabel("Select the platform(s) you use:");
        instruction.setFont(Theme.FONT_BODY);
        instruction.setForeground(Theme.MUTED);
        instruction.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(8));
        header.add(welcome);
        header.add(Box.createVerticalStrut(4));
        header.add(instruction);

        // ---- PLATFORM LIST ----
        JPanel platforms = new JPanel();
        platforms.setOpaque(false);
        platforms.setLayout(new BoxLayout(platforms, BoxLayout.Y_AXIS));
        platforms.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        for (String[] p : PLATFORMS) {
            JPanel card = buildCard(p[0], p[1], p[2]);
            platforms.add(card);
            platforms.add(Box.createVerticalStrut(8));
        }

        // Wrap platforms in scroll pane so nothing gets cut off
        JScrollPane scrollPane = new JScrollPane(platforms);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // ---- MODERN CUSTOM SCROLLBAR INJECTION ----
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setPreferredSize(new Dimension(8, 0)); // Sleek 8px width
        verticalBar.setBackground(Theme.BLACK); 

        verticalBar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            
            @Override
            protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
            
            private JButton createZeroButton() {
                JButton button = new JButton();
                Dimension zeroDim = new Dimension(0, 0);
                button.setPreferredSize(zeroDim);
                button.setMinimumSize(zeroDim);
                button.setMaximumSize(zeroDim);
                return button;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(Theme.BLACK); 
                g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
                
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(Theme.YELLOW); 
                
                // Add a small 2px padding so it floats nicely
                int padding = 2; 
                g2.fillRoundRect(
                    thumbBounds.x + padding, 
                    thumbBounds.y + padding,
                    thumbBounds.width - (padding * 2), 
                    thumbBounds.height - (padding * 2),
                    8, 8 // Rounded corners
                );
                g2.dispose();
            }
        });
        // ---------------------------------------------

        // ---- BOTTOM (note + button) ----
        JPanel note = new JPanel(new BorderLayout());
        note.setBackground(new Color(245, 197, 24, 15));
        note.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(245, 197, 24, 50), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel noteText = new JLabel("You can always change this later in Settings.");
        noteText.setFont(Theme.FONT_SMALL);
        noteText.setForeground(Theme.MUTED);
        note.add(noteText);

        JButton btnStart = Theme.btnPrimary("Get Started");
        btnStart.setPreferredSize(new Dimension(260, 44));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnStart);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(note);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(btnPanel);

        main.add(header,     BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom,     BorderLayout.SOUTH);

        setContentPane(main);
        btnStart.addActionListener(e -> saveAndContinue());
        setVisible(true);
    }

    private JPanel buildCard(String key, String name, String desc) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(Theme.FONT_MEDIUM);
        nameLabel.setForeground(Theme.TEXT);
        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(Theme.FONT_SMALL);
        descLabel.setForeground(Theme.MUTED);
        textPanel.add(nameLabel);
        textPanel.add(descLabel);

        JCheckBox cb = new JCheckBox();
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        if ("MARIBANK".equals(key)) cb.setSelected(true);
        cb.putClientProperty("key", key);
        checkBoxes.add(cb);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(cb,        BorderLayout.EAST);

        updateCardBorder(card, cb.isSelected());

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                cb.setSelected(!cb.isSelected());
                updateCardBorder(card, cb.isSelected());
            }
            public void mouseEntered(java.awt.event.MouseEvent e) { card.setBackground(Theme.CARD2); }
            public void mouseExited(java.awt.event.MouseEvent e)  { card.setBackground(Theme.CARD); }
        });

        return card;
    }

    private void updateCardBorder(JPanel card, boolean selected) {
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(selected ? Theme.YELLOW : Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));
    }

    private void saveAndContinue() {
        List<String> selected = new ArrayList<>();
        for (JCheckBox cb : checkBoxes) {
            if (cb.isSelected()) selected.add((String) cb.getClientProperty("key"));
        }
        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please select at least one platform.",
                "Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LoadTransactionDAO.saveSetting("platforms", String.join(",", selected));
        LoadTransactionDAO.saveSetting("theme", "DARK");
        SessionManager.getInstance().setActivePlatforms(selected);
        dispose();
        new LoginFrame().initUI();
    }
}