package bank.app;

import bank.exception.AccountNotFoundException;
import bank.exception.InsufficientFundsException;
import bank.exception.InvalidAmountException;
import bank.model.Account;
import bank.model.Transaction;
import bank.service.BankService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Bank Management System - Java Swing GUI.
 */
public class Main extends JFrame {
    private final BankService bankService = new BankService();

    private final DefaultTableModel accountModel = new DefaultTableModel(
            new Object[]{"Account Number", "Holder Name", "Phone Number", "Account Type", "Balance (₹)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable accountTable = new JTable(accountModel);
    private final JLabel totalAccounts = new JLabel("0");
    private final JLabel totalBalance = new JLabel("₹0.00");
    private final JLabel status = new JLabel("Welcome to Bank Management System");

    private final Color navy = new Color(24, 43, 75);
    private final Color blue = new Color(25, 84, 166);
    private final Color teal = new Color(15, 118, 110);
    private final Color crimson = new Color(185, 28, 28);
    private final Color slate = new Color(51, 65, 85);
    private final Color pale = new Color(242, 246, 252);

    public Main() {
        super("Bank Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setContentPane(buildUI());
        refreshAccounts();
    }

    private JPanel buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(pale);
        root.setBorder(new EmptyBorder(22, 24, 18, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Bank Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        title.setForeground(navy);
        JLabel subtitle = new JLabel("ACCOUNT SERVICES  •  TRANSACTIONS  •  MINI STATEMENTS");
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        subtitle.setForeground(new Color(105, 121, 145));
        titles.add(title);
        titles.add(Box.createVerticalStrut(5));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JButton create = actionButton("+ Create Account", blue, Color.WHITE);
        create.addActionListener(e -> createAccount());
        JButton deposit = actionButton("Deposit", teal, Color.WHITE);
        deposit.addActionListener(e -> deposit());
        JButton withdraw = actionButton("Withdraw", slate, Color.WHITE);
        withdraw.addActionListener(e -> withdraw());
        JButton transfer = actionButton("Transfer", navy, Color.WHITE);
        transfer.addActionListener(e -> transfer());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        actions.add(create); actions.add(deposit); actions.add(withdraw); actions.add(transfer);
        header.add(actions, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 2, 14, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("TOTAL ACCOUNTS", totalAccounts));
        metrics.add(metricCard("TOTAL DEPOSIT BALANCE", totalBalance));

        JPanel tableCard = new JPanel(new BorderLayout(0, 12));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 240)),
                new EmptyBorder(17, 18, 17, 18)));
        JPanel tableHeading = new JPanel(new BorderLayout());
        tableHeading.setOpaque(false);
        JLabel tableTitle = new JLabel("Customer Accounts");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        tableTitle.setForeground(navy);
        JLabel tableHint = new JLabel("Select an account row to use it in account operations");
        tableHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tableHint.setForeground(new Color(112, 126, 147));
        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        headingText.add(tableTitle); headingText.add(Box.createVerticalStrut(4)); headingText.add(tableHint);
        tableHeading.add(headingText, BorderLayout.WEST);
        tableCard.add(tableHeading, BorderLayout.NORTH);

        accountTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        accountTable.setRowHeight(32);
        accountTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountTable.setFillsViewportHeight(true);
        accountTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        accountTable.getTableHeader().setBackground(new Color(239, 244, 250));
        accountTable.getTableHeader().setForeground(navy);
        accountTable.setGridColor(new Color(233, 237, 243));
        tableCard.add(new JScrollPane(accountTable), BorderLayout.CENTER);

        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottomActions.setOpaque(false);
        JButton statement = actionButton("Balance & Mini Statement", slate, Color.WHITE);
        statement.addActionListener(e -> statement());
        JButton interest = actionButton("Apply Annual Interest", teal, Color.WHITE);
        interest.addActionListener(e -> applyInterest());
        JButton delete = actionButton("Delete Account", crimson, Color.WHITE);
        delete.addActionListener(e -> deleteAccount());
        JButton refresh = actionButton("Refresh", navy, Color.WHITE);
        refresh.addActionListener(e -> refreshAccounts());
        bottomActions.add(statement); bottomActions.add(interest); bottomActions.add(delete); bottomActions.add(refresh);
        tableCard.add(bottomActions, BorderLayout.SOUTH);

        center.add(metrics, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        status.setFont(new Font("SansSerif", Font.PLAIN, 12));
        status.setForeground(new Color(90, 105, 125));
        root.add(status, BorderLayout.SOUTH);
        return root;
    }

    private JPanel metricCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 9));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 231, 240)),
                new EmptyBorder(15, 18, 15, 18)));
        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(new Color(105, 121, 145));
        value.setFont(new Font("SansSerif", Font.BOLD, 25));
        value.setForeground(blue);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JButton actionButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                new EmptyBorder(9, 14, 9, 14)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void createAccount() {
        JComboBox<String> type = new JComboBox<>(new String[]{"Savings", "Current"});
        String autoAccountNumber = bankService.getNextAccountNumber();
        boolean isFirstAccount = autoAccountNumber.equals(String.valueOf(BankService.INITIAL_ACCOUNT_NUMBER));

        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField amount = new JTextField();

        JPanel form;
        if (isFirstAccount) {
            JTextField numberDisplay = new JTextField(autoAccountNumber);
            numberDisplay.setEditable(false);
            numberDisplay.setBackground(new Color(238, 242, 248));
            numberDisplay.setFont(new Font("SansSerif", Font.BOLD, 12));
            form = formPanel(
                    "Account Type", type,
                    "Default Account Number (1st Account)", numberDisplay,
                    "Account Holder Name", name,
                    "Phone Number (10 digits)", phone,
                    "Initial Deposit (₹)", amount);
        } else {
            // Do not ask for account number when creating 2nd and subsequent accounts
            form = formPanel(
                    "Account Type", type,
                    "Account Holder Name", name,
                    "Phone Number (10 digits)", phone,
                    "Initial Deposit (₹)", amount);
        }

        if (JOptionPane.showConfirmDialog(this, form, "Create New Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            double deposit = parseAmount(amount.getText());
            Account account = type.getSelectedIndex() == 0
                    ? bankService.createSavingsAccount(name.getText().trim(), phone.getText().trim(), deposit)
                    : bankService.createCurrentAccount(name.getText().trim(), phone.getText().trim(), deposit);
            refreshAccounts();
            success("Account created successfully!\nGenerated Account Number: " + account.getAccountNumber() + "\n\n" + account);
        } catch (Exception ex) { error(ex); }
    }

    private void deposit() {
        JTextField number = new JTextField(selectedAccountNumber());
        JTextField amount = new JTextField();
        if (!confirmForm("Deposit Money", formPanel("Account Number", number, "Deposit Amount (₹)", amount))) return;
        try {
            bankService.deposit(number.getText().trim(), parseAmount(amount.getText()));
            refreshAccounts();
            status.setText("Deposit completed for account " + number.getText().trim());
            success("Deposit successful.");
        } catch (Exception ex) { error(ex); }
    }

    private void withdraw() {
        JTextField number = new JTextField(selectedAccountNumber());
        JTextField amount = new JTextField();
        if (!confirmForm("Withdraw Money", formPanel("Account Number", number, "Withdrawal Amount (₹)", amount))) return;
        try {
            bankService.withdraw(number.getText().trim(), parseAmount(amount.getText()));
            refreshAccounts();
            status.setText("Withdrawal completed for account " + number.getText().trim());
            success("Withdrawal successful.");
        } catch (Exception ex) { error(ex); }
    }

    private void transfer() {
        JTextField from = new JTextField(selectedAccountNumber());
        JTextField to = new JTextField();
        JTextField amount = new JTextField();
        if (!confirmForm("Transfer Money", formPanel("From Account Number", from,
                "To Account Number", to, "Transfer Amount (₹)", amount))) return;
        try {
            bankService.transfer(from.getText().trim(), to.getText().trim(), parseAmount(amount.getText()));
            refreshAccounts();
            status.setText("Transfer completed from " + from.getText().trim() + " to " + to.getText().trim());
            success("Money transferred successfully.");
        } catch (Exception ex) { error(ex); }
    }

    private void statement() {
        String number = selectedAccountNumber();
        if (number == null || number.isBlank()) {
            number = JOptionPane.showInputDialog(this, "Enter account number:", "Balance & Mini Statement", JOptionPane.QUESTION_MESSAGE);
        }
        if (number == null || number.isBlank()) return;
        try {
            Account account = bankService.getAccount(number.trim());
            List<Transaction> transactions = bankService.getStatement(number.trim());
            StringBuilder text = new StringBuilder(account.toString()).append("\n\n--- MINI STATEMENT ---\n");
            if (transactions.isEmpty()) text.append("No transactions recorded yet.");
            else for (Transaction transaction : transactions) text.append(transaction).append('\n');
            JTextArea area = new JTextArea(text.toString(), 18, 76);
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Account Details & Mini Statement",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) { error(ex); }
    }

    private void applyInterest() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Apply annual interest to all eligible accounts?\nSavings accounts receive 4% annual interest. Current accounts receive 0%.",
                "Apply Annual Interest", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            bankService.applyAnnualInterestToAll();
            refreshAccounts();
            success("Annual interest applied to eligible accounts.");
        } catch (Exception ex) { error(ex); }
    }

    private void deleteAccount() {
        JTextField numberField = new JTextField(selectedAccountNumber());
        JTextField phoneField = new JTextField();
        JPanel form = formPanel(
                "Account Number", numberField,
                "Registered Phone Number (10 digits)", phoneField);
        if (!confirmForm("Delete Account", form)) return;

        String accNo = numberField.getText().trim();
        String phone = phoneField.getText().trim();
        if (accNo.isBlank()) {
            error(new AccountNotFoundException("Account number cannot be blank."));
            return;
        }
        if (phone.isBlank()) {
            error(new IllegalArgumentException("Phone number is required to verify and delete the account."));
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Permanently delete account " + accNo + " linked to phone " + phone + "?",
                "Confirm Account Deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            bankService.deleteAccount(accNo, phone);
            refreshAccounts();
            success("Account " + accNo + " deleted successfully.");
        } catch (Exception ex) { error(ex); }
    }

    private JPanel formPanel(Object... pairs) {
        JPanel panel = new JPanel(new GridLayout(pairs.length / 2, 2, 10, 9));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        for (int i = 0; i < pairs.length; i += 2) {
            JLabel label = new JLabel(pairs[i].toString());
            label.setFont(new Font("SansSerif", Font.PLAIN, 12));
            panel.add(label);
            panel.add((Component) pairs[i + 1]);
        }
        return panel;
    }

    private boolean confirmForm(String title, JPanel panel) {
        return JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private double parseAmount(String text) throws InvalidAmountException {
        if (text == null || text.isBlank()) {
            throw new InvalidAmountException("Amount cannot be empty. Please enter a valid numeric amount.");
        }
        try {
            double amount = Double.parseDouble(text.trim());
            if (!Double.isFinite(amount)) throw new NumberFormatException();
            return amount;
        } catch (NumberFormatException ex) {
            throw new InvalidAmountException("Invalid amount format. Please enter a valid numeric amount.");
        }
    }

    private String selectedAccountNumber() {
        int row = accountTable.getSelectedRow();
        return row < 0 ? "" : accountModel.getValueAt(row, 0).toString();
    }

    private void refreshAccounts() {
        accountModel.setRowCount(0);
        List<Account> accounts = bankService.getAllAccounts();
        double total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
            accountModel.addRow(new Object[]{
                    account.getAccountNumber(),
                    account.getHolderName(),
                    account.getPhoneNumber(),
                    account.getAccountType(),
                    String.format("₹%.2f", account.getBalance())
            });
        }
        totalAccounts.setText(String.valueOf(accounts.size()));
        totalBalance.setText(String.format("₹%.2f", total));
    }

    private void success(String message) {
        status.setText(message.replace('\n', ' '));
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(Exception ex) {
        String title;
        if (ex instanceof AccountNotFoundException) {
            title = "Account Not Found";
        } else if (ex instanceof InsufficientFundsException) {
            title = "Insufficient Funds";
        } else if (ex instanceof InvalidAmountException) {
            title = "Invalid Amount / Limit Exceeded";
        } else if (ex instanceof IllegalArgumentException) {
            title = "Validation Error";
        } else {
            title = "Operation Failed";
        }
        String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        status.setText(title + ": " + message);
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new Main().setVisible(true);
        });
    }
}
