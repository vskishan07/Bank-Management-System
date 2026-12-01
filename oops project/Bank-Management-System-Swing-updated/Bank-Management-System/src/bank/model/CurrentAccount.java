package bank.model;

import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;

public class CurrentAccount extends Account {
    public static final double OVERDRAFT_LIMIT = 50000.0;
    public static final double MAX_WITHDRAWAL_LIMIT = 100000.0;
    public static final double MAX_TRANSFER_LIMIT = 200000.0;

    public CurrentAccount(String accountNumber, String holderName, String phoneNumber, double initialDeposit)
            throws InvalidAmountException {
        super(accountNumber, holderName, phoneNumber, initialDeposit);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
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
        double maxAvailable = balance + OVERDRAFT_LIMIT;
        if (amount > maxAvailable) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds. Exceeds balance + overdraft limit (max available: ₹%.2f).",
                            maxAvailable)
            );
        }
        balance -= amount;
        String note = (txnType == Transaction.Type.WITHDRAWAL && balance < 0)
                ? "Current withdrawal (overdraft used)"
                : defaultNote;
        recordTransaction(txnType, amount, note);
    }

    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientFundsException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (amount > MAX_WITHDRAWAL_LIMIT) {
            throw new InvalidAmountException(
                    String.format("Withdrawal limit exceeded. Maximum withdrawal amount for Current account is ₹%.2f.",
                            MAX_WITHDRAWAL_LIMIT)
            );
        }
        performDebit(amount, Transaction.Type.WITHDRAWAL, "Current withdrawal");
    }

    @Override
    public double calculateAnnualInterest() {
        return 0.0; // Current accounts typically earn no interest
    }
}
