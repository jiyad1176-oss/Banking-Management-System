import java.sql.Timestamp;

// Holds one row of the transactions table (one bank statement line).
public class Transaction {
    private int txnId;
    private int accountNo;
    private String type;
    private double amount;
    private Timestamp date;

    public Transaction(int txnId, int accountNo, String type, double amount, Timestamp date) {
        this.txnId = txnId;
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    // Getters: let other classes read the values (also removes the "field not used" warning)
    public int getTxnId()       { return txnId; }
    public int getAccountNo()   { return accountNo; }
    public String getType()     { return type; }
    public double getAmount()   { return amount; }
    public Timestamp getDate()  { return date; }

    @Override
    public String toString() {
        return String.format("#%-4d | %-12s | %10.2f | %s", txnId, type, amount, date);
    }
}