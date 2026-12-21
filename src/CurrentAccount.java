
public class CurrentAccount extends Account {

    public CurrentAccount(int accountNo, int customerId, double balance,
                          double interestRate, double minBalance) {
        super(accountNo, customerId, balance, interestRate, minBalance);
    }

    
    @Override
    public double calculateInterest(int years) { 
        return 0; }

    @Override
    public String getAccountType() { 
        return "CURRENT"; }
}
