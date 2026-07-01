CREATE DATABASE IF NOT EXISTS librarydb;

USE librarydb;

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    department VARCHAR(50),
    year INT,
    email VARCHAR(100),
    phone VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS books (
    book_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    author VARCHAR(100),
    category VARCHAR(50),
    quantity INT DEFAULT 1,
    available_quantity INT DEFAULT 1
);

CREATE TABLE IF NOT EXISTS issue_books (
    issue_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    book_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (book_id) REFERENCES books(book_id)
);

CREATE TABLE IF NOT EXISTS return_books (
    return_id INT PRIMARY KEY AUTO_INCREMENT,
    issue_id INT NOT NULL,
    return_date DATE NOT NULL,
    fine_amount DOUBLE DEFAULT 0,
    FOREIGN KEY (issue_id) REFERENCES issue_books(issue_id)
);

CREATE TABLE IF NOT EXISTS recommendations (
    recommendation_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    book_id INT NOT NULL,
    recommended_date DATE NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (book_id) REFERENCES books(book_id)
);

-- Sample students
INSERT INTO students (name, department, year, email, phone) VALUES
('Kiruba', 'IT', 2, 'kiruba@gmail.com', '9876543210'),
('Arun', 'CSE', 3, 'arun@gmail.com', '9876543211'),
('Priya', 'ECE', 1, 'priya@gmail.com', '9876543212');

-- Sample books
INSERT INTO books (title, author, category, quantity, available_quantity) VALUES
('Core Java', 'Cay Horstmann', 'Java', 3, 3),
('Effective Java', 'Joshua Bloch', 'Java', 2, 2),
('Java Complete Reference', 'Herbert Schildt', 'Java', 2, 2),
('Clean Code', 'Robert Martin', 'Programming', 2, 2),
('Database System Concepts', 'Silberschatz', 'Database', 1, 1),
('Python Crash Course', 'Eric Matthes', 'Python', 2, 2);

-- Sample active issue (Kiruba has Core Java due 2026-06-25)
INSERT INTO issue_books (student_id, book_id, issue_date, due_date) VALUES
(1, 1, '2026-06-11', '2026-06-25');

UPDATE books SET available_quantity = available_quantity - 1 WHERE book_id = 1;
