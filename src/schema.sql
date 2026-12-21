

CREATE DATABASE bank_db;
USE bank_db;

-- 1. Branches
CREATE TABLE branches (
    branch_id   INT AUTO_INCREMENT PRIMARY KEY,
    branch_name VARCHAR(100) NOT NULL,
    city        VARCHAR(50)  NOT NULL,
    ifsc_code   VARCHAR(15)  UNIQUE
);

-- 2. Employees (each works at one branch)
CREATE TABLE employees (
    emp_id    INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    role      VARCHAR(30)  NOT NULL,            -- Manager, Cashier, Clerk
    branch_id INT NOT NULL,
    FOREIGN KEY (branch_id) REFERENCES branches(branch_id)
);

-- 3. Account types (lookup table: rules for each type)
CREATE TABLE account_types (
    type_name     VARCHAR(10) PRIMARY KEY,      -- SAVINGS or CURRENT
    interest_rate DOUBLE NOT NULL,              -- % per year
    min_balance   DOUBLE NOT NULL               -- negative = overdraft limit
);

-- 4. Customers
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(15),
    email       VARCHAR(100)
);

-- 5. Accounts
CREATE TABLE accounts (
    account_no   INT AUTO_INCREMENT PRIMARY KEY,
    customer_id  INT NOT NULL,
    branch_id    INT NOT NULL DEFAULT 1,        -- defaults to Main Branch
    account_type VARCHAR(10) NOT NULL,
    balance      DOUBLE NOT NULL DEFAULT 0,
    FOREIGN KEY (customer_id)  REFERENCES customers(customer_id),
    FOREIGN KEY (branch_id)    REFERENCES branches(branch_id),
    FOREIGN KEY (account_type) REFERENCES account_types(type_name)
) AUTO_INCREMENT = 1001;

-- 6. Transactions
CREATE TABLE transactions (
    txn_id     INT AUTO_INCREMENT PRIMARY KEY,
    account_no INT NOT NULL,
    txn_type   VARCHAR(20) NOT NULL,            -- DEPOSIT, WITHDRAW, TRANSFER_OUT, TRANSFER_IN, OPENING
    amount     DOUBLE NOT NULL,
    txn_date   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_no) REFERENCES accounts(account_no)
);

-- Starting data (required: accounts needs branch 1 and the two account types)
INSERT INTO branches (branch_name, city, ifsc_code) VALUES
    ('Main Branch', 'Delhi',  'BANK0000001'),
    ('City Branch', 'Mumbai', 'BANK0000002');

INSERT INTO account_types (type_name, interest_rate, min_balance) VALUES
    ('SAVINGS', 4.0, 500),
    ('CURRENT', 0.0, -5000);

INSERT INTO employees (name, role, branch_id) VALUES
    ('Amit Verma', 'Manager', 1),
    ('Neha Gupta', 'Cashier', 1),
    ('Ravi Kumar', 'Clerk',   2);
    
    USE bank_db;
    SELECT * FROM customers;

-- ============================================================
-- Sample data: 10+ records in every table
-- Run AFTER schema.sql (the tables must already exist).
-- Safe to run again: it clears old data first.
-- ============================================================
USE bank_db;

-- ---------- Clear old data ----------
-- TRUNCATE is not blocked by Workbench safe update mode, and turning
-- foreign key checks off lets us empty the tables in any order.
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE transactions;
TRUNCATE TABLE accounts;
TRUNCATE TABLE customers;
TRUNCATE TABLE employees;
TRUNCATE TABLE branches;
TRUNCATE TABLE account_types;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------- 1. BRANCHES (10 rows) ----------
INSERT INTO branches (branch_id, branch_name, city, ifsc_code) VALUES
(1,  'Main Branch',      'Delhi',      'BANK0000001'),
(2,  'City Branch',      'Mumbai',     'BANK0000002'),
(3,  'Tech Park Branch', 'Bengaluru',  'BANK0000003'),
(4,  'Marina Branch',    'Chennai',    'BANK0000004'),
(5,  'Lake Town Branch', 'Kolkata',    'BANK0000005'),
(6,  'Hitech Branch',    'Hyderabad',  'BANK0000006'),
(7,  'Camp Branch',      'Pune',       'BANK0000007'),
(8,  'Riverfront Branch','Ahmedabad',  'BANK0000008'),
(9,  'Sector 17 Branch', 'Chandigarh', 'BANK0000009'),
(10, 'Gomti Branch',     'Lucknow',    'BANK0000010');

