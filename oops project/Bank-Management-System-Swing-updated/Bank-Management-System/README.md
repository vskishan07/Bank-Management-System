# Bank Management System (Java Swing)

This is a Swing GUI version of the Bank Management System with sequential 10-digit account numbering, phone number verification, transaction limits, and high-contrast UI buttons.

## Features
- Auto-generated 10-digit account numbers starting at `1000000000` and incrementing sequentially (`1000000001`, `1000000002`, etc.)
- Create Savings and Current accounts with alphabetic holder names and 10-digit phone number registration
- Deposit and withdraw money with account-type withdrawal limits
- Transfer money between accounts with account-type transfer limits
- View account balance and mini statement
- List all accounts (including phone numbers) on the dashboard
- Apply annual interest to eligible accounts
- Delete an account with registered phone number verification
- Save and reload account data using Java serialization

## Business rules
- First account number defaults to `1000000000` (smallest 10-digit number); subsequent accounts automatically receive successive numbers without prompting for an account number
- Valid 10-digit phone number is required when creating and deleting an account
- Account holder names may contain letters and spaces only; phone numbers must contain exactly 10 digits (0-9)
- Savings account minimum opening balance: Rs. 1,000
- Savings annual interest: 4%
- Savings withdrawals must leave at least Rs. 1,000
- Maximum withdrawal limit: Rs. 50,000 (Savings) / Rs. 1,00,000 (Current)
- Maximum transfer limit: Rs. 1,00,000 (Savings) / Rs. 2,00,000 (Current)
- Current account overdraft limit: Rs. 50,000
- Current account annual interest: 0%

## Requirements
- JDK 17 or later
- No external libraries required

## Run from a terminal
Open a terminal in the project root and run:

### Windows
```bat
run.bat
```

### macOS / Linux
```bash
bash run.sh
```
