package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class CapitalPanel extends JPanel {

    private JLabel lblProfitToday, lblProfitMonth, lblProfitAll, lblCapital;
    private JComboBox<String> cmbType, cmbWallet; // Added cmbWallet
    private JTextField txtAmount, txtDesc;
    private JLabel lblMsg, lblCapitalLabel;
    private DefaultTableModel capitalModel;

    public CapitalPanel() {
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
        JLabel title = new JLabel("Capital & Profit");
        title.setFont(Theme.FONT_LARGE); title.setForeground(Theme.TEXT);
        topbar.add(title, BorderLayout.WEST);
        add(topbar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BLACK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));

        // Stats
        JPanel statsRow = new JPanel(new GridLayout(1,4,14,0));
        statsRow.setOpaque(false); statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,100));
        lblProfitToday = addStat(statsRow, "Today's Profit",  "P0.00", true);
        lblProfitMonth = addStat(statsRow, "Month Profit",    "P0.00", true);
        lblProfitAll   = addStat(statsRow, "All-Time Profit", "P0.00", true);
        
        // Changed label to be generic "Wallet Balance"
        lblCapital     = addStat(statsRow, "Wallet Balance", "P0.00", false);
        content.add(statsRow); content.add(Box.createVerticalStrut(14));

        // Form + Table
        JPanel midRow = new JPanel(new GridLayout(1,2,14,0));
        midRow.setOpaque(false); midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,400));

        // Form card
        JPanel formCard = Theme.card();
        formCard.setLayout(new BorderLayout(0,12));
        formCard.add(Theme.sectionTitle("  Add / Reload Capital"), BorderLayout.NORTH);
        
        JPanel fields = new JPanel(new GridLayout(4,1,0,10)); fields.setOpaque(false);
        
        // New: Dynamic Wallet Selector
        List<String> platforms = SessionManager.getInstance().getActivePlatforms();
        cmbWallet = Theme.comboBox(platforms.toArray(new String[0]));
        
        cmbType   = Theme.comboBox(new String[]{"  Add / Reload Funds","  Withdraw / Expense"});
        txtAmount = Theme.textField("e.g. 1000");
        txtDesc   = Theme.textField("e.g. Reloaded wallet");

        fields.add(labeled("Select Wallet", cmbWallet));
        fields.add(labeled("Transaction Type", cmbType));
        fields.add(labeled("Amount (P)",  txtAmount));
        fields.add(labeled("Description", txtDesc));

        JButton btnSave = Theme.btnPrimary("  Save & Update Wallet");
        lblMsg = new JLabel(" "); lblMsg.setFont(Theme.FONT_SMALL); lblMsg.setForeground(Theme.SUCCESS);
        JPanel btnArea = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); btnArea.setOpaque(false);
        btnArea.add(btnSave); btnArea.add(Box.createHorizontalStrut(12)); btnArea.add(lblMsg);
        
        formCard.add(fields, BorderLayout.CENTER); formCard.add(btnArea, BorderLayout.SOUTH);
        btnSave.addActionListener(e -> saveCapital());
        
        // Update balance display when wallet selection changes
        cmbWallet.addActionListener(e -> refreshBalance());

        // Table card
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0,10));
        tableCard.add(Theme.sectionTitle("Capital Log"), BorderLayout.NORTH);
        String[] cols = {"Type","Amount","Balance After","Description","Date"};
        capitalModel = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = new JTable(capitalModel);
        table.setBackground(Theme.CARD); table.setForeground(Theme.TEXT); table.setFont(Theme.FONT_BODY);
        table.setRowHeight(26); table.setGridColor(Theme.BORDER); table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(Theme.DARK); table.getTableHeader().setForeground(Theme.MUTED);
        table.getTableHeader().setFont(new Font("Segoe UI",Font.PLAIN,11));
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        midRow.add(formCard); midRow.add(tableCard);
        content.add(midRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null); scroll.setBackground(Theme.BLACK); scroll.getViewport().setBackground(Theme.BLACK);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void saveCapital() {
        try {
            double amount = Double.parseDouble(txtAmount.getText().trim());
            String desc   = txtDesc.getText().trim();
            String type   = cmbType.getSelectedIndex()==0 ? "ADD" : "DEDUCT";
            String wallet = (String) cmbWallet.getSelectedItem(); // Get selected wallet
            
            if (desc.isEmpty()) { lblMsg.setForeground(Theme.DANGER); lblMsg.setText("Enter description."); return; }
            
            // Get balance for the SPECIFIC wallet selected
            double bal    = LoadTransactionDAO.getWalletBalance(wallet);
            double newBal = type.equals("ADD") ? bal + amount : bal - amount;
            
            // Call the NEW 6-parameter version of addCapital we added to the DAO
            if (LoadTransactionDAO.addCapital(desc, amount, type, wallet, newBal, SessionManager.getInstance().getUserId())) {
                lblMsg.setForeground(Theme.SUCCESS); lblMsg.setText("  Saved! " + wallet + " updated.");
                txtAmount.setText(""); txtDesc.setText("");
                refresh();
            }
        } catch (NumberFormatException ex) { lblMsg.setForeground(Theme.DANGER); lblMsg.setText("X Enter valid amount."); }
    }

    private void refreshBalance() {
        String wallet = (String) cmbWallet.getSelectedItem();
        if (wallet != null) {
            double bal = LoadTransactionDAO.getWalletBalance(wallet);
            lblCapital.setText(String.format("P%.2f", bal));
        }
    }

    private JLabel addStat(JPanel row, String label, String value, boolean yellow) {
        JPanel card = new JPanel(new BorderLayout(0,6)); card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER,1),BorderFactory.createEmptyBorder(14,14,14,14)));
        JLabel lbl = new JLabel(label.toUpperCase()); lbl.setFont(new Font("Segoe UI",Font.PLAIN,10)); lbl.setForeground(Theme.MUTED);
        JLabel val = new JLabel(value); val.setFont(Theme.FONT_NUM_SM); val.setForeground(yellow?Theme.YELLOW:Theme.TEXT);
        card.add(lbl, BorderLayout.NORTH); card.add(val, BorderLayout.CENTER); row.add(card); return val;
    }

    private JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0,4)); p.setOpaque(false);
        p.add(Theme.formLabel(label), BorderLayout.NORTH); p.add(comp, BorderLayout.CENTER); return p;
    }

    public void refresh() {
        lblProfitToday.setText(String.format("P%.2f", LoadTransactionDAO.getProfitToday()));
        lblProfitMonth.setText(String.format("P%.2f", LoadTransactionDAO.getProfitThisMonth()));
        lblProfitAll.setText(String.format("P%.2f",   LoadTransactionDAO.getProfitAllTime()));
        
        refreshBalance(); // Refresh the dynamic wallet balance
        
        capitalModel.setRowCount(0);
        for (Object[] row : LoadTransactionDAO.getCapitalLog()) capitalModel.addRow(row);
    }
}