-- ---------- 2. ACCOUNT_TYPES (10 rows) ----------
-- NOTE: the Java program currently creates and handles only SAVINGS and CURRENT.
-- The other 8 types are reference data. The sample accounts below use only SAVINGS and CURRENT.
INSERT INTO account_types (type_name, interest_rate, min_balance) VALUES
('SAVINGS',  4.0,  500),
('CURRENT',  0.0,  -5000),
('SALARY',   3.5,  0),
('STUDENT',  3.0,  0),
('SENIOR',   6.0,  500),
('PREMIUM',  5.0,  10000),
('JOINT',    4.0,  1000),
('BUSINESS', 0.0,  -10000),
('NRI',      4.5,  5000),
('MINOR',    3.5,  0);

-- ---------- 3. EMPLOYEES (12 rows) ----------
INSERT INTO employees (emp_id, name, role, branch_id) VALUES
(1,  'Amit Verma',     'Manager', 1),
(2,  'Neha Gupta',     'Cashier', 1),
(3,  'Ravi Kumar',     'Clerk',   2),
(4,  'Sunita Rao',     'Manager', 2),
(5,  'Karan Malhotra', 'Manager', 3),
(6,  'Deepa Nair',     'Cashier', 4),
(7,  'Vikram Joshi',   'Manager', 5),
(8,  'Pooja Iyer',     'Clerk',   6),
(9,  'Manoj Tiwari',   'Cashier', 7),
(10, 'Anjali Desai',   'Manager', 8),
(11, 'Suresh Patel',   'Clerk',   9),
(12, 'Rekha Reddy',    'Cashier', 10);

-- ---------- 4. CUSTOMERS (12 rows) ----------
INSERT INTO customers (customer_id, name, phone, email) VALUES
(1,  'Rahul Sharma',  '9876543210', 'rahul.sharma@gmail.com'),
(2,  'Priya Singh',   '9123456780', 'priya.singh@gmail.com'),
(3,  'Anil Mehta',    '9812345670', 'anil.mehta@gmail.com'),
(4,  'Sneha Kapoor',  '9898989801', 'sneha.kapoor@gmail.com'),
(5,  'Rohit Yadav',   '9700011122', 'rohit.yadav@gmail.com'),
(6,  'Kavita Joshi',  '9811122233', 'kavita.joshi@gmail.com'),
(7,  'Arjun Nair',    '9945678901', 'arjun.nair@gmail.com'),
(8,  'Meena Iyer',    '9876501234', 'meena.iyer@gmail.com'),
(9,  'Sandeep Gupta', '9988776655', 'sandeep.gupta@gmail.com'),
(10, 'Pooja Patel',   '9090909090', 'pooja.patel@gmail.com'),
(11, 'Vivek Reddy',   '9822334455', 'vivek.reddy@gmail.com'),
(12, 'Divya Menon',   '9733445566', 'divya.menon@gmail.com');

-- ---------- 5. ACCOUNTS (13 rows) ----------
-- Balances match the transactions below. Customer 1 has two accounts (1001 and 1011).
INSERT INTO accounts (account_no, customer_id, branch_id, account_type, balance) VALUES
(1001, 1,  1,  'SAVINGS', 11500),
(1002, 2,  2,  'CURRENT',  5000),
(1003, 3,  3,  'SAVINGS',  8500),
(1004, 4,  4,  'SAVINGS',  4200),
(1005, 5,  5,  'CURRENT',  6500),
(1006, 6,  6,  'SAVINGS',  3500),
(1007, 7,  7,  'SAVINGS', 15000),
(1008, 8,  8,  'CURRENT',  5000),
(1009, 9,  9,  'SAVINGS',  8000),
(1010, 10, 10, 'SAVINGS',  1000),
(1011, 1,  2,  'CURRENT',  4000),
(1012, 11, 1,  'SAVINGS', 12000),
(1013, 12, 3,  'CURRENT',  1000);

