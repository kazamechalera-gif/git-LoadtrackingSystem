package com.loadtrackpro.ui;

import com.loadtrackpro.dao.LoadTransactionDAO;
import com.loadtrackpro.util.Theme;
import com.loadtrackpro.util.SessionManager; 
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private JLabel lblProfitToday, lblSalesToday, lblProfitMonth, lblBalance, lblProfitAll, lblGcashToday;
    private DefaultTableModel recentModel;
    private JPanel networkPanel;

    public DashboardPanel() {
        setBackground(Theme.BLACK);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        // Topbar
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Theme.DARK);
        topbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(16,24,16,24)));
        JLabel title = new JLabel("Dashboard");
        title.setFont(Theme.FONT_LARGE); title.setForeground(Theme.TEXT);
        JLabel date = new JLabel("  " + java.time.LocalDate.now().toString());
        date.setFont(Theme.FONT_SMALL); date.setForeground(Theme.MUTED);
        topbar.add(title, BorderLayout.WEST); topbar.add(date, BorderLayout.EAST);
        add(topbar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(Theme.BLACK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        // Stat cards
        int gridCols = SessionManager.getInstance().hasPlatform("GCASH") ? 6 : 5;
        JPanel statsRow = new JPanel(new GridLayout(1, gridCols, 12, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        lblProfitToday = addStatCard(statsRow, "Today's Profit",   "P0.00", true);
        lblSalesToday  = addStatCard(statsRow, "Today's Sales",    "P0.00", false);
        lblProfitMonth = addStatCard(statsRow, "Month Profit",     "P0.00", true);
        
        // Changed title to "Wallet Balance" so it fits any platform
        lblBalance     = addStatCard(statsRow, "Wallet Balance", "P0.00", false);
        
        lblProfitAll   = addStatCard(statsRow, "All-Time Profit",  "P0.00", true);

        if (SessionManager.getInstance().hasPlatform("GCASH")) {
            lblGcashToday = addStatCard(statsRow, "GCash Profit", "P0.00", true);
        } else {
            lblGcashToday = new JLabel(); 
        }
        
        content.add(statsRow);
        content.add(Box.createVerticalStrut(18));

        // Middle row
        JPanel midRow = new JPanel(new GridLayout(1,2,14,0));
        midRow.setOpaque(false);
        midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        // Recent transactions
        JPanel recentCard = Theme.card();
        recentCard.setLayout(new BorderLayout(0,10));
        recentCard.add(Theme.sectionTitle("Recent Transactions"), BorderLayout.NORTH);
        
        String[] columnNames = {"#","Number","Network","Wallet","Sold","Cost","Profit","Status","Date"};
        recentModel = new DefaultTableModel(columnNames, 0) { 
            @Override public boolean isCellEditable(int r,int c){return false;} 
        };
        
        JTable recentTable = buildTable(recentModel);
        recentCard.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        // Network breakdown
        JPanel netCard = Theme.card();
        netCard.setLayout(new BorderLayout(0,10));
        netCard.add(Theme.sectionTitle("Today by Network"), BorderLayout.NORTH);
        networkPanel = new JPanel();
        networkPanel.setOpaque(false);
        networkPanel.setLayout(new BoxLayout(networkPanel, BoxLayout.Y_AXIS));
        JScrollPane netScroll = new JScrollPane(networkPanel);
        netScroll.setBorder(null); netScroll.setOpaque(false); netScroll.getViewport().setOpaque(false);
        netCard.add(netScroll, BorderLayout.CENTER);

        midRow.add(recentCard); midRow.add(netCard);
        content.add(midRow);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null); scroll.setBackground(Theme.BLACK); scroll.getViewport().setBackground(Theme.BLACK);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JLabel addStatCard(JPanel row, String label, String value, boolean yellow) {
        JPanel card = new JPanel(new BorderLayout(0,6));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER,1),
            BorderFactory.createEmptyBorder(14,14,14,14)));
        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(new Font("Segoe UI",Font.PLAIN,10)); lbl.setForeground(Theme.MUTED);
        JLabel val = new JLabel(value);
        val.setFont(Theme.FONT_NUM_SM); val.setForeground(yellow ? Theme.YELLOW : Theme.TEXT);
        card.add(lbl, BorderLayout.NORTH); card.add(val, BorderLayout.CENTER);
        row.add(card); return val;
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(Theme.CARD); t.setForeground(Theme.TEXT); t.setFont(Theme.FONT_BODY);
        t.setRowHeight(26); t.setGridColor(Theme.BORDER);
        t.setSelectionBackground(new Color(245,197,24,30)); t.setSelectionForeground(Theme.TEXT);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(Theme.DARK); t.getTableHeader().setForeground(Theme.MUTED);
        t.getTableHeader().setFont(new Font("Segoe UI",Font.PLAIN,11));
        t.setIntercellSpacing(new Dimension(0,0));
        
        t.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setForeground(Theme.SUCCESS); setBackground(sel?new Color(245,197,24,30):Theme.CARD); return this;
            }
        });
        
        t.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                String v = val!=null?val.toString():"";
                setForeground(v.equals("Paid")?Theme.SUCCESS:Theme.DANGER);
                setBackground(sel?new Color(245,197,24,30):Theme.CARD); return this;
            }
        });
        return t;
    }

    public void refresh() {
        SwingWorker<Void,Void> w = new SwingWorker<>() {
            double profitToday, salesToday, gcashToday, profitMonth, balance, profitAll;
            List<Object[]> recent, networks;
            
            // Get current wallet from Session
            String activeWallet = SessionManager.getInstance().getCurrentWallet();

            @Override protected Void doInBackground() {
                profitToday = LoadTransactionDAO.getProfitToday();
                salesToday  = LoadTransactionDAO.getSalesToday();
                gcashToday  = LoadTransactionDAO.getGcashProfitToday();
                profitMonth = LoadTransactionDAO.getProfitThisMonth();
                
                // FIXED: Now uses the wallet selected in the sidebar
                balance     = LoadTransactionDAO.getWalletBalance(activeWallet);
                
                profitAll   = LoadTransactionDAO.getProfitAllTime();
                recent      = LoadTransactionDAO.getRecentTransactions(8);
                networks    = LoadTransactionDAO.getNetworkBreakdownToday();
                return null;
            }

            @Override protected void done() {
                lblProfitToday.setText(String.format("P%.2f", profitToday));
                lblSalesToday.setText(String.format("P%.2f", salesToday));
                lblGcashToday.setText(String.format("P%.2f", gcashToday));
                lblProfitMonth.setText(String.format("P%.2f", profitMonth));
                lblBalance.setText(String.format("P%.2f", balance));
                lblProfitAll.setText(String.format("P%.2f", profitAll));

                recentModel.setRowCount(0);
                for (Object[] row : recent) recentModel.addRow(row);

                networkPanel.removeAll();
                if (networks == null || networks.isEmpty()) {
                    JLabel empty = new JLabel("No transactions today yet");
                    empty.setForeground(Theme.MUTED); empty.setFont(Theme.FONT_SMALL);
                    networkPanel.add(empty);
                } else {
                    for (Object[] n : networks) {
                        JPanel row = new JPanel(new BorderLayout());
                        row.setBackground(Theme.DARK);
                        row.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Theme.BORDER,1),
                            BorderFactory.createEmptyBorder(8,12,8,12)));
                        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                        JLabel net = Theme.badge((String)n[0], new Color(245,197,24,30), Theme.YELLOW);
                        JLabel cnt = new JLabel("  " + n[1] + " txn");
                        cnt.setFont(Theme.FONT_SMALL); cnt.setForeground(Theme.MUTED);
                        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
                        left.setOpaque(false); left.add(net); left.add(cnt);
                        JLabel profit = new JLabel(String.format("+P%.2f", (double)n[2]));
                        profit.setFont(Theme.FONT_BODY); profit.setForeground(Theme.SUCCESS);
                        row.add(left, BorderLayout.WEST); row.add(profit, BorderLayout.EAST);
                        networkPanel.add(row); networkPanel.add(Box.createVerticalStrut(4));
                    }
                }
                networkPanel.revalidate(); networkPanel.repaint();
            }
        };
        w.execute();
    }
}