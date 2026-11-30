# XYZ Bank - Transaction Simulator

A comprehensive Java-based banking system that simulates account management, transactions, and reporting. This project demonstrates core object-oriented programming concepts and Java fundamentals.

## 📋 Table of Contents

- [Features](#features)
- [Java Concepts Used](#java-concepts-used)
- [How to Run](#how-to-run)
- [Project Structure](#project-structure)
- [Screenshots](#screenshots)

## ✨ Features

- Create Savings and Current accounts
- Secure login with password validation
- Deposit and withdrawal operations
- Fund transfers between accounts
- Transaction history and statements
- Multi-user account management
- Input validation and error handling

## 📚 Java Concepts Used

### 1. **Basic Syntax and Structure**
- `package` declarations (implicit default package)
- `import` statements for utility classes
- Class declarations with `public` and package-private access modifiers

### 2. **Object-Oriented Programming (OOPs)**
- **Classes and Objects**: `Account`, `SavingsAccount`, `CurrentAccount`, `Transaction`
- **Abstraction**: `Transactable` interface defining contract for banking operations
- **Inheritance**: `SavingsAccount` and `CurrentAccount` extending `Account` base class
- **Polymorphism**: Method overriding with `@Override` annotation
  - `getAccountType()`, `getMinimumBalance()`, `canWithdraw()`

### 3. **Encapsulation**
- Private fields with getter methods
- Data hiding using `private` access modifier
- Controlled access through public methods

### 4. **Collections Framework**
- `HashMap<Integer, Account>` - For storing accounts with account numbers as keys
- `HashSet<String>` - For tracking used mobile numbers (no duplicates)
- `ArrayList<Transaction>` - For transaction history with ordered storage

### 5. **Interfaces**
- `Transactable` interface with abstract methods:
  - `deposit(double amount)`
  - `withdraw(double amount)`
  - `getBalance()`

### 6. **Abstract Classes**
- `Account` abstract class providing common functionality
- Abstract methods: `getAccountType()`, `getMinimumBalance()`, `getRules()`
- Concrete methods with implementations

### 7. **Input Handling**
- `Scanner` class for console input
- `String` methods for validation and manipulation
- Regular expressions with `String.matches()`

### 8. **String Handling**
- String concatenation and formatting with `printf()`
- `String.replaceAll()` for whitespace normalization
- `String.equalsIgnoreCase()` for case-insensitive comparison
- Regular expression validation

### 9. **Exception Handling**
- `NumberFormatException` handling in `parseAmount()`
- Try-catch blocks for robust input parsing
- Graceful error handling with user-friendly messages

### 10. **Date and Time API**
- `LocalDateTime` for transaction timestamps
- `DateTimeFormatter` for date formatting
- Custom date patterns

### 11. **Comparables and Sorting**
- `Comparable<Transaction>` interface implementation
- `compareTo()` method for sequencing transactions
- `Comparator` for custom sorting strategies
- `Collections.sort()` and `List.sort()` methods

### 12. **Iterators**
- `Iterator<E>` for traversing collections
- `ListIterator<E>` for bidirectional list traversal

### 13. **Modifiers and Keywords**
- `final` - Immutable fields and methods
- `static` - Class-level members and methods
- `super` - Calling parent class constructor and methods
- `this` - Referencing current instance

### 14. **Mathematical Operations**
- `Math` class methods for calculations
- Rounding and precision handling for currency

### 15. **Method Overloading and Overriding**
- Custom `readLine()` and `readInt()` methods
- Overridden methods in subclasses

## 🚀 How to Run

### Prerequisites

- **Java Development Kit (JDK)** 8 or higher
- **Java Runtime Environment (JRE)** 8 or higher

### Step-by-Step Instructions

#### 1. Verify Java Installation

Open Command Prompt or PowerShell and run:

```bash
java -version
javac -version
```

You should see Java version information (should be 1.8 or higher).

#### 2. Navigate to Project Directory

```bash
cd d:\F_D\Project\Bank
```

#### 3. Compile All Java Files

```bash
javac *.java
```

This will compile all three Java files:
- `Accounts.java` (main application class)
- `Transactions.java` (transaction processing)
- `Reports.java` (statement generation)

#### 4. Run the Application

```bash
java Accounts
```

## 📖 Project Structure

```
Bank/
├── Accounts.java      # Main class with account creation and user interface
├── Transactions.java  # Transaction processing and account menu
├── Reports.java       # Transaction history and statement generation
├── README.md          # This file
└── .gitignore         # Git ignore rules (optional)
```

### File Descriptions

| File | Purpose |
|------|---------|
| `Accounts.java` | Main entry point, user interface, account creation, and authentication |
| `Transactions.java` | Handles deposits, withdrawals, transfers, and amount validation |
| `Reports.java` | Generates transaction receipts, mini statements, and full statements |

## 🎯 Usage Guide

### Main Menu

1. **Create new account** - Open a new Savings or Current account
2. **Sign in** - Access existing account with account number and password
3. **Exit** - Close the application

### Account Creation Requirements

- **Name**: 2-30 letters only
- **Mobile**: 10 digits starting with 6, 7, 8, or 9
- **Password**: 8-20 characters with uppercase, lowercase, digit, and special character
- **Opening Deposit**: Minimum ₹500 for Savings, ₹1000 for Current

### Account Operations

1. **Check balance** - View current account balance
2. **Deposit** - Add funds to account
3. **Withdraw** - Withdraw cash (subject to limits)
4. **Transfer** - Transfer funds to another account
5. **Mini statement** - View last 5 transactions
6. **Full statement** - View complete transaction history
7. **Log out** - Return to main menu

## 💡 Example Session

```
=========== XYZ BANK - TRANSACTION SIMULATOR ===========

1. Create new account
2. Sign in
3. Exit
Enter choice: 1

--- Create new account (type CANCEL at any step to go back) ---
Enter your full name: John Doe
Enter 10-digit mobile number: 9876543210
Account type (1 = Savings, 2 = Current): 1
Set a password: ******
Confirm password: ******
Opening deposit (minimum 500): 1000

Account created successfully!
Account number : 1001   (use this to sign in)
Account holder : John Doe
Account type   : Savings
Rules          : Minimum balance 500, maximum 25000 per withdrawal/transfer
```

## ⚠️ Important Notes

- Account numbers are auto-generated starting from 1001
- Mobile numbers must be unique across all accounts
- Password validation enforces security requirements
- Withdrawal limits: ₹25,000 per transaction for Savings accounts
- Current accounts allow overdraft up to ₹5,000

## 🔒 Security Features

- Password validation (no spaces, mixed case, digits, special characters)
- Password must not contain user's name
- 3 login attempt limit
- Secure password comparison

## 📝 License

This project is for educational purposes.

## 👤 Author

**Dakshvir Singh**
- GitHub: [@dakshvirsingh792007](https://github.com/dakshvirsingh792007)
