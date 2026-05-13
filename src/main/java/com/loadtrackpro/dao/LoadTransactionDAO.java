package com.loadtrackpro.dao;

import com.loadtrackpro.db.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;
import java.util.*;


public class LoadTransactionDAO {

  public static boolean authenticate(String username, String password) {
    try (Connection c = DatabaseConnection.getConnection();
         PreparedStatement ps = c.prepareStatement(
            "SELECT password_hash FROM users WHERE username=? AND is_active=1")) {
        
        ps.setString(1, username);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            // Get the password exactly as it is in the database
            String storedPassword = rs.getString("password_hash");
            
            // Debugging lines so you can see exactly what's happening
            System.out.println("[AUTH] Stored in DB: " + storedPassword);
            System.out.println("[AUTH] Entered: " + password);
            
            // Simple string comparison instead of BCrypt
            boolean result = storedPassword.equals(password);
            
            System.out.println("[AUTH] Match result: " + result);
            return result;
        } else {
            System.out.println("[AUTH] No active user found for: " + username);
        }
    } catch (SQLException e) { 
        System.err.println("[DAO] Auth: " + e.getMessage()); 
    }
    return false;
}

public static boolean resetSystemData() {
    // List all tables that should be cleared. 
    // DO NOT include the 'users' table if you want to keep your login account!
    String[] tables = {
        "load_transactions", 
        "capital_history", 
        "wallets",
        "system_settings" // Optional: include this if you want to reset themes/thresholds too
    };

    Connection conn = null;
    try {
        conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false); // Start transaction
        
        try (Statement stmt = conn.createStatement()) {
            // 1. Disable foreign key checks so we can truncate linked tables
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            
            // 2. Loop through and clear tables
            for (String table : tables) {
                stmt.execute("TRUNCATE TABLE " + table);
            }
            
            // 3. Re-enable foreign key checks
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");
            
            conn.commit(); // Save changes
            return true;
        } catch (SQLException ex) {
            if (conn != null) conn.rollback(); // Undo if error occurs
            ex.printStackTrace();
            return false;
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    } finally {
        // Standard cleanup
        try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) {}
    }
}

    public static String[] getUserInfo(String username) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT user_id, full_name, role FROM users WHERE username=? AND is_active=1")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new String[]{
                String.valueOf(rs.getInt("user_id")),
                rs.getString("full_name"),
                rs.getString("role")
            };
        } catch (SQLException e) { System.err.println("[DAO] GetUser: " + e.getMessage()); }
        return null;
    }

    // ===== APP SETTINGS =====
    public static String getSetting(String key) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT setting_value FROM app_settings WHERE setting_key=?")) {
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("setting_value");
        } catch (SQLException e) { System.err.println("[DAO] getSetting: " + e.getMessage()); }
        return null;
    }

    public static boolean saveSetting(String key, String value) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO app_settings (setting_key, setting_value) VALUES (?,?) " +
                "ON DUPLICATE KEY UPDATE setting_value=?, updated_at=NOW()")) {
            ps.setString(1, key); ps.setString(2, value); ps.setString(3, value);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] saveSetting: " + e.getMessage()); return false; }
    }

    public static boolean isFirstLaunch() {
        String val = getSetting("platforms");
        return val == null || val.isEmpty();
    }

    // ===== LOAD TRANSACTIONS =====
    public static boolean addTransaction(String number, String network,
            String walletUsed, double selling, double cost,
            String notes, int isPaid, int userId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO load_transactions (customer_number, network, wallet_used, " +
                "load_amount, cost_price, selling_price, discount_applied, notes, is_paid, served_by) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, number); ps.setString(2, network); ps.setString(3, walletUsed);
            ps.setDouble(4, selling); ps.setDouble(5, cost); ps.setDouble(6, selling);
            ps.setDouble(7, 0.00); ps.setString(8, notes.isEmpty() ? null : notes);
            ps.setInt(9, isPaid); ps.setInt(10, userId);
            boolean saved = ps.executeUpdate() > 0;
            if (saved) deductFromWallet(walletUsed, cost);
            return saved;
        } catch (SQLException e) { System.err.println("[DAO] addTxn: " + e.getMessage()); return false; }
    }

    public static boolean updateTransaction(int txnId, String number, String network,
            String walletUsed, double selling, double cost, String notes, int isPaid) {
        double oldCost = 0; String oldWallet = walletUsed;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT cost_price, wallet_used FROM load_transactions WHERE txn_id=?")) {
            ps.setInt(1, txnId); ResultSet rs = ps.executeQuery();
            if (rs.next()) { oldCost = rs.getDouble("cost_price"); oldWallet = rs.getString("wallet_used"); }
        } catch (SQLException e) { System.err.println("[DAO] getOld: " + e.getMessage()); }

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE load_transactions SET customer_number=?, network=?, wallet_used=?, " +
                "load_amount=?, cost_price=?, selling_price=?, notes=?, is_paid=? WHERE txn_id=?")) {
            ps.setString(1, number); ps.setString(2, network); ps.setString(3, walletUsed);
            ps.setDouble(4, selling); ps.setDouble(5, cost); ps.setDouble(6, selling);
            ps.setString(7, notes.isEmpty() ? null : notes); ps.setInt(8, isPaid); ps.setInt(9, txnId);
            boolean updated = ps.executeUpdate() > 0;
            if (updated) { addToWallet(oldWallet, oldCost); deductFromWallet(walletUsed, cost); }
            return updated;
        } catch (SQLException e) { System.err.println("[DAO] updateTxn: " + e.getMessage()); return false; }
    }

    public static boolean deleteTransaction(int txnId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT cost_price, wallet_used FROM load_transactions WHERE txn_id=?")) {
            ps.setInt(1, txnId); ResultSet rs = ps.executeQuery();
            if (rs.next()) addToWallet(rs.getString("wallet_used"), rs.getDouble("cost_price"));
        } catch (SQLException e) { System.err.println("[DAO] getForDel: " + e.getMessage()); }

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "DELETE FROM load_transactions WHERE txn_id=?")) {
            ps.setInt(1, txnId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] delete: " + e.getMessage()); return false; }
    }

    public static boolean updatePaymentStatus(int txnId, int isPaid) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE load_transactions SET is_paid=? WHERE txn_id=?")) {
            ps.setInt(1, isPaid); ps.setInt(2, txnId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] updateStatus: " + e.getMessage()); return false; }
    }

    public static List<Object[]> getTransactions(String dateFilter, String networkFilter) {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT txn_id, customer_number, network, wallet_used, selling_price, cost_price, " +
            "(selling_price - cost_price) AS profit_calc, notes, is_paid, txn_date " +
            "FROM load_transactions WHERE 1=1");
        if (dateFilter != null && !dateFilter.isEmpty())
            sql.append(" AND DATE(txn_date)='").append(dateFilter).append("'");
        if (networkFilter != null && !networkFilter.isEmpty())
            sql.append(" AND network='").append(networkFilter).append("'");
        sql.append(" ORDER BY txn_date DESC");
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {
            while (rs.next()) {
                String n = rs.getString("notes");
                list.add(new Object[]{
                    "#" + rs.getInt("txn_id"),
                    rs.getString("customer_number"),
                    rs.getString("network"),
                    rs.getString("wallet_used"),
                    String.format("₱%.2f", rs.getDouble("selling_price")),
                    String.format("₱%.2f", rs.getDouble("cost_price")),
                    String.format("+₱%.2f", rs.getDouble("profit_calc")),
                    (n != null && !n.isEmpty()) ? n : "—",
                    rs.getInt("is_paid") == 1 ? "Paid" : "Not Paid",
                    rs.getString("txn_date") != null ? rs.getString("txn_date").substring(0,16) : ""
                });
            }
        } catch (SQLException e) { System.err.println("[DAO] getTxns: " + e.getMessage()); }
        return list;
    }

    public static Object[] getTransactionById(int txnId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT * FROM load_transactions WHERE txn_id=?")) {
            ps.setInt(1, txnId); ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Object[]{
                rs.getInt("txn_id"), rs.getString("customer_number"),
                rs.getString("network"), rs.getString("wallet_used"),
                rs.getDouble("selling_price"), rs.getDouble("cost_price"),
                rs.getString("notes"), rs.getInt("is_paid")
            };
        } catch (SQLException e) { System.err.println("[DAO] getById: " + e.getMessage()); }
        return null;
    }

    public static double[] getTotals(String dateFilter, String networkFilter) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) as cnt, COALESCE(SUM(selling_price),0) as sales, " +
            "COALESCE(SUM(selling_price-cost_price),0) as profit FROM load_transactions WHERE 1=1");
        if (dateFilter != null && !dateFilter.isEmpty())
            sql.append(" AND DATE(txn_date)='").append(dateFilter).append("'");
        if (networkFilter != null && !networkFilter.isEmpty())
            sql.append(" AND network='").append(networkFilter).append("'");
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {
            if (rs.next()) return new double[]{rs.getDouble("cnt"), rs.getDouble("sales"), rs.getDouble("profit")};
        } catch (SQLException e) { System.err.println("[DAO] getTotals: " + e.getMessage()); }
        return new double[]{0,0,0};
    }

    // ===== GCASH =====
    public static boolean addGcashTransaction(String txnType, String customerName,
            String gcashNumber, double amount, double feeCharged,
            double feeCost, String notes, int userId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO gcash_transactions (txn_type, customer_name, gcash_number, " +
                "amount, fee_charged, fee_cost, notes, served_by) VALUES (?,?,?,?,?,?,?,?)")) {
            ps.setString(1, txnType); ps.setString(2, customerName);
            ps.setString(3, gcashNumber); ps.setDouble(4, amount);
            ps.setDouble(5, feeCharged); ps.setDouble(6, feeCost);
            ps.setString(7, notes.isEmpty() ? null : notes); ps.setInt(8, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] addGcash: " + e.getMessage()); return false; }
    }

    public static List<Object[]> getGcashTransactions(String dateFilter) {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT txn_id, txn_type, customer_name, gcash_number, amount, " +
            "fee_charged, fee_cost, profit, notes, txn_date FROM gcash_transactions WHERE 1=1");
        if (dateFilter != null && !dateFilter.isEmpty())
            sql.append(" AND DATE(txn_date)='").append(dateFilter).append("'");
        sql.append(" ORDER BY txn_date DESC");
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {
            while (rs.next()) {
                list.add(new Object[]{
                    "#" + rs.getInt("txn_id"),
                    rs.getString("txn_type"),
                    rs.getString("customer_name"),
                    rs.getString("gcash_number"),
                    String.format("₱%.2f", rs.getDouble("amount")),
                    String.format("₱%.2f", rs.getDouble("fee_charged")),
                    String.format("₱%.2f", rs.getDouble("fee_cost")),
                    String.format("+₱%.2f", rs.getDouble("profit")),
                    rs.getString("notes") != null ? rs.getString("notes") : "—",
                    rs.getString("txn_date") != null ? rs.getString("txn_date").substring(0,16) : ""
                });
            }
        } catch (SQLException e) { System.err.println("[DAO] getGcash: " + e.getMessage()); }
        return list;
    }

    public static double[] getGcashTotals(String dateFilter) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) as cnt, COALESCE(SUM(fee_charged),0) as fees, " +
            "COALESCE(SUM(profit),0) as profit FROM gcash_transactions WHERE 1=1");
        if (dateFilter != null && !dateFilter.isEmpty())
            sql.append(" AND DATE(txn_date)='").append(dateFilter).append("'");
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {
            if (rs.next()) return new double[]{rs.getDouble("cnt"), rs.getDouble("fees"), rs.getDouble("profit")};
        } catch (SQLException e) { System.err.println("[DAO] gcashTotals: " + e.getMessage()); }
        return new double[]{0,0,0};
    }

    // ===== WALLET =====
    public static double getWalletBalance(String walletType) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(current_balance,0) FROM inventory_wallet WHERE wallet_type=? LIMIT 1")) {
            ps.setString(1, walletType); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { System.err.println("[DAO] getWallet: " + e.getMessage()); }
        return 0;
    }

    public static double getMaribankBalance() { return getWalletBalance("MARIBANK"); }

    public static boolean updateWalletBalance(String walletType, double bal, int userId) {
        try (Connection c = DatabaseConnection.getConnection()) {
            PreparedStatement check = c.prepareStatement(
                "SELECT COUNT(*) FROM inventory_wallet WHERE wallet_type=?");
            check.setString(1, walletType);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO inventory_wallet (wallet_type, current_balance, updated_by) VALUES (?,?,?)");
                ins.setString(1, walletType); ins.setDouble(2, bal); ins.setInt(3, userId);
                ins.executeUpdate(); return true;
            }
        } catch (SQLException e) { System.err.println("[DAO] walletCheck: " + e.getMessage()); }

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE inventory_wallet SET current_balance=?, last_updated=NOW(), updated_by=? WHERE wallet_type=?")) {
            ps.setDouble(1, bal); ps.setInt(2, userId); ps.setString(3, walletType);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] updateWallet: " + e.getMessage()); return false; }
    }

    public static boolean updateMaribankBalance(double bal, int userId) {
        return updateWalletBalance("MARIBANK", bal, userId);
    }

    private static void deductFromWallet(String walletType, double amount) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE inventory_wallet SET current_balance=current_balance-?, last_updated=NOW() WHERE wallet_type=?")) {
            ps.setDouble(1, amount); ps.setString(2, walletType); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DAO] deduct: " + e.getMessage()); }
    }

    private static void addToWallet(String walletType, double amount) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE inventory_wallet SET current_balance=current_balance+?, last_updated=NOW() WHERE wallet_type=?")) {
            ps.setDouble(1, amount); ps.setString(2, walletType); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DAO] add: " + e.getMessage()); }
    }

  
    public static boolean addCapital(String desc, double amount, String type, String walletType, double newBal, int userId) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT INTO capital_fund (description, amount, fund_type, balance_after, recorded_by) VALUES (?,?,?,?,?)")) {
            ps.setString(1, desc); ps.setDouble(2, amount); ps.setString(3, type);
            ps.setDouble(4, newBal); ps.setInt(5, userId);
            
            boolean saved = ps.executeUpdate() > 0;
            if (saved) {
                // CHANGE: Instead of hardcoded Maribank, we use the walletType passed from the UI
                double cur = getWalletBalance(walletType);
                double upd = type.equals("ADD") ? cur + amount : cur - amount;
                updateWalletBalance(walletType, upd, userId);
            }
            return saved;
        } catch (SQLException e) { System.err.println("[DAO] addCapital: " + e.getMessage()); return false; }
    }

    public static double getCapitalBalance() {
        return getSingleDouble(
            "SELECT COALESCE(SUM(CASE WHEN fund_type='ADD' THEN amount ELSE -amount END),0) FROM capital_fund");
    }

    public static List<Object[]> getCapitalLog() {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT fund_type, amount, balance_after, description, recorded_at " +
                "FROM capital_fund ORDER BY recorded_at DESC LIMIT 30")) {
            while (rs.next()) {
                String type = rs.getString("fund_type");
                list.add(new Object[]{
                    type.equals("ADD") ? "+ Add" : "- Deduct",
                    String.format("%s₱%.2f", type.equals("ADD")?"+":"-", rs.getDouble("amount")),
                    String.format("₱%.2f", rs.getDouble("balance_after")),
                    rs.getString("description"),
                    rs.getString("recorded_at") != null ? rs.getString("recorded_at").substring(0,16) : ""
                });
            }
        } catch (SQLException e) { System.err.println("[DAO] capitalLog: " + e.getMessage()); }
        return list;
    }

    // ===== ALERTS =====
    public static double getAlertThreshold(String walletType) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT threshold FROM wallet_alerts WHERE wallet_type=? AND is_active=1")) {
            ps.setString(1, walletType); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("threshold");
        } catch (SQLException e) { System.err.println("[DAO] threshold: " + e.getMessage()); }
        return 500;
    }

    public static boolean updateAlertThreshold(String walletType, double threshold) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "UPDATE wallet_alerts SET threshold=? WHERE wallet_type=?")) {
            ps.setDouble(1, threshold); ps.setString(2, walletType); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] updateThreshold: " + e.getMessage()); return false; }
    }

    // ===== DASHBOARD STATS =====
    public static double getProfitToday()     { return getSingleDouble("SELECT COALESCE(SUM(selling_price-cost_price),0) FROM load_transactions WHERE DATE(txn_date)=CURDATE()"); }
    public static double getSalesToday()      { return getSingleDouble("SELECT COALESCE(SUM(selling_price),0) FROM load_transactions WHERE DATE(txn_date)=CURDATE()"); }
    public static double getProfitThisMonth() { return getSingleDouble("SELECT COALESCE(SUM(selling_price-cost_price),0) FROM load_transactions WHERE DATE_FORMAT(txn_date,'%Y-%m')=DATE_FORMAT(NOW(),'%Y-%m')"); }
    public static double getProfitAllTime()   { return getSingleDouble("SELECT COALESCE(SUM(selling_price-cost_price),0) FROM load_transactions"); }
    public static double getGcashProfitToday(){ return getSingleDouble("SELECT COALESCE(SUM(profit),0) FROM gcash_transactions WHERE DATE(txn_date)=CURDATE()"); }

    public static List<Object[]> getRecentTransactions(int limit) {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT txn_id, customer_number, network, wallet_used, selling_price, cost_price, is_paid, txn_date " +
                "FROM load_transactions ORDER BY txn_date DESC LIMIT " + limit)) {
            while (rs.next()) list.add(new Object[]{
                "#" + rs.getInt("txn_id"),
                rs.getString("customer_number"),
                rs.getString("network"),
                rs.getString("wallet_used"),
                String.format("₱%.2f", rs.getDouble("selling_price")),
                String.format("₱%.2f", rs.getDouble("cost_price")),
                String.format("+₱%.2f", rs.getDouble("selling_price") - rs.getDouble("cost_price")),
                rs.getInt("is_paid") == 1 ? "Paid" : "Not Paid",
                rs.getString("txn_date") != null ? rs.getString("txn_date").substring(0,16) : ""
            });
        } catch (SQLException e) { System.err.println("[DAO] getRecent: " + e.getMessage()); }
        return list;
    }

    public static List<Object[]> getNetworkBreakdownToday() {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT network, COUNT(*) as cnt, SUM(selling_price-cost_price) as profit " +
                "FROM load_transactions WHERE DATE(txn_date)=CURDATE() GROUP BY network ORDER BY cnt DESC")) {
            while (rs.next()) list.add(new Object[]{rs.getString("network"), rs.getInt("cnt"), rs.getDouble("profit")});
        } catch (SQLException e) { System.err.println("[DAO] netToday: " + e.getMessage()); }
        return list;
    }

    public static List<Object[]> getMonthlyReport(String month) {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT DATE(txn_date) as d, COUNT(*) as cnt, SUM(selling_price) as sales, " +
                "SUM(selling_price-cost_price) as profit FROM load_transactions " +
                "WHERE DATE_FORMAT(txn_date,'%Y-%m')=? GROUP BY DATE(txn_date) ORDER BY d")) {
            ps.setString(1, month); ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{
                rs.getString("d"), rs.getInt("cnt"),
                String.format("₱%.2f", rs.getDouble("sales")),
                String.format("₱%.2f", rs.getDouble("profit"))
            });
        } catch (SQLException e) { System.err.println("[DAO] monthly: " + e.getMessage()); }
        return list;
    }

    public static List<Object[]> getNetworkAllTime() {
        List<Object[]> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(
                "SELECT network, COUNT(*) as cnt, SUM(selling_price) as sales, " +
                "SUM(selling_price-cost_price) as profit FROM load_transactions GROUP BY network ORDER BY cnt DESC")) {
            while (rs.next()) {
                double p = rs.getDouble("profit"), cnt = rs.getDouble("cnt");
                list.add(new Object[]{
                    rs.getString("network"), (int)cnt,
                    String.format("₱%.2f", rs.getDouble("sales")),
                    String.format("₱%.2f", p),
                    String.format("₱%.2f", cnt>0 ? p/cnt : 0)
                });
            }
        } catch (SQLException e) { System.err.println("[DAO] netAll: " + e.getMessage()); }
        return list;
    }

    private static double getSingleDouble(String sql) {
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { System.err.println("[DAO] single: " + e.getMessage()); }
        return 0;
    }
}
