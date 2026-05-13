package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import java.awt.*;

public class WalletPanel extends JPanel {

    private JLabel lblBalance, lblMsg, lblCardTitle, lblInstructionHeader;
    private JTextField txtNewBalance;
    private JPanel walletCard;

    public WalletPanel() {
        setBackground(Theme.BLACK);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Theme.DARK);
        topbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(16,24,16,24)));
        JLabel title = new JLabel("Platform Wallet Control");
        title.setFont(Theme.FONT_LARGE); title.setForeground(Theme.TEXT);
        topbar.add(title, BorderLayout.WEST);
        add(topbar, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Theme.BLACK);
        content.setBorder(BorderFactory.createEmptyBorder(28,28,28,28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.weightx=1; gbc.weighty=1; gbc.insets=new Insets(0,0,0,16);

        // Dynamic Wallet Card
        walletCard = Theme.card();
        walletCard.setLayout(new BorderLayout(0,18));
        walletCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(245,197,24,80),1),
            BorderFactory.createEmptyBorder(24,24,24,24)));

        // Card top - Now uses a variable for the title
        JPanel cardTop = new JPanel(new BorderLayout());
        cardTop.setOpaque(false);
        lblCardTitle = new JLabel("Loading Wallet"); // Will update in refresh()
        lblCardTitle.setFont(Theme.FONT_MEDIUM); lblCardTitle.setForeground(Theme.TEXT);
        JLabel badge = Theme.badge("Active", new Color(245,197,24,30), Theme.YELLOW);
        cardTop.add(lblCardTitle, BorderLayout.WEST); cardTop.add(badge, BorderLayout.EAST);

        // Balance display
        JPanel balPanel = new JPanel(); balPanel.setOpaque(false);
        balPanel.setLayout(new BoxLayout(balPanel, BoxLayout.Y_AXIS));
        JLabel balLabel = new JLabel("CURRENT BALANCE");
        balLabel.setFont(new Font("Segoe UI",Font.PLAIN,10)); balLabel.setForeground(Theme.MUTED);
        balLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblBalance = new JLabel("P0.00");
        lblBalance.setFont(new Font("Segoe UI",Font.BOLD,52)); lblBalance.setForeground(Theme.YELLOW);
        lblBalance.setAlignmentX(Component.CENTER_ALIGNMENT);
        balPanel.add(balLabel); balPanel.add(Box.createVerticalStrut(4)); balPanel.add(lblBalance);

        // Update form
        JPanel updateSection = new JPanel(); updateSection.setOpaque(false);
        updateSection.setLayout(new BoxLayout(updateSection, BoxLayout.Y_AXIS));
        lblInstructionHeader = new JLabel("SET BALANCE MANUALLY");
        lblInstructionHeader.setFont(new Font("Segoe UI",Font.BOLD,10)); lblInstructionHeader.setForeground(Theme.MUTED);
        lblInstructionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        txtNewBalance = Theme.textField("Enter new amount");
        JButton btnUpdate = Theme.btnPrimary("  Update Balance");
        btnUpdate.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMsg = new JLabel(" "); lblMsg.setFont(Theme.FONT_SMALL); lblMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        updateSection.add(lblInstructionHeader); updateSection.add(Box.createVerticalStrut(6));
        updateSection.add(txtNewBalance); updateSection.add(Box.createVerticalStrut(10));
        updateSection.add(btnUpdate); updateSection.add(Box.createVerticalStrut(6)); updateSection.add(lblMsg);

        walletCard.add(cardTop,       BorderLayout.NORTH);
        walletCard.add(balPanel,      BorderLayout.CENTER);
        walletCard.add(updateSection, BorderLayout.SOUTH);

        btnUpdate.addActionListener(e -> {
            try {
                double bal = Double.parseDouble(txtNewBalance.getText().trim());
                String activeWallet = SessionManager.getInstance().getCurrentWallet();
                
                // Use the dynamic DAO method that accepts the wallet name
                if (LoadTransactionDAO.updateWalletBalance(activeWallet, bal, SessionManager.getInstance().getUserId())) {
                    lblMsg.setForeground(Theme.SUCCESS);
                    lblMsg.setText("  " + activeWallet + " updated to P" + String.format("%.2f", bal));
                    txtNewBalance.setText(""); refresh();
                } else { 
                    lblMsg.setForeground(Theme.DANGER); lblMsg.setText("X Update failed."); 
                }
            } catch (NumberFormatException ex) { 
                lblMsg.setForeground(Theme.DANGER); lblMsg.setText("X Enter a valid number."); 
            }
        });

        // Guide card (Simplified for all wallets)
        JPanel guide = Theme.card();
        guide.setLayout(new BoxLayout(guide, BoxLayout.Y_AXIS));
        JLabel gt = Theme.sectionTitle("How it works");
        gt.setAlignmentX(Component.LEFT_ALIGNMENT); guide.add(gt);
        guide.add(Box.createVerticalStrut(12));
        String[] steps = {
            "1. This wallet stores your capital for the platform.",
            "2. Sales automatically deduct from this balance.",
            "3. Ensure your manual updates match your actual app.",
            "4. Maintaining accuracy ensures correct profit tracking.",
            " ",
            "Tip: Keep your digital wallet topped up for more sales!"
        };
        for (String s : steps) {
            JLabel l = new JLabel(s);
            l.setFont(Theme.FONT_SMALL); l.setForeground(Theme.MUTED);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            guide.add(l); guide.add(Box.createVerticalStrut(6));
        }

        gbc.gridx=0; gbc.gridy=0; content.add(walletCard, gbc);
        gbc.gridx=1; gbc.insets=new Insets(0,0,0,0); content.add(guide, gbc);

        add(content, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        // 1. Get currently active wallet from SessionManager
        String wallet = SessionManager.getInstance().getCurrentWallet();
        
        // 2. Update the UI Labels to show the current platform name
        lblCardTitle.setText(wallet + " Wallet — Capital");
        txtNewBalance.setToolTipText("Enter current " + wallet + " balance");
        
        // 3. Fetch the balance specifically for this wallet
        double bal = LoadTransactionDAO.getWalletBalance(wallet);
        lblBalance.setText(String.format("P%.2f", bal));
    }
}