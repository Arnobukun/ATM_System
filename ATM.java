import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

class Account {
    private String AccountNumber;
    private String pin;
    private double balance;

    public Account(String AccountNumber, String pin, double balance) {
        this.AccountNumber = AccountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber()  { return AccountNumber; }
    public double getBalance()        { return balance; }
    public String getPin()            { return pin; }


    public boolean deposit(double amount) {
        if (amount > 0) { balance += amount; return true; }
        return false;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) { balance -= amount; return true; }
        return false;
    }
}

class atmGui extends JFrame implements ActionListener {

    private JTextField     accountField;
    private JTextField     amountField;
    private JPasswordField pinField;
    private JTextArea      outputArea;

    private JButton loginButton, depositButton, withdrawButton, balanceButton, logoutButton, deleteButton, createButton;

    private ArrayList<Account> accounts;
    private Account   account;

    private static String FILE_NAME = "accounts.txt";

    public atmGui(ArrayList<Account> acc) {
        accounts = acc;
        
        setTitle("ATM");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
         
        
        JPanel topPanel = new JPanel(new GridLayout(3, 2, 5, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Account Number:"));
        accountField = new JTextField();
        topPanel.add(accountField);
        
        topPanel.add(new JLabel("PIN:"));
        pinField = new JPasswordField();
        topPanel.add(pinField);
        
        topPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        topPanel.add(amountField);
        
        add(topPanel, BorderLayout.NORTH);
        
     
        JPanel leftPanel = new JPanel(new GridLayout(7, 1, 10, 10));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        loginButton = new JButton("Login");
        loginButton.addActionListener(this);
        leftPanel.add(loginButton);
        
        logoutButton = new JButton("Logout");
        logoutButton.addActionListener(this);
        leftPanel.add(logoutButton);
        
        createButton = new JButton("Create Account");
        createButton.addActionListener(this);
        leftPanel.add(createButton);
        
        depositButton = new JButton("Deposit");
        depositButton.addActionListener(this);
        leftPanel.add(depositButton);
        
        withdrawButton = new JButton("Withdraw");
        withdrawButton.addActionListener(this);
        leftPanel.add(withdrawButton);
        
        balanceButton = new JButton("Check Balance");
        balanceButton.addActionListener(this);
        leftPanel.add(balanceButton);
        
        deleteButton = new JButton("Delete Account");
        deleteButton.addActionListener(this);
        leftPanel.add(deleteButton);
        
        add(leftPanel, BorderLayout.WEST);
        
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        add(scroll, BorderLayout.CENTER);
        
        setVisible(true);
    }
    

    private void saveAccounts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Account a : accounts) {
                if (a != null) {
                    writer.write(a.getAccountNumber() + "," + a.getPin() + "," + a.getBalance());
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            outputArea.append("\n[Error] Could not save accounts: " + ex.getMessage());
        }
    }

    public static ArrayList<Account> loadAccounts() {
        ArrayList<Account> loaded = new ArrayList<>();
        File file = new File(FILE_NAME);
        
        if (!file.exists()) return loaded;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    loaded.add(new Account(parts[0], parts[1], Double.parseDouble(parts[2])));
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error loading accounts: " + ex.getMessage());
        }
        return loaded;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if      (command.equals("Login"))          Login();
        else if (command.equals("Logout"))         Logout();
        else if (command.equals("Deposit"))        Deposit();
        else if (command.equals("Withdraw"))       Withdraw();
        else if (command.equals("Check Balance"))  Balance();
        else if (command.equals("Delete Account")) Delete();
        else if (command.equals("Create Account")) CreateAccount();
    }

