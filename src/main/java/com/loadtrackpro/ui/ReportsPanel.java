package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ReportsPanel extends JPanel {

    private DefaultTableModel monthlyModel, networkModel;
    private JTextField txtMonth;
    private JLabel lblMonthProfit, lblMonthSales, lblMonthTxn;

    public ReportsPanel() {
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
        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(Theme.FONT_LARGE); title.setForeground(Theme.TEXT);
        topbar.add(title, BorderLayout.WEST);
        add(topbar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BLACK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));

        // Month selector
        JPanel selRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        selRow.setOpaque(false); selRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        txtMonth = Theme.textField("YYYY-MM");
        txtMonth.setText(java.time.YearMonth.now().toString());
        txtMonth.setPreferredSize(new Dimension(140,36));
        JButton btnView = Theme.btnPrimary("View Report");
        selRow.add(new JLabel("Month:") {{ setForeground(Theme.MUTED); setFont(Theme.FONT_SMALL); }});
        selRow.add(txtMonth); selRow.add(btnView);
        btnView.addActionListener(e -> refresh());
        content.add(selRow); content.add(Box.createVerticalStrut(14));

        // Stats
        JPanel statsRow = new JPanel(new GridLayout(1,3,14,0));
        statsRow.setOpaque(false); statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));
        lblMonthProfit = addStat(statsRow, "Month Profit",   "P0.00", true);
        lblMonthSales  = addStat(statsRow, "Month Sales",    "P0.00", false);
        lblMonthTxn    = addStat(statsRow, "Transactions",   "0",     false);
        content.add(statsRow); content.add(Box.createVerticalStrut(14));

        // Tables
        JPanel tableRow = new JPanel(new GridLayout(1,2,14,0));
        tableRow.setOpaque(false); tableRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,420));

        JPanel dailyCard = Theme.card();
        dailyCard.setLayout(new BorderLayout(0,10));
        dailyCard.add(Theme.sectionTitle("Daily Breakdown"), BorderLayout.NORTH);
        String[] dailyCols = {"Date","Transactions","Sales","Profit"};
        monthlyModel = new DefaultTableModel(dailyCols,0) { public boolean isCellEditable(int r,int c){return false;} };
        dailyCard.add(new JScrollPane(makeTable(monthlyModel)), BorderLayout.CENTER);

        JPanel netCard = Theme.card();
        netCard.setLayout(new BorderLayout(0,10));
        netCard.add(Theme.sectionTitle("All-Time by Network"), BorderLayout.NORTH);
        String[] netCols = {"Network","Transactions","Total Sales","Total Profit","Avg Profit/Txn"};
        networkModel = new DefaultTableModel(netCols,0) { public boolean isCellEditable(int r,int c){return false;} };
        netCard.add(new JScrollPane(makeTable(networkModel)), BorderLayout.CENTER);

        tableRow.add(dailyCard); tableRow.add(netCard);
        content.add(tableRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null); scroll.setBackground(Theme.BLACK); scroll.getViewport().setBackground(Theme.BLACK);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JLabel addStat(JPanel row, String label, String value, boolean yellow) {
        JPanel card = new JPanel(new BorderLayout(0,6)); card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER,1),BorderFactory.createEmptyBorder(14,14,14,14)));
        JLabel lbl = new JLabel(label.toUpperCase()); lbl.setFont(new Font("Segoe UI",Font.PLAIN,10)); lbl.setForeground(Theme.MUTED);
        JLabel val = new JLabel(value); val.setFont(Theme.FONT_NUM_SM); val.setForeground(yellow?Theme.YELLOW:Theme.TEXT);
        card.add(lbl, BorderLayout.NORTH); card.add(val, BorderLayout.CENTER); row.add(card); return val;
    }

    private JTable makeTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(Theme.CARD); t.setForeground(Theme.TEXT); t.setFont(Theme.FONT_BODY);
        t.setRowHeight(26); t.setGridColor(Theme.BORDER); t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(Theme.DARK); t.getTableHeader().setForeground(Theme.MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI",Font.PLAIN,11));
        t.setIntercellSpacing(new Dimension(0,0));
        return t;
    }

    public void refresh() {
        String month = txtMonth.getText().trim();
        if (month.isEmpty()) month = java.time.YearMonth.now().toString();
        List<Object[]> daily = LoadTransactionDAO.getMonthlyReport(month);
        monthlyModel.setRowCount(0);
        double mProfit=0, mSales=0; int mCnt=0;
        for (Object[] row : daily) {
            monthlyModel.addRow(row);
            try { mCnt   += Integer.parseInt(row[1].toString()); } catch(Exception ignored){}
            try { mSales  += Double.parseDouble(row[2].toString().replace("P","")); } catch(Exception ignored){}
            try { mProfit += Double.parseDouble(row[3].toString().replace("P","")); } catch(Exception ignored){}
        }
        lblMonthProfit.setText(String.format("P%.2f", mProfit));
        lblMonthSales.setText(String.format("P%.2f",  mSales));
        lblMonthTxn.setText(String.valueOf(mCnt));
        networkModel.setRowCount(0);
        for (Object[] row : LoadTransactionDAO.getNetworkAllTime()) networkModel.addRow(row);
    }
}
