package bank.model;

import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;

public class SavingsAccount extends Account {
    public static final double MIN_BALANCE = 1000.0;
    public static final double ANNUAL_INTEREST_RATE = 0.04; // 4% p.a.
    public static final double MAX_WITHDRAWAL_LIMIT = 50000.0;
    public static final double MAX_TRANSFER_LIMIT = 100000.0;

    public SavingsAccount(String accountNumber, String holderName, String phoneNumber, double initialDeposit)
            throws InvalidAmountException {
        super(accountNumber, holderName, phoneNumber, initialDeposit);
        if (initialDeposit < MIN_BALANCE) {
            throw new InvalidAmountException(
                    String.format("Savings account requires an initial deposit of at least ₹%.2f.", MIN_BALANCE)
            );
        }
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public double getMaxWithdrawalLimit() {
        return MAX_WITHDRAWAL_LIMIT;
    }

    @Override
    public double getMaxTransferLimit() {
        return MAX_TRANSFER_LIMIT;
    }

    @Override
    protected void performDebit(double amount, Transaction.Type txnType, String defaultNote)
            throws InvalidAmountException, InsufficientFundsException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Transaction amount must be greater than zero.");
        }
        if (balance - amount < MIN_BALANCE) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds. Minimum balance of ₹%.2f must be maintained (available: ₹%.2f).",
                            MIN_BALANCE, Math.max(0.0, balance - MIN_BALANCE))
            );
        }
        balance -= amount;
        recordTransaction(txnType, amount, defaultNote);
    }

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientFundsException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (amount > MAX_WITHDRAWAL_LIMIT) {
            throw new InvalidAmountException(
                    String.format("Withdrawal limit exceeded. Maximum withdrawal amount for Savings account is ₹%.2f.",
                            MAX_WITHDRAWAL_LIMIT)
            );
        }
        performDebit(amount, Transaction.Type.WITHDRAWAL, "Savings withdrawal");
    }

    @Override
    public double calculateAnnualInterest() {
        return balance * ANNUAL_INTEREST_RATE;
    }
}
