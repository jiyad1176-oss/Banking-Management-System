
public class SavingsAccount extends Account {

    public SavingsAccount(int accountNo, int customerId, double balance,
                          double interestRate, double minBalance) {
        super(accountNo, customerId, balance, interestRate, minBalance);
    }

    
    @Override
    public double calculateInterest(int years) {
        return balance * interestRate * years / 100;
    }

    @Override
    public String getAccountType() {
         return "SAVINGS"; }
}
