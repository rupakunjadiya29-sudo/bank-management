# 🏦 Bank Management System

A Bank Management System developed using Java and Spring Boot to manage bank accounts, users, and financial transactions through REST APIs.

## 🚀 Features

- Create and manage bank accounts
- User registration and login
- JWT-based authentication
- Role-based authorization
- Deposit money into accounts
- Withdraw money from accounts
- Transfer money between accounts
- View account balances
- Manage transaction records
- Centralized exception handling
- MySQL database integration

## 🛠️ Technologies Used

- **Language:** Java
- **Framework:** Spring Boot
- **Database:** MySQL
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security
- **Authentication:** JWT
- **Password Encryption:** BCrypt
- **API Testing:** Postman
- **Build Tool:** Maven
- **IDE:** IntelliJ IDEA

## 📂 Project Structure

```text
bank-management/
├── src/
│   ├── main/
│   │   ├── java/com/bank/bankmanagement/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   └── test/
├── pom.xml
└── README.md
```

## ⚙️ Setup and Installation

### 1. Clone the repository

```bash
git clone https://github.com/rupakunjadiya29-sudo/bank-management.git
```

### 2. Open the project

Open the project in IntelliJ IDEA and make sure Java and Maven are configured.

### 3. Configure the database

Create a MySQL database and configure your local database connection, username, and password in your local `application.properties` file.

**Security note:** Do not commit database passwords or JWT secrets to GitHub.

### 4. Run the application

Run `BankManagementApplication.java` from IntelliJ IDEA, or use the Maven wrapper:

```bash
.\mvnw.cmd spring-boot:run
```

### 5. Test the APIs

Use Postman to test the available authentication, account, and transaction endpoints.

## 🔐 Security

- JWT-based authentication
- Role-based access control
- BCrypt password hashing
- Protected endpoints

## 👩‍💻 Author

**Rupa Kunjadiya**

GitHub: [rupakunjadiya29-sudo](https://github.com/rupakunjadiya29-sudo)

---

⭐ If you find this project useful, consider giving the repository a star.
