
CREATE DATABASE finance_tracker;

USE finance_tracker;

CREATE TABLE transactions (
    transaction_id INT PRIMARY KEY AUTO_INCREMENT,
    transaction_type ENUM('INCOME', 'EXPENSE') NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255),
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------------

INSERT INTO transactions
(transaction_type, category, amount, description, transaction_date)
VALUES
('INCOME', 'Salary', 30000.00, 'Monthly salary', '2026-10-01'),
('EXPENSE', 'Food', 1500.00, 'Groceries', '2026-10-03'),
('EXPENSE', 'Travel', 800.00, 'Bus and cab expenses', '2026-10-05'),
('INCOME', 'Freelance', 5000.00, 'Freelance work', '2026-10-10'),
('EXPENSE', 'Shopping', 2000.00, 'Clothing', '2026-10-12');

ALTER TABLE transactions AUTO_INCREMENT = 1;

SELECT * FROM transactions;

-- ----------------------------------------------------------------------------------


CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------------

ALTER TABLE transactions
ADD COLUMN user_id INT NULL;

-- ----------------------------------------------------------------------------------

DESCRIBE users;

DESCRIBE transactions;

SELECT COUNT(*) AS existing_transactions
FROM transactions;

-- ----------------------------------------------------------------------------------

SELECT
    transaction_id,
    transaction_type,
    category,
    amount,
    transaction_date,
    user_id
FROM transactions
ORDER BY transaction_id;

-- ----------------------------------------------------------------------------------

SELECT COUNT(*) AS unassigned_transactions
FROM transactions
WHERE user_id IS NULL;

-- ----------------------------------------------------------------------------------

SELECT
    u.user_id,
    u.full_name,
    u.email,
    COUNT(t.transaction_id) AS total_transactions
FROM users u
LEFT JOIN transactions t
    ON t.user_id = u.user_id
GROUP BY u.user_id, u.full_name, u.email;

-- ----------------------------------------------------------------------------------

SELECT transaction_id, category, amount, user_id
FROM transactions
ORDER BY transaction_id;



SELECT
    u.user_id,
    u.full_name,
    u.email,
    COUNT(t.transaction_id) AS total_transactions
FROM users u
LEFT JOIN transactions t
    ON t.user_id = u.user_id
GROUP BY u.user_id, u.full_name, u.email;



SELECT
    transaction_id,
    category,
    amount,
    description,
    user_id
FROM transactions
WHERE transaction_id IN (4, 8, 9);


SELECT user_id, COUNT(*) AS total_transactions
FROM transactions
GROUP BY user_id;