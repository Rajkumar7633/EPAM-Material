INSERT INTO account_holders (first_name, last_name, email, phone_number, date_of_birth, address, account_type, created_at)
VALUES
  ('Alice',   'Johnson', 'alice@example.com',  '555-0101', '1985-03-12', '10 Maple St',  'Individual', NOW()),
  ('Bob',     'Smith',   'bob@example.com',    '555-0102', '1990-07-25', '22 Oak Ave',   'Individual', NOW()),
  ('Carol',   'Williams','carol@example.com',  '555-0103', '1978-11-05', '5 Pine Rd',    'Corporate',  NOW()),
  ('David',   'Brown',   'david@example.com',  '555-0104', '1965-01-30', '88 Elm Blvd',  'Individual', NOW()),
  ('Eva',     'Davis',   'eva@example.com',    '555-0105', '2000-06-18', '3 Cedar Lane', 'Individual', NOW());

INSERT INTO accounts (account_number, account_holder_id, balance, status, account_type, account_type_enum,
  interest_rate, min_balance, monthly_withdrawal_limit, withdrawals_this_month, created_at, updated_at)
VALUES
  ('ACC1000000001', 1, 5000.00, 'ACTIVE', 'SAVINGS', 'SAVINGS', 3.5, 100.00, 6, 0, NOW(), NOW()),
  ('ACC1000000002', 2, 12000.00,'ACTIVE', 'SAVINGS', 'SAVINGS', 4.0, 200.00, 6, 1, NOW(), NOW());

INSERT INTO accounts (account_number, account_holder_id, balance, status, account_type, account_type_enum,
  monthly_maintenance_fee, overdraft_limit, transaction_limit, transactions_today, created_at, updated_at)
VALUES
  ('ACC1000000003', 1, 3500.00, 'ACTIVE',    'CHECKING', 'CHECKING', 15.00, 500.00, 50, 0, NOW(), NOW()),
  ('ACC1000000004', 3, 25000.00,'ACTIVE',    'CHECKING', 'CHECKING', 25.00, 1000.00,50, 0, NOW(), NOW()),
  ('ACC1000000005', 4, 800.00,  'SUSPENDED', 'CHECKING', 'CHECKING', 15.00, 500.00, 50, 0, NOW(), NOW());

INSERT INTO accounts (account_number, account_holder_id, balance, status, account_type, account_type_enum,
  risk_profile, portfolio_value, total_invested, created_at, updated_at)
VALUES
  ('ACC1000000006', 2, 50000.00,'ACTIVE', 'INVESTMENT', 'INVESTMENT', 'MODERATE',    48000.00, 45000.00, NOW(), NOW()),
  ('ACC1000000007', 5, 10000.00,'ACTIVE', 'INVESTMENT', 'INVESTMENT', 'AGGRESSIVE',  11500.00, 10000.00, NOW(), NOW());

INSERT INTO cards (card_number, card_type, account_holder_id, linked_account_id, expiry_date, cvv, status, daily_limit, monthly_limit, created_at)
VALUES
  ('4111111111111111', 'DEBIT',  1, 3, '2028-12-31', '123', 'ACTIVE',  5000.00,  50000.00, NOW()),
  ('4222222222222222', 'CREDIT', 2, 3, '2027-06-30', '456', 'ACTIVE',  10000.00, 100000.00,NOW()),
  ('4333333333333333', 'DEBIT',  3, 4, '2026-09-30', '789', 'ACTIVE',  5000.00,  50000.00, NOW()),
  ('4444444444444444', 'DEBIT',  4, 5, '2025-03-31', '321', 'BLOCKED', 2000.00,  20000.00, NOW()),
  ('4555555555555555', 'CREDIT', 5, 7, '2029-01-31', '654', 'ACTIVE',  8000.00,  80000.00, NOW());

INSERT INTO investments (investment_account_id, symbol, quantity, purchase_price, current_price, purchase_date)
VALUES
  (6, 'AAPL', 100, 150.00, 175.00, '2023-01-15'),
  (6, 'GOOGL', 20, 2800.00, 3100.00,'2023-03-10'),
  (7, 'TSLA', 50, 200.00, 230.00, '2023-06-01'),
  (7, 'AMZN', 10, 3300.00, 3500.00,'2023-08-20');
