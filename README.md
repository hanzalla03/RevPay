# RevPay (P1) – Console Based Digital Payment Application

RevPay is a Java console-based application created to understand how real-world digital payment systems work at a backend level.  
The idea of this project is inspired by apps like Paytm and PhonePe, but implemented in a simple console environment for learning purposes.

This project mainly focuses on secure transactions, wallet management, database interaction using JDBC, and proper code structure using layered architecture.

---

## Why I Built This Project

I built RevPay to:
- Practice **Java + JDBC** with a real database
- Understand how **wallets and transactions** are handled internally
- Learn **password security**, transaction PIN concepts, and logging
- Get hands-on experience with **JUnit testing** and Maven

---

## Features Implemented

### User & Wallet Features
- User registration with encrypted password and transaction PIN
- Login using email and password
- Automatic wallet creation on first login
- View wallet balance
- Add money to wallet
- Send money to another user (PIN required)
- Request money from another user
- Accept or decline money requests using transaction PIN

---

### Transactions & Notifications
- Transaction history for both sender and receiver
- In-app notifications for:
    - Money received
    - Money requests
    - Request accepted or declined
- Notifications are auto-marked as read when viewed

---

### Security
- Password and transaction PIN are encrypted using **BCrypt**
- Transaction PIN is required only during payment-related actions
- Input validation to avoid runtime errors
- Logging implemented using **Log4j**

---

## Project Architecture

The application follows a **layered architecture** to keep the code clean and manageable.

### Layers Used
- **UI Layer**
    - `RevPayApp.java` – handles user interaction and application flow
- **DAO Layer**
    - `UserDAO`
    - `WalletDAO`
    - `TransactionDAO`
    - `RequestDAO`
    - `NotificationDAO`
- **Model Layer**
    - `User`
    - `Wallet`
    - `Transaction`
    - `MoneyRequest`
    - `Notification`
- **Utility**
    - `DBConnection`
- **Security**
    - `PasswordUtil`

---

## Database Details

### Tables Used
- USERS
- WALLET
- TRANSACTIONS
- MONEY_REQUESTS
- NOTIFICATIONS

Each user has one wallet, and all transactions and requests are stored in separate tables with proper relationships.

---

## Testing

- Unit testing is done using **JUnit 5**
- DAO-level tests are written for major components
- Tests are executed using **Maven Surefire Plugin**
- Test users and wallets are pre-seeded in the database to avoid constraint issues

To run all tests:
```bash
mvn clean test
