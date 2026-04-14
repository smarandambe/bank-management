# 🏦 Bank Management System

A production-quality Spring Boot application with Spring Security (HTTP Basic Auth), Hibernate ORM, and MySQL.

---

## 📦 Tech Stack

| Layer         | Technology                        |
|--------------|-----------------------------------|
| Framework     | Spring Boot 3.2.0                |
| Security      | Spring Security (HTTP Basic Auth) |
| ORM           | Hibernate via Spring Data JPA    |
| Database      | MySQL 8                          |
| Validation    | Jakarta Bean Validation (JSR-380)|
| Build Tool    | Maven                            |
| Java Version  | Java 17                          |

---

## 🗂️ Project Structure

```
bank-management/
├── src/main/java/com/bank/
│   ├── BankManagementApplication.java    # Entry point
│   ├── config/
│   │   ├── SecurityConfig.java           # Spring Security config
│   │   └── DataInitializer.java          # Seeds default users
│   ├── controller/
│   │   ├── AuthController.java           # /api/auth/**
│   │   ├── CustomerController.java       # /api/customers/**
│   │   ├── AccountController.java        # /api/accounts/**
│   │   └── TransactionController.java    # /api/transactions/**
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── CustomerService.java
│   │   ├── AccountService.java
│   │   └── TransactionService.java
│   ├── entity/
│   │   ├── BankUser.java                 # System login users
│   │   ├── Customer.java                 # Bank customers
│   │   ├── Account.java                  # Bank accounts
│   │   └── Transaction.java              # Transaction records
│   ├── repository/
│   │   ├── BankUserRepository.java
│   │   ├── CustomerRepository.java
│   │   ├── AccountRepository.java
│   │   └── TransactionRepository.java
│   ├── dto/
│   │   ├── CustomerDto.java
│   │   ├── AccountDto.java
│   │   └── TransactionDto.java
│   └── exception/
│       ├── GlobalExceptionHandler.java   # Central error handling
│       ├── ResourceNotFoundException.java
│       ├── ResourceAlreadyExistsException.java
│       ├── InsufficientFundsException.java
│       ├── AccountNotActiveException.java
│       └── InvalidRequestException.java
└── src/main/resources/
    └── application.properties
```

---

## ⚙️ Setup

### 1. Configure MySQL
```sql
CREATE DATABASE bank_db;
```

### 2. Update `application.properties`
```properties
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run the App
```bash
mvn spring-boot:run
```

### 4. Default Users (auto-created on startup)

| Username | Password   | Role         |
|----------|------------|--------------|
| admin    | admin123   | ROLE_ADMIN   |
| teller   | teller123  | ROLE_TELLER  |
| viewer   | viewer123  | ROLE_VIEWER  |

---

## 🔐 Authentication

Uses **HTTP Basic Authentication**. Include the Authorization header in every request:

```
Authorization: Basic base64(username:password)
```

### Example with curl:
```bash
# Login as admin
curl -u admin:admin123 http://localhost:8080/api/customers
```

---

## 📡 API Endpoints

### Auth
| Method | URL                    | Access  | Description            |
|--------|------------------------|---------|------------------------|
| POST   | /api/auth/register     | Public  | Register new user      |
| GET    | /api/auth/me           | Any     | Current user info      |
| POST   | /api/auth/logout       | Any     | Logout info            |

### Customers
| Method | URL                        | Access         | Description         |
|--------|----------------------------|----------------|---------------------|
| POST   | /api/customers             | ADMIN, TELLER  | Create customer     |
| GET    | /api/customers             | Any Auth       | List all (paginated)|
| GET    | /api/customers/{id}        | Any Auth       | Get by ID           |
| PUT    | /api/customers/{id}        | ADMIN, TELLER  | Update customer     |
| DELETE | /api/customers/{id}        | ADMIN only     | Delete customer     |

### Accounts
| Method | URL                                         | Access        | Description         |
|--------|---------------------------------------------|---------------|---------------------|
| POST   | /api/accounts                               | ADMIN, TELLER | Open account        |
| GET    | /api/accounts/{accountNumber}               | Any Auth      | Get account         |
| GET    | /api/accounts/customer/{customerId}         | Any Auth      | Customer accounts   |
| PUT    | /api/accounts/{accountNumber}/status        | ADMIN only    | Change status       |

### Transactions
| Method | URL                                              | Access        | Description           |
|--------|--------------------------------------------------|---------------|-----------------------|
| POST   | /api/transactions/deposit                        | ADMIN, TELLER | Deposit money         |
| POST   | /api/transactions/withdraw                       | ADMIN, TELLER | Withdraw money        |
| POST   | /api/transactions/transfer                       | ADMIN, TELLER | Transfer between accs |
| GET    | /api/transactions/account/{accountNumber}        | Any Auth      | Transaction history   |
| GET    | /api/transactions/reference/{referenceNumber}    | Any Auth      | Find by reference     |

---

## 🧪 Sample API Calls

### Create Customer
```bash
curl -u teller:teller123 -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@email.com",
    "phone": "9876543210",
    "address": "123 Main St"
  }'
```

### Open Account
```bash
curl -u teller:teller123 -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "accountType": "SAVINGS",
    "initialDeposit": 1000.00
  }'
```

### Deposit
```bash
curl -u teller:teller123 -X POST http://localhost:8080/api/transactions/deposit \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "ACC-1234567890",
    "amount": 500.00,
    "description": "Initial deposit"
  }'
```

### Transfer
```bash
curl -u teller:teller123 -X POST http://localhost:8080/api/transactions/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountNumber": "ACC-1111111111",
    "toAccountNumber": "ACC-2222222222",
    "amount": 200.00,
    "description": "Rent payment"
  }'
```

---

## ⚠️ Error Response Format

All errors return a consistent JSON structure:

```json
{
  "timestamp": "2024-03-12T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Customer not found with id: '999'",
  "path": "/api/customers/999"
}
```

---

## 🔒 Role Permissions Summary

| Feature              | VIEWER | TELLER | ADMIN |
|---------------------|--------|--------|-------|
| View customers      | ✅     | ✅     | ✅    |
| Create customers    | ❌     | ✅     | ✅    |
| Delete customers    | ❌     | ❌     | ✅    |
| View accounts       | ✅     | ✅     | ✅    |
| Open accounts       | ❌     | ✅     | ✅    |
| Change acct status  | ❌     | ❌     | ✅    |
| Deposit/Withdraw    | ❌     | ✅     | ✅    |
| Transfer funds      | ❌     | ✅     | ✅    |
| View transactions   | ✅     | ✅     | ✅    |
