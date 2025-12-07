-- Database: library_system
CREATE DATABASE IF NOT EXISTS library_system;
USE library_system;

-- Table: librarian
CREATE TABLE librarian (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: member
CREATE TABLE member (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    address TEXT,
    registration_date DATE DEFAULT (CURRENT_DATE),
    status ENUM('active', 'inactive') DEFAULT 'active'
);

-- Table: book
CREATE TABLE book (
    id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    publisher VARCHAR(255),
    publication_year YEAR,
    category VARCHAR(100),
    total_copies INT DEFAULT 1,
    available_copies INT DEFAULT 1,
    added_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: borrowing
CREATE TABLE borrowing (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    book_id INT NOT NULL,
    librarian_id INT NOT NULL,
    borrow_date DATE DEFAULT (CURRENT_DATE),
    due_date DATE NOT NULL,
    return_date DATE NULL,
    status ENUM('borrowed', 'returned', 'overdue') DEFAULT 'borrowed',
    fine_amount DECIMAL(10,2) DEFAULT 0.00,
    FOREIGN KEY (member_id) REFERENCES member(id),
    FOREIGN KEY (book_id) REFERENCES book(id),
    FOREIGN KEY (librarian_id) REFERENCES librarian(id)
);

-- Insert default librarian
INSERT INTO librarian (username, password, name, email) VALUES
('admin', 'KG0WikwzqELCF2p8PQnD9g==:SuOzhxvSmKxmmhULaq789uXQHXMN5MUhEqs54e+j+eE=', 'Admin User', 'admin@library.com'); -- password: admin (hashed with Salted SHA-256)

-- Insert sample data for testing
INSERT INTO member (member_code, name, email, phone, address) VALUES
('M001', 'John Doe', 'john@example.com', '1234567890', '123 Main St'),
('M002', 'Jane Smith', 'jane@example.com', '0987654321', '456 Oak Ave');

INSERT INTO book (isbn, title, author, publisher, publication_year, category, total_copies, available_copies) VALUES
('978-0134685991', 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', 2017, 'Programming', 3, 3),
('978-0596009205', 'Head First Design Patterns', 'Eric Freeman', 'O\'Reilly Media', 2004, 'Programming', 2, 2),
('978-0135166307', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 2008, 'Programming', 4, 4);