package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class GcashPanel extends JPanel {

    private JComboBox<String> cmbType;
    private JTextField txtName, txtNumber, txtAmount, txtFeeCharged, txtFeeCost, txtNotes, txtFilterDate;
    private JLabel lblProfit, lblStatus, lblTotalTxn, lblTotalFees, lblTotalProfit;
    private DefaultTableModel tableModel;

    public GcashPanel() {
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
        JLabel title = new JLabel("GCash Transactions");
        title.setFont(Theme.FONT_LARGE); title.setForeground(Theme.TEXT);
        JLabel sub = new JLabel("Cash In & Cash Out with Service Fee");
        sub.setFont(Theme.FONT_SMALL); sub.setForeground(Theme.MUTED);
        JPanel titlePanel = new JPanel(new GridLayout(2,1,0,2));
        titlePanel.setOpaque(false); titlePanel.add(title); titlePanel.add(sub);
        topbar.add(titlePanel, BorderLayout.WEST);
        add(topbar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BLACK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));

        // Form
        JPanel formCard = Theme.card();
        formCard.setLayout(new BorderLayout(0,12));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        JPanel formTop = new JPanel(new BorderLayout()); formTop.setOpaque(false);
        formTop.add(Theme.sectionTitle("  Record GCash Transaction"), BorderLayout.NORTH);
        JLabel fs = new JLabel("Profit = Fee Charged minus Actual Fee Cost");
        fs.setFont(Theme.FONT_SMALL); fs.setForeground(Theme.MUTED);
        formTop.add(fs, BorderLayout.SOUTH);

        JPanel fields = new JPanel(new GridLayout(2,4,12,10));
        fields.setOpaque(false);

        cmbType      = Theme.comboBox(new String[]{"CASH_IN","CASH_OUT"});
        txtName      = Theme.textField("Customer name");
        txtNumber    = Theme.textField("09XXXXXXXXX");
        txtAmount    = Theme.textField("e.g. 500");
        txtFeeCharged = Theme.textField("e.g. 10");
        txtFeeCost   = Theme.textField("e.g. 5");
        txtNotes     = Theme.textField("Optional notes");
        lblProfit    = new JLabel("P0.00");
        lblProfit.setFont(new Font("Segoe UI",Font.BOLD,20)); lblProfit.setForeground(Theme.SUCCESS);

        fields.add(labeled("Type",              cmbType));
        fields.add(labeled("Customer Name",     txtName));
        fields.add(labeled("GCash Number",      txtNumber));
        fields.add(labeled("Amount (P)",        txtAmount));
        fields.add(labeled("Fee Charged (P)",   txtFeeCharged));
        fields.add(labeled("Fee Cost (P)",      txtFeeCost));
        fields.add(labeled("Notes (optional)",  txtNotes));
        fields.add(labeled("Profit Preview",    lblProfit));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
        btnRow.setOpaque(false);
        JButton btnSave  = Theme.btnPrimary("  Save Transaction");
        JButton btnClear = Theme.btnOutline("Clear");
        lblStatus = new JLabel(" ");
        lblStatus.setFont(Theme.FONT_SMALL);
        btnRow.add(btnSave); btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(btnClear); btnRow.add(Box.createHorizontalStrut(16)); btnRow.add(lblStatus);

        formCard.add(formTop, BorderLayout.NORTH);
        formCard.add(fields,  BorderLayout.CENTER);
        formCard.add(btnRow,  BorderLayout.SOUTH);
        content.add(formCard);
        content.add(Box.createVerticalStrut(14));

        // Filter
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        filterRow.setOpaque(false);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        txtFilterDate = Theme.textField("YYYY-MM-DD");
        txtFilterDate.setPreferredSize(new Dimension(140,36));
        JButton btnFilter = Theme.btnOutline("  Filter");
        JButton btnClearF = Theme.btnOutline("X Clear");
        lblTotalTxn    = new JLabel("0");
        lblTotalFees   = new JLabel("P0.00");
        lblTotalProfit = new JLabel("P0.00");
        filterRow.add(new JLabel("Date:") {{ setForeground(Theme.MUTED); setFont(Theme.FONT_SMALL); }});
        filterRow.add(txtFilterDate); filterRow.add(btnFilter); filterRow.add(btnClearF);
        filterRow.add(Box.createHorizontalStrut(16));
        filterRow.add(miniStat("Transactions", lblTotalTxn));
        filterRow.add(Box.createHorizontalStrut(8));
        filterRow.add(miniStat("Total Fees",   lblTotalFees));
        filterRow.add(Box.createHorizontalStrut(8));
        filterRow.add(miniStat("Total Profit", lblTotalProfit));
        content.add(filterRow);
        content.add(Box.createVerticalStrut(12));

        // Table
        JPanel tableCard = Theme.card();
        tableCard.setLayout(new BorderLayout(0,10));
        tableCard.add(Theme.sectionTitle("GCash Transaction History"), BorderLayout.NORTH);
        String[] cols = {"#","Type","Customer","GCash Number","Amount","Fee Charged","Fee Cost","Profit","Notes","Date"};
        tableModel = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = buildTable(tableModel);
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(tableCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null); scroll.setBackground(Theme.BLACK); scroll.getViewport().setBackground(Theme.BLACK);
        add(scroll, BorderLayout.CENTER);

        java.awt.event.KeyAdapter calc = new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                try {
                    double charged = Double.parseDouble(txtFeeCharged.getText().trim());
                    double cost    = Double.parseDouble(txtFeeCost.getText().trim());
                    double p = charged - cost;
                    lblProfit.setText(String.format("P%.2f", p));
                    lblProfit.setForeground(p >= 0 ? Theme.SUCCESS : Theme.DANGER);
                } catch (NumberFormatException ex) { lblProfit.setText("P0.00"); lblProfit.setForeground(Theme.SUCCESS); }
            }
        };
        txtFeeCharged.addKeyListener(calc); txtFeeCost.addKeyListener(calc);

        btnSave.addActionListener(e  -> saveTransaction());
        btnClear.addActionListener(e -> clearForm());
        btnFilter.addActionListener(e -> loadTransactions());
        btnClearF.addActionListener(e -> { txtFilterDate.setText(""); loadTransactions(); });

        refresh();
    }

    private void saveTransaction() {
        String number = txtNumber.getText().trim();
        if (number.isEmpty()) { lblStatus.setForeground(Theme.DANGER); lblStatus.setText("Enter GCash number."); return; }
        try {
            double amount     = Double.parseDouble(txtAmount.getText().trim());
            double feeCharged = txtFeeCharged.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtFeeCharged.getText().trim());
            double feeCost    = txtFeeCost.getText().trim().isEmpty()    ? 0 : Double.parseDouble(txtFeeCost.getText().trim());
            if (LoadTransactionDAO.addGcashTransaction(
                    (String)cmbType.getSelectedItem(), txtName.getText().trim(),
                    number, amount, feeCharged, feeCost, txtNotes.getText().trim(),
                    SessionManager.getInstance().getUserId())) {
                lblStatus.setForeground(Theme.SUCCESS); lblStatus.setText("  GCash transaction saved!");
                double bal = LoadTransactionDAO.getWalletBalance("GCASH");
                double thr = LoadTransactionDAO.getAlertThreshold("GCASH");
                Theme.checkLowBalance(this, "GCASH", bal, thr);
                clearForm(); loadTransactions();
            } else { lblStatus.setForeground(Theme.DANGER); lblStatus.setText("X Failed to save."); }
        } catch (NumberFormatException ex) { lblStatus.setForeground(Theme.DANGER); lblStatus.setText("X Enter valid amounts."); }
    }

    private void clearForm() {
        txtName.setText(""); txtNumber.setText(""); txtAmount.setText("");
        txtFeeCharged.setText(""); txtFeeCost.setText(""); txtNotes.setText("");
        cmbType.setSelectedIndex(0); lblProfit.setText("P0.00");
    }

    private void loadTransactions() {
        String date = txtFilterDate.getText().trim();
        List<Object[]> list = LoadTransactionDAO.getGcashTransactions(date);
        tableModel.setRowCount(0);
        for (Object[] row : list) tableModel.addRow(row);
        double[] totals = LoadTransactionDAO.getGcashTotals(date);
        lblTotalTxn.setText(String.valueOf((int)totals[0]));
        lblTotalFees.setText(String.format("P%.2f", totals[1]));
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
        t.setSelectionBackground(new Color(245,197,24,30)); t.setSelectionForeground(Theme.TEXT);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(Theme.DARK); t.getTableHeader().setForeground(Theme.MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI",Font.PLAIN,11));
        t.setIntercellSpacing(new Dimension(0,0));
        // Type column color
        t.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                String v = val!=null?val.toString():"";
                setForeground(v.equals("CASH_IN")?Theme.SUCCESS:Theme.DANGER);
                setBackground(sel?new Color(245,197,24,30):Theme.CARD); return this;
            }
        });
        // Profit column green
        t.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setForeground(Theme.SUCCESS); setBackground(sel?new Color(245,197,24,30):Theme.CARD); return this;
            }
        });
        return t;
    }
}
