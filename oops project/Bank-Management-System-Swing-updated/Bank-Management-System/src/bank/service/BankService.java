package bank.service;

import bank.exception.AccountNotFoundException;
import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;
import bank.model.Account;
import bank.model.CurrentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BankService {
    private static final Path STORAGE_PATH = Paths.get("data", "bank_data.ser");
    public static final long INITIAL_ACCOUNT_NUMBER = 1000000000L; // Smallest 10-digit number
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private long nextAccountNumber = INITIAL_ACCOUNT_NUMBER;

    public BankService() {
        loadFromDisk();
        syncNextAccountNumber();
    }

    private void syncNextAccountNumber() {
        long maxAcc = INITIAL_ACCOUNT_NUMBER - 1;
        for (String accNo : accounts.keySet()) {
            try {
                long parsed = Long.parseLong(accNo.trim());
                if (parsed > maxAcc) {
                    maxAcc = parsed;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        if (maxAcc + 1 > nextAccountNumber) {
            nextAccountNumber = maxAcc + 1;
        }
    }

    public String getNextAccountNumber() {
        while (accounts.containsKey(String.valueOf(nextAccountNumber))) {
            nextAccountNumber++;
        }
        return String.valueOf(nextAccountNumber);
    }

    public boolean hasExistingAccounts() {
        return !accounts.isEmpty();
    }

    public Account createSavingsAccount(String holderName, String phoneNumber, double initialDeposit)
            throws InvalidAmountException {
        String accNo = getNextAccountNumber();
        Account account = new SavingsAccount(accNo, holderName, phoneNumber, initialDeposit);
        accounts.put(account.getAccountNumber(), account);
        nextAccountNumber = Long.parseLong(accNo) + 1;
        saveToDisk();
        return account;
    }

    public Account createCurrentAccount(String holderName, String phoneNumber, double initialDeposit)
            throws InvalidAmountException {
        String accNo = getNextAccountNumber();
        Account account = new CurrentAccount(accNo, holderName, phoneNumber, initialDeposit);
        accounts.put(account.getAccountNumber(), account);
        nextAccountNumber = Long.parseLong(accNo) + 1;
        saveToDisk();
        return account;
    }

    public Account deleteAccount(String accNo, String phoneNumber) throws AccountNotFoundException {
        Account account = getAccount(accNo);
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required to delete an account.");
        }
        String trimmedPhone = phoneNumber.trim();
        if (!trimmedPhone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be a valid 10-digit number.");
        }
        if (!account.getPhoneNumber().equals(trimmedPhone)) {
            throw new IllegalArgumentException("Phone number does not match the registered phone number for account " + account.getAccountNumber() + ".");
        }
        accounts.remove(account.getAccountNumber());
        saveToDisk();
        return account;
    }

    public Account getAccount(String accNo) throws AccountNotFoundException {
        if (accNo == null || accNo.isBlank()) {
            throw new AccountNotFoundException("Account number cannot be blank.");
        }
        Account account = accounts.get(accNo.trim());
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accNo.trim());
        }
        return account;
    }

    public void deposit(String accNo, double amount)
            throws AccountNotFoundException, InvalidAmountException {
        Account account = getAccount(accNo);
        account.deposit(amount);
        saveToDisk();
    }

    public void withdraw(String accNo, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException {
        Account account = getAccount(accNo);
        account.withdraw(amount);
        saveToDisk();
    }

    public void transfer(String fromAccNo, String toAccNo, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException {
        if (fromAccNo == null || fromAccNo.isBlank()) {
            throw new AccountNotFoundException("Source account number cannot be blank.");
        }
        if (toAccNo == null || toAccNo.isBlank()) {
            throw new AccountNotFoundException("Destination account number cannot be blank.");
        }
        if (fromAccNo.trim().equalsIgnoreCase(toAccNo.trim())) {
            throw new InvalidAmountException("Source and destination accounts must be different.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be greater than zero.");
        }

        Account sender = getAccount(fromAccNo);
        Account receiver = getAccount(toAccNo);

        sender.transferOut(amount);
        try {
            receiver.transferIn(amount);
        } catch (InvalidAmountException ex) {
            // Rollback sender debit if receiver deposit fails
            sender.transferIn(amount);
            throw ex;
        }
        saveToDisk();
    }

    public void applyAnnualInterestToAll() {
        for (Account account : accounts.values()) {
            account.applyInterest();
        }
        saveToDisk();
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public List<Transaction> getStatement(String accNo) throws AccountNotFoundException {
        return getAccount(accNo).getTransactions();
    }

    private void saveToDisk() {
        try {
            if (STORAGE_PATH.getParent() != null) {
                Files.createDirectories(STORAGE_PATH.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(STORAGE_PATH))) {
                out.writeObject(accounts);
                out.writeLong(nextAccountNumber);
            }
        } catch (IOException ex) {
            System.out.println("Warning: Could not save bank data: " + ex.getMessage());
        }
    }

    private void loadFromDisk() {
        if (!Files.exists(STORAGE_PATH)) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(STORAGE_PATH))) {
            Object loaded = in.readObject();
            if (loaded instanceof Map<?, ?> map) {
                accounts.clear();
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (entry.getKey() instanceof String key && entry.getValue() instanceof Account acc) {
                        accounts.put(key, acc);
                    }
                }
            }
            try {
                long savedNext = in.readLong();
                if (savedNext >= INITIAL_ACCOUNT_NUMBER) {
                    nextAccountNumber = savedNext;
                }
            } catch (IOException ignored) {
            }
        } catch (IOException | ClassNotFoundException ex) {
            System.out.println("Warning: Could not load saved bank data: " + ex.getMessage());
        }
    }
}
