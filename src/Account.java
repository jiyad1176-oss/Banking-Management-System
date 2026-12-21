
public abstract class Account {

    protected int accountNo;
    protected int customerId;
    protected double balance;
    protected double interestRate;   
    protected double minBalance;     

    public Account(int accountNo, int customerId, double balance,
                   double interestRate, double minBalance) {
        this.accountNo = accountNo;
        this.customerId = customerId;
        this.balance = balance;
        this.interestRate = interestRate;
        this.minBalance = minBalance;
    }

   
    public abstract double calculateInterest(int years);
    public abstract String getAccountType();

    
    public double getMinBalance() {
        return minBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        balance += amount;
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        if (balance - amount < getMinBalance()) {
            throw new InsufficientFundsException(
                "Withdrawal denied. " + getAccountType() + " account limit is " + getMinBalance()
                + ". Current balance: " + balance);
        }
        balance -= amount;
    }

    public int getAccountNo()   { 
        return accountNo; }
    public int getCustomerId()  { 
        return customerId; }
    public double getBalance()  { 
        return balance; }
}
