-- Hash bcrypt di bawah sudah diverifikasi cocok dengan password 'password123'
-- (hash versi sebelumnya salah / tidak cocok password manapun -> secure login selalu 401)
INSERT INTO users (id, username, email, password, nik, role, created_at) VALUES
(1, 'budi',  'budi@fifgroup.com',  '$2b$10$om2b8kvdZQK8bCqO/k2gJulEWazSBY5Hrd9krDNBAKdJgE1.9Xb8W', '3271234567890001', 'USER',  NOW()),
(2, 'siti',  'siti@fifgroup.com',  '$2b$10$om2b8kvdZQK8bCqO/k2gJulEWazSBY5Hrd9krDNBAKdJgE1.9Xb8W', '3271234567890002', 'USER',  NOW()),
(3, 'admin', 'admin@fifgroup.com', '$2b$10$om2b8kvdZQK8bCqO/k2gJulEWazSBY5Hrd9krDNBAKdJgE1.9Xb8W', '3271234567890003', 'ADMIN', NOW());

INSERT INTO motor (id, brand, model, price, year) VALUES
(1, 'Honda',  'Beat',      18500000, 2024),
(2, 'Honda',  'Vario 125', 22000000, 2024),
(3, 'Yamaha', 'NMAX',      35000000, 2024),
(4, 'Yamaha', 'Aerox',     27000000, 2024),
(5, 'Suzuki', 'Address',   17500000, 2024);

INSERT INTO credit_application (id, user_id, motor_id, tenor, dp_amount, monthly_installment, status, created_at) VALUES
(1, 1, 1, 24, 2000000,  750000, 'APPROVED', NOW()),
(2, 2, 3, 36, 5000000, 1000000, 'PENDING',  NOW()),
(3, 1, 2, 12, 3000000, 1700000, 'APPROVED', NOW()),
(4, 2, 4, 48, 4000000,  600000, 'REJECTED', NOW());
