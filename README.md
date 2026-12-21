# 🏦 Banking Management System

A Java-based Banking Management System with a web interface, developed using **Java, JDBC, MySQL, HTML, CSS, and JavaScript**.

The project provides a system for managing banking operations, customer accounts, and financial transactions through a structured application.

## ✨ Features

- **Customer Management:** Create and manage customer records.
- **Account Management:** Create and manage savings and current accounts.
- **Bank Management:** Manage banking operations and branches.
- **Deposit & Withdrawal:** Perform account transactions.
- **Fund Management:** Handle account balances and transaction records.
- **Database Connectivity:** Connect Java applications to MySQL using JDBC.
- **Exception Handling:** Custom exception handling for insufficient funds.
- **Web Interface:** Interactive frontend built using HTML, CSS, and JavaScript.

## 🛠️ Tech Stack


Java - Backend development 
JDBC - Database connectivity 
MySQL - Database management 
HTML - Webpage structure 
CSS - Styling 
JavaScript - Frontend interactivity 

## 📁 Project Structure

```text
Banking-Management-System/
│
├── src/
│   ├── web/
│   │   ├── index.html
│   │   ├── style.css
│   │   └── app.js
│   │
│   ├── Account.java
│   ├── Bank.java
│   ├── CurrentAccount.java
│   ├── Customer.java
│   ├── DBConnection.java
│   ├── InsufficientFundsException.java
│   ├── Main.java
│   ├── SavingsAccount.java
│   ├── Transaction.java
│   └── WebServer.java
│
├── queries.sql
├── schema.sql
├── .gitignore
└── README.md
```

## ⚙️ Getting Started

### Prerequisites

- Java JDK
- MySQL Server
- MySQL JDBC Connector
- Web browser

### Installation

**1. Clone the repository**

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

**2. Navigate to the project folder**

```bash
cd Banking-Management-System
```

**3. Set up the database**

- Open MySQL Workbench.
- Create the required database.
- Execute the `schema.sql` file.
- Execute `queries.sql` if required.

**4. Configure database connectivity**

Update the database URL, username, and password in `DBConnection.java` using your local MySQL configuration.

**5. Run the application**

Compile and run the Java application using your IDE or terminal. Ensure the JDBC connector is included in the classpath.

**6. Access the web interface**

Start the application and open the local address and port configured in `WebServer.java` in your browser.


## 👩‍💻 Author

Jiya Dasoar


