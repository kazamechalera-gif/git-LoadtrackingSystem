package com.loadtrackpro.util;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Theme {

    public static Color BLACK     = new Color(10, 10, 10);
    public static Color DARK      = new Color(17, 17, 17);
    public static Color CARD      = new Color(26, 26, 26);
    public static Color CARD2     = new Color(31, 31, 31);
    public static Color BORDER    = new Color(42, 42, 42);
    public static Color YELLOW    = new Color(245, 197, 24);
    public static Color YELLOW2   = new Color(230, 184, 0);
    public static Color YELLOW_BG = new Color(245, 197, 24, 20);
    public static Color TEXT      = new Color(240, 240, 240);
    public static Color MUTED     = new Color(136, 136, 136);
    public static Color MUTED2    = new Color(85, 85, 85);
    public static Color SUCCESS   = new Color(34, 197, 94);
    public static Color DANGER    = new Color(255, 77, 77);
    public static Color SUCCESS_BG = new Color(34, 197, 94, 20);
    public static Color DANGER_BG  = new Color(255, 77, 77, 20);

    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_LARGE  = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font FONT_MEDIUM = new Font("Segoe UI", Font.BOLD,  14);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO   = new Font("Consolas",  Font.PLAIN,13);
    public static final Font FONT_NUM    = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font FONT_NUM_SM = new Font("Segoe UI", Font.BOLD,  18);

    public static void applyDarkMode() {
        BLACK     = new Color(10, 10, 10);
        DARK      = new Color(17, 17, 17);
        CARD      = new Color(26, 26, 26);
        CARD2     = new Color(31, 31, 31);
        BORDER    = new Color(42, 42, 42);
        YELLOW    = new Color(245, 197, 24);
        YELLOW2   = new Color(230, 184, 0);
        YELLOW_BG = new Color(245, 197, 24, 20);
        TEXT      = new Color(240, 240, 240);
        MUTED     = new Color(136, 136, 136);
        MUTED2    = new Color(85, 85, 85);
        SUCCESS   = new Color(34, 197, 94);
        DANGER    = new Color(255, 77, 77);
        SUCCESS_BG = new Color(34, 197, 94, 20);
        DANGER_BG  = new Color(255, 77, 77, 20);
        applyGlobalTheme();
    }

    public static void applyLightMode() {
        BLACK     = new Color(245, 245, 245);
        DARK      = new Color(255, 255, 255);
        CARD      = new Color(255, 255, 255);
        CARD2     = new Color(248, 248, 248);
        BORDER    = new Color(220, 220, 220);
        YELLOW    = new Color(180, 140, 0);
        YELLOW2   = new Color(160, 120, 0);
        YELLOW_BG = new Color(245, 197, 24, 30);
        TEXT      = new Color(20, 20, 20);
        MUTED     = new Color(100, 100, 100);
        MUTED2    = new Color(160, 160, 160);
        SUCCESS   = new Color(22, 160, 70);
        DANGER    = new Color(200, 50, 50);
        SUCCESS_BG = new Color(22, 160, 70, 20);
        DANGER_BG  = new Color(200, 50, 50, 20);
        applyGlobalTheme();
    }

    public static void applyGlobalTheme() {
        UIManager.put("Panel.background",              DARK);
        UIManager.put("OptionPane.background",         CARD);
        UIManager.put("OptionPane.messageForeground",  TEXT);
        UIManager.put("Button.background",             CARD2);
        UIManager.put("Button.foreground",             TEXT);
        UIManager.put("Button.font",                   FONT_BODY);
        UIManager.put("Label.foreground",              TEXT);
        UIManager.put("Label.font",                    FONT_BODY);
        UIManager.put("TextField.background",          DARK);
        UIManager.put("TextField.foreground",          TEXT);
        UIManager.put("TextField.caretForeground",     YELLOW);
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        UIManager.put("PasswordField.background",      DARK);
        UIManager.put("PasswordField.foreground",      TEXT);
        UIManager.put("PasswordField.caretForeground", YELLOW);
        UIManager.put("ComboBox.background",           CARD);
        UIManager.put("ComboBox.foreground",           TEXT);
        UIManager.put("ComboBox.selectionBackground",  YELLOW);
        UIManager.put("ComboBox.selectionForeground",  Color.BLACK);
        UIManager.put("Table.background",              CARD);
        UIManager.put("Table.foreground",              TEXT);
        UIManager.put("Table.gridColor",               BORDER);
        UIManager.put("Table.selectionBackground",     new Color(245,197,24,40));
        UIManager.put("Table.selectionForeground",     TEXT);
        UIManager.put("TableHeader.background",        DARK);
        UIManager.put("TableHeader.foreground",        MUTED);
        UIManager.put("TableHeader.font",              FONT_SMALL);
        UIManager.put("ScrollPane.background",         DARK);
        UIManager.put("ScrollBar.background",          DARK);
        UIManager.put("ScrollBar.thumb",               BORDER);
        UIManager.put("SplitPane.background",          DARK);
        UIManager.put("TabbedPane.background",         DARK);
        UIManager.put("TabbedPane.foreground",         TEXT);
        UIManager.put("ToolTip.background",            CARD);
        UIManager.put("ToolTip.foreground",            TEXT);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(BORDER, 1));
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        return p;
    }

    public static JButton btnPrimary(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? YELLOW2.darker() : getModel().isRollover() ? YELLOW2 : YELLOW);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_MEDIUM);
        b.setForeground(Color.BLACK);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return b;
    }

    public static JButton btnOutline(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(YELLOW_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(YELLOW);
                } else {
                    g2.setColor(BORDER);
                }
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BODY); b.setForeground(TEXT);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setForeground(YELLOW); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setForeground(TEXT); }
        });
        return b;
    }

    public static JButton btnDanger(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) { g2.setColor(DANGER_BG); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10); }
                g2.setColor(DANGER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BODY); b.setForeground(DANGER);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static JTextField textField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY); f.setBackground(DARK); f.setForeground(TEXT); f.setCaretColor(YELLOW);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(FONT_BODY); f.setBackground(DARK); f.setForeground(TEXT); f.setCaretColor(YELLOW);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    public static JComboBox<String> comboBox(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT_BODY); c.setBackground(DARK); c.setForeground(TEXT);
        c.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        return c;
    }

    public static JLabel formLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_MEDIUM); l.setForeground(TEXT);
        return l;
    }

    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(fg); l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return l;
    }

    public static void checkLowBalance(java.awt.Component parent,
            String walletType, double balance, double threshold) {
        if (balance <= threshold && threshold > 0) {
            JOptionPane.showMessageDialog(parent,
                "⚠️  Low Balance Warning!\n\n" +
                walletType + " balance is ₱" + String.format("%.2f", balance) + "\n" +
                "which is at or below your alert threshold of ₱" +
                String.format("%.2f", threshold) + ".\n\nPlease reload your wallet soon!",
                "Low Balance Alert",
                JOptionPane.WARNING_MESSAGE);
        }
    }
}