-- ---------- 6. TRANSACTIONS (29 rows) ----------
-- Opening deposits, then deposits/withdrawals, and two transfers
-- (1001 -> 1003 for 1500, and 1005 -> 1006 for 2500).
INSERT INTO transactions (txn_id, account_no, txn_type, amount, txn_date) VALUES
(1,  1001, 'OPENING',      10000, '2026-09-01 10:00:00'),
(2,  1002, 'OPENING',       2000, '2026-09-01 10:30:00'),
(3,  1003, 'OPENING',       8000, '2026-09-02 09:45:00'),
(4,  1004, 'OPENING',       3000, '2026-09-02 11:20:00'),
(5,  1005, 'OPENING',      15000, '2026-09-03 12:00:00'),
(6,  1006, 'OPENING',       1000, '2026-09-03 14:10:00'),
(7,  1007, 'OPENING',      20000, '2026-09-04 10:05:00'),
(8,  1008, 'OPENING',        500, '2026-09-04 15:30:00'),
(9,  1009, 'OPENING',       6000, '2026-09-05 09:15:00'),
(10, 1010, 'OPENING',       2500, '2026-09-05 13:40:00'),
(11, 1011, 'OPENING',       3000, '2026-09-06 10:50:00'),
(12, 1012, 'OPENING',      12000, '2026-09-06 11:25:00'),
(13, 1013, 'OPENING',       1000, '2026-09-07 16:00:00'),
(14, 1001, 'DEPOSIT',       5000, '2026-09-10 10:00:00'),
(15, 1001, 'WITHDRAW',      2000, '2026-09-12 11:30:00'),
(16, 1002, 'WITHDRAW',      4000, '2026-09-13 09:20:00'),
(17, 1002, 'DEPOSIT',       7000, '2026-09-15 14:45:00'),
(18, 1004, 'DEPOSIT',       1200, '2026-09-16 10:10:00'),
(19, 1005, 'WITHDRAW',      6000, '2026-09-17 12:35:00'),
(20, 1007, 'WITHDRAW',      5000, '2026-09-18 15:05:00'),
(21, 1008, 'DEPOSIT',       4500, '2026-09-19 09:55:00'),
(22, 1009, 'DEPOSIT',       2000, '2026-09-20 11:15:00'),
(23, 1010, 'WITHDRAW',      1500, '2026-09-21 13:25:00'),
(24, 1011, 'DEPOSIT',       1000, '2026-09-22 10:40:00'),
(25, 1001, 'TRANSFER_OUT',  1500, '2026-09-25 10:00:00'),
(26, 1003, 'TRANSFER_IN',   1500, '2026-09-25 10:00:00'),
(27, 1005, 'TRANSFER_OUT',  2500, '2026-09-26 11:00:00'),
(28, 1006, 'TRANSFER_IN',   2500, '2026-09-26 11:00:00'),
(29, 1003, 'WITHDRAW',      1000, '2026-09-28 16:20:00');

-- ============================================================
-- Check 1: row count in every table (each should be 10 or more)
-- ============================================================
SELECT 'branches' AS table_name, COUNT(*) AS total_rows FROM branches
UNION ALL SELECT 'account_types', COUNT(*) FROM account_types
UNION ALL SELECT 'employees',     COUNT(*) FROM employees
UNION ALL SELECT 'customers',     COUNT(*) FROM customers
UNION ALL SELECT 'accounts',      COUNT(*) FROM accounts
UNION ALL SELECT 'transactions',  COUNT(*) FROM transactions;

-- ============================================================
-- Check 2: every account balance should equal its transaction total
-- (the "difference" column should be 0 for all rows)
-- ============================================================
SELECT a.account_no, a.balance,
       SUM(CASE WHEN t.txn_type IN ('OPENING','DEPOSIT','TRANSFER_IN')
                THEN t.amount ELSE -t.amount END) AS ledger_total,
       a.balance - SUM(CASE WHEN t.txn_type IN ('OPENING','DEPOSIT','TRANSFER_IN')
                THEN t.amount ELSE -t.amount END) AS difference
FROM accounts a
JOIN transactions t ON t.account_no = a.account_no
GROUP BY a.account_no, a.balance
ORDER BY a.account_no;

-- QUERIES 


