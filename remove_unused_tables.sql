-- Script để xóa các bảng không cần thiết cho quản lý tài khoản số
-- Chạy script này trong PostgreSQL database

-- Xóa các bảng không cần thiết
-- Lưu ý: Xóa theo thứ tự để tránh lỗi foreign key constraint

-- 1. Xóa tx_actions trước (phụ thuộc vào transactions)
DROP TABLE IF EXISTS tx_actions CASCADE;

-- 2. Xóa transactions
DROP TABLE IF EXISTS transactions CASCADE;

-- 3. Xóa alerts
DROP TABLE IF EXISTS alerts CASCADE;

-- Kiểm tra các bảng còn lại
-- SELECT table_name FROM information_schema.tables 
-- WHERE table_schema = 'public' 
-- ORDER BY table_name;

