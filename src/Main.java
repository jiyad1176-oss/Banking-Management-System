import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static Bank bank = new Bank();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== BANKING MANAGEMENT SYSTEM =====");
            System.out.println(" 1. Create Customer");
            System.out.println(" 2. Open Account");
            System.out.println(" 3. Deposit");
            System.out.println(" 4. Withdraw");
            System.out.println(" 5. Transfer");
            System.out.println(" 6. Check Balance");
            System.out.println(" 7. Calculate Interest");
            System.out.println(" 8. Transaction History");
            System.out.println(" 9. View Branches");
            System.out.println("10. View Employees");
            System.out.println("11. View Account Types");
            System.out.println("12. Exit");
            int choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1: createCustomer(); 
                    break;
                    case 2: openAccount(); 
                    break;
                    case 3:
                        bank.deposit(readInt("Account no: "), readDouble("Amount: "));
                        System.out.println("Deposit successful.");
                        break;
                    case 4:
                        bank.withdraw(readInt("Account no: "), readDouble("Amount: "));
                        System.out.println("Withdrawal successful.");
                        break;
                    case 5:
                        bank.transfer(readInt("From account: "), readInt("To account: "),
                                readDouble("Amount: "));
                        System.out.println("Transfer successful.");
                        break;
                    case 6:
                        System.out.println("Balance: " + bank.getBalance(readInt("Account no: ")));
                        break;
                    case 7:
                        int acc = readInt("Account no: ");
                        int years = readInt("Number of years: ");
                        System.out.println("Interest: " + bank.calculateInterest(acc, years));
                        break;
                    case 8: showHistory();
                     break;
                    case 9:
                        System.out.println("ID   | Branch       | City       | IFSC");
                        printList(bank.getBranches());
                        break;
                    case 10:
                        System.out.println("ID   | Name            | Role       | Branch");
                        printList(bank.getEmployees());
                        break;
                    case 11:
                        printList(bank.getAccountTypes());
                        break;
                    case 12:
                        System.out.println("Thank you for banking with us!");
                        return;
                    default:
                        System.out.println("Invalid choice. Try 1-12.");
                }
            } catch (InsufficientFundsException e) {
                System.out.println("Not allowed: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    static void createCustomer() throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        int id = bank.createCustomer(new Customer(name, phone, email));
        System.out.println("Customer created. Your Customer ID is " + id);
    }

    static void openAccount() throws SQLException {
        int customerId = readInt("Customer ID: ");

        
        System.out.println("\nAvailable branches:");
        System.out.println("ID  | Branch       | City       | IFSC");
        printList(bank.getBranches());
        int branchId = readInt("Choose Branch ID: ");

        System.out.print("Account type (1 = Savings, 2 = Current): ");
        String type = sc.nextLine().trim().equals("1") ? "SAVINGS" : "CURRENT";
        double opening = readDouble("Opening balance: ");

        int accNo = bank.createAccount(customerId, branchId, type, opening);
        System.out.println(type + " account created. Account number: " + accNo);
    }

    static void showHistory() throws SQLException {
        List<Transaction> list = bank.getTransactions(readInt("Account no: "));
        if (list.isEmpty()) {
            System.out.println("No transactions found.");
        }
        for (Transaction t : list) {
            System.out.println(t);
        }
    }

    static void printList(List<String> lines) {
        if (lines.isEmpty()) {
            System.out.println("(nothing found)");
        }
        for (String line : lines) {
            System.out.println(line);
        }
    }

    // Safe number reading: typing letters will not crash the program
    static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    static double readDouble(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
