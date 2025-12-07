# Library Management System

A comprehensive desktop application for managing library operations, built with Java and MySQL.

## Features

- **User Authentication**: Secure login system for librarians
- **Book Management**: CRUD operations for books (ISBN, title, author, etc.)
- **Member Management**: CRUD operations for library members
- **Librarian Management**: CRUD operations for library staff
- **Borrowing System**: Issue books to members with due dates
- **Return System**: Process book returns with fine calculation for overdue books
- **Search Functionality**: Search books, members, and librarians

## System Requirements

- Java 8 or higher
- MySQL 5.7 or higher
- MySQL Connector/J (JDBC driver)

## Setup Instructions

### 1. Database Setup

1. Install MySQL on your system
2. Create a database named `library_system`
3. Execute the SQL script from `database_schema.sql` to create tables and insert default data

### 2. Maven Build

This is a Maven project with standard directory structure:

```
PeminjamanBuku/
├── src/
│   └── main/
│       ├── java/
│       │   ├── controller/
│       │   │   └── LibraryController.java
│       │   ├── model/
│       │   │   ├── Book.java
│       │   │   ├── Member.java
│       │   │   ├── Librarian.java
│       │   │   ├── Borrow.java
│       │   │   └── Return.java
│       │   ├── view/
│       │   │   ├── LoginView.java
│       │   │   ├── DashboardView.java
│       │   │   ├── BookView.java
│       │   │   ├── MemberView.java
│       │   │   ├── LibrarianView.java
│       │   │   ├── BorrowView.java
│       │   │   └── ReturnView.java
│       │   ├── dao/
│       │   │   ├── BookDAO.java
│       │   │   ├── MemberDAO.java
│       │   │   ├── LibrarianDAO.java
│       │   │   └── BorrowDAO.java
│       │   ├── util/
│       │   │   └── DatabaseConnection.java
│       │   └── main/
│       │       └── LibraryManagementSystem.java
│       └── resources/
├── database_schema.sql
├── pom.xml
└── README.md
```

### 3. Building and Running

#### Using Maven (Recommended):

1. Navigate to the project directory
2. Build the project:
   ```
   mvn clean compile
   ```

3. Run the application:
   ```
   mvn exec:java -Dexec.mainClass="main.LibraryManagementSystem"
   ```

4. Or create an executable JAR:
   ```
   mvn clean package
   java -jar target/library-management-system-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```

5. Alternative: Create and run executable JAR with dependencies:
   ```
   mvn clean install
   java -cp target/library-management-system-1.0-SNAPSHOT-jar-with-dependencies.jar main.LibraryManagementSystem
   ```

### 4. Database Configuration

Update the database connection settings in `src/main/java/util/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/library_system";
private static final String USERNAME = "root"; // Your MySQL username
private static final String PASSWORD = "";     // Your MySQL password
```

### 5. Default Login Credentials

- **Username**: `admin`
- **Password**: `admin`

## Running the Application

1. Make sure MySQL server is running
2. Execute the database schema from `database_schema.sql`
3. Update database credentials in `DatabaseConnection.java` if needed
4. Run the application using Maven or executable JAR
5. Login with default credentials to access the system
6. Use the dashboard to navigate between different management functions:
   - Manage Books: Add, update, delete, and search books
   - Manage Members: Add, update, delete, and search library members
   - Manage Librarians: Add, update, delete, and search librarians
   - Borrow Books: Issue books to members with due dates
   - Return Books: Process book returns and calculate overdue fines

## Security Notes

- The default password for the admin account should be changed in production
- Passwords are stored as MD5 hashes in this implementation; for production use, stronger hashing (bcrypt) is recommended

## Troubleshooting

- If you encounter database connection errors, verify that MySQL is running and the credentials are correct
- Ensure the `library_system` database exists and tables are properly created
- Check that the MySQL JDBC driver is properly included via Maven dependencies
- If the UI appears slow, ensure the database connection is stable

## Development

This application follows the MVC (Model-View-Controller) pattern with:

- **Model**: Data classes representing entities (Book, Member, etc.)
- **View**: GUI components for user interaction
- **Controller**: Business logic and coordination between model and view
- **DAO**: Data Access Objects for database operations