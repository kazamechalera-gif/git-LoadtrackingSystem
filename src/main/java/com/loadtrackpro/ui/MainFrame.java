package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainFrame extends JFrame {

    private JPanel contentArea;
    private CardLayout cardLayout;
    private JButton activeNavBtn;

    private DashboardPanel dashboardPanel;
    private TransactionsPanel transactionsPanel;
    private GcashPanel gcashPanel;
    // private MayaPanel mayaPanel; // Enable this when you create the class
    private CapitalPanel capitalPanel;
    private WalletPanel walletPanel;
    private ReportsPanel reportsPanel;
    private SettingsPanel settingsPanel;

    public MainFrame() {
        initUI();
        checkAllWalletAlerts();
    }

    private void initUI() {
        setTitle("LoadTrackPro — " + SessionManager.getInstance().getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 680));
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BLACK);

        // Sidebar
        add(buildSidebar(), BorderLayout.WEST);

        // Content Area with CardLayout
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(Theme.BLACK);

        // Initialize Panels
        dashboardPanel = new DashboardPanel();
        transactionsPanel = new TransactionsPanel();
        gcashPanel = new GcashPanel();
        // mayaPanel = new MayaPanel(); 
        capitalPanel = new CapitalPanel();
        walletPanel = new WalletPanel();
        reportsPanel = new ReportsPanel();
        settingsPanel = new SettingsPanel(this);

        // Add to CardLayout
        contentArea.add(dashboardPanel, "DASHBOARD");
        contentArea.add(transactionsPanel, "TRANSACTIONS");
        contentArea.add(gcashPanel, "GCASH");
        // contentArea.add(mayaPanel, "MAYA");
        contentArea.add(capitalPanel, "CAPITAL");
        contentArea.add(walletPanel, "WALLET");
        contentArea.add(reportsPanel, "REPORTS");
        contentArea.add(settingsPanel, "SETTINGS");

        add(contentArea, BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.DARK);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Brand Logo Section
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));
        
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        JLabel l1 = new JLabel("LoadTrack"); l1.setFont(new Font("Segoe UI", Font.BOLD, 22)); l1.setForeground(Theme.YELLOW);
        JLabel l2 = new JLabel("Pro"); l2.setFont(new Font("Segoe UI", Font.BOLD, 22)); l2.setForeground(Theme.TEXT);
        logoRow.add(l1); logoRow.add(l2);
        
        JLabel tagline = new JLabel("Business Manager");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 10)); tagline.setForeground(Theme.MUTED2);
        brand.add(logoRow); brand.add(tagline);

        // Navigation Menu
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        List<String> platforms = SessionManager.getInstance().getActivePlatforms();

        addNavSection(nav, "MAIN");
        JButton btnDash = addNavBtn(nav, "   Dashboard", "DASHBOARD");
        addNavBtn(nav, "   Load Transactions", "TRANSACTIONS");
        
        // Only add buttons for GCASH and MAYA to prevent lag
        if (platforms.contains("GCASH")) {
            addNavBtn(nav, "   GCash", "GCASH");
        }
        if (platforms.contains("MAYA")) {
            addNavBtn(nav, "   Maya", "MAYA");
        }

        addNavSection(nav, "FINANCE");
        addNavBtn(nav, "   Capital & Profit", "CAPITAL");
        addNavBtn(nav, "   Wallet Balance", "WALLET");
        addNavBtn(nav, "   Reports", "REPORTS");

        addNavSection(nav, "SYSTEM");
        addNavBtn(nav, "   Settings", "SETTINGS");

        setActiveBtn(btnDash);

        // User Footer Area
        JPanel userArea = new JPanel();
        userArea.setBackground(Theme.DARK);
        userArea.setLayout(new BoxLayout(userArea, BoxLayout.Y_AXIS));
        userArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 12, 14, 12)));

        JPanel userCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        userCard.setBackground(Theme.CARD);
        userCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        userCard.setMaximumSize(new Dimension(200, 52));

        JLabel avatar = new JLabel(String.valueOf(SessionManager.getInstance().getFullName().charAt(0)).toUpperCase()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.YELLOW); g2.fillOval(0, 0, getWidth(), getHeight()); g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13)); avatar.setForeground(Color.BLACK);
        avatar.setHorizontalAlignment(SwingConstants.CENTER); avatar.setPreferredSize(new Dimension(30, 30)); avatar.setOpaque(false);

        JPanel namePanel = new JPanel(new GridLayout(2, 1, 0, 0)); namePanel.setOpaque(false);
        JLabel nameLabel = new JLabel(SessionManager.getInstance().getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); nameLabel.setForeground(Theme.TEXT);
        JLabel roleLabel = new JLabel(SessionManager.getInstance().getRole());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10)); roleLabel.setForeground(Theme.MUTED);
        namePanel.add(nameLabel); namePanel.add(roleLabel);
        userCard.add(avatar); userCard.add(namePanel);

        JButton btnLogout = Theme.btnOutline("  Sign Out");
        btnLogout.setMaximumSize(new Dimension(200, 36)); btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnLogout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out?", "Sign Out", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) { 
                SessionManager.getInstance().logout(); 
                this.dispose(); 
                SwingUtilities.invokeLater(() -> new LoginFrame().initUI()); 
            }
        });

        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userArea.add(userCard); userArea.add(Box.createVerticalStrut(8)); userArea.add(btnLogout);

        JScrollPane navScroll = new JScrollPane(nav);
        navScroll.setBorder(null); navScroll.setOpaque(false); navScroll.getViewport().setOpaque(false);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navScroll, BorderLayout.CENTER);
        sidebar.add(userArea, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavSection(JPanel nav, String label) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10)); l.setForeground(Theme.MUTED2);
        l.setBorder(BorderFactory.createEmptyBorder(12, 8, 4, 0)); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        nav.add(l);
    }

    private JButton addNavBtn(JPanel nav, String label, String card) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getClientProperty("active") != null) {
                    g2.setColor(Theme.YELLOW_BG); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(Theme.YELLOW); g2.fillRoundRect(0, 8, 3, getHeight() - 16, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 8)); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(Theme.FONT_BODY); btn.setForeground(Theme.MUTED);
        btn.setHorizontalAlignment(SwingConstants.LEFT); btn.setOpaque(false);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        btn.setMaximumSize(new Dimension(200, 40)); btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> {
            setActiveBtn(btn);
            cardLayout.show(contentArea, card);

            // Update platform context if it's a wallet button
            String platformKey = card.toUpperCase(); 
            if (SessionManager.getInstance().getActivePlatforms().contains(platformKey)) {
                SessionManager.getInstance().setCurrentWallet(platformKey);
            }

            // Refresh the specific panel
            switch (card) {
                case "DASHBOARD": dashboardPanel.refresh(); break;
                case "TRANSACTIONS": transactionsPanel.refresh(); break;
                case "GCASH": gcashPanel.refresh(); break;
                // case "MAYA": mayaPanel.refresh(); break;
                case "CAPITAL": capitalPanel.refresh(); break;
                case "WALLET": walletPanel.refresh(); break;
                case "REPORTS": reportsPanel.refresh(); break;
                case "SETTINGS": settingsPanel.refresh(); break;
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (btn.getClientProperty("active") == null) btn.setForeground(Theme.TEXT); btn.repaint(); }
            public void mouseExited(MouseEvent e) { if (btn.getClientProperty("active") == null) btn.setForeground(Theme.MUTED); btn.repaint(); }
        });

        nav.add(btn); nav.add(Box.createVerticalStrut(2));
        return btn;
    }

    private void setActiveBtn(JButton btn) {
        if (activeNavBtn != null) { 
            activeNavBtn.putClientProperty("active", null); 
            activeNavBtn.setForeground(Theme.MUTED); 
            activeNavBtn.repaint(); 
        }
        activeNavBtn = btn; 
        btn.putClientProperty("active", true); 
        btn.setForeground(Theme.YELLOW); 
        btn.repaint();
    }

    private void checkAllWalletAlerts() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() {
                try {
                    for (String p : SessionManager.getInstance().getActivePlatforms()) {
                        // Skip checking platforms that don't have a specific panel yet to avoid errors
                        if (p.equals("GCASH") || p.equals("MAYA")) {
                            double balance = LoadTransactionDAO.getWalletBalance(p);
                            double threshold = LoadTransactionDAO.getAlertThreshold(p);
                            Theme.checkLowBalance(MainFrame.this, p, balance, threshold);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Alert check failed: " + e.getMessage());
                }
                return null;
            }
        };
        w.execute();
    }

    public void applyThemeChange() {
        this.dispose();
        SwingUtilities.invokeLater(MainFrame::new);
    }
}