package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class TransactionsPanel extends JPanel {

    private JComboBox<String> cmbNetwork, cmbPaid, cmbFilterNetwork, cmbPlatform;
    private JTextField txtNumber, txtSelling, txtCost, txtNotes, txtFilterDate;
    private JLabel lblProfit, lblStatus, lblCostLabel;
    private JLabel lblTotalTxn, lblTotalSales, lblTotalProfit;
    private DefaultTableModel tableModel;

    private static final String[] NETWORKS        = {"Globe","Smart","TM","TNT","DITO","Sun","Others"};
    private static final String[] FILTER_NETWORKS = {"All Networks","Globe","Smart","TM","TNT","DITO","Sun","Others"};

    public TransactionsPanel() {
        setBackground(Theme.BLACK);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        // --- TOPBAR ---
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Theme.DARK);
        topbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(16,24,16,24)));
        JLabel title = new JLabel("Load Transactions");
        title.setFont(Theme.FONT_LARGE); title.setForeground(Theme.TEXT);
        topbar.add(title, BorderLayout.WEST);
        add(topbar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BLACK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));

        // --- FORM CARD ---
        JPanel formCard = Theme.card();
        formCard.setLayout(new BorderLayout(0,12));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JPanel formTop = new JPanel(new BorderLayout());
        formTop.setOpaque(false);
        formTop.add(Theme.sectionTitle("  Record New Transaction"), BorderLayout.NORTH);
        JLabel formSub = new JLabel("Select a wallet and enter load details");
        formSub.setFont(Theme.FONT_SMALL); formSub.setForeground(Theme.MUTED);
        formTop.add(formSub, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridLayout(2,4,12,10));
        fields.setOpaque(false);

        // Dynamic Platform Selector
        List<String> activePlatforms = SessionManager.getInstance().getActivePlatforms();
        cmbPlatform = Theme.comboBox(activePlatforms.toArray(new String[0]));
        
        cmbNetwork = Theme.comboBox(NETWORKS);
        cmbPaid    = Theme.comboBox(new String[]{"  Paid","  Not Paid Yet"});
        txtNumber  = Theme.textField("09XXXXXXXXX");
        txtSelling = Theme.textField("e.g. 100");
        txtCost    = Theme.textField("e.g. 97");
        txtNotes   = Theme.textField("Optional notes");
        lblProfit  = new JLabel("P0.00");
        lblProfit.setFont(new Font("Segoe UI",Font.BOLD,20));
        lblProfit.setForeground(Theme.YELLOW);

        // Dynamic Cost Label
        lblCostLabel = Theme.formLabel("Cost Price (P)");
        cmbPlatform.addActionListener(e -> {
            String selected = (String) cmbPlatform.getSelectedItem();
            lblCostLabel.setText(selected + " Cost (P)");
        });

        fields.add(labeled("Platform / Wallet", cmbPlatform));
        fields.add(labeled("Network",           cmbNetwork));
        fields.add(labeled("Customer Number",   txtNumber));
        fields.add(labeled("Selling Price (P)", txtSelling));
        
        // Cost field with dynamic label
        JPanel costWrapper = new JPanel(new BorderLayout(0,4)); costWrapper.setOpaque(false);
        costWrapper.add(lblCostLabel, BorderLayout.NORTH); costWrapper.add(txtCost, BorderLayout.CENTER);
        fields.add(costWrapper);
        
        fields.add(labeled("Payment Status",    cmbPaid));
        fields.add(labeled("Notes (optional)",  txtNotes));
        fields.add(labeled("Estimated Profit",  lblProfit));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        btnRow.setOpaque(false);
        JButton btnSave  = Theme.btnPrimary("  Save Transaction");
        JButton btnClear = Theme.btnOutline("Clear");
        lblStatus = new JLabel(" ");
        lblStatus.setFont(Theme.FONT_SMALL); lblStatus.setForeground(Theme.DANGER);
        btnRow.add(btnSave); btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(btnClear); btnRow.add(Box.createHorizontalStrut(16)); btnRow.add(lblStatus);

        formCard.add(formTop, BorderLayout.NORTH);
        formCard.add(fields,  BorderLayout.CENTER);
        formCard.add(btnRow,  BorderLayout.SOUTH);
        content.add(formCard);
        content.add(Box.createVerticalStrut(14));

        // --- FILTER ROW ---
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        txtFilterDate    = Theme.textField("YYYY-MM-DD");
        txtFilterDate.setPreferredSize(new Dimension(140, 36));
        cmbFilterNetwork = Theme.comboBox(FILTER_NETWORKS);
        cmbFilterNetwork.setPreferredSize(new Dimension(140, 36));
        JButton btnFilter = Theme.btnOutline("  Filter");
        JButton btnClearF = Theme.btnOutline("X Clear");

        lblTotalTxn    = new JLabel("0");
        lblTotalSales  = new JLabel("P0.00");
        lblTotalProfit = new JLabel("P0.00");

        filterRow.add(new JLabel("Date:") {{ setForeground(Theme.MUTED); setFont(Theme.FONT_SMALL); }});
        filterRow.add(txtFilterDate);
        filterRow.add(new JLabel("Network:") {{ setForeground(Theme.MUTED); setFont(Theme.FONT_SMALL); }});
        filterRow.add(cmbFilterNetwork);
        filterRow.add(btnFilter); filterRow.add(btnClearF);
        filterRow.add(Box.createHorizontalStrut(16));
        filterRow.add(miniStat("Transactions", lblTotalTxn));
        filterRow.add(Box.createHorizontalStrut(8));
        filterRow.add(miniStat("Total Sales",  lblTotalSales));
        filterRow.add(Box.createHorizontalStrut(8));
        filterRow.add(miniStat("Total Profit", lblTotalProfit));
        content.add(filterRow);
        content.add(Box.createVerticalStrut(12));

        // --- TABLE CARD ---
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0,10));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(Theme.sectionTitle("Transaction History"), BorderLayout.WEST);
        JLabel hint = new JLabel("Right-click to Edit / Delete / Change Status");
        hint.setFont(Theme.FONT_SMALL); hint.setForeground(Theme.MUTED);
        tableHeader.add(hint, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"#","Number","Network","Wallet","Selling","Cost","Profit","Notes","Status","Date"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = buildTable(tableModel);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(tableCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null); scroll.setBackground(Theme.BLACK); scroll.getViewport().setBackground(Theme.BLACK);
        add(scroll, BorderLayout.CENTER);

        // --- EVENT LISTENERS ---
        java.awt.event.KeyAdapter calc = new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                calculateProfit();
            }
        };
        txtSelling.addKeyListener(calc); txtCost.addKeyListener(calc);

        btnSave.addActionListener(e  -> saveTransaction());
        btnClear.addActionListener(e -> clearForm());
        btnFilter.addActionListener(e -> loadTransactions());
        btnClearF.addActionListener(e -> { txtFilterDate.setText(""); cmbFilterNetwork.setSelectedIndex(0); loadTransactions(); });

        // Initial label setup
        if(cmbPlatform.getItemCount() > 0) {
            lblCostLabel.setText(cmbPlatform.getSelectedItem().toString() + " Cost (P)");
        }

        refresh();
    }

    private void calculateProfit() {
        try {
            double s = Double.parseDouble(txtSelling.getText().trim());
            double c = Double.parseDouble(txtCost.getText().trim());
            double p = s - c;
            lblProfit.setText(String.format("P%.2f", p));
            lblProfit.setForeground(p >= 0 ? Theme.YELLOW : Theme.DANGER);
        } catch (NumberFormatException ex) { 
            lblProfit.setText("P0.00"); lblProfit.setForeground(Theme.YELLOW); 
        }
    }

   private void saveTransaction() {
    String number  = txtNumber.getText().trim();
    String network = (String) cmbNetwork.getSelectedItem();
    String notes   = txtNotes.getText().trim();
    int isPaid     = cmbPaid.getSelectedIndex() == 0 ? 1 : 0;

    try {
        double selling = Double.parseDouble(txtSelling.getText().trim());
        double cost    = Double.parseDouble(txtCost.getText().trim());

        if (number.isEmpty()) {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("Enter customer number.");
            return;
        }

        if (selling <= 0 || cost <= 0) {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("Selling price and cost must be greater than 0.");
            return;
        }

        if (cost > selling) {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("Cost price cannot be greater than selling price.");
            return;
        }

        // ===== BALANCE CHECK =====
        double currentBalance = LoadTransactionDAO.getMaribankBalance();
        if (currentBalance < cost) {
            JOptionPane.showMessageDialog(this,
                "Insufficient Maribank Balance!\n\n" +
                "Current Balance:  P" + String.format("%.2f", currentBalance) + "\n" +
                "Required Cost:    P" + String.format("%.2f", cost) + "\n\n" +
                "Please reload your Maribank wallet first\n" +
                "before recording this transaction.",
                "Insufficient Balance",
                JOptionPane.WARNING_MESSAGE);
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("X Insufficient balance. Please reload Maribank first.");
            return;
        }

        if (LoadTransactionDAO.addTransaction(number, network, "MARIBANK",
                selling, cost, notes, isPaid,
                SessionManager.getInstance().getUserId())) {

            lblStatus.setForeground(Theme.SUCCESS);
            lblStatus.setText("  Transaction saved! Maribank balance updated.");

            // Check low balance after transaction
            double newBal = LoadTransactionDAO.getMaribankBalance();
            double thr    = LoadTransactionDAO.getAlertThreshold("MARIBANK");
            Theme.checkLowBalance(this, "MARIBANK", newBal, thr);

            clearForm();
            loadTransactions();
        } else {
            lblStatus.setForeground(Theme.DANGER);
            lblStatus.setText("X Failed to save. Check console.");
        }

    } catch (NumberFormatException ex) {
        lblStatus.setForeground(Theme.DANGER);
        lblStatus.setText("X Enter valid amounts.");
    }

    }

    private void clearForm() {
        txtNumber.setText(""); txtSelling.setText(""); txtCost.setText(""); txtNotes.setText("");
        cmbNetwork.setSelectedIndex(0); cmbPaid.setSelectedIndex(0); lblProfit.setText("P0.00");
        lblStatus.setText(" ");
    }

    void loadTransactions() {
        String date    = txtFilterDate.getText().trim();
        String network = cmbFilterNetwork.getSelectedIndex()==0 ? "" : (String)cmbFilterNetwork.getSelectedItem();
        List<Object[]> list = LoadTransactionDAO.getTransactions(date, network);
        tableModel.setRowCount(0);
        for (Object[] row : list) tableModel.addRow(row);
        
        double[] totals = LoadTransactionDAO.getTotals(date, network);
        lblTotalTxn.setText(String.valueOf((int)totals[0]));
        lblTotalSales.setText(String.format("P%.2f", totals[1]));
        lblTotalProfit.setText(String.format("P%.2f", totals[2]));
        lblTotalProfit.setForeground(totals[2] >= 0 ? Theme.SUCCESS : Theme.DANGER);
    }

    public void refresh() { loadTransactions(); }

    private JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0,4)); p.setOpaque(false);
        p.add(Theme.formLabel(label), BorderLayout.NORTH); p.add(comp, BorderLayout.CENTER); return p;
    }

    private JPanel miniStat(String label, JLabel val) {
        JPanel p = new JPanel(new BorderLayout(0,2)); p.setBackground(Theme.CARD);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER,1),BorderFactory.createEmptyBorder(6,12,6,12)));
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI",Font.PLAIN,10)); lbl.setForeground(Theme.MUTED);
        val.setFont(Theme.FONT_BODY); val.setForeground(Theme.TEXT);
        p.add(lbl, BorderLayout.NORTH); p.add(val, BorderLayout.CENTER); return p;
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(Theme.CARD); t.setForeground(Theme.TEXT); t.setFont(Theme.FONT_BODY);
        t.setRowHeight(28); t.setGridColor(Theme.BORDER);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(Theme.DARK); t.getTableHeader().setForeground(Theme.MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI",Font.PLAIN,11));
        t.setIntercellSpacing(new Dimension(0,0));

        // Profit Column Renderer
        t.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setForeground(Theme.SUCCESS); 
                setBackground(sel ? new Color(245,197,24,30) : Theme.CARD); 
                return this;
            }
        });

        // Status Column Renderer
        t.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                String v = val != null ? val.toString() : "";
                setForeground(v.equals("Paid") ? Theme.SUCCESS : Theme.DANGER);
                setBackground(sel ? new Color(245,197,24,30) : Theme.CARD); 
                return this;
            }
        });

        return t;
    }
}