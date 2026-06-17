INSERT INTO transactions (transaction_ref, source_account_id, destination_account_id, type, amount, status, description, timestamp)
VALUES
  ('TXN-001', 1, NULL,  'DEPOSIT',    1500.00, 'COMPLETED', 'Initial deposit',          '2025-01-05 10:00:00'),
  ('TXN-002', 1, NULL,  'DEPOSIT',    2000.00, 'COMPLETED', 'Salary deposit',           '2025-01-15 09:30:00'),
  ('TXN-003', 1, NULL,  'WITHDRAWAL',  500.00, 'COMPLETED', 'ATM withdrawal',           '2025-01-20 14:00:00'),
  ('TXN-004', 1, 2,     'TRANSFER',    300.00, 'COMPLETED', 'Rent transfer',            '2025-02-01 11:00:00'),
  ('TXN-005', 2, NULL,  'DEPOSIT',    5000.00, 'COMPLETED', 'Business revenue',         '2025-02-10 08:00:00'),
  ('TXN-006', 2, NULL,  'WITHDRAWAL', 1200.00, 'COMPLETED', 'Equipment purchase',       '2025-02-15 16:30:00'),
  ('TXN-007', 3, NULL,  'DEPOSIT',   10000.00, 'COMPLETED', 'Investment purchase',      '2025-03-01 10:00:00'),
  ('TXN-008', 3, NULL,  'INTEREST',    250.00, 'COMPLETED', 'Monthly interest',         '2025-03-31 00:00:00'),
  ('TXN-009', 1, NULL,  'FEE',          15.00, 'COMPLETED', 'Maintenance fee',          '2025-03-31 00:00:00'),
  ('TXN-010', 4, NULL,  'DEPOSIT',   55000.00, 'COMPLETED', 'Large deposit',            '2025-04-01 09:00:00'),
  ('TXN-011', 4, NULL,  'WITHDRAWAL',  800.00, 'COMPLETED', 'Supplier payment',         '2025-04-05 14:00:00'),
  ('TXN-012', 2, NULL,  'DEPOSIT',    3000.00, 'COMPLETED', 'Client payment',           '2025-04-10 11:30:00'),
  ('TXN-013', 1, NULL,  'DEPOSIT',    1000.00, 'COMPLETED', 'Bonus',                    '2025-05-01 09:00:00'),
  ('TXN-014', 1, 3,     'TRANSFER',   2000.00, 'COMPLETED', 'Investment contribution',  '2025-05-15 10:00:00'),
  ('TXN-015', 5, NULL,  'DEPOSIT',     500.00, 'PENDING',   'Pending credit',           '2025-05-20 15:00:00');

INSERT INTO audit_logs (entity_type, entity_id, action, performed_by, details, created_at)
VALUES
  ('Transaction', 1,  'CREATE', 'system', 'Transaction TXN-001 created', '2025-01-05 10:00:01'),
  ('Transaction', 2,  'CREATE', 'system', 'Transaction TXN-002 created', '2025-01-15 09:30:01'),
  ('Transaction', 3,  'CREATE', 'system', 'Transaction TXN-003 created', '2025-01-20 14:00:01'),
  ('Transaction', 4,  'CREATE', 'system', 'Transaction TXN-004 created', '2025-02-01 11:00:01'),
  ('Transaction', 5,  'CREATE', 'system', 'Transaction TXN-005 created', '2025-02-10 08:00:01'),
  ('Account',     1,  'CREATE', 'admin',  'Account ACC1000000001 opened', '2025-01-01 08:00:00'),
  ('Account',     2,  'CREATE', 'admin',  'Account ACC1000000002 opened', '2025-01-01 08:01:00'),
  ('Account',     1,  'UPDATE', 'admin',  'Account status changed',       '2025-03-15 10:00:00'),
  ('Account',     3,  'CREATE', 'admin',  'Investment account opened',    '2025-02-28 09:00:00'),
  ('Account',     4,  'UPDATE', 'system', 'Balance updated after tx',     '2025-04-01 09:00:01');
