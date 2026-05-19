import java.io.*;
import java.util.*;

// Custom exceptions for handling banking errors
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}

// Base class for the bank accounts
abstract class BankAccount {
    private final String accountNumber;
    private final String accountHolder;
    protected double balance;
    protected List<String> transactionHistory;

    public BankAccount(String accountNumber, String accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        addTransaction("Account opened with initial balance: Rs" + initialBalance);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return accountHolder; }
    public double getBalance() { return balance; }
    public List<String> getTransactionHistory() { return transactionHistory; }

    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be positive.");
        }
        balance += amount;
        addTransaction("Deposited: Rs" + amount + " | New Balance: Rs" + balance);
    }

    // Handled individually by specific account types
    public abstract void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException;

    protected void addTransaction(String statement) {
        transactionHistory.add(statement);
    }
}

// Savings account implementation with minimum balance rule
class SavingsAccount extends BankAccount {
    private static final double MINIMUM_BALANCE = 1000.0;

    public SavingsAccount(String accountNumber, String accountHolder, double initialBalance) {
        super(accountNumber, accountHolder, initialBalance);
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        if (balance - amount < MINIMUM_BALANCE) {
            throw new InsufficientFundsException("Transaction denied. Must maintain minimum balance of Rs" + MINIMUM_BALANCE);
        }
        balance -= amount;
        addTransaction("Withdrew: Rs" + amount + " | New Balance: Rs" + balance);
    }
}

// Handles backend storage and account management
class BankEngine {
    private final Map<String, BankAccount> accounts = new HashMap<>();
    private final String STORAGE_FILE = "bank_records.txt";

    public BankEngine() {
        loadAccountsFromFile();
    }

    public void createAccount(String name, double initialBalance) {
        String accNum = "ACC" + (1000 + accounts.size() + 1);
        BankAccount newAccount = new SavingsAccount(accNum, name, initialBalance);
        accounts.put(accNum, newAccount);
        System.out.println("\nAccount created successfully!");
        System.out.println("Account Number: " + accNum + " | Holder: " + name);
        saveAccountsToFile();
    }

    public BankAccount getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    // Saves current accounts data to a text file
    public void saveAccountsToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(STORAGE_FILE))) {
            for (BankAccount acc : accounts.values()) {
                writer.println(acc.getAccountNumber() + "," + acc.getAccountHolder() + "," + acc.getBalance());
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    // Loads data back when application starts
    private void loadAccountsFromFile() {
        File file = new File(STORAGE_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 3) {
                    String accNum = data[0];
                    String holder = data[1];
                    double bal = Double.parseDouble(data[2]);
                    accounts.put(accNum, new SavingsAccount(accNum, holder, bal));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }
}

// Main application console UI
public class BankSystem {
    public static void main(String[] args) {
        BankEngine bank = new BankEngine();
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Banking System ===");

        while (true) {
            System.out.println("\n1. Create New Savings Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Check Balance & Print Ledger");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Account Holder Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Initial Deposit (Min Rs.1000): ");
                    double initialDeposit = Double.parseDouble(scanner.nextLine());
                    if (initialDeposit < 1000) {
                        System.out.println("Failed. Initial deposit must be >= Rs. 1000.");
                    } else {
                        bank.createAccount(name, initialDeposit);
                    }
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    String depAcc = scanner.nextLine();
                    BankAccount dAccount = bank.getAccount(depAcc);
                    if (dAccount != null) {
                        System.out.print("Enter Amount to Deposit: Rs");
                        double amount = Double.parseDouble(scanner.nextLine());
                        try {
                            dAccount.deposit(amount);
                            bank.saveAccountsToFile();
                            System.out.println("Deposit Successful!");
                        } catch (InvalidAmountException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 3:
                    System.out.print("Enter Account Number: ");
                    String witAcc = scanner.nextLine();
                    BankAccount wAccount = bank.getAccount(witAcc);
                    if (wAccount != null) {
                        System.out.print("Enter Amount to Withdraw: Rs");
                        double amount = Double.parseDouble(scanner.nextLine());
                        try {
                            wAccount.withdraw(amount);
                            bank.saveAccountsToFile();
                            System.out.println("Withdrawal Successful!");
                        } catch (InsufficientFundsException | InvalidAmountException e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 4:
                    System.out.print("Enter Account Number: ");
                    String checkAcc = scanner.nextLine();
                    BankAccount account = bank.getAccount(checkAcc);
                    if (account != null) {
                        System.out.println("\n--- Account Details ---");
                        System.out.println("Holder: " + account.getAccountHolder());
                        System.out.println("Balance: Rs" + account.getBalance());
                        System.out.println("\nRecent History:");
                        for (String log : account.getTransactionHistory()) {
                            System.out.println(" - " + log);
                        }
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;

                case 5:
                    System.out.println("Exiting application.");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}