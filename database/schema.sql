CREATE DATABASE IF NOT EXISTS campus_expense_tracker;
USE campus_expense_tracker;

CREATE TABLE IF NOT EXISTS students (
  student_id INT PRIMARY KEY AUTO_INCREMENT,
  student_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
  category_id INT PRIMARY KEY AUTO_INCREMENT,
  category_name VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS expenses (
  expense_id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL,
  category_id INT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  description VARCHAR(255) NOT NULL,
  expense_date DATE NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_expense_student FOREIGN KEY (student_id) REFERENCES students(student_id),
  CONSTRAINT fk_expense_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
  CONSTRAINT chk_expense_amount CHECK (amount > 0),
  INDEX idx_expense_student_date (student_id, expense_date)
);

CREATE TABLE IF NOT EXISTS budgets (
  budget_id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL,
  category_id INT NOT NULL,
  budget_month TINYINT NOT NULL,
  budget_year SMALLINT NOT NULL,
  limit_amount DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_budget_student FOREIGN KEY (student_id) REFERENCES students(student_id),
  CONSTRAINT fk_budget_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
  CONSTRAINT uq_student_category_month UNIQUE (student_id, category_id, budget_month, budget_year),
  CONSTRAINT chk_budget_month CHECK (budget_month BETWEEN 1 AND 12),
  CONSTRAINT chk_budget_amount CHECK (limit_amount > 0)
);

INSERT IGNORE INTO categories(category_name) VALUES
('Food'),('Transport'),('Books & Stationery'),('Accommodation'),('Entertainment'),('Fees'),('Health'),('Other');
