package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private JTextField    txtUsername;
    private JPasswordField txtPassword;
    private JLabel        lblStatus;

    public LoginFrame() {
        Theme.applyDarkMode();
        if (LoadTransactionDAO.isFirstLaunch()) {
            new SetupFrame();
        } else {
            String platforms = LoadTransactionDAO.getSetting("platforms");
            if (platforms != null && !platforms.isEmpty())
                SessionManager.getInstance().setActivePlatforms(Arrays.asList(platforms.split(",")));
            String theme = LoadTransactionDAO.getSetting("theme");
            if ("LIGHT".equals(theme)) { Theme.applyLightMode(); SessionManager.getInstance().setDarkMode(false); }
            initUI();
        }
    }

    public void initUI() {
        setTitle("LoadTrackPro — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(245, 197, 24, 10));
                for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);
                RadialGradientPaint glow = new RadialGradientPaint(
                    new Point(getWidth()/2, getHeight()/2), getWidth()/2,
                    new float[]{0f, 1f},
                    new Color[]{new Color(245,197,24,25), new Color(0,0,0,0)});
                g2.setPaint(glow);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        main.setBackground(Theme.BLACK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 28, 0);

        // Brand
        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("LOADTRACKPRO");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logo.setForeground(Theme.YELLOW);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = new JLabel("LOAD BUSINESS MANAGEMENT");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.add(logo); brand.add(Box.createVerticalStrut(4)); brand.add(sub);
        main.add(brand, gbc);

        // Card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(28, 28, 28, 28)));
        card.setPreferredSize(new Dimension(360, 300));

        GridBagConstraints fc = new GridBagConstraints();
        fc.fill = GridBagConstraints.HORIZONTAL; fc.weightx = 1.0;

        JLabel cardTitle = new JLabel("Welcome back");
        cardTitle.setFont(Theme.FONT_LARGE); cardTitle.setForeground(Theme.TEXT);
        fc.gridx=0; fc.gridy=0; fc.insets=new Insets(0,0,2,0);
        card.add(cardTitle, fc);

        JLabel cardSub = new JLabel("Sign in to your account");
        cardSub.setFont(Theme.FONT_SMALL); cardSub.setForeground(Theme.MUTED);
        fc.gridy=1; fc.insets=new Insets(0,0,18,0);
        card.add(cardSub, fc);

        fc.gridy=2; fc.insets=new Insets(6,0,2,0);
        card.add(Theme.formLabel("Username"), fc);
        txtUsername = Theme.textField("Enter username");
        txtUsername.setPreferredSize(new Dimension(300, 40));
        fc.gridy=3; fc.insets=new Insets(0,0,12,0);
        card.add(txtUsername, fc);

        fc.gridy=4; fc.insets=new Insets(6,0,2,0);
        card.add(Theme.formLabel("Password"), fc);
        txtPassword = Theme.passwordField();
        txtPassword.setPreferredSize(new Dimension(300, 40));
        fc.gridy=5; fc.insets=new Insets(0,0,16,0);
        card.add(txtPassword, fc);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(Theme.FONT_SMALL); lblStatus.setForeground(Theme.DANGER);
        fc.gridy=6; fc.insets=new Insets(0,0,8,0);
        card.add(lblStatus, fc);

        JButton btnLogin = Theme.btnPrimary("Sign In");
        btnLogin.setPreferredSize(new Dimension(300, 44));
        fc.gridy=7; fc.insets=new Insets(0,0,0,0);
        card.add(btnLogin, fc);

        gbc.gridy=1; gbc.insets=new Insets(0,0,0,0);
        main.add(card, gbc);

        JLabel footer = new JLabel("LoadTrackPro © " + java.time.Year.now().getValue() + " — Bacolod City");
        footer.setFont(Theme.FONT_SMALL); footer.setForeground(Theme.MUTED2);
        gbc.gridy=2; gbc.insets=new Insets(18,0,0,0);
        main.add(footer, gbc);

        setContentPane(main);
        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());
        setVisible(true);
        txtUsername.requestFocus();
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please enter username and password."); return;
        }
        lblStatus.setText("Authenticating..."); lblStatus.setForeground(Theme.MUTED);
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            String[] info;
            @Override protected Boolean doInBackground() {
                boolean ok = LoadTransactionDAO.authenticate(username, password);
                if (ok) info = LoadTransactionDAO.getUserInfo(username);
                return ok;
            }
            @Override protected void done() {
                try {
                    if (get() && info != null) {
                        SessionManager.getInstance().login(Integer.parseInt(info[0]), username, info[1], info[2]);
                        dispose(); new MainFrame();
                    } else {
                        lblStatus.setText("Invalid username or password.");
                        lblStatus.setForeground(Theme.DANGER);
                        txtPassword.setText("");
                    }
                } catch (Exception ex) { lblStatus.setText("Error: " + ex.getMessage()); lblStatus.setForeground(Theme.DANGER); }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
