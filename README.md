# Superstore Inventory Management System

Java-based inventory management system for a superstore, built with Spring Boot, Spring Security, JPA/Hibernate, Thymeleaf, and MySQL.

## Features

- Role-based authentication with `ADMIN`, `MANAGER`, and `STAFF`
- BCrypt password encryption
- Product CRUD with supplier linkage and optional barcode
- Retail-oriented SKU management with brand, aisle, unit, cost price, active status, and reorder quantity
- Real-time stock changes from sales, purchases, and manual updates
- Low-stock alerts and stock history logs
- Supplier CRUD
- Sales and purchase transaction processing
- Dashboard KPIs and report screens
- Inventory value, projected revenue, and projected margin analytics
- POS-style checkout with multi-line cart, weighted items, manual weight fallback, and printable receipts
- Simulated payment capture for `TAP_TO_CARD` and `INSERT_CARD_TO_POS`
- CSV inventory export
- REST APIs plus server-rendered web UI
- Unit tests with JUnit and Mockito

## Tech Stack

- Java 17+
- Spring Boot 3
- Spring Security
- Spring Data JPA / Hibernate
- MySQL 8
- Thymeleaf
- Maven

## Project Structure

```text
src/main/java/com/superstore/inventory
|-- config
|-- controller
|-- dto
|-- exception
|-- model
|-- repository
`-- service
```

## Database Setup

1. Install MySQL 8+.
2. Create the database:

```sql
CREATE DATABASE superstore_inventory;
```

3. Update [`application.properties`](/C:/Users/amrit/OneDrive/Documents/New%20project/src/main/resources/application.properties) with your credentials or set:

```properties
DB_URL=jdbc:mysql://localhost:3306/superstore_inventory
DB_USERNAME=root
DB_PASSWORD=your_password
```

4. Optional manual SQL:

- Schema: [`database/schema.sql`](/C:/Users/amrit/OneDrive/Documents/New%20project/database/schema.sql)
- Sample data: [`database/sample-data.sql`](/C:/Users/amrit/OneDrive/Documents/New%20project/database/sample-data.sql)

## Running the Application

1. Install Java 17 and Maven.
2. From the project root:

```bash
mvn spring-boot:run
```

3. Open `http://localhost:8080/login`

## Default Accounts

- `admin / Admin@123`
- `manager / Manager@123`
- `staff / Staff@123`

Seed data is created automatically on first startup by `DataInitializer`.
The current seed is a large synthetic big-box retail catalog inspired by supermarket and general merchandise stores, including grocery, dairy, bakery, frozen, beverages, snacks, household, personal care, baby, pet care, electronics, home, apparel, toys, stationery, and automotive items.

## REST API Endpoints

- `POST /auth/login`
- `POST /auth/logout`
- `GET|POST /api/products`
- `PUT|DELETE /api/products/{id}`
- `GET|POST /api/suppliers`
- `PUT|DELETE /api/suppliers/{id}`
- `GET|POST /api/sales`
- `GET|POST /api/purchases`
- `GET /api/reports`
- `GET /api/reports/inventory`
- `GET /api/reports/sales?startDate=2026-04-01&endDate=2026-04-30`
- `GET /api/reports/inventory/export`

## Web Screens

- Dashboard
- Products with search and CRUD forms
- Suppliers with CRUD forms
- Sales transaction screen
- Purchase recording screen
- Reports dashboard

## Testing

```bash
mvn test
```

## Postman

Use [`postman/Superstore-Inventory.postman_collection.json`](/C:/Users/amrit/OneDrive/Documents/New%20project/postman/Superstore-Inventory.postman_collection.json) and set `baseUrl` to your local environment.

## Notes

- The app defaults to MySQL in `application.properties`.
- `src/test/resources/application-test.properties` configures H2 for tests.
- CSV export is available from the reports page and the reports API.
- PDF invoice generation was left optional as requested; the current implementation focuses on complete inventory and transaction flows first.
- To reload the synthetic retail catalog from scratch, drop and recreate the `superstore_inventory` database, then start the app again so the seeder can repopulate it.
