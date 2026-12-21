-- Demo queries for your presentation. Run in MySQL after using the app.
USE bank_db;

-- 1. Full account details (JOIN of 4 tables)
SELECT a.account_no, c.name AS customer, b.branch_name, t.type_name, t.interest_rate, a.balance
FROM accounts a
JOIN customers c     ON a.customer_id  = c.customer_id
JOIN branches b      ON a.branch_id    = b.branch_id
JOIN account_types t ON a.account_type = t.type_name;

-- 2. Total money held by each branch
SELECT b.branch_name, COUNT(a.account_no) AS accounts, IFNULL(SUM(a.balance), 0) AS total_balance
FROM branches b
LEFT JOIN accounts a ON a.branch_id = b.branch_id
GROUP BY b.branch_name;

-- 3. Employees per branch
SELECT b.branch_name, e.name, e.role
FROM employees e JOIN branches b ON e.branch_id = b.branch_id
ORDER BY b.branch_name;

-- 4. Statement of one account with customer name (change 1001)
SELECT x.txn_id, c.name, x.txn_type, x.amount, x.txn_date
FROM transactions x
JOIN accounts a  ON x.account_no  = a.account_no
JOIN customers c ON a.customer_id = c.customer_id
WHERE x.account_no = 1001
ORDER BY x.txn_id;

-- 5. Customers who own more than one account
SELECT c.name, COUNT(*) AS total_accounts
FROM customers c JOIN accounts a ON c.customer_id = a.customer_id
GROUP BY c.customer_id, c.name
HAVING COUNT(*) > 1;

-- 6. Change the Savings interest rate (Java picks it up automatically, no recompile)
-- UPDATE account_types SET interest_rate = 5.0 WHERE type_name = 'SAVINGS';
