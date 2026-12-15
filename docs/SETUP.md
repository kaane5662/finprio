# FinPrio Local Setup & Verification

## 1. PostgreSQL Database
Create the `finprio` database in PostgreSQL:
```sql
CREATE DATABASE finprio;
```
Hibernate automatically maintains tables and foreign keys (`spring.jpa.hibernate.ddl-auto=update`), and the reference DDL is in `backend/src/main/resources/schema.sql`.

## 2. Backend (Spring Boot)
Configure environment variables (see `backend/.env.example`):
- `FINPRIO_DB_URL=jdbc:postgresql://localhost:5432/finprio`
- `FINPRIO_DB_USERNAME=postgres`
- `FINPRIO_DB_PASSWORD=<your_postgres_password>`
- Optional: `PLAID_CLIENT_ID`, `PLAID_SECRET`, `OPENAI_API_KEY`

Run backend tests (uses H2 PostgreSQL-compatibility mode):
```powershell
mvn -f backend/pom.xml test
```

Start backend server:
```powershell
mvn -f backend/pom.xml spring-boot:run
```

## 3. Frontend (Next.js)
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:3000`.

## 4. Seeded Demo Account
On startup, `DataSeeder` loads default categories from `DefaultCategoeies.json` and creates a demo account if absent:
- **Email**: `demo@finprio.com`
- **Password**: `Demo1234!`