    private void CreateAccount() {
        JPasswordField pinInput = new JPasswordField();
        Object[] message = {
            "Create a new account\n\n",
            "Enter PIN:", pinInput
        };
        
        int result = JOptionPane.showConfirmDialog(this, message, 
                    "Create New Account", JOptionPane.OK_CANCEL_OPTION);
        
        if (result != JOptionPane.OK_OPTION) return;
        
        String pin = new String(pinInput.getPassword());
        if (pin.trim().isEmpty()) {
            outputArea.setText("PIN cannot be empty!");
            return;
        }
        
        String depositStr = JOptionPane.showInputDialog(this, 
                            "Enter initial deposit amount:");
        if (depositStr == null) return;
        
        double initialDeposit;
        try {
            initialDeposit = Double.parseDouble(depositStr);
            if (initialDeposit < 0) {
                outputArea.setText("Initial deposit cannot be negative!");
                return;
            }
        } catch (NumberFormatException e) {
            outputArea.setText("Invalid amount! Please enter a valid number.");
            return;
        }
        
        int accountNumber = accounts.size() + 1;
        String accountNumStr = String.valueOf(accountNumber);
        
        Account newAccount = new Account(accountNumStr, pin, initialDeposit);
        accounts.add(newAccount);
        saveAccounts();
        
        outputArea.setText("Account created successfully!\n" +
                          "Account Number: " + accountNumStr + "\n" +
                          "PIN: " + pin + "\n" +
                          "Initial Balance: " + initialDeposit + "\n\n" +
                          "Please login with your new account number and PIN.");
        
        accountField.setText(accountNumStr);
        pinField.setText("");
        amountField.setText("");
    }

    private void Login() {
        String accNum = accountField.getText().trim();
        String pin    = new String(pinField.getPassword());
        account = null;

        for (Account a : accounts) {
            if (a.getAccountNumber().equals(accNum) && a.getPin().equals(pin)) {
                account = a;
                break;
            }
        }
        
        if (account != null) {
            outputArea.setText("Login successful! Welcome, " + account.getAccountNumber());
        } else {
            outputArea.setText("Invalid account number or PIN.");
        }
    }

    private void Logout() {
        account = null;
        accountField.setText("");
        pinField.setText("");
        amountField.setText("");
        outputArea.setText("Logged out successfully.");
    }

    private void Deposit() {
        if (!isLoggedIn()) return;
        try {
            double amount = Double.parseDouble(amountField.getText());
            if (amount <= 0) {
                outputArea.setText("Please enter an amount greater than 0.");
            } else if (account.deposit(amount)) {
                outputArea.setText("Deposit successful!\nNew balance: " + account.getBalance());
                saveAccounts();
            } else {
                outputArea.setText("Invalid deposit amount.");
            }
        } catch (NumberFormatException ex) {
            outputArea.setText("Please enter a valid amount.");
        }
        amountField.setText("");
    }

    private void Withdraw() {
        if (!isLoggedIn()) return;
        try {
            double amount = Double.parseDouble(amountField.getText());
            if (amount <= 0) {
                outputArea.setText("Please enter an amount greater than 0.");
            } else if (account.withdraw(amount)) {
                outputArea.setText("Withdrawal successful!\nNew balance: $" + account.getBalance());
                saveAccounts();
            } else {
                outputArea.setText("Invalid amount or insufficient funds.");
            }
        } catch (NumberFormatException ex) {
            outputArea.setText("Please enter a valid amount.");
        }
        amountField.setText("");
    }

    private void Balance() {
        if (!isLoggedIn()) return;
        outputArea.setText("Account #: " + account.getAccountNumber()
            + "\nBalance: $" + account.getBalance());
    }

    private void Delete() {
        if (!isLoggedIn()) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Permanently delete account " + account.getAccountNumber() + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        accounts.remove(account);
        saveAccounts();

        outputArea.setText("Account " + account.getAccountNumber() + " has been deleted.");
        account = null;
        accountField.setText("");
        pinField.setText("");
        amountField.setText("");
    }

    private boolean isLoggedIn() {
        if (account == null) {
            outputArea.setText("Please log in first.");
            return false;
        }
        return true;
    }
}

public class ATM {
    public static void main(String[] args) {
        ArrayList<Account> accounts = atmGui.loadAccounts();
        
        if (accounts.isEmpty()) {
            JOptionPane.showMessageDialog(null, 
                "Welcome to the ATM System!\n\n" +
                "No existing accounts found.\n" +
                "Click 'Create Account' to get started.",
                "ATM System",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(null, 
                accounts.size() + " account(s) loaded from file.\n" +
                "Use 'Create Account' to add more.",
                "ATM System",
                JOptionPane.INFORMATION_MESSAGE);
        }
        
        new atmGui(accounts);
    }
}