import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class Bank {

    // ---------- Customer ----------
    public int createCustomer(Customer c) throws SQLException {
        String sql = "INSERT INTO customers (name, phone, email) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            c.setCustomerId(keys.getInt(1));
            return c.getCustomerId();
        }
    }

    // ---------- Account creation (now with branch) ----------
    public int createAccount(int customerId, int branchId, String type, double openingBalance)
            throws SQLException {
        String sql = "INSERT INTO accounts (customer_id, branch_id, account_type, balance) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Minimum opening amount comes from the account_types table
            double minBal = getMinBalanceForType(con, type);
            double required = Math.max(minBal, 0);
            if (openingBalance < required) {
                throw new IllegalArgumentException(
                    type + " account needs at least " + required + " to open.");
            }

            ps.setInt(1, customerId);
            ps.setInt(2, branchId);
            ps.setString(3, type);
            ps.setDouble(4, openingBalance);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int accNo = keys.getInt(1);
            if (openingBalance > 0) {
                saveTransaction(con, accNo, "OPENING", openingBalance);
            }
            return accNo;
        } catch (SQLIntegrityConstraintViolationException e) {
            // foreign key failed: customer or branch does not exist
            throw new IllegalArgumentException("Customer ID or Branch ID does not exist.");
        }
    }

    private double getMinBalanceForType(Connection con, String type) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT min_balance FROM account_types WHERE type_name = ?")) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new IllegalArgumentException("Unknown account type: " + type);
            }
            return rs.getDouble("min_balance");
        }
    }

    // ---------- Load an account from DB ----------
    // JOINs accounts with account_types to get the rules.
    // Returns the parent type "Account" but the object is really Savings or Current (POLYMORPHISM)
    private Account loadAccount(Connection con, int accNo) throws SQLException {
        String sql = "SELECT a.customer_id, a.balance, a.account_type, t.interest_rate, t.min_balance "
                   + "FROM accounts a JOIN account_types t ON a.account_type = t.type_name "
                   + "WHERE a.account_no = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                throw new IllegalArgumentException("Account " + accNo + " not found.");
            }
            int customerId = rs.getInt("customer_id");
            double balance = rs.getDouble("balance");
            double rate = rs.getDouble("interest_rate");
            double minBal = rs.getDouble("min_balance");
            if (rs.getString("account_type").equals("SAVINGS")) {
                return new SavingsAccount(accNo, customerId, balance, rate, minBal);
            }
            return new CurrentAccount(accNo, customerId, balance, rate, minBal);
        }
    }

    private void updateBalance(Connection con, Account acc) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE accounts SET balance = ? WHERE account_no = ?")) {
            ps.setDouble(1, acc.getBalance());
            ps.setInt(2, acc.getAccountNo());
            ps.executeUpdate();
        }
    }

    private void saveTransaction(Connection con, int accNo, String type, double amount) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO transactions (account_no, txn_type, amount) VALUES (?, ?, ?)")) {
            ps.setInt(1, accNo);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        }
    }

    // ---------- Deposit ----------
    public void deposit(int accNo, double amount) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            Account acc = loadAccount(con, accNo);
            acc.deposit(amount);
            updateBalance(con, acc);
            saveTransaction(con, accNo, "DEPOSIT", amount);
        }
    }

    // ---------- Withdraw ----------
    public void withdraw(int accNo, double amount) throws SQLException, InsufficientFundsException {
        try (Connection con = DBConnection.getConnection()) {
            Account acc = loadAccount(con, accNo);
            acc.withdraw(amount);
            updateBalance(con, acc);
            saveTransaction(con, accNo, "WITHDRAW", amount);
        }
    }

    // ---------- Transfer ----------
    // Uses a DB transaction: either BOTH updates happen or NONE (rollback).
    public void transfer(int fromNo, int toNo, double amount)
            throws SQLException, InsufficientFundsException {
        if (fromNo == toNo) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);              // start transaction
            try {
                Account from = loadAccount(con, fromNo);
                Account to = loadAccount(con, toNo);
                from.withdraw(amount);
                to.deposit(amount);
                updateBalance(con, from);
                updateBalance(con, to);
                saveTransaction(con, fromNo, "TRANSFER_OUT", amount);
                saveTransaction(con, toNo, "TRANSFER_IN", amount);
                con.commit();                      // save everything
            } catch (SQLException | InsufficientFundsException | IllegalArgumentException e) {
                con.rollback();                    // undo everything
                throw e;
            }
        }
    }

    // ---------- Balance ----------
    public double getBalance(int accNo) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return loadAccount(con, accNo).getBalance();
        }
    }

    // ---------- Interest ----------
    public double calculateInterest(int accNo, int years) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            Account acc = loadAccount(con, accNo);
            return acc.calculateInterest(years);
        }
    }

    // ---------- Transaction history ----------
    public List<Transaction> getTransactions(int accNo) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_no = ? ORDER BY txn_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accNo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(rs.getInt("txn_id"), rs.getInt("account_no"),
                        rs.getString("txn_type"), rs.getDouble("amount"), rs.getTimestamp("txn_date")));
            }
        }
        return list;
    }

    // ---------- Branches ----------
    public List<String> getBranches() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM branches ORDER BY branch_id")) {
            while (rs.next()) {
                list.add(String.format("%-3d | %-12s | %-10s | %s", rs.getInt("branch_id"),
                        rs.getString("branch_name"), rs.getString("city"), rs.getString("ifsc_code")));
            }
        }
        return list;
    }

    // ---------- Employees (JOIN with branches) ----------
    public List<String> getEmployees() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.name, e.role, b.branch_name "
                   + "FROM employees e JOIN branches b ON e.branch_id = b.branch_id "
                   + "ORDER BY e.emp_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(String.format("%-3d | %-15s | %-10s | %s", rs.getInt("emp_id"),
                        rs.getString("name"), rs.getString("role"), rs.getString("branch_name")));
            }
        }
        return list;
    }

    // ---------- Account types ----------
    public List<String> getAccountTypes() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM account_types")) {
            while (rs.next()) {
                list.add(String.format("%-8s | interest %.1f%% | min balance %.0f",
                        rs.getString("type_name"), rs.getDouble("interest_rate"),
                        rs.getDouble("min_balance")));
            }
        }
        return list;
    }
}
