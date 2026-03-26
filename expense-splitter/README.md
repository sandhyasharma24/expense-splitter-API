# Expense Splitter API

A production-ready REST API for group expense splitting with automatic debt simplification. Built with Java 17 and Spring Boot 3.

## Features

- **JWT Authentication** — stateless auth with BCrypt password hashing
- **Group Management** — create groups, invite members, role-based access (ADMIN/MEMBER)
- **Expense Splitting** — equal or custom splits across group members
- **Debt Simplification Algorithm** — reduces O(n²) transactions to the minimum O(n-1) settlements using a greedy approach on net balances
- **Settlement Tracking** — record payments, mark debts as settled
- **Swagger UI** — fully documented and testable at `/swagger-ui/index.html`
- **Docker Compose** — one command to run the full stack

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt) |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Docs | Springdoc OpenAPI / Swagger UI |
| Build | Maven |
| Container | Docker + Docker Compose |

## Getting Started

### Option 1: Docker Compose (recommended)

```bash
git clone https://github.com/sandhyasharma24/expense-splitter.git
cd expense-splitter
docker-compose up
```

App runs at `http://localhost:8080`

### Option 2: Local setup

**Prerequisites:** Java 17, Maven, PostgreSQL

```bash
# Create the database
psql -U postgres -c "CREATE DATABASE expense_splitter;"

# Run the app
mvn spring-boot:run
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login, receive JWT token |

### Groups
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/groups` | Create a group |
| GET | `/api/groups` | Get my groups |
| GET | `/api/groups/{id}` | Get group details |
| POST | `/api/groups/{id}/members` | Add member (admin only) |

### Expenses
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/groups/{id}/expenses` | Add an expense |
| GET | `/api/groups/{id}/expenses` | Get all expenses |
| GET | `/api/groups/{id}/balances` | Get balances + simplified debts |

### Settlements
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/groups/{id}/settlements` | Record a settlement |
| GET | `/api/groups/{id}/settlements` | Get settlement history |

## Debt Simplification Algorithm

The core algorithm reduces complex group debts to the minimum number of transactions.

**Problem:** In a group of N people with various expenses, naively tracking every debt pair results in O(N²) transactions.

**Solution:** Greedy algorithm on net balances:
1. Calculate each person's net balance (total paid - total owed)
2. Separate into creditors (positive balance) and debtors (negative balance)
3. Use max-heap priority queues to always match the largest creditor with the largest debtor
4. Settle as much as possible in each step, carry over any remainder
5. Result: at most N-1 transactions regardless of group size

**Example:**
```
Group: Alice, Bob, Charlie, Diana

Expenses:
- Alice paid ₹1200 dinner (split equally = ₹300 each)
- Bob paid ₹800 taxi (split equally = ₹200 each)

Net balances:
- Alice: +900 (paid 1200, owes 300+200=500, net = +700... etc)

Simplified: instead of 6 individual debt pairs,
the algorithm produces at most 3 transactions total.
```

## Database Schema

```
users               expense_groups      group_members
─────────           ──────────────      ─────────────
id (PK)             id (PK)             id (PK)
name                name                group_id (FK)
email (unique)      description         user_id (FK)
password            created_by (FK)     role (ADMIN/MEMBER)
created_at          created_at          joined_at

expenses            expense_splits      settlements
────────            ──────────────      ───────────
id (PK)             id (PK)             id (PK)
description         expense_id (FK)     payer_id (FK)
amount              user_id (FK)        payee_id (FK)
paid_by (FK)        amount              group_id (FK)
group_id (FK)       settled (bool)      amount
split_type                              settled_at
created_at
```

## Testing with Swagger UI

1. Start the app
2. Open `http://localhost:8080/swagger-ui/index.html`
3. Register a user via `POST /api/auth/register`
4. Copy the token from the response
5. Click "Authorize" at the top, paste `Bearer <token>`
6. All protected endpoints are now accessible

## Sample Request — Add Expense

```json
POST /api/groups/1/expenses
Authorization: Bearer <token>

{
  "description": "Dinner at Barbeque Nation",
  "amount": 1200.00,
  "splitType": "EQUAL"
}
```

```json
POST /api/groups/1/expenses

{
  "description": "Hotel booking",
  "amount": 5000.00,
  "splitType": "CUSTOM",
  "customSplits": {
    "1": 2000.00,
    "2": 1500.00,
    "3": 1500.00
  }
}
```
