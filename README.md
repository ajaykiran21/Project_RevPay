# 💳 RevPay – Digital Wallet & Payment Console Application

## 📋 Project Overview

**RevPay** is a comprehensive **console-based digital payment and financial management application** that allows users to manage wallets, send and receive money, request payments, handle invoices, apply for loans, and receive real-time notifications.
Built using **Java 1.7**, **Oracle SQL**, and a **layered MVC architecture**, this project demonstrates enterprise-level backend design, database handling, logging, and testing practices.

**Trainee:** Ajay Kiran Matha
**Trainer:** Geetha S
**Batch:** 2354
**Submission Date:** January 2026

---

## 🎯 Features Implemented

### 👤 Personal User Features

✅ User Registration & Login
✅ Secure Authentication with Validation
✅ Wallet Creation & Balance Management
✅ Add Money to Wallet
✅ Send Money to Other Users
✅ Request Money from Users
✅ Accept / Decline Money Requests
✅ View Transaction History
✅ Filter Transactions (Type / Amount)
✅ View Notifications
✅ View & Pay Invoices
✅ Forgot Password (Security Question based)

---

### 🏢 Business User Features

✅ Business Registration with Profile
✅ Wallet Management
✅ Send & Request Money
✅ Create Invoices for Customers
✅ View Invoice Status
✅ Apply for Business Loans
✅ View Loan Status (Applied / Approved / Closed)
✅ Repay Loans (Partial / Full)
✅ Notifications for Invoices & Loans

---

### 🛠️ Admin Features

✅ Admin Login
✅ View Pending Loan Applications
✅ Approve Business Loans
✅ View Unpaid Invoices
✅ Approve Invoice Payments
✅ System-Level Transaction Control

---

## 🏗️ Architecture & Design

### Technology Stack

- **Language:** Java 1.7
- **Database:** Oracle 11g XE
- **JDBC Driver:** ojdbc6.jar
- **Testing:** JUnit 4 + Mockito
- **Logging:** Log4J 1.2.17
- **IDE:** Eclipse

---

## 📂 Project Structure

```
RevPay/
├── src/
│   ├── com.revpay.main/
│   │   └── RevPayApp.java              # Application entry point
│
│   ├── com.revpay.model/
│   │   ├── User.java
│   │   ├── Wallet.java
│   │   ├── Transaction.java
│   │   ├── MoneyRequest.java
│   │   ├── Invoice.java
│   │   ├── Loan.java
│   │   ├── Notification.java
│   │   └── BusinessProfile.java
│
│   ├── com.revpay.dao/
│   │   ├── UserDAO.java
│   │   ├── WalletDAO.java
│   │   ├── TransactionDAO.java
│   │   ├── MoneyRequestDAO.java
│   │   ├── InvoiceDAO.java
│   │   ├── LoanDAO.java
│   │   ├── NotificationDAO.java
│   │   └── BusinessProfileDAO.java
│
│   ├── com.revpay.service/
│   │   ├── AuthService.java
│   │   ├── UserService.java
│   │   ├── WalletService.java
│   │   ├── MoneyRequestService.java
│   │   ├── TransactionService.java
│   │   ├── InvoiceService.java
│   │   ├── InvoiceApprovalService.java
│   │   ├── LoanService.java
│   │   ├── LoanApprovalService.java
│   │   ├── NotificationService.java
│   │   └── AdminService.java
│
│   ├── com.revpay.config/
│   │   └── DBConnection.java
│
│   ├── com.revpay.util/
│   │   ├── ValidationUtil.java
│   │   ├── LogUtil.java
│   │   └── DateUtil.java
│
│   └── com.revpay.test/
│       ├── AuthServiceTest.java
│       ├── AuthServiceTestMock.java
│       ├── WalletDAOTest.java
│       ├── WalletLogicTest.java
│       ├── TransactionFilterTest.java
│       └── ValidationUtilTest.java
│
├── lib/
│   ├── ojdbc6.jar
│   ├── log4j-1.2.17.jar
│   ├── junit-4.x.jar
│   ├── mockito-core-1.10.19.jar
│   └── hamcrest-core-1.3.jar
│
├── logs/
│   └── revpay.log
│
├── log4j.properties
├── database_setup.sql
└── README.md
```

---

## 🧠 Design Patterns Used

- **MVC Architecture** – Separation of UI, logic, and data
- **DAO Pattern** – Abstracts database operations
- **Service Layer Pattern** – Business logic encapsulation
- **Singleton Pattern** – Database connection handling
- **Factory-like Flow** – User type-based menu routing

---

## 🗄️ Database Design

### Core Tables

- **USERS** – Personal & Business users
- **WALLETS** – User wallet balances
- **TRANSACTIONS** – All money movements
- **MONEY_REQUESTS** – Payment requests
- **INVOICES** – Business invoices
- **LOANS** – Business loan records
- **NOTIFICATIONS** – System alerts
- **BUSINESS_PROFILES** – Business details

### Key SQL Features

- Primary & Foreign Keys
- Sequences for auto-increment IDs
- Check constraints (status, types)
- Indexes for performance
- Referential integrity

---

## ⚙️ Installation & Setup

### Prerequisites

- JDK 1.7
- Oracle 11g XE
- Eclipse IDE
- Oracle SQL Developer

---

### Step 1: Database Setup

```sql
CREATE USER revpay IDENTIFIED BY revpay123;
GRANT CONNECT, RESOURCE TO revpay;
CONNECT revpay/revpay123;

-- Run database_setup.sql
```

---

### Step 2: Configure Database

Edit `DBConnection.java`:

```java
private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
private static final String USER = "revpay";
private static final String PASSWORD = "revpay123";
```

---

### Step 3: Run Application

- Right-click `RevPayApp.java`
- Run As → Java Application

---

### Step 4: Run Tests

- Right-click `com.revpay.test`
- Run As → JUnit Test

---

## 🧪 Testing & Quality Assurance

### Unit Testing

- Authentication logic
- Wallet balance updates
- Validation utilities
- Transaction filters

### Mock Testing

- DAO layer mocked using Mockito
- Service logic tested independently

### Logging

- Console + File logging via Log4J
- Log levels: INFO, WARN, ERROR

---

## 🔐 Security Measures

- Password validation rules
- Prepared statements (SQL injection prevention)
- Input validation at service layer
- Role-based access (Admin / Business / Personal)

---

## 📈 Future Enhancements

- Web-based UI (Spring Boot)
- REST APIs
- Payment gateway integration
- Interest-based loans
- Mobile application

---

## 🎓 Learning Outcomes

- Java OOP & JDBC mastery
- Oracle SQL & ER modeling
- MVC & layered architecture
- Logging & debugging
- Unit & mock testing

---

## 👥 Contributors

**Ajay Kiran Matha – Trainee**

- Designed & developed RevPay
- Database schema & SQL
- Business logic & testing
- Documentation

**Geetha S – Trainer**

- Project guidance
- Architecture review
- Best practices mentoring

---

## 📄 License

Educational project developed as part of professional training.
© 2026 RevPay – Digital Wallet System

---
